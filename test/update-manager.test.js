"use strict";

const assert = require("node:assert/strict");
const { EventEmitter } = require("node:events");
const test = require("node:test");
const { UpdateManager, cleanPercent, cleanVersion, errorCode } = require("../src/update-manager");

class FakeUpdater extends EventEmitter {
  constructor() {
    super();
    this.check = async () => {};
    this.quitArgs = null;
  }

  checkForUpdates() {
    return this.check();
  }

  quitAndInstall(...args) {
    this.quitArgs = args;
  }
}

function timerOptions() {
  const state = { timeout: null, interval: null, clearedTimeout: false, clearedInterval: false };
  return {
    state,
    options: {
      setTimeout(callback) {
        state.timeout = callback;
        return { unref() {} };
      },
      clearTimeout() { state.clearedTimeout = true; },
      setInterval(callback) {
        state.interval = callback;
        return { unref() {} };
      },
      clearInterval() { state.clearedInterval = true; },
    },
  };
}

test("disabled updater stays inert in unsigned builds", () => {
  const fake = new FakeUpdater();
  const manager = new UpdateManager({ updater: fake, enabled: false, currentVersion: "0.3.0" });
  assert.deepEqual(manager.start(), {
    status: "disabled", currentVersion: "0.3.0", availableVersion: "", percent: null, error: "", enabled: false,
  });
  assert.equal(fake.listenerCount("update-available"), 0);
});

test("manual check reports current version and configures safe update defaults", async () => {
  const fake = new FakeUpdater();
  const timers = timerOptions();
  const manager = new UpdateManager({
    updater: fake, enabled: true, currentVersion: "0.3.0", ...timers.options,
  });
  const results = [];
  manager.on("manual-result", result => results.push(result));
  fake.check = async () => {
    fake.emit("checking-for-update");
    fake.emit("update-not-available", { version: "0.3.0" });
  };

  manager.start();
  const result = await manager.check({ manual: true });

  assert.equal(result.ok, true);
  assert.equal(manager.snapshot().status, "up-to-date");
  assert.deepEqual(results, [{ kind: "up-to-date", version: "" }]);
  assert.equal(fake.autoDownload, true);
  assert.equal(fake.autoInstallOnAppQuit, false);
  assert.equal(fake.allowPrerelease, false);
  assert.equal(fake.allowDowngrade, false);
  assert.equal(fake.logger, null);
  assert.equal(typeof timers.state.timeout, "function");
  assert.equal(typeof timers.state.interval, "function");
});

test("downloaded update installs only after the fail-open shutdown callback", async () => {
  const fake = new FakeUpdater();
  const trace = [];
  const manager = new UpdateManager({
    updater: fake,
    enabled: true,
    currentVersion: "0.3.0",
    beforeInstall: async () => trace.push("shutdown"),
    ...timerOptions().options,
  });
  manager.start();
  fake.emit("update-available", { version: "0.3.1" });
  fake.emit("download-progress", { percent: 42.4 });
  assert.equal(manager.snapshot().status, "downloading");
  assert.equal(manager.snapshot().percent, 42);
  fake.emit("update-downloaded", { version: "0.3.1" });

  const installed = await manager.install();

  assert.equal(installed, true);
  assert.deepEqual(trace, ["shutdown"]);
  assert.deepEqual(fake.quitArgs, [true, true]);
  assert.equal(manager.snapshot().status, "installing");
});

test("errors expose only bounded codes and stop removes updater listeners", async () => {
  const fake = new FakeUpdater();
  const timers = timerOptions();
  const logs = [];
  const manager = new UpdateManager({
    updater: fake,
    enabled: true,
    currentVersion: "0.3.0",
    logger: { info() {}, warn(message, meta) { logs.push({ message, meta }); }, error() {} },
    ...timers.options,
  });
  fake.check = async () => { throw Object.assign(new Error("https://example.invalid/?token=secret"), { code: "bad code with spaces" }); };
  manager.start();

  const result = await manager.check({ manual: true });

  assert.deepEqual(result, { ok: false, reason: "check-failed" });
  assert.equal(manager.snapshot().error, "update-failed");
  assert.deepEqual(logs, [{ message: "Update operation failed", meta: { code: "update-failed" } }]);
  manager.stop();
  assert.equal(fake.listenerCount("error"), 0);
  assert.equal(timers.state.clearedTimeout, true);
  assert.equal(timers.state.clearedInterval, true);
});

test("update value cleaners keep renderer-independent state bounded", () => {
  assert.equal(cleanVersion("1.2.3-beta.1"), "1.2.3-beta.1");
  assert.equal(cleanVersion("version 1.2.3"), "");
  assert.equal(cleanPercent(109), 100);
  assert.equal(cleanPercent(-1), 0);
  assert.equal(errorCode({ code: "ERR_UPDATER_42" }), "ERR_UPDATER_42");
  assert.equal(errorCode({ code: "https://example.invalid/token" }), "update-failed");
});

