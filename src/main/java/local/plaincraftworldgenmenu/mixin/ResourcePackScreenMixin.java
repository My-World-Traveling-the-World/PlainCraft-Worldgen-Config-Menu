package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.MenuArt;
import local.plaincraftworldgenmenu.PackBrowser;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_521;
import net.minecraft.class_5369;
import net.minecraft.class_5375;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;

@Mixin(value = class_5375.class, priority = 500)
public abstract class ResourcePackScreenMixin extends class_437 implements PackBrowser.Host {
    @Shadow @Final private class_5369 field_25468;
    @Shadow @Final private Path field_25474;
    @Shadow private class_521 field_25472;
    @Shadow private class_521 field_25473;
    @Shadow private class_4185 field_25475;
    @Shadow private void method_29678() { throw new AssertionError(); }
    @Unique private PackBrowser wayfaring$packs;

    protected ResourcePackScreenMixin(class_2561 title) {
        super(title);
    }

    @Override
    public PackBrowser wayfaring$browser() {
        return wayfaring$packs;
    }

    @Inject(method = "method_25426", at = @At("TAIL"))
    private void wayfaring$init(CallbackInfo ci) {
        // Minecraft reuses this class for world data packs. Only the client's resource directory qualifies.
        if (!MenuArt.enabled() || !field_25474.equals(field_22787.method_1479())) return;
        wayfaring$packs = new PackBrowser((class_5375)(Object)this, field_25468, field_25472, field_25473,
            field_25475, this::method_29678, this::method_37063, wayfaring$packs);
    }

    @Inject(method = "method_48640", at = @At("TAIL"))
    private void wayfaring$resize(CallbackInfo ci) {
        if (wayfaring$packs != null) wayfaring$packs.resized();
    }

    @Inject(method = "method_48277", at = @At("HEAD"), cancellable = true)
    private void wayfaring$emptyDestination(class_521 source, CallbackInfo ci) {
        // Native switchFocusedList selects the first row, which a mod or a search may have hidden.
        class_521 destination = source == field_25473 ? field_25472 : field_25473;
        if (wayfaring$packs != null && destination.method_25396().isEmpty()) ci.cancel();
    }

    @Inject(method = "method_29678", at = @At("TAIL"))
    private void wayfaring$update(CallbackInfo ci) {
        if (wayfaring$packs != null) wayfaring$packs.refreshRows();
    }

    @Override
    public void method_25420(class_332 g, int mouseX, int mouseY, float delta) {
        if (wayfaring$packs == null) super.method_25420(g, mouseX, mouseY, delta);
        else wayfaring$packs.render(g, mouseX, mouseY);
    }

    @Override
    public boolean method_25402(double x, double y, int button) {
        if (button == 0 && wayfaring$packs != null && wayfaring$packs.click(x, y)) return true;
        return super.method_25402(x, y, button);
    }

    @Override
    public boolean method_25403(double x, double y, int button, double dx, double dy) {
        if (button == 0 && wayfaring$packs != null && wayfaring$packs.drag(y)) return true;
        return super.method_25403(x, y, button, dx, dy);
    }

    @Override
    public boolean method_25406(double x, double y, int button) {
        if (button == 0 && wayfaring$packs != null && wayfaring$packs.release(x, y)) return true;
        return super.method_25406(x, y, button);
    }

    @Override
    public boolean method_25404(int key, int scanCode, int modifiers) {
        if (key == 256 && wayfaring$packs != null) {
            wayfaring$packs.confirm(true);
            return true;
        }
        return super.method_25404(key, scanCode, modifiers);
    }

    @Override
    public void method_25432() {
        if (wayfaring$packs != null) wayfaring$packs.removed();
        super.method_25432();
    }
}
