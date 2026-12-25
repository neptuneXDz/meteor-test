/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.gui.themes.meteor.widgets;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;

public class WMeteorWindow extends WWindow implements MeteorWidget {
    public WMeteorWindow(WWidget icon, String title) {
        super(icon, title);
    }

    @Override
    protected WHeader header(WWidget icon) {
        return new WMeteorHeader(icon);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        if (expanded || animProgress > 0) {
            renderer.quad(x, y + header.height, width, height - header.height,
                new meteordevelopment.meteorclient.utils.render.color.Color(19, 17, 29, 238));
        }
        var outline = new meteordevelopment.meteorclient.utils.render.color.Color(125, 78, 158, 105);
        double outlineWidth = theme().scale(1);
        renderer.quad(x, y, width, outlineWidth, outline);
        renderer.quad(x, y + height - outlineWidth, width, outlineWidth, outline);
        renderer.quad(x, y, outlineWidth, height, outline);
        renderer.quad(x + width - outlineWidth, y, outlineWidth, height, outline);
    }

    private class WMeteorHeader extends WHeader {
        public WMeteorHeader(WWidget icon) {
            super(icon);
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            renderer.quad(x, y, width, height, new meteordevelopment.meteorclient.utils.render.color.Color(225, 75, 168), theme().accentColor.get());
        }
    }
}
