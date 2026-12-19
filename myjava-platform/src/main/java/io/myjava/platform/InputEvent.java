package io.myjava.platform;

public sealed interface InputEvent {
    record MouseMove(float x, float y, KeyModifiers modifiers) implements InputEvent {}
    record MouseDown(float x, float y, MouseButton button, int clickCount, KeyModifiers modifiers) implements InputEvent {}
    record MouseUp(float x, float y, MouseButton button, KeyModifiers modifiers) implements InputEvent {}
    record MouseWheel(float x, float y, float deltaX, float deltaY, KeyModifiers modifiers) implements InputEvent {}
    record KeyDown(KeyCode key, KeyModifiers modifiers, boolean repeat) implements InputEvent {}
    record KeyUp(KeyCode key, KeyModifiers modifiers) implements InputEvent {}
    record CharInput(String text) implements InputEvent {}
    record WindowResize(float logicalWidth, float logicalHeight, float dpiScale) implements InputEvent {}
    record WindowFocus(boolean focused) implements InputEvent {}
    record WindowClose() implements InputEvent {}
}
