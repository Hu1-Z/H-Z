package com.copycatsplus.copycats;

import com.copycatsplus.copycats.config.CStress;
import com.copycatsplus.copycats.config.FeatureCategory;
import com.copycatsplus.copycats.config.FeatureToggle;
import com.copycatsplus.copycats.content.copycat.beam.CopycatBeamBlock;
import com.copycatsplus.copycats.content.copycat.beam.CopycatBeamModelCore;
import com.copycatsplus.copycats.content.copycat.block.CopycatBlockBlock;
import com.copycatsplus.copycats.content.copycat.block.CopycatBlockModelCore;
import com.copycatsplus.copycats.content.copycat.board.CopycatBoardBlock;
import com.copycatsplus.copycats.content.copycat.board.CopycatMultiBoardModelCore;
import com.copycatsplus.copycats.content.copycat.button.CopycatButtonBlock;
import com.copycatsplus.copycats.content.copycat.button.CopycatButtonModelCore;
import com.copycatsplus.copycats.content.copycat.byte_panel.CopycatBytePanelBlock;
import com.copycatsplus.copycats.content.copycat.byte_panel.CopycatMultiBytePanelModelCore;
import com.copycatsplus.copycats.content.copycat.bytes.CopycatByteBlock;
import com.copycatsplus.copycats.content.copycat.bytes.CopycatMultiByteModelCore;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelBlock;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelModelCore;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatLargeCogWheelModelCore;
import com.copycatsplus.copycats.content.copycat.corner_slice.CopycatCornerSliceBlock;
import com.copycatsplus.copycats.content.copycat.corner_slice.CopycatCornerSliceModelCore;
import com.copycatsplus.copycats.content.copycat.door.CopycatDoorBlock;
import com.copycatsplus.copycats.content.copycat.door.CopycatDoorModelCore;
import com.copycatsplus.copycats.content.copycat.fence.CopycatFenceBlock;
import com.copycatsplus.copycats.content.copycat.fence.CopycatFenceModelCore;
import com.copycatsplus.copycats.content.copycat.fence_gate.CopycatFenceGateBlock;
import com.copycatsplus.copycats.content.copycat.fence_gate.CopycatFenceGateModelCore;
import com.copycatsplus.copycats.content.copycat.flat_pane.CopycatFlatPaneBlock;
import com.copycatsplus.copycats.content.copycat.flat_pane.CopycatFlatPaneModelCore;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatFluidPipeBlock;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatFluidPipeModelCore;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatGlassFluidPipeBlock;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatStraightPipeModelCore;
import com.copycatsplus.copycats.content.copycat.ghost_block.CopycatGhostBlock;
import com.copycatsplus.copycats.content.copycat.ghost_block.CopycatGhostBlockModelCore;
import com.copycatsplus.copycats.content.copycat.half_layer.CopycatHalfLayerBlock;
import com.copycatsplus.copycats.content.copycat.half_layer.CopycatMultiHalfLayerModelCore;
import com.copycatsplus.copycats.content.copycat.half_panel.CopycatHalfPanelBlock;
import com.copycatsplus.copycats.content.copycat.half_panel.CopycatHalfPanelModelCore;
import com.copycatsplus.copycats.content.copycat.ladder.CopycatLadderBlock;
import com.copycatsplus.copycats.content.copycat.ladder.CopycatLadderModelCore;
import com.copycatsplus.copycats.content.copycat.layer.CopycatLayerBlock;
import com.copycatsplus.copycats.content.copycat.layer.CopycatLayerModelCore;
import com.copycatsplus.copycats.content.copycat.pane.CopycatPaneBlock;
import com.copycatsplus.copycats.content.copycat.pane.CopycatPaneModelCore;
import com.copycatsplus.copycats.content.copycat.pressure_plate.CopycatPressurePlateBlock;
import com.copycatsplus.copycats.content.copycat.pressure_plate.CopycatPressurePlateModelCore;
import com.copycatsplus.copycats.content.copycat.pressure_plate.CopycatWeightedPressurePlate;
import com.copycatsplus.copycats.content.copycat.shaft.CopycatShaftBlock;
import com.copycatsplus.copycats.content.copycat.shaft.CopycatShaftModelCore;
import com.copycatsplus.copycats.content.copycat.slab.CopycatMultiSlabModelCore;
import com.copycatsplus.copycats.content.copycat.slab.CopycatSlabBlock;
import com.copycatsplus.copycats.content.copycat.slice.CopycatSliceBlock;
import com.copycatsplus.copycats.content.copycat.slice.CopycatSliceModelCore;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatFoldingDoorModelCore;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatSlidingDoorBlock;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatSlidingDoorModelCore;
import com.copycatsplus.copycats.content.copycat.slope.CopycatSlopeBlock;
import com.copycatsplus.copycats.content.copycat.slope.CopycatSlopeModelCore;
import com.copycatsplus.copycats.content.copycat.slope_layer.CopycatSlopeLayerBlock;
import com.copycatsplus.copycats.content.copycat.slope_layer.CopycatSlopeLayerModelCore;
import com.copycatsplus.copycats.content.copycat.stacked_half_layer.CopycatStackedHalfLayerBlock;
import com.copycatsplus.copycats.content.copycat.stacked_half_layer.CopycatStackedMultiHalfLayerModelCore;
import com.copycatsplus.copycats.content.copycat.stairs.CopycatStairsBlock;
import com.copycatsplus.copycats.content.copycat.stairs.CopycatStairsModelCore;
import com.copycatsplus.copycats.content.copycat.trapdoor.CopycatTrapdoorBlock;
import com.copycatsplus.copycats.content.copycat.trapdoor.CopycatTrapdoorModelCore;
import com.copycatsplus.copycats.content.copycat.vertical_half_layer.CopycatVerticalHalfLayerBlock;
import com.copycatsplus.copycats.content.copycat.vertical_half_layer.CopycatVerticalMultiHalfLayerModelCore;
import com.copycatsplus.copycats.content.copycat.vertical_slice.CopycatVerticalSliceBlock;
import com.copycatsplus.copycats.content.copycat.vertical_slice.CopycatVerticalSliceModelCore;
import com.copycatsplus.copycats.content.copycat.vertical_slope.CopycatVerticalSlopeBlock;
import com.copycatsplus.copycats.content.copycat.vertical_slope.CopycatVerticalSlopeModelCore;
import com.copycatsplus.copycats.content.copycat.vertical_stairs.CopycatVerticalStairBlock;
import com.copycatsplus.copycats.content.copycat.vertical_stairs.CopycatVerticalStairsModelCore;
import com.copycatsplus.copycats.content.copycat.vertical_step.CopycatVerticalStepBlock;
import com.copycatsplus.copycats.content.copycat.vertical_step.CopycatVerticalStepModelCore;
import com.copycatsplus.copycats.content.copycat.wall.CopycatWallBlock;
import com.copycatsplus.copycats.content.copycat.wall.CopycatWallModelCore;
import com.copycatsplus.copycats.datagen.CCBlockStateGen;
import com.copycatsplus.copycats.datagen.CCLootGen;
import com.copycatsplus.copycats.foundation.copycat.CopycatBaseBlock;
import com.copycatsplus.copycats.foundation.copycat.WrappedCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.tooltip.CopycatCharacteristics;
import com.copycatsplus.copycats.foundation.tooltip.CopycatDescription;
import com.copycatsplus.copycats.neoforge.CCBlocksImpl;
import com.copycatsplus.copycats.utility.Platform;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult;
import com.simibubi.create.content.contraptions.behaviour.DoorMovingInteraction;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorMovementBehaviour;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockModel;
import com.simibubi.create.content.kinetics.simpleRelays.CogwheelBlockItem;
import com.simibubi.create.foundation.data.BuilderTransformers;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.ModelGen;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;

