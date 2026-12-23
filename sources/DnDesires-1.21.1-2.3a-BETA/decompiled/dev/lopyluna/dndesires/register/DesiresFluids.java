package dev.lopyluna.dndesires.register;

import com.simibubi.create.AllFluids.TintedFluidType;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.builders.FluidBuilder.FluidTypeFactory;
import com.tterrag.registrate.util.entry.FluidEntry;
import dev.lopyluna.dndesires.DesiresUtils;
import dev.lopyluna.dndesires.DnDesires;
import java.util.function.Supplier;
import net.createmod.catnip.config.ConfigBase.ConfigFloat;
import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Flowing;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Source;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.FluidInteraction;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.HasFluidInteraction;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation;
import net.neoforged.neoforge.fluids.FluidType.Properties;
import org.joml.Vector3f;

public class DesiresFluids {
   public static final FluidEntry<Flowing> CHOCOLATE_MILKSHAKE = newFluid(
         "Chocolate Milkshake", 11690317, () -> DesiresConfigs.client().chocolateTransparencyMultiplier
      )
      .register();
   public static final FluidEntry<Flowing> VANILLA_MILKSHAKE = newFluid(
         "Vanilla Milkshake", 15588026, () -> DesiresConfigs.client().vanillaTransparencyMultiplier
      )
      .register();
   public static final FluidEntry<Flowing> STRAWBERRY_MILKSHAKE = newFluid(
         "Strawberry Milkshake", 13990539, () -> DesiresConfigs.client().strawberryTransparencyMultiplier
      )
      .register();
   public static final FluidEntry<Flowing> GLOWBERRY_MILKSHAKE = newFluid(
         "Glowberry Milkshake", 14197077, () -> DesiresConfigs.client().glowberryTransparencyMultiplier
      )
      .register();
   public static final FluidEntry<Flowing> PUMPKIN_MILKSHAKE = newFluid(
         "Pumpkin Milkshake", 13335352, () -> DesiresConfigs.client().pumpkinTransparencyMultiplier
      )
      .register();

   public static FluidBuilder<Flowing, CreateRegistrate> newFluid(String name, int hexColor, Supplier<ConfigFloat> type) {
      String id = name.toLowerCase().replace(" ", "_");
      return (FluidBuilder<Flowing, CreateRegistrate>)DnDesires.REG
         .standardFluid(id, DesiresFluids.SolidRenderedPlaceableFluidType.create(hexColor, () -> 0.25F * type.get().getF()))
         .lang(name)
         .properties(b -> b.viscosity(1000).density(1400))
         .fluidProperties(p -> p.levelDecreasePerBlock(2).tickRate(10).slopeFindDistance(3).explosionResistance(100.0F))
         .tag(new TagKey[]{DesiresTags.commonFluidTag(id + "s")})
         .source(Source::new)
         .bucket()
         .tag(new TagKey[]{DesiresTags.commonItemTag("buckets/" + id)})
         .build();
   }

   public static void register() {
   }

   public static void registerFluidInteractions() {
      addMilkshakeInteraction((Fluid)CHOCOLATE_MILKSHAKE.get(), (Block)AllPaletteStoneTypes.VERIDIUM.getBaseBlock().get(), Blocks.GRANITE);
      addMilkshakeInteraction((Fluid)VANILLA_MILKSHAKE.get(), (Block)AllPaletteStoneTypes.ASURINE.getBaseBlock().get(), Blocks.SANDSTONE);
      addMilkshakeInteraction((Fluid)STRAWBERRY_MILKSHAKE.get(), (Block)AllPaletteStoneTypes.CRIMSITE.getBaseBlock().get(), Blocks.COBBLED_DEEPSLATE);
      addMilkshakeInteraction((Fluid)GLOWBERRY_MILKSHAKE.get(), (Block)AllPaletteStoneTypes.OCHRUM.getBaseBlock().get(), Blocks.TERRACOTTA);
      addMilkshakeInteraction(
         (Fluid)PUMPKIN_MILKSHAKE.get(), (Block)DesiresStoneTypes.BRECCIA.getBaseBlock().get(), (Block)AllPaletteStoneTypes.SCORCHIA.getBaseBlock().get()
      );
   }

