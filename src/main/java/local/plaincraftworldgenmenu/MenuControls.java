package local.plaincraftworldgenmenu;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_7919;

/** Layout and paint existing controls. The screen still owns input, focus, narration and callbacks. */
final class MenuControls {
    private final class_437 screen;
    private final Consumer<class_4185> register;
    private final Set<class_339> managed = new HashSet<>();
    private final List<class_339> extensions = new ArrayList<>();
    private final List<class_339> hidden = new ArrayList<>();
    private final class_4185 more;
    private int first = -1;
    private int next;
    private int mouseX;
    private int mouseY;

    MenuControls(class_437 screen, Consumer<class_4185> register) {
        this.screen = screen;
        this.register = register;
        more = add("更多模组", button -> first = next);
        more.field_22764 = false;
    }

    static class_4185 find(class_437 screen, String key) {
        for (class_364 child : screen.method_25396()) {
            if (child instanceof class_4185 button
                    && button.method_25369().method_10851() instanceof class_2588 translatable
                    && key.equals(translatable.method_11022())) {
                return button;
            }
        }
        return null;
    }

    class_4185 bind(String key) {
        class_4185 button = find(screen, key);
        if (button != null) managed.add(button);
        return button;
    }

    void keep(class_339 widget) {
        managed.add(widget);
    }

    class_4185 add(String name, class_4185.class_4241 action) {
        class_4185 button = class_4185.method_46430(class_2561.method_43470(name), action).method_46431();
        register.accept(button);
        managed.add(button);
        return button;
    }

    void pointer(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    boolean highlighted(class_339 widget) {
        boolean hovered = mouseX >= widget.method_46426() && mouseX < widget.method_55442()
                && mouseY >= widget.method_46427() && mouseY < widget.method_55443();
        class_310 client = class_310.method_1551();
        boolean focused = widget.method_25370() && client.method_48186().method_48183();
        class_7919 tooltip = widget.method_51254();
        if ((hovered || focused) && tooltip != null) screen.method_47414(tooltip.method_47405(client));
        return widget.field_22763 && (hovered || focused);
    }

    void button(class_332 g, class_339 widget, int x, int y, int w, int h,
                String icon, String label, boolean primary) {
        if (widget == null || !widget.field_22764) return;
        widget.method_55444(w, h, x, y);
        boolean hot = highlighted(widget);
        boolean danger = "trash".equals(icon);
        int accent = danger ? 0xffffa88b : MenuArt.GOLD;
        if (primary) {
            MenuArt.button(g, x, y, w, h, accent, hot, true, widget.field_22763);
        } else if (hot) {
            g.method_25294(x, y, x + w, y + h, danger ? 0x35da6551 : 0x35f1cf89);
            g.method_49601(x, y, w, h, 0x75000000 | (accent & 0xffffff));
        }
        int color = primary ? 0xff182024 : hot ? accent : MenuArt.INK;
        if (!widget.field_22763) color = 0xff778080;
        int size = Math.min(13, h - 5);
        int pad = label.isEmpty() ? 0 : 4;
        boolean withIcon = label.isEmpty() || width(label) + size + 8 <= w;
        int textWidth = w - 4 - (withIcon ? size + pad : 0);
        String text = MenuArt.fit(label, Math.max(0, textWidth));
        int left = x + (w - width(text) - (withIcon ? size + pad : 0)) / 2;
        if (withIcon) MenuArt.icon(g, icon, left, y + (h - size) / 2, size, color);
        if (!text.isEmpty()) MenuArt.text(g, text, left + (withIcon ? size + pad : 0), y + (h - 8) / 2, color);
    }

    static int width(String text) {
        return class_310.method_1551().field_1772.method_1727(text);
    }

    // Discover buttons after Fabric AFTER_INIT, including controls added on a later frame. Keep the
    // original widgets so icon-only mod buttons, custom tooltips and disabled states still work.
    void extensions(class_332 g, int left, int right, int centerY, float delta) {
        for (class_339 widget : hidden) widget.field_22764 = true;
        hidden.clear();
        extensions.clear();
        for (var child : MenuArt.drawables(screen)) {
            if (!(child instanceof class_339 widget) || managed.contains(widget) || !widget.field_22764) continue;
            if (!screen.method_25396().contains(widget)) continue;
            extensions.add(widget);
        }
        more.field_22764 = !extensions.isEmpty();
        if (!more.field_22764) return;
        if (first >= extensions.size()) first = -1;
        int width = 68;
        int end = right - width - 4;
        int x = left;
        next = first < 0 ? 0 : -1;
        for (int i = 0; i < extensions.size(); i++) {
            class_339 widget = extensions.get(i);
            int w = Math.min(widget.method_25368(), end - left);
            widget.field_22764 = first >= 0 && i >= first && x + w <= end && next < 0;
            if (widget.field_22764) {
                int h = Math.min(widget.method_25364(), 20);
                widget.method_55444(w, h, x, centerY - h / 2);
                widget.method_25394(g, mouseX, mouseY, delta);
                x += w + 4;
            } else {
                if (screen.method_25399() == widget) screen.method_25395(null);
                hidden.add(widget);
                if (first >= 0 && i >= first && next < 0) next = i;
            }
        }
        String label = first < 0 ? "更多模组" : next < 0 ? "收起" : "下一组";
        g.method_25294(right - width, centerY - 9, right, centerY + 9, 0x88091620);
        button(g, more, right - width, centerY - 9, width, 18, "dots-three", label, false);
    }
}
