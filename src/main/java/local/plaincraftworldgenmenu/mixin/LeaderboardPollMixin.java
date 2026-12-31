package local.plaincraftworldgenmenu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import local.plaincraftworldgenmenu.MinigameNetwork;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.trivait.minigamesmod.leaderboard.SheetsApi", remap = false)
abstract class LeaderboardPollMixin {
    @Shadow public static volatile boolean leaderboardsEnabled;

    // 1.2.0 discards the returned future. Avoid starting its immediate and once-a-minute job.
    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Ljava/util/concurrent/ScheduledExecutorService;scheduleAtFixedRate(Ljava/lang/Runnable;JJLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;"))
    private static ScheduledFuture<?> wayfaring$poll(ScheduledExecutorService scheduler, Runnable task,
            long delay, long period, TimeUnit unit, Operation<ScheduledFuture<?>> schedule) {
        if (!MinigameNetwork.OFFLINE) return schedule.call(scheduler, task, delay, period, unit);
        // The native menu reads this flag whenever the selected game changes.
        leaderboardsEnabled = false;
        return null;
    }

    @Inject(method = "updateLeaderboardsEnabled", at = @At("HEAD"), cancellable = true)
    private static void wayfaring$availability(CallbackInfo ci) {
        if (MinigameNetwork.OFFLINE) ci.cancel();
    }
}
