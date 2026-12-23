package net.lionarius.skinrestorer.skin;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.lionarius.skinrestorer.util.PlayerUtils;
import org.jetbrains.annotations.Nullable;

public class SkinStorage {
   private final Map<UUID, SkinValue> skinMap = new ConcurrentHashMap<>();
   private final SkinIO skinIO;

   public SkinStorage(SkinIO skinIO) {
      this.skinIO = skinIO;
   }

   public boolean hasSavedSkin(UUID uuid) {
      return this.skinMap.containsKey(uuid) || this.skinIO.skinExists(uuid);
   }

   public SkinValue getSkin(UUID uuid, boolean cache) {
      SkinValue cached = this.skinMap.get(uuid);
      if (cached != null) {
         return cached;
      }

      Optional<SkinValue> loaded = this.skinIO.findSkin(uuid);
      if (loaded.isEmpty()) {
         return SkinValue.EMPTY;
      }

      SkinValue skin = loaded.get();
      if (!cache) {
         return skin;
      }

      SkinValue existing = this.skinMap.putIfAbsent(uuid, skin);
      return existing != null ? existing : skin;
   }

   public Optional<SkinValue> findSkin(UUID uuid) {
      SkinValue cached = this.skinMap.get(uuid);
      return cached != null ? Optional.of(cached) : this.skinIO.findSkin(uuid);
   }

   public SkinValue getSkin(UUID uuid) {
      return this.getSkin(uuid, true);
   }

   public void removeSkin(UUID uuid) {
      this.skinMap.remove(uuid);
   }

   public void deleteSkin(UUID uuid) {
      this.removeSkin(uuid);
      this.skinIO.deleteSkin(uuid);
   }

   public boolean setSkin(UUID uuid, SkinValue skin, boolean cache) {
      if (skin == null) {
         skin = SkinValue.EMPTY;
      }

      SkinValue previous = cache ? this.skinMap.get(uuid) : (this.hasSavedSkin(uuid) ? this.getSkin(uuid, false) : null);
      if (previous != null && skin.originalValue() == null) {
         skin = skin.setOriginalValue(previous.originalValue());
      }

      if (!cache) {
         this.skinMap.remove(uuid);
      }

      if (areSkinValuesEqual(skin, previous)) {
         return false;
      }

      if (cache) {
         this.skinMap.put(uuid, skin);
      }

      this.skinIO.saveSkin(uuid, skin);
      return true;
   }

   public boolean setSkin(UUID uuid, SkinValue skin) {
      return this.setSkin(uuid, skin, true);
   }

   private static boolean areSkinValuesEqual(@Nullable SkinValue first, @Nullable SkinValue second) {
      if (first == second) {
         return true;
      } else {
         return first != null && second != null
            ? first.provider().equals(second.provider())
               && Objects.equals(first.argument(), second.argument())
               && first.variant() == second.variant()
               && PlayerUtils.areSkinPropertiesEquals(first.value(), second.value())
               && PlayerUtils.areSkinPropertiesEquals(first.originalValue(), second.originalValue())
            : false;
      }
   }
}
