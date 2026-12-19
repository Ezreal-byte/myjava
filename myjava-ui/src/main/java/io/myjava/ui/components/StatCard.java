package io.myjava.ui.components;

import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.JustifyContent;

import java.util.function.Supplier;

public final class StatCard extends FlexBox {
    public StatCard(String label, Supplier<String> value, String delta, Badge.Variant deltaVariant, String subtitle) {
        super(FlexDirection.COLUMN);
        card();
        flexGrow(1f);
        padding(16f);
        gap(6f);

        FlexBox top = new FlexBox(FlexDirection.ROW)
                .widthFill()
                .align(AlignItems.CENTER)
                .justify(JustifyContent.SPACE_BETWEEN)
                .children(
                        new Text(label).small().muted(),
                        new Badge(delta).variant(deltaVariant)
                );
        children(top, new Text(value).title(), new Text(subtitle).small().secondary());
    }
}
