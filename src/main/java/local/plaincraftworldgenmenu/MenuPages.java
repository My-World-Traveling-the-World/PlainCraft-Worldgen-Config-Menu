package local.plaincraftworldgenmenu;

import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_350;
import net.minecraft.class_364;
import net.minecraft.class_3928;
import net.minecraft.class_405;
import net.minecraft.class_4069;
import net.minecraft.class_4185;
import net.minecraft.class_420;
import net.minecraft.class_422;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_500;
import net.minecraft.class_524;
import net.minecraft.class_5235;
import net.minecraft.class_5676;

/** Layouts follow the native form, including locale-dependent controls and third-party lists. */
public enum MenuPages {
    PAUSE(3, MenuArt.GOLD, "pause"),
    SERVERS(4, 0xff9cddd6, "users-three"),
    DIRECT(4, 0xff9cddd6, "globe"),
    ADDRESS(4, 0xff9cddd6, "pencil-simple"),
    WORLD(3, MenuArt.GOLD, "map-trifold"),
    BACKUP(3, MenuArt.GOLD, "treasure-chest"),
    RULES(5, 0xffc3daa0, "scroll"),
    MODS(2, MenuArt.GOLD, "package"),
    CATALOGUE(2, 0xff9cddd6, "squares-four");

    private final int scene;
    private final int accent;
    private final String icon;

    MenuPages(int scene, int accent, String icon) {
        this.scene = scene;
        this.accent = accent;
        this.icon = icon;
    }

    public static MenuPages of(class_437 screen) {
        if (screen == null || !MenuArt.enabled()) return null;
        Class<?> type = screen.getClass();
        if (type == class_433.class && ((class_433)screen).method_53558()) return PAUSE;
        if (type == class_500.class) return SERVERS;
        if (type == class_420.class) return DIRECT;
        if (type == class_422.class) return ADDRESS;
        if (type == class_524.class) return WORLD;
        if (type == class_405.class) return BACKUP;
        if (type == class_5235.class) return RULES;
        return switch (type.getName()) {
            case "com.terraformersmc.modmenu.gui.ModsScreen" -> MODS;
            case "com.mrcrayfish.catalogue.client.screen.CatalogueModListScreen" -> CATALOGUE;
            default -> null;
        };
    }

    public void style(class_437 screen) {
        if (this == ADDRESS || this == DIRECT) positionServerFields(screen);
        if (this == PAUSE) positionPauseControls(screen);
        for (class_364 child : screen.method_25396()) {
            if (this == RULES && child instanceof class_350<?> list) {
                for (Object row : list.method_25396()) {
                    if (row instanceof class_4069 group) {
                        for (class_364 control : group.method_25396()) {
                            if (control instanceof class_5676<?> toggle) MenuArt.style(toggle, accent, false);
                        }
                    }
                }
            }
            if (child instanceof class_5676<?> cycle) MenuArt.style(cycle, accent, false);
            if (this == CATALOGUE && child instanceof class_4185 button
                    && child.getClass().getName().equals("com.mrcrayfish.catalogue.client.screen.widget.CatalogueIconButton")) {
                // Catalogue paints its own icon and localized label after the base button.
                MenuArt.style(button, accent, false);
                continue;
            }
            if (!(child instanceof class_4185 button) || button.method_25368() < 40
                    || button.method_25369().getString().isEmpty()) continue;
            String key = OptionsArt.key(button);
            String glyph = switch (key) {
                case "menu.returnToGame" -> "play";
                case "gui.advancements" -> "crown-simple";
                case "gui.stats" -> "chart-bar";
                case "menu.feedback", "menu.sendFeedback" -> "chat-circle-dots";
                case "menu.reportBugs", "menu.playerReporting" -> "warning-circle";
                case "menu.options" -> "gear-six";
                case "menu.shareToLan" -> "users-three";
                case "menu.server_links" -> "globe";
                case "menu.returnToMenu", "menu.disconnect" -> "sign-out";
                case "selectServer.select" -> "arrow-right";
                case "selectServer.direct" -> "globe";
                case "selectServer.add" -> "plus";
                case "selectServer.edit" -> "pencil-simple";
                case "selectServer.delete" -> "trash";
                case "selectServer.refresh" -> "arrow-counter-clockwise";
                case "selectWorld.edit.resetIcon" -> "image";
                case "selectWorld.edit.openFolder", "selectWorld.edit.backupFolder" -> "folder-open";
                case "selectWorld.edit.backup", "selectWorld.backupJoinConfirmButton" -> "treasure-chest";
                case "selectWorld.edit.optimize" -> "speedometer";
                case "selectWorld.edit.save", "gui.done", "addServer.add" -> "check";
                case "gui.back" -> "arrow-left";
                default -> null;
            };
            if (this == PAUSE && glyph != null
                    && MenuControls.width(button.method_25369().getString()) + 26 > button.method_25368()) {
                glyph = null;
            }
            boolean primary = "check".equals(glyph) || key.equals("selectServer.select")
                    || key.equals("selectWorld.backupJoinConfirmButton") || key.equals("menu.returnToGame");
            MenuArt.style(button, "trash".equals(glyph) || "sign-out".equals(glyph) ? 0xffffb499 : accent, primary, glyph);
        }
    }

