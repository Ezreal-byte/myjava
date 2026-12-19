package io.myjava.ui.components;

import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;

import java.util.function.Supplier;

public final class FormField extends FlexBox {
    public FormField(String label, boolean required, UiNode control, Supplier<String> hintOrError, Supplier<Boolean> hasError) {
        super(FlexDirection.COLUMN);
        widthFill();
        gap(6f);

        FlexBox labelRow = new FlexBox(FlexDirection.ROW)
                .gap(4f)
                .align(AlignItems.CENTER)
                .child(new Text(label).small().semibold().secondary());
        if (required) {
            labelRow.child(new Text("*").small().bold().danger());
        }
        addChildInternal(labelRow);
        addChildInternal(control);

        if (hintOrError != null) {
            addChildInternal(new Text(() -> {
                String msg = hintOrError.get();
                return msg == null ? "" : msg;
            }).small().color(t -> Boolean.TRUE.equals(hasError != null ? hasError.get() : false)
                    ? t.danger() : t.textMuted()));
        }
    }
}
