package org.spongepowered.configurate.serialize;

import java.lang.reflect.Type;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;

class ConfigurationNodeSerializer implements TypeSerializer<ConfigurationNode> {
   static final Class<ConfigurationNode> TYPE = ConfigurationNode.class;

   public ConfigurationNode deserialize(final Type type, final ConfigurationNode node) {
      return node.copy();
   }

   public void serialize(final Type type, final @Nullable ConfigurationNode obj, final ConfigurationNode node) throws SerializationException {
      node.set(obj);
   }

   public @Nullable ConfigurationNode emptyValue(final Type specificType, final ConfigurationOptions options) {
      return BasicConfigurationNode.root(options);
   }
}
