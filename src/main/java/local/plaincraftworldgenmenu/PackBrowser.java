package local.plaincraftworldgenmenu;

import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_4068;
import net.minecraft.class_410;
import net.minecraft.class_4185;
import net.minecraft.class_521;
import net.minecraft.class_521.class_4271;
import net.minecraft.class_5369;
import net.minecraft.class_5369.class_5371;
import net.minecraft.class_5375;
import net.minecraft.class_7842;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** Two views over the native pack organizer. Filtering only removes displayed rows. */
public final class PackBrowser {
    public interface Host {
        PackBrowser wayfaring$browser();
    }

    public interface Rows {
        void wayfaring$hideHeader();
        class_4271 wayfaring$rowAt(double x, double y);
        int wayfaring$rowTop(int index);
        void wayfaring$ensureVisible(class_4271 row);
    }

    private final class_5375 screen;
    private final class_5369 organizer;
    private final class_521 available;
    private final class_521 selected;
    private final PackOrder order;
    private final PackIcons icons = new PackIcons();
    private final Map<String, class_5371> packs = new HashMap<>();
    private final Map<String, Integer> ranks = new HashMap<>();
    private final class_342 search;
    private final class_4185 folder;
    private final class_4185 restore;
    private final class_4185 cancel;
    private final class_4185 done;
    private List<class_4068> children = List.of();
    private int availableCount;
    private String query = "";
    private String pressedId;
    private double pressY;
    private boolean dragging;
    private int insertion = -1;
    private int left;
    private int top;
    private int width;
    private int height;
    private int header;
    private int headingWidth;

    public PackBrowser(class_5375 screen, class_5369 organizer, class_521 available, class_521 selected,
                       class_4185 done, Runnable refresh, Consumer<class_339> register, PackBrowser previous) {
        this.screen = screen;
        this.organizer = organizer;
        this.available = available;
        this.selected = selected;
        this.done = done;
        // Reinitializing after a prompt or GUI resize must keep the original priority snapshot.
        order = previous != null && previous.organizer == organizer ? previous.order : new PackOrder(organizer);
        if (previous != null) previous.removed();
        ((Rows)available).wayfaring$hideHeader();
        ((Rows)selected).wayfaring$hideHeader();
        folder = MenuControls.find(screen, "pack.openFolder");
        for (var child : MenuArt.drawables(screen)) {
            if (child instanceof class_7842 text && (text.method_25369().equals(screen.method_25440())
                || OptionsArt.key(text).equals("pack.dropInfo"))) text.field_22764 = false;
        }
        class_2561 hint = class_2561.method_43470("搜索资源包");
        search = new class_342(class_310.method_1551().field_1772, 120, 18, hint);
        search.method_47404(hint);
        search.method_1880(128);
        search.method_1863(value -> {
            query = value.strip().toLowerCase(Locale.ROOT);
            available.method_25307(0);
            selected.method_25307(0);
            refresh.run();
        });
        restore = class_4185.method_46430(class_2561.method_43470("恢复原顺序"), b -> confirm(false)).method_46431();
        cancel = class_4185.method_46430(class_2561.method_43471("gui.cancel"), b -> confirm(true)).method_46431();
        register.accept(search);
        register.accept(restore);
        register.accept(cancel);
        if (folder != null) MenuArt.style(folder, MenuArt.GOLD, false, "folder-open");
        MenuArt.style(restore, MenuArt.GOLD, false, "arrow-counter-clockwise");
        MenuArt.style(cancel, MenuArt.GOLD, false);
        MenuArt.style(done, MenuArt.GOLD, true, "check");
        refreshRows();
        layout();
    }

    public static PackBrowser forList(class_521 list) {
        if (!(class_310.method_1551().field_1755 instanceof Host host)) return null;
        PackBrowser browser = host.wayfaring$browser();
        return browser != null && (browser.selected == list || browser.available == list) ? browser : null;
    }

    private int extensionRows() {
        int start = left + 8;
        int x = left + 77;
        int limit = search.method_46426() - 18;
        int rows = 0;
        headingWidth = width / 2;
        children = List.copyOf(MenuArt.drawables(screen));
        for (var child : children) {
            if (!(child instanceof class_4185 button) || !button.field_22764 || button == folder
                || button == done || button == cancel || button == restore) continue;
            if (x + button.method_25368() > limit) {
                rows++;
                x = start;
                limit = left + width - 8;
            }
            if (rows == 0) headingWidth = 64;
            int center = rows == 0 ? top + header / 2 : top + header + rows * 23 - 12;
            button.method_48229(x, center - button.method_25364() / 2);
            x += button.method_25368() + 3;
        }
        return rows * 23;
    }

