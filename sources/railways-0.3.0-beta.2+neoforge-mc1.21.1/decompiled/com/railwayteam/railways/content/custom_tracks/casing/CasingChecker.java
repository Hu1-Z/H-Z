package com.railwayteam.railways.content.custom_tracks.casing;

import com.railwayteam.railways.registry.CRTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;

public class CasingChecker {
   public static boolean isValid(Block block) {
      return (block instanceof SlabBlock || CRTags.AllBlockTags.TRACK_CASING_WHITELIST.matches(block))
         && !CRTags.AllBlockTags.TRACK_CASING_BLACKLIST.matches(block);
   }
}
