package net.mehvahdjukaar.supplementaries.reg;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.misc.HolderRef;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.platform.TabAdderHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper.ItemToTabEvent;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.items.BambooSpikesTippedItem;
import net.mehvahdjukaar.supplementaries.common.items.CannonBoatItem;
import net.mehvahdjukaar.supplementaries.common.items.SignPostItem;
import net.mehvahdjukaar.supplementaries.common.worldgen.GalleonStructure;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerPattern;

public class ModCreativeTabs {
   public static final RegSupplier<CreativeModeTab> MOD_TAB = !CommonConfigs.General.CREATIVE_TAB.get()
      ? null
      : RegHelper.registerCreativeModeTab(
         Supplementaries.res("supplementaries"),
         c -> c.title(Component.translatable("tab.supplementaries.supplementaries")).icon(() -> ModRegistry.GLOBE_ITEM.get().getDefaultInstance())
      );
   public static final List<Consumer<ItemToTabEvent>> SYNCED_ADD_TO_TABS = new ArrayList<>();

   public static void init() {
      RegHelper.addItemsToTabsRegistration(ModCreativeTabs::registerItemsToTabs);
   }

   public static void registerItemsToTabs(ItemToTabEvent event) {
      TabAdderHelper adder = new TabAdderHelper(event, CommonConfigs::isEnabled).intoSingleTab(MOD_TAB);
      List<Supplier<? extends ItemLike>> sconces = new ArrayList<>(ModRegistry.SCONCES);
      sconces.add(ModRegistry.SCONCE_LEVER);
      adder.before(Items.LANTERN, CreativeModeTabs.FUNCTIONAL_BLOCKS, "sconce", sconces.toArray(Supplier[]::new));
      Provider holders = event.getParameters().holders();
      Map<HolderRef<Enchantment>, Supplier<Boolean>> enchantmentConfigs = Map.of(
         ModEnchantments.STASIS_ENCHANTMENT,
         CommonConfigs.Tools.STASIS_ENABLED,
         ModEnchantments.WHIMSY_ENCHANTMENT,
         CommonConfigs.Tools.WHIMSY_ENABLED,
         ModEnchantments.CAROUSEL_ENCHANTMENT,
         CommonConfigs.Tools.CAROUSEL_ENABLED
      );

      for (Entry<HolderRef<Enchantment>, Supplier<Boolean>> entry : enchantmentConfigs.entrySet()) {
         if (!entry.getValue().get()) {
            ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(entry.getKey().getHolder(holders), 1));
            event.remove(CreativeModeTabs.TOOLS_AND_UTILITIES, new ItemStack[]{book});
         }
      }

