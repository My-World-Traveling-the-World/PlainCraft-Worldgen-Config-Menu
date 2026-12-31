package local.plaincraftworldgenmenu;

import net.fabricmc.loader.api.FabricLoader;

/** The pack runs local games even when the score service is unreachable. */
public final class MinigameNetwork {
    public static final boolean OFFLINE = !Boolean.getBoolean("plaincraft.minigames.onlineLeaderboards")
            && FabricLoader.getInstance().getModContainer("minigamesmod")
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("1.2.0"))
                    .orElse(false);

    private MinigameNetwork() {}
}
