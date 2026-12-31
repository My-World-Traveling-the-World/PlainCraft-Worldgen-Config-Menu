package local.plaincraftworldgenmenu;

import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_332;

/** One integrated-server start, including time spent in the optional mini-game screen. */
public final class SnapshotOverlay {
    private static SnapshotOverlay current;
    private final long started = System.nanoTime();
    private final Supplier<?> tree = source("plaincraft_erdtree_sanctuary");
    private final Supplier<?> city = source("ac_nailong_1");

    private static Supplier<?> source(String id) {
        Object entry = FabricLoader.getInstance().getObjectShare().get(id + ":import_progress_v1");
        return entry instanceof Supplier<?> read ? read : null;
    }

    public static void begin() {
        if (MenuArt.enabled()) current = new SnapshotOverlay();
    }

    public static void end() {
        current = null;
    }

    public static boolean preparing() {
        return current != null;
    }

    record Progress(String stage, long done, long total, boolean finished) {
        static Progress read(Supplier<?> source, long started) {
            if (source == null) return null;
            // FastQuit may leave the previous world's last snapshot in ObjectShare.
            if (!(source.get() instanceof Map<?, ?> map)
                    || !(map.get("time") instanceof Long updated) || updated - started < 0
                    || !(map.get("stage") instanceof String stage)
                    || stage.equals("检查存档") || stage.equals("核对地形快照")) {
                return null;
            }
            long total = map.get("total") instanceof Long count ? Math.max(0, count) : 0;
            long done = map.get("done") instanceof Long n ? Math.clamp(n, 0L, total) : 0;
            return new Progress(stage, done, total, Boolean.TRUE.equals(map.get("finished")));
        }

        String counter() {
            return total > 0 ? done + " / " + total : "";
        }
    }

    public static void render(class_332 g, int w, int h) {
        if (current == null) return;
        Progress tree = Progress.read(current.tree, current.started);
        Progress city = Progress.read(current.city, current.started);
        if (tree != null && tree.finished) tree = null;
        if (city != null && city.finished) city = null;
        if (tree == null && city == null) return;

        int width = Math.min(w - 24, 316);
        int x = (w - width) / 2;
        int rows = tree != null && city != null ? 2 : 1;
        int height = 40 + 40 * rows;
        int y = (h - height) / 2;
        long seconds = (System.nanoTime() - current.started) / 1_000_000_000L;
        // Cover the vanilla spawn percentage, which has a different denominator.
        g.method_25294(x, y, x + width, y + height, 0xff101923);
        MenuArt.panel(g, x, y, width, height, MenuArt.GOLD);
        OptionsArt.banner(g, x + 2, y + 2, width - 4, 26, 3);
        OptionsArt.heading(g, "准备世界", "map-trifold", x + 10, y + 15, width - 96);
        String elapsed = seconds + " 秒";
        MenuArt.text(g, elapsed, x + width - 11 - MenuControls.width(elapsed), y + 11, MenuArt.INK);
        int row = y + 36;
        if (tree != null) {
            draw(g, tree, "黄金树", "tree", MenuArt.GOLD, x + 11, row, width - 22);
            row += 40;
        }
        if (city != null) draw(g, city, "圣名之城", "castle-turret", 0xffafdce7, x + 11, row, width - 22);
    }

    private static void draw(class_332 g, Progress item, String name, String icon, int accent,
                             int x, int y, int width) {
        MenuArt.icon(g, icon, x, y, 14, accent);
        MenuArt.text(g, name, x + 19, y + 3, accent);
        String count = item.counter();
        MenuArt.text(g, count, x + width - MenuControls.width(count), y + 3, MenuArt.INK);
        MenuArt.text(g, MenuArt.fit(item.stage, width), x, y + 18, MenuArt.FAINT);
        if (item.total > 0) {
            int fill = (int)(item.done / (double)item.total * width);
            g.method_25294(x, y + 31, x + width, y + 33, 0xff34414a);
            g.method_25294(x, y + 31, x + fill, y + 33, accent);
        }
    }
}
