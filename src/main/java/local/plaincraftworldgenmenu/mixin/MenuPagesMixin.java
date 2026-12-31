package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuPages;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_437.class)
abstract class MenuPagesMixin {
    @Inject(method = {"method_25423", "method_41843"}, at = @At("TAIL"))
    private void wayfaring$stylePages(CallbackInfo ci) {
        class_437 screen = (class_437)(Object)this;
        MenuPages page = MenuPages.of(screen);
        if (page != null) page.style(screen);
    }

    @Inject(method = "method_25420", at = @At("HEAD"), cancellable = true, order = 800)
    private void wayfaring$pageBackground(class_332 g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (MenuPages.background((class_437)(Object)this, g)) ci.cancel();
    }
}
