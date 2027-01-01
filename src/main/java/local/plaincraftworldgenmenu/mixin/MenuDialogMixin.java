package local.plaincraftworldgenmenu.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import local.plaincraftworldgenmenu.MenuDialog;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_403;
import net.minecraft.class_410;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5346;
import net.minecraft.class_5489;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Style the original widgets and replace only the dialogs' backdrop and text. */
@Mixin({class_410.class, class_403.class, class_5346.class})
abstract class MenuDialogMixin extends class_437 implements MenuDialog.Host {
    @Unique private MenuDialog wayfaring$dialog;

    protected MenuDialogMixin(class_2561 title) {
        super(title);
    }

    @Override
    public MenuDialog wayfaring$dialog() {
        return wayfaring$dialog;
    }

    @ModifyArg(method = "method_25426", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_5489;method_30890(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;I)Lnet/minecraft/class_5489;"),
            index = 1, require = 1)
    private class_2561 wayfaring$captureMessage(class_2561 message) {
        wayfaring$dialog = MenuDialog.create(this, field_22793, message);
        return message;
    }

    // Smooth GUI registers its own button before init. Capture only actions built by the dialog.
    @ModifyExpressionValue(method = {"method_25426()V", "method_37051(I)V"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_4185$class_7840;method_46431()Lnet/minecraft/class_4185;"), require = 1)
    private class_4185 wayfaring$positionNativeButton(class_4185 button) {
        if (wayfaring$dialog != null) wayfaring$dialog.position(button);
        return button;
    }

    @WrapWithCondition(method = "method_25394", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_332;method_27534(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;III)V"))
    private boolean wayfaring$vanillaTitle(class_332 graphics, class_327 font, class_2561 title,
                                           int x, int y, int color) {
        return wayfaring$dialog == null;
    }

    @WrapWithCondition(method = "method_25394", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_5489;method_30888(Lnet/minecraft/class_332;II)V"), require = 1)
    private boolean wayfaring$vanillaMessage(class_5489 message, class_332 graphics, int x, int y) {
        return wayfaring$dialog == null;
    }

    @Override
    public void method_25420(class_332 graphics, int mouseX, int mouseY, float delta) {
        if (wayfaring$dialog == null) super.method_25420(graphics, mouseX, mouseY, delta);
        else wayfaring$dialog.render(graphics, field_22789, field_22790);
    }

    @Override
    protected void method_56131() {
        class_4185 cancel = wayfaring$dialog == null ? null : wayfaring$dialog.preferredFocus();
        if (cancel != null && cancel.field_22763 && field_22787.method_48186().method_48183()) {
            method_48265(cancel);
        } else {
            super.method_56131();
        }
    }

    @Override
    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        return super.method_25401(x, y, horizontal, vertical)
                || (wayfaring$dialog != null && wayfaring$dialog.wheel(x, y, vertical));
    }
}
