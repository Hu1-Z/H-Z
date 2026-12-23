package frontline.combat.fcp.client.sound;

import com.atsuishio.superbwarfare.client.sound.VehicleSoundInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class SquadTrackSounds {
   private static boolean installed;
   private static final List<SquadTrackSounds.Layer> ABRAMS = List.of(
      ext("abrams", 1.5F, 1.0F, 500.0F, 500.0F, 0.4F, 1.0F),
      in("mtlb_int", 0.3F, 1000.0F, 3000.0F, 0.8F, 1.3F),
      in("speed_int", 0.7F, 1000.0F, 3000.0F, 0.8F, 1.0F)
   );
   private static final List<SquadTrackSounds.Layer> LEOPARD = List.of(
      ext("leopard", 1.1F, 0.0F, 1000.0F, 3000.0F, 0.8F, 1.3F),
      ext("leopard_speed", 2.25F, 0.0F, 2500.0F, 100.0F, 0.7F, 1.2F),
      in("mtlb_int", 0.6F, 1000.0F, 3000.0F, 0.8F, 1.3F),
      in("leopard_speed_int", 1.5F, 2500.0F, 100.0F, 0.7F, 1.2F)
   );
   private static final List<SquadTrackSounds.Layer> T90 = List.of(
      ext("t90", 1.5F, 1.0F, 500.0F, 500.0F, 0.5F, 1.2F),
      in("mtlb_int", 0.315F, 1000.0F, 3000.0F, 0.8F, 1.3F),
      in("speed_int", 1.0F, 1000.0F, 3000.0F, 0.8F, 1.0F)
   );
   private static final List<SquadTrackSounds.Layer> BMP = List.of(
      ext("bmp1", 1.5F, 1.0F, 500.0F, 500.0F, 0.5F, 1.2F),
      in("bradley_int", 0.18F, 1000.0F, 3000.0F, 0.8F, 1.1F),
      in("speed_int", 0.4F, 1000.0F, 3000.0F, 0.8F, 1.0F)
   );
   private static final List<SquadTrackSounds.Layer> BRADLEY = List.of(
      ext("bradley", 0.5F, 1.0F, 500.0F, 500.0F, 0.5F, 1.2F), in("bradley_int", 0.45F, 1000.0F, 3000.0F, 0.8F, 1.1F)
   );
   private static final List<SquadTrackSounds.Layer> WARRIOR = List.of(
      ext("warrior", 1.5F, 1.0F, 500.0F, 500.0F, 0.4F, 1.0F), in("mtlb_int", 0.75F, 1000.0F, 3000.0F, 0.64F, 1.04F)
   );
   private static final List<SquadTrackSounds.Layer> FV432 = List.of(
      ext("fv432", 0.4F, 0.0F, 200.0F, 800.0F, 0.4F, 1.0F), in("mtlb_int", 0.315F, 1000.0F, 3000.0F, 0.8F, 1.3F)
   );

   private SquadTrackSounds() {
   }

   private static SquadTrackSounds.Layer ext(String sound, float gain, float volFrom, float volTo, float pitchTo, float pitchMin, float pitchMax) {
      return new SquadTrackSounds.Layer(sound, false, gain, volFrom, volTo, pitchTo, pitchMin, pitchMax);
   }

   private static SquadTrackSounds.Layer in(String sound, float gain, float volTo, float pitchTo, float pitchMin, float pitchMax) {
      return new SquadTrackSounds.Layer(sound, true, gain, 0.0F, volTo, pitchTo, pitchMin, pitchMax);
   }

   private static List<SquadTrackSounds.Layer> familyOf(VehicleEntity vehicle) {
      String id = EntityType.getKey(vehicle.getType()).getPath();
      if (id.startsWith("leopard")) {
         return LEOPARD;
      } else if (id.startsWith("t72") || id.startsWith("t90") || id.startsWith("t14") || id.equals("msta")) {
         return T90;
      } else if (id.startsWith("bmp") || id.startsWith("brm") || id.equals("khrizantema") || id.equals("2s31")) {
         return BMP;
      } else if (id.startsWith("m2a") || id.equals("m6a2") || id.equals("aavp") || id.equals("m109")) {
         return BRADLEY;
      } else if (id.startsWith("puma") || id.equals("marder1a3")) {
         return WARRIOR;
      } else {
         return !id.startsWith("m113") && !id.equals("skif") ? ABRAMS : FV432;
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      if (!installed) {
         installed = true;
         VehicleEntity.playTrackSound = vehicle -> {
            SoundManager sounds = Minecraft.getInstance().getSoundManager();

            for (SquadTrackSounds.Layer layer : familyOf(vehicle)) {
               sounds.play(new SquadTrackSounds.Loop(vehicle, layer));
            }
         };
      }
   }

   private record Layer(String sound, boolean interior, float gain, float volFrom, float volTo, float pitchTo, float pitchMin, float pitchMax) {
   }

   private static final class Loop extends VehicleSoundInstance {
      private final SquadTrackSounds.Layer layer;

      Loop(VehicleEntity vehicle, SquadTrackSounds.Layer layer) {
         super(
            SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("fcp", "squad.tracks." + layer.sound())),
            Minecraft.getInstance(),
            vehicle
         );
         this.layer = layer;
      }

      private static float speed(VehicleEntity vehicle) {
         return (float)vehicle.getDeltaMovement().horizontalDistance() * 2000.0F;
      }

      protected boolean canPlay(VehicleEntity vehicle) {
         return vehicle.engineRunning();
      }

      protected float getPitch(VehicleEntity vehicle) {
         return Mth.lerp(Mth.clamp(speed(vehicle) / this.layer.pitchTo(), 0.0F, 1.0F), this.layer.pitchMin(), this.layer.pitchMax());
      }

      protected float getVolume(VehicleEntity vehicle) {
         Minecraft mc = Minecraft.getInstance();
         boolean inside = mc.player != null && mc.player.getVehicle() == vehicle && mc.options.getCameraType().isFirstPerson();
         return inside != this.layer.interior()
            ? 0.0F
            : Math.min(1.0F, this.layer.gain() * Mth.clamp((speed(vehicle) - this.layer.volFrom()) / (this.layer.volTo() - this.layer.volFrom()), 0.0F, 1.0F));
      }
   }
}
