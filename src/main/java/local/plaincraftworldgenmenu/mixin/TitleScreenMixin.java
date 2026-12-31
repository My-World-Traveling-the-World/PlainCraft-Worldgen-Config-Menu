package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.TitleMenu;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_442.class, priority = 500)
abstract class TitleScreenMixin extends class_437 {
    @Unique private TitleMenu wayfaring$home;
    @Unique private class_4185 wayfaring$realms;

    protected TitleScreenMixin(class_2561 title) {
        super(title);
    }

    @Inject(method = "method_25426", at = @At("RETURN"))
    private void wayfaring$rememberRealms(CallbackInfo ci) {
        wayfaring$home = null;
        if (MenuArt.enabled()) {
            // Mod Menu's AFTER_INIT handler can replace the Realms button.
            wayfaring$realms = TitleMenu.realmsButton(this);
        }
    }

    @Inject(method = "method_25394", at = @At("HEAD"), cancellable = true)
    private void wayfaring$renderHome(class_332 graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!MenuArt.enabled() || ((Object) this).getClass() != class_442.class) return;
        if (wayfaring$home == null) {
            wayfaring$home = new TitleMenu(this, this::method_25429, wayfaring$realms);
        }
        wayfaring$home.render(graphics, mouseX, mouseY, delta);
        ci.cancel();
    }
}
