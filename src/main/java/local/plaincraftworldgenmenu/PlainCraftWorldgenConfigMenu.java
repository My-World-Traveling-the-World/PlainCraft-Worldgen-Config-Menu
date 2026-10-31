package local.plaincraftworldgenmenu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import net.minecraft.class_437;

public final class PlainCraftWorldgenConfigMenu implements ModMenuApi {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

   @Override
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return PlainCraftWorldgenConfigMenu::createConfigScreen;
   }

   @Override
   public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
      Map<String, ConfigScreenFactory<?>> var1 = new LinkedHashMap<>();
      var1.put("tectonic", PlainCraftWorldgenConfigMenu::createConfigScreen);
      var1.put("terralith", PlainCraftWorldgenConfigMenu::createConfigScreen);
      var1.put("lithostitched", PlainCraftWorldgenConfigMenu::createConfigScreen);
      var1.put("structurify", PlainCraftWorldgenConfigMenu::createConfigScreen);
      var1.put("ctov", PlainCraftWorldgenConfigMenu::createConfigScreen);
      return var1;
   }

   public static class_437 createConfigScreen(class_437 var0) {
      PlainCraftWorldgenConfigMenu.Targets var1 = PlainCraftWorldgenConfigMenu.Targets.detect();
      PlainCraftWorldgenConfigMenu.WorldgenSettings var2 = PlainCraftWorldgenConfigMenu.WorldgenSettings.load();
      boolean[] var3 = new boolean[]{var2.tectonicEnabled()};
      boolean[] var4 = new boolean[]{var2.tectonicDesertDunes()};
      boolean[] var5 = new boolean[]{var2.tectonicIncreasedHeight()};
      boolean[] var6 = new boolean[]{var2.tectonicLavaRivers()};
      boolean[] var7 = new boolean[]{var2.tectonicMonumentOffset()};
      boolean[] var8 = new boolean[]{var2.tectonicUndergroundRivers()};
      int[] var9 = new int[]{var2.tectonicSnowStartOffset()};
      double[] var10 = new double[]{var2.tectonicDeepOceanDepth()};
      double[] var11 = new double[]{var2.tectonicErosionScale()};
      double[] var12 = new double[]{var2.tectonicOceanDepth()};
      double[] var13 = new double[]{var2.tectonicVerticalMultiplier()};
      boolean[] var14 = new boolean[]{var2.terralithCustomStructures()};
      boolean[] var15 = new boolean[]{var2.terralithSkylands()};
      boolean[] var16 = new boolean[]{var2.terralithTerrainSlabs()};
      boolean[] var17 = new boolean[]{var2.terralithVanillaStoneGen()};
      boolean[] var18 = new boolean[]{var2.lithostitchedBreaksSeedParity()};
      boolean[] var19 = new boolean[]{var2.lithostitchedLogDebugMessages()};
      boolean[] var20 = new boolean[]{var2.structurifyDisableAllStructures()};
      boolean[] var21 = new boolean[]{var2.structurifyPreventStructureOverlap()};
      boolean[] var22 = new boolean[]{var2.structurifyGlobalSpacingEnabled()};
      double[] var23 = new double[]{var2.structurifyGlobalSpacingModifier()};
      boolean[] var24 = new boolean[]{var2.ctovSmallVillage()};
      boolean[] var25 = new boolean[]{var2.ctovMediumVillage()};
      boolean[] var26 = new boolean[]{var2.ctovLargeVillage()};
      boolean[] var27 = new boolean[]{var2.ctovPillagerOutpost()};
      int[] var28 = new int[]{var2.ctovSmallVillageWeight()};
      int[] var29 = new int[]{var2.ctovMediumVillageWeight()};
      int[] var30 = new int[]{var2.ctovLargeVillageWeight()};
      int[] var31 = new int[]{var2.ctovOutpostWeight()};
      ConfigBuilder var32 = ConfigBuilder.create()
         .setParentScreen(var0)
         .setTitle(text("世界生成配置"))
         .setSavingRunnable(
            () -> {
               PlainCraftWorldgenConfigMenu.WorldgenSettings var30x = new PlainCraftWorldgenConfigMenu.WorldgenSettings(
                  var3[0],
                  var4[0],
                  var5[0],
                  var6[0],
                  var7[0],
                  var8[0],
                  clamp(var9[0], -256, 512),
                  clamp(var10[0], -2.0, 0.0),
                  clamp(var11[0], 0.01, 2.0),
                  clamp(var12[0], -2.0, 0.0),
                  clamp(var13[0], 0.25, 4.0),
                  var14[0],
                  var15[0],
                  var16[0],
                  var17[0],
                  var18[0],
                  var19[0],
                  var20[0],
                  var21[0],
                  var22[0],
                  clamp(var23[0], 0.25, 8.0),
                  var24[0],
                  var25[0],
                  var26[0],
                  var27[0],
                  clamp(var28[0], 0, 100),
                  clamp(var29[0], 0, 100),
                  clamp(var30[0], 0, 100),
                  clamp(var31[0], 0, 100)
               );
               var30x.save(var1);
            }
         );
      ConfigEntryBuilder var33 = var32.entryBuilder();
      ConfigCategory var34 = var32.getOrCreateCategory(text("世界生成"));
      if (!var1.any()) {
         var34.addEntry(var33.startTextDescription(text("没有检测到 Tectonic、Terralith、Lithostitched、Structurify 或 CTOV。此菜单不会创建无关配置文件。")).build());
         return var32.build();
      } else {
         var34.addEntry(var33.startTextDescription(text("这些设置主要影响新生成区块；已经生成过的区块不会因为保存配置而自动重塑。Tectonic 地形形状建议开新世界前确定。")).build());
         if (var1.tectonic()) {
            SubCategoryBuilder var35 = var33.startSubCategory(text("Tectonic")).setExpanded(false);
            addBoolean(var35, var33, "启用 Tectonic", var3, true, "对应 tectonic.json 的 mod_enabled/enabled。");
            addBoolean(var35, var33, "沙漠沙丘/岛屿模块", var4, true, "新版 Tectonic 3 对应 islands.enabled。");
            addBoolean(var35, var33, "提高世界高度", var5, true, "开启时 max_y 写为 640，关闭时写为 320。");
            addBoolean(var35, var33, "熔岩河/熔岩隧道", var6, true, "对应 lava_tunnels 或旧版 lava_rivers。");
            addBoolean(var35, var33, "海底神殿偏移", var7, true, "开启后 monument_offset 写为 -30。");
            addBoolean(var35, var33, "地下河", var8, true, "对应 continents.underground_rivers。");
            addInt(var35, var33, "雪线偏移", var9, 128, -256, 512, "雪线高度偏移。");
            addDouble(var35, var33, "深海深度", var10, -0.45, -2.0, 0.0, "数值越低深海越深。");
            addDouble(var35, var33, "侵蚀缩放", var11, 0.25, 0.01, 2.0, "影响大陆地形侵蚀尺度。");
            addDouble(var35, var33, "海洋深度", var12, -0.15, -2.0, 0.0, "数值越低海洋越深。");
            addDouble(var35, var33, "垂直缩放", var13, 1.1, 0.25, 4.0, "影响整体高度起伏。");
            var34.addEntry(var35.build());
         }

         if (var1.terralith()) {
            SubCategoryBuilder var36 = var33.startSubCategory(text("Terralith")).setExpanded(false);
            addBoolean(var36, var33, "自定义结构", var14, true, "terralith.json modules.custom_structures。");
            addBoolean(var36, var33, "空岛模块", var15, true, "terralith.json modules.skylands。");
            addBoolean(var36, var33, "地形台阶", var16, true, "terralith.json modules.terrain_slabs。");
            addBoolean(var36, var33, "原版石头生成", var17, false, "terralith.json modules.vanilla_stone_gen。");
            var34.addEntry(var36.build());
         }

         if (var1.lithostitched()) {
            SubCategoryBuilder var37 = var33.startSubCategory(text("Lithostitched")).setExpanded(false);
            addBoolean(var37, var33, "允许破坏种子一致性", var18, true, "lithostitched.json breaks_seed_parity。");
            addBoolean(var37, var33, "调试日志", var19, false, "lithostitched.json log_debug_messages。");
            var34.addEntry(var37.build());
         }

         if (var1.structurify()) {
            SubCategoryBuilder var38 = var33.startSubCategory(text("Structurify")).setExpanded(false);
            addBoolean(var38, var33, "禁用全部结构", var20, false, "structurify.json general.disable_all_structures。");
            addBoolean(var38, var33, "阻止结构重叠", var21, false, "structurify.json general.prevent_structure_overlap。");
            addBoolean(var38, var33, "启用全局间距倍率", var22, true, "structurify.json general.enable_global_spacing_and_separation_modifier。");
            addDouble(var38, var33, "全局结构间距倍率", var23, 1.5, 0.25, 8.0, "数值越大结构越稀疏，越小越密集。");
            var34.addEntry(var38.build());
         }

         if (var1.ctov()) {
            SubCategoryBuilder var39 = var33.startSubCategory(text("CTOV")).setExpanded(false);
            addBoolean(var39, var33, "小型村庄", var24, true, "ctov.json structures.generatesmallVillage。");
            addBoolean(var39, var33, "中型村庄", var25, true, "ctov.json structures.generatemediumVillage。");
            addBoolean(var39, var33, "大型村庄", var26, true, "保留大型村庄时这里应保持开启。");
            addBoolean(var39, var33, "掠夺者前哨站", var27, true, "ctov.json structures.generatePillagerOutpost。");
            addInt(var39, var33, "小型村庄权重", var28, 10, 0, 100, "越高越常见。");
            addInt(var39, var33, "中型村庄权重", var29, 4, 0, 100, "越高越常见。");
            addInt(var39, var33, "大型村庄权重", var30, 1, 0, 100, "越高越常见，也会增加结构生成压力。");
            addInt(var39, var33, "前哨站权重", var31, 1, 0, 100, "越高越常见。");
            var34.addEntry(var39.build());
         }

         return var32.build();
      }
   }

   private static void addBoolean(SubCategoryBuilder var0, ConfigEntryBuilder var1, String var2, boolean[] var3, boolean var4, String var5) {
      var0.add(
         (AbstractConfigListEntry)var1.startBooleanToggle(text(var2), var3[0])
            .setDefaultValue(var4)
            .setTooltip(text(var5))
            .setSaveConsumer(var1x -> var3[0] = var1x)
            .build()
      );
   }

   private static void addInt(SubCategoryBuilder var0, ConfigEntryBuilder var1, String var2, int[] var3, int var4, int var5, int var6, String var7) {
      var0.add(
         (AbstractConfigListEntry)var1.startIntField(text(var2), var3[0])
            .setDefaultValue(var4)
            .setMin(var5)
            .setMax(var6)
            .setTooltip(text(var7))
            .setSaveConsumer(var1x -> var3[0] = var1x)
            .build()
      );
   }

   private static void addDouble(
      SubCategoryBuilder var0, ConfigEntryBuilder var1, String var2, double[] var3, double var4, double var6, double var8, String var10
   ) {
      var0.add(
         (AbstractConfigListEntry)var1.startDoubleField(text(var2), var3[0])
            .setDefaultValue(var4)
            .setMin(var6)
            .setMax(var8)
            .setTooltip(text(var10))
            .setSaveConsumer(var1x -> var3[0] = var1x)
            .build()
      );
   }

   private static class_2561 text(String var0) {
      return class_2561.method_43470(var0);
   }

   private static int clamp(int var0, int var1, int var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static double clamp(double var0, double var2, double var4) {
      return Math.max(var2, Math.min(var4, var0));
   }

   private static boolean isTectonic3(JsonObject var0) {
      return hasObject(var0, "general")
         || hasObject(var0, "global_terrain")
         || hasObject(var0, "continents")
         || hasObject(var0, "oceans")
         || hasObject(var0, "islands")
         || var0.has("minor_version");
   }

   private static boolean hasObject(JsonObject var0, String var1) {
      JsonElement var2 = var0.get(var1);
      return var2 != null && var2.isJsonObject();
   }

   private static JsonObject getOrCreateObject(JsonObject var0, String var1) {
      JsonElement var2 = var0.get(var1);
      if (var2 != null && var2.isJsonObject()) {
         return var2.getAsJsonObject();
      } else {
         JsonObject var3 = new JsonObject();
         var0.add(var1, var3);
         return var3;
      }
   }

   private static JsonObject getObject(JsonObject var0, String var1) {
      JsonElement var2 = var0.get(var1);
      return var2 != null && var2.isJsonObject() ? var2.getAsJsonObject() : new JsonObject();
   }

   private static JsonObject readJson(Path var0) {
      if (!Files.exists(var0)) {
         return new JsonObject();
      } else {
         try (BufferedReader var1 = Files.newBufferedReader(var0, StandardCharsets.UTF_8)) {
            JsonElement var2 = JsonParser.parseReader(var1);
            return var2 != null && var2.isJsonObject() ? var2.getAsJsonObject() : new JsonObject();
         } catch (Throwable var6) {
            return new JsonObject();
         }
      }
   }

   private static void writeJson(Path var0, JsonObject var1) throws IOException {
      Files.createDirectories(var0.getParent());

      try (BufferedWriter var2 = Files.newBufferedWriter(var0, StandardCharsets.UTF_8)) {
         GSON.toJson(var1, var2);
      }
   }

   private static boolean getBoolean(JsonObject var0, String var1, boolean var2) {
      JsonElement var3 = var0.get(var1);
      if (var3 != null && var3.isJsonPrimitive()) {
         try {
            return var3.getAsBoolean();
         } catch (Throwable var5) {
            return var2;
         }
      } else {
         return var2;
      }
   }

   private static int getInt(JsonObject var0, String var1, int var2) {
      JsonElement var3 = var0.get(var1);
      if (var3 != null && var3.isJsonPrimitive()) {
         try {
            return var3.getAsInt();
         } catch (Throwable var5) {
            return var2;
         }
      } else {
         return var2;
      }
   }

   private static double getDouble(JsonObject var0, String var1, double var2) {
      JsonElement var4 = var0.get(var1);
      if (var4 != null && var4.isJsonPrimitive()) {
         try {
            return var4.getAsDouble();
         } catch (Throwable var6) {
            return var2;
         }
      } else {
         return var2;
      }
   }

   private static record Targets(boolean tectonic, boolean terralith, boolean lithostitched, boolean structurify, boolean ctov) {
      static PlainCraftWorldgenConfigMenu.Targets detect() {
         FabricLoader var0 = FabricLoader.getInstance();
         Path var1 = var0.getConfigDir();
         return new PlainCraftWorldgenConfigMenu.Targets(
            loaded(var0, "tectonic") || Files.exists(var1.resolve("tectonic.json")),
            loaded(var0, "terralith") || Files.exists(var1.resolve("terralith.json")),
            loaded(var0, "lithostitched") || Files.exists(var1.resolve("lithostitched.json")),
            loaded(var0, "structurify") || Files.exists(var1.resolve("structurify.json")),
            loaded(var0, "ctov") || Files.exists(var1.resolve("ctov.json"))
         );
      }

      boolean any() {
         return this.tectonic || this.terralith || this.lithostitched || this.structurify || this.ctov;
      }

      private static boolean loaded(FabricLoader var0, String var1) {
         try {
            return var0.isModLoaded(var1);
         } catch (Throwable var3) {
            return false;
         }
      }
   }

   private static record WorldgenSettings(
      boolean tectonicEnabled,
      boolean tectonicDesertDunes,
      boolean tectonicIncreasedHeight,
      boolean tectonicLavaRivers,
      boolean tectonicMonumentOffset,
      boolean tectonicUndergroundRivers,
      int tectonicSnowStartOffset,
      double tectonicDeepOceanDepth,
      double tectonicErosionScale,
      double tectonicOceanDepth,
      double tectonicVerticalMultiplier,
      boolean terralithCustomStructures,
      boolean terralithSkylands,
      boolean terralithTerrainSlabs,
      boolean terralithVanillaStoneGen,
      boolean lithostitchedBreaksSeedParity,
      boolean lithostitchedLogDebugMessages,
      boolean structurifyDisableAllStructures,
      boolean structurifyPreventStructureOverlap,
      boolean structurifyGlobalSpacingEnabled,
      double structurifyGlobalSpacingModifier,
      boolean ctovSmallVillage,
      boolean ctovMediumVillage,
      boolean ctovLargeVillage,
      boolean ctovPillagerOutpost,
      int ctovSmallVillageWeight,
      int ctovMediumVillageWeight,
      int ctovLargeVillageWeight,
      int ctovOutpostWeight
   ) {
      static PlainCraftWorldgenConfigMenu.WorldgenSettings load() {
         Path var0 = FabricLoader.getInstance().getConfigDir();
         JsonObject var1 = PlainCraftWorldgenConfigMenu.readJson(var0.resolve("tectonic.json"));
         JsonObject var2 = PlainCraftWorldgenConfigMenu.getObject(var1, "general");
         JsonObject var3 = PlainCraftWorldgenConfigMenu.getObject(var1, "global_terrain");
         JsonObject var4 = PlainCraftWorldgenConfigMenu.getObject(var1, "continents");
         JsonObject var5 = PlainCraftWorldgenConfigMenu.getObject(var1, "oceans");
         JsonObject var6 = PlainCraftWorldgenConfigMenu.getObject(var1, "islands");
         JsonObject var7 = PlainCraftWorldgenConfigMenu.getObject(var1, "feature_toggles");
         JsonObject var8 = PlainCraftWorldgenConfigMenu.getObject(var1, "terrain_scales");
         JsonObject var9 = PlainCraftWorldgenConfigMenu.getObject(PlainCraftWorldgenConfigMenu.readJson(var0.resolve("terralith.json")), "modules");
         JsonObject var10 = PlainCraftWorldgenConfigMenu.readJson(var0.resolve("lithostitched.json"));
         JsonObject var11 = PlainCraftWorldgenConfigMenu.getObject(PlainCraftWorldgenConfigMenu.readJson(var0.resolve("structurify.json")), "general");
         JsonObject var12 = PlainCraftWorldgenConfigMenu.readJson(var0.resolve("ctov.json"));
         JsonObject var13 = PlainCraftWorldgenConfigMenu.getObject(var12, "structures");
         JsonObject var14 = PlainCraftWorldgenConfigMenu.getObject(var12, "weights");
         boolean var15 = PlainCraftWorldgenConfigMenu.getBoolean(var7, "increased_height", true);
         int var16 = PlainCraftWorldgenConfigMenu.getInt(var3, "max_y", var15 ? 640 : 320);
         return new PlainCraftWorldgenConfigMenu.WorldgenSettings(
            PlainCraftWorldgenConfigMenu.getBoolean(var2, "mod_enabled", PlainCraftWorldgenConfigMenu.getBoolean(var1, "enabled", true)),
            PlainCraftWorldgenConfigMenu.getBoolean(var6, "enabled", PlainCraftWorldgenConfigMenu.getBoolean(var7, "desert_dunes", true)),
            var16 > 384,
            PlainCraftWorldgenConfigMenu.getBoolean(var3, "lava_tunnels", PlainCraftWorldgenConfigMenu.getBoolean(var7, "lava_rivers", true)),
            PlainCraftWorldgenConfigMenu.getInt(var5, "monument_offset", PlainCraftWorldgenConfigMenu.getBoolean(var7, "monument_offset", true) ? -30 : 0) != 0,
            PlainCraftWorldgenConfigMenu.getBoolean(var4, "underground_rivers", PlainCraftWorldgenConfigMenu.getBoolean(var7, "underground_rivers", true)),
            PlainCraftWorldgenConfigMenu.getInt(var2, "snow_start_offset", PlainCraftWorldgenConfigMenu.getInt(var1, "snow_start_offset", 128)),
            PlainCraftWorldgenConfigMenu.getDouble(var5, "deep_ocean_depth", PlainCraftWorldgenConfigMenu.getDouble(var8, "deep_ocean_depth", -0.45)),
            PlainCraftWorldgenConfigMenu.getDouble(var4, "erosion_scale", PlainCraftWorldgenConfigMenu.getDouble(var8, "erosion_scale", 0.25)),
            PlainCraftWorldgenConfigMenu.getDouble(var5, "ocean_depth", PlainCraftWorldgenConfigMenu.getDouble(var8, "ocean_depth", -0.15)),
            PlainCraftWorldgenConfigMenu.getDouble(var3, "vertical_scale", PlainCraftWorldgenConfigMenu.getDouble(var8, "vertical_multiplier", 1.1)),
            PlainCraftWorldgenConfigMenu.getBoolean(var9, "custom_structures", true),
            PlainCraftWorldgenConfigMenu.getBoolean(var9, "skylands", true),
            PlainCraftWorldgenConfigMenu.getBoolean(var9, "terrain_slabs", true),
            PlainCraftWorldgenConfigMenu.getBoolean(var9, "vanilla_stone_gen", false),
            PlainCraftWorldgenConfigMenu.getBoolean(var10, "breaks_seed_parity", true),
            PlainCraftWorldgenConfigMenu.getBoolean(var10, "log_debug_messages", false),
            PlainCraftWorldgenConfigMenu.getBoolean(var11, "disable_all_structures", false),
            PlainCraftWorldgenConfigMenu.getBoolean(var11, "prevent_structure_overlap", false),
            PlainCraftWorldgenConfigMenu.getBoolean(var11, "enable_global_spacing_and_separation_modifier", true),
            PlainCraftWorldgenConfigMenu.getDouble(var11, "global_spacing_and_separation_modifier", 1.5),
            PlainCraftWorldgenConfigMenu.getBoolean(var13, "generatesmallVillage", true),
            PlainCraftWorldgenConfigMenu.getBoolean(var13, "generatemediumVillage", true),
            PlainCraftWorldgenConfigMenu.getBoolean(var13, "generatelargeVillage", true),
            PlainCraftWorldgenConfigMenu.getBoolean(var13, "generatePillagerOutpost", true),
            PlainCraftWorldgenConfigMenu.getInt(var14, "smallVillageWeight", 10),
            PlainCraftWorldgenConfigMenu.getInt(var14, "mediumVillageWeight", 4),
            PlainCraftWorldgenConfigMenu.getInt(var14, "largeVillageWeight", 1),
            PlainCraftWorldgenConfigMenu.getInt(var14, "OutpostWeight", 1)
         );
      }

      void save(PlainCraftWorldgenConfigMenu.Targets var1) {
         Path var2 = FabricLoader.getInstance().getConfigDir();

         try {
            if (var1.tectonic()) {
               this.saveTectonic(var2.resolve("tectonic.json"));
            }

            if (var1.terralith()) {
               this.saveTerralith(var2.resolve("terralith.json"));
            }

            if (var1.lithostitched()) {
               this.saveLithostitched(var2.resolve("lithostitched.json"));
            }

            if (var1.structurify()) {
               this.saveStructurify(var2.resolve("structurify.json"));
            }

            if (var1.ctov()) {
               this.saveCtov(var2.resolve("ctov.json"));
            }
         } catch (IOException var4) {
            throw new IllegalStateException("Failed to save PlainCraft worldgen config", var4);
         }
      }

      private void saveTectonic(Path var1) throws IOException {
         JsonObject var2 = PlainCraftWorldgenConfigMenu.readJson(var1);
         if (PlainCraftWorldgenConfigMenu.isTectonic3(var2)) {
            JsonObject var8 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "general");
            JsonObject var9 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "global_terrain");
            JsonObject var5 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "continents");
            JsonObject var6 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "oceans");
            JsonObject var7 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "islands");
            var8.addProperty("mod_enabled", this.tectonicEnabled);
            var8.addProperty("snow_start_offset", this.tectonicSnowStartOffset);
            var7.addProperty("enabled", this.tectonicDesertDunes);
            var9.addProperty("max_y", this.tectonicIncreasedHeight ? 640 : 320);
            var9.addProperty("vertical_scale", this.tectonicVerticalMultiplier);
            var9.addProperty("lava_tunnels", this.tectonicLavaRivers);
            var5.addProperty("erosion_scale", this.tectonicErosionScale);
            var5.addProperty("underground_rivers", this.tectonicUndergroundRivers);
            var6.addProperty("deep_ocean_depth", this.tectonicDeepOceanDepth);
            var6.addProperty("ocean_depth", this.tectonicOceanDepth);
            var6.addProperty("monument_offset", this.tectonicMonumentOffset ? -30 : 0);
            PlainCraftWorldgenConfigMenu.writeJson(var1, var2);
         } else {
            JsonObject var3 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "feature_toggles");
            JsonObject var4 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "terrain_scales");
            var2.addProperty("enabled", this.tectonicEnabled);
            var3.addProperty("desert_dunes", this.tectonicDesertDunes);
            var3.addProperty("increased_height", this.tectonicIncreasedHeight);
            var3.addProperty("lava_rivers", this.tectonicLavaRivers);
            var3.addProperty("monument_offset", this.tectonicMonumentOffset);
            var3.addProperty("underground_rivers", this.tectonicUndergroundRivers);
            var2.addProperty("snow_start_offset", this.tectonicSnowStartOffset);
            var4.addProperty("deep_ocean_depth", this.tectonicDeepOceanDepth);
            var4.addProperty("erosion_scale", this.tectonicErosionScale);
            var4.addProperty("ocean_depth", this.tectonicOceanDepth);
            var4.addProperty("vertical_multiplier", this.tectonicVerticalMultiplier);
            PlainCraftWorldgenConfigMenu.writeJson(var1, var2);
         }
      }

      private void saveTerralith(Path var1) throws IOException {
         JsonObject var2 = PlainCraftWorldgenConfigMenu.readJson(var1);
         JsonObject var3 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "modules");
         var3.addProperty("custom_structures", this.terralithCustomStructures);
         var3.addProperty("skylands", this.terralithSkylands);
         var3.addProperty("terrain_slabs", this.terralithTerrainSlabs);
         var3.addProperty("vanilla_stone_gen", this.terralithVanillaStoneGen);
         PlainCraftWorldgenConfigMenu.writeJson(var1, var2);
      }

      private void saveLithostitched(Path var1) throws IOException {
         JsonObject var2 = PlainCraftWorldgenConfigMenu.readJson(var1);
         var2.addProperty("breaks_seed_parity", this.lithostitchedBreaksSeedParity);
         var2.addProperty("log_debug_messages", this.lithostitchedLogDebugMessages);
         PlainCraftWorldgenConfigMenu.writeJson(var1, var2);
      }

      private void saveStructurify(Path var1) throws IOException {
         JsonObject var2 = PlainCraftWorldgenConfigMenu.readJson(var1);
         JsonObject var3 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "general");
         var3.addProperty("disable_all_structures", this.structurifyDisableAllStructures);
         var3.addProperty("prevent_structure_overlap", this.structurifyPreventStructureOverlap);
         var3.addProperty("enable_global_spacing_and_separation_modifier", this.structurifyGlobalSpacingEnabled);
         var3.addProperty("global_spacing_and_separation_modifier", this.structurifyGlobalSpacingModifier);
         PlainCraftWorldgenConfigMenu.writeJson(var1, var2);
      }

      private void saveCtov(Path var1) throws IOException {
         JsonObject var2 = PlainCraftWorldgenConfigMenu.readJson(var1);
         JsonObject var3 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "structures");
         JsonObject var4 = PlainCraftWorldgenConfigMenu.getOrCreateObject(var2, "weights");
         var3.addProperty("generatesmallVillage", this.ctovSmallVillage);
         var3.addProperty("generatemediumVillage", this.ctovMediumVillage);
         var3.addProperty("generatelargeVillage", this.ctovLargeVillage);
         var3.addProperty("generatePillagerOutpost", this.ctovPillagerOutpost);
         var4.addProperty("smallVillageWeight", this.ctovSmallVillageWeight);
         var4.addProperty("mediumVillageWeight", this.ctovMediumVillageWeight);
         var4.addProperty("largeVillageWeight", this.ctovLargeVillageWeight);
         var4.addProperty("OutpostWeight", this.ctovOutpostWeight);
         PlainCraftWorldgenConfigMenu.writeJson(var1, var2);
      }
   }
}
