package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.WorldMenu;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4280;
import net.minecraft.class_526;
import net.minecraft.class_528;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_528.class)
abstract class WorldListMixin extends class_4280<class_528.class_7414> {
    @Shadow public abstract class_526 method_2752();

    protected WorldListMixin(class_310 client, int width, int height, int top, int rowHeight) {
        super(client, width, height, top, rowHeight);
    }

    @Inject(method = "method_25322", at = @At("HEAD"), cancellable = true)
    private void wayfaring$rowWidth(CallbackInfoReturnable<Integer> result) {
        if (WorldMenu.of(method_2752()) != null) {
            // Leave the native scrollbar on the right and space for the favorite star on the left.
            result.setReturnValue(method_25368() - 32);
        }
    }

    @Inject(method = "method_43464", at = @At("RETURN"))
    private void wayfaring$afterFilter(CallbackInfo ci) {
        WorldMenu library = WorldMenu.of(method_2752());
        if (library != null) library.selectFirst((class_528) (Object) this);
    }

    @Override
    protected void method_57715(class_332 graphics) {
        if (WorldMenu.of(method_2752()) == null) super.method_57715(graphics);
    }

    @Override
    protected void method_57713(class_332 graphics) {
        if (WorldMenu.of(method_2752()) == null) super.method_57713(graphics);
    }

    @Override
    protected void method_44398(class_332 graphics, int y, int width, int height, int border, int fill) {
        if (WorldMenu.of(method_2752()) == null) super.method_44398(graphics, y, width, height, border, fill);
    }
}
