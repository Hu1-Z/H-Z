package tocraft.craftedcore.registration;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import tocraft.craftedcore.data.PlayerDataProvider;

public class PlayerDataRegistry {
   private static final Map<String, PlayerDataRegistry.TagData> CraftedTagKeys = new HashMap<>();

   public static void registerKey(String key, boolean persistent) {
      registerKey(key, persistent, true);
   }

   public static boolean isKeyRegistered(String key) {
      return CraftedTagKeys.containsKey(key);
   }

   public static void registerKey(String key, boolean persistent, boolean sync) {
      registerKey(key, persistent, sync, sync);
   }

   public static void registerKey(String key, boolean persistent, boolean syncToSelf, boolean syncToOthers) {
      CraftedTagKeys.put(key, new PlayerDataRegistry.TagData(persistent, syncToSelf, syncToOthers));
   }

   public static boolean isKeyPersistent(String key) {
      return CraftedTagKeys.containsKey(key) && CraftedTagKeys.get(key).persistent();
   }

   public static boolean shouldSyncKey(String key) {
      return shouldSyncTagToSelf(key) && shouldSyncTagToAll(key);
   }

   public static boolean shouldSyncTagToSelf(String key) {
      return CraftedTagKeys.containsKey(key) && CraftedTagKeys.get(key).syncToSelf();
   }

   public static boolean shouldSyncTagToAll(String key) {
      return CraftedTagKeys.containsKey(key) && CraftedTagKeys.get(key).syncToAll();
   }

   public static void writeTag(Player player, String key, @NotNull Tag value) throws PlayerDataRegistry.NotRegisteredTagKeyException {
      PlayerDataProvider playerDataProvider = (PlayerDataProvider)player;
      if (isKeyRegistered(key)) {
         playerDataProvider.craftedcore$writeTag(key, value);
      } else {
         throw new PlayerDataRegistry.NotRegisteredTagKeyException(key);
      }
   }

   public static Tag readTag(Player player, String key) throws PlayerDataRegistry.NotRegisteredTagKeyException {
      PlayerDataProvider playerDataProvider = (PlayerDataProvider)player;
      if (isKeyRegistered(key)) {
         return playerDataProvider.craftedcore$readTag(key);
      } else {
         throw new PlayerDataRegistry.NotRegisteredTagKeyException(key);
      }
   }

   public static Set<String> keySet() {
      return CraftedTagKeys.keySet();
   }

   public static class NotRegisteredTagKeyException extends IllegalArgumentException {
      public NotRegisteredTagKeyException(String key) {
         super("Player Data Key " + key + " not found!");
      }
   }

   private record TagData(boolean persistent, boolean syncToSelf, boolean syncToAll) {
   }
}
