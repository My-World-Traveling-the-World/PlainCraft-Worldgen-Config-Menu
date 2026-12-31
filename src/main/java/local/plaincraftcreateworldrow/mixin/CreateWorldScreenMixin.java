package local.plaincraftcreateworldrow.mixin;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Locale;
import local.plaincraftcreateworldrow.CreationMenu;
import local.plaincraftworldgenmenu.MenuArt;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_525;
import net.minecraft.class_8088;
import net.minecraft.class_8089;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.minecraft.class_525"},
   priority = 50
)
public abstract class CreateWorldScreenMixin extends class_437 {
   @Shadow @Final private class_8088 field_42173;
   @Shadow private class_8089 field_42164;
   @Unique private final CreationMenu plaincraft$creation = new CreationMenu();

   protected CreateWorldScreenMixin(class_2561 title) {
      super(title);
   }

   // Screen.render calls renderBackground after both Great Wall and Streams have
   // adjusted their rectangles at render HEAD, and before it draws any widgets.
   @Override
   public void method_25420(class_332 graphics, int mouseX, int mouseY, float delta) {
      if (MenuArt.enabled() && field_42164 != null && field_42173.method_48614() != null) {
         plaincraft$creation.render((class_525)(Object)this, field_42164, field_42173.method_48614(), graphics, mouseX, mouseY);
      } else {
         super.method_25420(graphics, mouseX, mouseY, delta);
      }
   }

   @Override
   public boolean method_25401(double x, double y, double horizontal, double vertical) {
      if (MenuArt.enabled() && plaincraft$creation.scroll(x, y, vertical)) {
         return true;
      }
      return super.method_25401(x, y, horizontal, vertical);
   }

   // Move just the vanilla footer separator off-canvas. Other mods draw at TAIL.
   @ModifyArg(method = "method_25394", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/class_332;method_25290(Lnet/minecraft/class_2960;IIFFIIII)V"), index = 2)
   private int plaincraft$footerLine(int y) {
      return MenuArt.enabled() ? field_22790 : y;
   }

   private static final int SMALL_ROW_WIDTH = 210;
   private static final int LARGE_ROW_WIDTH = 310;
   private static final int GAP = 4;
   private static final int BUTTON_HEIGHT = 20;

   @Inject(
      method = {"method_25394"},
      at = {@At("HEAD")},
      require = 0
   )
   private void plaincraft$forceConfigButtonRow(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (MenuArt.enabled()) {
         return;
      }
      class_525 var6 = (class_525)(Object)this;

      try {
         plaincraft$centerNativeGameButtons(var6);
         plaincraft$layoutButtons(var6);
      } catch (Throwable var8) {
      }
   }

   private static void plaincraft$centerNativeGameButtons(class_525 var0) {
      int var1 = var0.field_22789 / 2;

      for (class_364 var3 : var0.method_25396()) {
         if (var3 instanceof class_339) {
            class_339 var4 = (class_339)var3;
            if (plaincraft$isNativeGameButton(var4)) {
               int var5 = Math.max(120, var4.method_25368());
               int var6 = Math.max(20, var4.method_25364());
               int var7 = var1 - var5 / 2;
               if (var7 < 20) {
                  var7 = 20;
               }

               if (var7 + var5 > var0.field_22789 - 20) {
                  var7 = Math.max(20, var0.field_22789 - 20 - var5);
               }

               var4.method_55444(var5, var6, var7, var4.method_46427());
            }
         }
      }
   }

   private static boolean plaincraft$isNativeGameButton(class_339 var0) {
      String var1 = var0.method_25369().getString();
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.toLowerCase(Locale.ROOT);
         return var1.contains("游戏模式")
            || var1.contains("难度")
            || var1.contains("允许命令")
            || var2.contains("game mode")
            || var2.contains("difficulty")
            || var2.contains("allow cheats");
      } else {
         return false;
      }
   }

