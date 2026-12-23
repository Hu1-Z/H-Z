package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SoundInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public final class ReloadSoundStopper {
   private static final double RANGE = 96.0;
   private static final Map<VehicleEntity, Map<String, int[]>> STATE = new WeakHashMap<>();

   private ReloadSoundStopper() {
   }

   public static void tick(VehicleEntity vehicle) {
      if (vehicle.level() instanceof ServerLevel level) {
         Map var9 = STATE.computeIfAbsent(vehicle, v -> new HashMap<>());

         for (Entry<String, GunData> e : vehicle.getGunDataMap().entrySet()) {
            GunData data = e.getValue();
            int type = data.selectedAmmoType.get();
            int reload = data.reload.time();
            int[] prev = (int[])var9.get(e.getKey());
            if (prev != null && prev[0] != type && prev[1] > 0) {
               stopReloadSounds(level, vehicle, data);
            }

            var9.put(e.getKey(), new int[]{type, reload});
         }
      }
   }

   private static void stopReloadSounds(ServerLevel level, VehicleEntity vehicle, GunData data) {
      SoundInfo info = (SoundInfo)data.get(GunProp.SOUND_INFO);
      stop(level, vehicle, info.vehicleReload);
      stop(level, vehicle, info.getVehicleReload3p());
   }

   private static void stop(ServerLevel level, VehicleEntity vehicle, SoundEvent sound) {
      if (sound != null) {
         ClientboundStopSoundPacket packet = new ClientboundStopSoundPacket(sound.getLocation(), SoundSource.PLAYERS);

         for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(vehicle) <= 9216.0) {
               player.connection.send(packet);
            }
         }
      }
   }
}
