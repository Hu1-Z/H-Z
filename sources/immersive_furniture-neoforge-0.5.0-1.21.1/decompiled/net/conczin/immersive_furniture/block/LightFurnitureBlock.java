package net.conczin.immersive_furniture.block;

import net.conczin.immersive_furniture.block.entity.FurnitureOffsetBlockEntity;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.FurnitureDataManager;
import net.conczin.immersive_furniture.data.FurnitureRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;

public class LightFurnitureBlock extends BaseFurnitureBlock implements EntityBlock {
   public static final int IDENTIFIER_OFFSET = 65536;
   public static final int IDENTIFIER_COUNT = 32;
   public static final IntegerProperty IDENTIFIER = IntegerProperty.create("identifier", 0, 31);
   public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 5);

   public LightFurnitureBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(IDENTIFIER, 0))
                        .setValue(LIGHT, 0))
                     .setValue(WATERLOGGED, false))
                  .setValue(FACING, Direction.NORTH))
               .setValue(ACTIVE, false))
            .setValue(POWERED, false)
      );
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos blockPos = context.getClickedPos();
      Level levelAccessor = context.getLevel();
      boolean waterlogged = levelAccessor.getFluidState(blockPos).getType() == Fluids.WATER;
      return (BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, waterlogged))
         .setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{IDENTIFIER, LIGHT, WATERLOGGED, FACING, ACTIVE, POWERED});
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new FurnitureOffsetBlockEntity(pos, state);
   }

   @Override
   public FurnitureData getData(BlockState state, BlockGetter level, BlockPos pos) {
      int identifier = (Integer)state.getValue(IDENTIFIER) + 65536;
      String hash = FurnitureRegistry.resolve(identifier);
      return hash != null ? FurnitureDataManager.getData(hash) : null;
   }

   @Override
   public BlockState toggleLight(FurnitureData data, BlockState state, Level level, BlockPos pos) {
      return (BlockState)state.setValue(LIGHT, data.toggleLight && state.getValue(ACTIVE) ? 0 : (int)Math.ceil(data.lightLevel / 3.0F));
   }
}
