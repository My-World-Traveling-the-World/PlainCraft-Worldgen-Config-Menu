package local.plaincraftworldgenmenu;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5369.class_5371;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

/** Let Minecraft own pack.png textures. Only generated pack fallbacks belong to this screen. */
final class PackIcons {
    private static final class_2960 UNKNOWN = class_2960.method_60656("textures/misc/unknown_pack.png");
    private static final Map<String, String> PROVIDERS = Map.of(
        "minecraft:udpresencefootsteps", "presencefootsteps",
        "clangor_external", "clangor",
        "fabric", "fabric-api",
        "generated/fragmentum_layer", "fragmentum",
        "moonlight:merged_pack", "moonlight",
        "$polymer-resources", "polymer-bundled"
    );
    private final Map<String, class_2960> fallbacks = new HashMap<>();

    class_2960 get(class_5371 pack) {
        class_2960 nativeIcon = pack.method_30286();
        if (!UNKNOWN.equals(nativeIcon)) return nativeIcon;
        String id = pack.method_48276();
        String provider = PROVIDERS.get(id);
        int colon = id.indexOf(':');
        if (provider == null && colon > 0) provider = id.substring(0, colon);
        if (provider == null || provider.equals("minecraft")) return UNKNOWN;
        return fallbacks.computeIfAbsent(provider, PackIcons::load);
    }

    private static class_2960 load(String provider) {
        return FabricLoader.getInstance().getModContainer(provider)
            .flatMap(mod -> mod.getMetadata().getIconPath(64).flatMap(mod::findPath))
            .map(path -> {
                try (InputStream input = Files.newInputStream(path)) {
                    class_1043 texture = new class_1043(class_1011.method_4309(input));
                    return class_310.method_1551().method_1531().method_4617("wayfaring_pack", texture);
                } catch (IOException | RuntimeException invalidImage) {
                    return UNKNOWN;
                }
            }).orElse(UNKNOWN);
    }

    void close() {
        for (class_2960 texture : fallbacks.values()) {
            if (!UNKNOWN.equals(texture)) class_310.method_1551().method_1531().method_4615(texture);
        }
        fallbacks.clear();
    }
}
