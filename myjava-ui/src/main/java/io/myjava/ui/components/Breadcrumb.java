package io.myjava.ui.components;

import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;

import java.util.List;
import java.util.function.Consumer;

public final class Breadcrumb extends FlexBox {
    public Breadcrumb(List<String> segments, Consumer<Integer> onClick) {
        super(FlexDirection.ROW);
        gap(6f);
        align(AlignItems.CENTER);
        for (int i = 0; i < segments.size(); i++) {
            final int idx = i;
            boolean last = (i == segments.size() - 1);
            if (last) {
                addChildInternal(new Text(segments.get(i)).small().semibold());
            } else {
                addChildInternal(new Button(segments.get(i)).ghost().compact()
                        .onClick(() -> { if (onClick != null) onClick.accept(idx); }));
                addChildInternal(new Icon(Icon.Kind.CHEVRON_RIGHT, 12f));
            }
        }
    }
}
