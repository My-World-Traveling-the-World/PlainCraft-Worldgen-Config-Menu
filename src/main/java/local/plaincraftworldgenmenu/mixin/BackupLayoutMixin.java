package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import net.minecraft.class_405;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(class_405.class)
abstract class BackupLayoutMixin {
    @ModifyArg(method = "method_25426", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_5489;method_30890(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;I)Lnet/minecraft/class_5489;"),
            index = 2)
    private int wayfaring$wrapWarning(int width) {
        return MenuArt.enabled() ? Math.min(402, width) : width;
    }
}
