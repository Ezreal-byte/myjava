package io.myjava.cli;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * MyJava One-Stop Packaging CLI:
 * <ul>
 *   <li>Builds a zero-dependency Fat JAR ({@code MyJavaStudio.jar})</li>
 *   <li>Generates a Windows {@code .ico} icon directly from the Prism-M vector mark</li>
 *   <li>Compiles a native GUI Windows {@code MyJavaStudio.exe} launcher (zero console window, low-memory JVM flags)</li>
 *   <li>Builds a standalone Windows {@code MyJavaStudio-Setup.exe} installer via built-in {@code iexpress.exe}</li>
 *   <li>Emits an Inno Setup {@code .iss} script and supports {@code jpackage} when a full JDK is installed</li>
 * </ul>
 */
public final class MyJavaPackager {
    private static final List<String> RUNTIME_MODULES = List.of(
            "myjava-gfx", "myjava-a11y", "myjava-platform", "myjava-ui", "myjava-demo"
    );

    public static void main(String[] args) throws Exception {
        String cmd = args.length > 0 ? args[0] : "package";
        Path root = findWorkspaceRoot();
        System.out.println("[MyJava CLI] Workspace: " + root);

        switch (cmd) {
            case "info" -> printInfo();
            case "build", "package" -> packageWindows(root, "package".equals(cmd));
            default -> {
                System.out.println("Usage: myjava [info | build | package]");
                System.exit(1);
            }
        }
    }

    private static void printInfo() {
        System.out.println("OS:   " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")");
        System.out.println("JDK:  " + System.getProperty("java.version") + " (" + System.getProperty("java.home") + ")");
        System.out.println("jpackage: " + Files.exists(Path.of(System.getProperty("java.home"), "bin", "jpackage.exe")));
        System.out.println("csc.exe:  " + Files.exists(Path.of("C:\\Windows\\Microsoft.NET\\Framework64\\v4.0.30319\\csc.exe")));
    }

    public static void packageWindows(Path root, boolean buildSetup) throws Exception {
        Path distDir = root.resolve("dist");
        Path appDir = distDir.resolve("MyJavaStudio");
        Path appSubDir = appDir.resolve("app");
        Files.createDirectories(appSubDir);

        // 1. Fat JAR
        Path fatJar = appSubDir.resolve("MyJavaStudio.jar");
        FatJarPackager.buildFatJar(root, RUNTIME_MODULES, "io.myjava.demo.ShowcaseApp", fatJar);
        System.out.printf("[MyJava CLI] Built Fat JAR: %s (%.1f KB)%n", fatJar, Files.size(fatJar) / 1024.0);

        // 2. Native .ico icon
        Path icoPath = appSubDir.resolve("myjava.ico");
        IconGenerator.generateIco(icoPath, 256);
        System.out.printf("[MyJava CLI] Generated Icon: %s (%.1f KB)%n", icoPath, Files.size(icoPath) / 1024.0);

        // 3. Native Windows GUI .exe launcher (via built-in .NET csc.exe)
        Path exePath = appDir.resolve("MyJavaStudio.exe");
        Path csc = Path.of("C:\\Windows\\Microsoft.NET\\Framework64\\v4.0.30319\\csc.exe");
        if (Files.exists(csc)) {
            compileNativeWinExe(csc, appDir, exePath, icoPath);
            System.out.printf("[MyJava CLI] Compiled Native EXE: %s (%.1f KB)%n", exePath, Files.size(exePath) / 1024.0);
        } else {
            System.out.println("[MyJava CLI] csc.exe not found; skipped native .exe launcher.");
        }

        // 4. Write Inno Setup .iss template for enterprise customization
        writeInnoScript(distDir.resolve("MyJavaStudio.iss"));

        // 5. Build standalone Windows Setup Installer via built-in iexpress.exe
        if (buildSetup && Files.exists(exePath)) {
            Path setupExe = distDir.resolve("MyJavaStudio-Setup.exe");
            buildIExpressInstaller(distDir, appDir, exePath, fatJar, icoPath, setupExe);
            if (Files.exists(setupExe)) {
                System.out.printf("[MyJava CLI] Built Windows Installer: %s (%.1f KB)%n", setupExe, Files.size(setupExe) / 1024.0);
            }
        }
    }

