package io.myjava.ui.components;

import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

/**
 * Search box combining a leading search icon, {@link TextInput}, and one-click clear button.
 */
public final class SearchInput extends FlexBox {
    public SearchInput(Signal<String> query, String placeholder) {
        super(FlexDirection.ROW);
        widthFill();
        padding(0, 8, 0, 10);
        gap(6f);
        align(AlignItems.CENTER);
        radius(10f);
        background(Theme::surface);
        border(Theme::border, 1f);

        addChildInternal(new Icon(Icon.Kind.SEARCH, 16f).color(Theme::textMuted));
        TextInput ti = new TextInput(query).placeholder(placeholder);
        ti.flexGrow(1f);
        addChildInternal(ti);
        addChildInternal(new IconButton(Icon.Kind.CLOSE, "Clear search")
                .buttonSize(26f)
                .onClick(() -> query.set("")));
    }
}
