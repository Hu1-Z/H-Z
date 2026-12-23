package tailorworks.betterbloodoverlay_1_20_1;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class BloodTypeRegistry {
   public static final float[] RED = new float[]{1.0F, 0.0F, 0.0F};
   private static final Map<String, float[]> BUILTIN = new HashMap<>();
   private static final Map<String, float[]> COLORS = new HashMap<>();
   private static final Map<EntityType<?>, float[]> CACHE = new HashMap<>();

   private BloodTypeRegistry() {
   }

   public static void refresh() {
      COLORS.clear();
      COLORS.putAll(BUILTIN);

      try {
         for (String raw : (List)BloodConfig.CLIENT.entityBloodColors.get()) {
            if (raw != null) {
               String s = raw.trim();
               int eq = s.indexOf(61);
               if (eq > 0 && eq < s.length() - 1) {
                  String id = s.substring(0, eq).trim().toLowerCase();
                  float[] c = hex(s.substring(eq + 1).trim());
                  if (c != null && ResourceLocation.tryParse(id) != null) {
                     COLORS.put(id, c);
                  }
               }
            }
         }
      } catch (Exception var6) {
      }

      CACHE.clear();
   }

   public static float[] colorFor(EntityType<?> type) {
      if (type == null) {
         return RED;
      }

      float[] cached = CACHE.get(type);
      if (cached != null) {
         return cached;
      }

      if (COLORS.isEmpty()) {
         refresh();
      }

      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
      float[] c = id != null ? COLORS.getOrDefault(id.toString(), RED) : RED;
      CACHE.put(type, c);
      return c;
   }

   public static float[] colorForId(String id) {
      if (id != null && !id.isEmpty()) {
         if (COLORS.isEmpty()) {
            refresh();
         }

         return COLORS.getOrDefault(id.toLowerCase(), RED);
      } else {
         return RED;
      }
   }

   public static float[] colorForUuid(UUID uuid) {
      if (uuid == null) {
         return RED;
      }

      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return RED;
      }

      for (Entity e : mc.level.entitiesForRendering()) {
         if (uuid.equals(e.getUUID())) {
            return colorFor(e.getType());
         }
      }

      return RED;
   }

   public static boolean isRed(float[] c) {
      return c == RED || c[0] == 1.0F && c[1] == 0.0F && c[2] == 0.0F;
   }

   private static float[] hex(String h) {
      if (h == null) {
         return null;
      }

      String s = h.startsWith("#") ? h.substring(1) : h;
      if (s.length() != 6) {
         return null;
      }

      try {
         int v = Integer.parseInt(s, 16);
         return new float[]{(v >> 16 & 0xFF) / 255.0F, (v >> 8 & 0xFF) / 255.0F, (v & 0xFF) / 255.0F};
      } catch (NumberFormatException ex) {
         return null;
      }
   }

   static {
      BUILTIN.put("minecraft:enderman", hex("8A2BE2"));
      BUILTIN.put("minecraft:endermite", hex("8A2BE2"));
      BUILTIN.put("minecraft:spider", hex("6FA8A0"));
      BUILTIN.put("minecraft:cave_spider", hex("6FA8A0"));
      BUILTIN.put("minecraft:silverfish", hex("9CB8B0"));
      BUILTIN.put("minecraft:bee", hex("D6C878"));
      BUILTIN.put("minecraft:squid", hex("3A62B8"));
      BUILTIN.put("minecraft:glow_squid", hex("38A8B8"));
      BUILTIN.put("minecraft:zombie", hex("6A2418"));
      BUILTIN.put("minecraft:husk", hex("6A2418"));
      BUILTIN.put("minecraft:zombie_villager", hex("6A2418"));
      BUILTIN.put("minecraft:drowned", hex("7A3C36"));
      BUILTIN.put("minecraft:zombified_piglin", hex("6A2418"));
      BUILTIN.put("minecraft:zoglin", hex("6A2418"));
      BUILTIN.put("minecraft:phantom", hex("4E5A68"));
   }
}
