package com.sk89q.worldedit.world.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.extension.platform.Watchdog;
import com.sk89q.worldedit.internal.block.BlockStateIdAccess;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.util.concurrency.LazyReference;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import org.enginehub.linbus.tree.LinCompoundTag;

public class BlockState implements BlockStateHolder<BlockState> {
   private final BlockType blockType;
   private final Map<Property<?>, Object> values;
   private final BaseBlock emptyBaseBlock;
   private final LazyReference<String> lazyStringRepresentation;
   private Table<Property<?>, Object, BlockState> states;
   private volatile int internalId = BlockStateIdAccess.invalidId();
   private Integer hashCodeCache = null;

   BlockState(BlockType blockType) {
      this.blockType = blockType;
      this.values = new LinkedHashMap<>();
      this.emptyBaseBlock = new BaseBlock(this);
      this.lazyStringRepresentation = LazyReference.from(() -> BlockStateHolder.super.getAsString());
   }

   static Map<Map<Property<?>, Object>, BlockState> generateStateMap(BlockType blockType) {
      List<? extends Property<?>> properties = blockType.getProperties();
      Builder<Map<Property<?>, Object>, BlockState> stateMapBuilder = null;
      if (!properties.isEmpty()) {
         List<List<Object>> separatedValues = Lists.newArrayListWithCapacity(properties.size());

         for (Property<?> prop : properties) {
            separatedValues.add(ImmutableList.copyOf(prop.getValues()));
         }

         List<List<Object>> valueLists = Lists.cartesianProduct(separatedValues);
         stateMapBuilder = ImmutableMap.builderWithExpectedSize(valueLists.size());

         for (List<Object> valueList : valueLists) {
            Map<Property<?>, Object> valueMap = Maps.newTreeMap(Comparator.comparing(Property::getName));
            BlockState stateMaker = new BlockState(blockType);
            int valueCount = valueList.size();

            for (int i = 0; i < valueCount; i++) {
               Property<?> property = (Property<?>)properties.get(i);
               Object value = valueList.get(i);
               valueMap.put(property, value);
               stateMaker.setState(property, value);
            }

            stateMapBuilder.put(ImmutableMap.copyOf(valueMap), stateMaker);
         }
      }

      ImmutableMap<Map<Property<?>, Object>, BlockState> stateMap;
      if (stateMapBuilder == null) {
         stateMap = ImmutableMap.of(ImmutableMap.of(), new BlockState(blockType));
      } else {
         stateMap = stateMapBuilder.build();
      }

      Watchdog watchdog = WorldEdit.getInstance().getPlatformManager().queryCapability(Capability.GAME_HOOKS).getWatchdog();
      long startTime = System.currentTimeMillis();
      UnmodifiableIterator var18 = stateMap.values().iterator();

      while (var18.hasNext()) {
         BlockState state = (BlockState)var18.next();
         state.populate(stateMap);
         if (watchdog != null) {
            watchdog.tick();
         }
      }

      long timeTaken = System.currentTimeMillis() - startTime;
      if (timeTaken > 5000L) {
         WorldEdit.logger
            .warn(
               "Took more than 5 seconds to generate complete state map for "
                  + blockType.id()
                  + ". This block is likely improperly using properties. State count: "
                  + stateMap.size()
                  + ". "
                  + timeTaken
                  + "ms elapsed."
            );
      }

      return stateMap;
   }

   private void populate(Map<Map<Property<?>, Object>, BlockState> stateMap) {
      com.google.common.collect.ImmutableTable.Builder<Property<?>, Object, BlockState> states = ImmutableTable.builder();

      for (Entry<Property<?>, Object> entry : this.values.entrySet()) {
         Property<Object> property = (Property<Object>)entry.getKey();

         for (Object value : property.getValues()) {
            if (value != entry.getValue()) {
               BlockState modifiedState = stateMap.get(this.withValue(property, value));
               if (modifiedState != null) {
                  states.put(property, value, modifiedState);
               } else {
                  System.out.println(stateMap);
                  WorldEdit.logger.warn("Found a null state at " + this.withValue(property, value));
               }
            }
         }
      }

      this.states = states.build();
   }

   private <V> Map<Property<?>, Object> withValue(final Property<V> property, final V value) {
      Builder<Property<?>, Object> values = ImmutableMap.builderWithExpectedSize(this.values.size());

      for (Entry<Property<?>, Object> entry : this.values.entrySet()) {
         if (entry.getKey().equals(property)) {
            values.put(entry.getKey(), value);
         } else {
            values.put(entry);
         }
      }

      return values.build();
   }

   @Override
   public BlockType getBlockType() {
      return this.blockType;
   }

   public <V> BlockState with(final Property<V> property, final V value) {
      BlockState result = (BlockState)this.states.get(property, value);
      return result == null ? this : result;
   }

   @Override
   public <V> V getState(final Property<V> property) {
      return (V)this.values.get(property);
   }

   @Override
   public Map<Property<?>, Object> getStates() {
      return Collections.unmodifiableMap(this.values);
   }

   @Override
   public boolean equalsFuzzy(BlockStateHolder<?> o) {
      if (null == o) {
         return false;
      }

      if (this == o) {
         return true;
      }

      if (!this.getBlockType().equals(o.getBlockType())) {
         return false;
      }

      Set<Property<?>> differingProperties = new HashSet<>();

      for (Property<?> state : o.getStates().keySet()) {
         if (this.getState(state) == null) {
            differingProperties.add(state);
         }
      }

      for (Property<?> property : this.getStates().keySet()) {
         if (o.getState(property) == null) {
            differingProperties.add(property);
         }
      }

      for (Property<?> property : this.getStates().keySet()) {
         if (!differingProperties.contains(property) && !Objects.equals(this.getState(property), o.getState(property))) {
            return false;
         }
      }

      return true;
   }

   @Override
   public BlockState toImmutableState() {
      return this;
   }

   @Override
   public BaseBlock toBaseBlock() {
      return this.emptyBaseBlock;
   }

   @Override
   public BaseBlock toBaseBlock(LazyReference<LinCompoundTag> compoundTag) {
      return compoundTag == null ? this.toBaseBlock() : new BaseBlock(this, compoundTag);
   }

   BlockState setState(final Property<?> property, final Object value) {
      this.values.put(property, value);
      return this;
   }

   @Override
   public String getAsString() {
      return this.lazyStringRepresentation.getValue();
   }

   @Override
   public String toString() {
      return this.getAsString();
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof BlockState) ? false : this.equalsFuzzy((BlockState)obj);
   }

   @Override
   public int hashCode() {
      if (this.hashCodeCache == null) {
         this.hashCodeCache = Objects.hash(this.blockType, this.values);
      }

      return this.hashCodeCache;
   }

   static {
      BlockStateIdAccess.setBlockStateInternalId(new BlockStateIdAccess.BlockStateInternalId() {
         @Override
         public int getInternalId(BlockState blockState) {
            return blockState.internalId;
         }

         @Override
         public void setInternalId(BlockState blockState, int internalId) {
            blockState.internalId = internalId;
         }
      });
   }
}
