package local.plaincraftworldgenmenu;

import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_403;
import net.minecraft.class_407;
import net.minecraft.class_410;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5346;
import net.minecraft.class_5489;

public final class MenuDialog {
    public interface Host {
        MenuDialog wayfaring$dialog();
    }

    public interface Link {
        boolean wayfaring$showWarning();
    }

    private static final int CORAL = 0xffffac91;

    private enum Theme {
        DELETE_WORLD(1, CORAL, "trash", true),
        DELETE_SERVER(4, CORAL, "trash", true),
        WORLD(1, MenuArt.GOLD, "warning-circle", false),
        SERVER_PACK(4, 0xff9cddd6, "package", false),
        PACK(1, MenuArt.GOLD, "package", false),
        SETTINGS(1, MenuArt.GOLD, "gear-six", false),
        LINK(4, 0xff9cddd6, "globe", false),
        DRAFT(4, MenuArt.GOLD, "pencil-simple", false),
        QUIT(3, CORAL, "sign-out", false),
        ERROR(1, CORAL, "warning-circle", false),
        RECOVERY(1, CORAL, "package", false);

        final int scene;
        final int accent;
        final String icon;
        final boolean deleting;

        Theme(int scene, int accent, String icon, boolean deleting) {
            this.scene = scene;
            this.accent = accent;
            this.icon = icon;
            this.deleting = deleting;
        }
    }

    private final Theme theme;
    private final class_327 font;
    private final class_5489 title;
    private final class_5489 message;
    private final DialogLayout layout;
    private final int buttonCount;
    private int nextButton;
    private int scroll;
    private class_4185 cancel;

    public static boolean supports(class_437 screen) {
        return MenuArt.enabled() && themeOf(screen) != null;
    }

    public static MenuDialog create(class_437 screen, class_327 font, class_2561 originalMessage) {
        if (!MenuArt.enabled() || screen.field_22789 < 240 || screen.field_22790 < 150) return null;
        Theme theme = themeOf(screen);
        if (theme == null) return null;
        class_2561 title = theme == Theme.RECOVERY
                ? class_2561.method_43471("wayfaring_menu.dialog.recovery") : screen.method_25440();
        if (screen instanceof Link link && link.wayfaring$showWarning()) {
            originalMessage = class_2561.method_43473()
                    .method_10852(class_2561.method_43471("chat.link.warning").method_54663(CORAL))
                    .method_27693("\n").method_10852(originalMessage);
        }
        int actions = theme == Theme.LINK ? 3 : screen.getClass() == class_403.class ? 1 : 2;
        return new MenuDialog(theme, font, title, originalMessage, screen.field_22789, screen.field_22790, actions);
    }

    private static Theme themeOf(class_437 screen) {
        Class<?> type = screen.getClass();
        if (type == class_5346.class) return Theme.RECOVERY;
        if (type == class_407.class && screen instanceof Link) return Theme.LINK;
        // These vanilla subclasses supply their own callback or background.
        if (type.getName().equals("net.minecraft.class_8673$class_9058")) return Theme.SERVER_PACK;
        if (type.getName().equals("net.minecraft.class_418$class_8183")) return Theme.QUIT;
        if (type != class_410.class && type != class_403.class) return null;
        if (!(screen.method_25440().method_10851() instanceof class_2588 translation)) return null;
        return switch (translation.method_11022()) {
            case "selectWorld.deleteQuestion" -> Theme.DELETE_WORLD;
            case "selectServer.deleteQuestion" -> Theme.DELETE_SERVER;
            case "selectWorld.recreate.customized.title", "selectWorld.warning.experimental.title",
                    "selectWorld.warning.deprecated.title", "selectWorld.warning.lowDiskSpace.title",
                    "recover_world.done.title" -> Theme.WORLD;
            case "multiplayer.texturePrompt.failure.line1", "multiplayer.texturePrompt.line1",
                    "multiplayer.requiredTexturePrompt.line1" -> Theme.SERVER_PACK;
            case "gui.abuseReport.draft.quittotitle.title", "gui.abuseReport.draft.title" -> Theme.DRAFT;
            case "pack.incompatible.confirm.title", "pack.dropConfirm", "dataPack.validation.failed",
                    "wayfaring_menu.dialog.discard_packs", "wayfaring_menu.dialog.restore_packs" -> Theme.PACK;
            case "wayfaring_menu.dialog.discard_settings", "wayfaring_menu.dialog.reset_settings",
                    "difficulty.lock.title" -> Theme.SETTINGS;
            case "selectWorld.recreate.error.title", "selectWorld.incompatible.title",
                    "pack.dropRejected.title", "datapackFailure.safeMode.failed.title" -> Theme.ERROR;
            default -> null;
        };
    }

