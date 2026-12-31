package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.SnapshotOverlay;
import local.plaincraftworldgenmenu.WorldArrival;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_435;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The integrated server starts with a blank ProgressScreen before its chunk listener exists. */
@Mixin(class_435.class)
abstract class StartingWorldMixin {
    @Shadow private class_2561 field_2541;
    @Shadow private class_2561 field_2544;
    @Shadow private boolean field_2543;

    @Inject(method = "method_25394", at = @At("TAIL"))
    private void wayfaring$preparation(class_332 g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (SnapshotOverlay.preparing() && !field_2543 && field_2541 == null && field_2544 == null) {
            WorldArrival.preparation(g, (class_435)(Object)this, "正在启动世界");
        }
    }
}
