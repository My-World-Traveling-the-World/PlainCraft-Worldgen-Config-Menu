package local.plaincraftcreateworldrow.mixin;

import local.plaincraftcreateworldrow.CreationMenu;
import local.plaincraftworldgenmenu.MenuArt;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_8089;
import net.minecraft.class_8209;
import net.minecraft.class_8667;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only the tab bar owned by CreateWorldScreen receives a layout request. */
@Mixin(class_8089.class)
public abstract class CreateWorldTabsMixin implements CreationMenu.TabBar {
    @Shadow @Final private class_8667 field_43080;
    @Unique private boolean plaincraft$creationTabs;

    @Override
    public void plaincraft$placeTabs(int left, int top, int width, int height) {
        plaincraft$creationTabs = true;
        if (field_43080.method_46426() == left && field_43080.method_46427() == top
                && field_43080.method_25368() == width && field_43080.method_25364() == height) {
            return;
        }
        int count = ((class_8089)(Object)this).method_25396().size();
        int tabWidth = (width - (count - 1) * 2) / count;
        field_43080.method_52735(2);
        field_43080.method_48206(widget -> widget.method_55445(tabWidth, height));
        field_43080.method_48222();
        field_43080.method_48229(left, top);
    }

    @Inject(method = "method_25394", at = @At("HEAD"), cancellable = true)
    private void plaincraft$drawTabs(class_332 graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!plaincraft$creationTabs || !MenuArt.enabled()) {
            return;
        }
        for (class_364 child : ((class_8089)(Object)this).method_25396()) {
            if (!(child instanceof class_8209 tab) || !tab.field_22764) {
                continue;
            }
            int x = tab.method_46426();
            int y = tab.method_46427();
            int width = tab.method_25368();
            int height = tab.method_25364();
            boolean active = tab.method_49611();
            boolean hover = tab.method_25405(mouseX, mouseY) || tab.method_25370();
            MenuArt.button(graphics, x, y, width, height, MenuArt.GOLD, hover, false, tab.field_22763);
            if (active) {
                graphics.method_25294(x + 3, y + height - 2, x + width - 3, y + height - 1, MenuArt.GOLD);
            }
            String label = MenuArt.fit(tab.method_25369().getString(), width - 4);
            int color = hover ? 0xff211a12 : active ? MenuArt.GOLD : MenuArt.INK;
            MenuArt.center(graphics, label, x + width / 2, y + (height - 9) / 2, color);
        }
        ci.cancel();
    }
}
