package com.railwayteam.railways.registry;

import com.railwayteam.railways.ModSetup;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.BuilderTransformers;
import com.railwayteam.railways.content.buffer.BlockStateBlockItem;
import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.content.buffer.MonoTrackBufferBlock;
import com.railwayteam.railways.content.buffer.NarrowTrackBufferBlock;
import com.railwayteam.railways.content.buffer.StandardTrackBufferBlock;
import com.railwayteam.railways.content.buffer.TrackBufferBlockItem;
import com.railwayteam.railways.content.buffer.WideTrackBufferBlock;
import com.railwayteam.railways.content.buffer.headstock.CopycatHeadstockBarsBlock;
import com.railwayteam.railways.content.buffer.headstock.CopycatHeadstockBlock;
import com.railwayteam.railways.content.buffer.headstock.HeadstockBlock;
import com.railwayteam.railways.content.buffer.headstock.HeadstockStyle;
import com.railwayteam.railways.content.buffer.single_deco.GenericDyeableSingleBufferBlock;
import com.railwayteam.railways.content.buffer.single_deco.LinkPinBlock;
import com.railwayteam.railways.content.conductor.vent.CopycatVentModel;
import com.railwayteam.railways.content.conductor.vent.VentBlock;
import com.railwayteam.railways.content.conductor.whistle.ConductorWhistleFlagBlock;
import com.railwayteam.railways.content.conductor.whistle.ConductorWhistleItem;
import com.railwayteam.railways.content.coupling.coupler.TrackCouplerBlock;
import com.railwayteam.railways.content.coupling.coupler.TrackCouplerBlockItem;
import com.railwayteam.railways.content.custom_bogeys.blocks.narrow.NarrowGaugeBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.DoubleAxleBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.SingleAxleBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.TripleAxleBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.large.LargeCreateStyle0100BogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.large.LargeCreateStyle0120BogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.large.LargeCreateStyle040BogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.large.LargeCreateStyle060BogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.large.LargeCreateStyle080BogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.medium.Medium202TrailingBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.medium.Medium404TrailingBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.medium.MediumBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.medium.MediumQuadrupleWheelBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.medium.MediumQuintupleWheelBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.standard.medium.MediumTripleWheelBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.wide.WideGaugeBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.blocks.wide.WideGaugeComicallyLargeBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.special.invisible.InvisibleBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.special.monobogey.InvisibleMonoBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.special.monobogey.MonoBogeyBlock;
import com.railwayteam.railways.content.custom_tracks.CustomTrackBlockStateGenerator;
import com.railwayteam.railways.content.custom_tracks.casing.CasingCollisionBlock;
import com.railwayteam.railways.content.custom_tracks.generic_crossing.GenericCrossingBlock;
import com.railwayteam.railways.content.custom_tracks.monorail.MonorailBlockStateGenerator;
import com.railwayteam.railways.content.custom_tracks.narrow_gauge.NarrowGaugeTrackBlockStateGenerator;
import com.railwayteam.railways.content.custom_tracks.wide_gauge.WideGaugeTrackBlockStateGenerator;
import com.railwayteam.railways.content.handcar.HandcarBlock;
import com.railwayteam.railways.content.handcar.HandcarControlsInteractionBehaviour;
import com.railwayteam.railways.content.handcar.HandcarItem;
import com.railwayteam.railways.content.semaphore.SemaphoreBlock;
import com.railwayteam.railways.content.semaphore.SemaphoreItem;
import com.railwayteam.railways.content.smokestack.RotationType;
import com.railwayteam.railways.content.smokestack.SmokeEmissionParams;
import com.railwayteam.railways.content.smokestack.SmokeStackMovementBehaviour;
import com.railwayteam.railways.content.smokestack.SmokestackStyle;
import com.railwayteam.railways.content.smokestack.block.AxisSmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.DieselSmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.FacingSmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.SmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.variable.SmokeStackExtenderBlock;
import com.railwayteam.railways.content.smokestack.block.variable.VariableSmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.variable.VariableStackPart;
import com.railwayteam.railways.content.switches.TrackSwitchBlock;
import com.railwayteam.railways.content.switches.TrackSwitchBlockItem;
import com.railwayteam.railways.multiloader.CommonTags;
import com.railwayteam.railways.util.ShapeWrapper;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockItem;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackModel;
import com.simibubi.create.foundation.block.ItemUseOverrides;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.ModelGen;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.simibubi.create.foundation.item.ItemDescription;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.DataIngredient;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CRBlocks {
   private static final CreateRegistrate REGISTRATE = Railways.registrate();
   public static final HashMap<String, BlockStateBlockItemGroup<SmokestackStyle.Context, SmokestackStyle>> SMOKESTACK_GROUP = new HashMap<>();
   public static final BlockEntry<SemaphoreBlock> SEMAPHORE = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                     "semaphore", SemaphoreBlock::new
                  )
                  .initialProperties(SharedProperties::softMetal)
                  .transform(BuilderTransformers.semaphore()))
               .properties(p -> p.mapColor(MapColor.COLOR_GRAY))
               .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
               .transform(DisplayTarget.displayTarget(CRDisplayTargets.SEMAPHORE)))
            .item(SemaphoreItem::new)
            .transform(ModelGen.customItemModel()))
         .transform(TagGen.axeOnly()))
      .addLayer(() -> RenderType::translucent)
      .register();
   public static final BlockEntry<TrackCouplerBlock> TRACK_COUPLER = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                     "track_coupler", TrackCouplerBlock::create
                  )
                  .initialProperties(SharedProperties::softMetal)
                  .properties(p -> p.mapColor(MapColor.PODZOL))
                  .properties(Properties::noOcclusion)
                  .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                  .transform(BuilderTransformers.trackCoupler()))
               .transform(TagGen.pickaxeOnly()))
            .transform(DisplaySource.displaySource(CRDisplaySources.TRACK_COUPLER_INFO)))
         .lang("Train Coupler")
         .item(TrackCouplerBlockItem.ofType(CREdgePointTypes.COUPLER))
         .transform(ModelGen.customItemModel(new String[]{"_", "block_both"})))
      .register();
   public static final BlockEntry<TrackSwitchBlock> ANDESITE_SWITCH = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "track_switch_andesite", TrackSwitchBlock::manual
                     )
                     .initialProperties(SharedProperties::softMetal)
                     .transform(BuilderTransformers.trackSwitch(true)))
                  .properties(p -> p.mapColor(MapColor.PODZOL))
                  .properties(Properties::noOcclusion)
                  .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                  .transform(TagGen.pickaxeOnly()))
               .transform(DisplaySource.displaySource(CRDisplaySources.TRACK_SWITCH)))
            .onRegister(ItemUseOverrides::addBlock))
         .lang("Andesite Track Switch")
         .item(TrackSwitchBlockItem.ofType(CREdgePointTypes.SWITCH))
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<TrackSwitchBlock> BRASS_SWITCH = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "track_switch_brass", TrackSwitchBlock::automatic
                     )
                     .initialProperties(SharedProperties::softMetal)
                     .transform(BuilderTransformers.trackSwitch(false)))
                  .properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN))
                  .properties(Properties::noOcclusion)
                  .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                  .transform(TagGen.pickaxeOnly()))
               .transform(DisplaySource.displaySource(CRDisplaySources.TRACK_SWITCH)))
            .onRegister(ItemUseOverrides::addBlock))
         .lang("Brass Track Switch")
         .item(TrackSwitchBlockItem.ofType(CREdgePointTypes.SWITCH))
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<CasingCollisionBlock> CASING_COLLISION = ((BlockBuilder)REGISTRATE.block("casing_collision", CasingCollisionBlock::create)
         .properties(p -> p.mapColor(MapColor.METAL).noOcclusion().replaceable())
         .transform(BuilderTransformers.casingCollision()))
      .lang("Track Casing Collision Block")
      .register();
   public static final BlockEntry<TrackBlock> ACACIA_TRACK = makeTrack(CRTrackMaterials.ACACIA);
   public static final BlockEntry<TrackBlock> BIRCH_TRACK = makeTrack(CRTrackMaterials.BIRCH);
   public static final BlockEntry<TrackBlock> CRIMSON_TRACK = makeTrack(CRTrackMaterials.CRIMSON);
   public static final BlockEntry<TrackBlock> DARK_OAK_TRACK = makeTrack(CRTrackMaterials.DARK_OAK);
   public static final BlockEntry<TrackBlock> JUNGLE_TRACK = makeTrack(CRTrackMaterials.JUNGLE);
   public static final BlockEntry<TrackBlock> OAK_TRACK = makeTrack(CRTrackMaterials.OAK);
   public static final BlockEntry<TrackBlock> SPRUCE_TRACK = makeTrack(CRTrackMaterials.SPRUCE);
   public static final BlockEntry<TrackBlock> WARPED_TRACK = makeTrack(CRTrackMaterials.WARPED);
   public static final BlockEntry<TrackBlock> BLACKSTONE_TRACK = makeTrack(CRTrackMaterials.BLACKSTONE);
   public static final BlockEntry<TrackBlock> ENDER_TRACK = makeTrack(CRTrackMaterials.ENDER);
   public static final BlockEntry<TrackBlock> TIELESS_TRACK = makeTrack(CRTrackMaterials.TIELESS);
   public static final BlockEntry<TrackBlock> PHANTOM_TRACK = makeTrack(CRTrackMaterials.PHANTOM);
   public static final BlockEntry<TrackBlock> MANGROVE_TRACK = makeTrack(CRTrackMaterials.MANGROVE);
   public static final BlockEntry<TrackBlock> CHERRY_TRACK = makeTrack(CRTrackMaterials.CHERRY);
   public static final BlockEntry<TrackBlock> BAMBOO_TRACK = makeTrack(CRTrackMaterials.BAMBOO);
   public static final BlockEntry<TrackBlock> STRIPPED_BAMBOO_TRACK = makeTrack(CRTrackMaterials.STRIPPED_BAMBOO);
   public static final Map<TrackMaterial, NonNullSupplier<TrackBlock>> WIDE_GAUGE_TRACKS = new HashMap<>();
   public static final Map<TrackMaterial, NonNullSupplier<TrackBlock>> NARROW_GAUGE_TRACKS = new HashMap<>();
   public static final BlockEntry<TrackBlock> MONORAIL_TRACK;
   public static final BlockEntry<MonoBogeyBlock> MONO_BOGEY;
   public static final BlockEntry<InvisibleBogeyBlock> INVISIBLE_BOGEY;
   public static final BlockEntry<InvisibleMonoBogeyBlock> INVISIBLE_MONO_BOGEY;
   public static final BlockEntry<SingleAxleBogeyBlock> SINGLEAXLE_BOGEY;
   public static final BlockEntry<DoubleAxleBogeyBlock> DOUBLEAXLE_BOGEY;
   @Deprecated
   public static final BlockEntry<DoubleAxleBogeyBlock> LARGE_PLATFORM_DOUBLEAXLE_BOGEY;
   public static final BlockEntry<TripleAxleBogeyBlock> TRIPLEAXLE_BOGEY;
   public static final BlockEntry<WideGaugeBogeyBlock> WIDE_DOUBLEAXLE_BOGEY;
   public static final BlockEntry<WideGaugeBogeyBlock> WIDE_SCOTCH_BOGEY;
   public static final BlockEntry<WideGaugeComicallyLargeBogeyBlock> WIDE_COMICALLY_LARGE_BOGEY;
   public static final BlockEntry<NarrowGaugeBogeyBlock> NARROW_SMALL_BOGEY;
   public static final BlockEntry<NarrowGaugeBogeyBlock> NARROW_SCOTCH_BOGEY;
   public static final BlockEntry<NarrowGaugeBogeyBlock> NARROW_DOUBLE_SCOTCH_BOGEY;
   public static final BlockEntry<HandcarBlock> HANDCAR;
   public static final BlockEntry<MediumBogeyBlock> MEDIUM_BOGEY;
   public static final BlockEntry<MediumTripleWheelBogeyBlock> MEDIUM_TRIPLE_WHEEL;
   public static final BlockEntry<MediumQuadrupleWheelBogeyBlock> MEDIUM_QUADRUPLE_WHEEL;
   public static final BlockEntry<MediumQuintupleWheelBogeyBlock> MEDIUM_QUINTUPLE_WHEEL;
   public static final BlockEntry<Medium202TrailingBogeyBlock> MEDIUM_2_0_2_TRAILING;
   public static final BlockEntry<Medium404TrailingBogeyBlock> MEDIUM_4_0_4_TRAILING;
   public static final BlockEntry<LargeCreateStyle040BogeyBlock> LARGE_CREATE_STYLE_0_4_0;
   public static final BlockEntry<LargeCreateStyle060BogeyBlock> LARGE_CREATE_STYLE_0_6_0;
   public static final BlockEntry<LargeCreateStyle080BogeyBlock> LARGE_CREATE_STYLE_0_8_0;
   public static final BlockEntry<LargeCreateStyle0100BogeyBlock> LARGE_CREATE_STYLE_0_10_0;
   public static final BlockEntry<LargeCreateStyle0120BogeyBlock> LARGE_CREATE_STYLE_0_12_0;
   public static final BlockEntry<ConductorWhistleFlagBlock> CONDUCTOR_WHISTLE_FLAG;
   public static final BlockEntry<SmokeStackBlock> CABOOSESTYLE_STACK;
   public static final Pair<BlockEntry<VariableSmokeStackBlock>, BlockEntry<SmokeStackExtenderBlock>> LONG_STACKS;
   public static final Pair<BlockEntry<VariableSmokeStackBlock>, BlockEntry<SmokeStackExtenderBlock>> COALBURNER_STACKS;
   public static final Pair<BlockEntry<VariableSmokeStackBlock>, BlockEntry<SmokeStackExtenderBlock>> OILBURNER_STACKS;
   public static final Pair<BlockEntry<VariableSmokeStackBlock>, BlockEntry<SmokeStackExtenderBlock>> STREAMLINED_STACKS;
   public static final Pair<BlockEntry<VariableSmokeStackBlock>, BlockEntry<SmokeStackExtenderBlock>> WOODBURNER_STACKS;
   public static final BlockEntry<DieselSmokeStackBlock> DIESEL_STACK;
   public static final BlockEntry<VentBlock> CONDUCTOR_VENT;
   public static final BlockEntry<StandardTrackBufferBlock> TRACK_BUFFER;
   public static final BlockEntry<NarrowTrackBufferBlock> TRACK_BUFFER_NARROW;
   public static final BlockEntry<MonoTrackBufferBlock> TRACK_BUFFER_MONO;
   public static final BlockEntry<WideTrackBufferBlock> TRACK_BUFFER_WIDE;
   public static final BlockEntry<LinkPinBlock> LINK_AND_PIN;
   public static final BlockStateBlockItemGroup<Void, LinkPinBlock.Style> LINK_AND_PIN_GROUP;
   public static final BlockEntry<GenericDyeableSingleBufferBlock> BIG_BUFFER;
   public static final BlockEntry<GenericDyeableSingleBufferBlock> SMALL_BUFFER;
   public static final BlockEntry<HeadstockBlock> HEADSTOCK;
   public static final BlockStateBlockItemGroup<Boolean, HeadstockStyle> HEADSTOCK_GROUP;
   public static final BlockEntry<CopycatHeadstockBarsBlock> COPYCAT_HEADSTOCK_BARS;
   public static final BlockEntry<CopycatHeadstockBlock> COPYCAT_HEADSTOCK;
   public static final BlockStateBlockItemGroup<Boolean, HeadstockStyle> COPYCAT_HEADSTOCK_GROUP;
   public static final BlockEntry<GenericCrossingBlock> GENERIC_CROSSING;

   private static BlockEntry<TrackBlock> makeTrack(TrackMaterial material) {
      return makeTrack(material, CustomTrackBlockStateGenerator.create()::generate);
   }

   private static BlockEntry<TrackBlock> makeTrack(
      TrackMaterial material, NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen
   ) {
      return makeTrack(material, blockstateGen, t -> {});
   }

   private static BlockEntry<TrackBlock> makeTrack(
      TrackMaterial material,
      NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen,
      NonNullConsumer<? super TrackBlock> onRegister
   ) {
      return makeTrack(material, blockstateGen, onRegister, p -> p);
   }

   private static BlockEntry<TrackBlock> makeTrack(
      NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen, Function<Properties, Properties> collectProperties
   ) {
      return makeTrack(CRTrackMaterials.MONORAIL, blockstateGen, t -> {}, collectProperties);
   }

   private static BlockEntry<TrackBlock> makeTrack(
      TrackMaterial material,
      NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen,
      NonNullConsumer<? super TrackBlock> onRegister,
      Function<Properties, Properties> collectProperties
   ) {
      List<TagKey<Block>> trackTags = new ArrayList<>();
      trackTags.add(AllBlockTags.TRACKS.tag);
      if (material.trackType != CRTrackMaterials.CRTrackType.MONORAIL) {
         trackTags.add(AllBlockTags.GIRDABLE_TRACKS.tag);
      }

      List<TagKey<Item>> itemTags = new ArrayList<>();
      if (material == CRTrackMaterials.PHANTOM || material == CRTrackMaterials.WIDE_GAUGE_PHANTOM || material == CRTrackMaterials.NARROW_GAUGE_PHANTOM) {
         itemTags.add(CRTags.AllItemTags.PHANTOM_TRACK_REVEALING.tag);
      }

      return ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                           "track_" + material.resourceName(), material::createBlock
                        )
                        .initialProperties(SharedProperties::stone)
                        .properties(p -> collectProperties.apply(p).mapColor(MapColor.METAL).strength(0.8F).sound(SoundType.METAL).noOcclusion())
                        .addLayer(() -> RenderType::cutoutMipped)
                        .transform(TagGen.pickaxeOnly()))
                     .blockstate(blockstateGen)
                     .tag(new TagKey[]{CommonTags.RELOCATION_NOT_SUPPORTED.forge, CommonTags.RELOCATION_NOT_SUPPORTED.fabric})
                     .tag(trackTags.toArray(TagKey[]::new))
                     .lang(material.langName + " Train Track")
                     .onRegister(onRegister))
                  .onRegister(CreateRegistrate.blockModel(() -> TrackModel::new)))
               .onRegister(CRTrackMaterials::addToBlockEntityType))
            .item(TrackBlockItem::new)
            .model((c, p) -> p.generated(c, new ResourceLocation[]{Railways.asResource("item/track/" + c.getName())}))
            .tag(itemTags.toArray(TagKey[]::new))
            .tag(new TagKey[]{AllItemTags.TRACKS.tag})
            .build())
         .register();
   }

   private static BlockEntry<SmokeStackBlock> makeSmokeStack(
      String variant, SmokeEmissionParams emissionParams, String description, VoxelShape shape, boolean emitStationarySmoke
   ) {
      return makeSmokeStack(variant, emissionParams, description, RotationType.NONE, ShapeWrapper.wrapped(shape), true, emitStationarySmoke);
   }

   private static BlockEntry<SmokeStackBlock> makeSmokeStack(
      String variant, SmokeEmissionParams emissionParams, String description, VoxelShape shape, boolean spawnExtraSmoke, boolean emitStationarySmoke
   ) {
      return makeSmokeStack(variant, emissionParams, description, RotationType.NONE, ShapeWrapper.wrapped(shape), spawnExtraSmoke, emitStationarySmoke);
   }

   private static BlockEntry<SmokeStackBlock> makeSmokeStack(
      String variant,
      SmokeEmissionParams emissionParams,
      String description,
      RotationType rotType,
      ShapeWrapper shape,
      boolean spawnExtraSmoke,
      boolean emitStationarySmoke
   ) {
      CRBlocks.SmokeStackFunction<SmokeStackBlock> blockFunction;
      if (rotType == RotationType.AXIS) {
         blockFunction = AxisSmokeStackBlock::new;
      } else if (rotType == RotationType.FACING) {
         blockFunction = FacingSmokeStackBlock::new;
      } else {
         blockFunction = SmokeStackBlock::new;
      }

      return makeSmokeStack(
         variant,
         emissionParams,
         description,
         shape,
         spawnExtraSmoke,
         emitStationarySmoke,
         rotType,
         BuilderTransformers.defaultSmokeStack(variant, rotType),
         blockFunction
      );
   }

   private static EnumMap<VariableStackPart, ShapeWrapper> variableShaper(VoxelShape singleShape, VoxelShape doubleShape, VoxelShape segmentShape) {
      return variableShaper(ShapeWrapper.wrapped(singleShape), ShapeWrapper.wrapped(doubleShape), ShapeWrapper.wrapped(segmentShape));
   }

   private static EnumMap<VariableStackPart, ShapeWrapper> variableShaper(VoxelShaper singleShaper, VoxelShaper doubleShaper, VoxelShaper segmentShaper) {
      return variableShaper(ShapeWrapper.wrapped(singleShaper), ShapeWrapper.wrapped(doubleShaper), ShapeWrapper.wrapped(segmentShaper));
   }

   private static EnumMap<VariableStackPart, ShapeWrapper> variableShaper(ShapeWrapper single, ShapeWrapper doubleS, ShapeWrapper segment) {
      EnumMap<VariableStackPart, ShapeWrapper> map = new EnumMap<>(VariableStackPart.class);
      map.put(VariableStackPart.SINGLE, single);
      map.put(VariableStackPart.DOUBLE, doubleS);
      map.put(VariableStackPart.SEGMENT, segment);
      return map;
   }

   private static Pair<BlockEntry<VariableSmokeStackBlock>, BlockEntry<SmokeStackExtenderBlock>> makeVariableSmokeStack(
      String variant,
      SmokeEmissionParams emissionParams,
      String description,
      RotationType rotType,
      VariableStackPart.Type variationType,
      EnumMap<VariableStackPart, ShapeWrapper> shape,
      boolean spawnExtraSmoke
   ) {
      CRBlocks.Holder<BlockStateBlockItemGroup<SmokestackStyle.Context, SmokestackStyle>> cycleGroupHolder = new CRBlocks.Holder<>();
      CRBlocks.Holder<VariableSmokeStackBlock> baseHolder = new CRBlocks.Holder<>();
      CRBlocks.Holder<SmokeStackExtenderBlock> extenderHolder = new CRBlocks.Holder<>();
      TagKey<Item> cycleTag = SmokestackStyle.variantToTagKey(variant);
      BlockEntry<VariableSmokeStackBlock> BASE = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "smokestack_" + variant,
                        p -> new VariableSmokeStackBlock(
                           p,
                           rotType,
                           emissionParams,
                           shape,
                           true,
                           cycleGroupHolder::get,
                           extenderHolder::get,
                           variationType.property,
                           variationType.defaultPart
                        )
                     )
                     .initialProperties(SharedProperties::softMetal)
                     .blockstate(BuilderTransformers.variableSmokeStack(variant, rotType))
                     .properties(p -> p.mapColor(MapColor.COLOR_GRAY))
                     .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                     .properties(Properties::noOcclusion)
                     .addLayer(() -> RenderType::cutoutMipped)
                     .transform(TagGen.pickaxeOnly()))
                  .onRegister(MovementBehaviour.movementBehaviour(new SmokeStackMovementBehaviour(spawnExtraSmoke))))
               .lang(description)
               .item(BlockStateBlockItem.create(SmokeStackBlock.STYLE, SmokestackStyle.STEEL, true))
               .lang(description)
               .model((c, p) -> p.withExistingParent(c.getName(), p.modLoc("block/smokestack_" + variant + "_steel" + variationType.modelSuffix)))
               .tag(new TagKey[]{cycleTag})
               .build())
            .onRegisterAfter(Registries.ITEM, v -> ItemDescription.useKey(v, "block.railways.smokestack")))
         .register();
      BlockEntry<SmokeStackExtenderBlock> EXTENDER = ((BlockBuilder)REGISTRATE.block(
               "smokestack_" + variant + "_extension",
               p -> new SmokeStackExtenderBlock(p, rotType, shape, cycleGroupHolder::get, baseHolder::get, variationType.property, variationType.defaultPart)
            )
            .initialProperties(SharedProperties::softMetal)
            .blockstate(BuilderTransformers.variableSmokeStack(variant, rotType))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY))
            .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
            .properties(Properties::noOcclusion)
            .addLayer(() -> RenderType::cutoutMipped)
            .transform(TagGen.pickaxeOnly()))
         .lang(description + " Extension")
         .register();
      BlockStateBlockItemGroup<SmokestackStyle.Context, SmokestackStyle> group = new BlockStateBlockItemGroup<>(
         new SmokestackStyle.Context("smokestack_" + variant + "_", description, variationType.modelSuffix),
         SmokeStackBlock.STYLE,
         SmokestackStyle.values(),
         BASE,
         i -> (ItemBuilder)i.onRegisterAfter(Registries.ITEM, v -> ItemDescription.useKey(v, "block.railways.smokestack")),
         cycleTag,
         SmokestackStyle.STEEL,
         null
      );
      SMOKESTACK_GROUP.put(variant, group);
      group.registerDefaultEntry(SmokestackStyle.STEEL, ItemEntry.cast(REGISTRATE.get("smokestack_" + variant, Registries.ITEM)));
      cycleGroupHolder.set(group);
      baseHolder.setLazy(BASE::get);
      extenderHolder.setLazy(EXTENDER::get);
      return Pair.of(BASE, EXTENDER);
   }

   private static BlockEntry<SmokeStackBlock> makeSmokeStack(
      String variant,
      SmokeEmissionParams emissionParams,
      String description,
      ShapeWrapper shape,
      boolean spawnExtraSmoke,
      boolean emitStationarySmoke,
      RotationType rotType,
      NonNullBiConsumer<DataGenContext<Block, SmokeStackBlock>, RegistrateBlockstateProvider> blockStateProvider,
      CRBlocks.SmokeStackFunction<SmokeStackBlock> blockFunction
   ) {
      TagKey<Item> cycleTag = SmokestackStyle.variantToTagKey(variant);
      BlockEntry<SmokeStackBlock> BLOCK = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "smokestack_" + variant, p -> blockFunction.create(p, rotType, emissionParams, shape, emitStationarySmoke)
                     )
                     .initialProperties(SharedProperties::softMetal)
                     .blockstate(blockStateProvider)
                     .properties(p -> p.mapColor(MapColor.COLOR_GRAY))
                     .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                     .properties(Properties::noOcclusion)
                     .addLayer(() -> RenderType::cutoutMipped)
                     .transform(TagGen.pickaxeOnly()))
                  .onRegister(MovementBehaviour.movementBehaviour(new SmokeStackMovementBehaviour(spawnExtraSmoke))))
               .lang(description)
               .item(BlockStateBlockItem.create(SmokeStackBlock.STYLE, SmokestackStyle.STEEL, true))
               .lang(description)
               .model((c, p) -> p.withExistingParent(c.getName(), Railways.asResource("block/smokestack_" + variant + "_steel")))
               .tag(new TagKey[]{cycleTag})
               .onRegisterAfter(Registries.ITEM, v -> {
                  if (!variant.equals("caboosestyle")) {
                     ItemDescription.useKey(v, "block.railways.smokestack");
                  }
               }))
            .build())
         .register();
      if (!variant.equals("caboosestyle")) {
         BlockStateBlockItemGroup<SmokestackStyle.Context, SmokestackStyle> group = new BlockStateBlockItemGroup<>(
            new SmokestackStyle.Context("smokestack_" + variant + "_", description, ""),
            SmokeStackBlock.STYLE,
            SmokestackStyle.values(),
            BLOCK,
            i -> (ItemBuilder)i.onRegisterAfter(Registries.ITEM, v -> ItemDescription.useKey(v, "block.railways.smokestack")),
            cycleTag,
            SmokestackStyle.STEEL,
            null
         );
         SMOKESTACK_GROUP.put(variant, group);
         group.registerDefaultEntry(SmokestackStyle.STEEL, ItemEntry.cast(REGISTRATE.get("smokestack_" + variant, Registries.ITEM)));
      }

      return BLOCK;
   }

   public static void register() {
   }

   static {
      ModSetup.useTracksTab();
      List<TrackMaterial> wideMaterials = new ArrayList<>(CRTrackMaterials.WIDE_GAUGE.values());
      wideMaterials.sort(Comparator.comparing(t -> t.id));

      for (TrackMaterial wideMaterial : wideMaterials) {
         WIDE_GAUGE_TRACKS.put(wideMaterial, makeTrack(wideMaterial, WideGaugeTrackBlockStateGenerator.create()::generate));
      }

      List<TrackMaterial> narrowMaterials = new ArrayList<>(CRTrackMaterials.NARROW_GAUGE.values());
      narrowMaterials.sort(Comparator.comparing(t -> t.id));

      for (TrackMaterial narrowMaterial : narrowMaterials) {
         NARROW_GAUGE_TRACKS.put(narrowMaterial, makeTrack(narrowMaterial, NarrowGaugeTrackBlockStateGenerator.create()::generate));
      }

      MONORAIL_TRACK = makeTrack(MonorailBlockStateGenerator.create()::generate, Properties::randomTicks);
      ModSetup.useBaseTab();
      MONO_BOGEY = ((BlockBuilder)REGISTRATE.block("mono_bogey", MonoBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.monobogey()))
         .tag(new TagKey[]{AllBlockTags.SAFE_NBT.tag})
         .lang("Monorail Bogey")
         .register();
      INVISIBLE_BOGEY = ((BlockBuilder)REGISTRATE.block("invisible_bogey", InvisibleBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.invisibleBogey()))
         .tag(new TagKey[]{AllBlockTags.SAFE_NBT.tag})
         .lang("Invisible Bogey")
         .register();
      INVISIBLE_MONO_BOGEY = ((BlockBuilder)REGISTRATE.block("invisible_mono_bogey", InvisibleMonoBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.invisibleMonoBogey()))
         .tag(new TagKey[]{AllBlockTags.SAFE_NBT.tag})
         .lang("Invisible Mono Bogey")
         .register();
      SINGLEAXLE_BOGEY = ((BlockBuilder)REGISTRATE.block("singleaxle_bogey", SingleAxleBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Single Axle Bogey")
         .register();
      DOUBLEAXLE_BOGEY = ((BlockBuilder)REGISTRATE.block("doubleaxle_bogey", DoubleAxleBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Double Axle Bogey")
         .register();
      LARGE_PLATFORM_DOUBLEAXLE_BOGEY = ((BlockBuilder)REGISTRATE.block("large_platform_doubleaxle_bogey", DoubleAxleBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Large Platform Double Axle Bogey")
         .register();
      TRIPLEAXLE_BOGEY = ((BlockBuilder)REGISTRATE.block("tripleaxle_bogey", TripleAxleBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Triple Axle Bogey")
         .register();
      WIDE_DOUBLEAXLE_BOGEY = ((BlockBuilder)REGISTRATE.block("wide_doubleaxle_bogey", WideGaugeBogeyBlock.create(false))
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.wideBogey()))
         .lang("Wide Gauge Double Axle Bogey")
         .register();
      WIDE_SCOTCH_BOGEY = ((BlockBuilder)REGISTRATE.block("wide_scotch_bogey", WideGaugeBogeyBlock.create(true))
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.wideBogey()))
         .lang("Wide Gauge Scotch Yoke Bogey")
         .register();
      WIDE_COMICALLY_LARGE_BOGEY = ((BlockBuilder)REGISTRATE.block("wide_comically_large_bogey", WideGaugeComicallyLargeBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.wideBogey()))
         .lang("Wide Gauge Comically Large Bogey")
         .register();
      NARROW_SMALL_BOGEY = ((BlockBuilder)REGISTRATE.block(
               "narrow_small_bogey", NarrowGaugeBogeyBlock.create(NarrowGaugeBogeyBlock.NarrowGaugeStandardStyle.SMALL)
            )
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.narrowBogey()))
         .lang("Narrow Gauge Small Bogey")
         .register();
      NARROW_SCOTCH_BOGEY = ((BlockBuilder)REGISTRATE.block(
               "narrow_scotch_bogey", NarrowGaugeBogeyBlock.create(NarrowGaugeBogeyBlock.NarrowGaugeStandardStyle.SCOTCH_YOKE)
            )
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.narrowBogey()))
         .lang("Narrow Gauge Scotch Yoke Bogey")
         .register();
      NARROW_DOUBLE_SCOTCH_BOGEY = ((BlockBuilder)REGISTRATE.block(
               "narrow_double_scotch_bogey", NarrowGaugeBogeyBlock.create(NarrowGaugeBogeyBlock.NarrowGaugeStandardStyle.DOUBLE_SCOTCH_YOKE)
            )
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.narrowBogey()))
         .lang("Narrow Gauge Double Scotch Yoke Bogey")
         .register();
      HANDCAR = ((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block("handcar", HandcarBlock::new)
                  .properties(p -> p.mapColor(MapColor.PODZOL))
                  .transform(BuilderTransformers.handcar()))
               .onRegister(MovingInteractionBehaviour.interactionBehaviour(new HandcarControlsInteractionBehaviour())))
            .item(HandcarItem::new)
            .properties(p -> p.stacksTo(1))
            .model((c, p) -> p.generated(c, new ResourceLocation[]{Railways.asResource("item/" + c.getName())}))
            .build())
         .lang("Handcar")
         .register();
      MEDIUM_BOGEY = ((BlockBuilder)REGISTRATE.block("medium_bogey", MediumBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Medium Bogey")
         .register();
      MEDIUM_TRIPLE_WHEEL = ((BlockBuilder)REGISTRATE.block("medium_triple_wheel", MediumTripleWheelBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Medium Triple Wheel Bogey")
         .register();
      MEDIUM_QUADRUPLE_WHEEL = ((BlockBuilder)REGISTRATE.block("medium_quadruple_wheel", MediumQuadrupleWheelBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Medium Quadruple Wheel Bogey")
         .register();
      MEDIUM_QUINTUPLE_WHEEL = ((BlockBuilder)REGISTRATE.block("medium_quintuple_wheel", MediumQuintupleWheelBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Medium Quintuple Wheel Bogey")
         .register();
      MEDIUM_2_0_2_TRAILING = ((BlockBuilder)REGISTRATE.block("medium_2_0_2_trailing", Medium202TrailingBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Medium 2-0-2 Trailing Bogey")
         .register();
      MEDIUM_4_0_4_TRAILING = ((BlockBuilder)REGISTRATE.block("medium_4_0_4_trailing", Medium404TrailingBogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Medium 4-0-4 Trailing Bogey")
         .register();
      LARGE_CREATE_STYLE_0_4_0 = ((BlockBuilder)REGISTRATE.block("large_create_styled_0_4_0", LargeCreateStyle040BogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Large Create Styled 0-4-0")
         .register();
      LARGE_CREATE_STYLE_0_6_0 = ((BlockBuilder)REGISTRATE.block("large_create_styled_0_6_0", LargeCreateStyle060BogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Large Create Styled 0-6-0")
         .register();
      LARGE_CREATE_STYLE_0_8_0 = ((BlockBuilder)REGISTRATE.block("large_create_styled_0_8_0", LargeCreateStyle080BogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Large Create Styled 0-8-0")
         .register();
      LARGE_CREATE_STYLE_0_10_0 = ((BlockBuilder)REGISTRATE.block("large_create_styled_0_10_0", LargeCreateStyle0100BogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Large Create Styled 0-10-0")
         .register();
      LARGE_CREATE_STYLE_0_12_0 = ((BlockBuilder)REGISTRATE.block("large_create_styled_0_12_0", LargeCreateStyle0120BogeyBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.standardBogey()))
         .lang("Large Create Styled 0-12-0")
         .register();
      CONDUCTOR_WHISTLE_FLAG = ((BlockBuilder)((BlockBuilder)REGISTRATE.block("conductor_whistle", ConductorWhistleFlagBlock::new)
               .initialProperties(SharedProperties::wooden)
               .properties(p -> p.mapColor(MapColor.COLOR_BROWN).noOcclusion().sound(SoundType.WOOD).instabreak().noLootTable().noCollission())
               .transform(BuilderTransformers.conductorWhistleFlag()))
            .lang("Conductor Whistle")
            .item(ConductorWhistleItem::new)
            .transform(ModelGen.customItemModel()))
         .register();
      CABOOSESTYLE_STACK = makeSmokeStack(
         "caboosestyle",
         new SmokeEmissionParams(0.5, 0.5, 0.5),
         "Caboose Smokestack",
         RotationType.AXIS,
         ShapeWrapper.wrapped(CRShapes.CABOOSE_STACK),
         false,
         true
      );
      LONG_STACKS = makeVariableSmokeStack(
         "long",
         new SmokeEmissionParams(0.5, 0.45, 0.5),
         "Double Smokestack",
         RotationType.AXIS,
         VariableStackPart.Type.STANDARD,
         variableShaper(CRShapes.LONG_STACK_SINGLE, CRShapes.LONG_STACK_DOUBLE, CRShapes.LONG_STACK_SEGMENT),
         true
      );
      COALBURNER_STACKS = makeVariableSmokeStack(
         "coalburner",
         new SmokeEmissionParams(0.5, 1.5, 0.5),
         "Coalburner Smokestack",
         RotationType.NONE,
         VariableStackPart.Type.STANDARD,
         variableShaper(CRShapes.COAL_STACK_SINGLE, CRShapes.COAL_STACK_DOUBLE, CRShapes.COAL_STACK_SEGMENT),
         true
      );
      OILBURNER_STACKS = makeVariableSmokeStack(
         "oilburner",
         new SmokeEmissionParams(new Vec3(0.5, 0.9, 0.5), new Vec3(0.2, 0.2, 0.2)),
         "Oilburner Smokestack",
         RotationType.NONE,
         VariableStackPart.Type.STANDARD,
         variableShaper(CRShapes.OIL_STACK_SINGLE, CRShapes.OIL_STACK_DOUBLE, CRShapes.OIL_STACK_SEGMENT),
         true
      );
      STREAMLINED_STACKS = makeVariableSmokeStack(
         "streamlined",
         new SmokeEmissionParams(new Vec3(0.5, 0.3, 0.5), new Vec3(0.25, 0.2, 0.25)),
         "Streamlined Smokestack",
         RotationType.FACING,
         VariableStackPart.Type.STANDARD,
         variableShaper(CRShapes.STREAMLINED_STACK_SINGLE, CRShapes.STREAMLINED_STACK_DOUBLE, CRShapes.STREAMLINED_STACK_SEGMENT),
         true
      );
      WOODBURNER_STACKS = makeVariableSmokeStack(
         "woodburner",
         new SmokeEmissionParams(0.5, 0.4, 0.5),
         "Woodburner Smokestack",
         RotationType.NONE,
         VariableStackPart.Type.NO_HALF,
         variableShaper(CRShapes.WOOD_STACK, CRShapes.WOOD_STACK, CRShapes.COAL_STACK_SEGMENT),
         true
      );
      DIESEL_STACK = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "smokestack_diesel", p -> new DieselSmokeStackBlock(p, ShapeWrapper.wrapped(CRShapes.DIESEL_STACK))
                     )
                     .initialProperties(SharedProperties::softMetal)
                     .transform(BuilderTransformers.dieselSmokeStack()))
                  .properties(p -> p.mapColor(MapColor.COLOR_GRAY))
                  .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                  .properties(Properties::noOcclusion)
                  .addLayer(() -> RenderType::cutoutMipped)
                  .transform(TagGen.pickaxeOnly()))
               .onRegister(MovementBehaviour.movementBehaviour(new SmokeStackMovementBehaviour(true, false, false))))
            .lang("Radiator Fan")
            .item()
            .model((c, p) -> p.withExistingParent("item/" + c.getName(), Railways.asResource("block/smokestack/block_diesel")))
            .build())
         .register();
      CONDUCTOR_VENT = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block("conductor_vent", VentBlock::create)
                     .transform(com.simibubi.create.foundation.data.BuilderTransformers.copycat()))
                  .transform(BuilderTransformers.conductorVent()))
               .properties(p -> p.isSuffocating((state, level, pos) -> false))
               .onRegister(CreateRegistrate.blockModel(() -> CopycatVentModel::create)))
            .lang("Vent Block")
            .recipe(
               (c, p) -> p.stonecutting(DataIngredient.items((Block)AllBlocks.INDUSTRIAL_IRON_BLOCK.get(), new Block[0]), RecipeCategory.TRANSPORTATION, c, 2)
            )
            .item()
            .transform(ModelGen.customItemModel(new String[]{"copycat_vent"})))
         .register();
      TRACK_BUFFER = ((BlockBuilder)((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                              "buffer", StandardTrackBufferBlock::new
                           )
                           .initialProperties(SharedProperties::softMetal)
                           .properties(p -> p.mapColor(MapColor.PODZOL))
                           .properties(Properties::noOcclusion)
                           .properties(Properties::noCollission)
                           .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                           .transform(
                              BuilderTransformers.bufferBlockState(
                                 state -> ((StandardTrackBufferBlock.Style)state.getValue(StandardTrackBufferBlock.STYLE)).getModel(),
                                 state -> (Direction)state.getValue(StandardTrackBufferBlock.FACING)
                              )
                           ))
                        .tag(new TagKey[]{AllBlockTags.MOVABLE_EMPTY_COLLIDER.tag})
                        .transform(TagGen.axeOrPickaxe()))
                     .transform(BuilderTransformers.variantBuffer()))
                  .lang("Track Buffer")
                  .item(TrackBufferBlockItem.ofType(CREdgePointTypes.BUFFER))
                  .transform(BuilderTransformers.variantBufferItem()))
               .transform(ModelGen.customItemModel()))
            .onRegisterAfter(Registries.ITEM, v -> ItemDescription.useKey(v, "block.railways.track_buffer")))
         .register();
      TRACK_BUFFER_NARROW = ((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block("buffer_narrow", NarrowTrackBufferBlock::new)
                  .initialProperties(SharedProperties::softMetal)
                  .properties(p -> p.mapColor(MapColor.PODZOL))
                  .properties(Properties::noOcclusion)
                  .properties(Properties::noCollission)
                  .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                  .transform(
                     BuilderTransformers.bufferBlockState(
                        state -> ((NarrowTrackBufferBlock.Style)state.getValue(NarrowTrackBufferBlock.STYLE)).getModel(),
                        state -> (Direction)state.getValue(NarrowTrackBufferBlock.FACING)
                     )
                  ))
               .tag(new TagKey[]{AllBlockTags.MOVABLE_EMPTY_COLLIDER.tag})
               .transform(TagGen.axeOrPickaxe()))
            .transform(BuilderTransformers.variantBuffer()))
         .lang("Narrow Track Buffer")
         .loot((p, b) -> p.dropOther(b, (ItemLike)TRACK_BUFFER.get()))
         .register();
      TRACK_BUFFER_MONO = ((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block("buffer_mono", MonoTrackBufferBlock::new)
                  .initialProperties(SharedProperties::softMetal)
                  .properties(p -> p.mapColor(MapColor.PODZOL))
                  .properties(Properties::noOcclusion)
                  .properties(Properties::noCollission)
                  .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                  .transform(BuilderTransformers.monoBuffer()))
               .tag(new TagKey[]{AllBlockTags.MOVABLE_EMPTY_COLLIDER.tag})
               .transform(TagGen.axeOrPickaxe()))
            .transform(BuilderTransformers.variantBuffer()))
         .lang("Monorail Track Buffer")
         .loot((p, b) -> p.dropOther(b, (ItemLike)TRACK_BUFFER.get()))
         .register();
      TRACK_BUFFER_WIDE = ((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block("buffer_wide", WideTrackBufferBlock::new)
                  .initialProperties(SharedProperties::softMetal)
                  .properties(p -> p.mapColor(MapColor.PODZOL))
                  .properties(Properties::noOcclusion)
                  .properties(Properties::noCollission)
                  .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                  .transform(
                     BuilderTransformers.bufferBlockState(
                        state -> Railways.asResource("block/buffer/wide_buffer_stop"), state -> (Direction)state.getValue(WideTrackBufferBlock.FACING)
                     )
                  ))
               .tag(new TagKey[]{AllBlockTags.MOVABLE_EMPTY_COLLIDER.tag})
               .transform(TagGen.axeOrPickaxe()))
            .transform(BuilderTransformers.variantBuffer()))
         .lang("Wide Track Buffer")
         .loot((p, b) -> p.dropOther(b, (ItemLike)TRACK_BUFFER.get()))
         .register();
      LINK_AND_PIN = ((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block("link_and_pin", LinkPinBlock::new)
                  .initialProperties(SharedProperties::softMetal)
                  .properties(p -> p.sound(SoundType.COPPER))
                  .transform(BuilderTransformers.linkAndPin()))
               .transform(TagGen.pickaxeOnly()))
            .transform(BuilderTransformers.variantBuffer()))
         .lang("Deco Coupler")
         .register();
      LINK_AND_PIN_GROUP = new BlockStateBlockItemGroup<>(
         null,
         LinkPinBlock.STYLE,
         LinkPinBlock.Style.values(),
         LINK_AND_PIN,
         BuilderTransformers.variantBufferItem(),
         CRTags.AllItemTags.DECO_COUPLERS.tag,
         "block.railways.headstock"
      );
      BIG_BUFFER = ((BlockBuilder)((ItemBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                              "big_buffer", GenericDyeableSingleBufferBlock.createFactory(CRShapes.BIG_BUFFER)
                           )
                           .initialProperties(SharedProperties::softMetal)
                           .properties(p -> p.sound(SoundType.COPPER))
                           .transform(BuilderTransformers.bigBuffer()))
                        .transform(TagGen.axeOrPickaxe()))
                     .transform(BuilderTransformers.variantBuffer()))
                  .lang("Big Buffer")
                  .item()
                  .transform(BuilderTransformers.variantBufferItem()))
               .model((c, p) -> p.withExistingParent("item/" + c.getName(), Railways.asResource("block/buffer/single_deco/big_buffer")))
               .onRegisterAfter(Registries.ITEM, v -> ItemDescription.useKey(v, "block.railways.buffer")))
            .build())
         .register();
      SMALL_BUFFER = ((BlockBuilder)((ItemBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                              "small_buffer", GenericDyeableSingleBufferBlock.createFactory(CRShapes.SMALL_BUFFER)
                           )
                           .initialProperties(SharedProperties::softMetal)
                           .properties(p -> p.sound(SoundType.COPPER))
                           .transform(BuilderTransformers.smallBuffer()))
                        .transform(TagGen.axeOrPickaxe()))
                     .transform(BuilderTransformers.variantBuffer()))
                  .lang("Small Buffer")
                  .item()
                  .transform(BuilderTransformers.variantBufferItem()))
               .model((c, p) -> p.withExistingParent("item/" + c.getName(), Railways.asResource("block/buffer/single_deco/small_buffer")))
               .onRegisterAfter(Registries.ITEM, v -> ItemDescription.useKey(v, "block.railways.buffer")))
            .build())
         .register();
      HEADSTOCK = ((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block("headstock", HeadstockBlock::new)
                  .initialProperties(SharedProperties::softMetal)
                  .properties(p -> p.sound(SoundType.COPPER))
                  .transform(BuilderTransformers.headstock()))
               .transform(TagGen.axeOrPickaxe()))
            .transform(BuilderTransformers.variantBuffer()))
         .lang("Headstock")
         .register();
      HEADSTOCK_GROUP = new BlockStateBlockItemGroup<>(
         false,
         HeadstockBlock.STYLE,
         HeadstockStyle.values(),
         HEADSTOCK,
         BuilderTransformers.variantBufferItem(),
         CRTags.AllItemTags.WOODEN_HEADSTOCKS.tag,
         "block.railways.headstock_wood"
      );
      COPYCAT_HEADSTOCK_BARS = ((BlockBuilder)REGISTRATE.block("copycat_headstock_bars", CopycatHeadstockBarsBlock::new)
            .transform(BuilderTransformers.copycatHeadstockBars()))
         .register();
      COPYCAT_HEADSTOCK = ((BlockBuilder)((BlockBuilder)REGISTRATE.block("copycat_headstock", CopycatHeadstockBlock::new)
               .initialProperties(SharedProperties::softMetal)
               .properties(p -> p.sound(SoundType.COPPER))
               .transform(TagGen.axeOrPickaxe()))
            .transform(BuilderTransformers.copycatHeadstock()))
         .lang("Copycat Headstock")
         .register();
      COPYCAT_HEADSTOCK_GROUP = new BlockStateBlockItemGroup<>(
         true,
         CopycatHeadstockBlock.STYLE,
         HeadstockStyle.values(),
         COPYCAT_HEADSTOCK,
         BuilderTransformers.copycatHeadstockItem(),
         CRTags.AllItemTags.COPYCAT_HEADSTOCKS.tag,
         "block.railways.headstock"
      );
      GENERIC_CROSSING = ((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block("generic_crossing", GenericCrossingBlock::new)
                  .transform(BuilderTransformers.genericCrossing()))
               .initialProperties(SharedProperties::stone)
               .properties(p -> p.mapColor(MapColor.METAL).strength(0.8F).sound(SoundType.METAL).noOcclusion().noLootTable())
               .tag(new TagKey[]{AllBlockTags.TRACKS.tag})
               .tag(new TagKey[]{AllBlockTags.GIRDABLE_TRACKS.tag})
               .addLayer(() -> RenderType::cutoutMipped)
               .transform(TagGen.pickaxeOnly()))
            .transform(BuilderTransformers.invisibleBlockState()))
         .lang("Generic Crossing")
         .register();
   }

   private static class Holder<T> {
      private Supplier<T> value;

      T get() {
         return this.value.get();
      }

      void set(T value) {
         this.value = () -> value;
      }

      void setLazy(Supplier<T> value) {
         this.value = value;
      }
   }

   @FunctionalInterface
   private interface SmokeStackFunction<T extends SmokeStackBlock> {
      T create(Properties var1, RotationType var2, SmokeEmissionParams var3, ShapeWrapper var4, boolean var5);
   }
}
