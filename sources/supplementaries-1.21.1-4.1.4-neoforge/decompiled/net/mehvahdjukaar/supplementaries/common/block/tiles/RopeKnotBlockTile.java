package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.Objects;
import net.mehvahdjukaar.moonlight.api.block.MimicBlockTile;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractRopeBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractRopeKnotBlock;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RopeKnotBlockTile extends MimicBlockTile {
   private static final VoxelShape DOWN_SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 6.0, 10.0);
   private VoxelShape cachedCollisionShape = null;
   private VoxelShape cachedShape = null;

   public RopeKnotBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.ROPE_KNOT_TILE.get(), pos, state);
      this.setHeldBlock(Blocks.AIR.defaultBlockState());
   }

   public VoxelShape getCollisionShape() {
      if (this.cachedCollisionShape == null) {
         this.recalculateShapes(this.getBlockState());
      }

      return Objects.requireNonNullElseGet(this.cachedCollisionShape, Shapes::block);
   }

   public VoxelShape getShape() {
      if (this.cachedShape == null) {
         this.recalculateShapes(this.getBlockState());
      }

      return Objects.requireNonNullElseGet(this.cachedShape, Shapes::block);
   }

   public void recalculateShapes(BlockState state) {
      try {
         if (state == null || !state.is(ModRegistry.ROPE_KNOT.get()) || this.level == null) {
            return;
         }

         BlockState mimic = this.getHeldBlock();
         if (mimic.isAir()) {
            mimic = Blocks.STONE.defaultBlockState();
         }

         boolean up = (Boolean)state.getValue(AbstractRopeKnotBlock.UP);
         boolean down = (Boolean)state.getValue(AbstractRopeKnotBlock.DOWN);
         VoxelShape r;
         if (down && !up) {
            r = DOWN_SHAPE;
         } else {
            BlockState rope = (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)ModRegistry.ROPE
                                 .get()
                                 .defaultBlockState()
                                 .setValue(AbstractRopeBlock.KNOT, false))
                              .setValue(AbstractRopeKnotBlock.UP, up))
                           .setValue(AbstractRopeKnotBlock.DOWN, down))
                        .setValue(AbstractRopeKnotBlock.NORTH, (Boolean)state.getValue(AbstractRopeKnotBlock.NORTH)))
                     .setValue(AbstractRopeKnotBlock.SOUTH, (Boolean)state.getValue(AbstractRopeKnotBlock.SOUTH)))
                  .setValue(AbstractRopeKnotBlock.EAST, (Boolean)state.getValue(AbstractRopeKnotBlock.EAST)))
               .setValue(AbstractRopeKnotBlock.WEST, (Boolean)state.getValue(AbstractRopeKnotBlock.WEST));
            r = rope.getShape(this.level, this.worldPosition);
         }

         VoxelShape c = mimic.getCollisionShape(this.level, this.worldPosition);
         VoxelShape s = mimic.getShape(this.level, this.worldPosition);
         c = Shapes.or(c, r);
         s = Shapes.or(s, r);
         this.cachedCollisionShape = c.optimize();
         this.cachedShape = s.optimize();
      } catch (Exception e) {
         Supplementaries.LOGGER.warn("Failed to calculate roped fence hitbox: {}", String.valueOf(e));
      }
   }

   public void setChanged() {
      if (this.level != null) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.requestModelReload();
         this.cachedCollisionShape = null;
         this.cachedShape = null;
         super.setChanged();
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.cachedCollisionShape = null;
      this.cachedShape = null;
      if (this.level != null && this.level.isClientSide) {
         this.requestModelReload();
      }
   }
}
