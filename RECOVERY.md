# RECOVERY —— plaincraft-worldgen-config-menu（世界生成配置菜单） 源码恢复记录

本工程由**客户端已部署 jar 反编译**恢复而来。原始源码已彻底丢失（工作区内不存在同名工程），
本目录是唯一可编译的源码形态。

## 1. 来源

| 项 | 值 |
| --- | --- |
| 部署 jar | `[世界生成配置]plaincraft-worldgen-config-menu-0.1.0-local.jar` |
| 完整路径 | `D:\minecraft\Plain Craft Launcher 2\.minecraft\versions\【云游四海】WAYFARING\mods\[世界生成配置]plaincraft-worldgen-config-menu-0.1.0-local.jar` |
| 字节数 | 17298 |
| SHA-256 | `b9fa1c1f0b89f80ea115faa811c4e29bee7e2ecc94d210f19822b32a89684feb` |
| mod id | 见 `src/main/resources/fabric.mod.json` |

> 硬约束：恢复过程**只读**客户端 mods 目录，未修改、未替换、未部署任何 jar。

## 2. 映射与工具链（为什么源码里是 class_XXXX）

部署 jar 是 **intermediary 命名**（`net/minecraft/class_525`、`method_XXXX`），
所以流水线刻意**不做 remap**：

- 反编译：`vineflower-1.10.1.jar`，`-e=<实例>/client-intermediary.jar` 作为库 classpath；
- 源码因此保留 `class_XXXX` / `method_XXXX` 中间名；
- 编译：`mappings "net.fabricmc:intermediary:1.21.1:v2"` —— 中间名在 intermediary 映射下就是合法标识符，
  **源码一处都不用改**。若改用 officialMojangMappings，反编译产物里上千处中间名要全部改写。

工具链版本（全部取自本机 gradle 缓存，离线）：

| 组件 | 版本 |
| --- | --- |
| fabric-loom | 1.16.3 |
| gradle wrapper | 9.4.1 |
| mappings | `net.fabricmc:intermediary:1.21.1:v2` |
| 反编译器 | vineflower 1.10.1 |
| JDK | 21 |

## 3. 验收

构建命令（离线、干净构建）：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
.\gradlew.bat clean build -x test --offline --console=plain
```

| 项 | 部署件 | 本工程产物 |
| --- | --- | --- |
| 文件 | [世界生成配置]plaincraft-worldgen-config-menu-0.1.0-local.jar | plaincraft-worldgen-config-menu-0.1.0-local.jar |
| 字节数 | 17298 | 19573 |
| class 数 | 4 | 4 |
| SHA-256 | `b9fa1c1f0b89f80ea115faa811c4e29bee7e2ecc94d210f19822b32a89684feb` | `17272c77977442a523d0d84b73e4f167e954b3df156d3231b152ec09078f86ef` |

4 个 class（`PlainCraftWorldgenConfigMenu` + 两个内部类 `$Targets` / `$WorldgenSettings` + `mixin/CreateWorldGameTabMixin`）
→ 反编译出 2 个 java 文件（vineflower 把内部类并进外层文件，class 数仍是 4:4）。

**编译依赖**：`compileOnly` 引入客户端 mods 里的
`[模组菜单] modmenu-11.0.4.jar`（`ModMenuApi` / `ConfigScreenFactory`）与
`cloth-config-15.0.140-fabric.jar`（`ConfigBuilder` / `AbstractConfigListEntry` 等）。只 compileOnly。

**手工修复 1 处**：`PlainCraftWorldgenConfigMenu.java:37`
反编译产物 `LinkedHashMap var1 = new LinkedHashMap();`（丢掉了局部变量泛型实参），
于是 `var1.put("tectonic", PlainCraftWorldgenConfigMenu::createConfigScreen)` 报：

```
error: incompatible types: Object is not a functional interface   (行 38~42，5 条)
```

判断：原始声明是 `Map<String, ConfigScreenFactory<?>>`（方法签名
`()Ljava/util/Map<Ljava/lang/String;Lcom/terraformersmc/modmenu/api/ConfigScreenFactory<*>;>`
可以从部署件常量池读到，但部署件没有 LocalVariableTypeTable，局部变量泛型无法从字节码恢复）。
改回 `Map<String, ConfigScreenFactory<?>> var1 = new LinkedHashMap<>();` 后 5 条错误全消。

## 4. 复现步骤

1. 从客户端 mods 目录**只读**取出部署 jar（路径见上表）。
2. 解包，`*.class` 与 `META-INF/` 之外的全部资源按字节原样拷进 `src/main/resources`。
3. 用 vineflower 反编译 class（库 classpath 用实例的 `client-intermediary.jar`）到 `src/main/java`。
4. 按本文件的 `build.gradle`（loom 1.16.3 + intermediary 映射）离线构建。
5. 与部署件做 class 数 / 字节数 / 关键资源 SHA-256 对账。

## 5. 踩过的坑

通用坑（11 个恢复工程共用）：

- **用 officialMojangMappings 会需要改上千处中间名**：反编译产物里是 `class_XXXX`，
  只有 intermediary 映射能直接编译。
- **loom 版本**：`1.7-SNAPSHOT` 在配置阶段报
  `Could not create an instance of type LoomGradleExtensionImpl`，必须 `1.16.3`。
- **wrapper 版本**：gradle `9.4.1` 本地缓存有发行版，配 loom 1.16.3 可通过配置阶段。
- **jar 路径含 `[ ]`**：PowerShell 的 `Test-Path` / `Get-Item` 会当成通配符，
  必须用 `-LiteralPath`，否则报 `jar not found` 截断路径。
- **资源不要做 expand**：`processResources` 里对 `fabric.mod.json` 做 `expand`
  会改写字节；这些 mod 的 json 里没有占位符，原样拷贝才能与部署件 SHA 对齐。
- 反编译输出的“多余强转”（`(Object)` / `(class_XXX)`）要**按方法名精确剥**，
  不能全局删——日志调用的 varargs 强转是必需的。