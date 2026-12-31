package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.SettingsPanel;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "me.shedaniel.clothconfig2.impl.ConfigBuilderImpl", remap = false)
abstract class ClothPanelMixin {
    @Inject(method = "build", at = @At("RETURN"), cancellable = true)
    private void wayfaring$panel(CallbackInfoReturnable<class_437> result) {
        if (!MenuArt.enabled()) return;
        ConfigBuilder builder = (ConfigBuilder)(Object)this;
        class_437 replacement = SettingsPanel.wrap(builder.getParentScreen(), result.getReturnValue());
        if (replacement != null) result.setReturnValue(replacement);
    }
}
