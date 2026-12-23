package com.sk89q.worldedit.world.block;

import com.google.common.base.Preconditions;
import com.sk89q.worldedit.registry.state.Property;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class FuzzyBlockState extends BlockState {
   FuzzyBlockState(BlockType blockType) {
      super(blockType);
   }

   private FuzzyBlockState(BlockType blockType, Map<Property<?>, Object> values) {
      this(blockType);

      for (Entry<Property<?>, Object> entry : values.entrySet()) {
         this.setState(entry.getKey(), entry.getValue());
      }
   }

   public BlockState getFullState() {
      BlockState state = this.getBlockType().getDefaultState();

      for (Entry<Property<?>, Object> entry : this.getStates().entrySet()) {
         Property<Object> objKey = (Property<Object>)entry.getKey();
         state = state.with(objKey, entry.getValue());
      }

      return state;
   }

   @Override
   public BlockState toImmutableState() {
      return this.getFullState();
   }

   public static FuzzyBlockState.Builder builder() {
      return new FuzzyBlockState.Builder();
   }

   public static class Builder {
      private BlockType type;
      private final Map<Property<?>, Object> values = new HashMap<>();

      public FuzzyBlockState.Builder type(BlockType type) {
         Preconditions.checkNotNull(type);
         this.type = type;
         return this;
      }

      public FuzzyBlockState.Builder type(BlockState state) {
         Preconditions.checkNotNull(state);
         this.type = state.getBlockType();
         return this;
      }

      public <V> FuzzyBlockState.Builder withProperty(Property<V> property, V value) {
         Preconditions.checkNotNull(property);
         Preconditions.checkNotNull(value);
         Preconditions.checkNotNull(this.type, "The type must be set before the properties!");
         this.type.getProperty(property.getName());
         this.values.put(property, value);
         return this;
      }

      public FuzzyBlockState build() {
         Preconditions.checkNotNull(this.type);
         return this.values.isEmpty() ? this.type.getFuzzyMatcher() : new FuzzyBlockState(this.type, this.values);
      }

      public FuzzyBlockState.Builder reset() {
         this.type = null;
         this.values.clear();
         return this;
      }
   }
}
