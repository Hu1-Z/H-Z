package net.mehvahdjukaar.supplementaries.reg;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.AdditionalItemPlacement;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.AdditionalItemPlacementsAPI;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.misc.Registrator;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.set.BlockSetAPI;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AwningBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BuntingCeilingBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BuntingWallBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CandleHolderBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlagBlock;
import net.mehvahdjukaar.supplementaries.common.events.overrides.SuppAdditionalPlacement;
import net.mehvahdjukaar.supplementaries.common.items.BuntingItem;
import net.mehvahdjukaar.supplementaries.common.items.CannonBoatItem;
import net.mehvahdjukaar.supplementaries.common.items.FlagItem;
import net.mehvahdjukaar.supplementaries.common.items.PresentItem;
import net.mehvahdjukaar.supplementaries.common.items.SignPostItem;
import net.mehvahdjukaar.supplementaries.common.items.components.LunchBaskedContent;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.BuzzierBeesCompat;
import net.mehvahdjukaar.supplementaries.integration.CaveEnhancementsCompat;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockBehaviour.StatePredicate;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

public class RegUtils {
   protected static final StatePredicate NEVER = (state, reader, pos) -> false;

   public static void initDynamicRegistry() {
      BlockSetAPI.addDynamicRegistration("supplementaries", RegUtils::registerSignPostItems, BuiltInRegistries.ITEM);
      BlockSetAPI.addDynamicRegistration("supplementaries", RegUtils::registerCannonBoatItems, BuiltInRegistries.ITEM);
      RegHelper.addExtraBEBlockStatesRegistration(
         event -> event.addBlocks(
            BlockEntityType.SKULL, new Block[]{(Block)ModRegistry.SPIDER_SKULL_BLOCK.get(), (Block)ModRegistry.SPIDER_SKULL_BLOCK_WALL.get()}
         )
      );
   }

   public static void registerAdditionalPlacements() {
      AdditionalItemPlacementsAPI.registerSimplePlacement(ModRegistry.PANCAKE_ITEM.get(), ModRegistry.PANCAKE.get());
      if (CommonConfigs.Tweaks.PLACEABLE_STICKS.get()) {
         AdditionalItemPlacementsAPI.registerPlacement(Items.STICK, new SuppAdditionalPlacement(ModRegistry.STICK_BLOCK.get()));
      }

      if (CommonConfigs.Tweaks.PLACEABLE_RODS.get()) {
         AdditionalItemPlacementsAPI.registerPlacement(Items.BLAZE_ROD, new SuppAdditionalPlacement(ModRegistry.BLAZE_ROD_BLOCK.get()));
         AdditionalItemPlacementsAPI.registerPlacement(Items.BREEZE_ROD, new SuppAdditionalPlacement(ModRegistry.BREEZE_ROD_BLOCK.get()));
      }

      if (CommonConfigs.Tweaks.PLACEABLE_GUNPOWDER.get()) {
         AdditionalItemPlacementsAPI.registerPlacement(Items.GUNPOWDER, new SuppAdditionalPlacement(ModRegistry.GUNPOWDER_BLOCK.get()));
      }

      if (CommonConfigs.Tools.LUNCH_BOX_PLACEABLE.get()) {
         AdditionalItemPlacementsAPI.registerPlacement(ModRegistry.LUNCH_BASKET_ITEM.get(), new AdditionalItemPlacement(ModRegistry.LUNCH_BASKET.get()) {
            public InteractionResult overrideUseOn(UseOnContext pContext, FoodProperties foodProperties) {
               if (!pContext.getPlayer().isSecondaryUseActive()) {
                  return InteractionResult.PASS;
               }

               ItemStack basket = pContext.getItemInHand();
               LunchBaskedContent content = (LunchBaskedContent)basket.get(ModComponents.LUNCH_BASKET_CONTENT.get());
               return content != null && content.canEatFrom() ? InteractionResult.PASS : super.overrideUseOn(pContext, foodProperties);
            }
         });
      }
   }