      adder.before(Items.CAMPFIRE, CreativeModeTabs.FUNCTIONAL_BLOCKS, "fire_pit", new Supplier[]{ModRegistry.FIRE_PIT});
      adder.before(Items.CHAIN, CreativeModeTabs.FUNCTIONAL_BLOCKS, "rope", new Supplier[]{ModRegistry.ROPE});
      adder.after(Items.PEARLESCENT_FROGLIGHT, CreativeModeTabs.FUNCTIONAL_BLOCKS, "end_stone_lamp", new Supplier[]{ModRegistry.END_STONE_LAMP});
      adder.after(Items.PEARLESCENT_FROGLIGHT, CreativeModeTabs.FUNCTIONAL_BLOCKS, "deepslate_lamp", new Supplier[]{ModRegistry.DEEPSLATE_LAMP});
      adder.after(Items.PEARLESCENT_FROGLIGHT, CreativeModeTabs.FUNCTIONAL_BLOCKS, "blackstone_lamp", new Supplier[]{ModRegistry.BLACKSTONE_LAMP});
      adder.after(Items.PEARLESCENT_FROGLIGHT, CreativeModeTabs.FUNCTIONAL_BLOCKS, "stone_lamp", new Supplier[]{ModRegistry.STONE_LAMP});
      adder.after(Items.SOUL_LANTERN, CreativeModeTabs.FUNCTIONAL_BLOCKS, "redstone_lantern", new Supplier[]{ModRegistry.REDSTONE_LANTERN});
      adder.after(Items.REDSTONE_TORCH, CreativeModeTabs.REDSTONE_BLOCKS, "redstone_lantern", new Supplier[]{ModRegistry.REDSTONE_LANTERN});
      adder.after(Items.DAMAGED_ANVIL, CreativeModeTabs.FUNCTIONAL_BLOCKS, "pedestal", new Supplier[]{ModRegistry.PEDESTAL});
      adder.after(Items.DECORATED_POT, CreativeModeTabs.FUNCTIONAL_BLOCKS, "pignata", new Supplier[]{ModRegistry.PIGNATA});
      adder.before(Items.COMPOSTER, CreativeModeTabs.FUNCTIONAL_BLOCKS, "blackboard", new Supplier[]{ModRegistry.BLACKBOARD});
      adder.before(Items.COMPOSTER, CreativeModeTabs.FUNCTIONAL_BLOCKS, "notice_board", new Supplier[]{ModRegistry.NOTICE_BOARD});
      adder.before(Items.COMPOSTER, CreativeModeTabs.FUNCTIONAL_BLOCKS, "clock_block", new Supplier[]{ModRegistry.CLOCK_BLOCK});
      adder.before(Items.COMPOSTER, CreativeModeTabs.FUNCTIONAL_BLOCKS, "pulley_block", new Supplier[]{ModRegistry.PULLEY_BLOCK});
      adder.after(Items.JUKEBOX, CreativeModeTabs.FUNCTIONAL_BLOCKS, "speaker_block", new Supplier[]{ModRegistry.SPEAKER_BLOCK});
      adder.after(Items.CAULDRON, CreativeModeTabs.FUNCTIONAL_BLOCKS, "cage", new Supplier[]{ModRegistry.CAGE});
      adder.after(Items.CAULDRON, CreativeModeTabs.FUNCTIONAL_BLOCKS, "globe_sepia", new Supplier[]{ModRegistry.GLOBE_SEPIA});
      adder.after(Items.CAULDRON, CreativeModeTabs.FUNCTIONAL_BLOCKS, "globe", new Supplier[]{ModRegistry.GLOBE});
      adder.after(Items.CAULDRON, CreativeModeTabs.FUNCTIONAL_BLOCKS, "hourglass", new Supplier[]{ModRegistry.HOURGLASS});
      adder.after(Items.CAULDRON, CreativeModeTabs.FUNCTIONAL_BLOCKS, "jar", new Supplier[]{ModRegistry.JAR});
      adder.after(Items.CAULDRON, CreativeModeTabs.FUNCTIONAL_BLOCKS, "goblet", new Supplier[]{ModRegistry.GOBLET});
      adder.after(Items.ARMOR_STAND, CreativeModeTabs.FUNCTIONAL_BLOCKS, "statue", new Supplier[]{ModRegistry.STATUE});
      adder.after(Items.FLOWER_POT, CreativeModeTabs.FUNCTIONAL_BLOCKS, "urn", new Supplier[]{ModRegistry.URN});
      adder.after(Items.FLOWER_POT, CreativeModeTabs.FUNCTIONAL_BLOCKS, "planter", new Supplier[]{ModRegistry.PLANTER});
      adder.after(Items.FLOWER_POT, CreativeModeTabs.FUNCTIONAL_BLOCKS, "flower_box", new Supplier[]{ModRegistry.FLOWER_BOX});
      adder.after(ItemTags.TRIM_TEMPLATES, CreativeModeTabs.INGREDIENTS, "galleon", new Supplier[]{ModRegistry.BLAST_TRIM_TEMPLATE});
      adder.before(Items.DRAGON_HEAD, CreativeModeTabs.FUNCTIONAL_BLOCKS, "enderman_head", new Supplier[]{ModRegistry.ENDERMAN_SKULL_ITEM});
      adder.after(Items.CREEPER_HEAD, CreativeModeTabs.FUNCTIONAL_BLOCKS, "spider_head", new Supplier[]{ModRegistry.SPIDER_SKULL_ITEM});
      adder.before(Items.SEA_PICKLE, CreativeModeTabs.NATURAL_BLOCKS, "barnacles", new Supplier[]{ModRegistry.BARNACLES});
      adder.before(
         Items.BOOKSHELF,
         CreativeModeTabs.FUNCTIONAL_BLOCKS,
         "timber_frame",
         new Supplier[]{ModRegistry.TIMBER_FRAME, ModRegistry.TIMBER_BRACE, ModRegistry.TIMBER_CROSS_BRACE}
      );
      if (CommonConfigs.Building.WAY_SIGN_ENABLED.get()) {
         for (Entry<WoodType, SignPostItem> v : ModRegistry.WAY_SIGN_ITEMS.entrySet()) {
            WoodType w = v.getKey();
            event.addAfter(CreativeModeTabs.FUNCTIONAL_BLOCKS, ix -> {
               if (!ix.is(ItemTags.HANGING_SIGNS)) {
                  return false;
               }

               Block bx = w.getBlockOfThis("hanging_sign");
               return bx != null && ix.is(bx.asItem());
            }, new ItemLike[]{(ItemLike)v.getValue()});
         }
      }

