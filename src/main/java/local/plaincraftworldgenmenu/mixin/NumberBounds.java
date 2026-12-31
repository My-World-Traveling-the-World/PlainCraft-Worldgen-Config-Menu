package local.plaincraftworldgenmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "me.shedaniel.clothconfig2.gui.entries.AbstractNumberListEntry", remap = false)
public interface NumberBounds {
    @Accessor("minimum") Object wayfaring$minimum();
    @Accessor("maximum") Object wayfaring$maximum();
}
