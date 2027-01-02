package local.plaincraftworldgenmenu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.terraformersmc.modmenu.gui.ModsScreen;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_4068;
import net.minecraft.class_437;
import net.minecraft.class_5676;

/** Client render thread only. Textures are loaded and reloaded by Minecraft. */
public final class MenuArt {
    public interface Layers {
        List<class_4068> wayfaring$drawables();
    }

    // Input-only overlays, including Smooth GUI's configuration button, lay themselves out.
    public static List<class_4068> drawables(class_437 screen) {
        return ((Layers) screen).wayfaring$drawables();
    }

    public static final int GOLD = 0xfff1cf89;
    public static final int INK = 0xfffcf5df;
    public static final int FAINT = 0xffb5c1c0;
    private static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("plaincraft.menu.enabled", "true"));
    private static final Map<String, Image> IMAGES = new HashMap<>();
    private static final Map<String, Integer> ICONS = new HashMap<>();
    private static final Map<class_339, Skin> STYLES = new WeakHashMap<>();
    private record Image(class_2960 id, int width, int height) {}
    private record Skin(int accent, boolean primary, String icon, String card) {}

    static {
        for (int i = 1; i <= 7; i++) {
            texture("scene-" + i, 1536, 864);
            texture("low-" + i, 640, 360);
            texture("edge-" + i, 384, 216);
        }
        texture("logo", 1150, 340);
        texture("support/cup", 30, 30);
        texture("tht", 240, 240);
        texture("auto", 1248, 354);
        texture("terrain", 1248, 354);
        texture("chunk", 300, 110);
        texture("icons", 640, 640);
        texture("saplings", 736, 32);
        for (String key : new String[]{"road", "river", "wall"}) texture(key, 560, 104);
        // 10 columns of Phosphor Regular glyphs, 64 px per cell.
        String names = """
            arrow-counter-clockwise arrow-left arrow-up-right bridge caret-down caret-left caret-right castle-turret chart-bar chat-circle-dots
            check compass copy cpu crown-simple cube dice-five eye fish flask
            flower folder-open game-controller gear-six globe globe-hemisphere-east hammer house info keyboard
            leaf magnifying-glass map-trifold monitor mountains package palette path pause paw-print
            pencil-simple person-arms-spread plant play plugs plus plus-square ruler scroll sign-out
            skull sliders-horizontal slideshow speaker-high speedometer squares-four sun-horizon sword t-shirt terminal-window
            translate trash treasure-chest tree tree-evergreen user users-three wall warning-circle wave-sine
            waves x caret-up lock-simple dots-six-vertical stack image sun coffee sparkle
            arrow-right arrow-up arrow-down dots-three cloud cube-transparent
            """;
        for (String key : names.strip().split("\\s+")) ICONS.put(key, ICONS.size());
        ICONS.put("home", ICONS.get("house"));
    }

    private MenuArt() {}

    private static void texture(String key, int width, int height) {
        IMAGES.put(key, new Image(class_2960.method_60655("wayfaring_menu", "textures/gui/" + key + ".png"), width, height));
    }

    public static boolean enabled() {
        return ENABLED;
    }

    public static boolean reduced() {
        return Boolean.getBoolean("plaincraft.autotune.reducedEffects");
    }

    public static void mods(class_437 parent) {
        if (FabricLoader.getInstance().isModLoaded("modmenu")) {
            class_310.method_1551().method_1507(new ModsScreen(parent));
        }
    }

    public static void scene(class_332 g, int width, int height, int index) {
        wallpaper(g, width, height, index, 1);
    }

    static void wallpaper(class_332 g, int width, int height, int index, float alpha) {
        if (width < 1 || height < 1 || alpha <= 0) return;
        WallpaperFrame frame = WallpaperFrame.fit(width, height);
        Image picture = IMAGES.get((reduced() ? "low-" : "scene-") + index);
        Image edge = IMAGES.get("edge-" + index);
        int right = frame.x() + frame.width();
        int bottom = frame.y() + frame.height();
        RenderSystem.enableBlend();
        if (alpha < 1) g.method_51422(1, 1, 1, alpha);
        // The atlas stores pre-softened reflections. Draw disjoint regions so a fade never
        // composites the next picture twice and reduced-effects mode needs no blur pass.
        if (frame.x() > 0) g.method_25293(edge.id, 0, 0, frame.x(), height, 0, 0, 96, 216, 384, 216);
        if (right < width) g.method_25293(edge.id, right, 0, width - right, height, 288, 0, 96, 216, 384, 216);
        if (frame.y() > 0) g.method_25293(edge.id, 0, 0, width, frame.y(), 96, 0, 192, 108, 384, 216);
        if (bottom < height) g.method_25293(edge.id, 0, bottom, width, height - bottom, 96, 108, 192, 108, 384, 216);
        g.method_25293(picture.id, frame.x(), frame.y(), frame.width(), frame.height(),
                0, 0, picture.width, picture.height, picture.width, picture.height);
        if (alpha < 1) g.method_51422(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    public static void image(class_332 g, String key, int x, int y, int w, int h) {
        image(g, key, x, y, w, h, 1.0f);
    }

    public static void image(class_332 g, String key, int x, int y, int w, int h, float alpha) {
        if (w < 1 || h < 1 || alpha <= 0) return;
        if ("tree".equals(key)) key = "scene-7";
        if (key.startsWith("scene-") && reduced()) key = "low-" + key.substring(6);
        Image image = IMAGES.get(key);
        if (image == null) return;
        float scale = Math.max((float) w / image.width, (float) h / image.height);
        int sampleW = Math.max(1, Math.round(w / scale));
        int sampleH = Math.max(1, Math.round(h / scale));
        RenderSystem.enableBlend();
        if (alpha < 1.0f) g.method_51422(1, 1, 1, alpha);
        g.method_25293(image.id, x, y, w, h, (image.width - sampleW) * .5f, (image.height - sampleH) * .5f,
                sampleW, sampleH, image.width, image.height);
        if (alpha < 1.0f) g.method_51422(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    public static void icon(class_332 g, String key, int x, int y, int size, int color) {
        Integer cell = ICONS.get(key);
        if (cell == null || size < 1) return;
        RenderSystem.enableBlend();
        g.method_51422((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
        g.method_25293(IMAGES.get("icons").id, x, y, size, size, cell % 10 * 64, cell / 10 * 64, 64, 64, 640, 640);
        g.method_51422(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    static void sapling(class_332 g, String label, int x, int y) {
        int index = switch (label) {
            case "阿加托斯" -> 0;
            case "猴面包树" -> 1;
            case "催化树", "水边催化树" -> 4;
            case "椰子树" -> 6;
            case "猎隼树", "水边猎隼树" -> 7;
            case "翠鸟树", "水边翠鸟树" -> 8;
            case "苹果树" -> 10;
            case "红树林" -> 11;
            case "棕榈树", "干旱水岸棕榈" -> 13;
            case "红杉", "巨型红杉" -> 15;
            case "追愿树" -> 18;
            case "温蒂树" -> 20;
            case "妖怪树" -> 22;
            default -> -1;
        };
        if (index < 0) {
            icon(g, "tree-evergreen", x, y, 16, 0xffbfd891);
            return;
        }
        RenderSystem.enableBlend();
        g.method_25293(IMAGES.get("saplings").id, x, y, 16, 16, index * 32, 0, 32, 32, 736, 32);
        RenderSystem.disableBlend();
    }

    public static void panel(class_332 g, int x, int y, int w, int h, int accent) {
        g.method_25296(x, y, x + w, y + h, 0xf41a2832, 0xf509121c);
        g.method_49601(x, y, w, h, 0x74000000 | (accent & 0xffffff));
        g.method_49601(x + 2, y + 2, w - 4, h - 4, 0x22ffffff);
    }

    public static void button(class_332 g, int x, int y, int w, int h, int accent,
                              boolean hovered, boolean primary, boolean enabled) {
        boolean highlight = enabled && (hovered || primary);
        int rgb = accent & 0xffffff;
        int top = highlight ? accent : enabled ? 0xf6253440 : 0xb0132028;
        int bottom = highlight ? 0xff000000 | ((rgb & 0xfcfcfc) >> 2) * 3 : 0xe7111b25;
        g.method_25296(x, y, x + w, y + h, top, bottom);
        g.method_49601(x, y, w, h, highlight ? 0xffffefd4 : enabled ? 0x80000000 | rgb : 0x40768792);
        if (highlight && w > 6 && h > 6) g.method_49601(x + 2, y + 2, w - 4, h - 4, 0x60302315);
    }

    public static void text(class_332 g, String text, int x, int y, int color) {
        g.method_51433(class_310.method_1551().field_1772, text, x, y, color, false);
    }

    public static void center(class_332 g, String text, int cx, int y, int color) {
        text(g, text, cx - class_310.method_1551().field_1772.method_1727(text) / 2, y, color);
    }

    public static String fit(String text, int maxWidth) {
        if (maxWidth < 1) return "";
        class_327 font = class_310.method_1551().field_1772;
        if (font.method_1727(text) <= maxWidth) return text;
        return font.method_27523(text, Math.max(0, maxWidth - font.method_1727("…"))) + "…";
    }

    public static void style(class_339 widget, int accent, boolean primary) {
        style(widget, accent, primary, null);
    }

    public static void style(class_339 widget, int accent, boolean primary, String icon) {
        STYLES.put(widget, new Skin(accent, primary, icon, null));
    }

    public static void card(class_339 widget, String key, int accent) {
        STYLES.put(widget, new Skin(accent, false, null, key));
    }

    public static boolean drawWidget(class_332 g, class_339 widget) {
        Skin skin = STYLES.get(widget);
        if (skin == null || !ENABLED) return false;
        int x = widget.method_46426(), y = widget.method_46427();
        int w = widget.method_25368(), h = widget.method_25364();
        boolean keyboard = widget.method_25370() && class_310.method_1551().method_48186().method_48183();
        boolean focus = (widget.method_49606() || keyboard) && widget.field_22763;
        String label = widget.method_25369().getString();
        if (skin.card != null) {
            image(g, skin.card, x, y, w, h);
            g.method_25296(x, y, x + w, y + h, focus ? 0x08081a25 : 0x36071a26, 0xf807121b);
            g.method_49601(x, y, w, h, focus ? skin.accent : 0x92000000 | (skin.accent & 0xffffff));
            if ("tree".equals(skin.card) && h > 23 && w > 110) {
                image(g, "tht", x + w - h + 2, y + 2, h - 4, h - 4);
            }
            String glyph = switch (skin.card) {
                case "road" -> "path";
                case "wall" -> "castle-turret";
                case "river" -> "waves";
                case "tree" -> "tree-evergreen";
                case "auto" -> "cpu";
                case "terrain" -> "mountains";
                default -> "cube";
            };
            int offset = w > 92 ? 19 : 4;
            if (offset > 4) icon(g, glyph, x + 4, y + h - 15, 13, skin.accent);
            text(g, fit(label, w - offset - 13), x + offset, y + h - 12, widget.field_22763 ? INK : FAINT);
            icon(g, "caret-right", x + w - 13, y + h - 13, 10, skin.accent);
            return true;
        }
        if (label.isEmpty() && skin.icon == null) {
            button(g, x, y, w, h, skin.accent, false, false, widget.field_22763);
            if (focus) g.method_49601(x, y, w, h, skin.accent);
            return true;
        }
        boolean primary = skin.primary || (widget instanceof class_5676<?> cycle
                && Boolean.TRUE.equals(cycle.method_32603()) && MenuPages.of(class_310.method_1551().field_1755) == MenuPages.RULES);
        button(g, x, y, w, h, skin.accent, focus, primary, widget.field_22763);
        int color = !widget.field_22763 ? 0xff84939c : focus || primary ? 0xff211a12 : INK;
        int size = Math.min(14, h - 6);
        int pad = 0;
        if (skin.icon != null && size > 0 && (w >= size + 24 || label.isEmpty())) {
            int offset = label.isEmpty() ? (w - size) / 2 : 4;
            icon(g, skin.icon, x + offset, y + (h - size) / 2, size, color == INK ? skin.accent : color);
            pad = size + 4;
        }
        center(g, fit(label, w - 6 - pad), x + (w + pad) / 2, y + (h - 8) / 2, color);
        return true;
    }
}
