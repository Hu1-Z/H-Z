package com.mrh0.createaddition.datagen.Models;

import com.mrh0.createaddition.blocks.electric_motor.ElectricMotorBlock;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ModelFile.ExistingModelFile;
import net.neoforged.neoforge.common.util.TransformationHelper.TransformOrigin;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class BlockGenHelper {
   public static NonNullBiConsumer<DataGenContext<Block, ElectricMotorBlock>, RegistrateBlockstateProvider> directionalBlockState(
      ResourceLocation resourceLocation
   ) {
      return (ctx, prov) -> directionalModel(resourceLocation, ctx, prov);
   }

   public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> directionalBlockState() {
      return (ctx, prov) -> directionalModel(
         ResourceLocation.fromNamespaceAndPath("createaddition", "block/" + getBlockName((Block)ctx.get()) + "/block"), ctx, prov
      );
   }

   public static NonNullBiConsumer<DataGenContext<Block, ElectricMotorBlock>, RegistrateBlockstateProvider> horizontalBlockState(
      ResourceLocation resourceLocation
   ) {
      return (ctx, prov) -> horizontalModel(resourceLocation, ctx, prov, 0);
   }

   public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> horizontalBlockState() {
      return (ctx, prov) -> horizontalModel(
         ResourceLocation.fromNamespaceAndPath("createaddition", "block/" + getBlockName((Block)ctx.get()) + "/block"), ctx, prov, 90
      );
   }

   public static <T extends Block> void directionalModel(ResourceLocation resourceLocation, DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov) {
      BlockModelProvider models = prov.models();
      ExistingModelFile blockModel = models.getExistingFile(resourceLocation);
      prov.getVariantBuilder((Block)ctx.get())
         .forAllStatesExcept(
            state -> {
               Direction dir = (Direction)state.getValue(BlockStateProperties.FACING);
               return ConfiguredModel.builder()
                  .modelFile(blockModel)
                  .rotationX(dir == Direction.DOWN ? 270 : (dir.getAxis().isHorizontal() ? 0 : 90))
                  .rotationY(dir.getAxis().isVertical() ? 90 : ((int)dir.toYRot() + 360) % 360)
                  .build();
            },
            new Property[]{BlockStateProperties.WATERLOGGED, BlockStateProperties.POWERED}
         );
   }

   public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> rollableDirectionalBlockState(
      Function<BlockState, Direction> top
   ) {
      return (ctx, prov) -> rollableDirectionalModel(
         ResourceLocation.fromNamespaceAndPath("createaddition", "block/" + getBlockName((Block)ctx.get()) + "/block"), top, ctx, prov
      );
   }

   public static <T extends Block> void rollableDirectionalModel(
      ResourceLocation resourceLocation, Function<BlockState, Direction> topGetter, DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov
   ) {
      BlockModelProvider models = prov.models();
      ExistingModelFile blockModel = models.getExistingFile(resourceLocation);
      ModelFile rolledModel = ((BlockModelBuilder)models.withExistingParent(resourceLocation.getPath() + "_rolled", resourceLocation))
         .rootTransforms()
         .rotation(0.0F, 0.0F, 90.0F, true)
         .origin(TransformOrigin.CENTER)
         .end();
      prov.getVariantBuilder((Block)ctx.get())
         .forAllStatesExcept(
            state -> {
               Direction facing = (Direction)state.getValue(BlockStateProperties.FACING);
               Direction top = topGetter.apply(state);

               for (int roll = 0; roll <= 90; roll += 90) {
                  for (int x = 0; x < 360; x += 90) {
                     for (int y = 0; y < 360; y += 90) {
                        Quaternionf rotation = new Quaternionf()
                           .rotateYXZ((float)Math.toRadians(-y), (float)Math.toRadians(-x), 0.0F)
                           .rotateZ((float)Math.toRadians(roll));
                        if (rotateDirection(rotation, Direction.SOUTH) == facing && rotateDirection(rotation, Direction.UP) == top) {
                           return ConfiguredModel.builder().modelFile((ModelFile)(roll == 0 ? blockModel : rolledModel)).rotationX(x).rotationY(y).build();
                        }
                     }
                  }
               }

               throw new IllegalStateException("No model rotation for facing " + facing + " with top " + top);
            },
            new Property[]{BlockStateProperties.WATERLOGGED, BlockStateProperties.POWERED}
         );
   }

   private static Direction rotateDirection(Quaternionf rotation, Direction direction) {
      Vector3f v = rotation.transform(new Vector3f(direction.getStepX(), direction.getStepY(), direction.getStepZ()));
      return Direction.getNearest(v.x, v.y, v.z);
   }

   public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> simpleBlock(ResourceLocation resourceLocation) {
      return (ctx, prov) -> simpleBlockModel(resourceLocation, ctx, prov);
   }

   public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> simpleBlock() {
      return (ctx, prov) -> simpleBlockModel(
         ResourceLocation.fromNamespaceAndPath("createaddition", "block/" + getBlockName((Block)ctx.get()) + "/block"), ctx, prov
      );
   }

   public static <T extends Block> void horizontalModel(
      ResourceLocation resourceLocation, DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, int angleOffset
   ) {
      BlockModelProvider models = prov.models();
      ExistingModelFile blockModel = models.getExistingFile(resourceLocation);
      prov.getVariantBuilder((Block)ctx.get())
         .forAllStates(
            state -> ConfiguredModel.builder()
               .modelFile(blockModel)
               .rotationY(((int)((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING)).toYRot() + angleOffset) % 360)
               .build()
         );
   }

   public static <T extends Block> void simpleBlockModel(ResourceLocation resourceLocation, DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov) {
      ExistingModelFile blockModel = prov.models().getExistingFile(resourceLocation);
      prov.simpleBlock((Block)ctx.get(), blockModel);
   }

   public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> pumpBlockState() {
      return (ctx, prov) -> pumpModel(ResourceLocation.fromNamespaceAndPath("createaddition", "block/" + getBlockName((Block)ctx.get()) + "/block"), ctx, prov);
   }

   public static <T extends Block> void pumpModel(ResourceLocation resourceLocation, DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov) {
      BlockModelProvider models = prov.models();
      ExistingModelFile blockModel = models.getExistingFile(resourceLocation);
      prov.getVariantBuilder((Block)ctx.get()).forAllStatesExcept(state -> {
         Direction dir = (Direction)state.getValue(BlockStateProperties.FACING);
         int rotY = 0;
         int rotX;
         switch (dir) {
            case DOWN:
               rotX = 180;
               break;
            case NORTH:
               rotX = 90;
               break;
            case SOUTH:
               rotX = 90;
               rotY = 180;
               break;
            case WEST:
               rotX = 90;
               rotY = 270;
               break;
            case EAST:
               rotX = 90;
               rotY = 90;
               break;
            default:
               rotX = 0;
         }

         return ConfiguredModel.builder().modelFile(blockModel).rotationX(rotX).rotationY(rotY).build();
      }, new Property[]{BlockStateProperties.WATERLOGGED, BlockStateProperties.POWERED});
   }

   public static String getBlockName(Block block) {
      return BuiltInRegistries.BLOCK.getKey(block).getPath();
   }
}
