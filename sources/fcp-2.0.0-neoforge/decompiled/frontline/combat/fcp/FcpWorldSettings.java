package frontline.combat.fcp;

import com.atsuishio.superbwarfare.data.gun.GunData;
import frontline.combat.fcp.network.SetMulticrewPacket;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid = "fcp")
public final class FcpWorldSettings extends SavedData {
   private static final String NAME = "fcp_world_settings";
   public static final List<String> ARTILLERY = List.of(
      "fcp:m109", "fcp:msta", "fcp:2s31", "fcp:stryker_mortar", "fcp:toyota_hilux_mortar", "fcp:ural_grad", "fcp:toyota_hilux_rocket_pod"
   );
   private static volatile FcpWorldSettings.Snapshot current = FcpWorldSettings.Snapshot.DEFAULT;
   private boolean lockInventories;
   private boolean fillNewVehicles;
   private boolean armorModel;
   private float artilleryWorld = 1.0F;
   private final Map<String, Float> artillery = new LinkedHashMap<>();
   private static final Map<GunData, String> ARTILLERY_GUNS = Collections.synchronizedMap(new WeakHashMap<>());

   public static FcpWorldSettings.Snapshot current() {
      return current;
   }

   public static void acceptFromServer(FcpWorldSettings.Snapshot snapshot) {
      current = snapshot;
   }

   public static boolean refuseInventory(Player player) {
      if (!current.lockInventories()) {
         return false;
      }

      player.displayClientMessage(Component.translatable("gui.fcp.config.inventories_locked"), true);
      return true;
   }

   public static FcpWorldSettings get(MinecraftServer server) {
      return (FcpWorldSettings)server.overworld()
         .getDataStorage()
         .computeIfAbsent(new Factory(FcpWorldSettings::new, FcpWorldSettings::load), "fcp_world_settings");
   }

   public void setLockInventories(boolean lock) {
      this.lockInventories = lock;
      this.changed();
   }

   public void setFillNewVehicles(boolean fill) {
      this.fillNewVehicles = fill;
      this.changed();
   }

   public void setArmorModel(boolean on) {
      this.armorModel = on;
      this.changed();
   }

   public void setArtilleryWorld(float multiplier) {
      this.artilleryWorld = multiplier;
      this.changed();
   }

   public void setArtillery(String vehicle, float multiplier) {
      if (ARTILLERY.contains(vehicle)) {
         if (multiplier == 1.0F) {
            this.artillery.remove(vehicle);
         } else {
            this.artillery.put(vehicle, multiplier);
         }

         this.changed();
      }
   }

   private void changed() {
      this.setDirty();
      this.publish();
   }

   private void publish() {
      current = new FcpWorldSettings.Snapshot(
         this.lockInventories, this.fillNewVehicles, this.armorModel, this.artilleryWorld, Collections.unmodifiableMap(new LinkedHashMap<>(this.artillery))
      );
   }

   private static FcpWorldSettings load(CompoundTag tag, Provider registries) {
      FcpWorldSettings s = new FcpWorldSettings();
      s.lockInventories = tag.getBoolean("LockInventories");
      s.fillNewVehicles = tag.getBoolean("FillNewVehicles");
      s.armorModel = tag.getBoolean("ArmorModel");
      s.artilleryWorld = tag.contains("ArtilleryWorld") ? tag.getFloat("ArtilleryWorld") : 1.0F;
      CompoundTag per = tag.getCompound("Artillery");

      for (String key : per.getAllKeys()) {
         s.artillery.put(key, per.getFloat(key));
      }

      return s;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      tag.putBoolean("LockInventories", this.lockInventories);
      tag.putBoolean("FillNewVehicles", this.fillNewVehicles);
      tag.putBoolean("ArmorModel", this.armorModel);
      tag.putFloat("ArtilleryWorld", this.artilleryWorld);
      CompoundTag per = new CompoundTag();
      this.artillery.forEach(per::putFloat);
      tag.put("Artillery", per);
      return tag;
   }

   @SubscribeEvent
   public static void onServerStarted(ServerStartedEvent event) {
      get(event.getServer()).publish();
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      current = FcpWorldSettings.Snapshot.DEFAULT;
   }

   @SubscribeEvent
   public static void onLogin(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         SetMulticrewPacket.sendStateTo(player);
      }
   }

   public static void trackArtilleryGun(GunData main, String vehicle) {
      if (!ARTILLERY_GUNS.containsKey(main)) {
         ARTILLERY_GUNS.put(main, vehicle);
      }
   }

   public static double gravityMultiplier(GunData data) {
      String vehicle = ARTILLERY_GUNS.get(data);
      if (vehicle == null) {
         return 1.0;
      }

      FcpWorldSettings.Snapshot s = current;
      return s.artilleryWorld() * s.artillery(vehicle);
   }

   public record Snapshot(boolean lockInventories, boolean fillNewVehicles, boolean armorModel, float artilleryWorld, Map<String, Float> artillery) {
      public static final FcpWorldSettings.Snapshot DEFAULT = new FcpWorldSettings.Snapshot(false, false, false, 1.0F, Map.of());

      public float artillery(String vehicle) {
         return this.artillery.getOrDefault(vehicle, 1.0F);
      }
   }
}
