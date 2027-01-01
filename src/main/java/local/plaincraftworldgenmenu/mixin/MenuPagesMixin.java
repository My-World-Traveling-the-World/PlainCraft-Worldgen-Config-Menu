package local.plaincraftworldgenmenu.mixin;

import java.util.List;
import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.MenuDialog;
import local.plaincraftworldgenmenu.MenuPages;
import net.minecraft.class_332;
import net.minecraft.class_4068;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_437.class)
abstract class MenuPagesMixin implements MenuArt.Layers {
    @Shadow @Final private List<class_4068> field_33816;

    @Override
    public List<class_4068> wayfaring$drawables() {
        return field_33816;
    }

    @Inject(method = {"method_25423", "method_41843"}, at = @At("TAIL"))
    private void wayfaring$stylePages(CallbackInfo ci) {
        class_437 screen = (class_437)(Object)this;
        MenuPages page = MenuPages.of(screen);
        if (page != null) page.style(screen);
    }

    @Inject(method = "method_25420", at = @At("HEAD"), cancellable = true, order = 800)
    private void wayfaring$pageBackground(class_332 g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (MenuPages.background((class_437)(Object)this, g)) ci.cancel();
    }

    @Inject(method = "method_25404", at = @At("HEAD"), cancellable = true)
    private void wayfaring$pageDialog(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> result) {
        if (key != GLFW.GLFW_KEY_PAGE_UP && key != GLFW.GLFW_KEY_PAGE_DOWN) return;
        if ((Object)this instanceof MenuDialog.Host host && host.wayfaring$dialog() != null
                && host.wayfaring$dialog().page(key == GLFW.GLFW_KEY_PAGE_UP ? -1 : 1)) {
            result.setReturnValue(true);
        }
    }
}
