package org.spongepowered.configurate;

import org.checkerframework.checker.nullness.qual.Nullable;

class BasicConfigurationNodeImpl extends AbstractConfigurationNode<BasicConfigurationNode, BasicConfigurationNodeImpl> implements BasicConfigurationNode {
   protected BasicConfigurationNodeImpl(final @Nullable Object key, final @Nullable BasicConfigurationNodeImpl parent, final ConfigurationOptions options) {
      super(key, parent, options);
   }

   protected BasicConfigurationNodeImpl(final @Nullable BasicConfigurationNodeImpl parent, final BasicConfigurationNodeImpl copyOf) {
      super(parent, copyOf);
   }

   protected BasicConfigurationNodeImpl copy(final @Nullable BasicConfigurationNodeImpl parent) {
      return new BasicConfigurationNodeImpl(parent, this);
   }

   public BasicConfigurationNodeImpl self() {
      return this;
   }

   protected BasicConfigurationNodeImpl implSelf() {
      return this;
   }

   protected BasicConfigurationNodeImpl createNode(final Object path) {
      return new BasicConfigurationNodeImpl(path, this, this.options());
   }
}