   public static <T extends Item> Supplier<T> regItem(String name, Supplier<T> sup) {
      return RegHelper.registerItem(Supplementaries.res(name), sup);
   }

   public static <T extends BlockEntityType<E>, E extends BlockEntity> Supplier<T> regTile(String name, Supplier<T> sup) {
      return RegHelper.registerBlockEntityType(Supplementaries.res(name), sup);
   }

   public static <T extends Block> RegSupplier<T> regBlock(String name, Supplier<T> sup) {
      return RegHelper.registerBlock(Supplementaries.res(name), sup);
   }

   public static <T extends Block> RegSupplier<T> regWithItem(String name, Supplier<T> blockFactory) {
      return regWithItem(name, blockFactory, new net.minecraft.world.item.Item.Properties());
   }

   public static <T extends Block> RegSupplier<T> regWithItem(String name, Supplier<T> blockFactory, net.minecraft.world.item.Item.Properties properties) {
      RegSupplier<T> block = regBlock(name, blockFactory);
      regBlockItem(name, block, properties);
      return block;
   }

   public static RegSupplier<BlockItem> regBlockItem(String name, Supplier<? extends Block> blockSup, net.minecraft.world.item.Item.Properties properties) {
      return RegHelper.registerItem(Supplementaries.res(name), () -> new BlockItem(blockSup.get(), properties));
   }

   public static Map<DyeColor, Supplier<Block>> registerCandleHolders(ResourceLocation baseName) {
      return registerCandleHolders(baseName, CandleHolderBlock::getDefaultParticleOffsets);
   }

   public static Map<DyeColor, Supplier<Block>> registerCandleHolders(ResourceLocation baseName, Function<BlockState, List<Vec3>> particleOffsets) {
      Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap();
      Properties prop = Properties.of().noCollission().pushReaction(PushReaction.DESTROY).noOcclusion().instabreak().sound(SoundType.LANTERN);
      Supplier<Block> block = RegHelper.registerBlockWithItem(baseName, () -> new CandleHolderBlock(null, prop, particleOffsets));
      map.put(null, block);

      for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
         String name = baseName.getPath() + "_" + color.getName();
         Supplier<Block> coloredBlock = RegHelper.registerBlockWithItem(baseName.withPath(name), () -> new CandleHolderBlock(color, prop, particleOffsets));
         map.put(color, coloredBlock);
      }

      ModRegistry.ALL_CANDLE_HOLDERS.addAll(map.values());
      if (CompatHandler.BUZZIER_BEES) {
         BuzzierBeesCompat.registerCandle(baseName, particleOffsets);
      }

      if (CompatHandler.CAVE_ENHANCEMENTS) {
         CaveEnhancementsCompat.registerCandle(baseName, particleOffsets);
      }