      if (CommonConfigs.Functional.CANNON_BOAT_ENABLED.get()) {
         for (Entry<WoodType, CannonBoatItem> v : ModRegistry.CANNON_BOAT_ITEMS.entrySet()) {
            WoodType w = v.getKey();
            event.addAfter(CreativeModeTabs.TOOLS_AND_UTILITIES, ix -> {
               if (!ix.is(ItemTags.CHEST_BOATS)) {
                  return false;
               }

               Item bx = w.getItemOfThis("chest_boat");
               return bx != null && ix.is(bx);
            }, new ItemLike[]{(ItemLike)v.getValue()});
         }
      }

      adder.before(Items.CHEST, CreativeModeTabs.FUNCTIONAL_BLOCKS, "doormat", new Supplier[]{ModRegistry.DOORMAT});
      adder.before(Items.CHEST, CreativeModeTabs.FUNCTIONAL_BLOCKS, "item_shelf", new Supplier[]{ModRegistry.ITEM_SHELF});
      Set<ItemLike> allCandles = new HashSet<>();
      List<Supplier<ItemLike>> candleSuppliers = new ArrayList<>();

      for (Supplier<? extends Block> b : ModRegistry.ALL_CANDLE_HOLDERS) {
         Item i = b.get().asItem();
         if (allCandles.contains(i)) {
            throw new AssertionError("Duplicate candle holder item in creative tab registration: " + i + "How??");
         }

         allCandles.add(i);
         candleSuppliers.add(() -> i);
      }