    public int formTop(class_437 screen) {
        if (this == WORLD) {
            for (class_364 child : screen.method_25396()) {
                if (child instanceof class_342 field) return Math.max(3, field.method_46427() - 50);
            }
        }
        if (this == BACKUP) return 34;
        if (this == DIRECT) return Math.max(3, (screen.field_22790 - 144) / 2);
        if (this == ADDRESS) return Math.max(3, (screen.field_22790 - 222) / 2);
        return 3;
    }

    private void positionServerFields(class_437 screen) {
        int top = formTop(screen);
        int fieldY = top + 54;
        for (class_364 child : screen.method_25396()) {
            if (!(child instanceof class_339 widget) || widget.method_25368() != 200) continue;
            if (widget instanceof class_342) {
                widget.method_46419(fieldY);
                fieldY += 40;
            } else if (widget instanceof class_5676<?>) {
                widget.method_46419(top + 124);
            } else if (widget instanceof class_4185) {
                switch (OptionsArt.key(widget)) {
                    case "selectServer.select", "addServer.add" -> widget.method_46419(top + (this == DIRECT ? 86 : 166));
                    case "gui.cancel" -> widget.method_46419(top + (this == DIRECT ? 110 : 190));
                }
            }
        }
    }

    public static boolean background(class_437 screen, class_332 g) {
        if (!MenuArt.enabled()) return false;
        if (screen instanceof class_3928) {
            WorldArrival.landscape(g, screen.field_22789, screen.field_22790);
            return true;
        }
        MenuPages page = of(screen);
        if (page == null) return false;
        if (page == PAUSE) {
            page.pause(g, screen);
            return true;
        }
        page.paint(g, screen);
        return true;
    }

    public static int pauseTitleY(class_437 screen, int fallback) {
        for (class_364 child : screen.method_25396()) {
            if (child instanceof class_4185 button && "menu.returnToGame".equals(OptionsArt.key(button))) {
                return Math.max(10, button.method_46427() - 22);
            }
        }
        return fallback;
    }

    private static void positionPauseControls(class_437 screen) {
        int cx = screen.field_22789 / 2;
        int bottom = 0;
        class_4185 tickSync = null;
        for (class_364 child : screen.method_25396()) {
            if (!(child instanceof class_339 button) || !button.field_22764) continue;
            int x = button.method_46426(), width = button.method_25368();
            if (width < 40) {
                // Move the actual icon so tooltips, keyboard focus and clicks follow its new bounds.
                if (x + width <= cx - 100 && x + width > cx - 118) {
                    button.method_46421(Math.max(2, cx - 118 - width));
                } else if (x >= cx + 100 && x < cx + 118) {
                    button.method_46421(Math.min(screen.field_22789 - width - 2, cx + 118));
                }
            } else if (button instanceof class_4185 entry) {
                if ("TickSync Setting".equals(entry.method_25369().getString())) {
                    tickSync = entry;
                } else if (x + width > cx - 102 && x < cx + 102) {
                    bottom = Math.max(bottom, button.method_55443());
                }
            }
        }
        if (tickSync != null && bottom > 0) {
            int y = bottom + 4;
            if (y + tickSync.method_25364() + 2 > screen.field_22790) {
                y = Math.max(2, pauseTitleY(screen, 40) - tickSync.method_25364() - 16);
            }
            tickSync.method_46421(cx - tickSync.method_25368() / 2);
            tickSync.method_46419(y);
        }
    }

