package com.concorddeco.block;

import com.concorddeco.block.entity.WirePostBlockEntity;
import com.concorddeco.init.ModBlockEntities;
import com.concorddeco.wire.Wire;
import com.concorddeco.wire.WireLink;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WirePostBlock extends Block implements EntityBlock {
   private final VoxelShape shape;

   public WirePostBlock(Properties properties, double width) {
      super(properties);
      double from = 8.0 - width / 2.0;
      this.shape = Block.box(from, 0.0, from, 16.0 - from, 16.0, 16.0 - from);
   }

   public Vec3 axis(BlockState state, float tie) {
      return new Vec3(0.5, Wire.height(tie), 0.5);
   }

   public float tieAt(BlockState state, Vec3 local) {
      return Wire.tie(Wire.tieHeight(local.y), 0);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.shape;
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return true;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new WirePostBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return type == ModBlockEntities.WIRE_POST.get() ? WirePostBlockEntity::tick : null;
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof WirePostBlockEntity post && !post.links().isEmpty()) {
         for (WireLink link : List.copyOf(post.links())) {
            Wire.cut(level, pos, link);
         }

         level.playSound(null, pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }
}
