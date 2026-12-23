package frontline.combat.fcp.client.sound;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public final class SquadWeaponProfile {
   public final List<String> vehicles = new ArrayList<>();
   public final Map<String, SquadWeaponProfile.Weapon> weapons = new HashMap<>();
   public final SquadWeaponProfile.Turret turret;
   public final SquadWeaponProfile.Turret station;

   SquadWeaponProfile(JsonObject json) {
      for (JsonElement e : GsonHelper.getAsJsonArray(json, "vehicles")) {
         this.vehicles.add(e.getAsString());
      }

      JsonObject w = GsonHelper.getAsJsonObject(json, "weapons", new JsonObject());

      for (String key : w.keySet()) {
         this.weapons.put(key, new SquadWeaponProfile.Weapon(w.getAsJsonObject(key)));
      }

      this.turret = json.has("turret") ? new SquadWeaponProfile.Turret(json.getAsJsonObject("turret")) : null;
      this.station = json.has("station") ? new SquadWeaponProfile.Turret(json.getAsJsonObject("station")) : null;
   }

   private static List<SquadWeaponProfile.Layer> layers(JsonObject parent, String key) {
      List<SquadWeaponProfile.Layer> list = new ArrayList<>();
      if (parent.has(key)) {
         for (JsonElement e : parent.getAsJsonArray(key)) {
            list.add(new SquadWeaponProfile.Layer(e.getAsJsonObject()));
         }
      }

      return list;
   }

   public static final class Layer {
      public final ResourceLocation sound;
      public final float gain;
      public final float[] fade;
      public final boolean spatial;
      public final float falloff;
      public final float delay;

      Layer(JsonObject o) {
         this.sound = ResourceLocation.parse(GsonHelper.getAsString(o, "sound"));
         this.gain = GsonHelper.getAsFloat(o, "gain", 1.0F);
         if (o.has("fade")) {
            JsonArray a = o.getAsJsonArray("fade");
            this.fade = new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat(), a.get(3).getAsFloat()};
         } else {
            this.fade = null;
         }

         this.spatial = GsonHelper.getAsBoolean(o, "spatial", true);
         this.falloff = GsonHelper.getAsFloat(o, "falloff", 0.0F);
         this.delay = GsonHelper.getAsFloat(o, "delay", 0.0F);
      }

      public float crossFade(float d) {
         if (this.fade == null) {
            return 1.0F;
         } else {
            float inStart = this.fade[0];
            float inEnd = this.fade[1];
            float outStart = this.fade[2];
            float outEnd = this.fade[3];
            if (d < inStart) {
               return 0.0F;
            } else if (d < inEnd) {
               return (d - inStart) / (inEnd - inStart);
            } else if (d <= outStart) {
               return 1.0F;
            } else {
               return d < outEnd ? 1.0F - (d - outStart) / (outEnd - outStart) : 0.0F;
            }
         }
      }
   }

   public static final class Turret {
      public final ResourceLocation loop;
      public final float speedScale;
      public final float[] pitchIn;
      public final float[] pitchOut;
      public final float[] volumeIn;
      public final float[] volumeOut;
      public final float insideVolume;
      public final float outsideVolume;
      public final SquadWeaponProfile.Turret.Click start;
      public final SquadWeaponProfile.Turret.Click stop;

      Turret(JsonObject o) {
         this.loop = ResourceLocation.parse(GsonHelper.getAsString(o, "loop"));
         this.speedScale = GsonHelper.getAsFloat(o, "speed_scale", 1.0F);
         JsonObject pm = GsonHelper.getAsJsonObject(o, "pitch_mod");
         JsonObject vm = GsonHelper.getAsJsonObject(o, "volume_mod");
         this.pitchIn = pair(pm, "in");
         this.pitchOut = pair(pm, "out");
         this.volumeIn = pair(vm, "in");
         this.volumeOut = pair(vm, "out");
         this.insideVolume = GsonHelper.getAsFloat(o, "inside_volume", 1.0F);
         this.outsideVolume = GsonHelper.getAsFloat(o, "outside_volume", 1.0F);
         this.start = SquadWeaponProfile.Turret.Click.of(o, "start");
         this.stop = SquadWeaponProfile.Turret.Click.of(o, "stop");
      }

      private static float[] pair(JsonObject o, String key) {
         JsonArray a = o.getAsJsonArray(key);
         return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat()};
      }

      public static float modulate(float x, float[] in, float[] out) {
         if (in[1] <= in[0]) {
            return out[0];
         }

         float c = Math.max(in[0], Math.min(in[1], x));
         return out[0] + (c - in[0]) * (out[1] - out[0]) / (in[1] - in[0]);
      }

      public record Click(ResourceLocation sound, float volume, float pitchMin, float pitchMax) {
         static SquadWeaponProfile.Turret.Click of(JsonObject parent, String key) {
            if (!parent.has(key)) {
               return null;
            }

            JsonObject c = parent.getAsJsonObject(key);
            float[] p = c.has("pitch") ? SquadWeaponProfile.Turret.pair(c, "pitch") : new float[]{1.0F, 1.0F};
            return new SquadWeaponProfile.Turret.Click(
               ResourceLocation.parse(GsonHelper.getAsString(c, "sound")), GsonHelper.getAsFloat(c, "volume", 1.0F), p[0], p[1]
            );
         }
      }
   }

   public static final class Weapon {
      public final float volume;
      public final int burstGap;
      public final List<SquadWeaponProfile.Layer> start1p;
      public final List<SquadWeaponProfile.Layer> loop1p;
      public final List<SquadWeaponProfile.Layer> tail1p;
      public final List<SquadWeaponProfile.Layer> start3p;
      public final List<SquadWeaponProfile.Layer> loop3p;
      public final List<SquadWeaponProfile.Layer> tail3p;

      Weapon(JsonObject o) {
         this.volume = GsonHelper.getAsFloat(o, "volume", 1.0F);
         this.burstGap = GsonHelper.getAsInt(o, "burst_gap", 5);
         JsonObject fp = GsonHelper.getAsJsonObject(o, "first_person", new JsonObject());
         JsonObject tp = GsonHelper.getAsJsonObject(o, "third_person", new JsonObject());
         this.start1p = SquadWeaponProfile.layers(fp, "start");
         this.loop1p = SquadWeaponProfile.layers(fp, "loop");
         this.tail1p = SquadWeaponProfile.layers(fp, "tail");
         this.start3p = SquadWeaponProfile.layers(tp, "start");
         this.loop3p = SquadWeaponProfile.layers(tp, "loop");
         this.tail3p = SquadWeaponProfile.layers(tp, "tail");
      }
   }
}
