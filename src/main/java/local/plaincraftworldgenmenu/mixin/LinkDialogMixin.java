package local.plaincraftworldgenmenu.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import local.plaincraftworldgenmenu.MenuDialog;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_407;
import net.minecraft.class_4185;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_407.class)
abstract class LinkDialogMixin implements MenuDialog.Link {
    @Shadow @Final private boolean field_2370;

    @Override
    public boolean wayfaring$showWarning() {
        return field_2370;
    }

    @Unique
    private MenuDialog wayfaring$linkDialog() {
        return ((MenuDialog.Host) this).wayfaring$dialog();
    }

    @ModifyExpressionValue(method = "method_37051", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_4185$class_7840;method_46431()Lnet/minecraft/class_4185;"), require = 3)
    private class_4185 wayfaring$positionLinkButton(class_4185 button) {
        MenuDialog dialog = wayfaring$linkDialog();
        if (dialog != null) dialog.position(button);
        return button;
    }

    // MenuDialog includes the original safety notice above the full, scrollable URL.
    @WrapWithCondition(method = "method_25394", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_332;method_27534(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;III)V"), require = 1)
    private boolean wayfaring$standaloneWarning(class_332 graphics, class_327 font, class_2561 warning,
                                                int x, int y, int color) {
        return wayfaring$linkDialog() == null;
    }
}