      adder.after(ItemTags.CANDLES, CreativeModeTabs.FUNCTIONAL_BLOCKS, "candle_holder", candleSuppliers.toArray(Supplier[]::new));
      adder.after(ItemTags.CANDLES, CreativeModeTabs.COLORED_BLOCKS, "candle_holder", candleSuppliers.toArray(Supplier[]::new));
      adder.after(Items.ENDER_CHEST, CreativeModeTabs.FUNCTIONAL_BLOCKS, "safe", new Supplier[]{ModRegistry.SAFE});
      adder.before(Items.SHULKER_BOX, CreativeModeTabs.FUNCTIONAL_BLOCKS, "sack", new Supplier[]{ModRegistry.SACK});
      adder.after(Items.PINK_SHULKER_BOX, CreativeModeTabs.FUNCTIONAL_BLOCKS, "trapped_present", ModRegistry.TRAPPED_PRESENTS.values().toArray(Supplier[]::new));
      adder.after(Items.PINK_SHULKER_BOX, CreativeModeTabs.FUNCTIONAL_BLOCKS, "present", ModRegistry.PRESENTS.values().toArray(Supplier[]::new));
      adder.after(Items.PINK_SHULKER_BOX, CreativeModeTabs.COLORED_BLOCKS, "trapped_present", ModRegistry.TRAPPED_PRESENTS.values().toArray(Supplier[]::new));
      adder.after(Items.PINK_SHULKER_BOX, CreativeModeTabs.COLORED_BLOCKS, "present", ModRegistry.PRESENTS.values().toArray(Supplier[]::new));
      adder.event().addAfter(CreativeModeTabs.FUNCTIONAL_BLOCKS, ix -> ix.is(Items.INFESTED_DEEPSLATE), makeSpikeItems());
      adder.after(Items.INFESTED_DEEPSLATE, CreativeModeTabs.FUNCTIONAL_BLOCKS, "fodder", new Supplier[]{ModRegistry.FODDER});
      adder.after(Items.INFESTED_DEEPSLATE, CreativeModeTabs.FUNCTIONAL_BLOCKS, "sugar_cube", new Supplier[]{ModRegistry.SUGAR_CUBE});
      adder.after(Items.INFESTED_DEEPSLATE, CreativeModeTabs.FUNCTIONAL_BLOCKS, "feather_block", new Supplier[]{ModRegistry.FEATHER_BLOCK});
      adder.after(Items.INFESTED_DEEPSLATE, CreativeModeTabs.FUNCTIONAL_BLOCKS, "flint_block", new Supplier[]{ModRegistry.FLINT_BLOCK});
      adder.after(Items.INFESTED_DEEPSLATE, CreativeModeTabs.FUNCTIONAL_BLOCKS, "gravel_bricks", new Supplier[]{ModRegistry.SUS_GRAVEL_BRICKS});
      adder.after(Items.INFESTED_DEEPSLATE, CreativeModeTabs.FUNCTIONAL_BLOCKS, "slidy_block", new Supplier[]{ModRegistry.SLIDY_BLOCK});
      adder.after(ItemTags.BANNERS, CreativeModeTabs.FUNCTIONAL_BLOCKS, "awning", ModRegistry.AWNINGS.values().toArray(Supplier[]::new));
      adder.after(ItemTags.BANNERS, CreativeModeTabs.COLORED_BLOCKS, "awning", ModRegistry.AWNINGS.values().toArray(Supplier[]::new));
      if (CommonConfigs.isEnabled("bunting")) {
         event.addAfter(
            CreativeModeTabs.FUNCTIONAL_BLOCKS, ix -> ix.is(ItemTags.BANNERS), new ItemLike[]{(ItemLike)ModRegistry.BUNTING_BLOCKS.get(DyeColor.WHITE).get()}
         );
         event.addAfter(
            CreativeModeTabs.COLORED_BLOCKS,
            ix -> ix.is(ItemTags.BANNERS),
            (ItemLike[])ModRegistry.BUNTING_BLOCKS.values().stream().map(Supplier::get).toArray(Block[]::new)
         );
      }

      if (CommonConfigs.Functional.GALLEONS_ENABLED.get()) {
         adder.after(
            ItemTags.BANNERS,
            CreativeModeTabs.FUNCTIONAL_BLOCKS,
            "flag",
            new Supplier[]{
               () -> GalleonStructure.getGalleonFlag(
                  (HolderGetter<BannerPattern>)event.getParameters().holders().lookup(Registries.BANNER_PATTERN).orElseThrow()
               )
            }
         );
      }

