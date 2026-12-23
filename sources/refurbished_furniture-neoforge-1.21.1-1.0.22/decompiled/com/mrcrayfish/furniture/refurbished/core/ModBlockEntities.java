package com.mrcrayfish.furniture.refurbished.core;

import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import com.mrcrayfish.furniture.refurbished.blockentity.BasinBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.BathBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.CeilingFanBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.ComputerBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.CoolerBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.CrateBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.CuttingBoardBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.DoorMatBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.DoorbellBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.DrawerBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.ElectricityGeneratorBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.FreezerBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.FridgeBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.FryingPanBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.GrillBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.KitchenDrawerBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.KitchenSinkBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.LightingBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.LightswitchBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.MailboxBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.MicrowaveBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.PlateBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.PostBoxBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.RangeHoodBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.RecycleBinBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.StorageCabinetBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.StorageJarBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.StoveBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.TelevisionBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.ToasterBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.ToiletBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.WorkbenchBlockEntity;
import com.mrcrayfish.furniture.refurbished.platform.Services;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

@RegistryContainer
public class ModBlockEntities {
   public static final RegistryEntry<BlockEntityType<WorkbenchBlockEntity>> WORKBENCH = RegistryEntry.blockEntity(
      Utils.resource("workbench"), WorkbenchBlockEntity::new, () -> new Block[]{(Block)ModBlocks.WORKBENCH.get()}
   );
   public static final RegistryEntry<BlockEntityType<DrawerBlockEntity>> DRAWER = RegistryEntry.blockEntity(
      Utils.resource("drawer"),
      DrawerBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.DRAWER_OAK.get(),
         (Block)ModBlocks.DRAWER_SPRUCE.get(),
         (Block)ModBlocks.DRAWER_BIRCH.get(),
         (Block)ModBlocks.DRAWER_JUNGLE.get(),
         (Block)ModBlocks.DRAWER_ACACIA.get(),
         (Block)ModBlocks.DRAWER_DARK_OAK.get(),
         (Block)ModBlocks.DRAWER_MANGROVE.get(),
         (Block)ModBlocks.DRAWER_CHERRY.get(),
         (Block)ModBlocks.DRAWER_CRIMSON.get(),
         (Block)ModBlocks.DRAWER_WARPED.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<CrateBlockEntity>> CRATE = RegistryEntry.blockEntity(
      Utils.resource("crate"),
      CrateBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.CRATE_OAK.get(),
         (Block)ModBlocks.CRATE_SPRUCE.get(),
         (Block)ModBlocks.CRATE_BIRCH.get(),
         (Block)ModBlocks.CRATE_JUNGLE.get(),
         (Block)ModBlocks.CRATE_ACACIA.get(),
         (Block)ModBlocks.CRATE_DARK_OAK.get(),
         (Block)ModBlocks.CRATE_MANGROVE.get(),
         (Block)ModBlocks.CRATE_CHERRY.get(),
         (Block)ModBlocks.CRATE_CRIMSON.get(),
         (Block)ModBlocks.CRATE_WARPED.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<KitchenDrawerBlockEntity>> KITCHEN_DRAWER = RegistryEntry.blockEntity(
      Utils.resource("kitchen_drawer"),
      KitchenDrawerBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.KITCHEN_DRAWER_OAK.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_SPRUCE.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_BIRCH.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_JUNGLE.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_ACACIA.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_DARK_OAK.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_MANGROVE.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_CHERRY.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_CRIMSON.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_WARPED.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_WHITE.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_ORANGE.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_MAGENTA.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_LIGHT_BLUE.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_YELLOW.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_LIME.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_PINK.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_GRAY.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_LIGHT_GRAY.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_CYAN.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_PURPLE.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_BLUE.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_BROWN.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_GREEN.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_RED.get(),
         (Block)ModBlocks.KITCHEN_DRAWER_BLACK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<KitchenSinkBlockEntity>> KITCHEN_SINK = RegistryEntry.blockEntity(
      Utils.resource("kitchen_sink"),
      KitchenSinkBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.KITCHEN_SINK_OAK.get(),
         (Block)ModBlocks.KITCHEN_SINK_SPRUCE.get(),
         (Block)ModBlocks.KITCHEN_SINK_BIRCH.get(),
         (Block)ModBlocks.KITCHEN_SINK_JUNGLE.get(),
         (Block)ModBlocks.KITCHEN_SINK_ACACIA.get(),
         (Block)ModBlocks.KITCHEN_SINK_DARK_OAK.get(),
         (Block)ModBlocks.KITCHEN_SINK_MANGROVE.get(),
         (Block)ModBlocks.KITCHEN_SINK_CHERRY.get(),
         (Block)ModBlocks.KITCHEN_SINK_CRIMSON.get(),
         (Block)ModBlocks.KITCHEN_SINK_WARPED.get(),
         (Block)ModBlocks.KITCHEN_SINK_WHITE.get(),
         (Block)ModBlocks.KITCHEN_SINK_ORANGE.get(),
         (Block)ModBlocks.KITCHEN_SINK_MAGENTA.get(),
         (Block)ModBlocks.KITCHEN_SINK_LIGHT_BLUE.get(),
         (Block)ModBlocks.KITCHEN_SINK_YELLOW.get(),
         (Block)ModBlocks.KITCHEN_SINK_LIME.get(),
         (Block)ModBlocks.KITCHEN_SINK_PINK.get(),
         (Block)ModBlocks.KITCHEN_SINK_GRAY.get(),
         (Block)ModBlocks.KITCHEN_SINK_LIGHT_GRAY.get(),
         (Block)ModBlocks.KITCHEN_SINK_CYAN.get(),
         (Block)ModBlocks.KITCHEN_SINK_PURPLE.get(),
         (Block)ModBlocks.KITCHEN_SINK_BLUE.get(),
         (Block)ModBlocks.KITCHEN_SINK_BROWN.get(),
         (Block)ModBlocks.KITCHEN_SINK_GREEN.get(),
         (Block)ModBlocks.KITCHEN_SINK_RED.get(),
         (Block)ModBlocks.KITCHEN_SINK_BLACK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<GrillBlockEntity>> GRILL = RegistryEntry.blockEntity(
      Utils.resource("grill"),
      GrillBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.GRILL_WHITE.get(),
         (Block)ModBlocks.GRILL_ORANGE.get(),
         (Block)ModBlocks.GRILL_MAGENTA.get(),
         (Block)ModBlocks.GRILL_LIGHT_BLUE.get(),
         (Block)ModBlocks.GRILL_YELLOW.get(),
         (Block)ModBlocks.GRILL_LIME.get(),
         (Block)ModBlocks.GRILL_PINK.get(),
         (Block)ModBlocks.GRILL_GRAY.get(),
         (Block)ModBlocks.GRILL_LIGHT_GRAY.get(),
         (Block)ModBlocks.GRILL_CYAN.get(),
         (Block)ModBlocks.GRILL_PURPLE.get(),
         (Block)ModBlocks.GRILL_BLUE.get(),
         (Block)ModBlocks.GRILL_BROWN.get(),
         (Block)ModBlocks.GRILL_GREEN.get(),
         (Block)ModBlocks.GRILL_RED.get(),
         (Block)ModBlocks.GRILL_BLACK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<CoolerBlockEntity>> COOLER = RegistryEntry.blockEntity(
      Utils.resource("cooler"),
      CoolerBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.COOLER_WHITE.get(),
         (Block)ModBlocks.COOLER_ORANGE.get(),
         (Block)ModBlocks.COOLER_MAGENTA.get(),
         (Block)ModBlocks.COOLER_LIGHT_BLUE.get(),
         (Block)ModBlocks.COOLER_YELLOW.get(),
         (Block)ModBlocks.COOLER_LIME.get(),
         (Block)ModBlocks.COOLER_PINK.get(),
         (Block)ModBlocks.COOLER_GRAY.get(),
         (Block)ModBlocks.COOLER_LIGHT_GRAY.get(),
         (Block)ModBlocks.COOLER_CYAN.get(),
         (Block)ModBlocks.COOLER_PURPLE.get(),
         (Block)ModBlocks.COOLER_BLUE.get(),
         (Block)ModBlocks.COOLER_BROWN.get(),
         (Block)ModBlocks.COOLER_GREEN.get(),
         (Block)ModBlocks.COOLER_RED.get(),
         (Block)ModBlocks.COOLER_BLACK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<FridgeBlockEntity>> FRIDGE = RegistryEntry.blockEntity(
      Utils.resource("fridge"), FridgeBlockEntity::new, () -> new Block[]{(Block)ModBlocks.FRIDGE_LIGHT.get(), (Block)ModBlocks.FRIDGE_DARK.get()}
   );
   public static final RegistryEntry<BlockEntityType<FreezerBlockEntity>> FREEZER = RegistryEntry.blockEntity(
      Utils.resource("freezer"),
      Services.BLOCK_ENTITY::createFreezerBlockEntity,
      () -> new Block[]{(Block)ModBlocks.FREEZER_LIGHT.get(), (Block)ModBlocks.FREEZER_DARK.get()}
   );
   public static final RegistryEntry<BlockEntityType<ToasterBlockEntity>> TOASTER = RegistryEntry.blockEntity(
      Utils.resource("toaster"), ToasterBlockEntity::new, () -> new Block[]{(Block)ModBlocks.TOASTER_LIGHT.get(), (Block)ModBlocks.TOASTER_DARK.get()}
   );
   public static final RegistryEntry<BlockEntityType<MicrowaveBlockEntity>> MICROWAVE = RegistryEntry.blockEntity(
      Utils.resource("microwave"), MicrowaveBlockEntity::new, () -> new Block[]{(Block)ModBlocks.MICROWAVE_LIGHT.get(), (Block)ModBlocks.MICROWAVE_DARK.get()}
   );
   public static final RegistryEntry<BlockEntityType<StoveBlockEntity>> STOVE = RegistryEntry.blockEntity(
      Utils.resource("stove"),
      Services.BLOCK_ENTITY::createStoveBlockEntity,
      () -> new Block[]{(Block)ModBlocks.STOVE_LIGHT.get(), (Block)ModBlocks.STOVE_DARK.get()}
   );
   public static final RegistryEntry<BlockEntityType<RangeHoodBlockEntity>> RANGE_HOOD = RegistryEntry.blockEntity(
      Utils.resource("range_hood"),
      RangeHoodBlockEntity::new,
      () -> new Block[]{(Block)ModBlocks.RANGE_HOOD_LIGHT.get(), (Block)ModBlocks.RANGE_HOOD_DARK.get()}
   );
   public static final RegistryEntry<BlockEntityType<CuttingBoardBlockEntity>> CUTTING_BOARD = RegistryEntry.blockEntity(
      Utils.resource("cutting_board"),
      CuttingBoardBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.CUTTING_BOARD_OAK.get(),
         (Block)ModBlocks.CUTTING_BOARD_SPRUCE.get(),
         (Block)ModBlocks.CUTTING_BOARD_BIRCH.get(),
         (Block)ModBlocks.CUTTING_BOARD_JUNGLE.get(),
         (Block)ModBlocks.CUTTING_BOARD_ACACIA.get(),
         (Block)ModBlocks.CUTTING_BOARD_DARK_OAK.get(),
         (Block)ModBlocks.CUTTING_BOARD_MANGROVE.get(),
         (Block)ModBlocks.CUTTING_BOARD_CHERRY.get(),
         (Block)ModBlocks.CUTTING_BOARD_CRIMSON.get(),
         (Block)ModBlocks.CUTTING_BOARD_WARPED.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<FryingPanBlockEntity>> FRYING_PAN = RegistryEntry.blockEntity(
      Utils.resource("frying_pan"), FryingPanBlockEntity::new, () -> new Block[]{(Block)ModBlocks.FRYING_PAN.get()}
   );
   public static final RegistryEntry<BlockEntityType<MailboxBlockEntity>> MAIL_BOX = RegistryEntry.blockEntity(
      Utils.resource("mail_box"),
      MailboxBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.MAIL_BOX_OAK.get(),
         (Block)ModBlocks.MAIL_BOX_SPRUCE.get(),
         (Block)ModBlocks.MAIL_BOX_BIRCH.get(),
         (Block)ModBlocks.MAIL_BOX_JUNGLE.get(),
         (Block)ModBlocks.MAIL_BOX_ACACIA.get(),
         (Block)ModBlocks.MAIL_BOX_DARK_OAK.get(),
         (Block)ModBlocks.MAIL_BOX_MANGROVE.get(),
         (Block)ModBlocks.MAIL_BOX_CHERRY.get(),
         (Block)ModBlocks.MAIL_BOX_CRIMSON.get(),
         (Block)ModBlocks.MAIL_BOX_WARPED.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<PostBoxBlockEntity>> POST_BOX = RegistryEntry.blockEntity(
      Utils.resource("post_box"), PostBoxBlockEntity::new, () -> new Block[]{(Block)ModBlocks.POST_BOX.get()}
   );
   public static final RegistryEntry<BlockEntityType<DoorbellBlockEntity>> DOORBELL = RegistryEntry.blockEntity(
      Utils.resource("doorbell"), DoorbellBlockEntity::new, () -> new Block[]{(Block)ModBlocks.DOORBELL.get()}
   );
   public static final RegistryEntry<BlockEntityType<LightswitchBlockEntity>> LIGHTSWITCH = RegistryEntry.blockEntity(
      Utils.resource("lightswitch"),
      LightswitchBlockEntity::new,
      () -> new Block[]{(Block)ModBlocks.LIGHTSWITCH_LIGHT.get(), (Block)ModBlocks.LIGHTSWITCH_DARK.get()}
   );
   public static final RegistryEntry<BlockEntityType<LightingBlockEntity>> LIGHTING = RegistryEntry.blockEntity(
      Utils.resource("ceiling_light"),
      LightingBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.CEILING_LIGHT_LIGHT.get(),
         (Block)ModBlocks.CEILING_LIGHT_DARK.get(),
         (Block)ModBlocks.LAMP_WHITE.get(),
         (Block)ModBlocks.LAMP_ORANGE.get(),
         (Block)ModBlocks.LAMP_MAGENTA.get(),
         (Block)ModBlocks.LAMP_LIGHT_BLUE.get(),
         (Block)ModBlocks.LAMP_YELLOW.get(),
         (Block)ModBlocks.LAMP_LIME.get(),
         (Block)ModBlocks.LAMP_PINK.get(),
         (Block)ModBlocks.LAMP_GRAY.get(),
         (Block)ModBlocks.LAMP_LIGHT_GRAY.get(),
         (Block)ModBlocks.LAMP_CYAN.get(),
         (Block)ModBlocks.LAMP_PURPLE.get(),
         (Block)ModBlocks.LAMP_BLUE.get(),
         (Block)ModBlocks.LAMP_BROWN.get(),
         (Block)ModBlocks.LAMP_GREEN.get(),
         (Block)ModBlocks.LAMP_RED.get(),
         (Block)ModBlocks.LAMP_BLACK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<ElectricityGeneratorBlockEntity>> ELECTRICITY_GENERATOR = RegistryEntry.blockEntity(
      Utils.resource("electricity_generator"),
      ElectricityGeneratorBlockEntity::new,
      () -> new Block[]{(Block)ModBlocks.ELECTRICITY_GENERATOR_LIGHT.get(), (Block)ModBlocks.ELECTRICITY_GENERATOR_DARK.get()}
   );
   public static final RegistryEntry<BlockEntityType<StorageJarBlockEntity>> STORAGE_JAR = RegistryEntry.blockEntity(
      Utils.resource("storage_jar"),
      StorageJarBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.STORAGE_JAR_OAK.get(),
         (Block)ModBlocks.STORAGE_JAR_SPRUCE.get(),
         (Block)ModBlocks.STORAGE_JAR_BIRCH.get(),
         (Block)ModBlocks.STORAGE_JAR_JUNGLE.get(),
         (Block)ModBlocks.STORAGE_JAR_ACACIA.get(),
         (Block)ModBlocks.STORAGE_JAR_DARK_OAK.get(),
         (Block)ModBlocks.STORAGE_JAR_MANGROVE.get(),
         (Block)ModBlocks.STORAGE_JAR_CHERRY.get(),
         (Block)ModBlocks.STORAGE_JAR_CRIMSON.get(),
         (Block)ModBlocks.STORAGE_JAR_WARPED.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<RecycleBinBlockEntity>> RECYCLE_BIN = RegistryEntry.blockEntity(
      Utils.resource("recycle_bin"), Services.BLOCK_ENTITY::createRecycleBinBlockEntity, () -> new Block[]{(Block)ModBlocks.RECYCLE_BIN.get()}
   );
   public static final RegistryEntry<BlockEntityType<CeilingFanBlockEntity>> CEILING_FAN = RegistryEntry.blockEntity(
      Utils.resource("ceiling_fan"),
      CeilingFanBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.CEILING_FAN_OAK_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_SPRUCE_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_BIRCH_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_JUNGLE_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_ACACIA_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_DARK_OAK_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_MANGROVE_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_CHERRY_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_CRIMSON_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_WARPED_LIGHT.get(),
         (Block)ModBlocks.CEILING_FAN_OAK_DARK.get(),
         (Block)ModBlocks.CEILING_FAN_SPRUCE_DARK.get(),
         (Block)ModBlocks.CEILING_FAN_BIRCH_DARK.get(),
         (Block)ModBlocks.CEILING_FAN_JUNGLE_DARK.get(),
         (Block)ModBlocks.CEILING_FAN_ACACIA_DARK.get(),
         (Block)ModBlocks.CEILING_FAN_DARK_OAK_DARK.get(),
         (Block)ModBlocks.CEILING_FAN_MANGROVE_DARK.get(),
         (Block)ModBlocks.CEILING_FAN_CHERRY_DARK.get(),
         (Block)ModBlocks.CEILING_FAN_CRIMSON_DARK.get(),
         (Block)ModBlocks.CEILING_FAN_WARPED_DARK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<StorageCabinetBlockEntity>> STORAGE_CABINET = RegistryEntry.blockEntity(
      Utils.resource("cabinet"),
      StorageCabinetBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.STORAGE_CABINET_OAK.get(),
         (Block)ModBlocks.STORAGE_CABINET_SPRUCE.get(),
         (Block)ModBlocks.STORAGE_CABINET_BIRCH.get(),
         (Block)ModBlocks.STORAGE_CABINET_JUNGLE.get(),
         (Block)ModBlocks.STORAGE_CABINET_ACACIA.get(),
         (Block)ModBlocks.STORAGE_CABINET_DARK_OAK.get(),
         (Block)ModBlocks.STORAGE_CABINET_MANGROVE.get(),
         (Block)ModBlocks.STORAGE_CABINET_CHERRY.get(),
         (Block)ModBlocks.STORAGE_CABINET_CRIMSON.get(),
         (Block)ModBlocks.STORAGE_CABINET_WARPED.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_OAK.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_SPRUCE.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_BIRCH.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_JUNGLE.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_ACACIA.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_DARK_OAK.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_MANGROVE.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_CHERRY.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_CRIMSON.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_WARPED.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_WHITE.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_ORANGE.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_MAGENTA.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_LIGHT_BLUE.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_YELLOW.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_LIME.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_PINK.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_GRAY.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_LIGHT_GRAY.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_CYAN.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_PURPLE.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_BLUE.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_BROWN.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_GREEN.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_RED.get(),
         (Block)ModBlocks.KITCHEN_STORAGE_CABINET_BLACK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<PlateBlockEntity>> PLATE = RegistryEntry.blockEntity(
      Utils.resource("plate"), PlateBlockEntity::new, () -> new Block[]{(Block)ModBlocks.PLATE.get()}
   );
   public static final RegistryEntry<BlockEntityType<BasinBlockEntity>> BASIN = RegistryEntry.blockEntity(
      Utils.resource("basin"),
      BasinBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.BASIN_OAK.get(),
         (Block)ModBlocks.BASIN_SPRUCE.get(),
         (Block)ModBlocks.BASIN_BIRCH.get(),
         (Block)ModBlocks.BASIN_JUNGLE.get(),
         (Block)ModBlocks.BASIN_ACACIA.get(),
         (Block)ModBlocks.BASIN_DARK_OAK.get(),
         (Block)ModBlocks.BASIN_MANGROVE.get(),
         (Block)ModBlocks.BASIN_CHERRY.get(),
         (Block)ModBlocks.BASIN_CRIMSON.get(),
         (Block)ModBlocks.BASIN_WARPED.get(),
         (Block)ModBlocks.BASIN_WHITE.get(),
         (Block)ModBlocks.BASIN_ORANGE.get(),
         (Block)ModBlocks.BASIN_MAGENTA.get(),
         (Block)ModBlocks.BASIN_LIGHT_BLUE.get(),
         (Block)ModBlocks.BASIN_YELLOW.get(),
         (Block)ModBlocks.BASIN_LIME.get(),
         (Block)ModBlocks.BASIN_PINK.get(),
         (Block)ModBlocks.BASIN_GRAY.get(),
         (Block)ModBlocks.BASIN_LIGHT_GRAY.get(),
         (Block)ModBlocks.BASIN_CYAN.get(),
         (Block)ModBlocks.BASIN_PURPLE.get(),
         (Block)ModBlocks.BASIN_BLUE.get(),
         (Block)ModBlocks.BASIN_BROWN.get(),
         (Block)ModBlocks.BASIN_GREEN.get(),
         (Block)ModBlocks.BASIN_RED.get(),
         (Block)ModBlocks.BASIN_BLACK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<ToiletBlockEntity>> TOILET = RegistryEntry.blockEntity(
      Utils.resource("toilet"),
      ToiletBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.TOILET_OAK.get(),
         (Block)ModBlocks.TOILET_SPRUCE.get(),
         (Block)ModBlocks.TOILET_BIRCH.get(),
         (Block)ModBlocks.TOILET_JUNGLE.get(),
         (Block)ModBlocks.TOILET_ACACIA.get(),
         (Block)ModBlocks.TOILET_DARK_OAK.get(),
         (Block)ModBlocks.TOILET_MANGROVE.get(),
         (Block)ModBlocks.TOILET_CHERRY.get(),
         (Block)ModBlocks.TOILET_CRIMSON.get(),
         (Block)ModBlocks.TOILET_WARPED.get(),
         (Block)ModBlocks.TOILET_WHITE.get(),
         (Block)ModBlocks.TOILET_ORANGE.get(),
         (Block)ModBlocks.TOILET_MAGENTA.get(),
         (Block)ModBlocks.TOILET_LIGHT_BLUE.get(),
         (Block)ModBlocks.TOILET_YELLOW.get(),
         (Block)ModBlocks.TOILET_LIME.get(),
         (Block)ModBlocks.TOILET_PINK.get(),
         (Block)ModBlocks.TOILET_GRAY.get(),
         (Block)ModBlocks.TOILET_LIGHT_GRAY.get(),
         (Block)ModBlocks.TOILET_CYAN.get(),
         (Block)ModBlocks.TOILET_PURPLE.get(),
         (Block)ModBlocks.TOILET_BLUE.get(),
         (Block)ModBlocks.TOILET_BROWN.get(),
         (Block)ModBlocks.TOILET_GREEN.get(),
         (Block)ModBlocks.TOILET_RED.get(),
         (Block)ModBlocks.TOILET_BLACK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<BathBlockEntity>> BATH = RegistryEntry.blockEntity(
      Utils.resource("bath"),
      BathBlockEntity::new,
      () -> new Block[]{
         (Block)ModBlocks.BATH_OAK.get(),
         (Block)ModBlocks.BATH_SPRUCE.get(),
         (Block)ModBlocks.BATH_BIRCH.get(),
         (Block)ModBlocks.BATH_JUNGLE.get(),
         (Block)ModBlocks.BATH_ACACIA.get(),
         (Block)ModBlocks.BATH_DARK_OAK.get(),
         (Block)ModBlocks.BATH_MANGROVE.get(),
         (Block)ModBlocks.BATH_CHERRY.get(),
         (Block)ModBlocks.BATH_CRIMSON.get(),
         (Block)ModBlocks.BATH_WARPED.get(),
         (Block)ModBlocks.BATH_WHITE.get(),
         (Block)ModBlocks.BATH_ORANGE.get(),
         (Block)ModBlocks.BATH_MAGENTA.get(),
         (Block)ModBlocks.BATH_LIGHT_BLUE.get(),
         (Block)ModBlocks.BATH_YELLOW.get(),
         (Block)ModBlocks.BATH_LIME.get(),
         (Block)ModBlocks.BATH_PINK.get(),
         (Block)ModBlocks.BATH_GRAY.get(),
         (Block)ModBlocks.BATH_LIGHT_GRAY.get(),
         (Block)ModBlocks.BATH_CYAN.get(),
         (Block)ModBlocks.BATH_PURPLE.get(),
         (Block)ModBlocks.BATH_BLUE.get(),
         (Block)ModBlocks.BATH_BROWN.get(),
         (Block)ModBlocks.BATH_GREEN.get(),
         (Block)ModBlocks.BATH_RED.get(),
         (Block)ModBlocks.BATH_BLACK.get()
      }
   );
   public static final RegistryEntry<BlockEntityType<TelevisionBlockEntity>> TELEVISION = RegistryEntry.blockEntity(
      Utils.resource("television"), TelevisionBlockEntity::new, () -> new Block[]{(Block)ModBlocks.TELEVISION.get()}
   );
   public static final RegistryEntry<BlockEntityType<ComputerBlockEntity>> COMPUTER = RegistryEntry.blockEntity(
      Utils.resource("computer"), ComputerBlockEntity::new, () -> new Block[]{(Block)ModBlocks.COMPUTER.get()}
   );
   public static final RegistryEntry<BlockEntityType<DoorMatBlockEntity>> DOOR_MAT = RegistryEntry.blockEntity(
      Utils.resource("door_mat"), DoorMatBlockEntity::new, () -> new Block[]{(Block)ModBlocks.DOOR_MAT.get()}
   );
}
