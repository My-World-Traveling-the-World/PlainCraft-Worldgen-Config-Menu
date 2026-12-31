package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import net.minecraft.class_332;
import net.minecraft.class_4264;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4264.class)
abstract class MenuButtonMixin {
    @Inject(method = "method_48579", at = @At("HEAD"), cancellable = true)
    private void wayfaring$render(class_332 graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (MenuArt.drawWidget(graphics, (class_4264)(Object)this)) ci.cancel();
    }
}
