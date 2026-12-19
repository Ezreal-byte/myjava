package io.myjava.ui.components;

import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.JustifyContent;
import io.myjava.ui.theme.Theme;

public final class EmptyState extends FlexBox {
    public EmptyState(Icon.Kind icon, String title, String description, UiNode action) {
        super(FlexDirection.COLUMN);
        widthFill();
        padding(32, 24);
        gap(10f);
        radius(12f);
        align(AlignItems.CENTER);
        justify(JustifyContent.CENTER);
        background(Theme::surfaceMuted);
        border(Theme::border, 1f);

        addChildInternal(new Icon(icon, 36f).color(Theme::textMuted));
        addChildInternal(new Text(title).heading());
        addChildInternal(new Text(description).small().muted());
        if (action != null) {
            addChildInternal(new Spacer(4f));
            addChildInternal(action);
        }
    }
}
