package com.mrh0.createaddition.blocks.tesla_coil;

import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.shapes.CAShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile.ExistingModelFile;
import org.jetbrains.annotations.Nullable;

public class TeslaCoilBlock extends Block implements IBE<TeslaCoilBlockEntity>, IWrenchable {
   public static final VoxelShaper TESLA_COIL_SHAPE = CAShapes.shape(0.0, 0.0, 0.0, 16.0, 10.0, 16.0).add(1.0, 0.0, 1.0, 15.0, 12.0, 15.0).forDirectional();
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   public TeslaCoilBlock(Properties props) {
      super(props);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(POWERED, false));
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return TESLA_COIL_SHAPE.get(((Direction)state.getValue(FACING)).getOpposite());
   }

   public Class<TeslaCoilBlockEntity> getBlockEntityClass() {
      return TeslaCoilBlockEntity.class;
   }

   public BlockEntityType<? extends TeslaCoilBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends TeslaCoilBlockEntity>)CABlockEntities.TESLA_COIL.get();
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return CABlockEntities.TESLA_COIL.create(pos, state);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, POWERED});
   }

   public BlockState getStateForPlacement(BlockPlaceContext c) {
      return (BlockState)this.defaultBlockState().setValue(FACING, c.isSecondaryUseActive() ? c.getClickedFace() : c.getClickedFace().getOpposite());
   }

   public void setPowered(Level world, BlockPos pos, boolean powered) {
      world.setBlock(
         pos,
         (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, (Direction)world.getBlockState(pos).getValue(FACING))).setValue(POWERED, powered),
         3
      );
   }

   public boolean canConnectRedstone(BlockState state, BlockGetter world, BlockPos pos, @Nullable Direction side) {
      return true;
   }

   public static void makeBlockState(DataGenContext<Block, TeslaCoilBlock> ctx, RegistrateBlockstateProvider provider) {
      BlockModelProvider models = provider.models();
      ExistingModelFile modelFile = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", "block/tesla_coil/block"));
      ExistingModelFile modelFilePowered = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", "block/tesla_coil/powered"));
      VariantBlockStateBuilder builder = provider.getVariantBuilder((Block)ctx.get());
      builder.forAllStates(
         state -> {
            Direction direction = (Direction)state.getValue(FACING);
            boolean powered = (Boolean)state.getValue(POWERED);
            return ConfiguredModel.builder()
               .modelFile(powered ? modelFilePowered : modelFile)
               .rotationX(direction == Direction.UP ? 180 : (direction == Direction.DOWN ? 0 : 90))
               .rotationY(((int)direction.toYRot() + (direction.getAxis().isVertical() ? 180 : 0)) % 360)
               .build();
         }
      );
   }
}
