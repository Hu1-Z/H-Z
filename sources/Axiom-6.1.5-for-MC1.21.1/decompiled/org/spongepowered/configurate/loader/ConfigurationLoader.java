package org.spongepowered.configurate.loader;

import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationNodeFactory;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.reference.ConfigurationReference;

public interface ConfigurationLoader<N extends ConfigurationNode> extends ConfigurationNodeFactory<N> {
   default N load() throws ConfigurateException {
      return this.load(this.defaultOptions());
   }

   N load(ConfigurationOptions options) throws ConfigurateException;

   ConfigurationReference<N> loadToReference() throws ConfigurateException;

   void save(ConfigurationNode node) throws ConfigurateException;

   default boolean canLoad() {
      return true;
   }

   default boolean canSave() {
      return true;
   }
}
