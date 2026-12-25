/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.gui.screens;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.tabs.TabScreen;
import meteordevelopment.meteorclient.gui.tabs.Tabs;
import meteordevelopment.meteorclient.gui.utils.Cell;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WContainer;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.gui.widgets.input.WTextBox;
import meteordevelopment.meteorclient.systems.config.Config;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static meteordevelopment.meteorclient.utils.Utils.getWindowHeight;
import static meteordevelopment.meteorclient.utils.Utils.getWindowWidth;

public class NeptuneClickGuiScreen extends TabScreen {
    private CategoryGrid categoryGrid;
    private WTextBox searchBox;

    public NeptuneClickGuiScreen(GuiTheme theme) {
        super(theme, Tabs.get().getFirst());
    }

    public static void open(GuiTheme theme) {
        NeptuneClickGuiScreen screen = new NeptuneClickGuiScreen(theme);
        screen.addDirect(theme.topBar()).top().centerX();
        MeteorClient.mc.gui.setScreen(screen);
    }

    @Override
    public void initWidgets() {
        searchBox = theme.textBox("", "Search modules...");
        searchBox.minWidth = 190;
        searchBox.action = () -> {
            if (categoryGrid != null) categoryGrid.refresh(searchBox.get());
        };
        addDirect(searchBox).top().right().padTop(8).padRight(8);

        categoryGrid = add(new CategoryGrid()).widget();
    }

    @Override
    public boolean toClipboard() {
        return false;
    }

    @Override
    public boolean fromClipboard() {
        return false;
    }

    private final class CategoryIcon extends WWidget {
        private final ItemStack item;

        private CategoryIcon(ItemStack item) {
            this.item = item.copy();
        }

        @Override
        protected void onCalculateSize() {
            width = theme.scale(16);
            height = theme.scale(16);
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            renderer.post(() -> renderer.item(item, (int) x, (int) y, (float) theme.scale(1), true));
        }
    }

    private final class CategoryGrid extends WContainer {
        private final List<WWindow> windows = new ArrayList<>();
        private String filter = "";

        private void refresh(String query) {
            filter = query.trim().toLowerCase(Locale.ROOT);
            clear();
            windows.clear();
            init();
            invalidate();
            NeptuneClickGuiScreen.this.invalidate();
        }

        private boolean matchesSearch(Module module) {
            if (filter.isEmpty()) return true;

            if (module.title.toLowerCase(Locale.ROOT).contains(filter)
                || module.name.toLowerCase(Locale.ROOT).contains(filter)
                || module.description.toLowerCase(Locale.ROOT).contains(filter)) return true;

            for (String alias : module.aliases) {
                if (alias.toLowerCase(Locale.ROOT).contains(filter)) return true;
            }

            return false;
        }

        @Override
        public void init() {
            for (Category category : Modules.loopCategories()) {
                List<Module> modules = new ArrayList<>();
                for (Module module : Modules.get().getGroup(category)) {
                    if (!Config.get().hiddenModules.get().contains(module) && matchesSearch(module)) {
                        modules.add(module);
                    }
                }
                if (modules.isEmpty()) continue;

                WWidget icon = theme.categoryIcons() && !category.icon.get().isEmpty()
                    ? new CategoryIcon(category.icon.get()) : null;
                WWindow panel = theme.window(icon, category.name);
                panel.id = "neptune-clickgui-" + category.name;
                panel.padding = 0;
                panel.spacing = 0;
                panel.minWidth = theme.scale(184);
                panel.view.maxHeight = getWindowHeight() - theme.scale(112);
                panel.view.scrollOnlyWhenMouseOver = true;
                panel.view.hasScrollBar = true;
                panel.view.spacing = 0;

                for (Module module : modules) {
                    panel.add(theme.module(module)).expandX();
                }

                windows.add(panel);
                add(panel);
            }
        }

        @Override
        protected void onCalculateWidgetPositions() {
            double pad = theme.scale(7);
            double minColumnWidth = theme.scale(198);
            int columns = Math.max(1, Math.min(5, (int) ((getWindowWidth() - pad) / minColumnWidth)));
            double columnWidth = (getWindowWidth() - pad * (columns + 1)) / columns;
            double[] columnHeights = new double[columns];

            for (Cell<?> cell : cells) {
                WWindow window = (WWindow) cell.widget();
                var config = theme.getWindowConfig(window.id);

                // Keep user-positioned panels where they were dragged.
                // Only panels without saved coordinates participate in auto-layout.
                if (config.x != -1 && config.y != -1) {
                    cell.x = config.x;
                    cell.y = config.y;
                    cell.width = columnWidth;
                    cell.height = window.height;
                    cell.alignWidget();
                    continue;
                }

                int column = 0;
                for (int i = 1; i < columns; i++) {
                    if (columnHeights[i] < columnHeights[column]) column = i;
                }

                cell.x = pad + column * (columnWidth + pad);
                cell.y = theme.scale(34) + pad + columnHeights[column];
                cell.width = columnWidth;
                cell.height = window.height;
                cell.alignWidget();

                columnHeights[column] += cell.height + pad;
            }
        }
    }
}
