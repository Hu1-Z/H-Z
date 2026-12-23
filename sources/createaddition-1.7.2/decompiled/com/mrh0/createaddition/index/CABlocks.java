package com.mrh0.createaddition.index;

import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.blocks.alternator.AlternatorBlock;
import com.mrh0.createaddition.blocks.barbed_wire.BarbedWireBlock;
import com.mrh0.createaddition.blocks.cake.CACakeBlock;
import com.mrh0.createaddition.blocks.connector.LargeConnectorBlock;
import com.mrh0.createaddition.blocks.connector.SmallConnectorBlock;
import com.mrh0.createaddition.blocks.connector.SmallLightConnectorBlock;
import com.mrh0.createaddition.blocks.creative_energy.CreativeEnergyBlock;
import com.mrh0.createaddition.blocks.digital_adapter.DigitalAdapterBlock;
import com.mrh0.createaddition.blocks.electric_motor.ElectricMotorBlock;
import com.mrh0.createaddition.blocks.electric_pump.ElectricPumpBlock;
import com.mrh0.createaddition.blocks.liquid_blaze_burner.LiquidBlazeBurnerBlock;
import com.mrh0.createaddition.blocks.modular_accumulator.ModularAccumulatorBlock;
import com.mrh0.createaddition.blocks.modular_accumulator.ModularAccumulatorBlockItem;
import com.mrh0.createaddition.blocks.modular_accumulator.ModularAccumulatorCTBehaviour;
import com.mrh0.createaddition.blocks.modular_accumulator.ModularAccumulatorMovement;
import com.mrh0.createaddition.blocks.portable_energy_interface.PortableEnergyInterfaceBlock;
import com.mrh0.createaddition.blocks.portable_energy_interface.PortableEnergyInterfaceMovement;
import com.mrh0.createaddition.blocks.redstone_relay.RedstoneRelayBlock;
import com.mrh0.createaddition.blocks.rolling_mill.RollingMillBlock;
import com.mrh0.createaddition.blocks.servo_motor.ServoMotorBlock;
import com.mrh0.createaddition.blocks.tesla_coil.TeslaCoilBlock;
import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.datagen.Models.BlockGenHelper;
import com.mrh0.createaddition.energy.NodeMovementBehaviour;
import com.mrh0.createaddition.item.BiomassPelletBlockItem;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;
import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.ModelGen;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.simibubi.create.foundation.item.ItemDescription.Modifier;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.entry.BlockEntry;
import java.util.function.DoubleSupplier;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class CABlocks {
   public static final BlockEntry<ElectricMotorBlock> ELECTRIC_MOTOR = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
                  .setTooltipModifierFactory(item -> new Modifier(item, Palette.STANDARD_CREATE).andThen(TooltipModifier.mapNull(KineticStats.create(item))))
                  .block("electric_motor", ElectricMotorBlock::new)
                  .initialProperties(SharedProperties::softMetal)
                  .transform(TagGen.pickaxeOnly()))
               .blockstate(BlockGenHelper.directionalBlockState())
               .onRegister(BlockStressValues.setGeneratorSpeed(256, true)))
            .onRegister(
               block -> BlockStressValues.CAPACITIES.register(block, (DoubleSupplier)() -> ((Integer)CommonConfig.MAX_STRESS.get()).intValue() / 256.0F)
            ))
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<ElectricPumpBlock> ELECTRIC_PUMP = ((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
            .block("electric_pump", ElectricPumpBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.noOcclusion())
            .transform(TagGen.pickaxeOnly()))
         .blockstate(BlockGenHelper.pumpBlockState())
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<ServoMotorBlock> SERVO_MOTOR = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
                  .setTooltipModifierFactory(item -> new Modifier(item, Palette.STANDARD_CREATE).andThen(TooltipModifier.mapNull(KineticStats.create(item))))
                  .block("servo_motor", ServoMotorBlock::new)
                  .initialProperties(SharedProperties::softMetal)
                  .properties(p -> p.noOcclusion())
                  .transform(TagGen.pickaxeOnly()))
               .blockstate(BlockGenHelper.rollableDirectionalBlockState(ServoMotorBlock::getTop))
               .onRegister(BlockStressValues.setGeneratorSpeed(256, true)))
            .onRegister(
               block -> BlockStressValues.CAPACITIES.register(block, (DoubleSupplier)() -> ((Integer)CommonConfig.MAX_STRESS.get()).intValue() / 256.0F)
            ))
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<AlternatorBlock> ALTERNATOR = ((BlockBuilder)((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
               .setTooltipModifierFactory(item -> new Modifier(item, Palette.STANDARD_CREATE).andThen(TooltipModifier.mapNull(KineticStats.create(item))))
               .block("alternator", AlternatorBlock::new)
               .initialProperties(SharedProperties::softMetal)
               .transform(TagGen.pickaxeOnly()))
            .blockstate(BlockGenHelper.directionalBlockState())
            .onRegister(block -> BlockStressValues.IMPACTS.register(block, (DoubleSupplier)() -> ((Integer)CommonConfig.MAX_STRESS.get()).intValue() / 256.0F)))
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<RollingMillBlock> ROLLING_MILL = ((BlockBuilder)((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
               .setTooltipModifierFactory(item -> new Modifier(item, Palette.STANDARD_CREATE).andThen(TooltipModifier.mapNull(KineticStats.create(item))))
               .block("rolling_mill", RollingMillBlock::new)
               .initialProperties(SharedProperties::stone)
               .onRegister(
                  block -> BlockStressValues.IMPACTS.register(block, (DoubleSupplier)() -> ((Integer)CommonConfig.ROLLING_MILL_STRESS.get()).intValue())
               ))
            .transform(TagGen.axeOrPickaxe()))
         .blockstate(BlockGenHelper.horizontalBlockState())
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<CreativeEnergyBlock> CREATIVE_ENERGY = ((BlockBuilder)CreateAddition.REGISTRATE
         .block("creative_energy", CreativeEnergyBlock::new)
         .initialProperties(SharedProperties::softMetal)
         .blockstate(BlockGenHelper.simpleBlock())
         .item()
         .properties(p -> p.rarity(Rarity.EPIC))
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<SmallConnectorBlock> SMALL_CONNECTOR = ((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
            .block("connector", SmallConnectorBlock::new)
            .initialProperties(SharedProperties::stone)
            .onRegister(MovementBehaviour.movementBehaviour(new NodeMovementBehaviour())))
         .blockstate(SmallConnectorBlock::makeBlockState)
         .item()
         .transform(ModelGen.customItemModel(new String[]{"connector", "small", "item"})))
      .register();
   public static final BlockEntry<SmallLightConnectorBlock> SMALL_LIGHT_CONNECTOR = ((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
            .block("small_light_connector", SmallLightConnectorBlock::new)
            .initialProperties(SharedProperties::stone)
            .onRegister(MovementBehaviour.movementBehaviour(new NodeMovementBehaviour())))
         .blockstate(SmallLightConnectorBlock::makeBlockState)
         .item()
         .transform(ModelGen.customItemModel(new String[]{"connector", "small_light", "item"})))
      .register();
   public static final BlockEntry<LargeConnectorBlock> LARGE_CONNECTOR = ((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
            .block("large_connector", LargeConnectorBlock::new)
            .initialProperties(SharedProperties::stone)
            .onRegister(MovementBehaviour.movementBehaviour(new NodeMovementBehaviour())))
         .blockstate(LargeConnectorBlock::makeBlockState)
         .item()
         .transform(ModelGen.customItemModel(new String[]{"connector", "large", "item"})))
      .register();
   public static final BlockEntry<RedstoneRelayBlock> REDSTONE_RELAY = ((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
            .block("redstone_relay", RedstoneRelayBlock::new)
            .initialProperties(SharedProperties::stone)
            .onRegister(MovementBehaviour.movementBehaviour(new NodeMovementBehaviour())))
         .blockstate(RedstoneRelayBlock::makeBlockState)
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<CACakeBlock> CHOCOLATE_CAKE = ((BlockBuilder)CreateAddition.REGISTRATE
         .block("chocolate_cake", CACakeBlock::new)
         .initialProperties(() -> Blocks.CAKE)
         .properties(props -> props.sound(SoundType.WOOL).strength(0.5F))
         .blockstate(CACakeBlock::makeBlockState)
         .item()
         .transform(ModelGen.customItemModel()))
      .loot((lt, b) -> lt.add(b, BlockLootSubProvider.noDrop()))
      .register();
   public static final BlockEntry<CACakeBlock> HONEY_CAKE = ((BlockBuilder)CreateAddition.REGISTRATE
         .block("honey_cake", CACakeBlock::new)
         .initialProperties(() -> Blocks.CAKE)
         .properties(props -> props.sound(SoundType.WOOL).strength(0.5F))
         .blockstate(CACakeBlock::makeBlockState)
         .item()
         .transform(ModelGen.customItemModel()))
      .loot((lt, b) -> lt.add(b, BlockLootSubProvider.noDrop()))
      .register();
   public static final BlockEntry<BarbedWireBlock> BARBED_WIRE = ((BlockBuilder)CreateAddition.REGISTRATE
         .block("barbed_wire", BarbedWireBlock::new)
         .initialProperties(() -> Blocks.COBWEB)
         .properties(props -> props.noCollission().requiresCorrectToolForDrops().strength(4.0F))
         .blockstate(BarbedWireBlock::makeBlockState)
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<TeslaCoilBlock> TESLA_COIL = ((BlockBuilder)CreateAddition.REGISTRATE
         .block("tesla_coil", TeslaCoilBlock::new)
         .initialProperties(SharedProperties::softMetal)
         .properties(p -> p.lightLevel(state -> state.getValue(TeslaCoilBlock.POWERED) ? 10 : 0))
         .blockstate(TeslaCoilBlock::makeBlockState)
         .item(AssemblyOperatorBlockItem::new)
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<ModularAccumulatorBlock> MODULAR_ACCUMULATOR = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
                  .block("modular_accumulator", ModularAccumulatorBlock::regular)
                  .initialProperties(SharedProperties::softMetal)
                  .properties(Properties::noOcclusion)
                  .onRegister(MovementBehaviour.movementBehaviour(new ModularAccumulatorMovement())))
               .onRegister(CreateRegistrate.connectedTextures(ModularAccumulatorCTBehaviour::new)))
            .transform(DisplaySource.displaySource(CADisplaySources.MODULAR_ACCUMULATOR)))
         .addLayer(() -> RenderType::cutoutMipped)
         .blockstate(ModularAccumulatorBlock::makeBlockState)
         .item(ModularAccumulatorBlockItem::new)
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<LiquidBlazeBurnerBlock> LIQUID_BLAZE_BURNER = ((BlockBuilder)CreateAddition.REGISTRATE
         .block("liquid_blaze_burner", LiquidBlazeBurnerBlock::new)
         .initialProperties(SharedProperties::softMetal)
         .properties(p -> p.mapColor(DyeColor.GRAY))
         .properties(p -> p.lightLevel(LiquidBlazeBurnerBlock::getLight))
         .transform(TagGen.pickaxeOnly()))
      .addLayer(() -> RenderType::cutoutMipped)
      .blockstate((c, p) -> p.simpleBlock((Block)c.getEntry(), AssetLookup.partialBaseModel(c, p, new String[0])))
      .loot(
         (lt, b) -> lt.add(
            b,
            LootTable.lootTable()
               .withPool(
                  LootPool.lootPool()
                     .setRolls(ConstantValue.exactly(1.0F))
                     .add(LootItem.lootTableItem(AllBlocks.BLAZE_BURNER))
                     .when(ExplosionCondition.survivesExplosion())
               )
               .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(LootItem.lootTableItem(CAItems.STRAW)))
         )
      )
      .register();
   public static final BlockEntry<PortableEnergyInterfaceBlock> PORTABLE_ENERGY_INTERFACE = ((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
            .block("portable_energy_interface", PortableEnergyInterfaceBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .onRegister(MovementBehaviour.movementBehaviour(new PortableEnergyInterfaceMovement())))
         .blockstate((c, p) -> p.directionalBlock((Block)c.get(), AssetLookup.partialBaseModel(c, p, new String[0])))
         .item()
         .transform(ModelGen.customItemModel()))
      .addLayer(() -> RenderType::cutoutMipped)
      .register();
   public static final BlockEntry<Block> BIOMASS_PALLET = ((BlockBuilder)CreateAddition.REGISTRATE
         .block("biomass_pellet_block", Block::new)
         .initialProperties(() -> Blocks.DRIED_KELP_BLOCK)
         .properties(p -> p.mapColor(MapColor.COLOR_GREEN))
         .blockstate(BlockGenHelper.simpleBlock())
         .item(BiomassPelletBlockItem::new)
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<Block> ELECTRUM_BLOCK = ((BlockBuilder)CreateAddition.REGISTRATE
         .block("electrum_block", Block::new)
         .initialProperties(() -> Blocks.GOLD_BLOCK)
         .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW))
         .blockstate(BlockGenHelper.simpleBlock())
         .item()
         .transform(ModelGen.customItemModel()))
      .register();
   public static final BlockEntry<DigitalAdapterBlock> DIGITAL_ADAPTER = ((BlockBuilder)((BlockBuilder)CreateAddition.REGISTRATE
            .block("digital_adapter", DigitalAdapterBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .transform(DisplaySource.displaySource(CADisplaySources.DIGITAL_ADAPTER)))
         .blockstate(BlockGenHelper.simpleBlock())
         .item()
         .transform(ModelGen.customItemModel()))
      .register();

   public static void register() {
   }

   static {
      CreateAddition.REGISTRATE.setCreativeTab(CreateAddition.MAIN_TAB);
   }
}
