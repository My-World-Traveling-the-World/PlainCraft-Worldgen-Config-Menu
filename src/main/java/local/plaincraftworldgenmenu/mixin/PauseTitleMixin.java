package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuPages;
import net.minecraft.class_433;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(class_433.class)
abstract class PauseTitleMixin {
    @ModifyArg(method = "method_25426", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_7842;<init>(IIIILnet/minecraft/class_2561;Lnet/minecraft/class_327;)V"))
    private int wayfaring$pauseHeading(int original) {
        var screen = (class_433)(Object)this;
        return MenuPages.of(screen) == MenuPages.PAUSE ? MenuPages.pauseTitleY(screen, original) : original;
    }
}
