package com.lucalaure.cjp.mixin;

import com.cobblemon.mod.common.pokemon.Species;
import com.lucalaure.cjp.common.tiers.SpeciesTierExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;


@Mixin(Species.class)
public class SpeciesTierMixin implements SpeciesTierExt {
    @Unique private int cjp$region = -1;
    @Unique private int cjp$regionTier = -1;

    @Override
    public int cjp$getRegion() {
        return cjp$region;
    }

    @Override
    public int cjp$getRegionTier() {
        return cjp$regionTier;
    }

    @Override
    public void cjp$setRegion(int region, int regionTier) {
        this.cjp$region = region;
        this.cjp$regionTier = regionTier;
    }
}
