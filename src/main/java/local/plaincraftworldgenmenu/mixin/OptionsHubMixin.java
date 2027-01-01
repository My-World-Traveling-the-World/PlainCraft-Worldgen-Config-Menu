package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.OptionsArt;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_347;
import net.minecraft.class_357;
import net.minecraft.class_4068;
import net.minecraft.class_4185;
import net.minecraft.class_429;
import net.minecraft.class_437;
import net.minecraft.class_4892;
import net.minecraft.class_5244;
import net.minecraft.class_5676;
import net.minecraft.class_7172;
import net.minecraft.class_7842;
import net.minecraft.class_7919;
import net.minecraft.class_8662;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Move the real buttons after all native grid callbacks (including Sodium and StutterFix). */
@Mixin(value = class_429.class, priority = 500)
public abstract class OptionsHubMixin extends class_437 implements OptionsArt.Hub {
    @Unique private class_357 wayfaring$fov;
    @Unique private class_4185 wayfaring$reset;
    @Unique private class_4185 wayfaring$mods;
    @Unique private class_4185 wayfaring$previous;
    @Unique private class_4185 wayfaring$next;
    @Unique private List<class_4068> wayfaring$children = List.of();
    @Unique private final List<class_339> wayfaring$hidden = new ArrayList<>();
    @Unique private int wayfaring$firstRow;
    @Unique private int wayfaring$maxRow;
    @Unique private int wayfaring$left;
    @Unique private int wayfaring$top;
    @Unique private int wayfaring$width;
    @Unique private int wayfaring$height;
    @Unique private int wayfaring$header;
    @Unique private int wayfaring$footer;

    protected OptionsHubMixin(class_2561 title) {
        super(title);
    }

    @Override
    public boolean wayfaring$isFov(class_339 slider) {
        return slider == wayfaring$fov;
    }

    @Inject(method = "method_25426", at = @At("TAIL"))
    private void wayfaring$init(CallbackInfo ci) {
        if (!MenuArt.enabled()) return;
        wayfaring$fov = null;
        boolean hasSpark = false;
        for (var child : MenuArt.drawables(this)) {
            if (child instanceof class_7842 title && title.method_25369().equals(method_25440())) {
                title.field_22764 = false;
            } else if (child instanceof class_4892 slider && wayfaring$fov == null) {
                wayfaring$fov = slider;
            } else if (child instanceof class_4185 button && button.method_25369().getString().startsWith("Spark")) {
                hasSpark = true;
            }
        }
        if (!hasSpark) {
            class_4185 spark = OptionsArt.sparkButton(this);
            if (spark != null) method_37063(spark);
        }
        if (OptionsArt.modMenu()) {
            wayfaring$mods = method_37063(class_4185.method_46430(class_2561.method_43470("模组菜单"),
                button -> MenuArt.mods(this)).method_46431());
            MenuArt.style(wayfaring$mods, MenuArt.GOLD, false, "package");
        }
        wayfaring$reset = wayfaring$tool("arrow-counter-clockwise", "恢复正常视场", button -> {
            // Use the slider's own conversion, message refresh and persistence callbacks.
            double fraction = field_22787.field_1690.method_41808().method_41754() instanceof class_7172.class_7174 range
                ? range.method_42415(70) : 0.5;
            wayfaring$fov.method_25348(wayfaring$fov.method_46426() + 4 + fraction * (wayfaring$fov.method_25368() - 8),
                wayfaring$fov.method_46427());
        });
        wayfaring$previous = wayfaring$tool("caret-up", "向上滚动", button -> wayfaring$scroll(-1));
        wayfaring$next = wayfaring$tool("caret-down", "向下滚动", button -> wayfaring$scroll(1));
        wayfaring$layout();
    }

    @Unique
    private class_4185 wayfaring$tool(String icon, String tooltip, class_4185.class_4241 action) {
        class_4185 button = method_37063(class_4185.method_46430(class_2561.method_43473(), action)
            .method_46436(class_7919.method_47407(class_2561.method_43470(tooltip))).method_46431());
        MenuArt.style(button, MenuArt.GOLD, false, icon);
        return button;
    }

    @Inject(method = "method_48640", at = @At("TAIL"))
    private void wayfaring$resize(CallbackInfo ci) {
        if (wayfaring$reset != null) wayfaring$layout();
    }

