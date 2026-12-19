package io.myjava.ui.components;

import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.theme.Theme;

public final class ButtonGroup extends FlexBox {
    public ButtonGroup(UiNode... buttons) {
        super(FlexDirection.ROW);
        padding(3f);
        gap(4f);
        radius(10f);
        align(AlignItems.CENTER);
        background(Theme::surfaceMuted);
        border(Theme::border, 1f);
        children(buttons);
    }
}
