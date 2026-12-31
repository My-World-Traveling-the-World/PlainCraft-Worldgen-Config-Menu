package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.SnapshotOverlay;
import local.plaincraftworldgenmenu.WorldArrival;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_310.class)
abstract class StartupLoopMixin {
    @Unique private WorldArrival.Session wayfaring$session;

    @Inject(method = "method_29610", at = @At("HEAD"))
    private void wayfaring$start(CallbackInfo ci) {
        SnapshotOverlay.begin();
    }

    @Inject(method = "method_29610", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_310;method_1523(Z)V"))
    private void wayfaring$gameTick(CallbackInfo ci) {
        if (!MenuArt.enabled() || !WorldArrival.hasGames()) return;
        if (wayfaring$session == null) wayfaring$session = new WorldArrival.Session();
        wayfaring$session.frame(((class_310)(Object)this).field_1755);
    }

    @Inject(method = "method_29610", at = @At("RETURN"))
    private void wayfaring$ready(CallbackInfo ci) {
        SnapshotOverlay.end();
        if (wayfaring$session == null) return;
        wayfaring$session.finish((class_310)(Object)this);
        wayfaring$session = null;
    }
}
