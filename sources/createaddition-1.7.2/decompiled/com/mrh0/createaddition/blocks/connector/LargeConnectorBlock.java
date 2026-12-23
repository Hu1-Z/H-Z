package com.mrh0.createaddition.blocks.connector;

import com.mrh0.createaddition.blocks.connector.base.AbstractConnectorBlock;
import com.mrh0.createaddition.blocks.connector.base.ConnectorMode;
import com.mrh0.createaddition.blocks.connector.base.ConnectorVariant;
import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.shapes.CAShapes;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile.ExistingModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder.PartBuilder;

public class LargeConnectorBlock extends AbstractConnectorBlock<LargeConnectorBlockEntity> {
   public static final VoxelShaper CONNECTOR_SHAPE = CAShapes.shape(5.0, 0.0, 5.0, 11.0, 7.0, 11.0).forDirectional();

   public LargeConnectorBlock(Properties properties) {
      super(properties);
   }

   public Class<LargeConnectorBlockEntity> getBlockEntityClass() {
      return LargeConnectorBlockEntity.class;
   }

   public BlockEntityType<? extends LargeConnectorBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends LargeConnectorBlockEntity>)CABlockEntities.LARGE_CONNECTOR.get();
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return CABlockEntities.LARGE_CONNECTOR.create(pos, state);
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return CONNECTOR_SHAPE.get(((Direction)state.getValue(FACING)).getOpposite());
   }

   public static void makeBlockState(DataGenContext<Block, LargeConnectorBlock> ctx, RegistrateBlockstateProvider provider) {
      BlockModelProvider models = provider.models();
      String basePath = "block/connector/";
      String basePathLarge = basePath + "large/";
      MultiPartBlockStateBuilder builder = provider.getMultipartBuilder((Block)ctx.get());
      ExistingModelFile noneModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePathLarge + "none"));
      ExistingModelFile pushModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePathLarge + "push"));
      ExistingModelFile pullModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePathLarge + "pull"));
      ExistingModelFile girderBaseModel = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePath + "girder_base"));

      for (Direction direction : Direction.values()) {
         int horizontalAngle = direction == Direction.UP ? 180 : (direction == Direction.DOWN ? 0 : 90);
         int verticalAngle = ((int)direction.toYRot() + (direction.getAxis().isVertical() ? 180 : 0)) % 360;
         ((PartBuilder)((PartBuilder)((PartBuilder)builder.part().modelFile(noneModel).rotationX(horizontalAngle).rotationY(verticalAngle).addModel())
                  .condition(FACING, new Direction[]{direction})
                  .condition(MODE, new ConnectorMode[]{ConnectorMode.None})
                  .end()
                  .part()
                  .modelFile(pushModel)
                  .rotationX(horizontalAngle)
                  .rotationY(verticalAngle)
                  .addModel())
               .condition(FACING, new Direction[]{direction})
               .condition(MODE, new ConnectorMode[]{ConnectorMode.Push})
               .end()
               .part()
               .modelFile(pullModel)
               .rotationX(horizontalAngle)
               .rotationY(verticalAngle)
               .addModel())
            .condition(FACING, new Direction[]{direction})
            .condition(MODE, new ConnectorMode[]{ConnectorMode.Pull})
            .end();
         ((PartBuilder)builder.part().modelFile(girderBaseModel).rotationX(horizontalAngle).rotationY(verticalAngle).addModel())
            .condition(FACING, new Direction[]{direction})
            .condition(VARIANT, new ConnectorVariant[]{ConnectorVariant.Girder})
            .end();
      }
   }
}