function loginFixture(options = {}) {
  const fake = new FakeUpdater();
  const timers = timerOptions();
  const state = { downloaded: options.cachedVersion ?? "0.7.2", attempted: options.attempted ?? "", idle: true };
  const trace = [];
  const update = { version: "0.7.2", downloadedFile: "C:\\cache\\update.exe", files: [{ sha512: Buffer.alloc(64, 6).toString("base64") }] };
  const manager = new UpdateManager({
    updater: fake, enabled: true, currentVersion: "0.7.1",
    now: () => state.now ?? 1000,
    stat: () => ({ isFile: () => true, mtimeMs: options.fresh ? 1001 : 999, birthtimeMs: 999 }),
    beforeInstall: async () => trace.push("shutdown"),
    loginUpdate: {
      enabled: () => options.optedOut !== true,
      isIdle: () => state.idle,
      getDownloadedVersion: () => state.downloaded,
      setDownloadedVersion: version => { state.downloaded = version; },
      getAttemptedVersion: () => state.attempted,
      setAttemptedVersion: version => { state.attempted = version; },
      async prepare(candidate) {
        trace.push(["prepare", candidate]);
        if (options.prepareFails) throw new Error("helper failed");
        return {
          async arm() { trace.push("armed"); options.afterArm?.(state); },
          cancel: () => trace.push("cancel"),
          detach: () => trace.push("detach"),
        };
      },
      quit: () => trace.push("quit"),
    },
    ...timers.options,
  });
  fake.check = async () => {
    if (options.offline) throw new Error("offline");
    fake.emit("update-available", update);
    if (options.redownload) fake.emit("download-progress", { percent: 50 });
    fake.emit("update-downloaded", update);
  };
  return { manager, fake, timers, state, trace };
}

test("Windows sign-in installs only the previous verified download after closing services", async () => {
  const { manager, timers, state, trace, fake } = loginFixture();
  manager.start({ windowsLogin: true });
  await timers.state.timeout();
  await new Promise(resolve => setImmediate(resolve));
  assert.deepEqual(trace, [["prepare", { installer: "C:\\cache\\update.exe", sha512: "06".repeat(64) }], "armed", "shutdown", "detach", "quit"]);
  assert.equal(state.attempted, "0.7.2");
  assert.equal(fake.quitArgs, null);
});

test("manual launch, opt-out, newly downloaded files, expired startup window and offline stay running", async () => {
  const cases = [
    { login: false }, { optedOut: true }, { cachedVersion: "" }, { fresh: true },
    { redownload: true }, { offline: true }, { late: true }, { busy: true },
  ];
  for (const scenario of cases) {
    const { manager, timers, state, trace } = loginFixture(scenario);
    manager.start({ windowsLogin: scenario.login !== false });
    if (scenario.late) state.now = 100_000;
    if (scenario.busy) state.idle = false;
    await timers.state.timeout();
    assert.deepEqual(trace, [], JSON.stringify(scenario));
    assert.equal(state.attempted, "");
    assert.equal(manager.snapshot().status, scenario.offline ? "error" : "downloaded");
  }
});

test("an approval arriving before shutdown cancels installation and preserves the next-login attempt", async () => {
  const { manager, timers, state, trace } = loginFixture({ afterArm: state => { state.idle = false; } });
  manager.start({ windowsLogin: true });
  await timers.state.timeout();
  await new Promise(resolve => setImmediate(resolve));
  assert.deepEqual(trace.slice(1), ["armed", "cancel"]);
  assert.equal(state.attempted, "");
  assert.equal(manager.snapshot().status, "downloaded");
});

test("installer launch failure remembers the version and leaves manual installation available", async () => {
  const first = loginFixture({ prepareFails: true });
  first.manager.start({ windowsLogin: true });
  await first.timers.state.timeout();
  assert.equal(first.manager.snapshot().status, "downloaded");
  assert.equal(first.state.attempted, "0.7.2");
  assert.equal(first.trace.length, 1);
  const next = loginFixture({ attempted: first.state.attempted });
  next.manager.start({ windowsLogin: true });
  await next.timers.state.timeout();
  assert.deepEqual(next.trace, []);
  assert.equal(await next.manager.install(), true);
  assert.deepEqual(next.fake.quitArgs, [true, true]);
});

test("Windows installer acknowledges the handoff while Vibe Halo is still running", { skip: process.platform !== "win32" }, async () => {
  const fs = require("node:fs");
  const os = require("node:os");
  const path = require("node:path");
  const { prepareWindowsLoginInstaller } = require("../src/windows-login-installer");
  const { compileWindowsLoginInstaller } = require("../scripts/build-windows-login-installer");
  const root = fs.mkdtempSync(path.join(os.tmpdir(), "vibe-halo-login-test-"));
  const helperPath = path.join(root, "helper.exe");
  let helper;
  try {
    compileWindowsLoginInstaller(helperPath);
    helper = await prepareWindowsLoginInstaller({ installer: path.join(root, "nonexistent-test-installer.exe"),
      sha512: "00".repeat(64), helperPath, stagingPath: path.join(root, "staged.exe") });
    await helper.arm();
  } finally {
    await helper?.cancel();
    fs.rmSync(root, { recursive: true, force: true });
  }
});
