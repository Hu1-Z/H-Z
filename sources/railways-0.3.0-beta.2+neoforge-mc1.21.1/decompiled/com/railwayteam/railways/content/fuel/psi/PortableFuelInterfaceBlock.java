package com.railwayteam.railways.content.fuel.psi;

import com.railwayteam.railways.mixin.AccessorPortableStorageInterfaceBlockEntity;
import com.railwayteam.railways.registry.neoforge.CRBlockEntitiesImpl;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlockEntity;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.WrenchableDirectionalBlock;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class PortableFuelInterfaceBlock extends WrenchableDirectionalBlock implements IBE<PortableFuelInterfaceBlockEntity> {
   public PortableFuelInterfaceBlock(Properties properties) {
      super(properties);
   }

   public void neighborChanged(BlockState state, Level world, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      this.withBlockEntityDo(world, pos, PortableStorageInterfaceBlockEntity::neighbourChanged);
   }

   public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, LivingEntity pPlacer, ItemStack pStack) {
      super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
      AdvancementBehaviour.setPlacedBy(pLevel, pPos, pPlacer);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction direction = context.getNearestLookingDirection();
      if (context.getPlayer() != null && context.getPlayer().isSteppingCarefully()) {
         direction = direction.getOpposite();
      }

      return (BlockState)this.defaultBlockState().setValue(FACING, direction.getOpposite());
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return AllShapes.PORTABLE_STORAGE_INTERFACE.get((Direction)state.getValue(FACING));
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level worldIn, BlockPos pos) {
      return this.getBlockEntityOptional(worldIn, pos).map(be -> ((AccessorPortableStorageInterfaceBlockEntity)be).railways$isConnected() ? 15 : 0).orElse(0);
   }

   public Class<PortableFuelInterfaceBlockEntity> getBlockEntityClass() {
      return PortableFuelInterfaceBlockEntity.class;
   }

   public BlockEntityType<? extends PortableFuelInterfaceBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends PortableFuelInterfaceBlockEntity>)CRBlockEntitiesImpl.PORTABLE_FUEL_INTERFACE.get();
   }
}
