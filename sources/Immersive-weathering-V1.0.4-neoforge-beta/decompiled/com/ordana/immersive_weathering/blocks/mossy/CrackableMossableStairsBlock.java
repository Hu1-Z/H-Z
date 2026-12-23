package com.ordana.immersive_weathering.blocks.mossy;

import com.ordana.immersive_weathering.blocks.cracked.CrackSpreader;
import com.ordana.immersive_weathering.blocks.cracked.Crackable;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class CrackableMossableStairsBlock extends MossableStairsBlock implements CrackableMossable {
   private final Supplier<Item> brickItem;
   private final Crackable.CrackLevel crackLevel;

   public CrackableMossableStairsBlock(
      Mossable.MossLevel mossLevel, Crackable.CrackLevel crackLevel, Supplier<Item> brickItem, Supplier<Block> baseBlockState, Properties settings
   ) {
      super(mossLevel, baseBlockState, settings);
      this.crackLevel = crackLevel;
      this.brickItem = brickItem;
   }

   @Override
   public CrackSpreader getCrackSpreader() {
      return CrackSpreader.INSTANCE;
   }

   @Override
   public Item getRepairItem(BlockState state) {
      return this.brickItem.get();
   }

   @Override
   public Crackable.CrackLevel getCrackLevel() {
      return this.crackLevel;
   }
}
