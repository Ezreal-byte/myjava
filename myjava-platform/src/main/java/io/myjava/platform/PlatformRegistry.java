package io.myjava.platform;

import io.myjava.platform.headless.HeadlessPlatformBackend;
import io.myjava.platform.linux.LinuxPlatformBackend;
import io.myjava.platform.macos.MacOsPlatformBackend;
import io.myjava.platform.win32.Win32PlatformBackend;

import java.util.Locale;

/**
 * Auto-selects the appropriate {@link PlatformBackend} based on OS and {@code -Dmyjava.backend}.
 * Supported values for {@code -Dmyjava.backend}: {@code auto} (default), {@code gpu}, {@code cpu}, {@code headless}.
 */
public final class PlatformRegistry {
    private PlatformRegistry() {}

    public static PlatformBackend createDefault() {
        String prop = System.getProperty("myjava.backend", "auto").trim().toLowerCase(Locale.ROOT);
        if ("headless".equals(prop)) {
            return new HeadlessPlatformBackend();
        }
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            boolean forceCpu = "cpu".equals(prop);
            return new Win32PlatformBackend(forceCpu);
        }
        if (os.contains("mac") || os.contains("darwin")) {
            return new MacOsPlatformBackend();
        }
        if (os.contains("nux") || os.contains("nix")) {
            return new LinuxPlatformBackend();
        }
        return new HeadlessPlatformBackend();
    }
}