    private void pause(class_332 g, class_437 screen) {
        int w = screen.field_22789, h = screen.field_22790;
        int cx = w / 2;
        int titleY = pauseTitleY(screen, 40);
        int top = h, bottom = 0;
        g.method_25296(0, 0, w, h, 0x6106101a, 0xa707101a);
        for (class_364 child : screen.method_25396()) {
            if (!(child instanceof class_339 button) || !button.field_22764) continue;
            int x = button.method_46426(), y = button.method_46427();
            int width = button.method_25368(), height = button.method_25364();
            if (width < 40) {
                // Third-party icon buttons paint their own sprites and tooltips.
                g.method_49601(x - 1, y - 1, width + 2, height + 2, 0x94f1cf89);
            } else if (button instanceof class_4185 && x + width > cx - 102 && x < cx + 102
                    && y > titleY) {
                top = Math.min(top, y);
                bottom = Math.max(bottom, y + height);
            }
        }
        if (top >= bottom) return;
        int header = Math.max(3, titleY - 10);
        int end = Math.min(h - 2, bottom + 9);
        MenuArt.panel(g, cx - 111, header, 222, end - header, accent);
        if (top - header >= 21) {
            OptionsArt.banner(g, cx - 109, header + 2, 218, top - header - 6, scene);
            int offset = MenuControls.width(screen.method_25440().getString()) / 2 + 8;
            if (offset < 88 && top >= 55) {
                MenuArt.icon(g, icon, cx - offset - 13, titleY - 2, 13, accent);
                MenuArt.icon(g, "sparkle", cx + offset, titleY - 1, 11, accent);
            }
        }
    }

    private void paint(class_332 g, class_437 screen) {
        int w = screen.field_22789;
        int h = screen.field_22790;
        MenuArt.scene(g, w, h, scene);
        g.method_25296(0, 0, w, h, 0x6104111a, 0xa609161e);
        if (this == MODS || this == CATALOGUE) {
            // Both mods lay out their own detail widgets. Keep the split tied to the real list.
            int split = w / 2;
            for (class_364 child : screen.method_25396()) {
                if (child instanceof class_350<?> list && list.method_46426() < w / 4) {
                    split = list.method_55442() + (this == MODS ? 6 : 10);
                    break;
                }
            }
            g.method_25296(0, 0, split, h, 0xe7152934, 0xef091520);
            g.method_25296(split, 0, w, h, 0xbe0e1e29, 0xe10a1621);
            OptionsArt.banner(g, 0, 0, split, this == MODS ? 20 : 23, scene);
            g.method_25294(split - 1, 0, split, h, 0x89000000 | (accent & 0xffffff));
            g.method_25294(0, 0, w, 1, accent);
            return;
        }

        int width = Math.min(w - 6, switch (this) {
            case SERVERS, RULES -> 346;
            case BACKUP -> 436;
            default -> 244;
        });
        int left = (w - width) / 2;
        int top = formTop(screen);
        int bottom = top + 64;
        for (class_364 child : screen.method_25396()) {
            if (child instanceof class_339 widget && widget.field_22764
                    && (widget instanceof class_4185 || widget instanceof class_342 || widget instanceof class_5676<?>)) {
                bottom = Math.max(bottom, widget.method_55443() + 12);
            }
        }
        boolean listing = this == SERVERS || this == RULES;
        if (listing) bottom = h - 3;
        bottom = Math.min(h - 2, bottom);
        MenuArt.panel(g, left, top, width, bottom - top, accent);
        int centerY = switch (this) {
            case SERVERS -> 24;
            case BACKUP -> 54;
            case ADDRESS, DIRECT, WORLD -> top + 16;
            default -> 19;
        };
        int band = listing ? 27 : centerY - top + 13;
        OptionsArt.banner(g, left + 2, top + 2, width - 4, band, scene);
        if (MenuControls.width(screen.method_25440().getString()) < width - 65) {
            MenuArt.icon(g, icon, left + 10, centerY - 7, 14, accent);
            MenuArt.icon(g, "sparkle", left + width - 21, centerY - 5, 10, accent);
        }
        for (class_364 child : screen.method_25396()) {
            if (child instanceof class_342 field && field.field_22764) {
                g.method_49601(field.method_46426() - 2, field.method_46427() - 2,
                        field.method_25368() + 4, field.method_25364() + 4,
                        field.method_25370() ? accent : OptionsArt.LINE);
            }
        }
    }

    public boolean ownsList(class_437 screen, class_350<?> list) {
        return (this == SERVERS || this == RULES || this == MODS || this == CATALOGUE)
                && screen.method_25396().contains(list);
    }

    public void list(class_332 g, class_350<?> list) {
        int inset = this == SERVERS || this == RULES ? Math.max(0, (list.method_25368() - 322) / 2) : 0;
        int left = list.method_46426() + inset;
        int top = list.method_46427();
        int right = list.method_55442() - inset;
        int bottom = list.method_55443();
        g.method_25294(left, top, right, bottom, 0x8706111b);
        g.method_49601(left, top, right - left, bottom - top, OptionsArt.LINE);
        if (this == RULES) {
            int first = top + 4 - (int)list.method_25341();
            int end = Math.min(bottom, first + 24 * list.method_25396().size());
            for (int y = top - Math.floorMod(top - first, 48); y < end; y += 48) {
                if (y + 24 > top) g.method_25294(left + 1, Math.max(top, y), right - 1, Math.min(end, y + 24), 0x0cffffff);
            }
        }
    }
}
