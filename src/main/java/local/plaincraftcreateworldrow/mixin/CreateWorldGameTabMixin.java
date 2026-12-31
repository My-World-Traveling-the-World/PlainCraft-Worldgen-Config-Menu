package local.plaincraftcreateworldrow.mixin;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import local.plaincraftworldgenmenu.MenuArt;
import net.minecraft.class_2561;
import net.minecraft.class_339;
import net.minecraft.class_4185;
import net.minecraft.class_7843;
import net.minecraft.class_7845;
import net.minecraft.class_8021;
import net.minecraft.class_8030;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.minecraft.class_8086"},
   priority = 50
)
public abstract class CreateWorldGameTabMixin {
   private static final int SMALL_ROW_WIDTH = 210;
   private static final int LARGE_ROW_WIDTH = 310;
   private static final int GAP = 4;
   private static final int BUTTON_HEIGHT = 20;
   @Shadow
   @Final
   protected class_7845 field_42139;

   @Inject(
      method = {"method_48611"},
      at = {@At("TAIL")},
      require = 0
   )
   private void plaincraft$rowConfigButtons(class_8030 var1, CallbackInfo var2) {
      // The illustrated menu lays out the original widgets after all mod injections.
      if (MenuArt.enabled()) {
         return;
      }
      try {
         plaincraft$organize(this.field_42139);
         this.field_42139.method_48222();
         class_7843.method_49617(this.field_42139, var1, 0.5F, 0.16666667F);
      } catch (Throwable var4) {
      }
   }

   private static void plaincraft$organize(class_7845 var0) throws ReflectiveOperationException {
      List<CreateWorldGameTabMixin.ButtonInfo> var1 = new ArrayList<>();
      List<CreateWorldGameTabMixin.LayoutRemoval> var2 = new ArrayList<>();
      plaincraft$scan(var0, null, -1, var1, var2, newIdentitySet());
      EnumMap var3 = new EnumMap<>(CreateWorldGameTabMixin.Target.class);

      for (CreateWorldGameTabMixin.ButtonInfo var5 : var1) {
         var3.putIfAbsent(var5.target, var5);
      }

      if (!var3.isEmpty()) {
         ArrayList var11 = new ArrayList();
         int var12 = Integer.MAX_VALUE;

         for (CreateWorldGameTabMixin.Target var9 : CreateWorldGameTabMixin.Target.values()) {
            CreateWorldGameTabMixin.ButtonInfo var10 = (CreateWorldGameTabMixin.ButtonInfo)var3.get(var9);
            if (var10 != null) {
               var10.button.method_25355(class_2561.method_43470(var9.label));
               var11.add(var10.button);
               var12 = Math.min(var12, var10.rootRow >= 0 ? var10.rootRow : 4);
            }
         }

         if (!var11.isEmpty()) {
            if (var12 == Integer.MAX_VALUE) {
               var12 = 4;
            }

            for (CreateWorldGameTabMixin.LayoutRemoval var15 : var2) {
               plaincraft$removeChild(var15.owner, var15.child);
            }

            HashSet var14 = new HashSet(var11);

            for (CreateWorldGameTabMixin.ButtonInfo var18 : var1) {
               if (var14.contains(var18.button)) {
                  plaincraft$removeChild(var18.owner, var18.button);
               }
            }

            plaincraft$removeChild(var0, plaincraft$findExistingRow(var0));
            int var17 = var11.size() >= 3 ? 310 : 210;
            CreateWorldGameTabMixin.ButtonRow var19 = new CreateWorldGameTabMixin.ButtonRow(var11, var17);
            var0.method_46455(var19, var12, 0, var0.method_46457().method_46467());
         }
      }
   }

