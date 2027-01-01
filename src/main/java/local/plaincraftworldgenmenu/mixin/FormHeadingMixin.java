package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuPages;
import net.minecraft.class_412;
import net.minecraft.class_420;
import net.minecraft.class_422;
import net.minecraft.class_436;
import net.minecraft.class_437;
import net.minecraft.class_524;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** These screens hardcode text coordinates separately from their editable fields. */
@Mixin({class_420.class, class_422.class, class_524.class, class_412.class, class_436.class})
abstract class FormHeadingMixin {
    @ModifyArg(method = "method_25394", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_332;method_27534(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;III)V"),
            index = 3)
    private int wayfaring$heading(int y) {
        class_437 screen = (class_437)(Object)this;
        MenuPages page = MenuPages.of(screen);
        if (page == MenuPages.LAN) return page.formTop(screen) + switch (y) {
            case 82 -> 35;
            case 142 -> 80;
            default -> 12;
        };
        if (page == MenuPages.CONNECT) return page.formTop(screen) + 19;
        return page == null ? y : page.formTop(screen) + 12;
    }

    @ModifyArg(method = "method_25394", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_332;method_27535(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;III)I"),
            index = 3)
    private int wayfaring$serverLabel(int y) {
        class_437 screen = (class_437)(Object)this;
        MenuPages page = MenuPages.of(screen);
        if (page != MenuPages.ADDRESS && page != MenuPages.DIRECT) return y;
        return page.formTop(screen) + (page == MenuPages.ADDRESS && y == 94 ? 81 : 41);
    }
}
