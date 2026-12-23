package com.github.talrey.createdeco;

import com.github.talrey.createdeco.api.Bars;
import com.github.talrey.createdeco.api.Bricks;
import com.github.talrey.createdeco.api.CageLamps;
import com.github.talrey.createdeco.api.Catwalks;
import com.github.talrey.createdeco.api.Coins;
import com.github.talrey.createdeco.api.CreateDecoTags;
import com.github.talrey.createdeco.api.Decals;
import com.github.talrey.createdeco.api.Doors;
import com.github.talrey.createdeco.api.Hulls;
import com.github.talrey.createdeco.api.Ladders;
import com.github.talrey.createdeco.api.MeshFences;
import com.github.talrey.createdeco.api.Placards;
import com.github.talrey.createdeco.api.SheetMetal;
import com.github.talrey.createdeco.api.ShippingContainers;
import com.github.talrey.createdeco.api.Supports;
import com.github.talrey.createdeco.api.Wedges;
import com.github.talrey.createdeco.api.Windows;
import com.github.talrey.createdeco.blocks.CageLampBlock;
import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.github.talrey.createdeco.blocks.CatwalkRailingBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import com.github.talrey.createdeco.blocks.CoinStackBlock;
import com.github.talrey.createdeco.blocks.DecalBlock;
import com.github.talrey.createdeco.blocks.DyedPlacardBlock;
import com.github.talrey.createdeco.blocks.FacadeBlock;
import com.github.talrey.createdeco.blocks.HullBlock;
import com.github.talrey.createdeco.blocks.MeshFenceBlock;
import com.github.talrey.createdeco.blocks.ShippingContainerBlock;
import com.github.talrey.createdeco.blocks.SupportBlock;
import com.github.talrey.createdeco.blocks.SupportWedgeBlock;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.decoration.MetalLadderBlock;
import com.simibubi.create.content.decoration.palettes.ConnectedGlassPaneBlock;
import com.simibubi.create.content.decoration.palettes.ConnectedPillarBlock;
import com.simibubi.create.content.decoration.palettes.WindowBlock;
import com.simibubi.create.content.decoration.placard.PlacardBlock;
import com.simibubi.create.content.decoration.placard.PlacardRenderer;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;

