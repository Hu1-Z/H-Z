package net.geforcemods.securitycraft.api;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import java.util.ArrayList;
import java.util.List;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class LinkableBlockEntity extends CustomizableBlockEntity implements ITickingBlockEntity {
   private ListTag nbtTagStorage = null;

   protected LinkableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (this.hasLevel() && this.nbtTagStorage != null) {
         this.readLinkedBlocks(this.nbtTagStorage);
         level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.nbtTagStorage = null;
      }
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      if (tag.contains("linkedBlocks")) {
         ListTag savedLinkedBlocks = tag.getList("linkedBlocks", 10);
         if (!this.hasLevel()) {
            this.nbtTagStorage = savedLinkedBlocks;
         } else {
            this.readLinkedBlocks(savedLinkedBlocks);
         }
      }
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      this.saveLinkedBlocks(tag);
   }

   @Override
   public <T> void onOptionChanged(Option<T> option) {
      this.propagate(new ILinkedAction.OptionChanged<>(option), this);
      super.onOptionChanged(option);
   }

   private void readLinkedBlocks(ListTag list) {
      ImmutableList<LinkedBlock> linkedBlocks = this.getLinkedBlocks();

      for (int i = 0; i < list.size(); i++) {
         String name = list.getCompound(i).getString("blockName");
         int x = list.getCompound(i).getInt("blockX");
         int y = list.getCompound(i).getInt("blockY");
         int z = list.getCompound(i).getInt("blockZ");
         LinkedBlock block = new LinkedBlock(name, new BlockPos(x, y, z));
         if (this.hasLevel() && this.level.isLoaded(block.getPos()) && block.validate(this.level) && !linkedBlocks.contains(block)) {
            link(this, block.asBlockEntity(this.level));
         }
      }
   }

   public static void link(LinkableBlockEntity blockEntity1, LinkableBlockEntity blockEntity2) {
      if (!isLinkedWith(blockEntity1, blockEntity2)) {
         LinkedBlock block1 = new LinkedBlock(blockEntity1);
         LinkedBlock block2 = new LinkedBlock(blockEntity2);
         if (!blockEntity1.getLinkedBlocks().contains(block2)) {
            blockEntity1.addLinkedBlock(block2);
            blockEntity1.setChanged();
         }

         if (!blockEntity2.getLinkedBlocks().contains(block1)) {
            blockEntity2.addLinkedBlock(block1);
            blockEntity2.setChanged();
         }
      }
   }

   public static void unlink(LinkableBlockEntity blockEntity1, LinkableBlockEntity blockEntity2) {
      if (blockEntity1 != null && blockEntity2 != null) {
         LinkedBlock block = new LinkedBlock(blockEntity2);
         if (blockEntity1.getLinkedBlocks().contains(block)) {
            blockEntity1.removeLinkedBlock(block);
            blockEntity1.setChanged();
         }
      }
   }

   public static void unlinkFromAllLinked(LinkableBlockEntity blockEntity) {
      if (blockEntity != null) {
         Level level = blockEntity.level;
         UnmodifiableIterator var2 = blockEntity.getLinkedBlocks().iterator();

         while (var2.hasNext()) {
            LinkedBlock block = (LinkedBlock)var2.next();
            if (level.isLoaded(block.getPos())) {
               unlink(block.asBlockEntity(level), blockEntity);
            }
         }

         blockEntity.setChanged();
      }
   }

   public static boolean isLinkedWith(LinkableBlockEntity blockEntity1, LinkableBlockEntity blockEntity2) {
      return blockEntity1.getLinkedBlocks().contains(new LinkedBlock(blockEntity2)) && blockEntity2.getLinkedBlocks().contains(new LinkedBlock(blockEntity1));
   }

   public void propagate(ILinkedAction action, LinkableBlockEntity excludedBE) {
      ArrayList<LinkableBlockEntity> list = new ArrayList<>();
      list.add(excludedBE);
      this.propagate(action, list);
   }

   public void propagate(ILinkedAction action, List<LinkableBlockEntity> excludedBEs) {
      List<LinkedBlock> blocksToRemove = new ArrayList<>();
      UnmodifiableIterator var4 = this.getLinkedBlocks().iterator();

      while (var4.hasNext()) {
         LinkedBlock block = (LinkedBlock)var4.next();
         if (this.level.isLoaded(block.getPos()) && !excludedBEs.contains(block.asBlockEntity(this.level))) {
            if (block.validate(this.level)) {
               BlockState state = this.level.getBlockState(block.getPos());
               block.asBlockEntity(this.level).onLinkedBlockAction(action, excludedBEs);
               this.level.sendBlockUpdated(block.getPos(), state, state, 3);
            } else {
               blocksToRemove.add(block);
            }
         }
      }

      for (LinkedBlock blockToRemove : blocksToRemove) {
         this.removeLinkedBlock(blockToRemove);
      }
   }

   protected abstract ImmutableList<LinkedBlock> getLinkedBlocks();

   protected abstract void addLinkedBlock(LinkedBlock var1);

   protected abstract void removeLinkedBlock(LinkedBlock var1);

   protected void onLinkedBlockAction(ILinkedAction action, List<LinkableBlockEntity> excludedBEs) {
   }

   protected void saveLinkedBlocks(CompoundTag tag) {
      List<LinkedBlock> linkedBlocks = this.getLinkedBlocks();
      if (!linkedBlocks.isEmpty()) {
         ListTag tagList = new ListTag();

         for (LinkedBlock block : linkedBlocks) {
            CompoundTag toAppend = new CompoundTag();
            if (block != null) {
               toAppend.putString("blockName", block.getBlockName());
               toAppend.putInt("blockX", block.getX());
               toAppend.putInt("blockY", block.getY());
               toAppend.putInt("blockZ", block.getZ());
            }

            tagList.add(toAppend);
         }

         tag.put("linkedBlocks", tagList);
      }
   }
}
