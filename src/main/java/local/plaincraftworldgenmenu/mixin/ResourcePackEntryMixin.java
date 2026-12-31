package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.PackBrowser;
import net.minecraft.class_332;
import net.minecraft.class_521;
import net.minecraft.class_5369;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_521.class_4271.class)
public abstract class ResourcePackEntryMixin {
    @Shadow @Final private class_521 field_19130;
    @Shadow @Final private class_5369.class_5371 field_19129;

    // Draw before Polytone's tail badge. Let its render and click hooks use the original row bounds.
    @Inject(method = "method_25343", at = @At("TAIL"), order = 900)
    private void wayfaring$row(class_332 g, int index, int y, int x, int width, int height, int mouseX,
                                 int mouseY, boolean hovered, float delta, CallbackInfo ci) {
        PackBrowser browser = PackBrowser.forList(field_19130);
        if (browser == null) return;
        browser.row(g, field_19130, field_19129, index, y, x, height, mouseX, hovered);
    }
}
