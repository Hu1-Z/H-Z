package org.cnpccombat.logic;

import com.google.gson.stream.JsonReader;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.bettercombat.api.AttributesContainer;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.api.WeaponAttributesHelper;
import net.bettercombat.api.WeaponAttributes.Attack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.cnpccombat.CnpcCombat;
import org.jetbrains.annotations.Nullable;

public final class AnimationGroupRegistry {
   private static final String DATA_FOLDER = "weapon_attributes";
   private static final Map<ResourceLocation, AttributesContainer> CONTAINERS = new ConcurrentHashMap<>();
   private static final Map<String, WeaponAttributes> RESOLVED = new ConcurrentHashMap<>();
   private static volatile List<String> AVAILABLE = Collections.emptyList();
   private static volatile Map<String, String> POSES = Collections.emptyMap();
   private static volatile Set<String> TWO_HANDED = Collections.emptySet();

   private AnimationGroupRegistry() {
   }

   public static void reload(ResourceManager resourceManager) {
      Map<ResourceLocation, AttributesContainer> found = new HashMap<>();
      Map<ResourceLocation, Resource> resources = resourceManager.listResources("weapon_attributes", path -> path.getPath().endsWith(".json"));

      for (Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
         ResourceLocation file = entry.getKey();
         ResourceLocation groupId = toGroupId(file);
         if (groupId != null) {
            try (BufferedReader reader = entry.getValue().openAsReader()) {
               JsonReader json = new JsonReader(reader);

               try {
                  AttributesContainer container = WeaponAttributesHelper.decode(json);
                  if (container != null) {
                     found.put(groupId, container);
                  }
               } catch (Throwable var13) {
                  try {
                     json.close();
                  } catch (Throwable var12) {
                     var13.addSuppressed(var12);
                  }

                  throw var13;
               }

               json.close();
            } catch (Exception e) {
               CnpcCombat.LOGGER.debug("Cannot parse weapon_attributes '{}': {}", file, e.toString());
            }
         }
      }

      CONTAINERS.clear();
      CONTAINERS.putAll(found);
      Map<String, WeaponAttributes> resolved = new HashMap<>();

      for (Entry<ResourceLocation, AttributesContainer> entry : found.entrySet()) {
         WeaponAttributes attributes = resolve(entry.getKey(), entry.getValue());
         if (hasUsableAttacks(attributes)) {
            resolved.put(entry.getKey().toString(), attributes);
         }
      }

      RESOLVED.clear();
      RESOLVED.putAll(resolved);
      List<String> ids = new ArrayList<>(resolved.keySet());
      Collections.sort(ids);
      AVAILABLE = Collections.unmodifiableList(ids);
      Map<String, String> poses = new LinkedHashMap<>();
      Set<String> twoHanded = new LinkedHashSet<>();

      for (String id : ids) {
         WeaponAttributes attributes = resolved.get(id);
         String pose = attributes == null ? null : attributes.pose();
         if (pose != null && !pose.isBlank()) {
            poses.put(id, pose);
            if (attributes.isTwoHanded()) {
               twoHanded.add(id);
            }
         }
      }

      POSES = Collections.unmodifiableMap(poses);
      TWO_HANDED = Collections.unmodifiableSet(twoHanded);
   }

   @Nullable
   private static ResourceLocation toGroupId(ResourceLocation file) {
      String path = file.getPath();
      if (!path.startsWith("weapon_attributes/")) {
         return null;
      }

      path = path.substring("weapon_attributes".length() + 1);
      int dot = path.lastIndexOf(46);
      if (dot > 0) {
         path = path.substring(0, dot);
      }

      return path.isEmpty() ? null : ResourceLocation.tryParse(file.getNamespace() + ":" + path);
   }

   @Nullable
   private static WeaponAttributes resolve(ResourceLocation groupId, AttributesContainer container) {
      try {
         List<WeaponAttributes> chain = new ArrayList<>();
         AttributesContainer current = container;
         Set<String> visited = new HashSet<>();
         visited.add(groupId.toString());

         while (current != null) {
            chain.add(0, current.attributes());
            String parent = current.parent();
            if (parent == null || parent.isBlank() || !visited.add(parent)) {
               break;
            }

            ResourceLocation parentId = ResourceLocation.tryParse(parent);
            current = parentId == null ? null : CONTAINERS.get(parentId);
         }

         WeaponAttributes result = WeaponAttributes.empty();

         for (WeaponAttributes step : chain) {
            if (step != null) {
               result = WeaponAttributesHelper.override(result, step);
            }
         }

         WeaponAttributesHelper.validate(result);
         return result;
      } catch (Exception e) {
         CnpcCombat.LOGGER.debug("Skipping weapon_attributes '{}': {}", groupId, e.getMessage());
         return null;
      }
   }

   private static boolean hasUsableAttacks(@Nullable WeaponAttributes attributes) {
      if (attributes != null && attributes.attacks() != null && attributes.attacks().length != 0) {
         for (Attack attack : attributes.attacks()) {
            if (attack != null && attack.animation() != null && !attack.animation().isBlank()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Nullable
   public static WeaponAttributes get(@Nullable String groupId) {
      return groupId != null && !groupId.isBlank() ? RESOLVED.get(groupId) : null;
   }

   public static boolean isValid(@Nullable String groupId) {
      return get(groupId) != null;
   }

   public static List<String> available() {
      return AVAILABLE;
   }

   @Nullable
   public static String poseOf(@Nullable String groupId) {
      return groupId != null && !groupId.isBlank() ? POSES.get(groupId) : null;
   }

   public static boolean isTwoHanded(@Nullable String groupId) {
      return groupId != null && TWO_HANDED.contains(groupId);
   }

   public static List<String> exportIds() {
      return new ArrayList<>(AVAILABLE);
   }

   public static Map<String, String> exportPoses() {
      return new LinkedHashMap<>(POSES);
   }

   public static Set<String> exportTwoHanded() {
      return new LinkedHashSet<>(TWO_HANDED);
   }

   public static void acceptFromServer(List<String> ids, Map<String, String> poses, Set<String> twoHanded) {
      List<String> copy = new ArrayList<>(ids);
      Collections.sort(copy);
      AVAILABLE = Collections.unmodifiableList(copy);
      POSES = Collections.unmodifiableMap(new LinkedHashMap<>(poses));
      TWO_HANDED = Collections.unmodifiableSet(new LinkedHashSet<>(twoHanded));
   }

   public static boolean hasData() {
      return !AVAILABLE.isEmpty();
   }
}