      adder.after(ItemTags.BANNERS, CreativeModeTabs.FUNCTIONAL_BLOCKS, "flag", ModRegistry.FLAGS.values().toArray(Supplier[]::new));
      adder.after(ItemTags.BANNERS, CreativeModeTabs.COLORED_BLOCKS, "flag", ModRegistry.FLAGS.values().toArray(Supplier[]::new));
      adder.before(Items.DISPENSER, CreativeModeTabs.REDSTONE_BLOCKS, "cannon", new Supplier[]{ModRegistry.CANNON});
      adder.after(
         ix -> ix.getItem().components().get(DataComponents.JUKEBOX_PLAYABLE) != null,
         CreativeModeTabs.TOOLS_AND_UTILITIES,
         "music_disc_heave_ho",
         new Supplier[]{ModRegistry.PIRATE_DISC}
      );
      adder.after(Items.LAVA_BUCKET, CreativeModeTabs.TOOLS_AND_UTILITIES, "lumisene", new Supplier[]{ModFluids.LUMISENE_BUCKET});
      adder.after(Items.HONEY_BOTTLE, CreativeModeTabs.FOOD_AND_DRINKS, "lumisene_bottle", new Supplier[]{ModFluids.LUMISENE_BOTTLE});
      adder.after(Items.FIREWORK_ROCKET, CreativeModeTabs.TOOLS_AND_UTILITIES, "confetti_popper", new Supplier[]{ModRegistry.CONFETTI_POPPER});
      adder.after(Items.TNT_MINECART, CreativeModeTabs.REDSTONE_BLOCKS, "dispenser_minecart", new Supplier[]{ModRegistry.DISPENSER_MINECART_ITEM});
      adder.after(Items.REDSTONE_TORCH, CreativeModeTabs.REDSTONE_BLOCKS, "sconce_lever", new Supplier[]{ModRegistry.SCONCE_LEVER});
      adder.before(Items.LEVER, CreativeModeTabs.REDSTONE_BLOCKS, "crank", new Supplier[]{ModRegistry.CRANK});
      adder.before(Items.PISTON, CreativeModeTabs.REDSTONE_BLOCKS, "turn_table", new Supplier[]{ModRegistry.TURN_TABLE});
      adder.before(Items.PISTON, CreativeModeTabs.REDSTONE_BLOCKS, "spring_launcher", new Supplier[]{ModRegistry.SPRING_LAUNCHER});
      adder.after(Items.NOTE_BLOCK, CreativeModeTabs.REDSTONE_BLOCKS, "speaker_block", new Supplier[]{ModRegistry.SPEAKER_BLOCK});
      adder.after(Items.HOPPER, CreativeModeTabs.REDSTONE_BLOCKS, "faucet", new Supplier[]{ModRegistry.FAUCET});
      adder.before(Items.TARGET, CreativeModeTabs.REDSTONE_BLOCKS, "cog_block", new Supplier[]{ModRegistry.COG_BLOCK});
      adder.before(Items.NOTE_BLOCK, CreativeModeTabs.REDSTONE_BLOCKS, "bellows", new Supplier[]{ModRegistry.BELLOWS});
      adder.after(Items.OBSERVER, CreativeModeTabs.REDSTONE_BLOCKS, "crystal_display", new Supplier[]{ModRegistry.CRYSTAL_DISPLAY});
      adder.after(Items.OBSERVER, CreativeModeTabs.REDSTONE_BLOCKS, "relayer", new Supplier[]{ModRegistry.RELAYER});
      adder.after(Items.OBSERVER, CreativeModeTabs.REDSTONE_BLOCKS, "grouper", new Supplier[]{ModRegistry.GROUPER});
      adder.after(Items.LIGHTNING_ROD, CreativeModeTabs.REDSTONE_BLOCKS, "wind_vane", new Supplier[]{ModRegistry.WIND_VANE});
      adder.after(Items.IRON_DOOR, CreativeModeTabs.REDSTONE_BLOCKS, "netherite_door", new Supplier[]{ModRegistry.NETHERITE_DOOR});
      adder.after(Items.IRON_DOOR, CreativeModeTabs.REDSTONE_BLOCKS, "gold_door", new Supplier[]{ModRegistry.GOLD_DOOR});
      adder.after(Items.IRON_TRAPDOOR, CreativeModeTabs.REDSTONE_BLOCKS, "netherite_trapdoor", new Supplier[]{ModRegistry.NETHERITE_TRAPDOOR});
      adder.after(Items.IRON_TRAPDOOR, CreativeModeTabs.REDSTONE_BLOCKS, "gold_trapdoor", new Supplier[]{ModRegistry.GOLD_TRAPDOOR});
      adder.before(Items.OAK_DOOR, CreativeModeTabs.REDSTONE_BLOCKS, "lock_block", new Supplier[]{ModRegistry.LOCK_BLOCK});
      adder.before(Items.REDSTONE_LAMP, CreativeModeTabs.REDSTONE_BLOCKS, "redstone_illuminator", new Supplier[]{ModRegistry.REDSTONE_ILLUMINATOR});
      adder.after(Items.END_CRYSTAL, CreativeModeTabs.COMBAT, "cannonball", new Supplier[]{ModRegistry.CANNONBALL_ITEM});
      adder.after(Items.END_CRYSTAL, CreativeModeTabs.COMBAT, "bomb", new Supplier[]{ModRegistry.BOMB_ITEM, ModRegistry.BOMB_BLUE_ITEM});
      adder.before(Items.BOW, CreativeModeTabs.COMBAT, "quiver", new Supplier[]{ModRegistry.QUIVER_ITEM});
      adder.after(Items.CLOCK, CreativeModeTabs.TOOLS_AND_UTILITIES, "altimeter", new Supplier[]{ModRegistry.ALTIMETER_ITEM});
      adder.after(Items.MAP, CreativeModeTabs.TOOLS_AND_UTILITIES, "slice_map", new Supplier[]{ModRegistry.SLICE_MAP});
      adder.before(Items.LIGHT_WEIGHTED_PRESSURE_PLATE, CreativeModeTabs.BUILDING_BLOCKS, "gold_door", new Supplier[]{ModRegistry.GOLD_DOOR});
      adder.before(Items.LIGHT_WEIGHTED_PRESSURE_PLATE, CreativeModeTabs.BUILDING_BLOCKS, "gold_trapdoor", new Supplier[]{ModRegistry.GOLD_TRAPDOOR});
      adder.after(Items.NETHERITE_BLOCK, CreativeModeTabs.BUILDING_BLOCKS, "netherite_trapdoor", new Supplier[]{ModRegistry.NETHERITE_TRAPDOOR});
      adder.after(Items.NETHERITE_BLOCK, CreativeModeTabs.BUILDING_BLOCKS, "netherite_door", new Supplier[]{ModRegistry.NETHERITE_DOOR});
      adder.after(Items.SMALL_DRIPLEAF, CreativeModeTabs.NATURAL_BLOCKS, "flax", new Supplier[]{ModRegistry.FLAX_WILD});
      adder.after(Items.BEETROOT_SEEDS, CreativeModeTabs.NATURAL_BLOCKS, "flax", new Supplier[]{ModRegistry.FLAX_SEEDS_ITEM});
      adder.after(Items.HAY_BLOCK, CreativeModeTabs.NATURAL_BLOCKS, "flax", new Supplier[]{ModRegistry.FLAX_BLOCK});
      adder.after(Items.GRAVEL, CreativeModeTabs.NATURAL_BLOCKS, "raked_gravel", new Supplier[]{ModRegistry.RAKED_GRAVEL});
      adder.after(Items.PUMPKIN_PIE, CreativeModeTabs.FOOD_AND_DRINKS, "candy", new Supplier[]{ModRegistry.CANDY_ITEM});
      adder.after(Items.PUMPKIN_PIE, CreativeModeTabs.FOOD_AND_DRINKS, "pancake", new Supplier[]{ModRegistry.PANCAKE_ITEM});
      adder.after(Items.NETHER_BRICK, CreativeModeTabs.INGREDIENTS, "ash_bricks", new Supplier[]{ModRegistry.ASH_BRICK_ITEM});
      adder.after(Items.GLOW_INK_SAC, CreativeModeTabs.INGREDIENTS, "antique_ink", new Supplier[]{ModRegistry.ANTIQUE_INK});
      adder.after(Items.WHEAT, CreativeModeTabs.INGREDIENTS, "flax", new Supplier[]{ModRegistry.FLAX_ITEM});
      adder.before(Items.PAPER, CreativeModeTabs.INGREDIENTS, "ash", new Supplier[]{ModRegistry.ASH_BLOCK});
      adder.after(Items.PILLAGER_SPAWN_EGG, CreativeModeTabs.SPAWN_EGGS, "plunderer", new Supplier[]{ModRegistry.PLUNDERER_SPAWN_EGG_ITEM});
      adder.before(Items.BRICKS, CreativeModeTabs.BUILDING_BLOCKS, "ash_bricks", ModRegistry.ASH_BRICKS_BLOCKS.values().toArray(Supplier[]::new));
      adder.after(Items.REINFORCED_DEEPSLATE, CreativeModeTabs.BUILDING_BLOCKS, "gravel_bricks", new Supplier[]{ModRegistry.SUS_GRAVEL_BRICKS});
      adder.after(Items.REINFORCED_DEEPSLATE, CreativeModeTabs.BUILDING_BLOCKS, "gravel_bricks", new Supplier[]{ModRegistry.GRAVEL_BRICKS});
      adder.after(Items.REINFORCED_DEEPSLATE, CreativeModeTabs.BUILDING_BLOCKS, "slidy_block", new Supplier[]{ModRegistry.SLIDY_BLOCK});
      adder.before(Items.FISHING_ROD, CreativeModeTabs.TOOLS_AND_UTILITIES, "lunch_basket", new Supplier[]{ModRegistry.LUNCH_BASKET_ITEM});
      adder.after(Items.GUSTER_BANNER_PATTERN, CreativeModeTabs.INGREDIENTS, "dragon_banner_pattern", new Supplier[]{ModRegistry.DRAGON_PATTERN});
      adder.before(Items.FLINT_AND_STEEL, CreativeModeTabs.TOOLS_AND_UTILITIES, "wrench", new Supplier[]{ModRegistry.WRENCH});
      adder.before(Items.FLINT_AND_STEEL, CreativeModeTabs.TOOLS_AND_UTILITIES, "key", new Supplier[]{ModRegistry.KEY_ITEM});
      adder.before(Items.FLINT_AND_STEEL, CreativeModeTabs.TOOLS_AND_UTILITIES, "slingshot", new Supplier[]{ModRegistry.SLINGSHOT_ITEM});
      adder.before(Items.FLINT_AND_STEEL, CreativeModeTabs.TOOLS_AND_UTILITIES, "rope_arrow", new Supplier[]{ModRegistry.ROPE_ARROW_ITEM});
      adder.before(Items.FLINT_AND_STEEL, CreativeModeTabs.TOOLS_AND_UTILITIES, "soap", new Supplier[]{ModRegistry.SOAP});
      adder.before(Items.FLINT_AND_STEEL, CreativeModeTabs.TOOLS_AND_UTILITIES, "bubble_blower", new Supplier[]{() -> {
         ItemStack item = ModRegistry.BUBBLE_BLOWER.get().getDefaultInstance();
         item.set(ModComponents.CHARGES.get(), (Integer)item.get(ModComponents.MAX_CHARGES.get()));
         return item;
      }});
      adder.after(ix -> ix.getItem() instanceof DyeItem, CreativeModeTabs.INGREDIENTS, "soap", new Supplier[]{ModRegistry.SOAP});
      adder.after(Items.SPECTRAL_ARROW, CreativeModeTabs.COMBAT, "rope_arrow", new Supplier[]{ModRegistry.ROPE_ARROW_ITEM});
      adder.after(Items.LEAD, CreativeModeTabs.TOOLS_AND_UTILITIES, "flute", new Supplier[]{ModRegistry.FLUTE_ITEM});
      adder.after(Items.MOSSY_STONE_BRICK_WALL, CreativeModeTabs.BUILDING_BLOCKS, "stone_tile", ModRegistry.STONE_TILE_BLOCKS.values().toArray(Supplier[]::new));
      adder.after(
         Items.POLISHED_BLACKSTONE_BRICK_WALL,
         CreativeModeTabs.BUILDING_BLOCKS,
         "blackstone_tile",
         ModRegistry.BLACKSTONE_TILE_BLOCKS.values().toArray(Supplier[]::new)
      );
      adder.add(CreativeModeTabs.BUILDING_BLOCKS, "lapis_bricks", ModRegistry.LAPIS_BRICKS_BLOCKS.values().toArray(Supplier[]::new));
      adder.add(CreativeModeTabs.BUILDING_BLOCKS, "checker_block", new Supplier[]{ModRegistry.CHECKER_BLOCK, ModRegistry.CHECKER_SLAB});
      adder.add(CreativeModeTabs.BUILDING_BLOCKS, "fine_wood", new Supplier[]{ModRegistry.FINE_WOOD, ModRegistry.FINE_WOOD_STAIRS, ModRegistry.FINE_WOOD_SLAB});
      adder.add(CreativeModeTabs.BUILDING_BLOCKS, "daub", new Supplier[]{ModRegistry.DAUB});
      adder.add(
         CreativeModeTabs.BUILDING_BLOCKS, "wattle_and_daub", new Supplier[]{ModRegistry.DAUB_FRAME, ModRegistry.DAUB_BRACE, ModRegistry.DAUB_CROSS_BRACE}
      );
      adder.add(CreativeModeTabs.BUILDING_BLOCKS, "wicker_fence", new Supplier[]{ModRegistry.WICKER_FENCE});
      adder.after(Items.IRON_BARS, CreativeModeTabs.BUILDING_BLOCKS, "gold_bars", new Supplier[]{ModRegistry.GOLD_BARS});
      adder.after(Items.IRON_BARS, CreativeModeTabs.BUILDING_BLOCKS, "iron_gate", new Supplier[]{ModRegistry.IRON_GATE});
      if (CompatHandler.QUARK && QuarkCompat.isGoldBarsOn()) {
         adder.after("quark:gold_bars", CreativeModeTabs.BUILDING_BLOCKS, "iron_gate", new Supplier[]{ModRegistry.GOLD_GATE});
      } else if (CommonConfigs.Building.GOLD_BARS_ENABLED.get()) {
         adder.after(ModRegistry.GOLD_BARS.get().asItem(), CreativeModeTabs.BUILDING_BLOCKS, "iron_gate", new Supplier[]{ModRegistry.GOLD_GATE});
      }