    private static void compileNativeWinExe(Path csc, Path workDir, Path exeOut, Path icoPath) throws Exception {
        String javaHomeEsc = System.getProperty("java.home").replace("\\", "\\\\");
        String csSource = """
                using System;
                using System.Diagnostics;
                using System.IO;
                using System.Windows.Forms;

                static class MyJavaLauncher {
                    [STAThread]
                    static void Main(string[] args) {
                        string baseDir = AppDomain.CurrentDomain.BaseDirectory;
                        string jarPath = Path.Combine(baseDir, "app", "MyJavaStudio.jar");
                        if (!File.Exists(jarPath)) {
                            jarPath = Path.Combine(baseDir, "MyJavaStudio.jar");
                        }
                        string javaw = FindJavaw(baseDir);
                        if (javaw == null) {
                            MessageBox.Show("JDK 25+ runtime (javaw.exe) not found.\\nPlease install JDK 25 LTS or bundle runtime\\\\bin\\\\javaw.exe.",
                                "MyJava Studio", MessageBoxButtons.OK, MessageBoxIcon.Error);
                            return;
                        }
                        string extra = args.Length > 0 ? " " + string.Join(" ", args) : "";
                        var psi = new ProcessStartInfo {
                            FileName = javaw,
                            Arguments = "--enable-native-access=ALL-UNNAMED -XX:+UseSerialGC -XX:+UseCompactObjectHeaders "
                                + "-Xms8m -Xmx48m -XX:MinHeapFreeRatio=5 -XX:MaxHeapFreeRatio=15 "
                                + "-XX:ReservedCodeCacheSize=24m -XX:TieredStopAtLevel=1 "
                                + "-Dmyjava.backend=auto -jar \\"" + jarPath + "\\"" + extra,
                            UseShellExecute = false,
                            CreateNoWindow = true,
                            WorkingDirectory = baseDir
                        };
                        Process.Start(psi);
                    }

                    static string FindJavaw(string baseDir) {
                        string bundled = Path.Combine(baseDir, "runtime", "bin", "javaw.exe");
                        if (File.Exists(bundled)) return bundled;
                        string javaHome = Environment.GetEnvironmentVariable("JAVA_HOME");
                        if (!string.IsNullOrEmpty(javaHome)) {
                            string p = Path.Combine(javaHome, "bin", "javaw.exe");
                            if (File.Exists(p)) return p;
                        }
                        string buildJdk = "%s\\\\bin\\\\javaw.exe";
                        if (File.Exists(buildJdk)) return buildJdk;
                        return "javaw.exe";
                    }
                }
                """.formatted(javaHomeEsc);

        Path srcFile = workDir.resolve("launcher_tmp.cs");
        Files.writeString(srcFile, csSource, StandardCharsets.UTF_8);
        try {
            Process p = new ProcessBuilder(
                    csc.toString(), "/nologo", "/optimize+", "/target:winexe",
                    "/win32icon:" + icoPath.toAbsolutePath(),
                    "/reference:System.Windows.Forms.dll",
                    "/out:" + exeOut.toAbsolutePath(),
                    srcFile.toAbsolutePath().toString()
            ).inheritIO().start();
            int rc = p.waitFor();
            if (rc != 0) throw new IllegalStateException("csc.exe failed with exit code " + rc);
        } finally {
            Files.deleteIfExists(srcFile);
        }
    }