    @Unique
    private void wayfaring$layout() {
        wayfaring$children = List.copyOf(MenuArt.drawables(this));
        for (class_339 hidden : wayfaring$hidden) hidden.field_22764 = true;
        wayfaring$hidden.clear();
        List<class_339> tiles = new ArrayList<>();
        class_347 lock = null;
        class_4185 done = null;
        for (var child : wayfaring$children) {
            if (!(child instanceof class_339 widget) || !widget.field_22764 || widget instanceof class_7842
                || widget == wayfaring$fov || widget == wayfaring$reset || widget == wayfaring$mods
                || widget == wayfaring$previous || widget == wayfaring$next) continue;
            if (widget instanceof class_347 lockButton) lock = lockButton;
            else if (widget instanceof class_4185 button && widget.method_25369().equals(class_5244.field_24334) && done == null) done = button;
            else tiles.add(widget);
        }
        // Stable sort preserves registration order of any extra widgets.
        tiles.sort(Comparator.comparingInt(OptionsArt::rank));
        wayfaring$width = Math.min(540, field_22789 - Math.max(12, field_22789 / 13));
        wayfaring$height = Math.min(392, field_22790 - Math.max(8, field_22790 / 14));
        wayfaring$left = (field_22789 - wayfaring$width) / 2;
        wayfaring$top = (field_22790 - wayfaring$height) / 2;
        wayfaring$header = Math.clamp(wayfaring$height / 8, 22, 46);
        wayfaring$footer = Math.clamp(wayfaring$height / 8, 28, 40);
        int gap = Math.clamp(wayfaring$height / 72, 2, 6);
        int pad = Math.clamp(wayfaring$width / 32, 8, 17);
        int left = wayfaring$left + pad;
        int inner = wayfaring$width - pad * 2;
        int top = wayfaring$top + wayfaring$header + gap;
        int bottom = wayfaring$top + wayfaring$height - wayfaring$footer;
        int buttonY = bottom + (wayfaring$footer - 20) / 2;
        if (done != null) {
            done.method_55444(84, 20, left + inner - 84, buttonY);
            MenuArt.style(done, MenuArt.GOLD, true, "check");
        }
        if (wayfaring$mods != null) wayfaring$mods.method_55444(84, 20, left, buttonY);
        wayfaring$reset.field_22764 = wayfaring$fov != null;
        if (wayfaring$fov != null) {
            wayfaring$fov.method_55444(inner - 101, 20, left + 43, top);
            wayfaring$reset.method_55444(21, 20, left + inner - 21, top);
            top += 20 + gap;
        }
        int available = bottom - top;
        int rows = (tiles.size() + 1) / 2;
        int visible = Math.max(1, Math.min(rows, available / (15 + gap)));
        wayfaring$maxRow = Math.max(0, rows - visible);
        wayfaring$firstRow = Math.min(wayfaring$firstRow, wayfaring$maxRow);
        wayfaring$previous.field_22764 = wayfaring$next.field_22764 = wayfaring$maxRow > 0;
        wayfaring$previous.field_22763 = wayfaring$firstRow > 0;
        wayfaring$next.field_22763 = wayfaring$firstRow < wayfaring$maxRow;
        wayfaring$previous.method_55444(21, 20, field_22789 / 2 - 23, buttonY);
        wayfaring$next.method_55444(21, 20, field_22789 / 2 + 2, buttonY);
        int columnWidth = (inner - gap * 2) / 2;
        for (int i = 0; i < tiles.size(); i++) {
            class_339 tile = tiles.get(i);
            int row = i / 2 - wayfaring$firstRow;
            if (row < 0 || row >= visible) {
                wayfaring$hide(tile);
                if (lock != null && tile instanceof class_5676<?>) wayfaring$hide(lock);
                continue;
            }
            int x = left + (i % 2) * (columnWidth + gap * 2);
            int y = top + row * available / visible;
            int height = top + (row + 1) * available / visible - y - gap;
            int width = columnWidth;
            if (lock != null && tile instanceof class_5676<?>) {
                width -= 22;
                lock.method_48229(x + width + 2, y + (height - 20) / 2);
            }
            tile.method_55444(width, height, x, y);
            if (!(tile instanceof class_8662)) MenuArt.style(tile, MenuArt.GOLD, false, OptionsArt.icon(tile));
        }
    }

    @Unique
    private void wayfaring$hide(class_339 button) {
        if (button == method_25399()) method_25395(null);
        button.field_22764 = false;
        wayfaring$hidden.add(button);
    }

    @Unique
    private void wayfaring$scroll(int rows) {
        wayfaring$firstRow = Math.clamp(wayfaring$firstRow + rows, 0, wayfaring$maxRow);
        wayfaring$layout();
    }

    @Override
    public boolean method_25401(double x, double y, double dx, double dy) {
        if (super.method_25401(x, y, dx, dy)) return true;
        if (wayfaring$maxRow == 0 || dy == 0) return false;
        wayfaring$scroll(dy > 0 ? -1 : 1);
        return true;
    }

    @Override
    public void method_25420(class_332 g, int mouseX, int mouseY, float delta) {
        if (wayfaring$reset == null) {
            super.method_25420(g, mouseX, mouseY, delta);
            return;
        }
        // Fabric AFTER_INIT can add controls after the screen's init has returned.
        if (!wayfaring$children.equals(MenuArt.drawables(this))) wayfaring$layout();
        int x = wayfaring$left;
        int y = wayfaring$top;
        int width = wayfaring$width;
        int footer = y + wayfaring$height - wayfaring$footer;
        MenuArt.scene(g, field_22789, field_22790, 1);
        MenuArt.panel(g, x, y, width, wayfaring$height, MenuArt.GOLD);
        OptionsArt.banner(g, x + 2, y + 2, width - 4, wayfaring$header - 2, 1);
        OptionsArt.heading(g, "游戏选项", "gear-six", x + 12, y + wayfaring$header / 2, width - 24);
        g.method_25294(x + 3, footer, x + width - 3, footer + 1, OptionsArt.LINE);
        if (wayfaring$fov == null) return;
        int value = field_22787.field_1690.method_41808().method_41753();
        wayfaring$reset.field_22763 = value != 70 && wayfaring$fov.field_22763;
        int left = wayfaring$fov.method_46426() - 43;
        int top = wayfaring$fov.method_46427();
        g.method_25294(left, top, wayfaring$reset.method_55442(), top + 20, 0x990b151f);
        MenuArt.icon(g, "eye", left + 5, top + 4, 12, MenuArt.GOLD);
        MenuArt.text(g, "视场", left + 21, top + 6, MenuArt.INK);
        MenuArt.center(g, value == 70 ? "正常" : value + "°", wayfaring$reset.method_46426() - 18, top + 6, MenuArt.GOLD);
    }
}
