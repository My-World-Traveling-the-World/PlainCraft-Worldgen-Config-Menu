package local.plaincraftworldgenmenu;

import java.lang.reflect.Constructor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_156;
import net.minecraft.class_2588;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3928;
import net.minecraft.class_437;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common artwork for the forced preparation frame and the interactive spawn loading loop. */
public final class WorldArrival {
    private static final Logger LOGGER = LoggerFactory.getLogger("Wayfaring/Menu");
    private static final String GAMES = "org.trivait.minigamesmod.";
    private static final Constructor<? extends class_437> GAME_MENU = gameMenu();

    private WorldArrival() {}

    public static boolean preparing(class_437 screen) {
        if (!MenuArt.enabled() || !(screen.method_25440().method_10851() instanceof class_2588 text)) return false;
        return switch (text.method_11022()) {
            case "createWorld.preparing", "selectWorld.data_read", "selectWorld.resource_load",
                 "dataPack.validation.working", "menu.savingLevel", "recover_world.restoring" -> true;
            default -> false;
        };
    }

    public static void landscape(class_332 g, int width, int height) {
        MenuArt.scene(g, width, height, 3);
        g.method_25296(0, 0, width, height / 2, 0x7806111c, 0x3006111c);
        g.method_25296(0, height / 2, width, height, 0x3006111c, 0xe207111b);
        // Leave the lower left free for Tips and its language-dependent line wrapping.
        MenuArt.icon(g, "compass", 12, 10, 15, MenuArt.GOLD);
        MenuArt.text(g, "云 游 四 海", 32, 14, MenuArt.INK);
    }

    public static void preparation(class_332 g, class_437 screen) {
        preparation(g, screen, screen.method_25440().getString());
    }

    public static void preparation(class_332 g, class_437 screen, String title) {
        int cy = screen.field_22790 / 2 - 4;
        preparationCard(g, screen, title, cy);
        MenuArt.center(g, MenuArt.fit(title, screen.field_22789 - 46), screen.field_22789 / 2, cy + 5, MenuArt.INK);
    }

    /** ReceivingLevelScreen draws its own translated text at height / 2 - 50. */
    public static void preparationCard(class_332 g, class_437 screen, String title, int cy) {
        int w = screen.field_22789, h = screen.field_22790;
        landscape(g, w, h);
        int cx = w / 2;
        int width = Math.min(w - 28, Math.max(214, MenuControls.width(title) + 50));
        int left = cx - width / 2;
        int top = cy - 39;
        MenuArt.panel(g, left, top, width, 78, MenuArt.GOLD);
        OptionsArt.banner(g, left + 2, top + 2, width - 4, 34, 3);
        MenuArt.icon(g, "mountains", cx - 12, top + 7, 24, MenuArt.GOLD);
        // This frame may only be presented once. Use a divider, never a fabricated percentage.
        g.method_25294(cx - 53, cy + 25, cx - 7, cy + 26, 0x85f1cf89);
        g.method_25294(cx + 7, cy + 25, cx + 53, cy + 26, 0x85f1cf89);
        MenuArt.icon(g, "sparkle", cx - 5, cy + 20, 10, MenuArt.GOLD);
    }

    private static Constructor<? extends class_437> gameMenu() {
        if (!FabricLoader.getInstance().isModLoaded("minigamesmod")) return null;
        try {
            return Class.forName(GAMES + "gui.MinigameListScreen", false, WorldArrival.class.getClassLoader())
                    .asSubclass(class_437.class).getConstructor(class_437.class);
        } catch (ReflectiveOperationException | ClassCastException | LinkageError e) {
            LOGGER.warn("Minigames screen unavailable during world loading", e);
            return null;
        }
    }

    public static boolean hasGames() {
        return GAME_MENU != null;
    }

    public static boolean openGames(class_437 parent) {
        class_310 client = class_310.method_1551();
        if (GAME_MENU == null || client.field_1755 != parent) return false;
        try {
            client.method_1507(GAME_MENU.newInstance(parent));
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOGGER.warn("Could not open Minigames during world loading", e);
            if (isGame(client.field_1755)) client.method_1507(parent);
            return false;
        }
    }

    private static boolean isGame(class_437 screen) {
        return screen != null && screen.getClass().getName().startsWith(GAMES);
    }

    /** The integrated-server loop renders frames with regular client ticks disabled. */
    public static final class Session {
        private class_3928 loading;
        private long nextTick;

        public void frame(class_437 current) {
            if (current instanceof class_3928 parent) {
                loading = parent;
                nextTick = 0;
            } else if (loading != null && isGame(current)) {
                long now = class_156.method_658();
                if (now >= nextTick) {
                    nextTick = nextTick == 0 || now - nextTick > 100 ? now + 50 : nextTick + 50;
                    current.method_25393();
                }
            } else {
                loading = null;
            }
        }

        public void finish(class_310 client) {
            if (loading != null && isGame(client.field_1755)) client.method_1507(loading);
            loading = null;
        }
    }
}
