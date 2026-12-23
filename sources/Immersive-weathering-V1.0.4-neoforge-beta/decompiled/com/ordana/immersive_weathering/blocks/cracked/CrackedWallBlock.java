package com.ordana.immersive_weathering.blocks.cracked;

import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class CrackedWallBlock extends WallBlock implements Crackable {
   private final Crackable.CrackLevel crackLevel;
   private final Supplier<Item> brickItem;

   public CrackedWallBlock(Crackable.CrackLevel crackLevel, Supplier<Item> brickItem, Properties settings) {
      super(settings);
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
