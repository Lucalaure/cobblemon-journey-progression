package com.lucalaure.cjp.mixin;

import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import com.lucalaure.cjp.common.badges.PokeBadgesCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** Lets {@link PokeBadgesCompat} swap badge advancement icons for PokeBadges items before the JSON is parsed. */
@Mixin(ServerAdvancementManager.class)
public abstract class ServerAdvancementManagerMixin {
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"))
    private void cjp$prepareBadges(Map<ResourceLocation, JsonElement> map, ResourceManager resourceManager,
                                   ProfilerFiller profiler, CallbackInfo ci) {
        PokeBadgesCompat.prepare(map);
    }
}
