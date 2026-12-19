package io.myjava.platform;

public record KeyModifiers(boolean ctrl, boolean shift, boolean alt, boolean meta) {
    public static final KeyModifiers NONE = new KeyModifiers(false, false, false, false);
    public static final KeyModifiers CTRL = new KeyModifiers(true, false, false, false);
    public static final KeyModifiers SHIFT = new KeyModifiers(false, true, false, false);
    public static final KeyModifiers ALT = new KeyModifiers(false, false, true, false);
}
