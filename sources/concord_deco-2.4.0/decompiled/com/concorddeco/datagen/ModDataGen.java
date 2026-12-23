package com.concorddeco.datagen;

import com.concorddeco.block.CamoNetBlock;
import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.DugoutCandleBlock;
import com.concorddeco.block.FieldKitchenBlock;
import com.concorddeco.block.HatchBlock;
import com.concorddeco.block.KeroseneLampBlock;
import com.concorddeco.block.PaintableBlock;
import com.concorddeco.block.ReinforcedDoorBlock;
import com.concorddeco.block.RowBlock;
import com.concorddeco.block.VerticalSlabBlock;
import com.concorddeco.block.VerticalStairBlock;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.init.ModItems;
import com.concorddeco.platform.Ids;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = "concord_deco", bus = Bus.MOD)
public final class ModDataGen {
   private ModDataGen() {
   }

   @SubscribeEvent
   public static void onGatherData(GatherDataEvent event) {
      DataGenerator generator = event.getGenerator();
      PackOutput output = generator.getPackOutput();
      ExistingFileHelper files = event.getExistingFileHelper();
      generator.addProvider(event.includeClient(), new ModDataGen.BlockStates(output, files));
      generator.addProvider(event.includeClient(), new ModDataGen.ItemModels(output, files));
      generator.addProvider(
         event.includeServer(),
         new LootTableProvider(
            output, Set.of(), List.of(new SubProviderEntry(ModDataGen.BlockLoot::new, LootContextParamSets.BLOCK)), event.getLookupProvider()
         )
      );
      generator.addProvider(event.includeServer(), new ModDataGen.BlockTags(output, event.getLookupProvider(), files));
      generator.addProvider(true, new ModDataGen.AssetCheck(files));
   }

   private static final class AssetCheck implements DataProvider {
      private static final List<String> LANGUAGES = List.of("en_us", "ru_ru", "de_de");
      private final ExistingFileHelper files;

      AssetCheck(ExistingFileHelper files) {
         this.files = files;
      }

      public CompletableFuture<?> run(CachedOutput output) {
         List<String> missing = new ArrayList<>();
         List<JsonObject> languages = new ArrayList<>();

         for (String language : LANGUAGES) {
            languages.add(this.readLanguage(language, missing));
         }

         for (int i = 0; i < LANGUAGES.size(); i++) {
            String file = "lang/" + LANGUAGES.get(i) + ".json";
            requireKey(languages.get(i), "category.concord_deco.all", file, missing);

            for (DecoBlock block : ModBlocks.all()) {
               requireKey(languages.get(i), "category.concord_deco." + block.category().folder(), file, missing);
            }
         }

         for (DecoBlock block : ModBlocks.all()) {
            String name = block.name();

            for (int i = 0; i < LANGUAGES.size(); i++) {
               JsonObject language = languages.get(i);
               String file = "lang/" + LANGUAGES.get(i) + ".json";
               requireKey(language, block.get().getDescriptionId(), file, missing);
               requireKey(language, block.tooltipKey(), file, missing);
               if (block.isContainer()) {
                  requireKey(language, block.containerNameKey(), file, missing);
               }
            }

            this.require(name, PackType.SERVER_DATA, "recipes/" + block.path() + ".json", missing);
            if (block.buildingTextures() != null) {
               for (String face : List.of("side", "top", "bottom")) {
                  this.require(
                     name,
                     PackType.CLIENT_RESOURCES,
                     "textures/block/" + block.category().folder() + "/" + block.buildingTextures() + "_" + face + ".png",
                     missing
                  );
               }
            } else if (!block.generateBlockState()) {
               this.require(name, PackType.CLIENT_RESOURCES, "blockstates/" + name + ".json", missing);
            } else {
               this.require(name, PackType.CLIENT_RESOURCES, "models/block/" + block.path() + ".json", missing);

               for (DecoBlock.Part part : block.parts()) {
                  this.require(name, PackType.CLIENT_RESOURCES, "models/block/" + block.category().folder() + "/" + part.model() + ".json", missing);
               }

               if (block.get() instanceof HatchBlock hatch) {
                  for (String model : hatch.models(block)) {
                     this.require(name, PackType.CLIENT_RESOURCES, "models/" + model + ".json", missing);
                  }
               }

               if (block.get() instanceof CamoNetBlock) {
                  for (int pattern = 1; pattern <= 3; pattern++) {
                     this.require(name, PackType.CLIENT_RESOURCES, "models/" + CamoNetBlock.modelPath(block, pattern) + ".json", missing);
                     this.require(name, PackType.CLIENT_RESOURCES, "textures/block/" + block.path() + "_" + pattern + ".png", missing);
                  }
               }

               if (block.get() instanceof RowBlock) {
                  for (RowBlock.Join join : RowBlock.Join.values()) {
                     this.require(name, PackType.CLIENT_RESOURCES, "models/" + RowBlock.modelPath(block, join) + ".json", missing);
                  }
               }
            }

            if (!block.generateItemModel()) {
               this.require(name, PackType.CLIENT_RESOURCES, "models/item/" + name + ".json", missing);
            }

            if (block.isAnimated()) {
               this.require(name, PackType.CLIENT_RESOURCES, "geo/block/" + block.path() + ".geo.json", missing);
               this.require(name, PackType.CLIENT_RESOURCES, "textures/block/" + block.path() + ".png", missing);
               this.require(name, PackType.CLIENT_RESOURCES, "animations/" + block.path() + ".animation.json", missing);
            }
         }

         for (ModItems.WorkbenchItem entry : ModItems.WORKBENCH) {
            Item item = entry.item().get();
            String name = entry.item().getId().getPath();

            for (int i = 0; i < LANGUAGES.size(); i++) {
               String file = "lang/" + LANGUAGES.get(i) + ".json";
               requireKey(languages.get(i), item.getDescriptionId(), file, missing);
               requireKey(languages.get(i), item.getDescriptionId() + ".tooltip", file, missing);
            }

            this.require(name, PackType.SERVER_DATA, "recipes/" + entry.category().folder() + "/" + name + ".json", missing);
         }

         missing = missing.stream().distinct().toList();
         if (!missing.isEmpty()) {
            throw new IllegalStateException("Blocks are missing files:\n  " + String.join("\n  ", missing));
         } else {
            return CompletableFuture.completedFuture(null);
         }
      }