    public void resized() {
        // Resource screen plugins can reposition their buttons after the vanilla resize callback.
        children = List.of();
    }

    private void layout() {
        width = Math.min(580, screen.field_22789 - Math.max(10, screen.field_22789 / 16));
        height = Math.min(444, screen.field_22790 - Math.max(8, screen.field_22790 / 14));
        left = (screen.field_22789 - width) / 2;
        top = (screen.field_22790 - height) / 2;
        header = Math.clamp(height / 8, 28, 48);
        int searchWidth = Math.min(172, width / 3);
        search.method_55444(searchWidth, 18, left + width - 12 - searchWidth, top + (header - 18) / 2);
        int listTop = top + header + extensionRows() + 21;
        int listHeight = top + height - listTop - 49;
        int split = Math.round((width - 8) * 0.44f);
        available.method_57714(split, listHeight, listTop);
        available.method_46421(left + 4);
        selected.method_57714(width - 8 - split, listHeight, listTop);
        selected.method_46421(available.method_55442());
        int y = top + height - 27;
        int shortButton = Math.min(76, (width - 40) / 5);
        int longButton = Math.min(100, (width - 30 - 2 * shortButton) / 2);
        if (folder != null) folder.method_55444(longButton, 20, left + 8, y);
        restore.method_55444(longButton, 20, left + 12 + longButton, y);
        cancel.method_55444(shortButton, 20, left + width - 12 - 2 * shortButton, y);
        done.method_55444(shortButton, 20, left + width - 8 - shortButton, y);
    }

    public void refreshRows() {
        stopDrag();
        packs.clear();
        ranks.clear();
        organizer.method_29639().forEach(pack -> packs.put(pack.method_48276(), pack));
        organizer.method_29643().forEach(pack -> packs.put(pack.method_48276(), pack));
        availableCount = available.method_25396().size();
        for (class_4271 row : selected.method_25396()) ranks.put(row.method_48279(), ranks.size() + 1);
        filter(available);
        filter(selected);
        restore.field_22763 = order.changed();
    }

    private void filter(class_521 list) {
        if (!query.isEmpty()) {
            list.method_25396().removeIf(row -> {
                class_5371 pack = packs.get(row.method_48279());
                if (pack == null) return false;
                String searchText = title(pack) + " " + pack.method_48276() + " " + pack.method_29651().getString();
                return !searchText.toLowerCase(Locale.ROOT).contains(query);
            });
        }
        if (!list.method_25396().contains(list.method_25334())) list.method_25313(null);
        list.method_60322();
    }

    public void confirm(boolean leave) {
        if (!order.changed()) {
            if (leave) screen.method_25419();
            return;
        }
        class_310 client = class_310.method_1551();
        client.method_1507(new class_410(confirmed -> {
            if (confirmed) order.restore();
            if (confirmed && leave) screen.method_25419();
            else client.method_1507(screen);
        }, class_2561.method_43471(leave ? "wayfaring_menu.dialog.discard_packs" : "wayfaring_menu.dialog.restore_packs"),
            class_2561.method_43471("wayfaring_menu.dialog.restore_packs.body")));
    }

    public void render(class_332 g, int mouseX, int mouseY) {
        // Resourcify registers its controls after PackScreen.init.
        if (!children.equals(MenuArt.drawables(screen))) layout();
        MenuArt.scene(g, screen.field_22789, screen.field_22790, 1);
        MenuArt.panel(g, left, top, width, height, MenuArt.GOLD);
        OptionsArt.banner(g, left + 2, top + 2, width - 4, header - 2, 1);
        OptionsArt.heading(g, "资源包", "package", left + 12, top + header / 2, headingWidth);
        MenuArt.icon(g, "magnifying-glass", search.method_46426() - 16, top + header / 2 - 6, 12, MenuArt.GOLD);
        int split = selected.method_46426();
        int y = selected.method_46427();
        int bottom = selected.method_55443();
        g.method_25294(left + 3, y, split, bottom, 0x6607141b);
        g.method_25294(split, y - 21, split + 1, bottom, OptionsArt.LINE);
        g.method_25294(left + 3, y - 1, left + width - 3, y, OptionsArt.LINE);
        g.method_25294(left + 3, bottom + 15, left + width - 3, bottom + 16, OptionsArt.LINE);
        column(g, available, "package", "可用", availableCount);
        column(g, selected, "stack", "已启用", ranks.size());
        String hint = query.isEmpty() ? "顶部优先覆盖 · 拖动或用 Alt + ↑ ↓ 调序" : "清除搜索后可调整顺序";
        MenuArt.center(g, hint, left + width / 2, bottom + 3, MenuArt.FAINT);
        if (dragging) updateInsertion(mouseX, mouseY);
    }

