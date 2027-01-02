package local.plaincraftworldgenmenu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_155;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_525;
import net.minecraft.class_7833;
import net.minecraft.class_7919;

public final class TitleMenu {
    private static final String AUTHORS = "共同作者　AC6 · CAIMEO · 烧烧狐狸 · 白 · 水墨春雨天";
    private static final String VERSION = "Minecraft " + class_155.method_16673().method_48019() + " / Fabric";
    private static final String CREDITS = "鸣谢与著作权说明";
    private static final List<Integer> SCENES = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7));
    private static int scene;
    private static boolean autoplay = !MenuArt.reduced();
    static {
        Collections.shuffle(SCENES);
    }

    private final class_437 screen;
    private final MenuControls controls;
    private final class_4185 single, multi, realms, options, quit, language, mods, access, create, credits;
    private final class_4185 previous, next, play, games, catalogue, support;
    private final List<class_4185> dots = new ArrayList<>();
    private final boolean demo;
    private long lastChange = class_156.method_658();
    private int oldScene = scene;

    public static class_4185 realmsButton(class_437 screen) {
        return MenuControls.find(screen, "menu.online");
    }

    public TitleMenu(class_437 screen, Consumer<class_4185> register, class_4185 originalRealms) {
        this.screen = screen;
        controls = new MenuControls(screen, register);
        demo = class_310.method_1551().method_1530();
        single = controls.bind(demo ? "menu.playdemo" : "menu.singleplayer");
        multi = controls.bind(demo ? "menu.resetdemo" : "menu.multiplayer");
        if (originalRealms != null && realmsButton(screen) == null) register.accept(originalRealms);
        realms = controls.bind("menu.online");
        options = controls.bind("menu.options");
        quit = controls.bind("menu.quit");
        language = controls.bind("options.language");
        access = controls.bind("options.accessibility");
        credits = controls.bind("title.credits");
        mods = modButton();
        games = shortcutFor("org.trivait.minigamesmod.gui.widget.MinigamesButton", "小游戏");
        catalogue = shortcutFor("com.mrcrayfish.catalogue.client.screen.widget.CatalogueIconButton", "模组目录");
        support = controls.add(SupportScreen.TITLE, button ->
                class_310.method_1551().method_1507(new SupportScreen(screen, SCENES.get(scene))));
        create = demo ? null : controls.add("快速创建世界",
                button -> class_525.method_31130(class_310.method_1551(), screen));
        previous = controls.add("上一张背景", button -> change(scene - 1));
        next = controls.add("下一张背景", button -> change(scene + 1));
        for (int i = 0; i < SCENES.size(); i++) {
            int index = i;
            dots.add(controls.add("背景 " + (i + 1), button -> change(index)));
        }
        play = controls.add("自动切换背景", button -> {
            autoplay = !autoplay;
            lastChange = class_156.method_658();
            oldScene = scene;
            labelPlayback();
        });
        labelPlayback();
        for (class_4185 tool : new class_4185[] {language, access, create, previous, next}) {
            if (tool != null && tool.method_51254() == null) tool.method_47400(class_7919.method_47407(tool.method_25369()));
        }
    }

    private class_4185 shortcutFor(String type, String label) {
        for (class_364 child : screen.method_25396()) {
            if (child instanceof class_4185 button && child.getClass().getName().equals(type)) {
                controls.keep(button);
                button.method_25355(class_2561.method_43470(label));
                button.method_47400(class_7919.method_47407(button.method_25369()));
                return button;
            }
        }
        return null;
    }

    private class_4185 modButton() {
        class_4185 modMenu = null;
        for (class_364 child : screen.method_25396()) {
            String name = child.getClass().getName();
            // FancyMenu creates these decorations even for screens excluded from its layout engine.
            if (child instanceof class_339 widget && name.equals("de.keksuccino.fancymenu.util.rendering.ui.widget.RendererWidget")) {
                widget.field_22764 = false;
            }
            if (child instanceof class_4185 button && name.startsWith("com.terraformersmc.modmenu.gui.widget.")) {
                modMenu = button;
                controls.keep(button);
            }
        }
        if (modMenu != null || !FabricLoader.getInstance().isModLoaded("modmenu")) return modMenu;
        return controls.add("模组菜单", button -> MenuArt.mods(screen));
    }

    private void labelPlayback() {
        class_2561 label = class_2561.method_43470(autoplay ? "暂停轮播" : "开始轮播");
        play.method_25355(label);
        play.method_47400(class_7919.method_47407(label));
    }

    private void change(int index) {
        oldScene = scene;
        scene = Math.floorMod(index, SCENES.size());
        lastChange = class_156.method_658();
    }

    private void wallpaper(class_332 g, int width, int height) {
        class_310 client = class_310.method_1551();
        long now = class_156.method_658();
        if (!client.method_1569() || client.method_18506() != null) {
            lastChange = now;
            oldScene = scene;
        } else if (autoplay && now - lastChange >= 5000) {
            change(scene + 1);
        }
        float alpha = Math.clamp((now - lastChange) / 650f, 0f, 1f);
        if (oldScene != scene && alpha < 1f && !MenuArt.reduced()) {
            MenuArt.scene(g, width, height, SCENES.get(oldScene));
            MenuArt.wallpaper(g, width, height, SCENES.get(scene), alpha);
        } else {
            MenuArt.scene(g, width, height, SCENES.get(scene));
        }
        g.method_25296(0, 0, width, height / 5, 0x6e04111c, 0x0004111c);
        g.method_25296(0, height * 3 / 4, width, height, 0x0004080e, 0xc204080e);
        horizontal(g, 0, 0, width / 4, height, 0x9007101d, 0xa2081320);
        horizontal(g, width / 4, 0, width * 61 / 100, height, 0xa2081320, 0x00071423);
    }

    private static void horizontal(class_332 g, int x1, int y1, int x2, int y2, int left, int right) {
        g.method_51448().method_22903();
        g.method_51448().method_22907(class_7833.field_40718.rotationDegrees(-90));
        g.method_25296(-y2, x1, -y1, x2, left, right);
        g.method_51448().method_22909();
    }

    public void render(class_332 g, int mouseX, int mouseY, float delta) {
        int width = screen.field_22789;
        int height = screen.field_22790;
        int margin = Math.max(8, width * 38 / 1000);
        int barY = Math.clamp(height * 45 / 1000, 13, 26);
        controls.pointer(mouseX, mouseY);
        wallpaper(g, width, height);
        MenuArt.icon(g, "compass", margin, barY - 8, 16, MenuArt.GOLD);
        MenuArt.text(g, "云 游 四 海", margin + 21, barY - 4, MenuArt.INK);
        int right = width - margin;
        int toolWidth = width >= 480 ? 68 : 22;
        if (games != null) {
            shortcut(g, games, right - toolWidth, barY - 9, toolWidth, 18, "game-controller", toolWidth > 22 ? "小游戏" : "");
            right -= toolWidth + 4;
        }
        if (catalogue != null) {
            shortcut(g, catalogue, right - toolWidth, barY - 9, toolWidth, 18, "squares-four", toolWidth > 22 ? "模组目录" : "");
            right -= toolWidth + 4;
        }
        int extensionsLeft = margin + 80;
        // Leave space for the paging button and at least one mod shortcut.
        int fullWidth = MenuControls.width(SupportScreen.TITLE) + 28;
        boolean withText = right - extensionsLeft >= fullWidth + 108;
        int supportWidth = withText ? fullWidth : 22;
        int supportX = right - supportWidth;
        support.method_55444(supportWidth, 18, supportX, barY - 9);
        if (!withText && support.method_51254() == null) {
            support.method_47400(class_7919.method_47407(support.method_25369()));
        }
        boolean hot = controls.highlighted(support);
        g.method_25296(supportX, barY - 9, right, barY + 9, hot ? 0xff684929 : 0xf0433026, 0xf0231e1d);
        g.method_49601(supportX, barY - 9, supportWidth, 18, hot ? MenuArt.GOLD : 0xb0edc780);
        MenuArt.image(g, "support/cup", supportX + 4, barY - 7, 15, 15);
        if (withText) MenuArt.text(g, SupportScreen.TITLE, supportX + 22, barY - 4, hot ? MenuArt.INK : MenuArt.GOLD);
        controls.extensions(g, extensionsLeft, supportX - 4, barY, delta);

        int w = Math.clamp(Math.min(width * 39 / 100, height * 55 / 100), 136, 300);
        int x = width * 92 / 1000;
        int center = x + w / 2;
        int h = Math.clamp(height * 65 / 1000, 17, 36);
        int gap = Math.clamp(height / 85, 3, 7);
        int small = Math.clamp(height / 18, 16, 24);
        int logoWidth = w * 121 / 100;
        int logoHeight = logoWidth * 340 / 1150;
        int titleSpace = 9 + Math.max(10, height * 6 / 100);
        int rows = realms == null ? 3 : 4;
        int total = logoHeight + titleSpace + rows * h + (rows + 1) * gap + small;
        int y = (height - total) / 2;
        MenuArt.image(g, "logo", center - logoWidth / 2, y, logoWidth, logoHeight);
        y += logoHeight;
        int wordY = y + Math.max(4, height / 60);
        String wordmark = "W A Y F A R I N G";
        int half = MenuControls.width(wordmark) / 2 + 8;
        MenuArt.center(g, wordmark, center, wordY, MenuArt.GOLD);
        horizontal(g, x + 4, wordY + 4, center - half, wordY + 5, 0x00f1cf89, MenuArt.GOLD);
        horizontal(g, center + half, wordY + 4, x + w - 4, wordY + 5, MenuArt.GOLD, 0x00f1cf89);
        diamond(g, center - half, wordY + 4, 2, MenuArt.GOLD);
        diamond(g, center + half, wordY + 4, 2, MenuArt.GOLD);
        y += titleSpace;
        action(g, single, x, y, w, h, "user", demo ? null : "单人游戏", true);
        y += h + gap;
        action(g, multi, x, y, w, h, "users-three", demo ? null : "多人游戏", true);
        if (realms != null) {
            y += h + gap;
            action(g, realms, x, y, w, h, "crown-simple", "Minecraft Realms", true);
        }
        y += h + gap;
        int halfW = (w - gap) / 2;
        action(g, options, x, y, halfW, h, "gear-six", "选项", false);
        action(g, quit, x + w - halfW, y, halfW, h, "sign-out", "退出游戏", false);
        shortcuts(g, center, y + h + 2 * gap, small, gap);
        credits(g, width, height, margin, small);
    }

    private void action(class_332 g, class_4185 button, int x, int y, int w, int h,
                        String icon, String label, boolean full) {
        if (button == null || !button.field_22764) return;
        button.method_55444(w, h, x, y);
        boolean hot = controls.highlighted(button);
        boolean gold = hot || (button == single && button.field_22763);
        if (gold) {
            horizontal(g, x, y, x + w / 2, y + h, hot ? 0xffdbb571 : 0xffb99354, 0xfff7dea2);
            horizontal(g, x + w / 2, y, x + w, y + h, 0xfff7dea2, hot ? 0xfff1d69c : 0xffdec18a);
        } else {
            horizontal(g, x, y, x + w, y + h, 0xf019242e, 0xc9111c27);
        }
        g.method_49601(x, y, w, h, gold ? 0xffffe9b3 : 0x85e2c995);
        g.method_49601(x + 2, y + 2, w - 4, h - 4, gold ? 0x88664420 : 0x20e7dabb);
        int color = !button.field_22763 ? 0xff838b8f : gold ? 0xff302518 : MenuArt.INK;
        int size = Math.min(h - 6, 15);
        int available = w - (full ? size * 2 + 12 : size + 10);
        String text = MenuArt.fit(label == null ? button.method_25369().getString() : label, available);
        int iconX = full ? x + Math.max(5, w / 14) : x + (w - MenuControls.width(text) - size - 4) / 2;
        MenuArt.icon(g, icon, iconX, y + (h - size) / 2, size, !gold && button.field_22763 ? MenuArt.GOLD : color);
        MenuArt.center(g, text, x + w / 2 + (full ? 0 : (size + 4) / 2), y + (h - 8) / 2, color);
        if (full) diamond(g, x + w - Math.max(10, w / 10), y + h / 2, 2, gold ? color : 0x99efd598);
    }

    private void shortcuts(class_332 g, int center, int y, int h, int gap) {
        int modWidth = mods == null ? 0 : 66;
        int x = center - ((create == null ? 2 : 3) * (h + gap) + modWidth) / 2;
        shortcut(g, language, x, y, h, h, "translate", "");
        x += h + gap;
        if (mods != null) {
            shortcut(g, mods, x, y, modWidth, h, "package", "模组菜单");
            x += modWidth + gap;
        }
        shortcut(g, access, x, y, h, h, "person-arms-spread", "");
        if (create != null) shortcut(g, create, x + h + gap, y, h, h, "plus-square", "");
    }

    private void shortcut(class_332 g, class_4185 button, int x, int y, int w, int h, String icon, String label) {
        g.method_25294(x, y, x + w, y + h, 0x78071420);
        g.method_49601(x, y, w, h, 0x5eead9b4);
        controls.button(g, button, x, y, w, h, icon, label, false);
    }

    private void carousel(class_332 g, int right, int y, int h) {
        int step = Math.min(12, h / 2 + 1);
        int x = right - 3 * h - dots.size() * step;
        g.method_25294(x - 2, y - 2, right + 2, y + h + 2, 0x60101621);
        controls.button(g, previous, x, y, h, h, "caret-left", "", false);
        x += h;
        for (int i = 0; i < dots.size(); i++) {
            class_4185 dot = dots.get(i);
            dot.method_55444(step, h, x, y);
            boolean active = scene == i || controls.highlighted(dot);
            diamond(g, x + step / 2, y + h / 2, active ? 3 : 2, active ? MenuArt.GOLD : 0x99ffffff);
            x += step;
        }
        controls.button(g, next, x, y, h, h, "caret-right", "", false);
        controls.button(g, play, x + h, y, h, h, autoplay ? "pause" : "play", "", false);
    }

    private static void diamond(class_332 g, int x, int y, int size, int color) {
        for (int row = 1 - size; row < size; row++) {
            int radius = size - 1 - Math.abs(row);
            g.method_25294(x - radius, y + row, x + radius + 1, y + row + 1, color);
        }
    }

    private void credits(class_332 g, int width, int height, int margin, int small) {
        int y = height - Math.max(11, height / 50 + 8);
        int versionWidth = MenuControls.width(VERSION);
        int creditWidth = MenuControls.width(CREDITS) + 16;
        int left = margin + versionWidth;
        int right = width - margin - creditWidth;
        boolean stack = MenuControls.width(AUTHORS) + 15 > right - left;
        int creditY = stack ? y - 13 : y;
        carousel(g, width - margin, creditY - small - Math.max(8, height / 40), small);
        MenuArt.text(g, VERSION, margin, creditY, MenuArt.FAINT);
        MenuArt.center(g, AUTHORS, stack ? width / 2 : (left + right) / 2, y, 0xffdfdfd6);
        if (credits != null) {
            credits.method_55444(creditWidth, 12, right, creditY - 2);
            int color = controls.highlighted(credits) ? MenuArt.GOLD : MenuArt.INK;
            MenuArt.text(g, CREDITS, right, creditY, color);
            MenuArt.icon(g, "arrow-up-right", width - margin - 11, creditY - 1, 10, color);
        }
    }
}
