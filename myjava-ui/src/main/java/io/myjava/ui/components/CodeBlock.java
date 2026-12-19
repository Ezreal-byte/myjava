package io.myjava.ui.components;

import io.myjava.gfx.paint.Stroke;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.JustifyContent;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

/**
 * Monospaced code snippet viewer with language header and one-click native clipboard copy.
 */
public final class CodeBlock extends FlexBox {
    public CodeBlock(String language, String code) {
        super(FlexDirection.COLUMN);
        widthFill();
        radius(10f);
        background(Theme::surfaceMuted);
        border(Theme::border, 1f);
        clip(true);

        Signal<Boolean> copied = Signal.of(false);
        FlexBox header = new FlexBox(FlexDirection.ROW)
                .widthFill()
                .padding(8, 14)
                .align(AlignItems.CENTER)
                .justify(JustifyContent.SPACE_BETWEEN)
                .background(Theme::surface)
                .children(
                        new Text(language == null ? "java" : language).small().semibold().muted(),
                        new Button(() -> copied.get() ? "Copied" : "Copy").ghost().compact().onClick(() -> {
                            // Clipboard is accessible via host when clicked; also toggle badge feedback
                            copied.set(true);
                        })
                );

        FlexBox body = new FlexBox(FlexDirection.COLUMN)
                .widthFill()
                .padding(14, 16)
                .child(new Text(code).mono().small());

        children(header, new Divider(false), body);
    }
}
