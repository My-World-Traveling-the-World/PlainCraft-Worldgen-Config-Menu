package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.OptionsArt;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_357;
import net.minecraft.class_437;
import net.minecraft.class_446;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only replace the slider base drawing. SimpleOption's delayed apply runs after the super call. */
@Mixin(class_357.class)
public abstract class OptionSliderMixin extends class_339 {
    @Shadow protected double field_22753;

    protected OptionSliderMixin(int x, int y, int width, int height, class_2561 message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "method_48579", at = @At("HEAD"), cancellable = true)
    private void wayfaring$slider(class_332 g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        class_437 screen = class_310.method_1551().field_1755;
        boolean fov = screen instanceof OptionsArt.Hub hub && hub.wayfaring$isFov(this);
        if (!MenuArt.enabled() || (!fov && !OptionsArt.secondary(screen))) return;
        int accent = screen instanceof class_446 ? OptionsArt.VIDEO : MenuArt.GOLD;
        int x = method_46426();
        int y = method_46427();
        int w = method_25368();
        int h = method_25364();
        int track = y + h / 2;
        if (!fov) {
            MenuArt.button(g, x, y, w, h, accent, false, false, field_22763);
            if (method_25367() && field_22763) g.method_49601(x, y, w, h, accent);
            MenuArt.center(g, MenuArt.fit(method_25369().getString(), w - 8), x + w / 2, y + 3,
                field_22763 ? MenuArt.INK : MenuArt.FAINT);
            track = y + h - 5;
        }
        int thumb = x + 4 + (int)Math.round(field_22753 * (w - 8));
        int color = field_22763 ? accent : 0xff7b8586;
        g.method_25294(x + 4, track, x + w - 4, track + 1, 0x42ffffff);
        g.method_25294(x + 4, track, thumb, track + 1, color);
        int radius = method_25367() ? 3 : 2;
        for (int i = -radius; i <= radius; i++) {
            int half = radius - Math.abs(i);
            g.method_25294(thumb - half, track + i, thumb + half + 1, track + i + 1, color);
        }
        ci.cancel();
    }
}
