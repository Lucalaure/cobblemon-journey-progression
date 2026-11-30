package org.ppvon.ultimateCobblemonProgression.common.progression;

import net.minecraft.server.level.ServerPlayer;
import org.ppvon.ultimateCobblemonProgression.common.progression.dex.DexProgressionListener;
import org.ppvon.ultimateCobblemonProgression.common.regions.RegionProgressTracker;
import org.ppvon.ultimateCobblemonProgression.common.regions.RegionRegistry;

/** Keeps each player's region progress up to date as they earn advancements and fill their Pokédex. */
public final class ProgressionManager {
    private ProgressionManager() {}

    public static void register() {
        DexProgressionListener.register();
    }

    /** Called whenever one of the player's advancements is awarded or revoked. */
    public static void onAdvancementsChanged(ServerPlayer player) {
        if (RegionRegistry.isActive()) RegionProgressTracker.refresh(player);
    }
}
