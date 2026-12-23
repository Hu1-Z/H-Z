package frontline.combat.fcp.client.sound;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public final class SquadEngineProfile {
   public final List<String> vehicles = new ArrayList<>();
   public final boolean helicopter;
   public final float rotorPitchMin;
   public final float rotorPitchMax;
   public final float rpmMax;
   public final float rpmLoad;
   public final float rpmRise;
   public final float rpmFall;
   public final float exteriorVolume;
   public final float interiorVolume;
   public final SquadEngineProfile.OneShot startExt;
   public final SquadEngineProfile.OneShot startInt;
   public final SquadEngineProfile.OneShot stopExt;
   public final SquadEngineProfile.OneShot stopInt;
   public final List<SquadEngineProfile.Layer> layers = new ArrayList<>();

   SquadEngineProfile(JsonObject json) {
      for (JsonElement e : GsonHelper.getAsJsonArray(json, "vehicles")) {
         this.vehicles.add(e.getAsString());
      }

      JsonObject rpm = GsonHelper.getAsJsonObject(json, "rpm");
      this.rpmMax = GsonHelper.getAsFloat(rpm, "max");
      this.rpmLoad = GsonHelper.getAsFloat(rpm, "load", 0.0F);
      this.rpmRise = GsonHelper.getAsFloat(rpm, "rise");
      this.rpmFall = GsonHelper.getAsFloat(rpm, "fall");
      this.helicopter = GsonHelper.getAsString(json, "mode", "ground").equals("helicopter");
      JsonArray rp = json.has("rotor_pitch") ? json.getAsJsonArray("rotor_pitch") : null;
      this.rotorPitchMin = rp == null ? 1.0F : rp.get(0).getAsFloat();
      this.rotorPitchMax = rp == null ? 1.0F : rp.get(1).getAsFloat();
      this.exteriorVolume = GsonHelper.getAsFloat(json, "exterior_volume", 1.0F);
      this.interiorVolume = GsonHelper.getAsFloat(json, "interior_volume", 1.0F);
      JsonObject start = GsonHelper.getAsJsonObject(json, "start", new JsonObject());
      JsonObject stop = GsonHelper.getAsJsonObject(json, "stop", new JsonObject());
      this.startExt = SquadEngineProfile.OneShot.of(start, "exterior");
      this.startInt = SquadEngineProfile.OneShot.of(start, "interior");
      this.stopExt = SquadEngineProfile.OneShot.of(stop, "exterior");
      this.stopInt = SquadEngineProfile.OneShot.of(stop, "interior");

      for (JsonElement e : GsonHelper.getAsJsonArray(json, "layers")) {
         this.layers.add(new SquadEngineProfile.Layer(e.getAsJsonObject()));
      }
   }

   public static final class Layer {
      public final ResourceLocation sound;
      public final boolean interior;
      public final float gain;
      public final float[] fade;
      public final boolean fadeOnThrottle;
      public final float[] distanceFade;
      public final List<SquadEngineProfile.Modulator> volume = new ArrayList<>();
      public final List<SquadEngineProfile.Modulator> pitch = new ArrayList<>();

      Layer(JsonObject o) {
         this.sound = ResourceLocation.parse(GsonHelper.getAsString(o, "sound"));
         this.interior = GsonHelper.getAsBoolean(o, "interior", false);
         this.gain = GsonHelper.getAsFloat(o, "gain", 1.0F);
         if (o.has("fade")) {
            JsonArray a = o.getAsJsonArray("fade");
            this.fade = new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat(), a.get(3).getAsFloat()};
         } else {
            this.fade = null;
         }

         this.fadeOnThrottle = GsonHelper.getAsString(o, "fade_param", "rpm").equalsIgnoreCase("throttle");
         if (o.has("distance_fade")) {
            JsonArray d = o.getAsJsonArray("distance_fade");
            this.distanceFade = new float[]{d.get(0).getAsFloat(), d.get(1).getAsFloat(), d.get(2).getAsFloat(), d.get(3).getAsFloat()};
         } else {
            this.distanceFade = null;
         }

         if (o.has("volume_mods")) {
            for (JsonElement e : o.getAsJsonArray("volume_mods")) {
               this.volume.add(new SquadEngineProfile.Modulator(e.getAsJsonObject()));
            }
         }

         if (o.has("pitch_mods")) {
            for (JsonElement e : o.getAsJsonArray("pitch_mods")) {
               this.pitch.add(new SquadEngineProfile.Modulator(e.getAsJsonObject()));
            }
         }
      }

      public float volume(float rpm, float throttle) {
         float v = this.gain * window(this.fade, this.fadeOnThrottle ? throttle : rpm);

         for (SquadEngineProfile.Modulator m : this.volume) {
            v *= m.eval(rpm, throttle);
         }

         return v;
      }

      public float pitch(float rpm, float throttle) {
         float p = 1.0F;

         for (SquadEngineProfile.Modulator m : this.pitch) {
            p *= m.eval(rpm, throttle);
         }

         return p;
      }

      public float distanceVolume(float distance) {
         return window(this.distanceFade, distance);
      }

      private static float window(float[] fade, float x) {
         if (fade == null) {
            return 1.0F;
         } else {
            float inStart = fade[0];
            float inEnd = fade[1];
            float outStart = fade[2];
            float outEnd = fade[3];
            if (x < inStart) {
               return 0.0F;
            } else if (x < inEnd) {
               return (x - inStart) / (inEnd - inStart);
            } else if (x <= outStart) {
               return 1.0F;
            } else {
               return x < outEnd ? 1.0F - (x - outStart) / (outEnd - outStart) : 0.0F;
            }
         }
      }
   }

   public static final class Modulator {
      final boolean rpm;
      final boolean abs;
      final float minIn;
      final float maxIn;
      final float minOut;
      final float maxOut;

      Modulator(JsonObject o) {
         this.rpm = GsonHelper.getAsString(o, "param").equalsIgnoreCase("rpm");
         this.abs = GsonHelper.getAsBoolean(o, "abs", false);
         JsonArray in = o.getAsJsonArray("in");
         JsonArray out = o.getAsJsonArray("out");
         this.minIn = in.get(0).getAsFloat();
         this.maxIn = in.get(1).getAsFloat();
         this.minOut = out.get(0).getAsFloat();
         this.maxOut = out.get(1).getAsFloat();
      }

      float eval(float rpmValue, float throttle) {
         float x = this.rpm ? rpmValue : throttle;
         if (this.abs) {
            x = Math.abs(x);
         }

         if (this.maxIn <= this.minIn) {
            return this.minOut;
         }

         float c = Math.max(this.minIn, Math.min(this.maxIn, x));
         return this.minOut + (c - this.minIn) * (this.maxOut - this.minOut) / (this.maxIn - this.minIn);
      }
   }

   public record OneShot(ResourceLocation sound, float volume, float duration) {
      static SquadEngineProfile.OneShot of(JsonObject parent, String key) {
         if (!parent.has(key)) {
            return null;
         }

         JsonObject o = parent.getAsJsonObject(key);
         return new SquadEngineProfile.OneShot(
            ResourceLocation.parse(GsonHelper.getAsString(o, "sound")), GsonHelper.getAsFloat(o, "volume", 1.0F), GsonHelper.getAsFloat(o, "duration", 0.0F)
         );
      }
   }
}
