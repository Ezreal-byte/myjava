package io.myjava.ui.components;

import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.state.Signal;

public final class Pagination extends FlexBox {
    public Pagination(Signal<Integer> page, int totalPages) {
        super(FlexDirection.ROW);
        gap(6f);
        align(AlignItems.CENTER);

        int total = Math.max(1, totalPages);
        addChildInternal(new IconButton(Icon.Kind.CHEVRON_LEFT, "Previous page")
                .buttonSize(32f)
                .onClick(() -> page.update(p -> Math.max(1, (p == null ? 1 : p) - 1))));

        for (int i = 1; i <= Math.min(total, 6); i++) {
            final int pNum = i;
            addChildInternal(new Dynamic<>(() -> Integer.valueOf(pNum).equals(page.get()), active -> {
                Button b = new Button(String.valueOf(pNum)).compact().onClick(() -> page.set(pNum));
                return active ? b.primary() : b.secondary();
            }));
        }

        addChildInternal(new IconButton(Icon.Kind.CHEVRON_RIGHT, "Next page")
                .buttonSize(32f)
                .onClick(() -> page.update(p -> Math.min(total, (p == null ? 1 : p) + 1))));

        addChildInternal(new Text(() -> page.get() + " / " + total).small().muted());
    }
}
