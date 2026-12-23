package frontline.combat.fcp.client.sound;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.entity.vehicle.AtgmLauncherVehicle;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class AtgmLauncherAnimation {
   private static final float OPEN_TICKS = 126.0F;
   private static final float CLOSE_TICKS = 113.2F;
   private static final double RANGE = 96.0;
   private static final SoundEvent UP_EXT = event("squad.bradley.tow.up_ext");
   private static final SoundEvent UP_INT = event("squad.bradley.tow.up_int");
   private static final SoundEvent DOWN_EXT = event("squad.bradley.tow.down_ext");
   private static final SoundEvent DOWN_INT = event("squad.bradley.tow.down_int");
   private static final Map<VehicleEntity, AtgmLauncherAnimation.State> STATES = new WeakHashMap<>();

   private AtgmLauncherAnimation() {
   }

   public static float openness(VehicleEntity vehicle, float partialTick) {
      AtgmLauncherAnimation.State s = STATES.get(vehicle);
      if (s == null) {
         return atgmSelected(vehicle) ? 1.0F : 0.0F;
      }

      float t = Mth.lerp(partialTick, s.progressO, s.progress);
      return t * t * (3.0F - 2.0F * t);
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.player != null && !mc.isPaused()) {
         for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof VehicleEntity vehicle
               && e instanceof AtgmLauncherVehicle launcher
               && launcher.hasAtgmLauncher()
               && !(vehicle.distanceToSqr(mc.player) > 9216.0)) {
               boolean wantOpen = atgmSelected(vehicle);
               AtgmLauncherAnimation.State s = STATES.get(vehicle);
               if (s == null) {
                  s = new AtgmLauncherAnimation.State();
                  s.open = wantOpen;
                  s.progress = s.progressO = wantOpen ? 1.0F : 0.0F;
                  STATES.put(vehicle, s);
               } else {
                  if (wantOpen != s.open) {
                     s.open = wantOpen;
                     play(mc, vehicle, wantOpen);
                  }

                  s.progressO = s.progress;
                  s.progress = s.open ? Math.min(1.0F, s.progress + 0.007936508F) : Math.max(0.0F, s.progress - 0.008833922F);
               }
            }
         }
      }
   }

   private static boolean atgmSelected(VehicleEntity vehicle) {
      return !(vehicle instanceof AtgmLauncherVehicle launcher)
         ? false
         : launcher.atgmWeapon().equals(CannonRecoilTransforms.gunnerGunName(vehicle)) && !launcher.atgmReloading();
   }

   private static void play(Minecraft mc, VehicleEntity vehicle, boolean open) {
      boolean inside = mc.player.getVehicle() == vehicle && mc.options.getCameraType().isFirstPerson();
      SoundInstance sound = inside
         ? new SimpleSoundInstance(
            (open ? UP_INT : DOWN_INT).getLocation(), SoundSource.NEUTRAL, 1.0F, 1.0F, RandomSource.create(), false, 0, Attenuation.NONE, 0.0, 0.0, 0.0, true
         )
         : new SimpleSoundInstance(
            open ? UP_EXT : DOWN_EXT, SoundSource.NEUTRAL, 1.0F, 1.0F, RandomSource.create(), vehicle.getX(), vehicle.getY() + 2.0, vehicle.getZ()
         );
      mc.getSoundManager().play(sound);
   }

   private static SoundEvent event(String name) {
      return SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("fcp", name));
   }

   private static final class State {
      boolean open;
      float progress;
      float progressO;
   }
}