    private void column(class_332 g, class_521 list, String icon, String label, int total) {
        int x = list.method_46426() + 6;
        int y = list.method_46427() - 15;
        MenuArt.icon(g, icon, x, y - 2, 12, MenuArt.GOLD);
        MenuArt.text(g, label, x + 17, y, MenuArt.GOLD);
        String count = query.isEmpty() ? "" + total : list.method_25396().size() + " / " + total;
        MenuArt.text(g, count, x + 49, y, MenuArt.FAINT);
        if (list.method_25396().isEmpty()) {
            MenuArt.center(g, query.isEmpty() ? "暂无资源包" : "没有匹配的资源包",
                list.method_46426() + list.method_25368() / 2, list.method_46427() + 12, MenuArt.FAINT);
        }
    }

    private static String title(class_5371 pack) {
        return class_124.method_539(pack.method_29650().getString());
    }

    private static int actionWidth(class_521 list) {
        return Math.clamp(list.method_25368() / 11, 13, 20);
    }

    private static int actionStart(class_521 list, class_5371 pack) {
        int count = pack.method_29660() && !pack.method_29654() ? 3 : 1;
        return actionEnd(list, pack) - count * actionWidth(list);
    }

    private static int actionEnd(class_521 list, class_5371 pack) {
        // The upper right corner belongs to Polytone's optional pack info badge.
        return list.method_55442() - (pack.method_29660() ? 18 : 8);
    }

    public void row(class_332 g, class_521 list, class_5371 pack, int index, int y, int x, int h,
                    int mouseX, boolean hovered) {
        int end = list.method_55442() - 8;
        int cy = y + h / 2;
        boolean active = pack.method_29660();
        boolean compatible = pack.method_29648().method_14437();
        boolean focused = list.method_25370() && list.method_25396().get(index) == list.method_25334();
        g.method_25294(x - 2, y - 1, list.method_55442(), y + h + 1, active ? 0xff14222d : 0xff0f1b25);
        if (hovered || focused) g.method_25294(x, y - 1, end, y + h + 1, focused ? 0x36f1cf89 : 0x11ffffff);
        g.method_25294(x, y + h + 1, end, y + h + 2, OptionsArt.LINE);
        int size = Math.min(h - 4, list.method_25368() / 6);
        g.method_25290(icons.get(pack), x + 2, cy - size / 2, 0, 0, size, size, size, size);
        int start = actionStart(list, pack);
        int textX = x + size + 7;
        int textWidth = Math.max(0, start - textX - 3);
        String name = title(pack);
        String description = class_124.method_539(pack.method_29653().getString()).replace('\n', ' ');
        String subtitle = active ? ranks.get(pack.method_48276()) + "  " + description : description;
        MenuArt.text(g, MenuArt.fit(name, textWidth), textX, cy - 10, compatible ? MenuArt.INK : 0xffffa88b);
        MenuArt.text(g, MenuArt.fit(subtitle, textWidth), textX, cy + 2, MenuArt.FAINT);
        if (hovered && !dragging && mouseX < start) {
            String warning = compatible ? "" : "\n" + pack.method_29648().method_14439().getString();
            screen.method_47415(class_2561.method_43470(name + "\n" + description + warning));
        }
        if (!active) {
            action(g, list, start, cy, "plus", "启用", pack.method_29661(), hovered, mouseX);
        } else if (pack.method_29654()) {
            action(g, list, start, cy, pack.method_29662() ? "x" : "lock-simple",
                pack.method_29662() ? "停用" : "固定位置", pack.method_29662(), hovered, mouseX);
        } else {
            int step = actionWidth(list);
            action(g, list, start, cy, "caret-up", "上移", query.isEmpty() && index > 0 && pack.method_29663(), hovered, mouseX);
            boolean down = query.isEmpty() && index < list.method_25396().size() - 1 && pack.method_29664();
            action(g, list, start + step, cy, "caret-down", "下移", down, hovered, mouseX);
            action(g, list, start + step * 2, cy, "x", "停用", pack.method_29662(), hovered, mouseX);
        }
        if (active && dragging && insertion >= 0) {
            if (insertion == index) g.method_25294(x, y - 2, end, y, MenuArt.GOLD);
            if (insertion == index + 1) g.method_25294(x, y + h + 1, end, y + h + 3, MenuArt.GOLD);
        }
    }

