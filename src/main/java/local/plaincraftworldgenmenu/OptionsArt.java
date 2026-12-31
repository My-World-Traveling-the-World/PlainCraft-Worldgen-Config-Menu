package local.plaincraftworldgenmenu;

import com.terraformersmc.modmenu.ModMenu;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_350;
import net.minecraft.class_364;
import net.minecraft.class_4069;
import net.minecraft.class_4185;
import net.minecraft.class_4264;
import net.minecraft.class_437;
import net.minecraft.class_446;
import net.minecraft.class_4667;
import net.minecraft.class_5244;
import net.minecraft.class_7944;
import net.minecraft.class_8219;

import java.util.List;

/** Layout and drawing shared by the options hub and the native settings pages. */
public final class OptionsArt {
    public interface Hub {
        boolean wayfaring$isFov(class_339 slider);
    }

    public static final int VIDEO = 0xffa7ddd4;
    public static final int LINE = 0x26dbebea;
    private static final List<String> ORDER = List.of(
        "options.sounds", "options.video", "options.controls", "options.skinCustomisation",
        "options.chat", "options.language", "options.resourcepack", "options.accessibility",
        "options.online", "options.telemetry", "options.credits_and_attribution"
    );
    private static final List<String> ICONS = List.of(
        "speaker-high", "monitor", "keyboard", "t-shirt", "chat-circle-dots", "translate",
        "package", "person-arms-spread", "globe", "chart-bar", "scroll"
    );

    private OptionsArt() {}

    public static String key(class_339 widget) {
        return widget.method_25369().method_10851() instanceof class_2588 translated
            ? translated.method_11022() : "";
    }

    public static int rank(class_339 widget) {
        int rank = ORDER.indexOf(key(widget));
        return rank < 0 ? ORDER.size() : rank;
    }

    public static String icon(class_339 widget) {
        int rank = rank(widget);
        if (rank < ICONS.size()) return ICONS.get(rank);
        if (key(widget).equals("stutterfix.name")) return "speedometer";
        if (widget.method_25369().getString().startsWith("Spark")) return "chart-bar";
        return "sliders-horizontal";
    }

    public static boolean secondary(class_437 screen) {
        if (!MenuArt.enabled()) return false;
        if (screen instanceof class_7944 || screen instanceof class_8219) return true;
        if (!(screen instanceof class_4667)) return false;
        String name = screen.getClass().getName();
        return name.startsWith("net.minecraft.") || name.equals("net.wisecase2.stutterfix.gui.StutterFixOptionsGUI");
    }

    public static void secondaryWidgets(class_437 screen) {
        int accent = screen instanceof class_446 ? VIDEO : MenuArt.GOLD;
        for (class_364 child : screen.method_25396()) {
            if (child instanceof class_4264 button) {
                MenuArt.style(button, accent, button.method_25369().equals(class_5244.field_24334));
            } else if (child instanceof class_350<?> list) {
                for (Object entry : list.method_25396()) {
                    if (!(entry instanceof class_4069 row)) continue;
                    for (class_364 control : row.method_25396()) {
                        if (control instanceof class_4264 button) MenuArt.style(button, accent, false);
                    }
                }
            }
        }
    }

    public static void banner(class_332 g, int x, int y, int width, int height, int scene) {
        MenuArt.image(g, "scene-" + scene, x, y, width, height, 0.52f);
        g.method_25296(x, y, x + width, y + height, 0x6b12212b, 0xc209131c);
        g.method_25294(x, y + height - 1, x + width, y + height, LINE);
    }

    public static void heading(class_332 g, String title, String icon, int x, int cy, int maxWidth) {
        MenuArt.icon(g, icon, x, cy - 7, 14, MenuArt.GOLD);
        String label = MenuArt.fit(title, maxWidth - 22);
        MenuArt.text(g, label, x + 20, cy - 4, MenuArt.INK);
        int end = x + 28 + class_310.method_1551().field_1772.method_1727(label);
        if (end + 32 < x + maxWidth) {
            g.method_25294(end, cy, end + 30, cy + 1, 0x80f1cf89);
            g.method_25294(end, cy - 1, end + 3, cy + 2, MenuArt.GOLD);
        }
    }

    public static boolean modMenu() {
        return FabricLoader.getInstance().isModLoaded("modmenu");
    }

    public static class_4185 sparkButton(class_437 parent) {
        if (!modMenu() || !FabricLoader.getInstance().isModLoaded("plaincraft_spark_config_menu")
            || !ModMenu.hasConfigScreen("spark")) return null;
        return class_4185.method_46430(class_2561.method_43470("Spark 性能分析"), button -> {
            class_437 screen = ModMenu.getConfigScreen("spark", parent);
            if (screen != null) class_310.method_1551().method_1507(screen);
        }).method_46431();
    }
}
