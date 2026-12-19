package io.myjava.platform;

public enum KeyCode {
    UNKNOWN,
    ENTER,
    ESCAPE,
    TAB,
    BACKSPACE,
    DELETE,
    SPACE,
    LEFT,
    RIGHT,
    UP,
    DOWN,
    HOME,
    END,
    PAGE_UP,
    PAGE_DOWN,
    A, B, C, D, E, F, G, H, I, J, K, L, M,
    N, O, P, Q, R, S, T, U, V, W, X, Y, Z,
    DIGIT_0, DIGIT_1, DIGIT_2, DIGIT_3, DIGIT_4,
    DIGIT_5, DIGIT_6, DIGIT_7, DIGIT_8, DIGIT_9,
    F1, F2, F3, F4, F5, F6, F7, F8, F9, F10, F11, F12;

    public static KeyCode fromWin32Vk(int vk) {
        if (vk >= 'A' && vk <= 'Z') {
            return values()[A.ordinal() + (vk - 'A')];
        }
        if (vk >= '0' && vk <= '9') {
            return values()[DIGIT_0.ordinal() + (vk - '0')];
        }
        if (vk >= 0x70 && vk <= 0x7B) {
            return values()[F1.ordinal() + (vk - 0x70)];
        }
        return switch (vk) {
            case 0x0D -> ENTER;
            case 0x1B -> ESCAPE;
            case 0x09 -> TAB;
            case 0x08 -> BACKSPACE;
            case 0x2E -> DELETE;
            case 0x20 -> SPACE;
            case 0x25 -> LEFT;
            case 0x27 -> RIGHT;
            case 0x26 -> UP;
            case 0x28 -> DOWN;
            case 0x24 -> HOME;
            case 0x23 -> END;
            case 0x21 -> PAGE_UP;
            case 0x22 -> PAGE_DOWN;
            default -> UNKNOWN;
        };
    }
}
