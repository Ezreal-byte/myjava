package io.myjava.ui.components;

import io.myjava.gfx.paint.Color;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.theme.Theme;

public final class Alert extends FlexBox {
    public enum Tone { INFO, SUCCESS, WARNING, DANGER }

    public Alert(Tone tone, String title, String message) {
        super(FlexDirection.ROW);
        widthFill();
        padding(12, 16);
        gap(12f);
        radius(10f);
        align(AlignItems.START);
        background(t -> bgFor(t, tone));
        border(t -> fgFor(t, tone).withAlpha(0.32f), 1f);

        Icon.Kind icon = switch (tone) {
            case SUCCESS -> Icon.Kind.CHECK;
            case WARNING -> Icon.Kind.WARNING;
            case DANGER -> Icon.Kind.ERROR;
            case INFO -> Icon.Kind.INFO;
        };
        addChildInternal(new Icon(icon, 18f).color(t -> fgFor(t, tone)));
        addChildInternal(new FlexBox(FlexDirection.COLUMN).flexGrow(1f).gap(3f).children(
                new Text(title).semibold().color(t -> fgFor(t, tone)),
                new Text(message).small().secondary()
        ));
    }

    private static Color bgFor(Theme t, Tone tone) {
        return switch (tone) {
            case SUCCESS -> t.successSoft();
            case WARNING -> t.warningSoft();
            case DANGER -> t.dangerSoft();
            case INFO -> t.primarySoft();
        };
    }

    private static Color fgFor(Theme t, Tone tone) {
        return switch (tone) {
            case SUCCESS -> t.success();
            case WARNING -> t.warning();
            case DANGER -> t.danger();
            case INFO -> t.primary();
        };
    }
}
