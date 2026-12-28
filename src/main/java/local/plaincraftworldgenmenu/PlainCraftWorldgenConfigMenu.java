package local.plaincraftworldgenmenu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import net.minecraft.class_437;

public final class PlainCraftWorldgenConfigMenu implements ModMenuApi {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().serializeNulls().create();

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
      Path configDir = FabricLoader.getInstance().getConfigDir();
      WorldgenSettings var2 = WorldgenSettings.load(configDir);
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
                  var9[0],
                  var10[0],
                  var11[0],
                  var12[0],
                  var13[0],
                  var14[0],
                  var15[0],
                  var16[0],
                  var17[0],
                  var18[0],
                  var19[0],
                  var20[0],
                  var21[0],
                  var22[0],
                  var23[0],
                  var24[0],
                  var25[0],
                  var26[0],
                  var27[0],
                  var28[0],
                  var29[0],
                  var30[0],
                  var31[0]
               );
               var30x.save(configDir, var1, var2);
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
            addBoolean(var35, var33, "提高世界高度", var5, true, "保留现有高度。切换后保存时，Tectonic 3 开启写入 640，关闭写入 320。");
            addBoolean(var35, var33, "熔岩河/熔岩隧道", var6, true, "对应 lava_tunnels 或旧版 lava_rivers。");
            addBoolean(var35, var33, "海底神殿偏移", var7, true, "保留现有偏移。切换后保存时，Tectonic 3 开启写入 -30，关闭写入 0。");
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
      int initial = var3[0];
      var0.add(
         (AbstractConfigListEntry)var1.startIntField(text(var2), var3[0])
            .setDefaultValue(var4)
            .setErrorSupplier(value -> rangeError(value, initial, var5, var6))
            .setTooltip(text(var7))
            .setSaveConsumer(var1x -> var3[0] = var1x)
            .build()
      );
   }

   private static void addDouble(
      SubCategoryBuilder var0, ConfigEntryBuilder var1, String var2, double[] var3, double var4, double var6, double var8, String var10
   ) {
      double initial = var3[0];
      var0.add(
         (AbstractConfigListEntry)var1.startDoubleField(text(var2), var3[0])
            .setDefaultValue(var4)
            .setErrorSupplier(value -> rangeError(value, initial, var6, var8))
            .setTooltip(text(var10))
            .setSaveConsumer(var1x -> var3[0] = var1x)
            .build()
      );
   }

   private static class_2561 text(String var0) {
      return class_2561.method_43470(var0);
   }

   // 整合包可能已有超出控件范围的自定义值。仅校验新输入，避免无关项目阻止保存。
   private static Optional<class_2561> rangeError(Number value, Number initial, Number min, Number max) {
      if (initial.equals(value) || value != null && value.doubleValue() >= min.doubleValue() && value.doubleValue() <= max.doubleValue()) {
         return Optional.empty();
      }
      return Optional.of(text("请输入 " + min + " 到 " + max + " 范围内的数值。"));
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

   private static JsonObject readJson(Path path) {
      try {
         return readConfig(path);
      } catch (IOException failure) {
         return new JsonObject();
      }
   }

   private static JsonObject readConfig(Path path) throws IOException {
      if (Files.notExists(path)) return new JsonObject();
      try (BufferedReader input = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
         JsonElement json = JsonParser.parseReader(input);
         if (json.isJsonObject()) return json.getAsJsonObject();
         throw new IOException("配置文件根节点必须是 JSON 对象 " + path);
      } catch (JsonParseException failure) {
         throw new IOException("配置文件解析失败 " + path, failure);
      }
   }

   static synchronized void saveChanges(Path path, JsonObject opened, JsonObject edited) throws IOException {
      if (opened.equals(edited)) return;
      Files.createDirectories(path.getParent());
      Path temporary = Files.createTempFile(path.getParent(), path.getFileName().toString(), ".tmp");
      try {
         // 写临时文件期间，外部工具也可能保存高度。替换前复核原文，有变化就重新合入界面差异。
         for (int attempt = 0; attempt < 3; attempt++) {
            JsonObject source = readConfig(path);
            JsonObject merged = source.deepCopy();
            mergeChanges(merged, opened, edited);
            if (merged.equals(source)) return;
            try (BufferedWriter output = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
               GSON.toJson(merged, output);
            }
            if (!source.equals(readConfig(path))) continue;
            try {
               Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
               Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
            return;
         }
         throw new IOException("配置文件持续被修改，已中止覆盖 " + path);
      } finally {
         Files.deleteIfExists(temporary);
      }
   }

   private static void mergeChanges(JsonObject latest, JsonObject opened, JsonObject edited) {
      for (Map.Entry<String, JsonElement> entry : edited.entrySet()) {
         String key = entry.getKey();
         JsonElement value = entry.getValue();
         if (value.equals(opened.get(key))) continue;
         if (value.isJsonObject()) {
            mergeChanges(getOrCreateObject(latest, key), opened.getAsJsonObject(key), value.getAsJsonObject());
         } else {
            latest.add(key, value);
         }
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

   record Targets(boolean tectonic, boolean terralith, boolean lithostitched, boolean structurify, boolean ctov) {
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

   record WorldgenSettings(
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
      static WorldgenSettings load(Path var0) {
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

      void save(Path configDir, Targets targets, WorldgenSettings opened) {
         try {
            if (targets.tectonic()) {
               Path path = configDir.resolve("tectonic.json");
               boolean modern = isTectonic3(readJson(path));
               saveChanges(path, opened.tectonicFields(modern), tectonicFields(modern));
            }
            if (targets.terralith()) {
               saveChanges(configDir.resolve("terralith.json"), opened.terralithFields(), terralithFields());
            }
            if (targets.lithostitched()) {
               saveChanges(configDir.resolve("lithostitched.json"), opened.lithostitchedFields(), lithostitchedFields());
            }
            if (targets.structurify()) {
               saveChanges(configDir.resolve("structurify.json"), opened.structurifyFields(), structurifyFields());
            }
            if (targets.ctov()) {
               saveChanges(configDir.resolve("ctov.json"), opened.ctovFields(), ctovFields());
            }
         } catch (IOException failure) {
            throw new IllegalStateException("保存世界生成配置失败", failure);
         }
      }

      private JsonObject tectonicFields(boolean modern) {
         JsonObject fields = new JsonObject();
         if (modern) {
            JsonObject general = getOrCreateObject(fields, "general");
            JsonObject terrain = getOrCreateObject(fields, "global_terrain");
            JsonObject continents = getOrCreateObject(fields, "continents");
            JsonObject oceans = getOrCreateObject(fields, "oceans");
            general.addProperty("mod_enabled", tectonicEnabled);
            general.addProperty("snow_start_offset", tectonicSnowStartOffset);
            getOrCreateObject(fields, "islands").addProperty("enabled", tectonicDesertDunes);
            // 两份快照使用同一开关映射，只有开关真正改变时才把预设高度写入文件。
            terrain.addProperty("max_y", tectonicIncreasedHeight ? 640 : 320);
            terrain.addProperty("vertical_scale", tectonicVerticalMultiplier);
            terrain.addProperty("lava_tunnels", tectonicLavaRivers);
            continents.addProperty("erosion_scale", tectonicErosionScale);
            continents.addProperty("underground_rivers", tectonicUndergroundRivers);
            oceans.addProperty("deep_ocean_depth", tectonicDeepOceanDepth);
            oceans.addProperty("ocean_depth", tectonicOceanDepth);
            oceans.addProperty("monument_offset", tectonicMonumentOffset ? -30 : 0);
         } else {
            JsonObject toggles = getOrCreateObject(fields, "feature_toggles");
            JsonObject scales = getOrCreateObject(fields, "terrain_scales");
            fields.addProperty("enabled", tectonicEnabled);
            toggles.addProperty("desert_dunes", tectonicDesertDunes);
            toggles.addProperty("increased_height", tectonicIncreasedHeight);
            toggles.addProperty("lava_rivers", tectonicLavaRivers);
            toggles.addProperty("monument_offset", tectonicMonumentOffset);
            toggles.addProperty("underground_rivers", tectonicUndergroundRivers);
            fields.addProperty("snow_start_offset", tectonicSnowStartOffset);
            scales.addProperty("deep_ocean_depth", tectonicDeepOceanDepth);
            scales.addProperty("erosion_scale", tectonicErosionScale);
            scales.addProperty("ocean_depth", tectonicOceanDepth);
            scales.addProperty("vertical_multiplier", tectonicVerticalMultiplier);
         }
         return fields;
      }

      private JsonObject terralithFields() {
         JsonObject fields = new JsonObject();
         JsonObject modules = getOrCreateObject(fields, "modules");
         modules.addProperty("custom_structures", terralithCustomStructures);
         modules.addProperty("skylands", terralithSkylands);
         modules.addProperty("terrain_slabs", terralithTerrainSlabs);
         modules.addProperty("vanilla_stone_gen", terralithVanillaStoneGen);
         return fields;
      }

      private JsonObject lithostitchedFields() {
         JsonObject fields = new JsonObject();
         fields.addProperty("breaks_seed_parity", lithostitchedBreaksSeedParity);
         fields.addProperty("log_debug_messages", lithostitchedLogDebugMessages);
         return fields;
      }

      private JsonObject structurifyFields() {
         JsonObject fields = new JsonObject();
         JsonObject general = getOrCreateObject(fields, "general");
         general.addProperty("disable_all_structures", structurifyDisableAllStructures);
         general.addProperty("prevent_structure_overlap", structurifyPreventStructureOverlap);
         general.addProperty("enable_global_spacing_and_separation_modifier", structurifyGlobalSpacingEnabled);
         general.addProperty("global_spacing_and_separation_modifier", structurifyGlobalSpacingModifier);
         return fields;
      }

      private JsonObject ctovFields() {
         JsonObject fields = new JsonObject();
         JsonObject structures = getOrCreateObject(fields, "structures");
         JsonObject weights = getOrCreateObject(fields, "weights");
         structures.addProperty("generatesmallVillage", ctovSmallVillage);
         structures.addProperty("generatemediumVillage", ctovMediumVillage);
         structures.addProperty("generatelargeVillage", ctovLargeVillage);
         structures.addProperty("generatePillagerOutpost", ctovPillagerOutpost);
         weights.addProperty("smallVillageWeight", ctovSmallVillageWeight);
         weights.addProperty("mediumVillageWeight", ctovMediumVillageWeight);
         weights.addProperty("largeVillageWeight", ctovLargeVillageWeight);
         weights.addProperty("OutpostWeight", ctovOutpostWeight);
         return fields;
      }
   }
}
