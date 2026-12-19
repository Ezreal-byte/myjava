package io.myjava.cli;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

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
            case "build" -> packageWindows(root, false, false);
            case "package" -> packageWindows(root, true, false);
            case "package-full" -> packageWindows(root, true, true);
            default -> {
                System.out.println("Usage: myjava [info | build | package | package-full]");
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

    public static void packageWindows(Path root, boolean buildSetup, boolean bundleJre) throws Exception {
        Path distDir = root.resolve("dist");
        Path appDir = distDir.resolve(bundleJre ? "MyJavaStudio-Full" : "MyJavaStudio");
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

        // 3. Optional bundled minimal JRE 25 (jlink java.base when available, else pruned runtime)
        Path runtimeDir = appDir.resolve("runtime");
        if (bundleJre) {
            prepareBundledRuntime(runtimeDir);
            long rtBytes = directorySize(runtimeDir);
            System.out.printf("[MyJava CLI] Bundled Minimal JRE 25: %s (%.2f MB uncompressed)%n",
                    runtimeDir, rtBytes / (1024.0 * 1024.0));
        }

        // 4. Native Windows GUI .exe launcher (via built-in .NET csc.exe)
        Path exePath = appDir.resolve("MyJavaStudio.exe");
        Path csc = Path.of("C:\\Windows\\Microsoft.NET\\Framework64\\v4.0.30319\\csc.exe");
        if (Files.exists(csc)) {
            compileNativeWinExe(csc, appDir, exePath, icoPath);
            System.out.printf("[MyJava CLI] Compiled Native EXE: %s (%.1f KB)%n", exePath, Files.size(exePath) / 1024.0);
        } else {
            System.out.println("[MyJava CLI] csc.exe not found; skipped native .exe launcher.");
        }

        // 5. Write Inno Setup .iss template for enterprise customization
        writeInnoScript(distDir.resolve("MyJavaStudio.iss"));

        // 6. Build standalone Windows Setup Installer via built-in iexpress.exe
        if (buildSetup && Files.exists(exePath)) {
            Path setupExe = distDir.resolve(bundleJre ? "MyJavaStudio-Setup-Full.exe" : "MyJavaStudio-Setup.exe");
            buildIExpressInstaller(distDir, appDir, exePath, fatJar, icoPath, bundleJre ? runtimeDir : null, setupExe);
            if (Files.exists(setupExe)) {
                double sizeMb = Files.size(setupExe) / (1024.0 * 1024.0);
                if (sizeMb >= 1.0) {
                    System.out.printf("[MyJava CLI] Built Windows Installer: %s (%.2f MB)%n", setupExe, sizeMb);
                } else {
                    System.out.printf("[MyJava CLI] Built Windows Installer: %s (%.1f KB)%n", setupExe, Files.size(setupExe) / 1024.0);
                }
            }
        }
    }

    private static void prepareBundledRuntime(Path targetRuntime) throws Exception {
        deleteTree(targetRuntime);
        Path javaHome = Path.of(System.getProperty("java.home"));
        Path jlink = javaHome.resolve("bin").resolve("jlink.exe");
        Path jmods = javaHome.resolve("jmods");
        if (Files.exists(jlink) && Files.isDirectory(jmods)) {
            System.out.println("[MyJava CLI] Running jlink --add-modules java.base ...");
            Process p = new ProcessBuilder(
                    jlink.toString(),
                    "--module-path", jmods.toString(),
                    "--add-modules", "java.base",
                    "--strip-debug",
                    "--no-man-pages",
                    "--no-header-files",
                    "--compress=zip-9",
                    "--output", targetRuntime.toAbsolutePath().toString()
            ).inheritIO().start();
            int rc = p.waitFor();
            if (rc == 0 && Files.exists(targetRuntime.resolve("bin").resolve("javaw.exe"))) {
                return;
            }
            deleteTree(targetRuntime);
        }

        // Fallback for nomod JDK/JBR: prune to minimal java.base-only runtime (no CDS .jsa, no AWT/Swing/Font/JCEF, no ct.sym)
        System.out.println("[MyJava CLI] jmods not present in JAVA_HOME; assembling pruned JRE 25 (java.base core)...");
        Path binOut = targetRuntime.resolve("bin");
        Path serverOut = binOut.resolve("server");
        Path libOut = targetRuntime.resolve("lib");
        Files.createDirectories(serverOut);
        Files.createDirectories(libOut);

        // Copy jvm.dll only (skip 63.6 MB classes*.jsa CDS archives)
        Files.copy(javaHome.resolve("bin").resolve("server").resolve("jvm.dll"),
                serverOut.resolve("jvm.dll"), StandardCopyOption.REPLACE_EXISTING);

        // Copy minimal java.base & MSVC CRT binaries (skip AWT/Swing/Font/Media/Debugger/Dev tools)
        Set<String> coreBin = Set.of(
                "javaw.exe", "java.dll", "jli.dll", "jimage.dll", "verify.dll", "zip.dll",
                "nio.dll", "net.dll", "syslookup.dll", "fallbackLinker.dll",
                "vcruntime140.dll", "vcruntime140_1.dll", "msvcp140.dll", "ucrtbase.dll"
        );
        try (var stream = Files.list(javaHome.resolve("bin"))) {
            for (Path f : stream.toList()) {
                if (!Files.isRegularFile(f)) continue;
                String name = f.getFileName().toString().toLowerCase();
                if (coreBin.contains(name) || (name.startsWith("api-ms-win-") && name.endsWith(".dll"))) {
                    Files.copy(f, binOut.resolve(f.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }

        // Copy essential lib files (skip ct.sym, jvm.lib, jrt-fs.jar, font configs)
        for (String lf : List.of("modules", "jvm.cfg", "tzdb.dat", "tzmappings")) {
            Path src = javaHome.resolve("lib").resolve(lf);
            if (Files.exists(src)) {
                Files.copy(src, libOut.resolve(lf), StandardCopyOption.REPLACE_EXISTING);
            }
        }

        // Copy conf/
        Path confSrc = javaHome.resolve("conf");
        if (Files.isDirectory(confSrc)) {
            copyTree(confSrc, targetRuntime.resolve("conf"));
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
            Path distDir, Path appDir, Path exePath, Path fatJar, Path icoPath, Path runtimeDir, Path setupOut
    ) throws Exception {
        Path stage = distDir.resolve("_setup_stage");
        deleteTree(stage);
        Files.createDirectories(stage);
        Files.copy(exePath, stage.resolve("MyJavaStudio.exe"), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(fatJar, stage.resolve("MyJavaStudio.jar"), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(icoPath, stage.resolve("myjava.ico"), StandardCopyOption.REPLACE_EXISTING);

        boolean hasRuntime = runtimeDir != null && Files.isDirectory(runtimeDir);
        if (hasRuntime) {
            Path rtZip = stage.resolve("runtime.zip");
            zipDirectory(runtimeDir, rtZip);
            System.out.printf("[MyJava CLI] Compressed Bundled JRE Archive: %.2f MB%n",
                    Files.size(rtZip) / (1024.0 * 1024.0));
        }

        String runtimeExtractBlock = hasRuntime ? """
                $rtTarget = Join-Path $target 'runtime'
                if (Test-Path $rtTarget) { Remove-Item -Recurse -Force $rtTarget }
                Add-Type -AssemblyName System.IO.Compression.FileSystem
                [System.IO.Compression.ZipFile]::ExtractToDirectory((Resolve-Path '.\\runtime.zip').Path, $rtTarget)
                """ : "";

        String installPs1 = """
                $ErrorActionPreference = 'Stop'
                $target = Join-Path $env:LOCALAPPDATA 'MyJavaStudio'
                $appSub = Join-Path $target 'app'
                New-Item -ItemType Directory -Force -Path $appSub | Out-Null
                Copy-Item -Force '.\\MyJavaStudio.exe' (Join-Path $target 'MyJavaStudio.exe')
                Copy-Item -Force '.\\MyJavaStudio.jar' (Join-Path $appSub 'MyJavaStudio.jar')
                Copy-Item -Force '.\\myjava.ico' (Join-Path $appSub 'myjava.ico')
                """ + runtimeExtractBlock + """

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

        String extraFileRef = hasRuntime ? "%FILE4%=\n" : "";
        String extraFileDef = hasRuntime ? "FILE4=\"runtime.zip\"\n" : "";
        String friendly = hasRuntime ? "MyJava Studio Setup (Standalone JRE 25 Included)" : "MyJava Studio Setup";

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
                FriendlyName=%s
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
                %s[Strings]
                FILE0="MyJavaStudio.exe"
                FILE1="MyJavaStudio.jar"
                FILE2="myjava.ico"
                FILE3="install.ps1"
                %s""".formatted(setupOut.toAbsolutePath(), friendly, stage.toAbsolutePath(), extraFileRef, extraFileDef);

        Path sedFile = stage.resolve("setup.sed");
        Files.writeString(sedFile, sed.replace("\n", "\r\n"), StandardCharsets.ISO_8859_1);

        Process p = new ProcessBuilder("iexpress.exe", "/N", "/Q", sedFile.toAbsolutePath().toString())
                .inheritIO().start();
        p.waitFor();
        deleteTree(stage);
    }

    private static void zipDirectory(Path sourceDir, Path zipFile) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFile))) {
            zos.setLevel(Deflater.BEST_COMPRESSION);
            byte[] buf = new byte[65536];
            try (var stream = Files.walk(sourceDir)) {
                for (Path p : stream.toList()) {
                    if (!Files.isRegularFile(p)) continue;
                    String entryName = sourceDir.relativize(p).toString().replace('\\', '/');
                    zos.putNextEntry(new ZipEntry(entryName));
                    try (InputStream in = Files.newInputStream(p)) {
                        int n;
                        while ((n = in.read(buf)) > 0) zos.write(buf, 0, n);
                    }
                    zos.closeEntry();
                }
            }
        }
    }

    private static void copyTree(Path src, Path dst) throws IOException {
        try (var stream = Files.walk(src)) {
            for (Path p : stream.toList()) {
                Path target = dst.resolve(src.relativize(p));
                if (Files.isDirectory(p)) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(p, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void deleteTree(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        try (var stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(path -> {
                try { Files.deleteIfExists(path); } catch (IOException ignored) {}
            });
        }
    }

    private static long directorySize(Path dir) throws IOException {
        try (var stream = Files.walk(dir)) {
            return stream.filter(Files::isRegularFile).mapToLong(p -> {
                try { return Files.size(p); } catch (IOException e) { return 0L; }
            }).sum();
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