   private static CreateWorldGameTabMixin.ScanStats plaincraft$scan(
      class_7845 var0,
      class_7845 var1,
      int var2,
      List<CreateWorldGameTabMixin.ButtonInfo> var3,
      List<CreateWorldGameTabMixin.LayoutRemoval> var4,
      Set<class_7845> var5
   ) throws ReflectiveOperationException {
      if (!var5.add(var0)) {
         return new CreateWorldGameTabMixin.ScanStats(0, 0);
      } else {
         CreateWorldGameTabMixin.ScanStats var6 = new CreateWorldGameTabMixin.ScanStats(0, 0);
         List var7 = plaincraft$list(var0, "field_40772");

         for (Object var9 : new ArrayList(var7)) {
            Object var10 = plaincraft$cellChild(var9);
            int var11 = var2 >= 0 ? var2 : plaincraft$cellRow(var9);
            if (var10 instanceof class_4185) {
               class_4185 var12 = (class_4185)var10;
               CreateWorldGameTabMixin.Target var20 = plaincraft$classify(var12);
               if (var20 != null) {
                  var3.add(new CreateWorldGameTabMixin.ButtonInfo(var20, var12, var0, var11));
                  var6.targets++;
               } else {
                  var6.others++;
               }
            } else if (var10 instanceof class_7845 var13) {
               CreateWorldGameTabMixin.ScanStats var19 = plaincraft$scan(var13, var0, var11, var3, var4, var5);
               var6.targets = var6.targets + var19.targets;
               var6.others = var6.others + var19.others;
               if (var19.targets > 0 && var19.others == 0) {
                  var4.add(new CreateWorldGameTabMixin.LayoutRemoval(var0, var13));
               } else {
                  var6.others++;
               }
            } else if (!(var10 instanceof CreateWorldGameTabMixin.ButtonRow var14)) {
               if (var10 != null) {
                  var6.others++;
               }
            } else {
               int var15 = 0;

               for (class_4185 var17 : var14.buttons) {
                  CreateWorldGameTabMixin.Target var18 = plaincraft$classify(var17);
                  if (var18 != null) {
                     var3.add(new CreateWorldGameTabMixin.ButtonInfo(var18, var17, null, var11));
                     var15++;
                  }
               }

               if (var15 > 0) {
                  var4.add(new CreateWorldGameTabMixin.LayoutRemoval(var0, var14));
                  var6.targets += var15;
               } else {
                  var6.others++;
               }
            }
         }

         return var6;
      }
   }

   private static class_7845 plaincraft$findExistingRow(class_7845 var0) throws ReflectiveOperationException {
      List var1 = plaincraft$list(var0, "field_40772");

      for (Object var3 : new ArrayList(var1)) {
         if (plaincraft$cellChild(var3) instanceof class_7845 var5 && plaincraft$rowContainsOnlyTargets(var5)) {
            return var5;
         }
      }

      return null;
   }

   private static boolean plaincraft$rowContainsOnlyTargets(class_7845 var0) throws ReflectiveOperationException {
      int var1 = 0;
      int var2 = 0;
      List var3 = plaincraft$list(var0, "field_40772");

      for (Object var5 : new ArrayList(var3)) {
         Object var6 = plaincraft$cellChild(var5);
         if (var6 instanceof class_4185 var7 && plaincraft$classify(var7) != null) {
            var1++;
            continue;
         }

         if (var6 != null) {
            var2++;
         }
      }

      return var1 > 0 && var2 == 0;
   }

   private static void plaincraft$removeChild(class_7845 var0, Object var1) throws ReflectiveOperationException {
      if (var0 != null && var1 != null) {
         List var2 = plaincraft$list(var0, "field_40771");
         List var3 = plaincraft$list(var0, "field_40772");
         var2.removeIf(var1x -> var1x == var1);
         var3.removeIf(var1x -> {
            try {
               return plaincraft$cellChild(var1x) == var1;
            } catch (ReflectiveOperationException var3x) {
               return false;
            }
         });
      }
   }

   private static <T> List<T> plaincraft$list(Object var0, String var1) throws ReflectiveOperationException {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return (List<T>)var2.get(var0);
   }

