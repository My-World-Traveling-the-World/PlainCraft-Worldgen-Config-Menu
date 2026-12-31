package local.plaincraftworldgenmenu;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.class_34;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_526;
import net.minecraft.class_528;
import net.minecraft.class_5481;

public final class WorldMenu {
    public interface Host {
        WorldMenu wayfaring$worldMenu();
        void wayfaring$onSelection(Runnable callback);
    }

    public interface Entry {
        class_34 wayfaring$summary();
        class_2960 wayfaring$icon();
    }

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MM-dd HH:mm")
            .withZone(ZoneId.systemDefault());
    private static final class_2960 UNKNOWN_ICON = class_2960.method_60656("textures/misc/unknown_server.png");
    private final class_526 screen;
    private final class_528 list;
    private final class_342 search;
    private final MenuControls controls;
    private final class_4185 back, enter, edit, copy, delete, create;
    private final int x, y, width, height, gap, header, footer, buttonHeight;
    private boolean initialSelection = true;

    public static WorldMenu of(class_526 screen) {
        return screen instanceof Host host ? host.wayfaring$worldMenu() : null;
    }

    public WorldMenu(class_526 screen, Consumer<class_4185> register, class_528 list,
                     class_342 search, class_4185 enter) {
        this.screen = screen;
        this.list = list;
        this.search = search;
        this.enter = enter;
        controls = new MenuControls(screen, register);
        controls.keep(list);
        controls.keep(search);
        controls.keep(enter);
        back = controls.bind("gui.back");
        edit = controls.bind("selectWorld.edit");
        copy = controls.bind("selectWorld.recreate");
        delete = controls.bind("selectWorld.delete");
        create = controls.bind("selectWorld.create");

        int bar = Math.clamp(screen.field_22790 * 9 / 100, 26, 44);
        int bottom = screen.field_22790 / 20;
        width = Math.min(540, screen.field_22789 * 93 / 100);
        height = Math.min(370, screen.field_22790 - bar - bottom);
        x = (screen.field_22789 - width) / 2;
        y = bar + (screen.field_22790 - bar - bottom - height) / 2;
        gap = Math.clamp(width / 36, 7, 16);
        header = Math.clamp(height * 14 / 100, 30, 58);
        buttonHeight = Math.clamp(height / 16, 18, 24);
        footer = buttonHeight + gap;
        int listWidth = Math.max(136, (width - gap * 3) * 41 / 100);
        list.method_55444(listWidth, height - header - footer - 2 * gap, x + gap, y + header + gap);
        list.method_60322();
        search.method_1858(false);
        search.method_47404(class_2561.method_43470("搜索世界名称"));
    }

    public int starX() {
        return list.method_46426() + 3;
    }

    public boolean insideList(int mouseX, int mouseY) {
        return list.method_25405(mouseX, mouseY);
    }

    public void selectFirst(class_528 source) {
        // The constructor for a replacement list can finish while the previous screen layout is alive.
        if (source != list) return;
        List<class_528.class_7414> entries = list.method_25396();
        if (list.method_25334() != null && entries.contains(list.method_25334())) return;
        if (!entries.isEmpty() && entries.getFirst() instanceof class_528.class_4272 world) {
            list.method_20157(world);
            list.method_25307(0);
        } else {
            list.method_20157(null);
        }
    }

    public void render(class_332 g, int mouseX, int mouseY, float delta) {
        controls.pointer(mouseX, mouseY);
        MenuArt.scene(g, screen.field_22789, screen.field_22790, 1);
        g.method_25296(0, 0, screen.field_22789, screen.field_22790, 0x99030e16, 0xb5030c14);
        MenuArt.panel(g, x, y, width, height, MenuArt.GOLD);
        int barY = Math.clamp(y / 2, 13, 24);
        controls.button(g, back, x, barY - 10, 68, 20, "arrow-left", "云游四海", false);
        controls.extensions(g, x + 74, x + width, barY, delta);
        header(g, mouseX, mouseY, delta);
        if (initialSelection) {
            selectFirst(list);
            initialSelection = false;
        }
        list.method_25394(g, mouseX, mouseY, delta);
        cover(g);
        footer(g);
    }

    private void header(class_332 g, int mouseX, int mouseY, float delta) {
        int center = y + header / 2;
        MenuArt.image(g, "scene-1", x + 2, y + 2, width - 4, header - 2);
        g.method_25296(x + 2, y + 2, x + width - 2, y + header, 0xb512212b, 0xee13212e);
        g.method_25294(x + 1, y + header, x + width - 1, y + header + 1, 0x35dbebea);
        int wide = Math.max(106, width / 3);
        int left = x + width - gap - wide;
        int top = center - buttonHeight / 2;
        int accent = search.method_25370() ? MenuArt.GOLD : 0x55d8ede5;
        heading(g, "选择世界", x + gap, center - 6, left - x - 2 * gap);
        g.method_25294(left, top, left + wide, top + buttonHeight, 0xb3070e15);
        g.method_49601(left, top, wide, buttonHeight, accent);
        MenuArt.icon(g, "magnifying-glass", left + 5, center - 5, 10, MenuArt.GOLD);
        search.method_55444(wide - 25, 11, left + 19, center - 4);
        search.method_25394(g, mouseX, mouseY, delta);
    }

