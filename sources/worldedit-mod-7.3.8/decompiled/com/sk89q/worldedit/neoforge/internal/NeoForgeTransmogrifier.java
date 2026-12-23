package com.sk89q.worldedit.neoforge.internal;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableList;
import com.sk89q.worldedit.neoforge.NeoForgeAdapter;
import com.sk89q.worldedit.registry.state.DirectionalProperty;
import com.sk89q.worldedit.world.block.BlockType;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class NeoForgeTransmogrifier {
   private static final LoadingCache<Property<?>, com.sk89q.worldedit.registry.state.Property<?>> PROPERTY_CACHE = CacheBuilder.newBuilder()
      .build(
         new CacheLoader<Property<?>, com.sk89q.worldedit.registry.state.Property<?>>() {
            public com.sk89q.worldedit.registry.state.Property<?> load(Property<?> property) throws Exception {
               if (property instanceof BooleanProperty) {
                  return new com.sk89q.worldedit.registry.state.BooleanProperty(
                     property.getName(), ImmutableList.copyOf(((BooleanProperty)property).getPossibleValues())
                  );
               } else if (property instanceof IntegerProperty) {
                  return new com.sk89q.worldedit.registry.state.IntegerProperty(
                     property.getName(), ImmutableList.copyOf(((IntegerProperty)property).getPossibleValues())
                  );
               } else if (property instanceof DirectionProperty) {
                  return new DirectionalProperty(
                     property.getName(),
                     ((DirectionProperty)property).getPossibleValues().stream().map(NeoForgeAdapter::adaptEnumFacing).collect(Collectors.toList())
                  );
               } else {
                  return property instanceof EnumProperty
                     ? new com.sk89q.worldedit.registry.state.EnumProperty(
                        property.getName(),
                        ((EnumProperty)property)
                           .getPossibleValues()
                           .stream()
                           .map(x -> ((StringRepresentable)x).getSerializedName())
                           .collect(Collectors.toList())
                     )
                     : new IPropertyAdapter(property);
               }
            }
         }
      );

   public static com.sk89q.worldedit.registry.state.Property<?> transmogToWorldEditProperty(Property<?> property) {
      return (com.sk89q.worldedit.registry.state.Property<?>)PROPERTY_CACHE.getUnchecked(property);
   }

   public static Map<com.sk89q.worldedit.registry.state.Property<?>, Object> transmogToWorldEditProperties(
      BlockType block, Map<Property<?>, Comparable<?>> mcProps
   ) {
      Map<com.sk89q.worldedit.registry.state.Property<?>, Object> props = new TreeMap<>(
         Comparator.comparing(com.sk89q.worldedit.registry.state.Property::getName)
      );

      for (Entry<Property<?>, Comparable<?>> prop : mcProps.entrySet()) {
         Object value = prop.getValue();
         if (prop.getKey() instanceof DirectionProperty) {
            value = NeoForgeAdapter.adaptEnumFacing((Direction)value);
         } else if (prop.getKey() instanceof EnumProperty) {
            value = ((StringRepresentable)value).getSerializedName();
         }

         props.put(block.getProperty(prop.getKey().getName()), value);
      }

      return props;
   }

   private static BlockState transmogToMinecraftProperties(
      StateDefinition<Block, BlockState> stateContainer, BlockState newState, Map<com.sk89q.worldedit.registry.state.Property<?>, Object> states
   ) {
      for (Entry<com.sk89q.worldedit.registry.state.Property<?>, Object> state : states.entrySet()) {
         Property property = stateContainer.getProperty(state.getKey().getName());
         Comparable value = (Comparable)state.getValue();
         if (property instanceof DirectionProperty) {
            com.sk89q.worldedit.util.Direction dir = (com.sk89q.worldedit.util.Direction)value;
            value = NeoForgeAdapter.adapt(dir);
         } else if (property instanceof EnumProperty) {
            String enumName = (String)value;
            value = (Comparable)((EnumProperty)property)
               .getValue((String)value)
               .orElseThrow(() -> new IllegalStateException("Enum property " + property.getName() + " does not contain " + enumName));
         }

         newState = (BlockState)newState.setValue(property, value);
      }

      return newState;
   }

   public static BlockState transmogToMinecraft(com.sk89q.worldedit.world.block.BlockState blockState) {
      Block mcBlock = NeoForgeAdapter.adapt(blockState.getBlockType());
      BlockState newState = mcBlock.defaultBlockState();
      Map<com.sk89q.worldedit.registry.state.Property<?>, Object> states = blockState.getStates();
      return transmogToMinecraftProperties(mcBlock.getStateDefinition(), newState, states);
   }

   public static com.sk89q.worldedit.world.block.BlockState transmogToWorldEdit(BlockState blockState) {
      BlockType blockType = NeoForgeAdapter.adapt(blockState.getBlock());
      return blockType.getState(transmogToWorldEditProperties(blockType, blockState.getValues()));
   }

   private NeoForgeTransmogrifier() {
   }
}
