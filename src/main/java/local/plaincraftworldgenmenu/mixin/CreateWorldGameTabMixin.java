package local.plaincraftworldgenmenu.mixin;

import local.plaincraftworldgenmenu.PlainCraftWorldgenConfigMenu;
import net.minecraft.class_155;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_7847;
import net.minecraft.class_8086;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.minecraft.class_525$class_8093"}
)
public abstract class CreateWorldGameTabMixin extends class_8086 {
   protected CreateWorldGameTabMixin(class_2561 var1) {
      super(var1);
   }

   @Inject(
      method = {"<init>"},
      at = {@At("TAIL")},
      require = 0
   )
   private void plaincraft$addWorldgenButton(CallbackInfo var1) {
      class_4185 var2 = class_4185.method_46430(class_2561.method_43470("世界生成配置"), var0 -> plaincraft$openWorldgenConfigScreen())
         .method_46432(210)
         .method_46431();
      int var3 = class_155.method_16673().method_48022() ? 5 : 6;
      class_7847 var4 = this.field_42139.method_46457().method_46467();
      this.field_42139.method_46455(var2, var3, 0, var4);
   }

   private static void plaincraft$openWorldgenConfigScreen() {
      class_310 var0 = class_310.method_1551();
      if (var0 != null) {
         class_437 var1 = var0.field_1755;
         if (var1 != null) {
            var0.method_1507(PlainCraftWorldgenConfigMenu.createConfigScreen(var1));
         }
      }
   }
}