public class BlockRegistry {
   public static HashMap<DyeColor, String> BRICK_COLORS = new HashMap<DyeColor, String>() {
      {
         this.put(DyeColor.LIGHT_BLUE, "blue");
         this.put(DyeColor.YELLOW, "dean");
         this.put(DyeColor.BLACK, "dusk");
         this.put(DyeColor.WHITE, "pearl");
         this.put(DyeColor.RED, "scarlet");
         this.put(DyeColor.GREEN, "verdant");
         this.put(DyeColor.BROWN, "umber");
         this.put(null, "red");
      }
   };
   public static HashMap<DyeColor, HashMap<String, BlockEntry<Block>>> BRICKS = new HashMap<>();
   public static HashMap<DyeColor, HashMap<String, BlockEntry<StairBlock>>> STAIRS = new HashMap<>();
   public static HashMap<DyeColor, HashMap<String, BlockEntry<SlabBlock>>> SLABS = new HashMap<>();
   public static HashMap<DyeColor, HashMap<String, BlockEntry<WallBlock>>> WALLS = new HashMap<>();
   public static HashMap<String, BlockEntry<DecalBlock>> DECALS = new HashMap<>();
   public static HashMap<String, BlockEntry<CageLampBlock>> YELLOW_CAGE_LAMPS = new HashMap<>();
   public static HashMap<String, BlockEntry<CageLampBlock>> RED_CAGE_LAMPS = new HashMap<>();
   public static HashMap<String, BlockEntry<CageLampBlock>> GREEN_CAGE_LAMPS = new HashMap<>();
   public static HashMap<String, BlockEntry<CageLampBlock>> BLUE_CAGE_LAMPS = new HashMap<>();
   public static HashMap<String, BlockEntry<WindowBlock>> WINDOWS = new HashMap<>();
   public static HashMap<String, BlockEntry<WindowBlock>> WINDOW_PANES = new HashMap<>();
   public static HashMap<String, BlockEntry<DoorBlock>> DOORS = new HashMap<>();
   public static HashMap<String, BlockEntry<DoorBlock>> LOCK_DOORS = new HashMap<>();
   public static HashMap<String, BlockEntry<TrapDoorBlock>> TRAPDOORS = new HashMap<>();
   public static HashMap<String, BlockEntry<IronBarsBlock>> BARS = new HashMap<>();
   public static HashMap<String, BlockEntry<IronBarsBlock>> BAR_PANELS = new HashMap<>();
   public static HashMap<String, BlockEntry<MeshFenceBlock>> MESH_FENCES = new HashMap<>();
   public static HashMap<String, BlockEntry<ConnectedPillarBlock>> SHEET_METAL_PILLARS = new HashMap<>();
   public static HashMap<String, BlockEntry<CatwalkBlock>> CATWALKS = new HashMap<>();
   public static HashMap<String, BlockEntry<CatwalkStairBlock>> CATWALK_STAIRS = new HashMap<>();
   public static HashMap<String, BlockEntry<CatwalkRailingBlock>> CATWALK_RAILINGS = new HashMap<>();
   public static HashMap<String, BlockEntry<MetalLadderBlock>> LADDERS = new HashMap<>();
   public static HashMap<String, BlockEntry<HullBlock>> HULLS = new HashMap<>();
   public static HashMap<String, BlockEntry<SupportBlock>> SUPPORTS = new HashMap<>();
   public static HashMap<String, BlockEntry<SupportWedgeBlock>> WEDGES = new HashMap<>();
   public static HashMap<String, BlockEntry<FacadeBlock>> FACADES = new HashMap<>();
   public static HashMap<DyeColor, BlockEntry<? extends PlacardBlock>> PLACARDS = new HashMap<>();
   public static BlockEntityEntry<DyedPlacardBlock.Entity> PLACARD_ENTITIES;
   public static HashMap<String, BlockEntry<CoinStackBlock>> COIN_BLOCKS = new HashMap<>();
   public static HashMap<DyeColor, BlockEntry<ShippingContainerBlock>> SHIPPING_CONTAINERS = new HashMap<>();
   public static HashMap<DyeColor, BlockEntityEntry<ShippingContainerBlock.Entity>> CONTAINER_ENTITIES = new HashMap<>();
   public static final BlockEntry<WindowBlock> ANDESITE_WINDOW = Windows.metalWindowBlock("Andesite");
   public static final BlockEntry<WindowBlock> COPPER_WINDOW = Windows.metalWindowBlock("Copper");
   public static final BlockEntry<WindowBlock> IRON_WINDOW = Windows.metalWindowBlock("Iron");
   public static final BlockEntry<WindowBlock> INDUSTRIAL_IRON_WINDOW = Windows.metalWindowBlock("Industrial Iron");
   public static final BlockEntry<WindowBlock> BRASS_WINDOW = Windows.metalWindowBlock("Brass");
   public static final BlockEntry<WindowBlock> ZINC_WINDOW = Windows.metalWindowBlock("Zinc");
   public static final BlockEntry<ConnectedGlassPaneBlock> ANDESITE_WINDOW_PANE = Windows.metalWindowPane("Andesite", ANDESITE_WINDOW);
   public static final BlockEntry<ConnectedGlassPaneBlock> COPPER_WINDOW_PANE = Windows.metalWindowPane("Copper", COPPER_WINDOW);
   public static final BlockEntry<ConnectedGlassPaneBlock> IRON_WINDOW_PANE = Windows.metalWindowPane("Iron", IRON_WINDOW);
   public static final BlockEntry<ConnectedGlassPaneBlock> INDUSTRIAL_IRON_WINDOW_PANE = Windows.metalWindowPane("Industrial Iron", INDUSTRIAL_IRON_WINDOW);
   public static final BlockEntry<ConnectedGlassPaneBlock> BRASS_WINDOW_PANE = Windows.metalWindowPane("Brass", BRASS_WINDOW);
   public static final BlockEntry<ConnectedGlassPaneBlock> ZINC_WINDOW_PANE = Windows.metalWindowPane("Zinc", ZINC_WINDOW);

   public static DyeColor fromName(String color) {
      for (DyeColor dye : BRICK_COLORS.keySet()) {
         if (BRICK_COLORS.get(dye).equals(color)) {
            return dye;
         }
      }

      return null;
   }

