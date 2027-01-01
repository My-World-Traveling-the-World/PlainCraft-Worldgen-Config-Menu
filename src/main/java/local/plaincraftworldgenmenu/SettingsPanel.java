package local.plaincraftworldgenmenu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import local.plaincraftworldgenmenu.mixin.DescriptionText;
import local.plaincraftworldgenmenu.mixin.NumberBounds;
import local.plaincraftworldgenmenu.mixin.SelectionLabel;
import me.shedaniel.clothconfig2.api.AbstractConfigEntry;
import me.shedaniel.clothconfig2.gui.ClothConfigScreen;
import me.shedaniel.clothconfig2.gui.entries.BooleanListEntry;
import me.shedaniel.clothconfig2.gui.entries.DoubleListEntry;
import me.shedaniel.clothconfig2.gui.entries.SelectionListEntry;
import me.shedaniel.clothconfig2.gui.entries.SubCategoryListEntry;
import me.shedaniel.clothconfig2.gui.entries.TextFieldListEntry;
import me.shedaniel.clothconfig2.gui.entries.TextListEntry;
import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_410;
import net.minecraft.class_4185;
import net.minecraft.class_437;

import static local.plaincraftworldgenmenu.MenuArt.*;

/** The original Cloth entries remain the source of validation, defaults and save callbacks. */
public final class SettingsPanel extends class_437 {
    private record Theme(String key, String title, String glyph, int accent) {}
    private static final Map<String, Theme> THEMES = Map.of(
            "自动调优配置", new Theme("auto", "自动调优", "cpu", 0xff92d6d2),
            "世界生成配置", new Theme("terrain", "世界生成", "mountains", 0xffc3d8fa),
            "巨树生成配置", new Theme("tree", "巨树森林", "tree-evergreen", 0xffc5df90),
            "区块预生成配置", new Theme("chunk", "区块预生成", "cube", 0xffc3bafa));

    private final class_437 parent;
    private final ClothConfigScreen source;
    private final Theme theme;
    private final Map<String, List<Row>> groups = new LinkedHashMap<>();
    private final List<Row> all = new ArrayList<>();
    private final List<class_339> controls = new ArrayList<>();
    private final List<Row> visible = new ArrayList<>();
    private List<Row> matches = List.of();
    private class_342 search;
    private String query = "";
    private String category;
    private int left, top, width, height, rail, body, footer, rowHeight, rowCount, first, firstGroup, groupCount;
    private Row dragging;
    private String status = "";

    public static class_437 wrap(class_437 parent, class_437 screen) {
        if (!(screen instanceof ClothConfigScreen cloth) || !cloth.isEditable()) return null;
        Theme theme = THEMES.get(screen.method_25440().getString());
        if (theme == null) return null;
        SettingsPanel panel = new SettingsPanel(parent, cloth, theme);
        for (var category : cloth.getCategorizedEntries().entrySet()) {
            for (var entry : category.getValue()) {
                if (!panel.add(category.getKey().getString(), entry)) return null;
            }
        }
        if (panel.groups.isEmpty()) return null;
        panel.category = panel.all.stream().filter(r -> !r.note).map(r -> r.group).findFirst()
                .orElse(panel.groups.keySet().iterator().next());
        return panel;
    }

    private SettingsPanel(class_437 parent, ClothConfigScreen source, Theme theme) {
        super(source.method_25440());
        this.parent = parent;
        this.source = source;
        this.theme = theme;
    }

    private boolean add(String group, AbstractConfigEntry<?> entry) {
        if (entry instanceof SubCategoryListEntry sub) {
            for (var child : sub.getValue()) {
                if (!add(sub.getCategoryName().getString(), child)) return false;
            }
            return true;
        }
        if (!(entry instanceof BooleanListEntry || entry instanceof SelectionListEntry<?>
                || entry instanceof TextFieldListEntry<?> || entry instanceof TextListEntry)) return false;
        // Children of collapsed sections normally acquire their screen during Cloth's first render.
        entry.setScreen(source);
        Row row = new Row(group, entry);
        groups.computeIfAbsent(group, ignored -> new ArrayList<>()).add(row);
        all.add(row);
        return true;
    }

    private final class Row {
        final String group, label, description, searchable;
        final AbstractConfigEntry<?> entry;
        final boolean note, species;
        final double min, max;
        int y, trackX, trackWidth;
        class_342 edit;
        class_4185 value, reset;