      private void require(String block, PackType type, String path, List<String> missing) {
         if (!this.files.exists(Ids.of("concord_deco", path), type)) {
            missing.add(block + ": " + (type == PackType.SERVER_DATA ? "data/" : "assets/") + "concord_deco/" + path);
         }
      }

      private static void requireKey(JsonObject language, String key, String file, List<String> missing) {
         if (!language.has(key)) {
            missing.add(file + ": \"" + key + "\"");
         }
      }

      private JsonObject readLanguage(String language, List<String> missing) {
         ResourceLocation location = Ids.of("concord_deco", "lang/" + language + ".json");

         try (Reader reader = new InputStreamReader(this.files.getResource(location, PackType.CLIENT_RESOURCES).open(), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
         } catch (IOException | RuntimeException e) {
            missing.add("lang/" + language + ".json: " + e.getMessage());
            return new JsonObject();
         }
      }

      public String getName() {
         return "Concord's Deco asset check";
      }
   }

   private static final class BlockLoot extends BlockLootSubProvider {
      BlockLoot(Provider registries) {
         super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
      }

      protected void generate() {
         for (DecoBlock block : ModBlocks.all()) {
            switch (block.loot()) {
               case SELF:
                  this.add(block.get(), this.dropFromAnchor(block.get()));
               case CUSTOM:
            }
         }
      }

      private net.minecraft.world.level.storage.loot.LootTable.Builder dropFromAnchor(Block block) {
         if (block instanceof SlabBlock) {
            return this.createSlabItemTable(block);
         } else if (block instanceof VerticalSlabBlock) {
            return LootTable.lootTable()
               .withPool(
                  LootPool.lootPool()
                     .setRolls(ConstantValue.exactly(1.0F))
                     .add(
                        (net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder)this.applyExplosionDecay(
                           block,
                           LootItem.lootTableItem(block)
                              .apply(
                                 SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                    .when(
                                       LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                          .setProperties(
                                             net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(VerticalSlabBlock.DOUBLE, true)
                                          )
                                    )
                              )
                        )
                     )
               );
         } else if (block instanceof DecoStructureBlock structure && structure.countProperty() != null) {
            return this.dropStack(structure, structure.countProperty());
         } else if (block instanceof DecoStructureBlock structure && structure.cellProperty() != null) {
            IntegerProperty cell = structure.cellProperty();
            return LootTable.lootTable()
               .withPool(
                  (net.minecraft.world.level.storage.loot.LootPool.Builder)this.applyExplosionCondition(
                     block,
                     LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(
                           LootItem.lootTableItem(block)
                              .when(
                                 LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                    .setProperties(net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties().hasProperty(cell, 0))
                              )
                        )
                  )
               );
         } else {
            return this.createSingleItemTable(block);
         }
      }

