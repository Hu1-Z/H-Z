package com.mrcrayfish.furniture.refurbished.data;

import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.furniture.refurbished.block.MetalType;
import com.mrcrayfish.furniture.refurbished.data.model.ModelTemplate;
import com.mrcrayfish.furniture.refurbished.data.model.PreparedItem;
import com.mrcrayfish.furniture.refurbished.data.model.PreparedVariantBlockState;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.util.Arrays;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel.Builder;
import net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder.PartBuilder;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder.PartialBlockstate;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.ExistingFileHelper.ResourceType;

public class FurnitureModelProvider extends BlockStateProvider {
   public static final ResourceType TEXTURE = new ResourceType(PackType.CLIENT_RESOURCES, ".png", "textures");
   public static final ResourceType MODEL = new ResourceType(PackType.CLIENT_RESOURCES, ".json", "models");
   private final ExtraModelProvider extraModelProvider;
   private final ExistingFileHelper helper;

   public FurnitureModelProvider(PackOutput output, ExistingFileHelper helper) {
      super(output, "refurbished_furniture", helper);
      this.extraModelProvider = new ExtraModelProvider(output, "refurbished_furniture", helper);
      this.helper = helper;
   }

   private void registerExistingResources() {
      ModelTemplate.all().forEach(model -> this.helper.trackGenerated(model, MODEL));
      Registration.get(Registries.BLOCK)
         .stream()
         .filter(entry -> entry.getId().getNamespace().equals("refurbished_furniture"))
         .forEach(entry -> this.helper.trackGenerated(this.blockTexture((Block)entry.get()), TEXTURE));
      WoodType.values().forEach(type -> this.helper.trackGenerated(Utils.resource("block/" + this.sanitizeName(type.name()) + "_particle"), TEXTURE));
      Arrays.stream(DyeColor.values())
         .forEach(type -> this.helper.trackGenerated(Utils.resource("block/" + this.sanitizeName(type.getName()) + "_particle"), TEXTURE));
      Arrays.stream(MetalType.values())
         .forEach(type -> this.helper.trackGenerated(Utils.resource("block/" + this.sanitizeName(type.getName()) + "_particle"), TEXTURE));
   }

   private String sanitizeName(String name) {
      return name.replaceAll("[^a-z]", "_");
   }

   protected void registerStatesAndModels() {
      this.registerExistingResources();
      new CommonBlockModelProvider(
            builder -> {
               Block block = builder.getBlock();
               VariantBlockStateBuilder blockStateBuilder = this.getVariantBuilder(block);
               builder.getVariants()
                  .forEach(
                     entry -> {
                        PartialBlockstate state = blockStateBuilder.partialState();

                        for (Entry<Property, Comparable> property : entry.getValueMap().entrySet()) {
                           state = state.with(property.getKey(), property.getValue());
                        }

                        Builder<?> configuredBuilder = ConfiguredModel.builder();
                        PreparedVariantBlockState.Model[] models = entry.getModels();

                        for (int i = 0; i < models.length; i++) {
                           PreparedVariantBlockState.Model model = models[i];
                           configuredBuilder.modelFile(this.createModelFileFromVariant(model))
                              .rotationX(model.getXRotation().ordinal() * 90)
                              .rotationY(model.getYRotation().ordinal() * 90);
                           if (i < models.length - 1) {
                              configuredBuilder = configuredBuilder.nextModel();
                           }
                        }

                        state.setModels(configuredBuilder.build());
                     }
                  );
               Optional.ofNullable((Item)Item.BY_BLOCK.get(block))
                  .ifPresent(item -> Optional.ofNullable(builder.getVariantForItem()).map(PreparedVariantBlockState.Entry::getModels).ifPresent(models -> {
                     if (models.length > 0) {
                        PreparedVariantBlockState.Model model = models[0];
                        ResourceLocation itemName = BuiltInRegistries.ITEM.getKey(item);
                        ResourceLocation modelLocation = Utils.resource("block/" + model.getName());
                        ((ItemModelBuilder)this.itemModels().getBuilder(itemName.toString())).parent(new UncheckedModelFile(modelLocation));
                     }
                  }));
            },
            builder -> {
               Block block = builder.getBlock();
               MultiPartBlockStateBuilder blockStateBuilder = this.getMultipartBuilder(block);
               builder.getParts()
                  .forEach(
                     entry -> {
                        Builder<PartBuilder> configuredBuilder = blockStateBuilder.part();
                        PreparedVariantBlockState.Model[] models = entry.getModels();

                        for (int i = 0; i < models.length; i++) {
                           PreparedVariantBlockState.Model model = models[i];
                           configuredBuilder.modelFile(this.createModelFileFromVariant(model))
                              .rotationX(model.getXRotation().ordinal() * 90)
                              .rotationY(model.getYRotation().ordinal() * 90);
                           if (i < models.length - 1) {
                              configuredBuilder = configuredBuilder.nextModel();
                           }
                        }

                        PartBuilder partBuilder = (PartBuilder)configuredBuilder.addModel();
                        partBuilder.useOr = entry.isOrMode();
                        entry.getValueMap().forEach((property, comparable) -> partBuilder.condition(property, new Comparable[]{comparable}));
                     }
                  );
               Optional.ofNullable((Item)Item.BY_BLOCK.get(block))
                  .ifPresent(
                     item -> Optional.ofNullable(builder.getModelForItem())
                        .ifPresent(
                           model -> {
                              ResourceLocation itemName = BuiltInRegistries.ITEM.getKey(item);
                              ItemModelBuilder modelBuilder = (ItemModelBuilder)((ItemModelBuilder)this.itemModels().getBuilder(itemName.toString()))
                                 .parent(new UncheckedModelFile(model.getModel()));
                              TextureMapping textures = model.getTextures();
                              Arrays.stream(model.getSlots()).forEach(slot -> modelBuilder.texture(slot.getId(), textures.get(slot)));
                           }
                        )
                  );
            },
            model -> {
               BlockModelBuilder modelBuilder = (BlockModelBuilder)this.extraModelProvider.withExistingParent(model.getName(), model.getModel());
               Arrays.stream(model.getSlots()).forEach(slot -> modelBuilder.texture(slot.getId(), model.getTextures().get(slot)));
            }
         )
         .run();
      new CommonItemModelProvider(prepared -> {
         Item item = prepared.getItem();
         ResourceLocation itemName = ModelLocationUtils.getModelLocation(item);
         PreparedItem.Model model = prepared.getModel();
         ItemModelBuilder builder = (ItemModelBuilder)this.itemModels().getBuilder(itemName.toString());
         builder.parent(new UncheckedModelFile(model.getModel()));

         for (TextureSlot slot : model.getSlots()) {
            builder.texture(slot.getId(), model.getTextures().get(slot));
         }
      }).run();
   }

   private ModelFile createModelFileFromVariant(PreparedVariantBlockState.Model model) {
      if (model.isChild()) {
         BlockModelBuilder modelBuilder = (BlockModelBuilder)this.models().withExistingParent(model.getName(), model.getModel());
         TextureMapping textures = model.getTextures();
         Arrays.stream(model.getSlots()).forEach(slot -> modelBuilder.texture(slot.getId(), textures.get(slot)));
         return modelBuilder;
      } else {
         return this.models().getExistingFile(model.getModel());
      }
   }

   public CompletableFuture<?> run(CachedOutput cache) {
      this.extraModelProvider.clear();
      return CompletableFuture.allOf(super.run(cache), this.extraModelProvider.generateAll(cache));
   }
}
