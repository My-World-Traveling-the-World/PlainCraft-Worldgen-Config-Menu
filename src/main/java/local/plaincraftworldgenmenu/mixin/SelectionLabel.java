package local.plaincraftworldgenmenu.mixin;

import java.util.function.Function;
import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "me.shedaniel.clothconfig2.gui.entries.SelectionListEntry", remap = false)
public interface SelectionLabel {
    @Accessor("nameProvider") Function<Object, class_2561> wayfaring$label();
}
