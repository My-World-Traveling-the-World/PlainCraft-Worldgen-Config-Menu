package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.SnapshotOverlay;
import local.plaincraftworldgenmenu.WorldArrival;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3928;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_7919;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_3928.class)
abstract class LoadingGamesMixin extends class_437 {
    @Unique private class_4185 wayfaring$games;
    @Unique private boolean wayfaring$opening;

    protected LoadingGamesMixin(class_2561 title) {
        super(title);
    }

    @Inject(method = "method_25394", at = @At("TAIL"), order = 1400)
    private void wayfaring$gameButton(class_332 g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        SnapshotOverlay.render(g, field_22789, field_22790);
        if (!MenuArt.enabled() || !WorldArrival.hasGames()) return;
        if (wayfaring$games == null) {
            wayfaring$games = class_4185.method_46430(class_2561.method_43470("小游戏"), button -> {
                wayfaring$opening = true;
                try {
                    button.field_22763 = WorldArrival.openGames(this);
                } finally {
                    wayfaring$opening = false;
                }
            }).method_46431();
            wayfaring$games.method_47400(class_7919.method_47407(class_2561.method_43470("预热继续进行，完成后自动进入世界")));
            MenuArt.style(wayfaring$games, MenuArt.GOLD, false, "game-controller");
        }
        if (!method_25396().contains(wayfaring$games)) method_25429(wayfaring$games);
        wayfaring$games.method_55444(70, 20, field_22789 - 80, 8);
        wayfaring$games.method_25394(g, mouseX, mouseY, delta);
    }

    @Inject(method = "method_25432", at = @At("HEAD"), cancellable = true)
    private void wayfaring$deferCompletionNarration(CallbackInfo ci) {
        if (wayfaring$opening) ci.cancel();
    }
}
