package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.WorldMenu;
import net.minecraft.class_310;
import net.minecraft.class_526;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.illusivesoulworks.cherishedworlds.client.favorites.FavoriteWorlds", remap = false)
abstract class CherishedWorldsMixin {
    @Shadow public abstract void clicked(class_526 screen);

    @Inject(method = "init(Lnet/minecraft/class_526;)V", at = @At("RETURN"), require = 0)
    private void wayfaring$observeSelection(class_526 screen, CallbackInfo ci) {
        if (screen instanceof WorldMenu.Host host && host.wayfaring$worldMenu() != null) {
            // The original release handler also guards deletion. Apply it to keyboard and automatic selection.
            host.wayfaring$onSelection(() -> clicked(screen));
        }
    }

    @Inject(method = "getHorizontalOffset", at = @At("HEAD"), cancellable = true, require = 0)
    private void wayfaring$moveFavoriteStar(CallbackInfoReturnable<Integer> result) {
        if (class_310.method_1551().field_1755 instanceof class_526 screen) {
            WorldMenu library = WorldMenu.of(screen);
            if (library != null) result.setReturnValue(screen.field_22789 / 2 - library.starX());
        }
    }

    @Inject(method = "click(IILnet/minecraft/class_526;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void wayfaring$clipFavoriteClicks(int mouseX, int mouseY, class_526 screen, CallbackInfo ci) {
        WorldMenu library = WorldMenu.of(screen);
        if (library != null && !library.insideList(mouseX, mouseY)) ci.cancel();
    }
}
