package local.plaincraftworldgenmenu;

import net.minecraft.class_5369;
import net.minecraft.class_5369.class_5371;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** The organizer already exposes highest priority first. Only its apply callback reverses that order. */
final class PackOrder {
    private final class_5369 organizer;
    private final List<String> initial;

    PackOrder(class_5369 organizer) {
        this.organizer = organizer;
        initial = ids();
    }

    private List<String> ids() {
        return organizer.method_29643().map(class_5371::method_48276).toList();
    }

    boolean changed() {
        return !ids().equals(initial);
    }

    void moveRelative(String id, String anchor, boolean after) {
        // Puzzles Lib and other mods can omit rows. View indices are not organizer indices.
        if (id.equals(anchor)) return;
        List<String> current = ids();
        int from = current.indexOf(id);
        int to = current.indexOf(anchor);
        if (from < 0 || to < 0) return;
        if (after) to++;
        move(id, to > from ? to - 1 : to);
    }

    void move(String id, int destination) {
        List<class_5371> selected = organizer.method_29643().toList();
        int index = 0;
        while (index < selected.size() && !selected.get(index).method_48276().equals(id)) index++;
        if (index == selected.size()) return;
        class_5371 pack = selected.get(index);
        if (pack.method_29654()) return;
        // Re-check the neighboring profile before every step, including for a long drag.
        while (index > destination && pack.method_29663()) {
            pack.method_29658();
            index--;
        }
        while (index < destination && pack.method_29664()) {
            pack.method_29659();
            index++;
        }
    }

    void restore() {
        // Native toggles synchronize the resource manager and the high contrast option.
        for (class_5371 pack : organizer.method_29643().toList()) {
            if (!initial.contains(pack.method_48276()) && pack.method_29662()) pack.method_29657();
        }
        for (class_5371 pack : organizer.method_29639().toList()) {
            if (initial.contains(pack.method_48276()) && pack.method_29661()) pack.method_29656();
        }
        // A directory refresh may have removed a file since the screen was opened.
        Set<String> remaining = organizer.method_29643().map(class_5371::method_48276).collect(Collectors.toSet());
        int index = 0;
        for (String id : initial) {
            if (remaining.contains(id)) move(id, index++);
        }
    }
}
