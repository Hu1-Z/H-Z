package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper.ItemToTabEvent;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.integration.platform.CompatHandlerImpl;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class CompatHandler {
   public static final boolean AMENDMENTS = isLoaded("amendments");
   public static final boolean QUARK = isLoaded("quark");
   public static final boolean TWILIGHTFOREST = isLoaded("twilightforest");
   public static final boolean SODIUM = isLoaded("sodium");
   public static final boolean EMBEDDIUM = isLoaded("embeddium");
   public static final boolean JEI = isLoaded("jei");
   public static final boolean REI = isLoaded("roughlyenoughitems");
   public static final boolean EMI = isLoaded("emi");
   public static final boolean EMF = isLoaded("entity_model_features");
   public static final boolean DECO_BLOCKS = isLoaded("decorative_blocks");
   public static final boolean GOATED = isLoaded("goated");
   public static final boolean IRIS = isLoaded("goated") || isLoaded("oculus");
   public static final boolean IMMEDIATELY_FAST = isLoaded("immediatelyfast");
   public static final boolean CONFIGURED = isLoaded("configured");
   public static final boolean SOUL_FIRED;
   public static final boolean OREGANIZED;
   public static final boolean CREATE;
   public static final boolean TORCHSLAB;
   public static final boolean CURIOS;
   public static final boolean TRINKETS;
   public static final boolean FARMERS_DELIGHT;
   public static final boolean INFERNALEXP;
   public static final boolean ENVIRONMENTAL;
   public static final boolean INSPIRATIONS;
   public static final boolean FRAMEDBLOCKS;
   public static final boolean RGBLIB;
   public static final boolean ENDERGETIC;
   public static final boolean CAVERNS_AND_CHASMS;
   public static final boolean VANILLA_BACKPORT;
   public static final boolean DECO_BLOCKS_ABNORMALS;
   public static final boolean MUCH_MORE_MOD_COMPAT;
   public static final boolean AUTUMNITY;
   public static final boolean BUZZIER_BEES;
   public static final boolean FLYWHEEL;
   public static final boolean REPURPOSED_STRUCTURES;
   public static final boolean TETRA;
   public static final boolean POKECUBE_LEGENDS;
   public static final boolean POKECUBE;
   public static final boolean DYNAMICTREES;
   public static final boolean MOREMINECARTS;
   public static final boolean HABITAT;
   public static final boolean SIMPLEFARMING;
   public static final boolean ATMOSPHERIC;
   public static final boolean ENCHANTEDBOOKREDESIGN;
   public static final boolean EXPOSURE;
   public static final boolean COMPUTERCRAFT;
   public static final boolean NETHERSDELIGHT;
   public static final boolean DOUBLEDOORS;
   public static final boolean MALUM;
   public static final boolean BOTANIA;
   public static final boolean MAPATLAS;
   public static final boolean SUPPSQUARED;
   public static final boolean WAYSTONES;
   public static final boolean OVERWEIGHT_FARMING;
   public static final boolean SNOWYSPIRIT;
   public static final boolean HAUNTEDHARVEST;
   public static final boolean CLOTH_CONFIG;
   public static final boolean YACL;
   public static final boolean FLAN;
   public static final boolean BREEZY;
   public static final boolean WILDER_WILD;
   public static final boolean SHIMMER;
   public static final boolean POLYTONE;
   public static final boolean BUMBLEZONE;
   public static final boolean CAVE_ENHANCEMENTS;
   public static final boolean CUSTOM_PLAYER_MODELS;
   public static final boolean FARMERS_RESPRITE;
   public static final boolean ARCHITECTS_PALETTE;
   public static final boolean OPTIFINE;
   public static final boolean SHULKER_BOX_TOOLTIP;

   private static boolean isLoaded(String name) {
      return PlatHelper.isModLoaded(name);
   }

   public static void setup() {
      setupPlat();
      if (COMPUTERCRAFT) {
         CCCompat.setup();
      }

      if (SOUL_FIRED) {
         SoulFiredCompat.setup();
      }

      if (SHULKER_BOX_TOOLTIP) {
         ShulkerBoxTooltipCompat.setup();
      }
   }

   public static void initOptionalRegistries() {
      if (FARMERS_DELIGHT) {
         FarmersDelightCompat.init();
      }

      if (DECO_BLOCKS) {
         DecoBlocksCompat.init();
      }

      if (QUARK) {
         QuarkCompat.init();
      }

      if (ENDERGETIC) {
         EndergeticCompat.init();
      }

      if (VANILLA_BACKPORT) {
         VanillaBackportCompat.init();
      }

      initPlat();
      if (CAVERNS_AND_CHASMS) {
         ModRegistry.SCONCES.add(ModRegistry.SCONCE_ITEM_GREEN);
      }

      if (INFERNALEXP) {
         InfernalExpCompat.init();
      }

      if (ARCHITECTS_PALETTE) {
         ArchitectsPalCompat.init();
      }

      if (COMPUTERCRAFT) {
         CCCompat.init();
      }

      if (CURIOS) {
         CuriosCompat.init();
      }

      if (TRINKETS) {
         TrinketsCompat.init();
      }
   }

   private static boolean isClassPresent(String s) {
      try {
         Class.forName(s);
         return true;
      } catch (ClassNotFoundException e) {
         return false;
      }
   }

   public static void addItemsToTabs(ItemToTabEvent event) {
   }

   public static Block DynTreesGetOptionalDynamicSapling(Item item, Level level, BlockPos worldPosition) {
      return null;
   }

   public static IKeyLockable.KeyStatus getKeyFromModsSlots(Player player, String key) {
      IKeyLockable.KeyStatus status = IKeyLockable.KeyStatus.NO_KEY;
      if (CURIOS) {
         status = CuriosCompat.getKey(player, key);
         if (status != IKeyLockable.KeyStatus.NO_KEY) {
            return status;
         }
      }

      if (TRINKETS) {
         status = TrinketsCompat.getKey(player, key);
         if (status != IKeyLockable.KeyStatus.NO_KEY) {
            return status;
         }
      }

      return status;
   }

   @NotNull
   public static SlotReference getQuiverFromModsSlots(Player player) {
      SlotReference stack = SlotReference.EMPTY;
      if (CURIOS) {
         stack = CuriosCompat.getQuiver(player);
         if (!stack.isEmpty()) {
            return stack;
         }
      }

      if (TRINKETS) {
         stack = TrinketsCompat.getQuiver(player);
         if (!stack.isEmpty()) {
            return stack;
         }
      }

      return stack;
   }

   static {
      if (isLoaded("soul_fire_d")) {
      }

      SOUL_FIRED = false;
      OREGANIZED = isLoaded("oreganized");
      CREATE = isLoaded("create") && !PlatHelper.getPlatform().isFabric();
      TORCHSLAB = isLoaded("torchslabmod");
      CURIOS = isLoaded("curios") || isClassPresent("top.theillusivec4.curios.api.CuriosApi");
      TRINKETS = isLoaded("trinkets") || isClassPresent("dev.emi.trinkets.api.TrinketsApi");
      INFERNALEXP = isLoaded("infernalexp");
      ENVIRONMENTAL = isLoaded("environmental");
      INSPIRATIONS = isLoaded("inspirations");
      FRAMEDBLOCKS = isLoaded("framedblocks");
      RGBLIB = isLoaded("rgblib");
      ENDERGETIC = isLoaded("endergetic");
      CAVERNS_AND_CHASMS = isLoaded("caverns_and_chasms");
      VANILLA_BACKPORT = isLoaded("vanillabackport");
      DECO_BLOCKS_ABNORMALS = isLoaded("decorative_blocks_abnormals");
      MUCH_MORE_MOD_COMPAT = isLoaded("muchmoremodcompat");
      AUTUMNITY = isLoaded("autumnity");
      BUZZIER_BEES = isLoaded("buzzier_bees");
      FLYWHEEL = isLoaded("flywheel");
      REPURPOSED_STRUCTURES = isLoaded("repurposed_structures");
      TETRA = isLoaded("tetra");
      POKECUBE_LEGENDS = isLoaded("pokecube_legends");
      POKECUBE = isLoaded("pokecube");
      DYNAMICTREES = isLoaded("dynamictrees");
      MOREMINECARTS = isLoaded("moreminecarts");
      HABITAT = isLoaded("habitat");
      SIMPLEFARMING = isLoaded("simplefarming");
      ATMOSPHERIC = isLoaded("atmospheric");
      ENCHANTEDBOOKREDESIGN = isLoaded("enchantedbookredesign");
      EXPOSURE = isLoaded("exposure");
      COMPUTERCRAFT = isLoaded("computercraft");
      NETHERSDELIGHT = isLoaded("nethers_delight");
      DOUBLEDOORS = isLoaded("doubledoors");
      MALUM = isLoaded("malum");
      BOTANIA = isLoaded("botania");
      MAPATLAS = isLoaded("map_atlases");
      SUPPSQUARED = isLoaded("suppsquared");
      WAYSTONES = PlatHelper.getPlatform().isForge() ? isLoaded("waystones") : isLoaded("fwaystones");
      OVERWEIGHT_FARMING = isLoaded("overweight_farming");
      SNOWYSPIRIT = isLoaded("snowyspirit");
      HAUNTEDHARVEST = isLoaded("hauntedharvest");
      CLOTH_CONFIG = isLoaded("cloth_config");
      YACL = isLoaded("yet_another_config_lib_v3");
      FLAN = isLoaded("flan");
      BREEZY = isLoaded("breezy");
      WILDER_WILD = isLoaded("wilder-wild");
      SHIMMER = isLoaded("shimmer");
      POLYTONE = isLoaded("polytone");
      BUMBLEZONE = isLoaded("the_bumblezone");
      CAVE_ENHANCEMENTS = isLoaded("cave_enhancements");
      CUSTOM_PLAYER_MODELS = isLoaded("cpm");
      FARMERS_RESPRITE = isLoaded("farmersrespite");
      ARCHITECTS_PALETTE = isLoaded("architects_palette");
      SHULKER_BOX_TOOLTIP = isLoaded("shulkerboxtooltip");
      boolean of = false;
      if (PlatHelper.getPhysicalSide().isClient()) {
         try {
            Class.forName("net.optifine.Config");
            of = true;
         } catch (ClassNotFoundException var4) {
         }
      }

      OPTIFINE = of;
      boolean fd = false;
      if (isLoaded("farmersdelight")) {
         try {
            Class.forName("vectorwing.farmersdelight.FarmersDelight");
            fd = true;
         } catch (Exception e) {
            Supplementaries.LOGGER.error("Farmers Delight Refabricated is not installed. Disabling Farmers Delight Module");
         }
      }

      FARMERS_DELIGHT = fd;
   }

   public static void setupPlat() {
      CompatHandlerImpl.setupPlat();
   }

   public static void initPlat() {
      CompatHandlerImpl.initPlat();
   }
}
