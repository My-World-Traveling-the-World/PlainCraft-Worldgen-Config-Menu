package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.WorldMenu;
import net.minecraft.class_34;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_526;
import net.minecraft.class_528;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_526.class, priority = 500)
abstract class SelectWorldScreenMixin extends class_437 implements WorldMenu.Host {
    @Shadow private class_528 field_3218;
    @Shadow protected class_342 field_3220;
    @Shadow private class_4185 field_3224;
    @Shadow private class_4185 field_3219;
    @Unique private WorldMenu wayfaring$library;
    @Unique private Runnable wayfaring$checkFavorite;

    protected SelectWorldScreenMixin(class_2561 title) {
        super(title);
    }

    @Override
    public WorldMenu wayfaring$worldMenu() {
        return wayfaring$library;
    }

    @Override
    public void wayfaring$onSelection(Runnable callback) {
        wayfaring$checkFavorite = callback;
    }

    @Inject(method = "method_25426", at = @At("RETURN"))
    private void wayfaring$initLibrary(CallbackInfo ci) {
        if (!MenuArt.enabled() || ((Object) this).getClass() != class_526.class) return;
        wayfaring$library = new WorldMenu((class_526) (Object) this, this::method_25429,
                field_3218, field_3220, field_3224);
    }

    @Inject(method = "method_19940", at = @At("RETURN"))
    private void wayfaring$protectFavorites(class_34 summary, CallbackInfo ci) {
        if (summary != null && wayfaring$checkFavorite != null && field_3219.field_22763) {
            wayfaring$checkFavorite.run();
        }
    }

    @Inject(method = "method_25394", at = @At("HEAD"), cancellable = true)
    private void wayfaring$renderLibrary(class_332 graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (wayfaring$library == null) return;
        wayfaring$library.render(graphics, mouseX, mouseY, delta);
        ci.cancel();
    }
}