public class CCBlocks {
   private static final CreateRegistrate REGISTRATE = Copycats.getRegistrate();
   public static final BlockEntry<WrappedCopycatBlock> WRAPPED_COPYCAT = ((BlockBuilder)REGISTRATE.block("wrapped_copycat", WrappedCopycatBlock::new)
         .transform(BuilderTransformers.copycat()))
      .register();
   public static final BlockEntry<CopycatBaseBlock> COPYCAT_BASE = ((BlockBuilder)REGISTRATE.block("copycat_base", CopycatBaseBlock::new)
         .initialProperties(SharedProperties::softMetal)
         .properties(p -> p.mapColor(MapColor.GLOW_LICHEN).noOcclusion())
         .addLayer(() -> RenderType::cutoutMipped)
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .transform(TagGen.pickaxeOnly()))
      .blockstate(CCBlockStateGen::base)
      .register();
   public static final BlockEntry<CopycatBlockBlock> COPYCAT_BLOCK = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_block", CopycatBlockBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatBlockModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.COPY_CAT)))
         .tag(new TagKey[]{CCTags.Items.COPYCAT_BLOCK.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "block"})))
      .register();
   public static final BlockEntry<CopycatBeamBlock> COPYCAT_BEAM = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_beam", CopycatBeamBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatBeamModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .tag(new TagKey[]{CCTags.Items.COPYCAT_BEAM.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "beam"})))
      .register();
   public static final BlockEntry<CopycatBoardBlock> COPYCAT_BOARD = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_board", CopycatBoardBlock::new
                     )
                     .transform(CCBuilderTransformers.multiCopycat()))
                  .transform(FeatureToggle.register(FeatureCategory.MULTISTATES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatMultiBoardModelCore::new))))
            .loot(CCLootGen.build(CCLootGen.lootForDirections()))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.MULTI_STATE)))
         .tag(new TagKey[]{CCTags.Items.COPYCAT_BOARD.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "board"})))
      .register();
   public static final BlockEntry<CopycatButtonBlock> COPYCAT_WOODEN_BUTTON = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_wooden_button", p -> new CopycatButtonBlock(BlockSetType.OAK, 30, p)
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false).noCollission())
                  .tag(new TagKey[]{BlockTags.BUTTONS})
                  .tag(new TagKey[]{BlockTags.WOODEN_BUTTONS})
                  .transform(FeatureToggle.register(FeatureCategory.REDSTONE, FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatButtonModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "button"})))
      .register();
   public static final BlockEntry<CopycatButtonBlock> COPYCAT_STONE_BUTTON = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_stone_button", p -> new CopycatButtonBlock(BlockSetType.STONE, 20, p)
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false).noCollission())
                  .tag(new TagKey[]{BlockTags.BUTTONS})
                  .tag(new TagKey[]{BlockTags.STONE_BUTTONS})
                  .transform(FeatureToggle.register(FeatureCategory.REDSTONE, FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatButtonModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "button"})))
      .register();
   public static final BlockEntry<CopycatByteBlock> COPYCAT_BYTE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_byte", CopycatByteBlock::new
                     )
                     .transform(CCBuilderTransformers.multiCopycat()))
                  .transform(FeatureToggle.register(FeatureCategory.MULTISTATES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatMultiByteModelCore::new))))
            .loot(CCLootGen.build(CCLootGen.lootForBytes()))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.MULTI_STATE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "byte"})))
      .register();
   public static final BlockEntry<CopycatBytePanelBlock> COPYCAT_BYTE_PANEL = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_byte_panel", CopycatBytePanelBlock::new
                     )
                     .transform(CCBuilderTransformers.multiCopycat()))
                  .transform(FeatureToggle.register(FeatureCategory.MULTISTATES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatMultiBytePanelModelCore::new))))
            .loot(CCLootGen.build(CCLootGen.lootForBytePanels()))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.MULTI_STATE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "byte_panel"})))
      .register();
   public static final BlockEntry<CopycatFenceBlock> COPYCAT_FENCE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_fence", CopycatFenceBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .tag(new TagKey[]{BlockTags.FENCES, CCTags.commonBlockTag("fences")})
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatFenceModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .tag(new TagKey[]{CCTags.Items.COPYCAT_FENCE.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "fence"})))
      .register();
   public static final BlockEntry<CopycatFenceGateBlock> COPYCAT_FENCE_GATE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_fence_gate", CopycatFenceGateBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(Properties::forceSolidOn)
                  .tag(
                     new TagKey[]{
                        BlockTags.FENCE_GATES, CCTags.commonBlockTag("fence_gates"), BlockTags.UNSTABLE_BOTTOM_CENTER, AllBlockTags.MOVABLE_EMPTY_COLLIDER.tag
                     }
                  )
                  .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatFenceGateModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .tag(new TagKey[]{CCTags.Items.COPYCAT_FENCE_GATE.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "fence_gate"})))
      .register();
   public static final BlockEntry<CopycatGhostBlock> COPYCAT_GHOST_BLOCK = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_ghost_block", CopycatGhostBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false).noCollission())
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatGhostBlockModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.GHOST)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "ghost_block"})))
      .register();
   public static final BlockEntry<CopycatHalfLayerBlock> COPYCAT_HALF_LAYER = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_half_layer", CopycatHalfLayerBlock::new
                     )
                     .transform(CCBuilderTransformers.multiCopycat()))
                  .transform(FeatureToggle.register(FeatureCategory.MULTISTATES, FeatureCategory.STACKABLES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatMultiHalfLayerModelCore::new))))
            .loot(
               CCLootGen.build(CCLootGen.lootForLayers(CopycatHalfLayerBlock.NEGATIVE_LAYERS), CCLootGen.lootForLayers(CopycatHalfLayerBlock.POSITIVE_LAYERS))
            )
            .item()
            .onRegister(
               CopycatDescription.register(
                  CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.MULTI_STATE, CopycatCharacteristics.STACKABLE
               )
            ))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "half_layer"})))
      .register();
   public static final BlockEntry<CopycatVerticalHalfLayerBlock> COPYCAT_VERTICAL_HALF_LAYER = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_vertical_half_layer", CopycatVerticalHalfLayerBlock::new
                     )
                     .transform(CCBuilderTransformers.multiCopycat()))
                  .transform(FeatureToggle.register(FeatureCategory.MULTISTATES, FeatureCategory.STACKABLES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatVerticalMultiHalfLayerModelCore::new))))
            .loot(
               CCLootGen.build(CCLootGen.lootForLayers(CopycatHalfLayerBlock.POSITIVE_LAYERS), CCLootGen.lootForLayers(CopycatHalfLayerBlock.NEGATIVE_LAYERS))
            )
            .item()
            .onRegister(
               CopycatDescription.register(
                  CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.MULTI_STATE, CopycatCharacteristics.STACKABLE
               )
            ))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "vertical_half_layer"})))
      .register();
   public static final BlockEntry<CopycatStackedHalfLayerBlock> COPYCAT_STACKED_HALF_LAYER = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_stacked_half_layer", CopycatStackedHalfLayerBlock::new
                     )
                     .transform(CCBuilderTransformers.multiCopycat()))
                  .transform(FeatureToggle.register(FeatureCategory.MULTISTATES, FeatureCategory.STACKABLES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatStackedMultiHalfLayerModelCore::new))))
            .loot(
               CCLootGen.build(CCLootGen.lootForLayers(CopycatHalfLayerBlock.POSITIVE_LAYERS), CCLootGen.lootForLayers(CopycatHalfLayerBlock.NEGATIVE_LAYERS))
            )
            .item()
            .onRegister(
               CopycatDescription.register(
                  CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.MULTI_STATE, CopycatCharacteristics.STACKABLE
               )
            ))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "stacked_half_layer"})))
      .register();
   public static final BlockEntry<CopycatHalfPanelBlock> COPYCAT_HALF_PANEL = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_half_panel", CopycatHalfPanelBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatHalfPanelModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "half_panel"})))
      .register();
   public static final BlockEntry<CopycatLadderBlock> COPYCAT_LADDER = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_ladder", CopycatLadderBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false))
                  .tag(new TagKey[]{BlockTags.CLIMBABLE})
                  .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatLadderModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "ladder"})))
      .register();
   public static final BlockEntry<CopycatLayerBlock> COPYCAT_LAYER = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_layer", CopycatLayerBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register(FeatureCategory.STACKABLES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatLayerModelCore::new))))
            .loot(CCLootGen.build(CCLootGen.lootForLayers()))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.STACKABLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "layer"})))
      .register();
   public static final BlockEntry<CopycatPressurePlateBlock> COPYCAT_WOODEN_PRESSURE_PLATE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_wooden_pressure_plate", p -> new CopycatPressurePlateBlock(BlockSetType.OAK, p)
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false).noCollission())
                  .tag(new TagKey[]{BlockTags.PRESSURE_PLATES})
                  .tag(new TagKey[]{BlockTags.WOODEN_PRESSURE_PLATES})
                  .transform(FeatureToggle.register(FeatureCategory.REDSTONE, FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatPressurePlateModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "pressure_plate"})))
      .register();
   public static final BlockEntry<CopycatPressurePlateBlock> COPYCAT_STONE_PRESSURE_PLATE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_stone_pressure_plate", p -> new CopycatPressurePlateBlock(BlockSetType.STONE, p)
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false).noCollission())
                  .tag(new TagKey[]{BlockTags.PRESSURE_PLATES})
                  .tag(new TagKey[]{BlockTags.STONE_PRESSURE_PLATES})
                  .transform(FeatureToggle.register(FeatureCategory.REDSTONE, FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatPressurePlateModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "pressure_plate"})))
      .register();
   public static final BlockEntry<CopycatWeightedPressurePlate> COPYCAT_HEAVY_WEIGHTED_PRESSURE_PLATE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_heavy_weighted_pressure_plate", p -> new CopycatWeightedPressurePlate(150, BlockSetType.IRON, p)
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false).noCollission())
                  .tag(new TagKey[]{BlockTags.PRESSURE_PLATES})
                  .transform(FeatureToggle.register(FeatureCategory.REDSTONE, FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatPressurePlateModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "pressure_plate"})))
      .register();
   public static final BlockEntry<CopycatWeightedPressurePlate> COPYCAT_LIGHT_WEIGHTED_PRESSURE_PLATE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_light_weighted_pressure_plate", p -> new CopycatWeightedPressurePlate(15, BlockSetType.GOLD, p)
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false).noCollission())
                  .tag(new TagKey[]{BlockTags.PRESSURE_PLATES})
                  .transform(FeatureToggle.register(FeatureCategory.REDSTONE, FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatPressurePlateModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "pressure_plate"})))
      .register();
   public static final BlockEntry<CopycatSlabBlock> COPYCAT_SLAB = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_slab", CopycatSlabBlock::new
                     )
                     .transform(CCBuilderTransformers.multiCopycat()))
                  .tag(new TagKey[]{BlockTags.SLABS})
                  .transform(FeatureToggle.register(FeatureCategory.MULTISTATES)))
               .loot((lt, block) -> lt.add(block, lt.createSlabItemTable(block)))
               .onRegister(onClient(() -> CreateRegistrate.blockModel(() -> model -> CopycatModelCore.createModel(model, new CopycatMultiSlabModelCore())))))
            .item()
            .tag(new TagKey[]{CCTags.Items.COPYCAT_SLAB.tag})
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.MULTI_STATE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "slab"})))
      .register();
   public static final BlockEntry<CopycatSliceBlock> COPYCAT_SLICE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_slice", CopycatSliceBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register(FeatureCategory.STACKABLES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatSliceModelCore::new))))
            .loot(CCLootGen.build(CCLootGen.lootForLayers()))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.STACKABLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "slice"})))
      .register();
   public static final BlockEntry<CopycatCornerSliceBlock> COPYCAT_CORNER_SLICE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_corner_slice", CopycatCornerSliceBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register(FeatureCategory.STACKABLES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatCornerSliceModelCore::new))))
            .loot(CCLootGen.build(CCLootGen.lootForLayers()))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.STACKABLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "corner_slice"})))
      .register();
   public static final BlockEntry<CopycatStairsBlock> COPYCAT_STAIRS = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_stairs", CopycatStairsBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .tag(new TagKey[]{BlockTags.STAIRS})
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatStairsModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .tag(new TagKey[]{CCTags.Items.COPYCAT_STAIRS.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "stairs"})))
      .register();
   public static final BlockEntry<CopycatVerticalStairBlock> COPYCAT_VERTICAL_STAIRS = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_vertical_stairs", CopycatVerticalStairBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .tag(new TagKey[]{BlockTags.STAIRS})
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatVerticalStairsModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .tag(new TagKey[]{CCTags.Items.COPYCAT_STAIRS.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "vertical_stairs"})))
      .register();
   public static final BlockEntry<CopycatTrapdoorBlock> COPYCAT_TRAPDOOR = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_trapdoor", p -> new CopycatTrapdoorBlock(BlockSetType.OAK, p)
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false))
                  .tag(new TagKey[]{BlockTags.TRAPDOORS})
                  .tag(new TagKey[]{BlockTags.WOODEN_TRAPDOORS})
                  .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatTrapdoorModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .tag(new TagKey[]{ItemTags.TRAPDOORS})
         .tag(new TagKey[]{ItemTags.WOODEN_TRAPDOORS})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "trapdoor"})))
      .register();
   public static final BlockEntry<CopycatTrapdoorBlock> COPYCAT_IRON_TRAPDOOR = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_iron_trapdoor", p -> new CopycatTrapdoorBlock(BlockSetType.IRON, p)
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false))
                  .tag(new TagKey[]{BlockTags.TRAPDOORS})
                  .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatTrapdoorModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .tag(new TagKey[]{ItemTags.TRAPDOORS})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "trapdoor"})))
      .register();
   public static final BlockEntry<CopycatVerticalSliceBlock> COPYCAT_VERTICAL_SLICE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_vertical_slice", CopycatVerticalSliceBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register(FeatureCategory.STACKABLES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatVerticalSliceModelCore::new))))
            .loot(CCLootGen.build(CCLootGen.lootForLayers()))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.STACKABLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "vertical_slice"})))
      .register();
   public static final BlockEntry<CopycatVerticalStepBlock> COPYCAT_VERTICAL_STEP = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_vertical_step", CopycatVerticalStepBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatVerticalStepModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .tag(new TagKey[]{CCTags.Items.COPYCAT_VERTICAL_STEP.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "vertical_step"})))
      .register();
   public static final BlockEntry<CopycatWallBlock> COPYCAT_WALL = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_wall", CopycatWallBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .properties(Properties::forceSolidOn)
                  .tag(new TagKey[]{BlockTags.WALLS})
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatWallModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .tag(new TagKey[]{CCTags.Items.COPYCAT_WALL.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "wall"})))
      .register();
   public static final BlockEntry<CopycatSlopeBlock> COPYCAT_SLOPE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_slope", CopycatSlopeBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register(FeatureCategory.SLOPES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatSlopeModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "slope"})))
      .register();
   public static final BlockEntry<CopycatVerticalSlopeBlock> COPYCAT_VERTICAL_SLOPE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_vertical_slope", CopycatVerticalSlopeBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register(FeatureCategory.SLOPES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatVerticalSlopeModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "vertical_slope"})))
      .register();
   public static final BlockEntry<CopycatSlopeLayerBlock> COPYCAT_SLOPE_LAYER = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_slope_layer", CopycatSlopeLayerBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register(FeatureCategory.SLOPES, FeatureCategory.STACKABLES)))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatSlopeLayerModelCore::new))))
            .loot(CCLootGen.build(CCLootGen.lootForLayers()))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.STACKABLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "slope_layer"})))
      .register();
   public static final BlockEntry<CopycatShaftBlock> COPYCAT_SHAFT = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                           "copycat_shaft", CopycatShaftBlock::new
                        )
                        .transform(CCBuilderTransformers.copycat()))
                     .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL, FeatureCategory.CREATE)))
                  .transform(CStress.setNoImpact()))
               .onRegister(
                  onClient(() -> CCCustomModels.createBlockModel(BracketedKineticBlockModel::new, () -> CopycatModelCore.kinetic(new CopycatShaftModelCore())))
               ))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "shaft"})))
      .register();
   public static final BlockEntry<CopycatCogWheelBlock> COPYCAT_COGWHEEL = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                           "copycat_cogwheel", CopycatCogWheelBlock::small
                        )
                        .transform(CCBuilderTransformers.copycat()))
                     .transform(FeatureToggle.register(FeatureCategory.MULTISTATES, FeatureCategory.FUNCTIONAL, FeatureCategory.CREATE)))
                  .transform(CStress.setNoImpact()))
               .onRegister(
                  onClient(
                     () -> CCCustomModels.createBlockModel(
                        BracketedKineticBlockModel::new, () -> CopycatModelCore.kinetic(new CopycatShaftModelCore(), new CopycatCogWheelModelCore())
                     )
                  )
               ))
            .item(CogwheelBlockItem::new)
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.MULTI_STATE, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "cogwheel"})))
      .register();
   public static final BlockEntry<CopycatCogWheelBlock> COPYCAT_LARGE_COGWHEEL = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                           "copycat_large_cogwheel", CopycatCogWheelBlock::large
                        )
                        .transform(CCBuilderTransformers.copycat()))
                     .transform(FeatureToggle.register(FeatureCategory.MULTISTATES, FeatureCategory.FUNCTIONAL, FeatureCategory.CREATE)))
                  .transform(CStress.setNoImpact()))
               .onRegister(
                  onClient(
                     () -> CCCustomModels.createBlockModel(
                        BracketedKineticBlockModel::new, () -> CopycatModelCore.kinetic(new CopycatShaftModelCore(), new CopycatLargeCogWheelModelCore())
                     )
                  )
               ))
            .item(CogwheelBlockItem::new)
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.MULTI_STATE, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "large_cogwheel"})))
      .register();
   public static final BlockEntry<CopycatFluidPipeBlock> COPYCAT_FLUID_PIPE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_fluid_pipe", CopycatFluidPipeBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL, FeatureCategory.CREATE)))
               .onRegister(
                  onClient(() -> CreateRegistrate.blockModel(() -> model -> CCCustomModels.getFluidPipeModel(model, new CopycatFluidPipeModelCore(), false)))
               ))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "fluid_pipe"})))
      .register();
   public static final BlockEntry<CopycatGlassFluidPipeBlock> COPYCAT_GLASS_FLUID_PIPE = ((BlockBuilder)((BlockBuilder)REGISTRATE.block(
               "copycat_glass_fluid_pipe", CopycatGlassFluidPipeBlock::new
            )
            .transform(CCBuilderTransformers.copycat()))
         .blockstate(CCBlockStateGen::glassPipe)
         .onRegister(
            onClient(() -> CreateRegistrate.blockModel(() -> model -> CCCustomModels.getFluidPipeModel(model, new CopycatStraightPipeModelCore(), false)))
         ))
      .loot((p, b) -> p.dropOther(b, (ItemLike)COPYCAT_FLUID_PIPE.get()))
      .register();
   public static final BlockEntry<CopycatDoorBlock> COPYCAT_DOOR = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                              "copycat_door", p -> new CopycatDoorBlock(BlockSetType.OAK, p)
                           )
                           .transform(CCBuilderTransformers.copycat()))
                        .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL)))
                     .onRegister(MovingInteractionBehaviour.interactionBehaviour(new DoorMovingInteraction())))
                  .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatDoorModelCore::new))))
               .tag(new TagKey[]{BlockTags.DOORS})
               .tag(new TagKey[]{BlockTags.WOODEN_DOORS})
               .onRegister(b -> BlockMovementChecks.registerBrittleCheck(state -> state.getBlock() == b ? CheckResult.SUCCESS : CheckResult.PASS)))
            .loot((lr, block) -> lr.add(block, lr.createDoorTable(block)))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.FUNCTIONAL)))
         .tag(new TagKey[]{ItemTags.DOORS})
         .tag(new TagKey[]{AllItemTags.CONTRAPTION_CONTROLLED.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "door"})))
      .register();
   public static final BlockEntry<CopycatDoorBlock> COPYCAT_IRON_DOOR = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                              "copycat_iron_door", p -> new CopycatDoorBlock(BlockSetType.IRON, p)
                           )
                           .transform(CCBuilderTransformers.copycat()))
                        .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL)))
                     .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatDoorModelCore::new))))
                  .onRegister(MovingInteractionBehaviour.interactionBehaviour(new DoorMovingInteraction())))
               .onRegister(b -> BlockMovementChecks.registerBrittleCheck(state -> state.getBlock() == b ? CheckResult.SUCCESS : CheckResult.PASS)))
            .tag(new TagKey[]{BlockTags.DOORS})
            .loot((lr, block) -> lr.add(block, lr.createDoorTable(block)))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.FUNCTIONAL)))
         .tag(new TagKey[]{ItemTags.DOORS})
         .tag(new TagKey[]{AllItemTags.CONTRAPTION_CONTROLLED.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "door"})))
      .register();
   public static final BlockEntry<CopycatPaneBlock> COPYCAT_PANE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_pane", CopycatPaneBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatPaneModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "pane"})))
      .register();
   public static final BlockEntry<CopycatSlidingDoorBlock> COPYCAT_SLIDING_DOOR = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                                 "copycat_sliding_door", p -> CopycatSlidingDoorBlock.metal(p, false)
                              )
                              .transform(CCBuilderTransformers.copycat()))
                           .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL)))
                        .onRegister(onClient(() -> CCCustomModels.createBlockModel(() -> new CopycatSlidingDoorModelCore(false)))))
                     .onRegister(MovingInteractionBehaviour.interactionBehaviour(new DoorMovingInteraction())))
                  .onRegister(MovementBehaviour.movementBehaviour(new SlidingDoorMovementBehaviour())))
               .tag(new TagKey[]{BlockTags.DOORS})
               .tag(new TagKey[]{BlockTags.WOODEN_DOORS})
               .tag(new TagKey[]{AllBlockTags.NON_DOUBLE_DOOR.tag})
               .onRegister(b -> BlockMovementChecks.registerBrittleCheck(state -> state.getBlock() == b ? CheckResult.SUCCESS : CheckResult.PASS)))
            .loot((lr, block) -> lr.add(block, lr.createDoorTable(block)))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.FUNCTIONAL)))
         .tag(new TagKey[]{ItemTags.DOORS})
         .tag(new TagKey[]{AllItemTags.CONTRAPTION_CONTROLLED.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "sliding_door"})))
      .register();
   public static final BlockEntry<CopycatSlidingDoorBlock> COPYCAT_FOLDING_DOOR = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                                 "copycat_folding_door", p -> CopycatSlidingDoorBlock.metal(p, true)
                              )
                              .transform(CCBuilderTransformers.copycat()))
                           .transform(FeatureToggle.register(FeatureCategory.FUNCTIONAL)))
                        .onRegister(onClient(() -> CCCustomModels.createBlockModel(() -> new CopycatFoldingDoorModelCore(false, false)))))
                     .onRegister(MovingInteractionBehaviour.interactionBehaviour(new DoorMovingInteraction())))
                  .onRegister(MovementBehaviour.movementBehaviour(new SlidingDoorMovementBehaviour())))
               .tag(new TagKey[]{BlockTags.DOORS})
               .tag(new TagKey[]{BlockTags.WOODEN_DOORS})
               .tag(new TagKey[]{AllBlockTags.NON_DOUBLE_DOOR.tag})
               .onRegister(b -> BlockMovementChecks.registerBrittleCheck(state -> state.getBlock() == b ? CheckResult.SUCCESS : CheckResult.PASS)))
            .loot((lr, block) -> lr.add(block, lr.createDoorTable(block)))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.FUNCTIONAL)))
         .tag(new TagKey[]{ItemTags.DOORS})
         .tag(new TagKey[]{AllItemTags.CONTRAPTION_CONTROLLED.tag})
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "folding_door"})))
      .register();
   public static final BlockEntry<CopycatFlatPaneBlock> COPYCAT_FLAT_PANE = ((BlockBuilder)((ItemBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "copycat_flat_pane", CopycatFlatPaneBlock::new
                     )
                     .transform(CCBuilderTransformers.copycat()))
                  .transform(FeatureToggle.register()))
               .onRegister(onClient(() -> CCCustomModels.createBlockModel(CopycatFlatPaneModelCore::new))))
            .item()
            .onRegister(CopycatDescription.register(CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE)))
         .transform(ModelGen.customItemModel(new String[]{"copycat_base", "flat_pane"})))
      .register();

   @ExpectPlatform
   @Transformed
   public static void getWrappedBlockState(DataGenContext<Block, ? extends Block> c, RegistrateBlockstateProvider p, String name) {
      CCBlocksImpl.getWrappedBlockState(c, p, name);
   }

   public static <T> NonNullConsumer<? super T> onClient(Supplier<NonNullConsumer<? super T>> supplier) {
      return Platform.Environment.CLIENT.getIfCurrent(supplier, b -> {});
   }

   public static void register() {
   }

   public static Set<RegistryEntry<Block, Block>> getAllRegisteredBlocks() {
      return new HashSet<>(REGISTRATE.getAll(BuiltInRegistries.BLOCK.key()));
   }

   public static Set<RegistryEntry<Block, Block>> getAllRegisteredBlocksWithoutWrapped() {
      return new HashSet<RegistryEntry>(REGISTRATE.getAll(BuiltInRegistries.BLOCK.key()))
         .stream()
         .filter(entry -> !entry.getId().getPath().startsWith("wrapped"))
         .collect(Collectors.toSet());
   }

   public static Set<RegistryEntry<Block, Block>> getAllRegisteredMultiStateBlocks() {
      return new HashSet<RegistryEntry>(REGISTRATE.getAll(BuiltInRegistries.BLOCK.key()))
         .stream()
         .filter(entry -> entry.get() instanceof IMultiStateCopycatBlock)
         .collect(Collectors.toSet());
   }
}
