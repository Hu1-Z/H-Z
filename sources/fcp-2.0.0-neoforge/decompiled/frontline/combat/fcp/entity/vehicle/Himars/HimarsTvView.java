package frontline.combat.fcp.entity.vehicle.Himars;

import com.mojang.logging.LogUtils;
import frontline.combat.fcp.entity.projectile.Himars.HimarsMissileEntity;
import frontline.combat.fcp.mixins.ChunkMapAccessor;
import frontline.combat.fcp.mixins.TrackedEntityAccessor;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(modid = "fcp")
public final class HimarsTvView {
   private static final TicketType<ChunkPos> LAUNCHER_TICKET = TicketType.create("fcp_himars_tv", Comparator.comparingLong(ChunkPos::toLong), 40);
   private static final Set<UUID> VIEWING = new HashSet<>();

   private HimarsTvView() {
   }

   public static HimarsMissileEntity missileOf(ServerPlayer player) {
      return player.getVehicle() instanceof HimarsEntity himars ? himars.tvMissileOf(player) : null;
   }

   public static Entity viewOf(ServerPlayer player) {
      HimarsMissileEntity missile = missileOf(player);
      return (Entity)(missile != null ? missile : player);
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         HimarsMissileEntity var4 = missileOf(player);
         if (player.tickCount % 10 == 0 && (var4 != null || VIEWING.contains(player.getUUID()) || player.getVehicle() instanceof HimarsEntity)) {
            LogUtils.getLogger()
               .info(
                  "[HIMARS-DBG] SERVER view t={} missile={} missileXZ={} lastSection={} playerSection={}",
                  new Object[]{
                     player.tickCount,
                     var4 == null ? "none" : var4.getId(),
                     var4 == null ? "-" : String.format("%.0f,%.0f", var4.getX(), var4.getZ()),
                     player.getLastSectionPos(),
                     SectionPos.of(player)
                  }
               );
         }

         if (var4 != null) {
            ChunkPos home = player.getRootVehicle().chunkPosition();
            player.serverLevel().getChunkSource().addRegionTicket(LAUNCHER_TICKET, home, 3, home);
            player.serverLevel().getChunkSource().move(player);
            VIEWING.add(player.getUUID());
         } else if (VIEWING.remove(player.getUUID())) {
            LogUtils.getLogger()
               .info(
                  "[HIMARS-DBG] SERVER view home: player y={} vehicle={} vehicleY={}",
                  new Object[]{
                     String.format("%.2f", player.getY()),
                     player.getVehicle() == null ? "none" : player.getVehicle().getId(),
                     player.getVehicle() == null ? "-" : String.format("%.2f", player.getVehicle().getY())
                  }
               );
            player.serverLevel().getChunkSource().move(player);
            resendVehicle(player);
         } else if (!player.getLastSectionPos().equals(SectionPos.of(player))) {
            player.serverLevel().getChunkSource().move(player);
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent event) {
      VIEWING.remove(event.getEntity().getUUID());
   }

   private static void resendVehicle(ServerPlayer player) {
      Entity root = player.getRootVehicle();
      if (root != player) {
         List<Entity> entities = new ArrayList<>();
         entities.add(root);

         for (Entity passenger : root.getIndirectPassengers()) {
            if (passenger != player) {
               entities.add(passenger);
            }
         }

         Int2ObjectMap<Object> trackers = ((ChunkMapAccessor)player.serverLevel().getChunkSource().chunkMap).fcp$entityMap();

         for (int i = entities.size() - 1; i >= 0; i--) {
            Object tracked = trackers.get(entities.get(i).getId());
            if (tracked != null) {
               ((TrackedEntityAccessor)tracked).fcp$serverEntity().removePairing(player);
            }
         }

         for (Entity entity : entities) {
            Object tracked = trackers.get(entity.getId());
            if (tracked != null) {
               ((TrackedEntityAccessor)tracked).fcp$serverEntity().addPairing(player);
            }
         }
      }
   }
}
