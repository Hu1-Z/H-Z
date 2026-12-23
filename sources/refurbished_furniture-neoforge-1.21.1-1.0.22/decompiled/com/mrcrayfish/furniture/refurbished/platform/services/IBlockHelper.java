package com.mrcrayfish.furniture.refurbished.platform.services;

import com.mrcrayfish.furniture.refurbished.block.TrampolineBlock;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public interface IBlockHelper {
   TrampolineBlock createTrampolineBlock(DyeColor var1, Properties var2);

   DamageSource ceilingFanDamageSource(Level var1);
}
