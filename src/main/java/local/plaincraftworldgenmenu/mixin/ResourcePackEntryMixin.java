package local.plaincraftworldgenmenu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.plaincraftworldgenmenu.PackBrowser;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_521;
import net.minecraft.class_5369;
import net.minecraft.class_5481;
import net.minecraft.class_5489;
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

    // Fonts can be batched above later fills. Skip the original draw calls instead of
    // covering their pixels, while keeping the row method and its extension hooks alive.
    @WrapOperation(method = "method_25343", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/class_332;method_35720(Lnet/minecraft/class_327;Lnet/minecraft/class_5481;III)I"))
    private int wayfaring$name(class_332 g, class_327 font, class_5481 name, int x, int y, int color,
                               Operation<Integer> draw) {
        if (PackBrowser.forList(field_19130) != null) return x;
        return draw.call(g, font, name, x, y, color);
    }

    @WrapOperation(method = "method_25343", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/class_5489;method_30893(Lnet/minecraft/class_332;IIII)V"))
    private void wayfaring$description(class_5489 label, class_332 g, int x, int y, int spacing, int color,
                                      Operation<Void> draw) {
        if (PackBrowser.forList(field_19130) == null) draw.call(label, g, x, y, spacing, color);
    }

    @WrapOperation(method = "method_25343", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/class_332;method_25290(Lnet/minecraft/class_2960;IIFFIIII)V"))
    private void wayfaring$icon(class_332 g, class_2960 icon, int x, int y, float u, float v,
                               int w, int h, int tw, int th, Operation<Void> draw) {
        if (PackBrowser.forList(field_19130) == null) draw.call(g, icon, x, y, u, v, w, h, tw, th);
    }

    @WrapOperation(method = "method_25343", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/class_332;method_52706(Lnet/minecraft/class_2960;IIII)V"))
    private void wayfaring$arrows(class_332 g, class_2960 icon, int x, int y, int w, int h, Operation<Void> draw) {
        if (PackBrowser.forList(field_19130) == null) draw.call(g, icon, x, y, w, h);
    }

    // Draw before Polytone's tail badge. Let its render and click hooks use the original row bounds.
    @Inject(method = "method_25343", at = @At("TAIL"), order = 900)
    private void wayfaring$row(class_332 g, int index, int y, int x, int width, int height, int mouseX,
                                 int mouseY, boolean hovered, float delta, CallbackInfo ci) {
        PackBrowser browser = PackBrowser.forList(field_19130);
        if (browser == null) return;
        browser.row(g, field_19130, field_19129, index, y, x, height, mouseX, hovered);
    }
}
