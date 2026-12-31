package local.plaincraftworldgenmenu.mixin;

import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "me.shedaniel.clothconfig2.gui.entries.TextListEntry", remap = false)
public interface DescriptionText {
    @Accessor("text") class_2561 wayfaring$text();
}
