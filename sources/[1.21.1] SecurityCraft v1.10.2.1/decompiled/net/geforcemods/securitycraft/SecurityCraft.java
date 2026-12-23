package net.geforcemods.securitycraft;

import com.google.common.base.Suppliers;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.blocks.AbstractKeypadFurnaceBlock;
import net.geforcemods.securitycraft.blocks.InventoryScannerBlock;
import net.geforcemods.securitycraft.blocks.KeypadBarrelBlock;
import net.geforcemods.securitycraft.blocks.KeypadBlock;
import net.geforcemods.securitycraft.blocks.KeypadChestBlock;
import net.geforcemods.securitycraft.blocks.KeypadTrapDoorBlock;
import net.geforcemods.securitycraft.blocks.SecureRedstoneInterfaceBlock;
import net.geforcemods.securitycraft.blocks.mines.IMSBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCauldronBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedHopperBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPressurePlateBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedRedstoneBlock;
import net.geforcemods.securitycraft.commands.SCCommand;
import net.geforcemods.securitycraft.compat.distanthorizons.DistantHorizonsCompat;
import net.geforcemods.securitycraft.compat.hudmods.TOPDataProvider;
import net.geforcemods.securitycraft.items.SCManualItem;
import net.geforcemods.securitycraft.misc.BlockEntityTracker;
import net.geforcemods.securitycraft.misc.CommonDoorActivator;
import net.geforcemods.securitycraft.misc.ConfigAttackTargetCheck;
import net.geforcemods.securitycraft.misc.PageGroup;
import net.geforcemods.securitycraft.misc.SCManualPage;
import net.geforcemods.securitycraft.util.HasManualPage;
import net.geforcemods.securitycraft.util.Reinforced;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.Category;
import net.minecraft.world.level.GameRules.Key;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slf4j.Logger;

@Mod("securitycraft")
@EventBusSubscriber(modid = "securitycraft")
public class SecurityCraft {
   public static final Logger LOGGER = LogUtils.getLogger();
   public static final String MODID = "securitycraft";
   public static final Supplier<Key<BooleanValue>> RULE_FAKE_WATER_SOURCE_CONVERSION = Suppliers.memoize(
      () -> GameRules.register("fakeWaterSourceConversion", Category.UPDATES, BooleanValue.create(true))
   );
   public static final Supplier<Key<BooleanValue>> RULE_FAKE_LAVA_SOURCE_CONVERSION = Suppliers.memoize(
      () -> GameRules.register("fakeLavaSourceConversion", Category.UPDATES, BooleanValue.create(false))
   );
   public static final Random RANDOM = new Random();
   public static final TicketController CAMERA_TICKET_CONTROLLER = new TicketController(
      resLoc("camera_chunks"),
      (level, ticketHelper) -> {
         ticketHelper.getEntityTickets().forEach((uuid, chunk) -> {
            if (level.getEntity(uuid) == null) {
               ticketHelper.removeAllTickets(uuid);
            }
         });
         ticketHelper.getBlockTickets()
            .forEach(
               (pos, chunk) -> {
                  if (!(level.getBlockEntity(pos) instanceof SecurityCameraBlockEntity)
                     || !BlockEntityTracker.FRAME_VIEWED_SECURITY_CAMERAS.getTrackedBlockEntities(level).contains(pos)) {
                     ticketHelper.removeAllTickets(pos);
                  }
               }
            );
      }
   );

   public SecurityCraft(IEventBus modEventBus, ModContainer container) {
      NeoForge.EVENT_BUS.addListener(this::registerCommands);
      NeoForge.EVENT_BUS.addListener(RegistrationHandler::registerBrewingRecipes);
      container.registerConfig(Type.SERVER, ConfigHandler.SERVER_SPEC);
      SCContent.ARMOR_MATERIALS.register(modEventBus);
      SCContent.BLOCKS.register(modEventBus);
      SCContent.BLOCK_ENTITY_TYPES.register(modEventBus);
      SCContent.COMMAND_ARGUMENT_TYPES.register(modEventBus);
      SCContent.DATA_COMPONENTS.register(modEventBus);
      SCContent.DATA_SERIALIZERS.register(modEventBus);
      SCContent.ENTITY_TYPES.register(modEventBus);
      SCContent.FLUIDS.register(modEventBus);
      SCContent.ITEMS.register(modEventBus);
      SCContent.LOOT_ITEM_CONDITION_TYPES.register(modEventBus);
      SCContent.MENU_TYPES.register(modEventBus);
      SCContent.PARTICLE_TYPES.register(modEventBus);
      SCContent.RECIPE_SERIALIZERS.register(modEventBus);
      SCCreativeModeTabs.CREATIVE_MODE_TABS.register(modEventBus);
   }

