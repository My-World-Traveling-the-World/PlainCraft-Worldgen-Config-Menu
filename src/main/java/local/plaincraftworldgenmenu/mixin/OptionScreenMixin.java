package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.OptionsArt;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_446;
import net.minecraft.class_4667;
import net.minecraft.class_7944;
import net.minecraft.class_8219;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_4667.class, class_7944.class, class_8219.class})
public abstract class OptionScreenMixin extends class_437 {
    protected OptionScreenMixin(class_2561 title) {
        super(title);
    }

    @Inject(method = "method_25426", at = @At("TAIL"))
    private void wayfaring$skin(CallbackInfo ci) {
        if (OptionsArt.secondary(this)) OptionsArt.secondaryWidgets(this);
    }

    @Override
    public void method_25420(class_332 g, int mouseX, int mouseY, float delta) {
        if (!OptionsArt.secondary(this)) {
            super.method_25420(g, mouseX, mouseY, delta);
            return;
        }
        class_437 screen = this;
        int scene = screen instanceof class_446 ? 2 : 1;
        int width = screen instanceof class_7944 ? field_22789 - 4 : Math.min(500, field_22789 - 4);
        int x = (field_22789 - width) / 2;
        int header = 33;
        int footer = 33;
        if (screen instanceof class_4667 options) {
            header = options.field_49503.method_48998();
            footer = options.field_49503.method_48994();
        }
        MenuArt.scene(g, field_22789, field_22790, scene);
        MenuArt.panel(g, x, 2, width, field_22790 - 4, scene == 2 ? OptionsArt.VIDEO : MenuArt.GOLD);
        OptionsArt.banner(g, x + 2, 4, width - 4, header - 4, scene);
        int bottom = field_22790 - footer;
        g.method_25294(x + 2, bottom, x + width - 2, bottom + 1, OptionsArt.LINE);
    }
}
