package com.lucalaure.cjp.common.progression;

import net.minecraft.server.level.ServerPlayer;
import com.lucalaure.cjp.common.progression.dex.DexProgressionListener;
import com.lucalaure.cjp.common.regions.RegionProgressTracker;
import com.lucalaure.cjp.common.regions.RegionRegistry;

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
