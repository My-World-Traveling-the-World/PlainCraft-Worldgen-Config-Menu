package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuPages;
import local.plaincraftworldgenmenu.OptionsArt;
import local.plaincraftworldgenmenu.PackBrowser;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_350;
import net.minecraft.class_437;
import net.minecraft.class_521;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_350.class)
public abstract class OptionListSkinMixin {
    @Inject(method = "method_57715", at = @At("HEAD"), order = 850)
    private void wayfaring$panel(class_332 g, CallbackInfo ci) {
        class_437 screen = class_310.method_1551().field_1755;
        MenuPages page = MenuPages.of(screen);
        class_350<?> list = (class_350<?>)(Object)this;
        if (page != null && page.ownsList(screen, list)) page.list(g, list);
    }

    @Inject(method = {"method_57715", "method_57713"}, at = @At("HEAD"), cancellable = true)
    private void wayfaring$listBackground(class_332 g, CallbackInfo ci) {
        class_437 screen = class_310.method_1551().field_1755;
        if (OptionsArt.secondary(screen) && screen.method_25396().contains(this)) {
            ci.cancel();
        } else if ((Object)this instanceof class_521 list && PackBrowser.forList(list) != null) {
            ci.cancel();
        } else {
            MenuPages page = MenuPages.of(screen);
            if (page != null && page.ownsList(screen, (class_350<?>)(Object)this)) ci.cancel();
        }
    }
}
