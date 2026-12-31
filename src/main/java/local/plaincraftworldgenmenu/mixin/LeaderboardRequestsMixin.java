package local.plaincraftworldgenmenu.mixin;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import local.plaincraftworldgenmenu.MinigameNetwork;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Minesweeper has a separate client and both clients can submit from local gameplay. */
@Pseudo
@Mixin(targets = {
        "org.trivait.minigamesmod.leaderboard.SheetsApi",
        "org.trivait.minigamesmod.minigame.minesweeper.leaderboard.SheetsApi"
}, remap = false)
abstract class LeaderboardRequestsMixin {
    @Inject(method = {"fetchScriptVersionAsync", "submitAsync"}, at = @At("HEAD"), cancellable = true)
    private static void wayfaring$noUpload(CallbackInfoReturnable<CompletableFuture<Void>> result) {
        if (MinigameNetwork.OFFLINE) result.setReturnValue(CompletableFuture.completedFuture(null));
    }

    @Inject(method = "fetchAsync", at = @At("HEAD"), cancellable = true)
    private static void wayfaring$emptyScores(CallbackInfoReturnable<CompletableFuture<List<?>>> result) {
        if (MinigameNetwork.OFFLINE) result.setReturnValue(CompletableFuture.completedFuture(List.of()));
    }

    @Inject(method = "fetch", at = @At("HEAD"), cancellable = true)
    private static void wayfaring$readScores(CallbackInfoReturnable<List<?>> result) {
        if (MinigameNetwork.OFFLINE) result.setReturnValue(List.of());
    }

    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private static void wayfaring$submitScore(CallbackInfo ci) {
        if (MinigameNetwork.OFFLINE) ci.cancel();
    }
}
