"use strict";

const path = require("node:path");
const { spawn } = require("node:child_process");
const fs = require("node:fs/promises");

const LOGIN_INSTALLER_FILENAME = "vibe-halo-login-installer.exe";

async function prepareWindowsLoginInstaller({ installer, sha512, stagingPath,
  helperPath = path.join(process.resourcesPath, LOGIN_INSTALLER_FILENAME), executable = process.execPath, appPid = process.pid }) {
  if (!path.win32.isAbsolute(installer) || !path.win32.isAbsolute(executable) || !path.win32.isAbsolute(stagingPath)
      || !/^[a-f0-9]{128}$/.test(sha512) || !Number.isSafeInteger(appPid) || appPid < 1) {
    throw new Error("invalid-login-installer");
  }
  // Run a copy outside the installation so NSIS can replace its own resources.
  await fs.copyFile(helperPath, stagingPath);
  const child = spawn(stagingPath, [String(appPid), installer, sha512, executable], {
    detached: true,
    windowsHide: true,
    stdio: ["pipe", "pipe", "ignore"],
  });
  child.stdin.on("error", () => {});
  await new Promise((resolve, reject) => {
    child.once("error", reject);
    child.once("spawn", resolve);
  });
  return {
    cancel() {
      child.stdin.destroy();
      child.stdout.destroy();
      if (child.exitCode !== null || child.signalCode !== null) return Promise.resolve();
      return new Promise(resolve => {
        child.once("exit", resolve);
        if (!child.kill()) resolve();
      });
    },
    async arm() {
      await new Promise((resolve, reject) => {
        let output = "";
        const finish = error => {
          clearTimeout(timeout);
          child.off("exit", exited);
          child.stdout.off("data", read);
          child.stdin.off("error", finish);
          if (error) reject(error);
          else {
            child.stdin.end();
            resolve();
          }
        };
        const exited = () => finish(new Error("login-installer-exited"));
        const read = chunk => {
          output += chunk.toString("utf8");
          if (output.trim() === "armed") finish();
          else if (output.length > 32) finish(new Error("invalid-login-installer-response"));
        };
        const timeout = setTimeout(() => finish(new Error("login-installer-timeout")), 5000);
        if (child.exitCode !== null || child.signalCode !== null) return exited();
        child.once("exit", exited);
        child.stdin.once("error", finish);
        child.stdout.on("data", read);
        child.stdin.write("install\r\n");
      });
    },
    detach() {
      child.stdout.destroy();
      child.unref();
    },
  };
}

module.exports = { LOGIN_INSTALLER_FILENAME, prepareWindowsLoginInstaller };