    private static void buildIExpressInstaller(
            Path distDir, Path appDir, Path exePath, Path fatJar, Path icoPath, Path setupOut
    ) throws Exception {
        Path stage = distDir.resolve("_setup_stage");
        Files.createDirectories(stage);
        Files.copy(exePath, stage.resolve("MyJavaStudio.exe"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Files.copy(fatJar, stage.resolve("MyJavaStudio.jar"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Files.copy(icoPath, stage.resolve("myjava.ico"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        String installPs1 = """
                $ErrorActionPreference = 'Stop'
                $target = Join-Path $env:LOCALAPPDATA 'MyJavaStudio'
                $appSub = Join-Path $target 'app'
                New-Item -ItemType Directory -Force -Path $appSub | Out-Null
                Copy-Item -Force '.\\MyJavaStudio.exe' (Join-Path $target 'MyJavaStudio.exe')
                Copy-Item -Force '.\\MyJavaStudio.jar' (Join-Path $appSub 'MyJavaStudio.jar')
                Copy-Item -Force '.\\myjava.ico' (Join-Path $appSub 'myjava.ico')

                # Create Start Menu & Desktop shortcuts
                $wsh = New-Object -ComObject WScript.Shell
                foreach ($dir in @(
                    [Environment]::GetFolderPath('Desktop'),
                    (Join-Path $env:APPDATA 'Microsoft\\Windows\\Start Menu\\Programs')
                )) {
                    $lnk = $wsh.CreateShortcut((Join-Path $dir 'MyJava Studio.lnk'))
                    $lnk.TargetPath = Join-Path $target 'MyJavaStudio.exe'
                    $lnk.IconLocation = Join-Path $appSub 'myjava.ico'
                    $lnk.WorkingDirectory = $target
                    $lnk.Description = 'MyJava Pure Java 25 GPU Desktop Studio'
                    $lnk.Save()
                }

                # Create Uninstall script
                $uninst = "@echo off`r`nrd /s /q `"%LOCALAPPDATA%\\MyJavaStudio`"`r`ndel /q `"%USERPROFILE%\\Desktop\\MyJava Studio.lnk`" 2>nul`r`ndel /q `"%APPDATA%\\Microsoft\\Windows\\Start Menu\\Programs\\MyJava Studio.lnk`" 2>nul`r`n"
                Set-Content -Path (Join-Path $target 'Uninstall.cmd') -Value $uninst -Encoding ASCII

                # Launch installed app
                Start-Process -FilePath (Join-Path $target 'MyJavaStudio.exe')
                """;
        Files.writeString(stage.resolve("install.ps1"), installPs1, StandardCharsets.UTF_8);

        String sed = """
                [Version]
                Class=IEXPRESS
                SEDVersion=3
                [Options]
                PackagePurpose=InstallApp
                ShowInstallProgramWindow=1
                HideExtractAnimation=0
                UseLongFileName=1
                InsideCompressed=0
                CAB_FixedSize=0
                CAB_ResvCodeSigning=0
                RebootMode=N
                InstallPrompt=Install MyJava Studio (Pure Java 25 GPU Desktop Framework) to %%LOCALAPPDATA%%\\MyJavaStudio?
                DisplayLicense=
                FinishMessage=MyJava Studio has been installed successfully!
                TargetName=%s
                FriendlyName=MyJava Studio Setup
                AppLaunched=powershell.exe -NoProfile -ExecutionPolicy Bypass -File install.ps1
                PostInstallCmd=<None>
                AdminQuietInstCmd=
                UserQuietInstCmd=
                SourceFiles=SourceFiles
                [SourceFiles]
                SourceFiles0=%s
                [SourceFiles0]
                %%FILE0%%=
                %%FILE1%%=
                %%FILE2%%=
                %%FILE3%%=
                [Strings]
                FILE0="MyJavaStudio.exe"
                FILE1="MyJavaStudio.jar"
                FILE2="myjava.ico"
                FILE3="install.ps1"
                """.formatted(setupOut.toAbsolutePath(), stage.toAbsolutePath());

        Path sedFile = stage.resolve("setup.sed");
        Files.writeString(sedFile, sed.replace("\n", "\r\n"), StandardCharsets.ISO_8859_1);

        Process p = new ProcessBuilder("iexpress.exe", "/N", "/Q", sedFile.toAbsolutePath().toString())
                .inheritIO().start();
        p.waitFor();
        // Clean up temporary staging directory
        try (var stream = Files.walk(stage)) {
            stream.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                try { Files.deleteIfExists(path); } catch (IOException ignored) {}
            });
        }
    }

    private static void writeInnoScript(Path issPath) throws IOException {
        String iss = """
                [Setup]
                AppName=MyJava Studio
                AppVersion=0.1.0
                DefaultDirName={autopf}\\MyJavaStudio
                DefaultGroupName=MyJava Studio
                OutputBaseFilename=MyJavaStudio-InnoSetup
                SetupIconFile=MyJavaStudio\\app\\myjava.ico
                Compression=lzma2
                SolidCompression=yes

                [Files]
                Source: "MyJavaStudio\\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs

                [Icons]
                Name: "{group}\\MyJava Studio"; Filename: "{app}\\MyJavaStudio.exe"
                Name: "{commondesktop}\\MyJava Studio"; Filename: "{app}\\MyJavaStudio.exe"
                """;
        Files.writeString(issPath, iss, StandardCharsets.UTF_8);
    }

    private static Path findWorkspaceRoot() {
        Path cur = Path.of("").toAbsolutePath();
        while (cur != null) {
            if (Files.exists(cur.resolve("pom.xml")) && Files.isDirectory(cur.resolve("myjava-demo"))) {
                return cur;
            }
            cur = cur.getParent();
        }
        return Path.of("").toAbsolutePath();
    }
}