        Row(String group, AbstractConfigEntry<?> entry) {
            this.group = group;
            this.entry = entry;
            note = entry instanceof TextListEntry;
            String name = entry.getFieldName().getString();
            species = theme.key.equals("tree") && name.startsWith("[") && name.contains("  (");
            label = species ? name.substring(name.indexOf(']') + 1, name.indexOf("  (")).strip() : name;
            String tooltip = entry instanceof TooltipListEntry<?> tip
                    ? tip.getTooltip().map(lines -> Arrays.stream(lines).map(class_2561::getString)
                    .collect(Collectors.joining(" "))).orElse("") : "";
            if (entry instanceof DescriptionText text) tooltip = text.wayfaring$text().getString();
            description = species ? name.substring(name.indexOf("  (") + 3, name.length() - 1) : tooltip;
            searchable = (group + " " + name + " " + tooltip).toLowerCase(Locale.ROOT);
            if (entry instanceof NumberBounds bounds && bounds.wayfaring$minimum() instanceof Number lower
                    && bounds.wayfaring$maximum() instanceof Number upper) {
                min = lower.doubleValue();
                max = upper.doubleValue();
            } else {
                min = max = 0;
            }
        }

        void press(int index) {
            ((class_4185) entry.method_25396().get(index)).method_25306();
        }

        void restore() {
            if (entry.getDefaultValue().isPresent()) press(1);
            if (edit != null) edit.method_1852(rawText());
            if (value != null) value.method_25355(literal(display()));
        }

        String rawText() {
            return ((class_342) entry.method_25396().getFirst()).method_1882();
        }

        String error() {
            if (entry.getValue() instanceof Double d && !Double.isFinite(d)) return "请输入有限数值";
            return entry.getConfigError().map(class_2561::getString).orElse("");
        }

        String display() {
            Object data = entry.getValue();
            if (data instanceof Boolean b) return b ? "开启" : "关闭";
            if (entry instanceof SelectionLabel renderer) return renderer.wayfaring$label().apply(data).getString();
            return String.valueOf(data);
        }

        void mount(int y, int x, int right) {
            this.y = y;
            if (note) return;
            int mid = y + (rowHeight - 18) / 2;
            int size = Math.min(118, (right - x - 23) / 2);
            int start = right - 23 - size;
            reset = control("↶", right - 19, mid, 19, 18, false, this::restore);
            if (entry instanceof TextFieldListEntry<?> field) {
                boolean slider = max > min && max - min <= 100000 && right - x >= 247;
                trackWidth = slider ? size - 65 : 0;
                trackX = start;
                if (slider) start = right - 78;
                edit = new class_342(field_22793, start, mid + 1, right - 23 - start, 16, literal(label));
                edit.method_1880(999999);
                edit.method_1852(rawText());
                edit.method_1863(s -> {
                    field.setValue(s);
                    status = "";
                });
                register(edit);
            } else {
                value = control(display(), start, mid, size, 18, false, () -> {
                    press(0);
                    value.method_25355(literal(display()));
                });
            }
        }

        void slide(double x) {
            double next = min + Math.clamp((x - trackX) / trackWidth, 0, 1) * (max - min);
            edit.method_1852(entry instanceof DoubleListEntry
                    ? Double.toString(Math.round(next * 1000) / 1000.0) : Long.toString(Math.round(next)));
        }

        void paint(class_332 g, int x, int right, boolean hovered) {
            int centerY = y + rowHeight / 2;
            g.method_25294(x, y + rowHeight - 1, right, y + rowHeight, 0x20e7f9ff);
            if (hovered) g.method_25294(x, y, right, y + rowHeight - 1, 0x0cffffff);
            if (note) {
                text(g, fit(description, right - x - 4), x + 2, centerY - 4, FAINT);
                return;
            }
            String error = error();
            String hint = error.isEmpty() ? description : error;
            if (species) {
                sapling(g, label, x, centerY - 8);
                x += 19;
            }
            int lineWidth = right - 31 - Math.min(118, (right - left - rail - 39) / 2) - x;
            boolean detail = !hint.isBlank() && rowHeight >= 28;
            text(g, fit(label, lineWidth), x + 2, centerY - (detail ? 10 : 4), error.isEmpty() ? INK : 0xffff9377);
            if (detail) text(g, fit(hint, lineWidth), x + 2, centerY + 2, error.isEmpty() ? FAINT : 0xffff9377);
            reset.field_22763 = entry.getDefaultValue().isPresent()
                    && (!error.isEmpty() || !Objects.equals(entry.getDefaultValue().get(), entry.getValue()));
            if (entry.getValue() instanceof Boolean on) style(value, theme.accent, on);
            if (edit != null) edit.method_1868(error.isEmpty() ? theme.accent : 0xffff9377);
            if (trackWidth > 0 && entry.getValue() instanceof Number number) {
                int handle = trackX + (int) (trackWidth * Math.clamp((number.doubleValue() - min) / (max - min), 0, 1));
                g.method_25294(trackX, centerY, trackX + trackWidth, centerY + 2, 0x60849cab);
                g.method_25294(trackX, centerY, handle, centerY + 2, theme.accent);
                g.method_25294(handle - 2, centerY - 3, handle + 2, centerY + 5, theme.accent);
            }
        }
    }

