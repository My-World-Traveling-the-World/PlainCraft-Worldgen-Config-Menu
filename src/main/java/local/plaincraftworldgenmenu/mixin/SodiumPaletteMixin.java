package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only Sodium's default black fills are themed. Its providers own the rest of the palette. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.gui.widgets.AbstractWidget", remap = false)
public abstract class SodiumPaletteMixin {
    @Inject(method = "drawRect(Lnet/minecraft/class_332;IIIII)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void wayfaring$fill(class_332 g, int x1, int y1, int x2, int y2, int color, CallbackInfo ci) {
        if (!MenuArt.enabled() || y2 - y1 < 10 || x2 - x1 < 32) return;
        class_437 screen = class_310.method_1551().field_1755;
        if (screen == null || !screen.getClass().getName().equals("net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen")) return;
        int fill = switch (color) {
            case 0xe0000000 -> 0xf0355559;
            case 0x90000000 -> 0xe0213741;
            case 0x60000000 -> 0xbc13232e;
            case 0x40000000 -> 0x7014232d;
            default -> color;
        };
        if (fill == color) return;
        g.method_25294(x1, y1, x2, y2, fill);
        g.method_25294(x1, y2 - 1, x2, y2, color == 0xe0000000 ? 0xbba7ddd4 : 0x22a7ddd4);
        ci.cancel();
    }
}
