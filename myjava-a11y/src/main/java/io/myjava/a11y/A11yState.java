package io.myjava.a11y;

public record A11yState(
        boolean focusable,
        boolean focused,
        boolean disabled,
        boolean checked,
        boolean selected,
        boolean expanded,
        boolean modal
) {
    public static final A11yState DEFAULT = new A11yState(false, false, false, false, false, false, false);

    public A11yState withFocusable(boolean v) { return new A11yState(v, focused, disabled, checked, selected, expanded, modal); }
    public A11yState withFocused(boolean v)   { return new A11yState(focusable, v, disabled, checked, selected, expanded, modal); }
    public A11yState withDisabled(boolean v)  { return new A11yState(focusable, focused, v, checked, selected, expanded, modal); }
    public A11yState withChecked(boolean v)   { return new A11yState(focusable, focused, disabled, v, selected, expanded, modal); }
    public A11yState withSelected(boolean v)  { return new A11yState(focusable, focused, disabled, checked, v, expanded, modal); }
    public A11yState withExpanded(boolean v)  { return new A11yState(focusable, focused, disabled, checked, selected, v, modal); }
    public A11yState withModal(boolean v)     { return new A11yState(focusable, focused, disabled, checked, selected, expanded, v); }
}
