package com.mrcrayfish.furniture.refurbished.data.model;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.blockstates.VariantProperties.Rotation;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.lang3.ArrayUtils;

public class PreparedVariantBlockState {
   private final Block block;
   private final List<PreparedVariantBlockState.Entry> entries = new ArrayList<>();

   public PreparedVariantBlockState(Block block) {
      this.block = block;
   }

   public Block getBlock() {
      return this.block;
   }

   public List<PreparedVariantBlockState.Entry> getVariants() {
      this.block.getStateDefinition().getPossibleStates().forEach(state -> {
         if (this.entries.stream().noneMatch(entry -> entry.is(state))) {
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(this.block);
            throw new IllegalStateException("Missing variant for " + key + state.toString());
         }
      });
      return List.copyOf(this.entries);
   }

   public PreparedVariantBlockState.Entry getVariantForItem() {
      return this.entries.stream().filter(entry -> entry.useForItem).findFirst().orElse(null);
   }

   public PreparedVariantBlockState.Entry createVariant() {
      PreparedVariantBlockState.Entry states = PreparedVariantBlockState.Entry.of(this.block);
      this.entries.add(states);
      return states;
   }

   public static class Entry {
      private final Block block;
      private final Map<Property, Comparable> map = new TreeMap<>(Comparator.comparing(Property::getName));
      private PreparedVariantBlockState.Model[] models = new PreparedVariantBlockState.Model[0];
      private boolean useForItem;

      private Entry(Block block) {
         this.block = block;
      }

      public <T extends Comparable<T>> PreparedVariantBlockState.Entry prop(Property<T> key, T value) {
         Preconditions.checkArgument(this.block.getStateDefinition().getProperties().contains(key));
         this.map.put(key, value);
         return this;
      }

      public PreparedVariantBlockState.Entry addExistingModel(PreparedVariantBlockState.Model builder) {
         this.models = (PreparedVariantBlockState.Model[])ArrayUtils.add(this.models, builder);
         return this;
      }

      public PreparedVariantBlockState.Entry addTexturedModel(PreparedVariantBlockState.Model builder) {
         builder.markAsChild();
         this.models = (PreparedVariantBlockState.Model[])ArrayUtils.add(this.models, builder);
         return this;
      }

      public void markAsItem() {
         this.useForItem = true;
      }

      public PreparedVariantBlockState.Model[] getModels() {
         return this.models;
      }

      public Map<Property, Comparable> getValueMap() {
         return this.map;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.block, this.map);
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            PreparedVariantBlockState.Entry that = (PreparedVariantBlockState.Entry)o;
            return this.block.equals(that.block);
         } else {
            return false;
         }
      }

      public static PreparedVariantBlockState.Entry of(Block block) {
         return new PreparedVariantBlockState.Entry(block);
      }

      public boolean is(BlockState state) {
         return this.map.entrySet().stream().allMatch(entry -> Objects.equals(state.getValue(entry.getKey()), entry.getValue()));
      }
   }

   public static class Model extends ParentModel<PreparedVariantBlockState.Model> {
      private Rotation xRotation = Rotation.R0;
      private Rotation yRotation = Rotation.R0;

      private Model(String name, ResourceLocation model, TextureSlot[] slots) {
         super(name, model, slots);
      }

      public PreparedVariantBlockState.Model self() {
         return this;
      }

      public Rotation getXRotation() {
         return this.xRotation;
      }

      public PreparedVariantBlockState.Model setXRotation(Rotation rotation) {
         this.xRotation = rotation;
         return this;
      }

      public Rotation getYRotation() {
         return this.yRotation;
      }

      public PreparedVariantBlockState.Model setYRotation(Rotation rotation) {
         this.yRotation = rotation;
         return this;
      }

      public static PreparedVariantBlockState.Model create(String name, ResourceLocation model, TextureSlot[] slots) {
         return new PreparedVariantBlockState.Model(name, model, slots);
      }
   }
}