   private static void plaincraft$layoutButtons(class_525 var0) {
      EnumMap var1 = new EnumMap<>(CreateWorldScreenMixin.Target.class);

      for (class_364 var3 : var0.method_25396()) {
         if (var3 instanceof class_4185) {
            class_4185 var4 = (class_4185)var3;
            CreateWorldScreenMixin.Target var5 = classify(var4);
            if (var5 != null) {
               var1.putIfAbsent(var5, var4);
            }
         }
      }

      if (!var1.isEmpty()) {
         ArrayList var18 = new ArrayList();
         int var19 = Integer.MAX_VALUE;
         int var20 = Integer.MAX_VALUE;
         int var21 = Integer.MIN_VALUE;

         for (CreateWorldScreenMixin.Target var9 : CreateWorldScreenMixin.Target.values()) {
            class_4185 var10 = (class_4185)var1.get(var9);
            if (var10 != null) {
               var10.method_25355(class_2561.method_43470(var9.label));
               var18.add(var10);
               var19 = Math.min(var19, var10.method_46427());
               var20 = Math.min(var20, var10.method_46426());
               var21 = Math.max(var21, var10.method_46426() + var10.method_25368());
            }
         }

         if (!var18.isEmpty()) {
            if (var19 == Integer.MAX_VALUE) {
               var19 = 0;
            }

            int var22 = var18.size();
            int var23;
            if (var20 != Integer.MAX_VALUE && var21 != Integer.MIN_VALUE && var21 > var20) {
               var23 = var20 + (var21 - var20) / 2;
            } else {
               var23 = var0.field_22789 / 2;
            }

            int var24 = var22 >= 3 ? 310 : 210;
            int var25 = Math.min(var24, Math.max(120, var0.field_22789 - 40));
            int var26 = var23 - var25 / 2;
            if (var26 < 20) {
               var26 = 20;
            }

            if (var26 + var25 > var0.field_22789 - 20) {
               var26 = Math.max(20, var0.field_22789 - 20 - var25);
            }

            int var11 = var25 - 4 * Math.max(0, var22 - 1);
            int var12 = var11 / var22;
            int var13 = var11 % var22;
            int var14 = var26;

            for (int var15 = 0; var15 < var22; var15++) {
               class_4185 var16 = (class_4185)var18.get(var15);
               int var17 = var12 + (var15 < var13 ? 1 : 0);
               var16.field_22764 = true;
               var16.field_22763 = true;
               var16.method_55444(var17, 20, var14, var19);
               var14 += var17 + 4;
            }
         }
      }
   }

   private static CreateWorldScreenMixin.Target classify(class_4185 var0) {
      String var1 = var0.method_25369().getString();
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.toLowerCase(Locale.ROOT);
         if (var1.contains("自动调优") || var2.contains("autotune") || var2.contains("auto tune") || var2.contains("plaincraft autotune")) {
            return CreateWorldScreenMixin.Target.AUTOTUNE;
         } else if (var1.contains("世界生成") || var2.contains("worldgen") || var2.contains("world gen") || var2.contains("tectonic") || var2.contains("terralith")
            )
          {
            return CreateWorldScreenMixin.Target.WORLDGEN;
         } else if (var1.contains("区块预生成") || var1.contains("预生成配置") || var2.contains("chunky") || var1.contains("鍍哄潡") || var1.contains("棰勾敓")) {
            return CreateWorldScreenMixin.Target.CHUNKY;
         } else {
            return !var1.contains("巨树")
                  && !var2.contains("huge tree")
                  && !var2.contains("tan's huge trees")
                  && !var2.contains("tanshugetrees")
                  && !var1.contains("宸ㄦ爲")
               ? null
               : CreateWorldScreenMixin.Target.HUGE_TREES;
         }
      } else {
         return null;
      }
   }

   private static enum Target {
      AUTOTUNE("自动调优"),
      WORLDGEN("世界生成"),
      CHUNKY("区块预生成"),
      HUGE_TREES("巨树配置");

      private final String label;

      private Target(String nullxx) {
         this.label = nullxx;
      }
   }
}
