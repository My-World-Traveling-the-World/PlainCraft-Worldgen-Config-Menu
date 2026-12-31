package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.PackBrowser;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_521;
import net.minecraft.class_521.class_4271;
import net.minecraft.class_4280;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_521.class)
public abstract class ResourcePackListMixin extends class_4280<class_4271> implements PackBrowser.Rows {
    protected ResourcePackListMixin(class_310 client, int width, int height, int top, int itemHeight) {
        super(client, width, height, top, itemHeight);
    }

    @Override
    public void wayfaring$hideHeader() {
        method_25315(false, 0);
    }

    @Override
    public class_4271 wayfaring$rowAt(double x, double y) {
        return method_25308(x, y);
    }

    @Override
    public int wayfaring$rowTop(int index) {
        return method_25337(index);
    }

    @Override
    public void wayfaring$ensureVisible(class_4271 row) {
        method_25328(row);
    }

    @Inject(method = "method_25404", at = @At("HEAD"), cancellable = true)
    private void wayfaring$key(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((key != 264 && key != 265) || !(class_437.method_25442() || class_437.method_25443())) return;
        class_521 list = (class_521)(Object)this;
        PackBrowser browser = PackBrowser.forList(list);
        if (browser != null) {
            browser.step(list, key == 265 ? -1 : 1);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "method_44398", at = @At("HEAD"), cancellable = true)
    private void wayfaring$selection(class_332 g, int y, int width, int height, int border, int background, CallbackInfo ci) {
        if (PackBrowser.forList((class_521)(Object)this) != null) ci.cancel();
    }
}