    private void footer(class_332 g) {
        int top = y + height - footer;
        int row = top + (footer - buttonHeight) / 2;
        g.method_25294(x + 2, top, x + width - 2, y + height - 2, 0x38060e14);
        g.method_25294(x + 1, top, x + width - 1, top + 1, 0x35dbebea);
        int createWidth = Math.clamp(width / 3, 92, 122);
        int unit = Math.min(65, (width - 2 * gap - createWidth) / 3);
        controls.button(g, edit, x + gap, row, unit, buttonHeight, "pencil-simple", "编辑", false);
        controls.button(g, copy, x + gap + unit, row, unit, buttonHeight, "copy", "重新创建", false);
        controls.button(g, delete, x + gap + 2 * unit, row, unit, buttonHeight, "trash", "删除", false);
        controls.button(g, create, x + width - gap - createWidth, row, createWidth, buttonHeight,
                "plus", "创建新的世界", true);
    }

    public void row(class_332 g, Entry entry, int left, int top, int w, int h, boolean hovered) {
        boolean active = list.method_25334() == entry;
        int tint = active ? 0x33f1cf89 : hovered ? 0x20f1cf89 : 0x0effffff;
        int stroke = active ? MenuArt.GOLD : hovered ? 0x85f1cf89 : 0x30dbebea;
        g.method_25294(left - 2, top - 1, left + w, top + h + 1, tint);
        g.method_49601(left - 2, top - 1, w + 2, h + 2, stroke);
        class_34 summary = entry.wayfaring$summary();
        int color = active ? MenuArt.GOLD : MenuArt.INK;
        int available = w - 49;
        // Vanilla keeps the 32px join target. The first 10px at top right belong to World Play Time.
        MenuArt.text(g, MenuArt.fit(name(summary), available), left + 37, top + 10, color);
        String date = summary.method_249() == -1 ? summary.method_248() : DATE.format(Instant.ofEpochMilli(summary.method_249()));
        MenuArt.text(g, MenuArt.fit(date, available), left + 37, top + 21, MenuArt.FAINT);
        MenuArt.icon(g, "caret-right", left + w - 11, top + 13, 9, color);
    }

    private static String name(class_34 summary) {
        return summary.method_252().isBlank() ? summary.method_248() : summary.method_252();
    }

    private static void heading(class_332 g, String text, int left, int top, int maxWidth) {
        g.method_51448().method_22903();
        g.method_51448().method_22904(left, top, 0);
        g.method_51448().method_22905(1.35f, 1.35f, 1);
        MenuArt.text(g, MenuArt.fit(text, (int) (maxWidth / 1.35f)), 0, 0, MenuArt.INK);
        g.method_51448().method_22909();
    }

    private void cover(class_332 g) {
        int left = list.method_55442() + gap;
        int top = list.method_46427();
        int w = x + width - gap - left;
        int h = list.method_25364();
        if (!(list.method_25334() instanceof Entry selected)) {
            enter.field_22764 = false;
            int cx = left + w / 2;
            int cy = top + h / 2;
            MenuArt.icon(g, "globe-hemisphere-east", cx - 12, cy - 20, 24, MenuArt.GOLD);
            String message = list.method_25396().isEmpty() ? "没有找到世界" : "正在加载世界…";
            MenuArt.center(g, message, cx, cy + 9, MenuArt.FAINT);
            return;
        }
        enter.field_22764 = true;
        class_2960 icon = selected.wayfaring$icon();
        if (UNKNOWN_ICON.equals(icon)) {
            MenuArt.image(g, "scene-1", left, top, w, h);
        } else {
            // Reuse Minecraft's validated icon texture and its lifetime. Clip a square to the cover.
            int side = Math.max(w, h);
            g.method_44379(left, top, left + w, top + h);
            g.method_25290(icon, left + (w - side) / 2, top + (h - side) / 2, 0f, 0f, side, side, side, side);
            g.method_44380();
        }
        g.method_25296(left, top, left + w, top + h, 0x2007121b, 0xff07121b);
        g.method_49601(left, top, w, h, 0x35dbebea);
        int textWidth = w - 2 * gap;
        int buttonY = top + h - gap - buttonHeight;
        class_34 summary = selected.wayfaring$summary();
        String play = class_34.field_46832.equals(enter.method_25369()) ? "进入选中的世界" : enter.method_25369().getString();
        controls.button(g, enter, left + gap, buttonY, Math.min(textWidth, 120), buttonHeight, "play", play, true);
        var font = class_310.method_1551().field_1772;
        List<class_5481> lines = font.method_1728(summary.method_27429(), textWidth);
        int lineCount = Math.min(lines.size(), Math.max(1, (buttonY - top - 35) / 10));
        int detailsY = buttonY - lineCount * 10 - 6;
        for (int i = 0; i < lineCount; i++) {
            g.method_51430(font, lines.get(i), left + gap, detailsY + i * 10, MenuArt.INK, true);
        }
        heading(g, name(summary), left + gap, detailsY - 15, textWidth);
        if (!name(summary).equals(summary.method_248()) && detailsY - top > 32) {
            MenuArt.text(g, MenuArt.fit(summary.method_248(), textWidth), left + gap, detailsY - 26, MenuArt.FAINT);
        }
    }
}
