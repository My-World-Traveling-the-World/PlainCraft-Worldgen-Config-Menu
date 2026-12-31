package local.plaincraftcreateworldrow;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import local.plaincraftcreateworldrow.CreationLayout.Box;
import local.plaincraftworldgenmenu.MenuArt;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_4264;
import net.minecraft.class_525;
import net.minecraft.class_5676;
import net.minecraft.class_7842;
import net.minecraft.class_8087;
import net.minecraft.class_8089;

/** Per-screen layout. The screen and its tabs retain ownership of all controls. */
public final class CreationMenu {
    public interface TabBar {
        void plaincraft$placeTabs(int left, int top, int width, int height);
    }

    private enum Module {
        ROAD("road", "道路配置", 0xffffc282),
        WALL("wall", "长城配置", 0xffefab88),
        RIVER("river", "河流配置", 0xff82dded),
        TREE("tree", "巨树森林", 0xffc5df90),
        AUTO("auto", "自动调优", 0xff92d6d2),
        TERRAIN("terrain", "世界生成", 0xffc3d8fa),
        CHUNK("chunk", "区块预生成", 0xffc3bafa);

        final String art;
        final String label;
        final int accent;

        Module(String art, String label, int accent) {
            this.art = art;
            this.label = label;
            this.accent = accent;
        }

        static Module identify(class_2561 message) {
            return switch (key(message)) {
                case "gui.roadweaver.config_button" -> ROAD;
                case "text.plaincraft_great_wall.configButton" -> WALL;
                case "plaincraft.streams.config_button" -> RIVER;
                default -> switch (message.getString()) {
                    case "道路配置", "RoadWeaver 配置", "RoadWeaver Config" -> ROAD;
                    case "长城配置", "Great Wall config" -> WALL;
                    case "河流配置", "河流重塑设置", "Streams Reflowing Settings" -> RIVER;
                    case "巨树森林", "巨树生成配置", "巨树配置" -> TREE;
                    case "自动调优", "自动调优配置" -> AUTO;
                    case "世界生成", "世界生成配置" -> TERRAIN;
                    case "区块预生成", "区块预生成配置" -> CHUNK;
                    default -> null;
                };
            };
        }
    }

    private static String key(class_2561 message) {
        return message.method_10851() instanceof class_2588 translation ? translation.method_11022() : "";
    }

    private record Placement(class_339 widget, Box box, Module module) {}

    private final List<class_339> widgets = new ArrayList<>();
    private final List<Placement> placements = new ArrayList<>();
    private CreationLayout layout;
    private CreationLayout.Game game;
    private class_8087 tab;
    private class_339 createButton;
    private class_339 cancelButton;
    private class_364 lastFocus;
    private int width;
    private int height;
    private int offset;
    private int maxOffset;
    private String previousCover = "scene-4";
    private String cover = "scene-4";
    private long coverChanged;