      private net.minecraft.world.level.storage.loot.LootTable.Builder dropStack(DecoStructureBlock block, IntegerProperty count) {
         Builder<?> item = LootItem.lootTableItem(block);

         for (int n : count.getPossibleValues()) {
            if (n > 1) {
               item.apply(
                  SetItemCountFunction.setCount(ConstantValue.exactly(n))
                     .when(
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                           .setProperties(net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties().hasProperty(count, n))
                     )
               );
            }
         }

         net.minecraft.world.level.storage.loot.LootPool.Builder pool = LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1.0F))
            .add((net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder)this.applyExplosionDecay(block, item));
         if (block.cellProperty() != null) {
            pool.when(
               LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                  .setProperties(net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties().hasProperty(block.cellProperty(), 0))
            );
         }

         return LootTable.lootTable().withPool(pool);
      }

      protected Iterable<Block> getKnownBlocks() {
         return ModBlocks.all().stream().filter(block -> block.loot() != DecoBlock.Loot.CUSTOM).map(DecoBlock::get).toList();
      }
   }

   private static final class BlockStates extends BlockStateProvider {
      BlockStates(PackOutput output, ExistingFileHelper files) {
         super(output, "concord_deco", files);
      }

      protected void registerStatesAndModels() {
         for (DecoBlock block : ModBlocks.all()) {
            if (block.generateBlockState()) {
               if (block.buildingTextures() != null) {
                  this.buildingBlock(block);
               } else if (block.get() instanceof HatchBlock hatch) {
                  this.getVariantBuilder(hatch)
                     .forAllStatesExcept(
                        state -> ConfiguredModel.builder()
                           .modelFile(this.models().getExistingFile(this.modLoc(hatch.modelFor(block, state))))
                           .rotationX(HatchBlock.xRotation(state))
                           .rotationY(HatchBlock.yRotation(state))
                           .build(),
                        new Property[]{HatchBlock.POWERED, HatchBlock.WATERLOGGED}
                     );
               } else {
                  ModelFile whole = this.models().getExistingFile(this.modLoc("block/" + block.path()));
                  Property<?>[] drawnByClient = block.get()
                     .getStateDefinition()
                     .getProperties()
                     .stream()
                     .filter(
                        property -> property == DecoStructureBlock.TURN
                           || property == DecoStructureBlock.OFFSET_X
                           || property == DecoStructureBlock.OFFSET_Z
                           || property.getName().equals("count")
                           || property == PaintableBlock.LIGHT
                           || property == PaintableBlock.DARK
                           || property == ReinforcedDoorBlock.OPEN
                           || property == ReinforcedDoorBlock.VALVE_FRONT
                           || property == ReinforcedDoorBlock.VALVE_BACK
                           || property == KeroseneLampBlock.WICK
                           || property == DugoutCandleBlock.LIT
                           || property == FieldKitchenBlock.LIT
                     )
                     .toArray(Property[]::new);
                  this.getVariantBuilder(block.get())
                     .forAllStatesExcept(
                        state -> {
                           int rotation = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                              ? yRotation((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING))
                              : 0;
                           if (block.get() instanceof KeroseneLampBlock) {
                              return ConfiguredModel.builder()
                                 .modelFile(
                                    this.models()
                                       .getExistingFile(this.modLoc(KeroseneLampBlock.modelPath(block, (Boolean)state.getValue(KeroseneLampBlock.LIT))))
                                 )
                                 .rotationY(rotation)
                                 .build();
                           }

                           if (block.get() instanceof CamoNetBlock) {
                              return ConfiguredModel.builder()
                                 .modelFile(
                                    this.models().getExistingFile(this.modLoc(CamoNetBlock.modelPath(block, (Integer)state.getValue(CamoNetBlock.PATTERN))))
                                 )
                                 .rotationY(rotation)
                                 .build();
                           }

                           if (block.get() instanceof RowBlock) {
                              return ConfiguredModel.builder()
                                 .modelFile(this.models().getExistingFile(this.modLoc(RowBlock.modelPath(block, (RowBlock.Join)state.getValue(RowBlock.JOIN)))))
                                 .rotationY(yRotation(RowBlock.modelFacing(state)))
                                 .build();
                           }

                           if (block.parts().isEmpty()) {
                              return ConfiguredModel.builder().modelFile(whole).rotationY(rotation).build();
                           }

                           DecoBlock.Part part = this.partFor(block, state);
                           return ConfiguredModel.builder()
                              .modelFile(this.models().getExistingFile(this.modLoc("block/" + block.category().folder() + "/" + part.model())))
                              .rotationY((rotation + 90 * part.quarterTurns()) % 360)
                              .build();
                        },
                        drawnByClient
                     );
               }
            }
         }
      }

      private void buildingBlock(DecoBlock block) {
         String material = "block/" + block.category().folder() + "/" + block.buildingTextures();
         String path = "block/" + block.path();
         ResourceLocation side = this.modLoc(material + "_side");
         ResourceLocation top = this.modLoc(material + "_top");
         ResourceLocation bottom = this.modLoc(material + "_bottom");
         ModelFile full = this.models().cubeBottomTop(material, side, bottom, top);
         if (block.get() instanceof SlabBlock slab) {
            this.slabBlock(slab, this.models().slab(path, side, bottom, top), this.models().slabTop(path + "_top", side, bottom, top), full);
         } else if (block.get() instanceof StairBlock stairs) {
            this.stairsBlock(
               stairs,
               this.models().stairs(path, side, bottom, top),
               this.models().stairsInner(path + "_inner", side, bottom, top),
               this.models().stairsOuter(path + "_outer", side, bottom, top)
            );
         } else if (block.get() instanceof VerticalSlabBlock) {
            ModelFile half = this.sided(path, "vertical_slab", side, top, bottom);
            this.getVariantBuilder(block.get())
               .forAllStatesExcept(
                  state -> state.getValue(VerticalSlabBlock.DOUBLE)
                     ? ConfiguredModel.builder().modelFile(full).build()
                     : ConfiguredModel.builder().modelFile(half).rotationY(yRotation((Direction)state.getValue(VerticalSlabBlock.FACING))).uvLock(true).build(),
                  new Property[]{VerticalSlabBlock.WATERLOGGED}
               );
         } else if (block.get() instanceof VerticalStairBlock) {
            ModelFile corner = this.sided(path, "vertical_stairs", side, top, bottom);
            this.getVariantBuilder(block.get())
               .forAllStatesExcept(
                  state -> ConfiguredModel.builder()
                     .modelFile(corner)
                     .rotationY(yRotation((Direction)state.getValue(VerticalStairBlock.FACING)))
                     .uvLock(true)
                     .build(),
                  new Property[]{VerticalStairBlock.WATERLOGGED}
               );
         } else {
            this.simpleBlock(block.get(), full);
         }
      }

      private ModelFile sided(String path, String template, ResourceLocation side, ResourceLocation top, ResourceLocation bottom) {
         return ((BlockModelBuilder)((BlockModelBuilder)((BlockModelBuilder)this.models().withExistingParent(path, this.modLoc("block/building/" + template)))
                  .texture("side", side))
               .texture("top", top))
            .texture("bottom", bottom);
      }

      private DecoBlock.Part partFor(DecoBlock block, BlockState state) {
         DecoStructureBlock structure = (DecoStructureBlock)block.get();
         Vec3i cell = structure.decoShape().cells().get(structure.cellOf(state));
         return block.parts()
            .stream()
            .filter(part -> part.cell().equals(cell))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(block.name() + " has no part for cell " + cell));
      }

      private static int yRotation(Direction facing) {
         return ((int)facing.toYRot() + 180) % 360;
      }
   }

   private static final class BlockTags extends BlockTagsProvider {
      BlockTags(PackOutput output, CompletableFuture<Provider> lookup, ExistingFileHelper files) {
         super(output, lookup, "concord_deco", files);
      }

      protected void addTags(Provider provider) {
         for (DecoBlock block : ModBlocks.all()) {
            block.tags().forEach(tag -> this.tag(tag).add(block.get()));
         }
      }
   }

   private static final class ItemModels extends ItemModelProvider {
      ItemModels(PackOutput output, ExistingFileHelper files) {
         super(output, "concord_deco", files);
      }

      protected void registerModels() {
         for (DecoBlock block : ModBlocks.all()) {
            if (block.buildingTextures() != null) {
               ((ItemModelBuilder)this.getBuilder(block.name())).parent(new UncheckedModelFile(this.modLoc("block/" + block.path())));
            } else if (block.generateItemModel()) {
               this.withExistingParent(block.name(), this.modLoc("block/" + block.path()));
            }
         }
      }
   }
}
