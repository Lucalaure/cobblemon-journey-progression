package com.lucalaure.cjp.common.tiers;

public interface SpeciesTierExt {
    /** Index into RegionRegistry.ordered(), or -1 if the species is in no region. */
    int cjp$getRegion();
    /** Tier within the species' region, or -1. */
    int cjp$getRegionTier();
    void cjp$setRegion(int region, int regionTier);
}