    private void action(class_332 g, class_521 list, int x, int cy, String icon, String label,
                        boolean enabled, boolean hovered, int mouseX) {
        int w = actionWidth(list);
        boolean hot = hovered && !dragging && mouseX >= x && mouseX < x + w;
        if (hot) screen.method_47415(class_2561.method_43470(label));
        if (hot && enabled) g.method_25294(x, cy - 9, x + w, cy + 9, 0x26f1cf89);
        int color = enabled ? (hot ? MenuArt.GOLD : MenuArt.INK) : 0x55b5c1c0;
        MenuArt.icon(g, icon, x + (w - 11) / 2, cy - 5, 11, color);
    }

    public boolean click(double x, double y) {
        stopDrag();
        class_521 list = available.method_25405(x, y) ? available : selected;
        if (!list.method_25405(x, y) || x >= list.method_55442() - 6) return false;
        class_4271 row = ((Rows)list).wayfaring$rowAt(x, y);
        if (row == null) return false;
        String id = row.method_48279();
        class_5371 pack = packs.get(id);
        if (pack == null) return false;
        screen.method_25395(list);
        list.method_25395(row);
        int start = actionStart(list, pack);
        if (x >= actionEnd(list, pack)) {
            return row.method_25402(x, y, 0);
        } else if (x >= start) {
            int button = (int)(x - start) / actionWidth(list);
            if (list == selected && !pack.method_29654() && button < 2) {
                step(list, button == 0 ? -1 : 1);
            } else if (pack.method_29661() || pack.method_29662()) {
                // Native toggle includes incompatible-pack confirmation and required-pack restrictions.
                row.method_48280();
                focus(list == available ? selected : available, id);
            }
        } else if (list == selected && query.isEmpty() && !pack.method_29654()) {
            pressedId = id;
            pressY = y;
        }
        return true;
    }

    public void step(class_521 list, int direction) {
        if (list != selected || !query.isEmpty() || list.method_25334() == null) return;
        String id = list.method_25334().method_48279();
        int index = list.method_25396().indexOf(list.method_25334());
        int neighbor = index + direction;
        if (index < 0 || neighbor < 0 || neighbor >= list.method_25396().size()) return;
        order.moveRelative(id, list.method_25396().get(neighbor).method_48279(), direction > 0);
        focus(list, id);
    }

    private void focus(class_521 list, String id) {
        for (class_4271 row : list.method_25396()) {
            if (!row.method_48279().equals(id)) continue;
            screen.method_25395(list);
            list.method_25395(row);
            ((Rows)list).wayfaring$ensureVisible(row);
            return;
        }
    }

    public boolean drag(double y) {
        if (pressedId == null) return false;
        if (Math.abs(pressY - y) >= 3) dragging = true;
        return true;
    }

    private void updateInsertion(double x, double y) {
        insertion = -1;
        if (!selected.method_25405(x, y)) return;
        if (y < selected.method_46427() + 12) selected.method_25307(selected.method_25341() - 2);
        if (y > selected.method_55443() - 12) selected.method_25307(selected.method_25341() + 2);
        Rows rows = (Rows)selected;
        List<class_4271> entries = selected.method_25396();
        int index = 0;
        while (index < entries.size() && y > (rows.wayfaring$rowTop(index) + rows.wayfaring$rowTop(index + 1)) / 2) index++;
        insertion = index;
    }

    public boolean release(double x, double y) {
        if (pressedId == null) return false;
        if (dragging && selected.method_25405(x, y)) {
            updateInsertion(x, y);
            String id = pressedId;
            int index = ranks.get(id) - 1;
            List<class_4271> entries = selected.method_25396();
            if (insertion != index && insertion != index + 1) {
                boolean after = insertion == entries.size();
                class_4271 anchor = after ? entries.getLast() : entries.get(insertion);
                order.moveRelative(id, anchor.method_48279(), after);
            }
            focus(selected, id);
        }
        stopDrag();
        return true;
    }

    private void stopDrag() {
        pressedId = null;
        dragging = false;
        insertion = -1;
    }

    public void removed() {
        stopDrag();
        icons.close();
    }
}