   public static void init() {
      CreateDecoMod.LOGGER.info("Registering blocks for Create Deco");
      CreateDecoMod.REGISTRATE.defaultCreativeTab("props_tab");
      ItemRegistry.METAL_TYPES.forEach(BlockRegistry::registerBars);
      ItemRegistry.METAL_TYPES.forEach(BlockRegistry::registerFences);
      ItemRegistry.METAL_TYPES.forEach(BlockRegistry::registerCatwalks);
      ItemRegistry.METAL_TYPES.forEach(BlockRegistry::registerLadders);
      ItemRegistry.METAL_TYPES.forEach(BlockRegistry::registerHulls);
      ItemRegistry.METAL_TYPES.forEach(BlockRegistry::registerSupports);
      ItemRegistry.METAL_TYPES.forEach(BlockRegistry::registerCageLamps);
      ItemRegistry.METAL_TYPES.forEach(BlockRegistry::registerSheetMetal);
      ItemRegistry.METAL_TYPES.forEach(BlockRegistry::registerDoors);
      registerShippingContainers();
      registerDecals();
      registerPlacards();
      ItemRegistry.COIN_METALS.forEach(BlockRegistry::registerCoins);
      CreateDecoMod.REGISTRATE.defaultCreativeTab("bricks_tab");
      registerBricks();
   }

   private static void registerBars(String metal, Function<String, Item> getter) {
      boolean postFlag = metal.contains("Netherite") || metal.contains("Industrial Iron");
      BAR_PANELS.put(metal, Bars.build(CreateDecoMod.REGISTRATE, metal, "overlay", postFlag).recipe((ctx, prov) -> {
         Bars.recipeStonecutting(() -> getter.apply("ingot"), ctx, prov);
         Bars.recipeCraftingPanels(metal, ctx, prov);
      }).register());
      if (!metal.equals("Iron")) {
         BARS.put(metal, Bars.build(CreateDecoMod.REGISTRATE, metal, "", postFlag).recipe((ctx, prov) -> {
            Bars.recipeStonecutting(() -> getter.apply("ingot"), ctx, prov);
            if (!metal.equals("Copper")) {
               Bars.recipeCrafting(() -> getter.apply("ingot"), ctx, prov);
            }
         }).register());
      }
   }

   private static void registerFences(String metal, Function<String, Item> getter) {
      MESH_FENCES.put(metal, MeshFences.build(CreateDecoMod.REGISTRATE, metal).recipe((ctx, prov) -> {
         MeshFences.fenceRecipe(metal, ctx, prov);
         Bars.recipeStonecutting(() -> getter.apply("ingot"), ctx, prov);
      }).register());
   }

   private static void registerDecals() {
      ArrayList<BlockBuilder<DecalBlock, ?>> decals = Decals.build(CreateDecoMod.REGISTRATE);
      decals.forEach(bb -> DECALS.put(bb.getName(), bb.register()));
   }

