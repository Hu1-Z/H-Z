package com.railwayteam.railways.base.data;

import com.railwayteam.railways.base.data.neoforge.BuilderTransformersImpl;
import com.railwayteam.railways.content.buffer.MonoTrackBufferBlock;
import com.railwayteam.railways.content.buffer.TrackBufferBlock;
import com.railwayteam.railways.content.buffer.headstock.CopycatHeadstockBarsBlock;
import com.railwayteam.railways.content.buffer.headstock.CopycatHeadstockBlock;
import com.railwayteam.railways.content.buffer.headstock.HeadstockBlock;
import com.railwayteam.railways.content.buffer.single_deco.GenericDyeableSingleBufferBlock;
import com.railwayteam.railways.content.buffer.single_deco.LinkPinBlock;
import com.railwayteam.railways.content.conductor.vent.VentBlock;
import com.railwayteam.railways.content.conductor.whistle.ConductorWhistleFlagBlock;
import com.railwayteam.railways.content.coupling.coupler.TrackCouplerBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.base.CRBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.special.invisible.InvisibleBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.special.monobogey.InvisibleMonoBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.special.monobogey.MonoBogeyBlock;
import com.railwayteam.railways.content.custom_tracks.casing.CasingCollisionBlock;
import com.railwayteam.railways.content.custom_tracks.generic_crossing.GenericCrossingBlock;
import com.railwayteam.railways.content.handcar.HandcarBlock;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.RotatedPillarWindowBlock;
import com.railwayteam.railways.content.palettes.boiler.BoilerBlock;
import com.railwayteam.railways.content.palettes.boiler.BoilerGenerator;
import com.railwayteam.railways.content.palettes.hazard_stripes.HazardStripesBlock;
import com.railwayteam.railways.content.palettes.painting.PaintPitcherItem;
import com.railwayteam.railways.content.palettes.smokebox.PalettesSmokeboxBlock;
import com.railwayteam.railways.content.palettes.trapdoors.PalettesTrapDoorBlock;
import com.railwayteam.railways.content.semaphore.SemaphoreBlock;
import com.railwayteam.railways.content.smokestack.RotationType;
import com.railwayteam.railways.content.smokestack.block.DieselSmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.SmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.variable.VariableStack;
import com.railwayteam.railways.content.switches.TrackSwitchBlock;
import com.railwayteam.railways.registry.CRPalettes;
import com.railwayteam.railways.registry.CRTags;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.content.contraptions.behaviour.DoorMovingInteraction;
import com.simibubi.create.content.decoration.MetalLadderBlock;
import com.simibubi.create.content.kinetics.flywheel.FlywheelBlock;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.simibubi.create.foundation.item.ItemDescription;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public class BuilderTransformers {
   public static <B extends MonoBogeyBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> monobogey() {
      return BuilderTransformersImpl.monobogey();
   }

   public static <B extends InvisibleBogeyBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> invisibleBogey() {
      return BuilderTransformersImpl.invisibleBogey();
   }

   public static <B extends InvisibleMonoBogeyBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> invisibleMonoBogey() {
      return BuilderTransformersImpl.invisibleMonoBogey();
   }

   @Internal
   public static <B extends CRBogeyBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> sharedBogey() {
      return b -> ((BlockBuilder)b.initialProperties(SharedProperties::softMetal)
            .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
            .properties(Properties::noOcclusion)
            .transform(TagGen.pickaxeOnly()))
         .tag(new TagKey[]{AllBlockTags.SAFE_NBT.tag})
         .loot((p, l) -> p.dropOther(l, (ItemLike)AllBlocks.RAILWAY_CASING.get()));
   }

   public static <B extends CRBogeyBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> standardBogey() {
      return BuilderTransformersImpl.standardBogey();
   }

   public static <B extends CRBogeyBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> wideBogey() {
      return BuilderTransformersImpl.wideBogey();
   }

   public static <B extends CRBogeyBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> narrowBogey() {
      return BuilderTransformersImpl.narrowBogey();
   }

   public static <B extends SmokeStackBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> smokestack(boolean rotates, ResourceLocation modelLoc) {
      return BuilderTransformersImpl.smokestack(rotates, modelLoc);
   }

   public static <B extends SemaphoreBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> semaphore() {
      return BuilderTransformersImpl.semaphore();
   }

   public static <B extends TrackCouplerBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> trackCoupler() {
      return BuilderTransformersImpl.trackCoupler();
   }

   public static <B extends TrackSwitchBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> trackSwitch(boolean andesite) {
      return BuilderTransformersImpl.trackSwitch(andesite);
   }

   public static <B extends ConductorWhistleFlagBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> conductorWhistleFlag() {
      return BuilderTransformersImpl.conductorWhistleFlag();
   }

   public static <B extends DieselSmokeStackBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> dieselSmokeStack() {
      return BuilderTransformersImpl.dieselSmokeStack();
   }

   public static <B extends VentBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> conductorVent() {
      return BuilderTransformersImpl.conductorVent();
   }

   public static NonNullBiConsumer<DataGenContext<Block, SmokeStackBlock>, RegistrateBlockstateProvider> defaultSmokeStack(String variant, RotationType rotType) {
      return BuilderTransformersImpl.defaultSmokeStack(variant, rotType);
   }

   public static <B extends Block & VariableStack> NonNullBiConsumer<DataGenContext<Block, B>, RegistrateBlockstateProvider> variableSmokeStack(
      String variant, RotationType rotType
   ) {
      return BuilderTransformersImpl.variableSmokeStack(variant, rotType);
   }

   public static <B extends CasingCollisionBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> casingCollision() {
      return BuilderTransformersImpl.casingCollision();
   }

   public static <B extends HandcarBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> handcar() {
      return BuilderTransformersImpl.handcar();
   }

   public static <B extends GenericCrossingBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> genericCrossing() {
      return BuilderTransformersImpl.genericCrossing();
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> locoMetalBase(@Nullable DyeColor color, @Nullable String type) {
      return BuilderTransformersImpl.locoMetalBase(color, type);
   }

   public static <B extends RotatedPillarBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locoMetalPillar(@Nullable DyeColor color) {
      return BuilderTransformersImpl.locoMetalPillar(color);
   }

   public static <B extends PalettesSmokeboxBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locoMetalSmokeBox(@Nullable DyeColor color) {
      return BuilderTransformersImpl.locoMetalSmokeBox(color);
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> locoMetalBase(PalettesColor color, @Nullable String type) {
      return BuilderTransformersImpl.locoMetalBase(color, type);
   }

   public static <B extends RotatedPillarBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locoMetalPillar(PalettesColor color) {
      return BuilderTransformersImpl.locoMetalPillar(color);
   }

   public static <B extends PalettesSmokeboxBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locoMetalSmokeBox(
      PalettesColor color, @Nullable CRPalettes.Wrapping wrapping
   ) {
      return BuilderTransformersImpl.locoMetalSmokeBox(color, wrapping);
   }

   public static <B extends BoilerBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locoMetalBoiler(
      PalettesColor color, @Nullable CRPalettes.Wrapping wrapping
   ) {
      return b -> ((BlockBuilder)((BlockBuilder)b.initialProperties(SharedProperties::softMetal)
               .properties(p -> p.mapColor(color.getMapColor()).sound(SoundType.NETHERITE_BLOCK).noOcclusion())
               .tag(new TagKey[]{CRTags.AllBlockTags.LOCOMETAL.tag})
               .tag(new TagKey[]{CRTags.AllBlockTags.LOCOMETAL_BOILERS.tag})
               .tag(new TagKey[]{AllBlockTags.COPYCAT_DENY.tag})
               .transform(TagGen.pickaxeOnly()))
            .onRegisterAfter(Registries.ITEM, v -> ItemDescription.useKey(v, "block.railways.boiler")))
         .blockstate(BoilerGenerator.create(color, wrapping)::generate);
   }

   @SafeVarargs
   public static <B extends MetalLadderBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locoMetalLadder(
      PalettesColor color, String ladderType, TagKey<Item>... tags
   ) {
      return BuilderTransformersImpl.locoMetalLadder(color, ladderType, tags);
   }

   @SafeVarargs
   public static <B extends FlywheelBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locoMetalFlywheel(PalettesColor color, TagKey<Item>... tags) {
      return BuilderTransformersImpl.locoMetalFlywheel(color, tags);
   }

   public static <B extends DoorBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locometalDoor(
      PalettesColor color, String type, TagKey<Item>[] itemTags, TagKey<Block>[] blockTags
   ) {
      return b -> (BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)b.transform(locoMetalBase(color, null)))
               .properties(Properties::noOcclusion)
               .properties(p -> p.pushReaction(PushReaction.DESTROY))
               .addLayer(() -> RenderType::cutoutMipped)
               .onRegister(MovingInteractionBehaviour.interactionBehaviour(new DoorMovingInteraction())))
            .tag(new TagKey[]{BlockTags.DOORS})
            .tag(new TagKey[]{BlockTags.WOODEN_DOORS})
            .tag(blockTags)
            .loot((lr, block) -> lr.add(block, lr.createDoorTable(block)))
            .item()
            .tag(new TagKey[]{ItemTags.DOORS})
            .tag(itemTags)
            .transform(locometalDoorItemModel(color, type)))
         .build();
   }

   public static <B extends DoorBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locometalHingedDoorBlockState(PalettesColor color, String type) {
      return BuilderTransformersImpl.locometalHingedDoorBlockState(color, type);
   }

   public static <B extends DoorBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locometalSlidingDoorBlockState(PalettesColor color, String type) {
      return BuilderTransformersImpl.locometalSlidingDoorBlockState(color, type);
   }

   public static <B extends DoorBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locometalFoldingDoorBlockState(PalettesColor color, String type) {
      return BuilderTransformersImpl.locometalFoldingDoorBlockState(color, type);
   }

   public static <B extends RotatedPillarWindowBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locometalWindow(
      PalettesColor color, CRPalettes.WindowType type
   ) {
      return BuilderTransformersImpl.locometalWindow(color, type);
   }

   public static <B extends PalettesTrapDoorBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> locometalTrapdoor(PalettesColor color) {
      return BuilderTransformersImpl.locometalTrapdoor(color);
   }

   public static <B extends HazardStripesBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> hazardStripes(boolean chevron) {
      return BuilderTransformersImpl.hazardStripes(chevron);
   }

   public static <I extends BlockItem, P> NonNullUnaryOperator<ItemBuilder<I, P>> locometalDoorItemModel(PalettesColor color, String type) {
      return BuilderTransformersImpl.locometalDoorItemModel(color, type);
   }

   public static <I extends Item, P> NonNullUnaryOperator<ItemBuilder<I, P>> locoMetalItem(PalettesColor color) {
      return BuilderTransformersImpl.locoMetalItem(color);
   }

   public static String colorNameUnderscore(@Nullable DyeColor color) {
      return color == null ? "" : color.name().toLowerCase(Locale.ROOT) + "_";
   }

   public static <I extends PaintPitcherItem, P> NonNullUnaryOperator<ItemBuilder<I, P>> paintPitcher() {
      return BuilderTransformersImpl.paintPitcher();
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> variantBuffer() {
      return BuilderTransformersImpl.variantBuffer();
   }

   public static <I extends Item, P> NonNullUnaryOperator<ItemBuilder<I, P>> variantBufferItem() {
      return BuilderTransformersImpl.variantBufferItem();
   }

   public static <B extends CopycatHeadstockBarsBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> copycatHeadstockBars() {
      return BuilderTransformersImpl.copycatHeadstockBars();
   }

   public static <B extends TrackBufferBlock<?>, P> NonNullUnaryOperator<BlockBuilder<B, P>> bufferBlockState(
      Function<BlockState, ResourceLocation> modelFunc, Function<BlockState, Direction> facingFunc
   ) {
      return BuilderTransformersImpl.bufferBlockState(modelFunc, facingFunc);
   }

   public static <B extends MonoTrackBufferBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> monoBuffer() {
      return BuilderTransformersImpl.monoBuffer();
   }

   public static <B extends LinkPinBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> linkAndPin() {
      return BuilderTransformersImpl.linkAndPin();
   }

   public static <B extends HeadstockBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> headstock() {
      return BuilderTransformersImpl.headstock();
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> invisibleBlockState() {
      return BuilderTransformersImpl.invisibleBlockState();
   }

   public static <B extends CopycatHeadstockBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> copycatHeadstock() {
      return BuilderTransformersImpl.copycatHeadstock();
   }

   public static <I extends Item, P> NonNullUnaryOperator<ItemBuilder<I, P>> copycatHeadstockItem() {
      return BuilderTransformersImpl.copycatHeadstockItem();
   }

   public static <B extends GenericDyeableSingleBufferBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> bigBuffer() {
      return BuilderTransformersImpl.bigBuffer();
   }

   public static <B extends GenericDyeableSingleBufferBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> smallBuffer() {
      return BuilderTransformersImpl.smallBuffer();
   }
}
