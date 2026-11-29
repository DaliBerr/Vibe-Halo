"use strict";

const { execFileSync } = require("node:child_process");
const path = require("node:path");

const LOGIN_INSTALLER_FILENAME = "vibe-halo-login-installer.exe";

function compileWindowsLoginInstaller(outputPath) {
  const compiler = path.join(process.env.SystemRoot || "C:\\Windows", "Microsoft.NET", "Framework64", "v4.0.30319", "csc.exe");
  execFileSync(compiler, ["/nologo", "/target:winexe", "/platform:x64", "/optimize+",
    `/out:${outputPath}`, path.join(__dirname, "windows-login-installer.cs")], { windowsHide: true, stdio: "inherit" });
}

module.exports = function afterPack(context) {
  if (context.electronPlatformName === "win32") {
    compileWindowsLoginInstaller(path.join(context.appOutDir, "resources", LOGIN_INSTALLER_FILENAME));
  }
};
module.exports.compileWindowsLoginInstaller = compileWindowsLoginInstaller;