    private static class_2561 literal(String message) {
        return class_2561.method_43470(message);
    }

    private void register(class_339 widget) {
        controls.add(widget);
        method_37063(widget);
    }

    private class_4185 control(String label, int x, int y, int w, int h, boolean primary, Runnable onPress) {
        class_4185 button = class_4185.method_46430(literal(label), ignored -> onPress.run())
                .method_46434(x, y, w, h).method_46431();
        style(button, theme.accent, primary);
        register(button);
        return button;
    }

    @Override
    protected void method_25426() {
        controls.clear();
        width = Math.min(650, field_22789 - 16);
        height = Math.min(454, field_22790 - 14);
        left = (field_22789 - width) / 2;
        top = (field_22790 - height) / 2;
        rail = Math.clamp(width / 4, 82, 148);
        body = top + Math.clamp(height / 6, 34, 66);
        footer = top + height - 32;
        int available = footer - body - 22;
        rowCount = Math.max(1, available / (height < 275 ? 26 : 32));
        rowHeight = available / rowCount;
        groupCount = Math.max(1, (footer - body - 28) / 22);
        int searchWidth = Math.min(width / 3, 170);
        search = new class_342(field_22793, left + width - searchWidth - 10, (body + top) / 2 - 9,
                searchWidth, 18, literal("搜索设置"));
        search.method_47404(literal("搜索设置…"));
        search.method_1852(query);
        search.method_1863(s -> {
            query = s;
            first = 0;
            refresh();
        });
        method_37063(search);
        refresh();
    }

    private void select(String key) {
        category = key;
        first = 0;
        status = "";
        if (query.isEmpty()) refresh();
        else search.method_1852("");
    }

    private void refresh() {
        if (controls.contains(method_25399())) method_25395(null);
        controls.forEach(this::method_37066);
        controls.clear();
        visible.clear();
        dragging = null;
        int right = left + width;
        String needle = query.strip().toLowerCase(Locale.ROOT);
        matches = needle.isEmpty() ? groups.get(category)
                : all.stream().filter(r -> r.searchable.contains(needle)).toList();
        first = Math.clamp(first, 0, Math.max(0, matches.size() - rowCount));
        firstGroup = Math.clamp(firstGroup, 0, Math.max(0, groups.size() - groupCount));
        List<String> names = List.copyOf(groups.keySet());
        for (int i = firstGroup; i < Math.min(firstGroup + groupCount, names.size()); i++) {
            String name = names.get(i);
            control(name, left + 5, body + 5 + (i - firstGroup) * 22, rail - 10, 20,
                    query.isEmpty() && category.equals(name), () -> select(name));
        }
        if (groups.size() > groupCount) {
            arrows(left + 5, footer - 22, rail - 10, firstGroup, groupCount, groups.size(), true);
        }
        if (matches.size() > rowCount) arrows(right - 51, body + 2, 44, first, rowCount, matches.size(), false);
        for (int i = first; i < Math.min(first + rowCount, matches.size()); i++) {
            Row row = matches.get(i);
            row.mount(body + 22 + (i - first) * rowHeight, left + rail + 8, right - 8);
            visible.add(row);
        }
        control("重置本组", left + 6, footer + 6, 61, 20, false, this::resetGroup).field_22763 = !matches.isEmpty();
        control("取消", right - 137, footer + 6, 48, 20, false, this::method_25419);
        control("保存并返回", right - 84, footer + 6, 77, 20, true, this::save);
    }

    private void arrows(int x, int y, int w, int index, int size, int total, boolean side) {
        control("▲", x, y, w / 2 - 1, 17, false, () -> scroll(side, -size)).field_22763 = index > 0;
        control("▼", x + w / 2 + 1, y, w / 2 - 1, 17, false, () -> scroll(side, size)).field_22763 = index + size < total;
    }

    private void scroll(boolean side, int amount) {
        if (side) firstGroup += amount;
        else first += amount;
        refresh();
    }