    public void render(class_525 screen, class_8089 tabs, class_8087 selected, class_332 graphics, int mouseX, int mouseY) {
        if (selected != tab || width != screen.field_22789 || height != screen.field_22790 || controlsChanged(screen)) {
            rebuild(screen, selected);
        }
        Box bar = layout.tabs(tabs.method_25396().size(), width);
        if (tabs instanceof TabBar strip) {
            strip.plaincraft$placeTabs(bar.x(), bar.y(), bar.width(), bar.height());
        }
        // Returning from a child screen reruns vanilla repositionElements even
        // when the dimensions, tab and every widget instance are unchanged.
        if (createButton != null) {
            place(createButton, layout.create);
        }
        if (cancelButton != null) {
            place(cancelButton, layout.cancel);
        }
        followFocus(screen.method_25399());
        Module selectedArt = position(mouseX, mouseY);
        MenuArt.scene(graphics, width, height, 4);
        Box frame = layout.frame;
        MenuArt.panel(graphics, frame.x(), frame.y(), frame.width(), frame.height(), MenuArt.GOLD);
        drawHeader(graphics, screen.method_25440().getString(), bar, selectedArt);
        if (game != null) {
            Box basics = game.basics();
            int folderY = basics.bottom() - 10;
            String folder = "存档文件夹　" + screen.method_48657().method_49703();
            if (folderY >= offset && folderY + 10 <= offset + layout.body.height()) {
                MenuArt.icon(graphics, "folder-open", basics.x(), layout.body.y() + folderY - offset, 10, MenuArt.FAINT);
                bodyText(graphics, folder, basics.x() + 13, folderY, basics.width() - 13, MenuArt.FAINT);
            }
            if (game.rows() > 0) {
                Box modules = game.modules();
                bodyText(graphics, "世界配置", modules.x(), modules.y() - 10 - layout.gap, modules.width(), MenuArt.GOLD);
            }
        }
        int divider = layout.body.bottom() + layout.padding;
        graphics.method_25294(frame.x() + 1, divider, frame.right() - 1, divider + 1, 0x47e9d6ae);
        if (maxOffset > 0) {
            int track = layout.body.height();
            int thumb = Math.max(9, track * track / (track + maxOffset));
            int top = layout.body.y() + (track - thumb) * offset / maxOffset;
            graphics.method_25294(frame.right() - 4, top, frame.right() - 2, top + thumb, MenuArt.GOLD);
        }
    }

    private void drawHeader(class_332 graphics, String title, Box bar, Module selectedArt) {
        Box header = layout.header;
        String target = selectedArt == null ? "scene-4" : selectedArt.art;
        long now = System.nanoTime();
        if (!target.equals(cover)) {
            previousCover = cover;
            cover = target;
            coverChanged = now;
        }
        float alpha = MenuArt.reduced() ? 1 : Math.min(1, (now - coverChanged) / 250_000_000f);
        if (alpha < 1) {
            MenuArt.image(graphics, previousCover, header.x(), header.y(), header.width(), header.height());
        }
        MenuArt.image(graphics, cover, header.x(), header.y(), header.width(), header.height(), alpha);
        graphics.method_25294(header.x(), header.y(), header.right(), header.bottom(), 0x61081725);
        float scale = Math.clamp(header.height() / 32f, 1f, 1.6f);
        int textWidth = bar.x() - layout.body.x() - layout.padding;
        var matrices = graphics.method_51448();
        matrices.method_22903();
        matrices.method_22904(layout.body.x(), header.y() + (header.height() - 9 * scale) / 2, 0);
        matrices.method_22905(scale, scale, 1);
        String displayed = MenuArt.fit(title, (int)(textWidth / scale));
        MenuArt.text(graphics, displayed, 1, 1, 0xbf061320);
        MenuArt.text(graphics, displayed, 0, 0, MenuArt.INK);
        matrices.method_22909();
        int color = selectedArt == null ? MenuArt.GOLD : selectedArt.accent;
        graphics.method_25294(header.x(), header.bottom(), header.right(), header.bottom() + 1, color);
    }

    private void bodyText(class_332 graphics, String text, int x, int y, int maxWidth, int color) {
        if (y >= offset && y + 9 <= offset + layout.body.height()) {
            MenuArt.text(graphics, MenuArt.fit(text, maxWidth), x, layout.body.y() + y - offset, color);
        }
    }

    private static boolean participates(class_339 widget) {
        // Free-standing overlays such as Genesis draw and hit-test their own screen corners.
        return widget.field_22764 && (widget instanceof class_4264 || widget instanceof class_342 || widget instanceof class_7842)
                && !widget.getClass().getName().equals("net.alkeari.genesis.screen.GenesisOverlayWidget");
    }

    private boolean controlsChanged(class_525 screen) {
        int index = 0;
        for (class_364 child : screen.method_25396()) {
            if (child instanceof class_339 widget && participates(widget)) {
                if (index == widgets.size() || widgets.get(index++) != widget) {
                    return true;
                }
            }
        }
        return index != widgets.size();
    }

