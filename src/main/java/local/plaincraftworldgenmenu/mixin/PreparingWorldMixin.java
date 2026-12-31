package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.WorldArrival;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_424;
import net.minecraft.class_437;
import net.minecraft.class_8019;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_424.class)
abstract class PreparingWorldMixin extends class_437 {
    @Shadow private class_8019 field_49496;

    protected PreparingWorldMixin(class_2561 title) {
        super(title);
    }

    @Inject(method = "method_25420", at = @At("HEAD"), cancellable = true)
    private void wayfaring$preparation(class_332 g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!WorldArrival.preparing(this)) return;
        if (field_49496 != null) field_49496.field_22764 = false;
        WorldArrival.preparation(g, this);
        ci.cancel();
    }
}