    private MenuDialog(Theme theme, class_327 font, class_2561 title, class_2561 message,
                       int width, int height, int buttonCount) {
        this.theme = theme;
        this.font = font;
        this.buttonCount = buttonCount;
        int textWidth = DialogLayout.panelWidth(width) - 2 * DialogLayout.INSET;
        this.title = class_5489.method_30890(font, title, textWidth - 26);
        this.message = message.getString().isEmpty() ? class_5489.field_26528
                : class_5489.method_30890(font, message, textWidth - 8);
        layout = DialogLayout.fit(width, height, this.title.method_30887(), this.message.method_30887());
    }

    public void position(class_4185 button) {
        int index = nextButton++;
        if (index >= buttonCount) return;
        int width = layout.buttonWidth(buttonCount);
        button.method_55444(width, DialogLayout.BUTTON_HEIGHT, layout.buttonX(index, buttonCount), layout.buttonY());

        boolean last = index == buttonCount - 1;
        boolean emphasizeBack = theme.deleting || theme == Theme.RECOVERY || theme == Theme.LINK;
        int accent = last && emphasizeBack ? MenuArt.GOLD : theme.accent;
        String icon = switch (OptionsArt.key(button)) {
            case "chat.copy" -> "copy";
            case "gui.abuseReport.draft.edit" -> "pencil-simple";
            case "gui.abuseReport.draft.discard" -> "trash";
            case "dataPack.validation.reset" -> "arrow-counter-clockwise";
            case "dataPack.validation.back" -> "arrow-left";
            case "deathScreen.titleScreen" -> "sign-out";
            case "deathScreen.respawn" -> "play";
            case "menu.disconnect", "multiplayer.requiredTexturePrompt.disconnect" -> "sign-out";
            default -> last ? "arrow-left" : theme.deleting ? "trash" : theme == Theme.LINK ? "arrow-up-right" : "check";
        };
        if (font.method_1727(button.method_25369().getString()) + 25 > width) icon = null;
        MenuArt.style(button, accent, emphasizeBack ? last : index == 0, icon);
        if (last && (theme.deleting || theme == Theme.LINK)) cancel = button;
    }

    public class_4185 preferredFocus() {
        return cancel;
    }

    public void render(class_332 g, int width, int height) {
        int left = layout.x();
        int top = layout.y();
        int right = left + layout.width();
        int footer = top + layout.viewportHeight();
        int contentTop = top - scroll;
        if (theme != Theme.QUIT) MenuArt.scene(g, width, height, theme.scene);
        g.method_25296(0, 0, width, height, 0x99030e16, 0xb5030c14);
        MenuArt.panel(g, left, top, layout.width(), layout.height(), theme.accent);

        g.method_44379(left + 2, top + 2, right - 2, footer);
        OptionsArt.banner(g, left + 2, contentTop + 2, layout.width() - 4, layout.headerHeight() - 2, theme.scene);
        int headingCenter = contentTop + layout.headerHeight() / 2;
        int textX = left + DialogLayout.INSET;
        MenuArt.icon(g, theme.icon, textX, headingCenter - 9, 18, theme.accent);
        title.method_30896(g, textX + 26, headingCenter - title.method_30887() * DialogLayout.LINE_HEIGHT / 2 + 1,
                DialogLayout.LINE_HEIGHT, MenuArt.INK);
        int messageY = contentTop + layout.headerHeight()
                + (layout.contentHeight() - layout.headerHeight() - message.method_30887() * DialogLayout.LINE_HEIGHT) / 2;
        message.method_30896(g, textX, messageY, DialogLayout.LINE_HEIGHT, MenuArt.INK);
        g.method_44380();

        g.method_25294(left + 2, footer, right - 2, top + layout.height() - 2, 0x60101520);
        g.method_25294(left + DialogLayout.INSET, footer, right - DialogLayout.INSET, footer + 1, OptionsArt.LINE);
        if (layout.maxScroll() > 0) {
            int trackHeight = layout.viewportHeight() - 8;
            int thumbHeight = Math.max(6, trackHeight * layout.viewportHeight() / layout.contentHeight());
            int thumbY = top + 4 + scroll * (trackHeight - thumbHeight) / layout.maxScroll();
            g.method_25294(right - 7, top + 4, right - 4, top + 4 + trackHeight, 0x372b3a45);
            g.method_25294(right - 7, thumbY, right - 4, thumbY + thumbHeight, theme.accent);
        }
    }

    public boolean wheel(double mouseX, double mouseY, double vertical) {
        if (vertical == 0 || mouseX < layout.x() || mouseX >= layout.x() + layout.width()
                || mouseY < layout.y() || mouseY >= layout.y() + layout.viewportHeight()) return false;
        return scrollBy(vertical > 0 ? -3 * DialogLayout.LINE_HEIGHT : 3 * DialogLayout.LINE_HEIGHT);
    }

    public boolean page(int direction) {
        return scrollBy(direction * (layout.viewportHeight() - DialogLayout.LINE_HEIGHT));
    }

    private boolean scrollBy(int pixels) {
        if (layout.maxScroll() == 0) return false;
        scroll = Math.clamp(scroll + pixels, 0, layout.maxScroll());
        return true;
    }
}
