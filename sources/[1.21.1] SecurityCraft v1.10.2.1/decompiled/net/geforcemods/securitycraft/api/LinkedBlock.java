package net.geforcemods.securitycraft.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class LinkedBlock {
   private String blockName;
   private BlockPos blockPos = null;

   public LinkedBlock(String name, BlockPos pos) {
      this.blockName = name;
      this.blockPos = pos;
   }

   public LinkedBlock(LinkableBlockEntity blockEntity) {
      this.blockName = blockEntity.getBlockState().getBlock().getDescriptionId();
      this.blockPos = blockEntity.getBlockPos();
   }

   public boolean validate(Level level) {
      return level != null && !level.isEmptyBlock(this.blockPos) && level.getBlockState(this.blockPos).getBlock().getDescriptionId().equals(this.blockName);
   }

   public LinkableBlockEntity asBlockEntity(Level level) {
      return !this.validate(level) ? null : (LinkableBlockEntity)level.getBlockEntity(this.blockPos);
   }

   public void setBlockName(String blockName) {
      this.blockName = blockName;
   }

   public String getBlockName() {
      return this.blockName;
   }

   public void setPos(BlockPos pos) {
      this.blockPos = pos;
   }

   public BlockPos getPos() {
      return this.blockPos;
   }

   public int getX() {
      return this.blockPos.getX();
   }

   public int getY() {
      return this.blockPos.getY();
   }

   public int getZ() {
      return this.blockPos.getZ();
   }

   @Override
   public boolean equals(Object o) {
      return this.blockPos != null && o instanceof LinkedBlock block && this.blockPos.equals(block.getPos());
   }

   @Override
   public int hashCode() {
      return this.blockPos == null ? 0 : this.blockPos.hashCode();
   }

   @Override
   public String toString() {
      return this.blockName + " | " + this.blockPos.getX() + " " + this.blockPos.getY() + " " + this.blockPos.getZ();
   }
}
