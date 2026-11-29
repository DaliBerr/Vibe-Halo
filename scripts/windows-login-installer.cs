using System;
using System.Diagnostics;
using System.IO;
using System.Security.Cryptography;

internal static class WindowsLoginInstaller
{
    private static int Main(string[] args)
    {
        int appPid;
        if (args.Length != 4 || !int.TryParse(args[0], out appPid) || appPid < 1) return 1;

        try
        {
            if (Console.ReadLine() != "install") return 1;
            using (var app = Process.GetProcessById(appPid))
            {
                // Acquire the handle before the parent can exit.
                var handle = app.Handle;
                Console.WriteLine("armed");
                Console.Out.Flush();
                if (!app.WaitForExit(60000)) return 1;
            }

            try
            {
                return Install(args[1], args[2]);
            }
            finally
            {
                // Relaunch from the installed path after success or failure. This
                // is a regular launch and cannot trigger another sign-in install.
                using (Process.Start(new ProcessStartInfo(args[3])
                {
                    UseShellExecute = false,
                    CreateNoWindow = true,
                })) { }
            }
        }
        catch
        {
            return 1;
        }
    }

    private static int Install(string installerPath, string expectedHash)
    {
        using (var installer = File.Open(installerPath, FileMode.Open, FileAccess.Read, FileShare.Read))
        using (var sha512 = SHA512.Create())
        {
            var digest = BitConverter.ToString(sha512.ComputeHash(installer)).Replace("-", "");
            if (!String.Equals(digest, expectedHash, StringComparison.OrdinalIgnoreCase)) return 1;
            using (var process = Process.Start(new ProcessStartInfo(installerPath, "--updated /S")
            {
                UseShellExecute = true,
                WindowStyle = ProcessWindowStyle.Hidden,
            }))
            {
                process.WaitForExit();
                return process.ExitCode;
            }
        }
    }
}