   private static Object plaincraft$cellChild(Object var0) throws ReflectiveOperationException {
      Field var1 = Class.forName("net.minecraft.class_7838$class_7839").getDeclaredField("field_40752");
      var1.setAccessible(true);
      return var1.get(var0);
   }

   private static int plaincraft$cellRow(Object var0) throws ReflectiveOperationException {
      Field var1 = var0.getClass().getDeclaredField("field_40774");
      var1.setAccessible(true);
      return var1.getInt(var0);
   }

   private static Set<class_7845> newIdentitySet() {
      return Collections.newSetFromMap(new IdentityHashMap<>());
   }

   private static CreateWorldGameTabMixin.Target plaincraft$classify(class_4185 var0) {
      String var1 = var0.method_25369().getString();
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.toLowerCase(Locale.ROOT);
         if (var1.contains("自动调优") || var2.contains("autotune") || var2.contains("auto tune") || var2.contains("plaincraft autotune")) {
            return CreateWorldGameTabMixin.Target.AUTOTUNE;
         } else if (var1.contains("世界生成") || var2.contains("worldgen") || var2.contains("world gen") || var2.contains("tectonic") || var2.contains("terralith")
            )
          {
            return CreateWorldGameTabMixin.Target.WORLDGEN;
         } else if (var1.contains("区块预生成") || var1.contains("预生成配置") || var2.contains("chunky") || var1.contains("鍍哄潡") || var1.contains("棰勾敓")) {
            return CreateWorldGameTabMixin.Target.CHUNKY;
         } else {
            return !var1.contains("巨树")
                  && !var2.contains("huge tree")
                  && !var2.contains("tan's huge trees")
                  && !var2.contains("tanshugetrees")
                  && !var1.contains("宸ㄦ爲")
               ? null
               : CreateWorldGameTabMixin.Target.HUGE_TREES;
         }
      } else {
         return null;
      }
   }

   private static record ButtonInfo(CreateWorldGameTabMixin.Target target, class_4185 button, class_7845 owner, int rootRow) {
   }

   private static final class ButtonRow implements class_8021 {
      private final List<class_4185> buttons;
      private final int totalWidth;
      private int x;
      private int y;

      ButtonRow(List<class_4185> var1, int var2) {
         this.buttons = List.copyOf(var1);
         this.totalWidth = var2;
         this.layoutButtons();
      }

      @Override
      public void method_46421(int var1) {
         this.x = var1;
         this.layoutButtons();
      }

      @Override
      public void method_46419(int var1) {
         this.y = var1;
         this.layoutButtons();
      }

      @Override
      public int method_46426() {
         return this.x;
      }

      @Override
      public int method_46427() {
         return this.y;
      }

      @Override
      public int method_25368() {
         return this.totalWidth;
      }

      @Override
      public int method_25364() {
         return 20;
      }

      @Override
      public void method_48206(Consumer<class_339> var1) {
         for (class_4185 var3 : this.buttons) {
            var1.accept(var3);
         }
      }

      private void layoutButtons() {
         int var1 = this.buttons.size();
         if (var1 > 0) {
            int var2 = this.totalWidth - 4 * Math.max(0, var1 - 1);
            int var3 = var2 / var1;
            int var4 = var2 % var1;
            int var5 = this.x;

            for (int var6 = 0; var6 < var1; var6++) {
               class_4185 var7 = this.buttons.get(var6);
               int var8 = var3 + (var6 < var4 ? 1 : 0);
               var7.field_22764 = true;
               var7.field_22763 = true;
               var7.method_55444(var8, 20, var5, this.y);
               var5 += var8 + 4;
            }
         }
      }
   }

   private static record LayoutRemoval(class_7845 owner, Object child) {
   }

   private static final class ScanStats {
      int targets;
      int others;

      ScanStats(int var1, int var2) {
         this.targets = var1;
         this.others = var2;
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