   @SubscribeEvent
   public static void onFMLCommonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> {
         RULE_FAKE_WATER_SOURCE_CONVERSION.get();
         RULE_FAKE_LAVA_SOURCE_CONVERSION.get();
      });
   }

   @SubscribeEvent
   public static void onInterModEnqueue(InterModEnqueueEvent event) {
      InterModComms.sendTo("securitycraft", "registerExtractionBlock", ReinforcedHopperBlock.ExtractionBlock::new);
      InterModComms.sendTo("securitycraft", "registerExtractionBlock", IMSBlock.ExtractionBlock::new);
      InterModComms.sendTo("securitycraft", "registerPasscodeConvertible", KeypadBlock.Convertible::new);
      InterModComms.sendTo("securitycraft", "registerPasscodeConvertible", KeypadBarrelBlock.Convertible::new);
      InterModComms.sendTo("securitycraft", "registerPasscodeConvertible", KeypadChestBlock.Convertible::new);
      InterModComms.sendTo("securitycraft", "registerPasscodeConvertible", KeypadTrapDoorBlock.Convertible::new);
      InterModComms.sendTo(
         "securitycraft",
         "registerPasscodeConvertible",
         () -> new AbstractKeypadFurnaceBlock.Convertible(Blocks.FURNACE, (Block)SCContent.KEYPAD_FURNACE.get())
      );
      InterModComms.sendTo(
         "securitycraft", "registerPasscodeConvertible", () -> new AbstractKeypadFurnaceBlock.Convertible(Blocks.SMOKER, (Block)SCContent.KEYPAD_SMOKER.get())
      );
      InterModComms.sendTo(
         "securitycraft",
         "registerPasscodeConvertible",
         () -> new AbstractKeypadFurnaceBlock.Convertible(Blocks.BLAST_FURNACE, (Block)SCContent.KEYPAD_BLAST_FURNACE.get())
      );
      InterModComms.sendTo("securitycraft", "registerSentryAttackTargetCheck", ConfigAttackTargetCheck::new);
      InterModComms.sendTo("securitycraft", "registerDoorActivator", CommonDoorActivator::new);
      InterModComms.sendTo("securitycraft", "registerDoorActivator", InventoryScannerBlock.DoorActivator::new);
      InterModComms.sendTo("securitycraft", "registerDoorActivator", ReinforcedPressurePlateBlock.DoorActivator::new);
      InterModComms.sendTo("securitycraft", "registerDoorActivator", ReinforcedRedstoneBlock.DoorActivator::new);
      InterModComms.sendTo("securitycraft", "registerDoorActivator", SecureRedstoneInterfaceBlock.DoorActivator::new);
      if (ModList.get().isLoaded("theoneprobe")) {
         InterModComms.sendTo("theoneprobe", "getTheOneProbe", TOPDataProvider::new);
      }

      if (ModList.get().isLoaded("distanthorizons")) {
         DistantHorizonsCompat.registerEvent();
      }
   }

   @SubscribeEvent
   public static void onInterModProcess(InterModProcessEvent event) {
      collectSCContentData();
      ReinforcedCauldronBlock.IReinforcedCauldronInteraction.bootStrap();
   }

   @SubscribeEvent
   public static void onRegisterTicketControllers(RegisterTicketControllersEvent event) {
      event.register(CAMERA_TICKET_CONTROLLER);
   }

   public static void collectSCContentData() {
      Map<PageGroup, List<ItemStack>> groupStacks = new EnumMap<>(PageGroup.class);

      for (Field field : SCContent.class.getFields()) {
         try {
            if (field.isAnnotationPresent(Reinforced.class)) {
               Block block = (Block)((DeferredBlock)field.get(null)).get();
               IReinforcedBlock rb = (IReinforcedBlock)block;
               IReinforcedBlock.VANILLA_TO_SECURITYCRAFT.put(rb.getVanillaBlock(), block);
               IReinforcedBlock.SECURITYCRAFT_TO_VANILLA.put(block, rb.getVanillaBlock());
            }

            if (field.isAnnotationPresent(HasManualPage.class)) {
               Object o = ((DeferredHolder)field.get(null)).get();
               HasManualPage hmp = field.getAnnotation(HasManualPage.class);
               Item item = ((ItemLike)o).asItem();
               PageGroup group = hmp.value();
               boolean wasNotAdded = false;
               Component title = Component.translatable("");
               String key = "help.";
               if (group != PageGroup.NONE) {
                  if (!groupStacks.containsKey(group)) {
                     groupStacks.put(group, new ArrayList<>());
                     title = Utils.localize(group.getTitle());
                     key = key + group.getSpecialInfoKey();
                     wasNotAdded = true;
                  }

                  groupStacks.get(group).add(new ItemStack(item));
               } else {
                  title = Utils.localize(item.getDescriptionId());
                  key = key + item.getDescriptionId().substring(5) + ".info";
               }

               if (group == PageGroup.NONE || wasNotAdded) {
                  SCManualItem.PAGES
                     .add(new SCManualPage(item, group, title, Component.translatable(key.replace("..", ".")), hmp.designedBy(), hmp.hasRecipeDescription()));
               }
            }
         } catch (IllegalArgumentException | IllegalAccessException e) {
            e.printStackTrace();
         }
      }

      groupStacks.forEach((groupx, list) -> groupx.setItems(Ingredient.of(list.stream())));
   }

   public void registerCommands(RegisterCommandsEvent event) {
      SCCommand.register(event.getDispatcher());
   }

   public static String getVersion() {
      return "v" + ((ModContainer)ModList.get().getModContainerById("securitycraft").get()).getModInfo().getVersion().toString();
   }

   public static ResourceLocation resLoc(String path) {
      return ResourceLocation.fromNamespaceAndPath("securitycraft", path);
   }

   public static ResourceLocation mcResLoc(String path) {
      return ResourceLocation.withDefaultNamespace(path);
   }
}