    private void rebuild(class_525 screen, class_8087 selected) {
        if (tab != selected) {
            offset = 0;
        }
        tab = selected;
        lastFocus = null;
        width = screen.field_22789;
        height = screen.field_22790;
        layout = new CreationLayout(width, height);
        game = null;
        createButton = null;
        cancelButton = null;
        widgets.clear();
        placements.clear();
        List<class_339> controls = new ArrayList<>();
        for (class_364 child : screen.method_25396()) {
            if (!(child instanceof class_339 widget) || !participates(widget)) {
                continue;
            }
            widgets.add(widget);
            if (widget instanceof class_4264) {
                MenuArt.style(widget, MenuArt.GOLD, false);
            }
            switch (key(widget.method_25369())) {
                case "selectWorld.create" -> {
                    MenuArt.style(widget, MenuArt.GOLD, true, "plus");
                    createButton = widget;
                }
                case "gui.cancel" -> cancelButton = widget;
                default -> controls.add(widget);
            }
        }
        int bottom = switch (key(tab.method_48610())) {
            case "createWorld.tab.game.title" -> gamePage(controls);
            case "createWorld.tab.world.title" -> worldPage(controls);
            default -> grid(controls, 0, Math.min(layout.body.width(), 320), 1);
        };
        maxOffset = Math.max(0, bottom - layout.body.height());
        offset = Math.min(offset, maxOffset);
    }

    private int gamePage(List<class_339> controls) {
        EnumMap<Module, class_339> cards = new EnumMap<>(Module.class);
        List<class_339> basics = new ArrayList<>();
        List<class_339> extras = new ArrayList<>();
        class_339 nameLabel = null;
        for (class_339 widget : controls) {
            if ("selectWorld.enterName".equals(key(widget.method_25369()))) {
                if (widget instanceof class_7842) {
                    nameLabel = widget;
                } else {
                    basics.addFirst(widget);
                }
            } else if (widget instanceof class_5676<?> && basics.size() < 4) {
                basics.add(widget);
            } else {
                Module module = widget instanceof class_4185 ? Module.identify(widget.method_25369()) : null;
                if (module == null || cards.putIfAbsent(module, widget) != null) {
                    extras.add(widget);
                }
            }
        }
        int columns = Math.clamp(Math.min(extras.size(), layout.body.width() / 110), 1, 4);
        game = layout.game(cards.size(), basics.size(), Math.ceilDiv(extras.size(), columns));
        Box left = game.basics();
        if (nameLabel != null) {
            add(nameLabel, left.x(), 0, left.width(), 10);
        }
        for (int i = 0; i < basics.size(); i++) {
            int y = left.y() + (left.height() - 10) * i / basics.size();
            class_339 widget = basics.get(i);
            if (widget instanceof class_5676<?> cycle) {
                String icon = switch (cycle.method_32603()) {
                    case Boolean ignored -> "terminal-window";
                    case net.minecraft.class_1267 ignored -> "skull";
                    default -> "sword";
                };
                MenuArt.style(widget, MenuArt.GOLD, false, icon);
            }
            add(widget, left.x(), y, left.width(), layout.rowHeight);
        }
        int index = 0;
        for (var entry : cards.entrySet()) {
            Module module = entry.getKey();
            class_339 widget = entry.getValue();
            widget.method_25355(class_2561.method_43470(module.label));
            MenuArt.card(widget, module.art, module.accent);
            placements.add(new Placement(widget, game.card(index++, cards.size()), module));
        }
        return extras.isEmpty() ? game.bottom() : grid(extras, game.bottom() + layout.gap, layout.body.width(), columns);
    }

