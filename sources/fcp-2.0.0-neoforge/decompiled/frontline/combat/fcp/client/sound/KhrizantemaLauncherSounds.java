package frontline.combat.fcp.client.sound;

import frontline.combat.fcp.entity.vehicle.Khrizantema.KhrizantemaEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class KhrizantemaLauncherSounds {
   private static final double RANGE = 96.0;
   private static final SoundEvent UP_EXT = event("squad.bradley.tow.up_ext");
   private static final SoundEvent UP_INT = event("squad.bradley.tow.up_int");
   private static final SoundEvent DOWN_EXT = event("squad.bradley.tow.down_ext");
   private static final SoundEvent DOWN_INT = event("squad.bradley.tow.down_int");
   private static final Map<KhrizantemaEntity, KhrizantemaLauncherSounds.State> STATES = new WeakHashMap<>();

   private KhrizantemaLauncherSounds() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.player != null && !mc.isPaused()) {
         for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof KhrizantemaEntity vehicle && !(vehicle.distanceToSqr(mc.player) > 9216.0)) {
               float now = vehicle.arm();
               KhrizantemaLauncherSounds.State s = STATES.get(vehicle);
               if (s == null) {
                  s = new KhrizantemaLauncherSounds.State();
                  s.last = now;
                  STATES.put(vehicle, s);
               } else {
                  int dir = Float.compare(now, s.last);
                  boolean inLauncher = now > 0.0F && now < 126.0F || s.last > 0.0F && s.last < 126.0F;
                  if (dir != 0 && inLauncher && dir != s.heard) {
                     s.heard = dir;
                     play(mc, vehicle, dir > 0);
                  } else if (!inLauncher) {
                     s.heard = 0;
                  }

                  s.last = now;
               }
            }
         }
      }
   }

   private static void play(Minecraft mc, KhrizantemaEntity vehicle, boolean up) {
      boolean inside = mc.player.getVehicle() == vehicle && mc.options.getCameraType().isFirstPerson();
      SoundInstance sound = inside
         ? new SimpleSoundInstance(
            (up ? UP_INT : DOWN_INT).getLocation(), SoundSource.NEUTRAL, 1.0F, 1.0F, RandomSource.create(), false, 0, Attenuation.NONE, 0.0, 0.0, 0.0, true
         )
         : new SimpleSoundInstance(
            up ? UP_EXT : DOWN_EXT, SoundSource.NEUTRAL, 1.0F, 1.0F, RandomSource.create(), vehicle.getX(), vehicle.getY() + 2.0, vehicle.getZ()
         );
      mc.getSoundManager().play(sound);
   }

   private static SoundEvent event(String name) {
      return SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("fcp", name));
   }

   private static final class State {
      float last;
      int heard;
   }
}
