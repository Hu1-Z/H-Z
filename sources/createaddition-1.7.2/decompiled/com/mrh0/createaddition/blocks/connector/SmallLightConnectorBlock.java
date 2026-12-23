package com.mrh0.createaddition.blocks.connector;

import com.mrh0.createaddition.blocks.connector.base.AbstractConnectorBlock;
import com.mrh0.createaddition.blocks.connector.base.ConnectorMode;
import com.mrh0.createaddition.blocks.connector.base.ConnectorVariant;
import com.mrh0.createaddition.energy.NodeRotation;
import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.shapes.CAShapes;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile.ExistingModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder.PartBuilder;

public class SmallLightConnectorBlock extends AbstractConnectorBlock<SmallLightConnectorBlockEntity> {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final VoxelShaper CONNECTOR_SHAPE = CAShapes.shape(6.0, 0.0, 6.0, 10.0, 5.0, 10.0).add(5.0, 4.0, 5.0, 11.0, 10.0, 11.0).forDirectional();

   public SmallLightConnectorBlock(Properties properties) {
      super(properties);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext c) {
      return (BlockState)super.getStateForPlacement(c).setValue(POWERED, false);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, MODE, NodeRotation.ROTATION, VARIANT, POWERED});
   }

   public Class<SmallLightConnectorBlockEntity> getBlockEntityClass() {
      return SmallLightConnectorBlockEntity.class;
   }

   public BlockEntityType<? extends SmallLightConnectorBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends SmallLightConnectorBlockEntity>)CABlockEntities.SMALL_LIGHT_CONNECTOR.get();
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return CABlockEntities.SMALL_LIGHT_CONNECTOR.create(pos, state);
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return CONNECTOR_SHAPE.get(((Direction)state.getValue(FACING)).getOpposite());
   }

   public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   public static void makeBlockState(DataGenContext<Block, SmallLightConnectorBlock> ctx, RegistrateBlockstateProvider provider) {
      BlockModelProvider models = provider.models();
      String basePath = "block/connector/";
      String basePathSmall = basePath + "small_light/";
      MultiPartBlockStateBuilder builder = provider.getMultipartBuilder((Block)ctx.get());
      ExistingModelFile noneModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePathSmall + "none"));
      ExistingModelFile pushModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePathSmall + "push"));
      ExistingModelFile pullModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePathSmall + "pull"));
      ExistingModelFile noneOffModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePathSmall + "none_off"));
      ExistingModelFile pushOffModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePathSmall + "push_off"));
      ExistingModelFile pullOffModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePathSmall + "pull_off"));
      ExistingModelFile girderBaseModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePath + "girder_base"));

      for (Direction direction : Direction.values()) {
         int horizontalAngle = direction == Direction.UP ? 180 : (direction == Direction.DOWN ? 0 : 90);
         int verticalAngle = ((int)direction.toYRot() + (direction.getAxis().isVertical() ? 180 : 0)) % 360;
         ((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)builder.part()
                              .modelFile(noneModel)
                              .rotationX(horizontalAngle)
                              .rotationY(verticalAngle)
                              .addModel())
                           .condition(FACING, new Direction[]{direction})
                           .condition(MODE, new ConnectorMode[]{ConnectorMode.None})
                           .condition(POWERED, new Boolean[]{Boolean.TRUE})
                           .end()
                           .part()
                           .modelFile(pushModel)
                           .rotationX(horizontalAngle)
                           .rotationY(verticalAngle)
                           .addModel())
                        .condition(FACING, new Direction[]{direction})
                        .condition(MODE, new ConnectorMode[]{ConnectorMode.Push})
                        .condition(POWERED, new Boolean[]{Boolean.TRUE})
                        .end()
                        .part()
                        .modelFile(pullModel)
                        .rotationX(horizontalAngle)
                        .rotationY(verticalAngle)
                        .addModel())
                     .condition(FACING, new Direction[]{direction})
                     .condition(MODE, new ConnectorMode[]{ConnectorMode.Pull})
                     .condition(POWERED, new Boolean[]{Boolean.TRUE})
                     .end()
                     .part()
                     .modelFile(noneOffModel)
                     .rotationX(horizontalAngle)
                     .rotationY(verticalAngle)
                     .addModel())
                  .condition(FACING, new Direction[]{direction})
                  .condition(MODE, new ConnectorMode[]{ConnectorMode.None})
                  .condition(POWERED, new Boolean[]{Boolean.FALSE})
                  .end()
                  .part()
                  .modelFile(pullOffModel)
                  .rotationX(horizontalAngle)
                  .rotationY(verticalAngle)
                  .addModel())
               .condition(FACING, new Direction[]{direction})
               .condition(MODE, new ConnectorMode[]{ConnectorMode.Pull})
               .condition(POWERED, new Boolean[]{Boolean.FALSE})
               .end()
               .part()
               .modelFile(pushOffModel)
               .rotationX(horizontalAngle)
               .rotationY(verticalAngle)
               .addModel())
            .condition(FACING, new Direction[]{direction})
            .condition(MODE, new ConnectorMode[]{ConnectorMode.Push})
            .condition(POWERED, new Boolean[]{Boolean.FALSE})
            .end();
         ((PartBuilder)builder.part().modelFile(girderBaseModel).rotationX(horizontalAngle).rotationY(verticalAngle).addModel())
            .condition(FACING, new Direction[]{direction})
            .condition(VARIANT, new ConnectorVariant[]{ConnectorVariant.Girder})
            .end();
      }
   }
}