    @Override
    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        if (vertical == 0 || y < body || y >= footer) return false;
        scroll(x < left + rail, vertical < 0 ? 1 : -1);
        return true;
    }

    @Override
    public boolean method_25402(double x, double y, int button) {
        if (button == 0) {
            for (Row row : visible) {
                if (row.trackWidth > 0 && x >= row.trackX - 2 && x <= row.trackX + row.trackWidth + 2
                        && Math.abs(y - row.y - rowHeight / 2) < 9) {
                    dragging = row;
                    row.slide(x);
                    return true;
                }
            }
        }
        return super.method_25402(x, y, button);
    }

    @Override
    public boolean method_25403(double x, double y, int button, double dx, double dy) {
        if (dragging == null) return super.method_25403(x, y, button, dx, dy);
        dragging.slide(x);
        return true;
    }

    @Override
    public boolean method_25406(double x, double y, int button) {
        dragging = null;
        return super.method_25406(x, y, button);
    }

    @Override
    public void method_25420(class_332 g, int mouseX, int mouseY, float delta) {
        scene(g, field_22789, field_22790, 4);
        g.method_25294(0, 0, field_22789, field_22790, 0x9906131e);
        panel(g, left, top, width, height, theme.accent);
        image(g, theme.key, left + 2, top + 2, width - 4, body - top - 2);
        g.method_25294(left + 2, top + 2, left + width - 2, body, 0x8704101c);
        int cy = (body + top) / 2;
        if (theme.key.equals("tree")) image(g, "tht", left + 8, cy - 14, 28, 28);
        else icon(g, theme.glyph, left + 11, cy - 10, 20, theme.accent);
        text(g, theme.title, left + 42, cy - 4, INK);
        g.method_25294(left + 2, body, left + rail, footer, 0x50031018);
        g.method_25294(left + 2, footer, left + width - 2, footer + 1, 0x44e7edf1);
        int x = left + rail + 8;
        String title = query.isBlank() ? category : "搜索结果";
        text(g, fit(title + "  ·  " + matches.size(), width - rail - 65), x, body + 7, theme.accent);
        if (matches.isEmpty()) text(g, "没有匹配的选项", x, body + 33, FAINT);
        for (Row row : visible) row.paint(g, x, left + width - 8, mouseX >= x && mouseY >= row.y && mouseY < row.y + rowHeight);
        int changes = (int) all.stream().filter(r -> !r.note && r.entry.isEdited()).count();
        String message = status.isEmpty() && changes > 0 ? "已修改 " + changes + " 项" : status;
        text(g, fit(message, width - 217), left + 73, footer + 12, status.isEmpty() ? FAINT : 0xffff957d);
    }

    @Override
    public void method_25394(class_332 g, int mouseX, int mouseY, float delta) {
        super.method_25394(g, mouseX, mouseY, delta);
        if (mouseX < left + rail || mouseX > left + width - 8) return;
        for (Row row : visible) {
            if (mouseY < row.y || mouseY >= row.y + rowHeight) continue;
            int start = row.note ? left + width : row.edit != null ? row.edit.method_46426() : row.value.method_46426();
            if (mouseX >= start || row.trackWidth > 0 && mouseX >= row.trackX) continue;
            String tip = row.error();
            if (tip.isEmpty()) tip = row.note ? row.description : row.label + (row.description.isEmpty() ? "" : "\n" + row.description);
            if (!tip.isBlank()) g.method_51447(field_22793, field_22793.method_1728(literal(tip), Math.min(width - 30, 270)), mouseX, mouseY);
        }
    }

    private void resetGroup() {
        field_22787.method_1507(new class_410(yes -> {
            if (yes) matches.forEach(Row::restore);
            field_22787.method_1507(this);
        }, class_2561.method_43471("wayfaring_menu.dialog.reset_settings"),
                class_2561.method_43471("wayfaring_menu.dialog.reset_settings.body")));
    }

    private void save() {
        for (Row row : all) {
            if (row.note || row.error().isEmpty()) continue;
            select(row.group);
            first = groups.get(row.group).indexOf(row);
            firstGroup = List.copyOf(groups.keySet()).indexOf(row.group);
            status = row.error();
            refresh();
            return;
        }
        source.saveAll(false);
        field_22787.method_1507(parent);
    }

    @Override
    public void method_25419() {
        if (!query.isEmpty()) {
            search.method_1852("");
        } else if (all.stream().anyMatch(r -> !r.note && r.entry.isEdited())) {
            field_22787.method_1507(new class_410(yes -> field_22787.method_1507(yes ? parent : this),
                    class_2561.method_43471("wayfaring_menu.dialog.discard_settings"),
                    class_2561.method_43471("wayfaring_menu.dialog.discard_settings.body")));
        } else {
            field_22787.method_1507(parent);
        }
    }
}
