package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.WorldMenu;
import net.minecraft.class_34;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_526;
import net.minecraft.class_528;
import net.minecraft.class_8573;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_528.class_4272.class)
abstract class WorldEntryMixin implements WorldMenu.Entry {
    @Shadow @Final private class_526 field_19137;
    @Shadow @Final private class_34 field_19138;
    @Shadow @Final private class_8573 field_19141;

    @Override
    public class_34 wayfaring$summary() {
        return field_19138;
    }

    @Override
    public class_2960 wayfaring$icon() {
        return field_19141.method_52201();
    }

    @Inject(method = "method_25343", at = @At("HEAD"))
    private void wayfaring$drawRow(class_332 g, int index, int y, int x, int width, int height,
                                   int mouseX, int mouseY, boolean hovered, float delta, CallbackInfo ci) {
        WorldMenu menu = WorldMenu.of(field_19137);
        if (menu != null) menu.row(g, this, x, y, width, height, hovered);
    }

    // Let vanilla and the other entry mixins keep rendering the icon, warnings, timer and tooltips.
    @ModifyArg(method = "method_25343", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_332;method_51433(Lnet/minecraft/class_327;Ljava/lang/String;IIIZ)I"), index = 1)
    private String wayfaring$replaceNameAndFolder(String text) {
        return WorldMenu.of(field_19137) == null ? text : "";
    }

    @ModifyArg(method = "method_25343", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)I"), index = 1)
    private class_2561 wayfaring$moveDetailsToCover(class_2561 text) {
        return WorldMenu.of(field_19137) == null ? text : class_2561.method_43473();
    }
}
