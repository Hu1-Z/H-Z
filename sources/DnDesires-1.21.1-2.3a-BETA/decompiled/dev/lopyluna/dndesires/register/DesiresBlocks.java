package dev.lopyluna.dndesires.register;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDisplaySources;
import com.simibubi.create.AllItems;
import com.simibubi.create.Create;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;
import com.simibubi.create.foundation.block.DyedBlockList;
import com.simibubi.create.foundation.block.ItemUseOverrides;
import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.BlockStateGen;
import com.simibubi.create.foundation.data.BuilderTransformers;
import com.simibubi.create.foundation.data.ModelGen;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.entry.BlockEntry;
import dev.lopyluna.dndesires.DnDesires;
import dev.lopyluna.dndesires.content.blocks.FanSailBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.cog_crank.CogCrankBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.cog_crank.CogCrankItem;
import dev.lopyluna.dndesires.content.blocks.kinetics.creative_gear_motor.CreativeGearMotorBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.golden_mixer.GoldenMixerBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.hydraulic_press.HydraulicPressBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.industrial_fan.IndustrialFanBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.inverse_gearshift.InverseGearshiftBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.multimeter.MultiMeterBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.multimeter.MultiMeterGen;
import dev.lopyluna.dndesires.content.blocks.kinetics.omni_gearbox.OmniGearboxBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.omni_speed_controller.OmniSpeedControllerBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.spud_sentry.SpudSentryBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine.StirlingEngineBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine.flywheel.PoweredFlywheelBlock;
import dev.lopyluna.dndesires.content.blocks.logistics.bore_block.BoreBlock;
import dev.lopyluna.dndesires.content.blocks.logistics.bore_block.BoreBlockMovementBehavior;
import dev.lopyluna.dndesires.content.blocks.logistics.fluid_gauge.FluidGaugeBlock;
import dev.lopyluna.dndesires.content.blocks.logistics.fluid_hatch.FluidHatchBlock;
import dev.lopyluna.dndesires.content.blocks.logistics.roll_table.RollTableBlock;
import dev.lopyluna.dndesires.content.blocks.logistics.smart_hopper.SmartHopperBlock;
import dev.lopyluna.dndesires.content.configs.server.kinetics.DStress;
import dev.lopyluna.dndesires.register.client.DesiresSpriteShifts;
import java.util.function.Function;
import net.createmod.catnip.data.Iterate;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.util.DeferredSoundType;