    private int worldPage(List<class_339> controls) {
        int w = Math.min(350, layout.body.width());
        int x = layout.body.x() + (layout.body.width() - w) / 2;
        int gap = layout.gap;
        int row = layout.rowHeight;
        int firstRow = 10 + gap;
        int typeRow = firstRow + row + gap;
        int options = typeRow + row + gap;
        int half = (w - gap) / 2;
        int cycle = 0;
        List<class_339> extras = new ArrayList<>();
        for (class_339 widget : controls) {
            switch (key(widget.method_25369())) {
                case "selectWorld.enterSeed" -> {
                    boolean label = widget instanceof class_7842;
                    add(widget, x, label ? 0 : firstRow, w, label ? 10 : row);
                }
                case "selectWorld.customizeType" -> add(widget, x + half + gap, typeRow, half, row);
                case "selectWorld.mapFeatures" -> add(widget, x, options, w - 64, row);
                case "selectWorld.bonusItems" -> add(widget, x, options + row + gap, w - 64, row);
                default -> {
                    if (widget instanceof class_5676<?> && cycle < 3) {
                        if (cycle == 0) {
                            add(widget, x, typeRow, half, row);
                        } else {
                            add(widget, x + w - 60, options + (cycle - 1) * (row + gap), 60, row);
                        }
                        cycle++;
                    } else {
                        extras.add(widget);
                    }
                }
            }
        }
        int bottom = options + row * 2 + gap;
        return extras.isEmpty() ? bottom : grid(extras, bottom + gap, w, 2);
    }

    private int grid(List<class_339> controls, int top, int width, int columns) {
        int gap = layout.gap;
        int cell = (width + gap) / columns;
        int x = layout.body.x() + (layout.body.width() - width) / 2;
        for (int i = 0; i < controls.size(); i++) {
            int y = top + i / columns * (layout.rowHeight + gap);
            add(controls.get(i), x + i % columns * cell, y, cell - gap, layout.rowHeight);
        }
        return top + Math.ceilDiv(controls.size(), columns) * (layout.rowHeight + gap) - gap;
    }

    private void add(class_339 widget, int x, int y, int width, int height) {
        placements.add(new Placement(widget, new Box(x, y, width, height), null));
    }

    private static void place(class_339 widget, Box box) {
        widget.method_55444(box.width(), box.height(), box.x(), box.y());
    }

    private Module position(int mouseX, int mouseY) {
        Module hovered = null;
        Module focused = null;
        for (Placement placement : placements) {
            Box box = placement.box();
            class_339 widget = placement.widget();
            boolean visible = box.y() >= offset && box.bottom() <= offset + layout.body.height();
            // Keep offscreen widgets in keyboard navigation without leaving active
            // hit boxes over the header/footer or overriding native enabled flags.
            int y = visible ? layout.body.y() + box.y() - offset : -box.height() - 2;
            int oldWidth = widget.method_25368();
            widget.method_55444(box.width(), box.height(), box.x(), y);
            if (oldWidth != box.width() && widget instanceof class_342 input) {
                input.method_1875(input.method_1881());
            }
            if (visible && placement.module() != null) {
                if (widget.method_25405(mouseX, mouseY)) {
                    hovered = placement.module();
                }
                if (widget.method_25370()) {
                    focused = placement.module();
                }
            }
        }
        boolean keyboard = class_310.method_1551().method_48186().method_48183();
        return keyboard && focused != null ? focused : hovered;
    }

    private void followFocus(class_364 focus) {
        if (lastFocus == focus) {
            return;
        }
        lastFocus = focus;
        for (Placement placement : placements) {
            if (placement.widget() == focus) {
                Box box = placement.box();
                int min = Math.min(box.y(), box.bottom() - layout.body.height());
                offset = Math.clamp(offset, min, box.y());
                return;
            }
        }
    }

    public boolean scroll(double x, double y, double delta) {
        if (maxOffset == 0 || delta == 0 || !layout.body.contains(x, y)) {
            return false;
        }
        offset = Math.clamp(offset - (int)Math.signum(delta) * (layout.rowHeight + layout.gap), 0, maxOffset);
        return true;
    }
}
