package frontline.combat.fcp.vehicle.humvee;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

public final class HumveeAttachments {
   private static final Map<String, List<HumveeAttachments.Category>> DATA = new LinkedHashMap<>();
   private static boolean loaded = false;

   private HumveeAttachments() {
   }

   private static synchronized void ensureLoaded() {
      if (!loaded) {
         loaded = true;

         try (InputStreamReader reader = new InputStreamReader(
               HumveeAttachments.class.getResourceAsStream("/fcp_humvee_attachments.json"), StandardCharsets.UTF_8
            )) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            for (Entry<String, JsonElement> veh : root.entrySet()) {
               List<HumveeAttachments.Category> cats = new ArrayList<>();
               JsonObject catObj = veh.getValue().getAsJsonObject();

               for (Entry<String, JsonElement> ce : catObj.entrySet()) {
                  JsonObject c = ce.getValue().getAsJsonObject();
                  JsonArray ja = c.getAsJsonArray("aabb");
                  double[] box = new double[6];

                  for (int i = 0; i < 6; i++) {
                     box[i] = ja.get(i).getAsDouble();
                  }

                  boolean turret = c.has("turret") && c.get("turret").getAsBoolean();
                  boolean single = c.has("single") && c.get("single").getAsBoolean();
                  cats.add(new HumveeAttachments.Category(ce.getKey(), box, c.get("variants").getAsInt(), turret, single));
               }

               DATA.put(veh.getKey(), cats);
            }
         } catch (Exception e) {
            System.err.println("[FCP] Failed to load humvee attachment data: " + e);
         }
      }
   }

   public static String vehicleName(EntityType<?> type) {
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
      return id == null ? "" : id.getPath();
   }

   public static List<HumveeAttachments.Category> categories(String vehicle) {
      ensureLoaded();
      return DATA.getOrDefault(vehicle, List.of());
   }

   public static void applyVisibility(GeoModel<?> model, HumveeVehicle vehicle) {
      model.getBone("Attachments").ifPresent(attachments -> {
         for (GeoBone category : attachments.getChildBones()) {
            int selected = vehicle.getAttachmentIndex(category.getName());
            List<GeoBone> variants = category.getChildBones();

            for (int i = 0; i < variants.size(); i++) {
               setHiddenDeep(variants.get(i), i != selected);
            }
         }
      });

      for (HumveeAttachments.Category c : categories(vehicle.humveeName())) {
         if (c.turret || c.single) {
            boolean hidden = vehicle.getAttachmentIndex(c.name) != 0;
            model.getBone(c.name).ifPresent(bone -> setHiddenDeep(bone, hidden));
         }
      }
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   public static final class Category {
      public final String name;
      public final double[] aabb;
      public final int variantCount;
      public final boolean turret;
      public final boolean single;

      Category(String name, double[] aabb, int variantCount, boolean turret, boolean single) {
         this.name = name;
         this.aabb = aabb;
         this.variantCount = variantCount;
         this.turret = turret;
         this.single = single;
      }

      public double[][] corners() {
         double[] a = this.aabb;
         return new double[][]{
            {a[0], a[1], a[2]},
            {a[0], a[1], a[5]},
            {a[0], a[4], a[2]},
            {a[0], a[4], a[5]},
            {a[3], a[1], a[2]},
            {a[3], a[1], a[5]},
            {a[3], a[4], a[2]},
            {a[3], a[4], a[5]}
         };
      }
   }
}
