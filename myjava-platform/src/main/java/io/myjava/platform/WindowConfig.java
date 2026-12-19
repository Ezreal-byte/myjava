package io.myjava.platform;

public record WindowConfig(
        String title,
        int width,
        int height,
        int minWidth,
        int minHeight,
        boolean resizable,
        boolean customTitleBar
) {
    public static WindowConfig of(String title, int width, int height) {
        return new WindowConfig(title, width, height, 480, 320, true, false);
    }

    public static WindowConfig customChrome(String title, int width, int height) {
        return new WindowConfig(title, width, height, 480, 320, true, true);
    }
}
