package com.raiiiden.packengine.platform;

import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public interface Platform {
   boolean isModLoaded(String var1);

   boolean isClient();

   Path gameDir();

   List<Path> modAssetRoots();

   PackEngineItem createItem(ItemDefinition var1);

   default PackEngineArmorItem createArmorItem(ArmorDefinition definition) {
      return new PackEngineArmorItem(definition);
   }

   void sendToTrackingAndSelf(Entity var1, Object var2);

   void sendToTracking(Entity var1, Object var2);

   void sendToPlayer(ServerPlayer var1, Object var2);

   void sendMeleeAttack(int var1);

   static Platform get() {
      Platform platform = Platform.Holder.instance;
      return platform != null ? platform : Platform.Holder.load();
   }

   static void install(Platform platform) {
      Platform.Holder.instance = platform;
   }

   final class Holder {
      private static volatile Platform instance;

      private static synchronized Platform load() {
         if (instance == null) {
            instance = ServiceLoader.load(Platform.class, Platform.class.getClassLoader())
               .findFirst()
               .orElseThrow(() -> new IllegalStateException("PackEngine platform not installed yet"));
         }

         return instance;
      }

      private Holder() {
      }
   }
}
