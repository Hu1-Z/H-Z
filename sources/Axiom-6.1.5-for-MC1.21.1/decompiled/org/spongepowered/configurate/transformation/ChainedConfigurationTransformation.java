package org.spongepowered.configurate.transformation;

import java.util.Arrays;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;

class ChainedConfigurationTransformation implements ConfigurationTransformation {
   private final ConfigurationTransformation[] transformations;

   ChainedConfigurationTransformation(final ConfigurationTransformation[] transformations) {
      this.transformations = Arrays.copyOf(transformations, transformations.length);
   }

   @Override
   public void apply(final ConfigurationNode node) throws ConfigurateException {
      ConfigurateException thrown = null;

      for (ConfigurationTransformation transformation : this.transformations) {
         try {
            transformation.apply(node);
         } catch (ConfigurateException ex) {
            if (thrown == null) {
               thrown = ex;
            } else {
               thrown.addSuppressed(ex);
            }
         }
      }

      if (thrown != null) {
         throw thrown;
      }
   }
}