      adder.before(Items.COAL_BLOCK, CreativeModeTabs.BUILDING_BLOCKS, "soap", new Supplier[]{ModRegistry.SOAP_BLOCK});
      adder.before(Items.OAK_FENCE_GATE, CreativeModeTabs.REDSTONE_BLOCKS, "iron_gate", new Supplier[]{ModRegistry.IRON_GATE});
      adder.after(Items.ARMOR_STAND, CreativeModeTabs.FUNCTIONAL_BLOCKS, "hat_stand", new Supplier[]{ModRegistry.HAT_STAND});
      CompatHandler.addItemsToTabs(event);
      SYNCED_ADD_TO_TABS.forEach(o -> o.accept(event));
   }

   private static ItemStack[] makeSpikeItems() {
      ArrayList<ItemStack> items = new ArrayList<>();
      if (CommonConfigs.Functional.BAMBOO_SPIKES_ENABLED.get()) {
         items.add(ModRegistry.BAMBOO_SPIKES_ITEM.get().getDefaultInstance());
         if (CommonConfigs.Functional.TIPPED_SPIKES_ENABLED.get() && CommonConfigs.Functional.TIPPED_SPIKES_TAB.get()) {
            items.add(BambooSpikesTippedItem.createItemStack(Potions.POISON));
            items.add(BambooSpikesTippedItem.createItemStack(Potions.LONG_POISON));
            items.add(BambooSpikesTippedItem.createItemStack(Potions.STRONG_POISON));

            for (Reference<Potion> potion : BuiltInRegistries.POTION.holders().toList()) {
               if (potion != Potions.POISON
                  && potion != Potions.LONG_POISON
                  && potion != Potions.STRONG_POISON
                  && BambooSpikesTippedItem.isPotionValid(new PotionContents(potion))) {
                  items.add(BambooSpikesTippedItem.createItemStack(potion));
               }
            }
         }
      }

      return items.toArray(ItemStack[]::new);
   }
}
