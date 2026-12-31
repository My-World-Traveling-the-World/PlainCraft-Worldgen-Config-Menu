package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.OptionsArt;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Sodium builds its own search, module pages, tooltip area and actions around this backdrop. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen", remap = false)
public abstract class SodiumVideoMixin extends class_437 {
    protected SodiumVideoMixin(class_2561 title) {
        super(title);
    }

    @Override
    public void method_25420(class_332 g, int mouseX, int mouseY, float delta) {
        if (!MenuArt.enabled()) {
            super.method_25420(g, mouseX, mouseY, delta);
            return;
        }
        MenuArt.scene(g, field_22789, field_22790, 2);
        int width = Math.min(field_22789, 606);
        int left = (field_22789 - width) / 2;
        MenuArt.panel(g, left, 0, width, field_22790, OptionsArt.VIDEO);
        OptionsArt.banner(g, left + 2, 1, width - 4, 23, 2);
        g.method_25294(left + 2, 23, left + width - 2, 24, 0x68a7ddd4);
    }
}
