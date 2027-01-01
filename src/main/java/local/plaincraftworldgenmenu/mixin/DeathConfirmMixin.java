package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuDialog;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.class_418$class_8183")
abstract class DeathConfirmMixin {
    @Inject(method = "method_25420", at = @At("TAIL"), require = 1)
    private void wayfaring$quitPanel(class_332 graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        class_437 screen = (class_437)(Object) this;
        MenuDialog dialog = ((MenuDialog.Host) screen).wayfaring$dialog();
        if (dialog != null) dialog.render(graphics, screen.field_22789, screen.field_22790);
    }
}
