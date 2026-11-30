package com.lucalaure.cjp.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import com.lucalaure.cjp.CobblemonJourneyProgression;
import com.lucalaure.cjp.common.advancements.DefeatTrainerTrigger;
import com.lucalaure.cjp.common.gym.GymDifficulty;
import com.lucalaure.cjp.common.regions.RegionRegistry;
import com.lucalaure.cjp.common.regions.WildTrainers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

/**
 * Radical Cobblemon Trainers fires its {@code rctmod:defeat_count} advancement trigger every time a player beats one
 * of its trainers. CJP hooks in there to fire its own {@link DefeatTrainerTrigger}, and for the trainers of CJP's
 * leagues (every trainer listed in a region's tiers) it stops RCT's trigger, so beating a CJP gym leader only ever
 * awards CJP's advancements, never RCT's.
 *
 * <p>Applied only when RCT is installed. RCT isn't a compile-time dependency, so the trainer is taken as an
 * {@link Entity} and its id read through RCT's public {@code TrainerMob.getTrainerId()}.
 */
@Pseudo
@Mixin(targets = "com.gitlab.srcmc.rctmod.advancements.criteria.DefeatCountTrigger", remap = false)
public abstract class RctDefeatCountTriggerMixin {
    @Unique
    private static Method cjp$getTrainerId;

    @Inject(method = "trigger", at = @At("HEAD"), cancellable = true, require = 0)
    private void cjp$onTrainerDefeated(ServerPlayer player, @Coerce Entity trainer, CallbackInfo ci) {
        String trainerId = cjp$trainerId(trainer);
        if (trainerId == null) return;
        GymDifficulty.onTrainerDefeated(player, trainerId);
        WildTrainers.recordWin(player, trainerId);
        DefeatTrainerTrigger.INSTANCE.trigger(player, trainerId);
        if (RegionRegistry.isLeagueTrainer(trainerId)) ci.cancel();
    }

    @Unique
    private static String cjp$trainerId(Entity trainer) {
        try {
            if (cjp$getTrainerId == null) cjp$getTrainerId = trainer.getClass().getMethod("getTrainerId");
            return (String) cjp$getTrainerId.invoke(trainer);
        } catch (ReflectiveOperationException | ClassCastException e) {
            CobblemonJourneyProgression.LOG.error("Couldn't read the id of a Radical Cobblemon Trainers trainer", e);
            return null;
        }
    }
}
