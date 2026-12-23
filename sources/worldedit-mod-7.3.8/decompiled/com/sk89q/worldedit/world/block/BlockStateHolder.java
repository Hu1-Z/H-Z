package com.sk89q.worldedit.world.block;

import com.sk89q.jnbt.CompoundTag;
import com.sk89q.worldedit.function.pattern.Pattern;
import com.sk89q.worldedit.internal.util.DeprecationUtil;
import com.sk89q.worldedit.internal.util.NonAbstractForCompatibility;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.util.concurrency.LazyReference;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.enginehub.linbus.tree.LinCompoundTag;

public interface BlockStateHolder<B extends BlockStateHolder<B>> extends Pattern {
   BlockType getBlockType();

   <V> B with(final Property<V> property, final V value);

   <V> V getState(Property<V> property);

   Map<Property<?>, Object> getStates();

   boolean equalsFuzzy(BlockStateHolder<?> o);

   BlockState toImmutableState();

   BaseBlock toBaseBlock();

   @Deprecated
   default BaseBlock toBaseBlock(CompoundTag compoundTag) {
      return this.toBaseBlock(compoundTag == null ? null : LazyReference.from(compoundTag::toLinTag));
   }

   @NonAbstractForCompatibility(delegateName = "toBaseBlock", delegateParams = CompoundTag.class)
   default BaseBlock toBaseBlock(LazyReference<LinCompoundTag> compoundTag) {
      DeprecationUtil.checkDelegatingOverride(this.getClass());
      return this.toBaseBlock(compoundTag == null ? null : new CompoundTag(compoundTag.getValue()));
   }

   default BaseBlock toBaseBlock(LinCompoundTag compoundTag) {
      return this.toBaseBlock(compoundTag == null ? null : LazyReference.computed(compoundTag));
   }

   @Override
   default BaseBlock applyBlock(BlockVector3 position) {
      return this.toBaseBlock();
   }

   default String getAsString() {
      if (this.getStates().isEmpty()) {
         return this.getBlockType().id();
      }

      String properties = this.getStates()
         .entrySet()
         .stream()
         .map(entry -> entry.getKey().getName() + "=" + entry.getValue().toString().toLowerCase(Locale.ROOT))
         .collect(Collectors.joining(","));
      return this.getBlockType().id() + "[" + properties + "]";
   }
}