   private static void registerCageLamps(String metal, Function<String, Item> getter) {
      ResourceLocation cage = CreateDecoMod.id("block/palettes/cage_lamp/" + metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_lamp");
      Supplier<Item> material = metal == "Andesite" ? AllItems.ANDESITE_ALLOY : null;
      YELLOW_CAGE_LAMPS.put(
         metal,
         CageLamps.build(CreateDecoMod.REGISTRATE, metal, DyeColor.YELLOW, cage, CageLamps.YELLOW_ON, CageLamps.YELLOW_OFF)
            .recipe(CageLamps.recipe(metal, () -> Items.TORCH, material))
            .register()
      );
      RED_CAGE_LAMPS.put(
         metal,
         CageLamps.build(CreateDecoMod.REGISTRATE, metal, DyeColor.RED, cage, CageLamps.RED_ON, CageLamps.RED_OFF)
            .recipe(CageLamps.recipe(metal, () -> Items.REDSTONE_TORCH, material))
            .register()
      );
      GREEN_CAGE_LAMPS.put(
         metal,
         CageLamps.build(CreateDecoMod.REGISTRATE, metal, DyeColor.GREEN, cage, CageLamps.GREEN_ON, CageLamps.GREEN_OFF)
            .recipe(CageLamps.recipe(metal, () -> Items.GLOW_BERRIES, material))
            .register()
      );
      BLUE_CAGE_LAMPS.put(
         metal,
         CageLamps.build(CreateDecoMod.REGISTRATE, metal, DyeColor.BLUE, cage, CageLamps.BLUE_ON, CageLamps.BLUE_OFF)
            .recipe(CageLamps.recipe(metal, () -> Items.SOUL_TORCH, material))
            .register()
      );
   }

   private static void registerCatwalks(String metal, Function<String, Item> getter) {
      CATWALKS.put(metal, Catwalks.build(CreateDecoMod.REGISTRATE, metal).recipe((ctx, prov) -> {
         Catwalks.recipeCatwalk(metal, (ItemLike)(metal.equals("Iron") ? Items.IRON_BARS : (ItemLike)BARS.get(metal)), ctx, prov);
         Catwalks.recipeStonecutting(() -> getter.apply("ingot"), ctx, prov, 4);
      }).register());
      CATWALK_STAIRS.put(metal, Catwalks.buildStair(CreateDecoMod.REGISTRATE, metal).recipe((ctx, prov) -> {
         Catwalks.recipeStairs(metal, (ItemLike)(metal.equals("Iron") ? Items.IRON_BARS : (ItemLike)BARS.get(metal)), ctx, prov);
         Catwalks.recipeStonecutting(() -> getter.apply("ingot"), ctx, prov, 2);
      }).register());
      CATWALK_RAILINGS.put(metal, Catwalks.buildRailing(CreateDecoMod.REGISTRATE, metal).recipe((ctx, prov) -> {
         Catwalks.recipeRailing(metal, (ItemLike)(metal.equals("Iron") ? Items.IRON_BARS : (ItemLike)BARS.get(metal)), ctx, prov);
         Catwalks.recipeStonecutting(() -> getter.apply("ingot"), ctx, prov, 8);
      }).register());
      WEDGES.put(metal, Wedges.build(CreateDecoMod.REGISTRATE, metal).recipe((ctx, prov) -> {
         Bars.recipeStonecutting(() -> getter.apply("ingot"), ctx, prov);
         Wedges.recipe(metal, ctx, prov);
      }).register());
   }

   private static void registerSheetMetal(String metal, Function<String, Item> getter) {
      SHEET_METAL_PILLARS.put(
         metal, SheetMetal.buildBlock(CreateDecoMod.REGISTRATE, metal).recipe((ctx, prov) -> SheetMetal.recipeCrafting(metal, ctx, prov)).register()
      );
   }

   private static void registerDoors(String metal, Function<String, Item> getter) {
      if (!metal.equals("Iron") && !metal.equals("Gold") && !metal.equals("Netherite")) {
         if (metal.equals("Copper")) {
            LOCK_DOORS.put(metal, Doors.build(CreateDecoMod.REGISTRATE, metal, true).recipe(Doors.lockedRecipe(Blocks.COPPER_DOOR::asItem)).register());
         } else {
            DOORS.put(metal, Doors.build(CreateDecoMod.REGISTRATE, metal, false).recipe(Doors.recipe(() -> getter.apply("ingot"))).register());
            LOCK_DOORS.put(metal, Doors.build(CreateDecoMod.REGISTRATE, metal, true).recipe(Doors.lockedRecipe(() -> DOORS.get(metal).asItem())).register());
            TRAPDOORS.put(metal, Doors.buildTrapdoor(CreateDecoMod.REGISTRATE, metal).recipe(Doors.trapdoorRecipe(() -> getter.apply("ingot"))).register());
         }
      }
   }

   private static void registerHulls(String metal, Function<String, Item> getter) {
      HULLS.put(metal, Hulls.build(CreateDecoMod.REGISTRATE, metal).recipe((ctx, prov) -> {
         Hulls.recipeCrafting(metal, ctx, prov);
         Hulls.recipeStonecutting(metal, ctx, prov);
      }).register());
   }

   private static void registerLadders(String metal, Function<String, Item> getter) {
      if (!metal.contains("opper") && !metal.contains("ndesite") && !metal.contains("rass")) {
         LADDERS.put(
            metal,
            Ladders.build(CreateDecoMod.REGISTRATE, metal).recipe((ctx, prov) -> Ladders.recipeStonecutting(() -> getter.apply("ingot"), ctx, prov)).register()
         );
      }
   }

   private static void registerSupports(String metal, Function<String, Item> getter) {
      SUPPORTS.put(metal, Supports.build(CreateDecoMod.REGISTRATE, metal).recipe(Supports.recipe(() -> getter.apply("ingot"))).register());
   }

   private static void registerShippingContainers() {
      for (DyeColor color : DyeColor.values()) {
         SHIPPING_CONTAINERS.put(color, ShippingContainers.build(CreateDecoMod.REGISTRATE, color).recipe((ctx, prov) -> {
            ShippingContainers.recipeCrafting(color, ctx, prov);
            ShippingContainers.recipeDyeing(color, ctx, prov);
         }).register());
         CONTAINER_ENTITIES.put(
            color,
            CreateDecoMod.REGISTRATE
               .blockEntity("shipping_container_" + color.getName().toLowerCase(Locale.ROOT).replaceAll(" ", "_"), ShippingContainerBlock.Entity::new)
               .validBlocks(new NonNullSupplier[]{(NonNullSupplier)SHIPPING_CONTAINERS.get(color)})
               .register()
         );
      }
   }

   private static void registerPlacards() {
      for (DyeColor color : DyeColor.values()) {
         if (color != DyeColor.WHITE) {
            String regName = color.name().toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_placard";
            PLACARDS.put(
               color,
               ((BlockBuilder)((BlockBuilder)CreateDecoMod.REGISTRATE
                        .block(regName, DyedPlacardBlock::new)
                        .initialProperties(SharedProperties::copperMetal)
                        .transform(TagGen.pickaxeOnly()))
                     .tag(new TagKey[]{CreateDecoTags.PLACARD_BLOCKS})
                     .blockstate((ctx, prov) -> BlockStateGenerator.placard(CreateDecoMod.REGISTRATE, color, ctx, prov))
                     .simpleItem()
                     .recipe((ctx, prov) -> {
                        Placards.recipeCrafting(color, ctx, prov);
                        Placards.recipeDyeing(color, ctx, prov);
                     })
                     .onRegisterAfter(Registries.ITEM, placard -> {}))
                  .register()
            );
         }
      }

      BlockEntry<? extends PlacardBlock>[] validPlacards = new BlockEntry[PLACARDS.size()];
      int color = 0;

      for (BlockEntry<? extends PlacardBlock> block : PLACARDS.values()) {
         validPlacards[color] = block;
      }

      PLACARD_ENTITIES = CreateDecoMod.REGISTRATE
         .blockEntity("dyed_placard", DyedPlacardBlock.Entity::new)
         .renderer(() -> PlacardRenderer::new)
         .validBlocks(PLACARDS.values().toArray(validPlacards))
         .register();
   }

   private static void registerCoins(String metal, Function<String, Item> getter) {
      if (!metal.equals("Andesite")) {
         String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_");
         ResourceLocation side = CreateDecoMod.id("block/" + regName + "_coinstack_side");
         ResourceLocation top = CreateDecoMod.id("block/" + regName + "_coinstack_top");
         ResourceLocation bottom = CreateDecoMod.id("block/" + regName + "_coinstack_bottom");
         COIN_BLOCKS.put(
            metal, Coins.buildCoinStackBlock(CreateDecoMod.REGISTRATE, () -> (Item)ItemRegistry.COINS.get(metal).get(), metal, side, bottom, top).register()
         );
      }
   }

   private static void registerBricks() {
      BRICK_COLORS.forEach((color, name) -> {
         ArrayList<BlockBuilder<Block, ?>> blocks = Bricks.buildBlock(CreateDecoMod.REGISTRATE, name);
         blocks.forEach(bb -> {
            BRICKS.putIfAbsent(color, new HashMap<>());
            BRICKS.get(color).put(bb.getName(), bb.register());
         });
         ArrayList<BlockBuilder<StairBlock, ?>> stairs = Bricks.buildStair(CreateDecoMod.REGISTRATE, name);
         stairs.forEach(bb -> {
            STAIRS.putIfAbsent(color, new HashMap<>());
            STAIRS.get(color).put(bb.getName(), bb.register());
         });
         ArrayList<BlockBuilder<SlabBlock, ?>> slabs = Bricks.buildSlab(CreateDecoMod.REGISTRATE, name);
         slabs.forEach(bb -> {
            SLABS.putIfAbsent(color, new HashMap<>());
            SLABS.get(color).put(bb.getName(), bb.register());
         });
         ArrayList<BlockBuilder<WallBlock, ?>> walls = Bricks.buildWall(CreateDecoMod.REGISTRATE, name);
         walls.forEach(bb -> {
            WALLS.putIfAbsent(color, new HashMap<>());
            WALLS.get(color).put(bb.getName(), bb.register());
         });
      });
   }
}
