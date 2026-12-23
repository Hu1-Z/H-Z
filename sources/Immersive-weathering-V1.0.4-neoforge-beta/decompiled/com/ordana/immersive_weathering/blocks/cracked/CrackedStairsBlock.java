package com.ordana.immersive_weathering.blocks.cracked;

import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.block.ModStairBlock;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class CrackedStairsBlock extends ModStairBlock implements Crackable {
   private final Crackable.CrackLevel crackLevel;
   private final Supplier<Item> brickItem;

   public CrackedStairsBlock(Crackable.CrackLevel crackLevel, Supplier<Block> baseBlock, Supplier<Item> brickItem, Properties settings) {
      super(baseBlock, settings);
      this.crackLevel = crackLevel;
      this.brickItem = brickItem;
   }

   @Override
   public CrackSpreader getCrackSpreader() {
      return CrackSpreader.INSTANCE;
   }

   public boolean isRandomlyTicking(BlockState state) {
      return this.isWeathering(state);
   }

   @Override
   public boolean isWeathering(BlockState state) {
      return false;
   }

   @Override
   public Crackable.CrackLevel getCrackLevel() {
      return this.crackLevel;
   }

   @Override
   public Item getRepairItem(BlockState state) {
      return this.brickItem.get();
   }
}
