package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.WorldArrival;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_434;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_434.class)
abstract class ReceivingTerrainMixin {
    @Shadow @Final private class_434.class_9678 field_51485;
    @Shadow @Final private static class_2561 field_26544;

    @Inject(method = "method_25420", at = @At("HEAD"), cancellable = true)
    private void wayfaring$terrain(class_332 g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!MenuArt.enabled() || field_51485 != class_434.class_9678.field_51489) return;
        class_437 screen = (class_437)(Object)this;
        WorldArrival.preparationCard(g, screen, field_26544.getString(), screen.field_22790 / 2 - 55);
        ci.cancel();
    }
}