public class DesiresBlocks {
   public static final BlockEntry<CasingBlock> OVERBURDEN_CASING = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("overburden_casing", CasingBlock::new)
            .transform(BuilderTransformers.casing(() -> DesiresSpriteShifts.omni("overburden_casing"))))
         .properties(p -> p.mapColor(MapColor.TERRACOTTA_LIGHT_BLUE).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK))
         .recipe(
            (c, p) -> {
               ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)AllBlocks.STOCK_LINK.get(), 1)
                  .pattern("A")
                  .pattern("B")
                  .define('A', AllItems.TRANSMITTER)
                  .define('B', (ItemLike)c.get())
                  .unlockedBy("has_transmitter", RegistrateRecipeProvider.has(AllItems.TRANSMITTER))
                  .save(p, DnDesires.loc("crafting/transmitter"));
               ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)AllBlocks.PACKAGE_FROGPORT.get(), 1)
                  .pattern("A")
                  .pattern("B")
                  .pattern("C")
                  .define('A', Items.SLIME_BALL)
                  .define('B', (ItemLike)c.get())
                  .define('C', AllItems.ANDESITE_ALLOY)
                  .unlockedBy("has_vault", RegistrateRecipeProvider.has(AllBlocks.ITEM_VAULT))
                  .save(p, DnDesires.loc("crafting/frogport"));
            }
         )
         .transform(TagGen.pickaxeOnly()))
      .register();
   public static final BlockEntry<CasingBlock> INDUSTRIAL_CASING = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("industrial_casing", CasingBlock::new)
            .transform(BuilderTransformers.casing(() -> DesiresSpriteShifts.omni("industrial_casing"))))
         .properties(p -> p.mapColor(MapColor.TERRACOTTA_CYAN).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK))
         .transform(TagGen.pickaxeOnly()))
      .register();
   public static final BlockEntry<IndustrialFanBlock> INDUSTRIAL_FAN = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
                  .block("industrial_fan", IndustrialFanBlock::new)
                  .initialProperties(SharedProperties::stone)
                  .addLayer(() -> RenderType::cutoutMipped)
                  .properties(p -> p.noOcclusion().mapColor(MapColor.TERRACOTTA_CYAN).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK))
                  .blockstate(BlockStateGen.directionalBlockProvider(true))
                  .transform(TagGen.pickaxeOnly()))
               .transform(DStress.setImpact(4.0)))
            .transform(DStress.setCapacity(16.0)))
         .recipe(
            (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
               .pattern("C")
               .pattern("I")
               .pattern("P")
               .define('P', (ItemLike)AllItems.PROPELLER.get())
               .define('C', (ItemLike)AllBlocks.COGWHEEL.get())
               .define('I', (ItemLike)INDUSTRIAL_CASING.get())
               .unlockedBy("has_casing", RegistrateRecipeProvider.has((ItemLike)INDUSTRIAL_CASING.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<CogCrankBlock> COG_CRANK = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
                     .block("cog_crank", CogCrankBlock::small)
                     .initialProperties(SharedProperties::stone)
                     .properties(p -> p.sound(SoundType.WOOD).mapColor(MapColor.DIRT))
                     .transform(TagGen.axeOrPickaxe()))
                  .blockstate(BlockStateGen.axisBlockProvider(true))
                  .transform(DStress.setCapacity(8.0)))
               .onRegister(BlockStressValues.setGeneratorSpeed(32)))
            .tag(new TagKey[]{AllBlockTags.BRITTLE.tag})
            .recipe(
               (c, p) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 1)
                  .requires((ItemLike)AllBlocks.HAND_CRANK.get())
                  .requires((ItemLike)AllBlocks.COGWHEEL.get())
                  .unlockedBy("has_cog", RegistrateRecipeProvider.has((ItemLike)AllBlocks.COGWHEEL.get()))
                  .save(p, DnDesires.loc("crafting/cog_crank"))
            )
            .onRegister(ItemUseOverrides::addBlock))
         .item(CogCrankItem::new)
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<CogCrankBlock> LARGE_COG_CRANK = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
                     .block("large_cog_crank", CogCrankBlock::large)
                     .initialProperties(SharedProperties::wooden)
                     .properties(p -> p.mapColor(MapColor.PODZOL))
                     .transform(TagGen.axeOrPickaxe()))
                  .blockstate(BlockStateGen.axisBlockProvider(true))
                  .transform(DStress.setCapacity(8.0)))
               .onRegister(BlockStressValues.setGeneratorSpeed(16)))
            .tag(new TagKey[]{AllBlockTags.BRITTLE.tag})
            .recipe(
               (c, p) -> {
                  ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 1)
                     .requires((ItemLike)AllBlocks.HAND_CRANK.get())
                     .requires((ItemLike)AllBlocks.LARGE_COGWHEEL.get())
                     .unlockedBy("has_cog", RegistrateRecipeProvider.has((ItemLike)AllBlocks.COGWHEEL.get()))
                     .save(p, DnDesires.loc("crafting/large_cog_crank"));
                  ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 1)
                     .requires((ItemLike)COG_CRANK.get())
                     .requires(ItemTags.PLANKS)
                     .unlockedBy("has_cog", RegistrateRecipeProvider.has((ItemLike)AllBlocks.COGWHEEL.get()))
                     .save(p, DnDesires.loc("crafting/cog_crank_to_large"));
               }
            )
            .onRegister(ItemUseOverrides::addBlock))
         .item(CogCrankItem::new)
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<MultiMeterBlock> MULTIMETER = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
                     .block("multimeter", MultiMeterBlock::new)
                     .initialProperties(SharedProperties::wooden)
                     .properties(p -> p.mapColor(MapColor.PODZOL))
                     .transform(TagGen.axeOrPickaxe()))
                  .transform(DStress.setNoImpact()))
               .blockstate(new MultiMeterGen()::generate)
               .transform(DisplaySource.displaySource(AllDisplaySources.KINETIC_SPEED)))
            .transform(DisplaySource.displaySource(AllDisplaySources.KINETIC_STRESS)))
         .recipe(
            (c, p) -> {
               ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 2)
                  .requires(AllBlocks.STRESSOMETER)
                  .requires(AllBlocks.SPEEDOMETER)
                  .unlockedBy("has_compass", RegistrateRecipeProvider.has(Items.COMPASS))
                  .save(p, DnDesires.loc("crafting/" + c.getName()));
               ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)AllBlocks.STRESSOMETER.get(), 2)
                  .requires(AllBlocks.STRESSOMETER)
                  .requires((ItemLike)c.get())
                  .unlockedBy("has_compass", RegistrateRecipeProvider.has(Items.COMPASS))
                  .save(p, DnDesires.loc("crafting/" + c.getName() + "_stress"));
               ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)AllBlocks.SPEEDOMETER.get(), 2)
                  .requires(AllBlocks.SPEEDOMETER)
                  .requires((ItemLike)c.get())
                  .unlockedBy("has_compass", RegistrateRecipeProvider.has(Items.COMPASS))
                  .save(p, DnDesires.loc("crafting/" + c.getName() + "_speed"));
            }
         )
         .item()
         .transform(ModelGen.customItemModel(new String[]{"gauge", "_", "item"})))
      .register();
   public static final BlockEntry<SmartHopperBlock> SMART_HOPPER = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("smart_hopper", SmartHopperBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK))
            .transform(TagGen.pickaxeOnly()))
         .addLayer(() -> RenderType::cutoutMipped)
         .blockstate(
            (c, p) -> {
               for (Direction dir : Iterate.directions) {
                  if (dir != Direction.UP) {
                     String suffix = getHopperSuffix(dir);
                     suffix = !suffix.isEmpty() ? "_" + suffix : suffix;
                     ((BlockModelBuilder)p.models()
                           .withExistingParent("block/smart_hopper/block_powered" + suffix, p.modLoc("block/smart_hopper/block" + suffix)))
                        .texture("1", p.modLoc("block/smart_hopper_powered"));
                  }
               }

               p.getVariantBuilder((Block)c.get())
                  .forAllStates(
                     state -> {
                        Function<BlockState, ModelFile> modelFunc = s -> AssetLookup.partialBaseModel(
                           c,
                           p,
                           new String[]{s.getValue(SmartHopperBlock.POWERED) ? "powered" : "", getHopperSuffix((Direction)s.getValue(SmartHopperBlock.FACING))}
                        );
                        return ConfiguredModel.builder().modelFile(modelFunc.apply(state)).build();
                     }
                  );
            }
         )
         .recipe(
            (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
               .pattern("A")
               .pattern("B")
               .pattern("C")
               .define('A', DesiresTags.commonItemTag("plates/brass"))
               .define('B', Items.HOPPER)
               .define('C', (ItemLike)AllItems.ELECTRON_TUBE.get())
               .unlockedBy("has_hopper", RegistrateRecipeProvider.has(Items.HOPPER))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .item()
         .transform(ModelGen.customItemModel(new String[]{"_", "block"})))
      .register();
   public static final BlockEntry<CreativeGearMotorBlock> CREATIVE_GEAR_MOTOR = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
                  .block("creative_gear_motor", CreativeGearMotorBlock::new)
                  .initialProperties(SharedProperties::stone)
                  .properties(p -> p.mapColor(MapColor.COLOR_PURPLE).forceSolidOn())
                  .tag(new TagKey[]{AllBlockTags.SAFE_NBT.tag})
                  .transform(TagGen.pickaxeOnly()))
               .blockstate(BlockStateGen.directionalBlockProviderIgnoresWaterlogged(true))
               .transform(DStress.setCapacity(16384.0)))
            .onRegister(BlockStressValues.setGeneratorSpeed(256, true)))
         .item()
         .properties(p -> p.rarity(Rarity.EPIC))
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<FluidGaugeBlock> FLUID_GAUGE = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("fluid_gauge", FluidGaugeBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_ORANGE).sound(SoundType.COPPER))
            .transform(TagGen.pickaxeOnly()))
         .addLayer(() -> RenderType::cutoutMipped)
         .blockstate((c, p) -> p.horizontalBlock((Block)c.get(), s -> AssetLookup.partialBaseModel(c, p, new String[0])))
         .item()
         .recipe(
            (c, p) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 1)
               .requires(Items.COPPER_INGOT)
               .requires(Items.COMPASS)
               .unlockedBy("has_copper", RegistrateRecipeProvider.has(Items.COPPER_INGOT))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .transform(ModelGen.customItemModel(new String[]{"_", "block"})))
      .register();
   public static final BlockEntry<FluidHatchBlock> FLUID_HATCH = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("fluid_hatch", FluidHatchBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_ORANGE).sound(SoundType.COPPER))
            .transform(TagGen.pickaxeOnly()))
         .addLayer(() -> RenderType::cutoutMipped)
         .blockstate(
            (c, p) -> p.horizontalBlock(
               (Block)c.get(), s -> AssetLookup.partialBaseModel(c, p, new String[]{s.getValue(FluidHatchBlock.OPEN) ? "open" : "closed"})
            )
         )
         .item()
         .recipe(
            (c, p) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 1)
               .requires((ItemLike)AllItems.ANDESITE_ALLOY.get())
               .requires(Items.COPPER_TRAPDOOR)
               .unlockedBy("has_andesite_alloy", RegistrateRecipeProvider.has((ItemLike)AllItems.ANDESITE_ALLOY.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .transform(ModelGen.customItemModel(new String[]{"_", "block_closed"})))
      .register();
   public static final BlockEntry<OmniGearboxBlock> OMNI_GEARBOX = ((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
               .block("omni_gearbox", OmniGearboxBlock::new)
               .initialProperties(SharedProperties::stone)
               .properties(p -> p.lightLevel($ -> 2).noOcclusion().mapColor(MapColor.TERRACOTTA_CYAN))
               .transform(DStress.setNoImpact()))
            .transform(TagGen.axeOrPickaxe()))
         .blockstate((c, p) -> BlockStateGen.simpleBlock(c, p, $ -> AssetLookup.partialBaseModel(c, p, new String[0])))
         .item()
         .recipe(
            (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 2)
               .pattern(" V ")
               .pattern("HCH")
               .pattern(" V ")
               .define('V', (ItemLike)AllItems.VERTICAL_GEARBOX.get())
               .define('H', (ItemLike)AllBlocks.GEARBOX.get())
               .define('C', (ItemLike)AllBlocks.BRASS_CASING.get())
               .unlockedBy("has_casing", RegistrateRecipeProvider.has((ItemLike)AllBlocks.BRASS_CASING.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<OmniSpeedControllerBlock> OMNI_SPEED_CONTROLLER = ((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
               .block("omni_speed_controller", OmniSpeedControllerBlock::new)
               .initialProperties(SharedProperties::stone)
               .properties(p -> p.noOcclusion().mapColor(MapColor.TERRACOTTA_BROWN))
               .addLayer(() -> RenderType::cutoutMipped)
               .transform(DStress.setNoImpact()))
            .transform(TagGen.axeOrPickaxe()))
         .blockstate(BlockStateGen.axisBlockProvider(true))
         .recipe(
            (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
               .pattern("CBC")
               .define('C', (ItemLike)AllBlocks.LARGE_COGWHEEL.get())
               .define('B', (ItemLike)AllBlocks.ROTATION_SPEED_CONTROLLER.get())
               .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<InverseGearshiftBlock> INVERSE_GEARSHIFT = ((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
               .block("inverse_gearshift", InverseGearshiftBlock::new)
               .initialProperties(SharedProperties::stone)
               .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
               .addLayer(() -> RenderType::cutoutMipped)
               .transform(DStress.setNoImpact()))
            .transform(TagGen.axeOrPickaxe()))
         .blockstate(BlockStateGen.axisBlockProvider(true))
         .recipe(
            (c, p) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 1)
               .requires((ItemLike)AllBlocks.COGWHEEL.get())
               .requires((ItemLike)AllBlocks.ANDESITE_CASING.get())
               .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<RollTableBlock> ROLL_TABLE = ((BlockBuilder)DnDesires.REG
         .block("roll_table", RollTableBlock::new)
         .initialProperties(SharedProperties::netheriteMetal)
         .transform(TagGen.pickaxeOnly()))
      .recipe(
         (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
            .pattern("A")
            .pattern("B")
            .define('A', DesiresTags.commonItemTag("plates/iron"))
            .define('B', (ItemLike)AllBlocks.DEPOT.get())
            .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
            .save(p, DnDesires.loc("crafting/" + c.getName()))
      )
      .blockstate((c, p) -> p.simpleBlock((Block)c.get(), AssetLookup.standardModel(c, p)))
      .simpleItem()
      .register();
   public static final BlockEntry<SpudSentryBlock> SPUD_SENTRY = ((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
               .block("spud_sentry", SpudSentryBlock::new)
               .initialProperties(SharedProperties::copperMetal)
               .properties(p -> p.noOcclusion().mapColor(MapColor.COLOR_ORANGE))
               .transform(TagGen.pickaxeOnly()))
            .transform(DStress.setImpact(16.0)))
         .recipe(
            (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
               .pattern("AII")
               .pattern("P  ")
               .pattern("BC ")
               .define('C', (ItemLike)AllBlocks.COPPER_CASING.get())
               .define('P', (ItemLike)AllItems.POTATO_CANNON.get())
               .define('A', (ItemLike)AllItems.ANDESITE_ALLOY.get())
               .define('B', Items.COPPER_BLOCK)
               .define('I', Items.COPPER_INGOT)
               .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .blockstate((c, p) -> p.simpleBlock((Block)c.getEntry(), AssetLookup.partialBaseModel(c, p, new String[0])))
         .addLayer(() -> RenderType::cutoutMipped)
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<HydraulicPressBlock> HYDRAULIC_PRESS = ((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
               .block("hydraulic_press", HydraulicPressBlock::new)
               .initialProperties(SharedProperties::copperMetal)
               .properties(p -> p.noOcclusion().mapColor(MapColor.COLOR_ORANGE))
               .transform(TagGen.pickaxeOnly()))
            .transform(DStress.setImpact(16.0)))
         .recipe(
            (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
               .pattern("A")
               .pattern("B")
               .pattern("C")
               .define('A', (ItemLike)AllBlocks.FLUID_TANK.get())
               .define('B', (ItemLike)AllBlocks.MECHANICAL_PRESS.get())
               .define('C', Items.COPPER_BLOCK)
               .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .blockstate(BlockStateGen.horizontalBlockProvider(true))
         .addLayer(() -> RenderType::cutoutMipped)
         .item(AssemblyOperatorBlockItem::new)
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<GoldenMixerBlock> GOLDEN_MIXER = ((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
               .block("gold_mixer", GoldenMixerBlock::new)
               .initialProperties(SharedProperties::stone)
               .properties(p -> p.noOcclusion().mapColor(MapColor.STONE))
               .transform(TagGen.axeOrPickaxe()))
            .blockstate((c, p) -> p.simpleBlock((Block)c.getEntry(), AssetLookup.partialBaseModel(c, p, new String[0])))
            .addLayer(() -> RenderType::cutoutMipped)
            .transform(DStress.setImpact(8.0)))
         .recipe(
            (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
               .pattern("A")
               .pattern("B")
               .pattern("C")
               .define('A', (ItemLike)AllItems.PRECISION_MECHANISM.get())
               .define('B', (ItemLike)AllBlocks.BRASS_CASING.get())
               .define('C', (ItemLike)DesiresItems.GOLDEN_WHISK.get())
               .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .item(AssemblyOperatorBlockItem::new)
         .transform(ModelGen.customItemModel()))
      .lang("Golden Mixer")
      .register();
   public static final BlockEntry<StirlingEngineBlock> STIRLING_ENGINE = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
                  .block("stirling_engine", StirlingEngineBlock::new)
                  .initialProperties(SharedProperties::softMetal)
                  .properties(p -> p.noOcclusion().mapColor(MapColor.TERRACOTTA_CYAN).forceSolidOn())
                  .transform(TagGen.pickaxeOnly()))
               .tag(new TagKey[]{AllBlockTags.BRITTLE.tag})
               .blockstate(BlockStateGen.horizontalBlockProvider(true))
               .transform(DStress.setCapacity(1024.0)))
            .recipe(
               (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
                  .pattern("A")
                  .pattern("B")
                  .pattern("C")
                  .define('A', DesiresTags.commonItemTag("plates/brass"))
                  .define('B', (ItemLike)AllItems.ANDESITE_ALLOY.get())
                  .define('C', DesiresTags.commonItemTag("storage_blocks/zinc"))
                  .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
                  .save(p, DnDesires.loc("crafting/" + c.getName()))
            )
            .onRegister(BlockStressValues.setGeneratorSpeed(32, true)))
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<PoweredFlywheelBlock> POWERED_FLYWHEEL = ((BlockBuilder)DnDesires.REG
         .block("powered_flywheel", PoweredFlywheelBlock::new)
         .initialProperties(SharedProperties::softMetal)
         .properties(p -> p.noOcclusion().mapColor(MapColor.TERRACOTTA_YELLOW).forceSolidOn())
         .transform(TagGen.pickaxeOnly()))
      .blockstate(BlockStateGen.horizontalBlockProvider(false))
      .loot((lt, block) -> lt.dropOther(block, (ItemLike)AllBlocks.FLYWHEEL.get()))
      .register();
   public static final TagKey<Item> ASPHALT_BLOCKS = DesiresTags.modItemTag("asphalts");
   public static final BlockEntry<Block> ASPHALT_BLOCK = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("asphalt", Block::new)
            .initialProperties(SharedProperties::stone)
            .properties(
               p -> p.destroyTime(1.25F)
                  .speedFactor(0.995F)
                  .jumpFactor(1.25F)
                  .friction(0.5F)
                  .mapColor(MapColor.COLOR_BLACK)
                  .sound(SoundType.POLISHED_DEEPSLATE)
            )
            .transform(TagGen.pickaxeOnly()))
         .tag(new TagKey[]{AllBlockTags.WRENCH_PICKUP.tag, DesiresTags.modBlockTag("asphalts")})
         .blockstate((c, p) -> {
            ModelFile model = p.cubeAll((Block)c.get());
            p.simpleBlockWithItem((Block)c.get(), model);
         })
         .item()
         .tag(new TagKey[]{ASPHALT_BLOCKS})
         .build())
      .register();
   public static final DyedBlockList<Block> DYED_ASPHALT_BLOCK = new DyedBlockList(
      color -> {
         String colorName = color.getSerializedName();
         return ((BlockBuilder)((BlockBuilder)DnDesires.REG
                  .block(colorName + "_asphalt", Block::new)
                  .initialProperties(SharedProperties::stone)
                  .properties(
                     p -> p.destroyTime(1.25F)
                        .speedFactor(0.995F)
                        .jumpFactor(1.25F)
                        .friction(0.5F)
                        .mapColor(color.getMapColor())
                        .sound(SoundType.POLISHED_DEEPSLATE)
                  )
                  .transform(TagGen.pickaxeOnly()))
               .recipe(
                  (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 8)
                     .pattern("AAA")
                     .pattern("ABA")
                     .pattern("AAA")
                     .define('A', ASPHALT_BLOCKS)
                     .define('B', color.getTag())
                     .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
                     .save(p, DnDesires.loc("crafting/" + c.getName()))
               )
               .tag(new TagKey[]{DesiresTags.BlockTags.DYED_BLOCKS.tag, AllBlockTags.WRENCH_PICKUP.tag, DesiresTags.modBlockTag("asphalts")})
               .blockstate(
                  (c, p) -> p.simpleBlockWithItem(
                     (Block)c.get(),
                     ((BlockModelBuilder)p.models().withExistingParent(colorName + "_asphalt", p.modLoc("block/asphalt")))
                        .texture("all", p.modLoc("block/asphalt/" + colorName))
                  )
               )
               .item()
               .tag(new TagKey[]{DesiresTags.ItemTags.DYED_BLOCKS.tag, ASPHALT_BLOCKS})
               .build())
            .register();
      }
   );
   public static final TagKey<Item> BORE_BLOCKS = DesiresTags.modItemTag("bore_blocks");
   public static final BlockEntry<BoreBlock> BORE_BLOCK = ((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
               .block("bore_block", BoreBlock::new)
               .initialProperties(SharedProperties::netheriteMetal)
               .properties(
                  p -> p.mapColor(MapColor.STONE)
                     .sound(
                        new DeferredSoundType(
                           0.9F,
                           1.25F,
                           () -> SoundEvents.NETHERITE_BLOCK_BREAK,
                           () -> SoundEvents.NETHERITE_BLOCK_STEP,
                           () -> SoundEvents.NETHERITE_BLOCK_PLACE,
                           () -> SoundEvents.NETHERITE_BLOCK_HIT,
                           () -> SoundEvents.NETHERITE_BLOCK_FALL
                        )
                     )
               )
               .onRegister(MovementBehaviour.movementBehaviour(new BoreBlockMovementBehavior())))
            .transform(TagGen.pickaxeOnly()))
         .recipe(
            (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 4)
               .pattern("AIA")
               .pattern("ICI")
               .pattern("AIA")
               .define('A', (ItemLike)AllItems.ANDESITE_ALLOY.get())
               .define('C', (ItemLike)AllBlocks.ANDESITE_ALLOY_BLOCK.get())
               .define('I', Items.IRON_INGOT)
               .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName()))
         )
         .blockstate((c, p) -> {
            ModelFile model = p.cubeAll((Block)c.get());
            p.simpleBlockWithItem((Block)c.get(), model);
         })
         .item()
         .tag(new TagKey[]{BORE_BLOCKS})
         .build())
      .register();
   public static final DyedBlockList<BoreBlock> DYED_BORE_BLOCK = new DyedBlockList(
      color -> {
         String colorName = color.getSerializedName();
         return ((BlockBuilder)((BlockBuilder)((BlockBuilder)DnDesires.REG
                     .block(colorName + "_bore_block", BoreBlock::new)
                     .initialProperties(SharedProperties::netheriteMetal)
                     .properties(
                        p -> p.mapColor(color.getMapColor())
                           .sound(
                              new DeferredSoundType(
                                 0.9F,
                                 1.25F,
                                 () -> SoundEvents.NETHERITE_BLOCK_BREAK,
                                 () -> SoundEvents.NETHERITE_BLOCK_STEP,
                                 () -> SoundEvents.NETHERITE_BLOCK_PLACE,
                                 () -> SoundEvents.NETHERITE_BLOCK_HIT,
                                 () -> SoundEvents.NETHERITE_BLOCK_FALL
                              )
                           )
                     )
                     .onRegister(MovementBehaviour.movementBehaviour(new BoreBlockMovementBehavior())))
                  .transform(TagGen.pickaxeOnly()))
               .recipe(
                  (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 8)
                     .pattern("AAA")
                     .pattern("ABA")
                     .pattern("AAA")
                     .define('A', BORE_BLOCKS)
                     .define('B', color.getTag())
                     .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
                     .save(p, DnDesires.loc("crafting/" + c.getName()))
               )
               .tag(new TagKey[]{DesiresTags.BlockTags.DYED_BLOCKS.tag})
               .blockstate(
                  (c, p) -> {
                     BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)p.models()
                           .withExistingParent(colorName + "_bore_block", p.modLoc("block/bore_block")))
                        .texture("all", p.modLoc("block/bore_block/" + colorName));
                     p.simpleBlockWithItem((Block)c.get(), model);
                  }
               )
               .item()
               .tag(new TagKey[]{DesiresTags.ItemTags.DYED_BLOCKS.tag, BORE_BLOCKS})
               .build())
            .register();
      }
   );
   public static final BlockEntry<FanSailBlock> SPLASHING_SAIL = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("splashing_sail", FanSailBlock::sail)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.DIRT))
            .properties(p -> p.sound(SoundType.SCAFFOLDING).noOcclusion())
            .transform(TagGen.axeOnly()))
         .blockstate(
            (c, p) -> {
               BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)p.models()
                     .withExistingParent(c.getName(), Create.asResource("block/white_sail")))
                  .texture("0", p.modLoc("block/sail/splashing"));
               p.directionalBlock((Block)c.get(), model);
               p.simpleBlockItem((Block)c.get(), model);
            }
         )
         .tag(new TagKey[]{AllBlockTags.WINDMILL_SAILS.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_PROCESSING_CATALYSTS_SPLASHING.tag})
         .recipe((c, p) -> fanSailCrafting((ItemLike)c.get(), Items.WATER_BUCKET, p, c))
         .lang("Splashing Catalyst Sail")
         .item()
         .build())
      .register();
   public static final BlockEntry<FanSailBlock> HAUNTING_SAIL = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("haunting_sail", FanSailBlock::sail)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.DIRT))
            .properties(p -> p.sound(SoundType.SCAFFOLDING).noOcclusion())
            .properties(p -> p.lightLevel(s -> 8))
            .transform(TagGen.axeOnly()))
         .blockstate(
            (c, p) -> {
               BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)p.models()
                     .withExistingParent(c.getName(), Create.asResource("block/white_sail")))
                  .texture("0", p.modLoc("block/sail/haunting"));
               p.directionalBlock((Block)c.get(), model);
               p.simpleBlockItem((Block)c.get(), model);
            }
         )
         .tag(new TagKey[]{AllBlockTags.WINDMILL_SAILS.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_PROCESSING_CATALYSTS_HAUNTING.tag})
         .recipe((c, p) -> fanSailCrafting((ItemLike)c.get(), Items.SOUL_CAMPFIRE, p, c))
         .lang("Haunting Catalyst Sail")
         .item()
         .build())
      .register();
   public static final BlockEntry<FanSailBlock> SMOKING_SAIL = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("smoking_sail", FanSailBlock::sail)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.DIRT))
            .properties(p -> p.sound(SoundType.SCAFFOLDING).noOcclusion())
            .properties(p -> p.lightLevel(s -> 8))
            .transform(TagGen.axeOnly()))
         .blockstate(
            (c, p) -> {
               BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)p.models()
                     .withExistingParent(c.getName(), Create.asResource("block/white_sail")))
                  .texture("0", p.modLoc("block/sail/smoking"));
               p.directionalBlock((Block)c.get(), model);
               p.simpleBlockItem((Block)c.get(), model);
            }
         )
         .tag(new TagKey[]{AllBlockTags.WINDMILL_SAILS.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_PROCESSING_CATALYSTS_SMOKING.tag})
         .recipe((c, p) -> fanSailCrafting((ItemLike)c.get(), Items.CAMPFIRE, p, c))
         .lang("Smoking Catalyst Sail")
         .item()
         .build())
      .register();
   public static final BlockEntry<FanSailBlock> BLASTING_SAIL = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("blasting_sail", FanSailBlock::sail)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.DIRT))
            .properties(p -> p.sound(SoundType.SCAFFOLDING).noOcclusion())
            .properties(p -> p.lightLevel(s -> 12))
            .transform(TagGen.axeOnly()))
         .blockstate(
            (c, p) -> {
               BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)p.models()
                     .withExistingParent(c.getName(), Create.asResource("block/white_sail")))
                  .texture("0", p.modLoc("block/sail/blasting"));
               p.directionalBlock((Block)c.get(), model);
               p.simpleBlockItem((Block)c.get(), model);
            }
         )
         .tag(new TagKey[]{AllBlockTags.WINDMILL_SAILS.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_PROCESSING_CATALYSTS_BLASTING.tag})
         .recipe((c, p) -> fanSailCrafting((ItemLike)c.get(), Items.LAVA_BUCKET, p, c))
         .lang("Blasting Catalyst Sail")
         .item()
         .build())
      .register();
   public static final BlockEntry<FanSailBlock> SEETHING_SAIL = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("seething_sail", FanSailBlock::sail)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.DIRT))
            .properties(p -> p.sound(SoundType.SCAFFOLDING).noOcclusion())
            .properties(p -> p.lightLevel(s -> 15))
            .transform(TagGen.axeOnly()))
         .blockstate(
            (c, p) -> {
               BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)p.models()
                     .withExistingParent(c.getName(), Create.asResource("block/white_sail")))
                  .texture("0", p.modLoc("block/sail/seething"));
               p.directionalBlock((Block)c.get(), model);
               p.simpleBlockItem((Block)c.get(), model);
            }
         )
         .tag(new TagKey[]{AllBlockTags.WINDMILL_SAILS.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_SEETHING.tag})
         .recipe(
            (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 4)
               .pattern("SCS")
               .pattern("CRC")
               .pattern("SCS")
               .define('S', (ItemLike)BLASTING_SAIL.get())
               .define('R', DesiresItems.BURNER_STOCK)
               .define('C', (ItemLike)AllItems.BLAZE_CAKE.get())
               .unlockedBy("has_" + getItemName((ItemLike)AllItems.BLAZE_CAKE.get()), RegistrateRecipeProvider.has((ItemLike)AllItems.BLAZE_CAKE.get()))
               .save(p, DnDesires.loc("crafting/fan_catalyst/" + c.getName()))
         )
         .tag(new TagKey[]{DesiresTags.BlockTags.INDUSTRIAL_FAN_HEATER.tag})
         .lang("Seething Catalyst Sail")
         .item()
         .build())
      .register();
   public static final BlockEntry<FanSailBlock> FREEZING_SAIL = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("freezing_sail", FanSailBlock::sail)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.DIRT))
            .properties(p -> p.sound(SoundType.SCAFFOLDING).noOcclusion())
            .transform(TagGen.axeOnly()))
         .blockstate(
            (c, p) -> {
               BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)p.models()
                     .withExistingParent(c.getName(), Create.asResource("block/white_sail")))
                  .texture("0", p.modLoc("block/sail/freezing"));
               p.directionalBlock((Block)c.get(), model);
               p.simpleBlockItem((Block)c.get(), model);
            }
         )
         .tag(new TagKey[]{AllBlockTags.WINDMILL_SAILS.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_FREEZING.tag})
         .recipe((c, p) -> fanSailCrafting((ItemLike)c.get(), Items.POWDER_SNOW_BUCKET, p, c))
         .lang("Freezing Catalyst Sail")
         .item()
         .build())
      .register();
   public static final BlockEntry<FanSailBlock> SANDING_SAIL = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("sanding_sail", FanSailBlock::sail)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.DIRT))
            .properties(p -> p.sound(SoundType.SCAFFOLDING).noOcclusion())
            .transform(TagGen.axeOnly()))
         .blockstate(
            (c, p) -> {
               BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)p.models()
                     .withExistingParent(c.getName(), Create.asResource("block/white_sail")))
                  .texture("0", p.modLoc("block/sail/sanding"));
               p.directionalBlock((Block)c.get(), model);
               p.simpleBlockItem((Block)c.get(), model);
            }
         )
         .tag(new TagKey[]{AllBlockTags.WINDMILL_SAILS.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_SANDING.tag})
         .recipe((c, p) -> fanSailCrafting((ItemLike)c.get(), Items.SAND, p, c))
         .lang("Sanding Catalyst Sail")
         .item()
         .build())
      .register();
   public static final BlockEntry<FanSailBlock> DRAGON_BREATHING_SAIL = ((BlockBuilder)((BlockBuilder)DnDesires.REG
            .block("dragon_breathing_sail", FanSailBlock::sail)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.DIRT))
            .properties(p -> p.sound(SoundType.SCAFFOLDING).noOcclusion())
            .transform(TagGen.axeOnly()))
         .blockstate(
            (c, p) -> {
               BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)p.models()
                     .withExistingParent(c.getName(), Create.asResource("block/white_sail")))
                  .texture("0", p.modLoc("block/sail/dragon_breathing"));
               p.directionalBlock((Block)c.get(), model);
               p.simpleBlockItem((Block)c.get(), model);
            }
         )
         .tag(new TagKey[]{AllBlockTags.WINDMILL_SAILS.tag})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_DRAGON_BREATHING.tag})
         .recipe((c, p) -> fanSailCrafting((ItemLike)c.get(), Items.DRAGON_HEAD, p, c))
         .lang("Dragon Breathing Catalyst Sail")
         .item()
         .build())
      .register();

   public static String getHopperSuffix(Direction dir) {
      return switch (dir) {
         case NORTH -> "north";
         case SOUTH -> "south";
         case WEST -> "west";
         case EAST -> "east";
         default -> "";
      };
   }

   public static void fanSailCrafting(
      ItemLike itemLike, ItemLike catalyst, RegistrateRecipeProvider pFinishedRecipeConsumer, DataGenContext<Block, FanSailBlock> c
   ) {
      ShapedRecipeBuilder.shaped(RecipeCategory.MISC, itemLike, 4)
         .pattern("SCS")
         .pattern("CRC")
         .pattern("SCS")
         .define('S', (ItemLike)AllBlocks.SAIL_FRAME.get())
         .define('R', DesiresTags.commonItemTag("storage_blocks/cardboard"))
         .define('C', catalyst)
         .unlockedBy("has_" + getItemName(catalyst), RegistrateRecipeProvider.has(catalyst))
         .save(pFinishedRecipeConsumer, DnDesires.loc("crafting/fan_catalyst/" + c.getName()));
   }

   protected static String getItemName(ItemLike pItemLike) {
      return BuiltInRegistries.ITEM.getKey(pItemLike.asItem()).getPath();
   }

   public static void register() {
   }
}
