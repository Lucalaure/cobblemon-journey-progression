package org.ppvon.ultimateCobblemonProgression;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.commands.Commands;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.ppvon.ultimateCobblemonProgression.common.component.TrainerLevelComponents;

import org.ppvon.ultimateCobblemonProgression.common.progression.ProgressionManager;
import org.ppvon.ultimateCobblemonProgression.config.ConfigLoader;
import org.ppvon.ultimateCobblemonProgression.common.influence.TrainerLevelInfluence;
import org.ppvon.ultimateCobblemonProgression.common.influence.TrainerLevelInfluenceRegistrar;
import org.ppvon.ultimateCobblemonProgression.common.regions.RegionCommands;
import org.ppvon.ultimateCobblemonProgression.common.regions.RegionDataLoader;
import org.ppvon.ultimateCobblemonProgression.common.regions.RegionProgressTracker;
import org.ppvon.ultimateCobblemonProgression.common.regions.RegionRegistry;
import org.ppvon.ultimateCobblemonProgression.common.regions.RegionSpecies;
import org.ppvon.ultimateCobblemonProgression.common.regions.TierCatches;
import org.ppvon.ultimateCobblemonProgression.common.advancements.DefeatTrainerTrigger;
import org.ppvon.ultimateCobblemonProgression.common.gym.GymBlocks;
import org.ppvon.ultimateCobblemonProgression.common.gym.GymTeamLimit;
import org.ppvon.ultimateCobblemonProgression.common.gym.VillageGyms;
import org.ppvon.ultimateCobblemonProgression.common.card.TrainerCard;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UltimateCobblemonProgression implements ModInitializer {
    public static final String MOD_ID = "ultimate-cobblemon-progression";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {

        ConfigLoader.init();
        GymBlocks.register();
        VillageGyms.register();
        GymTeamLimit.register();
        org.ppvon.ultimateCobblemonProgression.common.gym.GymLegality.register();
        org.ppvon.ultimateCobblemonProgression.common.gym.GymRematch.register();
        org.ppvon.ultimateCobblemonProgression.common.gym.GymChoice.register();
        TrainerCard.register();
        DefeatTrainerTrigger.register();
        org.ppvon.ultimateCobblemonProgression.common.advancements.CatchTierTrigger.register();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.player;
            TrainerLevelComponents.KEY.sync(player);
            RegionProgressTracker.refreshSilently(player);
            // Tiers caught before the catch advancements existed, or while the server was off.
            org.ppvon.ultimateCobblemonProgression.common.advancements.CatchTierTrigger.INSTANCE.check(player);
            if (RegionRegistry.isActive()) RegionCommands.promptStartChoice(player);
            TrainerCard.onJoin(player);
            org.ppvon.ultimateCobblemonProgression.common.badges.PokeBadgesCompat.onJoin(player);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> RegionProgressTracker.forget(handler.player));

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            TrainerLevelComponents.KEY.sync(newPlayer);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> {
            dispatcher.register(Commands.literal("trainerlevel")
                    .then(RegionCommands.regionNode())
                    .then(TrainerCard.commandNode())
                    .then(org.ppvon.ultimateCobblemonProgression.common.gym.GymDifficulty.commandNode())
                    .then(Commands.literal("get")
                            .executes(ctx -> {
                                ServerPlayer p = ctx.getSource().getPlayerOrException();
                                if (!RegionRegistry.isActive()) {
                                    ctx.getSource().sendFailure(Component.literal(RegionCommands.NO_LEAGUES));
                                    return 0;
                                }
                                ctx.getSource().sendSuccess(() -> RegionCommands.describe(p), false);
                                return 1;
                            })
                    )
            );
        });
        LOG.info("Trainer level commands registered");
        TrainerLevelInfluenceRegistrar.registerOnce();
        TrainerLevelInfluence.registerSpawnGuard();
        LOG.info("Trainer level influence registered");
        RegionDataLoader.register();
        registerKantoLeague();
        registerLegendaryMonumentsFix();
        warnIfRctUntested();

        // Cobblemon sets its own starter handler when it loads; CJP's takes over from it before anyone can join.
        ServerLifecycleEvents.SERVER_STARTING.register(server ->
                org.ppvon.ultimateCobblemonProgression.common.starter.RegionStarterHandler.install());

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            RegionSpecies.applyFromRegistry();
            TierCatches.invalidate();
            warnIfNoLeagues();
        });

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, rm, success) -> {
            if (!success) return;
            RegionSpecies.applyFromRegistry();
            TierCatches.invalidate();
            org.ppvon.ultimateCobblemonProgression.common.gym.RctBridge.clearCache();
            RegionProgressTracker.refreshAllSilently(server);
            warnIfNoLeagues();
        });

        ProgressionManager.register();
        LOG.info("Done Loading");
    }

    /** CJP only runs leagues: without region data (the built-in leagues datapack turned off) it does nothing. */
    private static void warnIfNoLeagues() {
        if (!RegionRegistry.isActive()) {
            LOG.warn("No region data is loaded, so CJP does nothing in this world. Turn on the built-in "
                    + "\"CJP Kanto, Sinnoh & Galar Leagues\" datapack (ultimate-cobblemon-progression:kanto_league), "
                    + "or add your own regions.");
        }
    }

    /**
     * The built-in leagues: every region's species tiers, plus the gym leaders, Elite Four and Champion of Kanto and
     * Sinnoh for Radical Cobblemon Trainers. It's on by default and can be turned off like any datapack, for worlds that
     * bring their own regions. Its id stays "kanto_league" so existing worlds and /datapack commands keep working.
     */
    private static void registerKantoLeague() {
        FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(mod -> ResourceManagerHelper.registerBuiltinResourcePack(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "kanto_league"), mod,
                Component.literal("CJP Kanto, Sinnoh & Galar Leagues"), ResourcePackActivationType.DEFAULT_ENABLED));
    }

    /**
     * Legendary Monuments' Archie, Maxie, Mustard and Zinnia victory scripts treat every NPC you beat as a Cobblemon
     * NPC. Radical Cobblemon Trainers' trainers aren't, so beating one (a gym leader included) crashed the server.
     * This pack replaces those four scripts with copies that skip other trainers. Only added with both mods installed.
     */
    /** The Radical Cobblemon Trainers versions CJP's RCT hooks were built and tested against (0.19.x). */
    static final String RCT_TESTED = ">=0.19.0-alpha <0.20.0-alpha";

    /**
     * CJP's hooks into Radical Cobblemon Trainers are optional mixins, so a new RCT version doesn't crash the game when
     * one no longer fits: it just stops applying. Say so in the log, where a server owner will look first.
     */
    private static void warnIfRctUntested() {
        FabricLoader.getInstance().getModContainer("rctmod").ifPresent(rct -> {
            var version = rct.getMetadata().getVersion();
            try {
                if (!net.fabricmc.loader.api.metadata.version.VersionPredicate.parse(RCT_TESTED).test(version)) {
                    LOG.warn("Radical Cobblemon Trainers {} hasn't been tested with this CJP version (tested with 0.19.x). "
                            + "Gyms, level caps and rematches may not work as described.", version.getFriendlyString());
                }
            } catch (net.fabricmc.loader.api.VersionParsingException e) {
                LOG.debug("Couldn't check the RCT version: {}", e.getMessage());
            }
        });
    }

    private static void registerLegendaryMonumentsFix() {
        FabricLoader loader = FabricLoader.getInstance();
        if (!loader.isModLoaded("rctmod") || !loader.isModLoaded("legendarymonuments")) return;
        loader.getModContainer(MOD_ID).ifPresent(mod -> ResourceManagerHelper.registerBuiltinResourcePack(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "legendary_monuments_fix"), mod,
                Component.literal("CJP Legendary Monuments Fix"), ResourcePackActivationType.ALWAYS_ENABLED));
        LOG.info("Legendary Monuments is installed; added the fix for its victory scripts and RCT trainers");
    }
}