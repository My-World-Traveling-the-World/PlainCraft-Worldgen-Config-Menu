package local.plaincraftworldgenmenu.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import mod.crend.autohud.render.ComponentRenderer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_329;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(class_329.class)
abstract class ExperienceBarMixin {
    // Platform 1.4.1 draws XP inside INFO_BAR and returns false at Auto HUD's vanilla call site.
    // Wrap the XP draw itself so jump, locator and other registered layers keep their own visibility.
    @Unique private static final boolean wayfaring$platformXp =
            wayfaring$hasVersion("platform", "1.4.1") && wayfaring$hasVersion("autohud", "8.11");

    @Unique
    private static boolean wayfaring$hasVersion(String id, String version) {
        return FabricLoader.getInstance().getModContainer(id)
                .map(mod -> version.equals(mod.getMetadata().getVersion().getFriendlyString()))
                .orElse(false);
    }

    @WrapMethod(method = "method_1754(Lnet/minecraft/class_332;I)V", require = 1)
    private void wayfaring$experienceBar(class_332 graphics, int x, Operation<Void> draw) {
        if (wayfaring$platformXp) {
            ComponentRenderer.EXPERIENCE_BAR.wrap(graphics, () -> draw.call(graphics, x));
        } else {
            draw.call(graphics, x);
        }
    }
}
