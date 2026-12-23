package org.spongepowered.configurate.transformation;

import java.util.NavigableMap;
import java.util.Map.Entry;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;

class VersionedTransformation implements ConfigurationTransformation.Versioned {
   private final NodePath versionPath;
   private final NavigableMap<Integer, ConfigurationTransformation> versionTransformations;

   VersionedTransformation(final NodePath versionPath, final NavigableMap<Integer, ConfigurationTransformation> versionTransformations) {
      this.versionPath = versionPath;
      this.versionTransformations = versionTransformations;
   }

   @Override
   public void apply(final ConfigurationNode node) throws ConfigurateException {
      ConfigurateException thrown = null;
      ConfigurationNode versionNode = node.node(this.versionPath);
      int currentVersion = versionNode.getInt(-1);

      for (Entry<Integer, ConfigurationTransformation> entry : this.versionTransformations.entrySet()) {
         if (entry.getKey() > currentVersion) {
            try {
               entry.getValue().apply(node);
            } catch (ConfigurateException ex) {
               if (thrown == null) {
                  thrown = ex;
               } else {
                  thrown.addSuppressed(ex);
               }
            }

            currentVersion = entry.getKey();
         }
      }

      if (thrown != null) {
         throw thrown;
      }

      versionNode.set(currentVersion);
   }

   @Override
   public NodePath versionKey() {
      return this.versionPath;
   }

   @Override
   public int latestVersion() {
      return this.versionTransformations.lastKey();
   }
}
