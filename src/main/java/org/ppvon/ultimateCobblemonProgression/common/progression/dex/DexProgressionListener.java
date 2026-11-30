package org.ppvon.ultimateCobblemonProgression.common.progression.dex;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.pokemon.PokedexDataChangedEvent;
import kotlin.Unit;
import net.minecraft.server.level.ServerPlayer;
import org.ppvon.ultimateCobblemonProgression.common.advancements.CatchTierTrigger;
import org.ppvon.ultimateCobblemonProgression.common.regions.RegionProgressTracker;
import org.ppvon.ultimateCobblemonProgression.common.regions.RegionRegistry;

import static com.cobblemon.mod.common.util.PlayerExtensionsKt.getPlayer;

/** Region tiers can require Pokédex counts or catches, so a Pokédex change can unlock one. */
public final class DexProgressionListener {

    private DexProgressionListener() {}

    public static void register() {
        CobblemonEvents.POKEDEX_DATA_CHANGED_POST.subscribe(Priority.NORMAL, DexProgressionListener::onDexChanged);
    }

    private static Unit onDexChanged(PokedexDataChangedEvent event) {
        if (!RegionRegistry.isActive()) return Unit.INSTANCE;
        ServerPlayer player = getPlayer(event.getPlayerUUID());
        if (player != null) {
            RegionProgressTracker.refresh(player);
            CatchTierTrigger.INSTANCE.check(player);
        }
        return Unit.INSTANCE;
    }
}