   public static Supplier<BlockState> getLavaInteractions(FluidState fluidState, Level level, BlockPos pos) {
      Fluid fluid = fluidState.getType();
      if (fluid.isSame((Fluid)CHOCOLATE_MILKSHAKE.get())) {
         return () -> addMilkshakeStones((Block)AllPaletteStoneTypes.VERIDIUM.getBaseBlock().get(), Blocks.GRANITE, level, pos);
      } else if (fluid.isSame((Fluid)VANILLA_MILKSHAKE.get())) {
         return () -> addMilkshakeStones((Block)AllPaletteStoneTypes.ASURINE.getBaseBlock().get(), Blocks.SANDSTONE, level, pos);
      } else if (fluid.isSame((Fluid)STRAWBERRY_MILKSHAKE.get())) {
         return () -> addMilkshakeStones((Block)AllPaletteStoneTypes.CRIMSITE.getBaseBlock().get(), Blocks.COBBLED_DEEPSLATE, level, pos);
      } else if (fluid.isSame((Fluid)GLOWBERRY_MILKSHAKE.get())) {
         return () -> addMilkshakeStones((Block)AllPaletteStoneTypes.OCHRUM.getBaseBlock().get(), Blocks.TERRACOTTA, level, pos);
      } else {
         return fluid.isSame((Fluid)PUMPKIN_MILKSHAKE.get())
            ? () -> addMilkshakeStones(
               (Block)DesiresStoneTypes.BRECCIA.getBaseBlock().get(), (Block)AllPaletteStoneTypes.SCORCHIA.getBaseBlock().get(), level, pos
            )
            : null;
      }
   }

   public static void addMilkshakeInteraction(Fluid fluid, Block stoneBedrock, Block stoneDefault) {
      HasFluidInteraction hasFluid = (level, currentPos, relativePos, currentState) -> level.getFluidState(relativePos).getFluidType() == fluid.getFluidType();
      FluidInteraction interaction = (level, currentPos, relativePos, fluidState) -> {
         BlockState state = addMilkshakeStones(stoneBedrock, stoneDefault, level, currentPos);
         if (fluidState.isSource()) {
            state = Blocks.OBSIDIAN.defaultBlockState();
         }

         level.setBlockAndUpdate(currentPos, EventHooks.fireFluidPlaceBlockEvent(level, currentPos, currentPos, state));
         level.levelEvent(1501, currentPos, 0);
      };
      FluidInteractionRegistry.addInteraction((FluidType)NeoForgeMod.LAVA_TYPE.value(), new InteractionInformation(hasFluid, interaction));
   }

   public static boolean addMilkshakeFlag(FluidState fluidState, Fluid milkshake, Level level, BlockPos pos) {
      boolean validMilkshakePoints = level.getFluidState(pos.relative(Axis.X, 1)).is(milkshake)
         || level.getFluidState(pos.relative(Axis.Y, 1)).is(milkshake)
         || level.getFluidState(pos.relative(Axis.Z, 1)).is(milkshake);
      boolean pointIsEmpty = level.getBlockState(pos).isAir() || level.getBlockState(pos).canBeReplaced();
      boolean isValidMilkshake = validMilkshakePoints && pointIsEmpty && !level.getBlockState(pos).liquid();
      return fluidState.getType().isSame(milkshake) || isValidMilkshake;
   }

   public static BlockState addMilkshakeStones(Block stoneBedrock, Block stoneDefault, Level level, BlockPos pos) {
      BlockState below = level.getBlockState(pos.below());
      if (below.is(DesiresTags.BlockTags.ORE_GENERATOR.tag) && DesiresUtils.randomChance((Integer)DesiresConfigs.server().chanceForOreStone.get(), level)) {
         return stoneBedrock.defaultBlockState();
      } else {
         return below.is(DesiresTags.BlockTags.ARTIFICIAL_ORE_GENERATOR.tag)
               && DesiresUtils.randomChance((Integer)DesiresConfigs.server().chanceForArtificialOreStone.get(), level)
            ? stoneBedrock.defaultBlockState()
            : stoneDefault.defaultBlockState();
      }
   }

   private static class SolidRenderedPlaceableFluidType extends TintedFluidType {
      private Vector3f fogColor;
      private Supplier<Float> fogDistance;

      public static FluidTypeFactory create(int fogColor, Supplier<Float> fogDistance) {
         return (p, s, f) -> {
            DesiresFluids.SolidRenderedPlaceableFluidType fluidType = new DesiresFluids.SolidRenderedPlaceableFluidType(p, s, f);
            fluidType.fogColor = new Color(fogColor, false).asVectorF();
            fluidType.fogDistance = fogDistance;
            return fluidType;
         };
      }

      private SolidRenderedPlaceableFluidType(Properties properties, ResourceLocation stillTexture, ResourceLocation flowingTexture) {
         super(properties, stillTexture, flowingTexture);
      }

      protected int getTintColor(FluidStack stack) {
         return -1;
      }

      public int getTintColor(FluidState state, BlockAndTintGetter world, BlockPos pos) {
         return 16777215;
      }

      protected Vector3f getCustomFogColor() {
         return this.fogColor;
      }

      protected float getFogDistanceModifier() {
         return this.fogDistance.get();
      }
   }
}