      return map;
   }

   public static Map<DyeColor, Supplier<Block>> registerBuntings(String baseName) {
      Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap();

      for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
         Properties prop = Properties.of().ignitedByLava().mapColor(color.getMapColor()).instabreak().noOcclusion().sound(SoundType.WOOL);
         Supplier<Block> wallBlock = regBlock(baseName + "_wall_" + color.getName(), () -> new BuntingWallBlock(color, prop));
         Supplier<Block> ceilingBlock = regBlock(baseName + "_" + color.getName(), () -> new BuntingCeilingBlock(color, prop));
         map.put(color, ceilingBlock);
         ModRegistry.BUNTING_WALL_BLOCKS.put(color, wallBlock);
         Supplier<Item> item = regItem(
            baseName + "_" + color.getName(),
            () -> new BuntingItem(color, ceilingBlock.get(), wallBlock.get(), new net.minecraft.world.item.Item.Properties(), Direction.UP)
         );
         ModRegistry.BUNTING_ITEMS.put(color, item);
      }

      return map;
   }

   public static Map<DyeColor, Supplier<Block>> registerFlags(String baseName) {
      Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap();

      for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
         String name = baseName + "_" + color.getName();
         Supplier<Block> block = regBlock(
            name, () -> new FlagBlock(color, Properties.of().ignitedByLava().mapColor(color.getMapColor()).strength(1.0F).noOcclusion().sound(SoundType.WOOD))
         );
         map.put(color, block);
         regItem(
            name,
            () -> new FlagItem(
               block.get(), new net.minecraft.world.item.Item.Properties().component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).stacksTo(16)
            )
         );
      }

      return map;
   }

   public static Map<DyeColor, Supplier<Block>> registerPresents(
      String baseName,
      BiFunction<DyeColor, Properties, Block> presentFactory,
      BiFunction<Block, net.minecraft.world.item.Item.Properties, PresentItem> itemFactory
   ) {
      Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap();
      Supplier<Block> block = regBlock(
         baseName,
         () -> presentFactory.apply(null, Properties.of().mapColor(MapColor.WOOD).pushReaction(PushReaction.DESTROY).strength(0.5F).sound(ModSounds.PRESENT))
      );
      map.put(null, block);
      regItem(baseName, () -> itemFactory.apply(block.get(), new net.minecraft.world.item.Item.Properties()));

      for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
         String name = baseName + "_" + color.getName();
         Supplier<Block> bb = regBlock(
            name,
            () -> presentFactory.apply(
               color, Properties.of().mapColor(color.getMapColor()).pushReaction(PushReaction.DESTROY).strength(0.5F).sound(ModSounds.PRESENT)
            )
         );
         map.put(color, bb);
         regItem(name, () -> itemFactory.apply(bb.get(), new net.minecraft.world.item.Item.Properties()));
      }

      return map;
   }

   private static void registerSignPostItems(Registrator<Item> event) {
      for (WoodType wood : WoodTypeRegistry.INSTANCE) {
         String name = wood.getVariantId("way_sign");
         SignPostItem item = new SignPostItem(ModRegistry.WAY_SIGN_WALL.get(), new net.minecraft.world.item.Item.Properties().stacksTo(16), wood);
         wood.addChild("supplementaries:way_sign", item);
         event.register(Supplementaries.res(name), item);
         ModRegistry.WAY_SIGN_ITEMS.put(wood, item);
      }
   }

   private static void registerCannonBoatItems(Registrator<Item> event) {
      for (WoodType wood : WoodTypeRegistry.INSTANCE) {
         if (wood.getChild("boat") != null) {
            String name = wood.getVariantId(ModConstants.cannonBoatBaseName(wood));
            CannonBoatItem item = new CannonBoatItem(new net.minecraft.world.item.Item.Properties().stacksTo(1), wood);
            wood.addChild("supplementaries:cannon_boat", item);
            event.register(Supplementaries.res(name), item);
            ModRegistry.CANNON_BOAT_ITEMS.put(wood, item);
         }
      }
   }

   public static Map<DyeColor, Supplier<Block>> registerAwnings(String baseName) {
      Map<DyeColor, Supplier<Block>> map = new Object2ObjectLinkedOpenHashMap();
      Supplier<Block> defAwning = regBlock(
         baseName, () -> new AwningBlock(null, Properties.of().ignitedByLava().mapColor(MapColor.SAND).strength(1.0F).noOcclusion().sound(SoundType.WOOL))
      );
      map.put(null, defAwning);
      regItem(baseName, () -> new BlockItem(defAwning.get(), new net.minecraft.world.item.Item.Properties()));

      for (DyeColor color : BlocksColorAPI.SORTED_COLORS) {
         String name = baseName + "_" + color.getName();
         Supplier<Block> block = regBlock(
            name,
            () -> new AwningBlock(color, Properties.of().ignitedByLava().mapColor(color.getMapColor()).strength(1.0F).noOcclusion().sound(SoundType.WOOL))
         );
         map.put(color, block);
         regItem(name, () -> new BlockItem(block.get(), new net.minecraft.world.item.Item.Properties()));
      }

      return map;
   }
}
