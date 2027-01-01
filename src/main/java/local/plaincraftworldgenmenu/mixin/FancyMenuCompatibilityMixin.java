package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.MenuDialog;
import local.plaincraftworldgenmenu.WorldArrival;
import net.minecraft.class_3928;
import net.minecraft.class_424;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_526;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skip FancyMenu's layout registration before it captures and moves the vanilla controls. */
@Pseudo
@Mixin(targets = "de.keksuccino.fancymenu.customization.ScreenCustomization", remap = false)
abstract class FancyMenuCompatibilityMixin {
    @Inject(method = "isScreenBlacklisted(Lnet/minecraft/class_437;)Z", at = @At("HEAD"),
            cancellable = true, require = 0)
    private static void wayfaring$ownsLayout(class_437 screen, CallbackInfoReturnable<Boolean> result) {
        if (screen != null && MenuArt.enabled()
                && (screen.getClass() == class_442.class || screen.getClass() == class_526.class
                || MenuDialog.supports(screen)
                || screen instanceof class_3928 || (screen instanceof class_424 && WorldArrival.preparing(screen)))) {
            result.setReturnValue(true);
        }
    }
}
