package frontline.combat.fcp.entity.vehicle.Stugna;

import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import frontline.combat.fcp.FCPConfig;
import frontline.combat.fcp.network.FCPNetwork;
import frontline.combat.fcp.network.StugnaRemoteStatePacket;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "fcp")
public final class StugnaRemote {
   private static final Map<UUID, StugnaRemote.Session> SESSIONS = new ConcurrentHashMap<>();
   private static final double MAX_OPERATOR_DISTANCE = 4.0;
   private static final double GUIDANCE_RANGE = 512.0;
   private static final double BEAM_LEAD = 6.0;
   private static final double TURN_RATE = 0.35;
   private static final double AIM_DISTANCE = 512.0;

   private StugnaRemote() {
   }

   public static void toggle(ServerPlayer player, StugnaControllerEntity controller) {
      if (SESSIONS.containsKey(player.getUUID())) {
         stop(player, null);
      } else {
         int range = FCPConfig.stugnaLinkRange();
         ServerLevel level = player.serverLevel();
         StugnaLauncherEntity launcher = level.getEntitiesOfClass(
               StugnaLauncherEntity.class,
               controller.getBoundingBox().inflate(range),
               l -> l.isAlive() && !l.isWreck() && !l.hasOperator() && l.distanceTo(controller) <= range
            )
            .stream()
            .min(Comparator.comparingDouble(l -> l.distanceToSqr(controller)))
            .orElse(null);
         if (launcher == null) {
            player.displayClientMessage(Component.literal("No free Stugna-P launcher within " + range + " blocks"), true);
         } else {
            if (player.isPassenger()) {
               player.stopRiding();
            }

            launcher.setOperator(player);
            launcher.setAim(player.getYRot(), player.getXRot());
            SESSIONS.put(player.getUUID(), new StugnaRemote.Session(level.dimension(), controller.getId(), launcher.getId()));
            FCPNetwork.FCP_HANDLER.send(FCPNetwork.player(player), new StugnaRemoteStatePacket(launcher.getId()));
            player.displayClientMessage(Component.literal("Linked to Stugna-P - LMB fire, RMB zoom, SHIFT disconnect"), true);
         }
      }
   }

   public static void stop(ServerPlayer player, @Nullable String reason) {
      StugnaRemote.Session session = SESSIONS.remove(player.getUUID());
      if (session != null) {
         ServerLevel level = player.server.getLevel(session.dimension());
         if (level != null && level.getEntity(session.launcherId()) instanceof StugnaLauncherEntity launcher && launcher.isOperator(player)) {
            launcher.setOperator(null);
         }

         FCPNetwork.FCP_HANDLER.send(FCPNetwork.player(player), new StugnaRemoteStatePacket(-1));
         if (reason != null) {
            player.displayClientMessage(Component.literal(reason), true);
         }
      }
   }

   public static boolean isOperating(@Nullable Player player, StugnaLauncherEntity launcher) {
      if (player == null) {
         return false;
      }

      StugnaRemote.Session session = SESSIONS.get(player.getUUID());
      return session != null && session.launcherId() == launcher.getId();
   }

   @Nullable
   public static StugnaLauncherEntity launcherOf(ServerPlayer player) {
      StugnaRemote.Session session = SESSIONS.get(player.getUUID());
      if (session != null && player.level().dimension().equals(session.dimension())) {
         return player.level().getEntity(session.launcherId()) instanceof StugnaLauncherEntity launcher ? launcher : null;
      } else {
         return null;
      }
   }

   public static void fire(ServerPlayer player) {
      StugnaLauncherEntity launcher = launcherOf(player);
      if (launcher != null && !launcher.isWreck() && launcher.isOperator(player)) {
         if (!launcher.canShoot(player)) {
            player.displayClientMessage(Component.literal("No missile loaded"), true);
         } else {
            Vec3 sight = VehicleVecUtils.getCameraPos(launcher, player, 1.0F);
            Vec3 target = sight.add(launcher.getAimVector().scale(512.0));
            launcher.vehicleShoot(player, (UUID)null, target);
         }
      }
   }

   public static void setAim(ServerPlayer player, float yaw, float pitch) {
      StugnaLauncherEntity launcher = launcherOf(player);
      if (launcher != null && launcher.isOperator(player)) {
         launcher.setAim(yaw, pitch);
      }
   }

   @SubscribeEvent
   public static void onServerTick(Post event) {
      if (!SESSIONS.isEmpty()) {
         MinecraftServer server = event.getServer();
         Iterator<Entry<UUID, StugnaRemote.Session>> it = SESSIONS.entrySet().iterator();

         while (it.hasNext()) {
            Entry<UUID, StugnaRemote.Session> entry = it.next();
            StugnaRemote.Session session = entry.getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            ServerLevel level = server.getLevel(session.dimension());
            if (player != null && level != null) {
               String reason = validate(player, level, session);
               if (reason != null) {
                  stop(player, reason);
               } else if (level.getEntity(session.launcherId()) instanceof StugnaLauncherEntity launcher) {
                  steerMissiles(level, launcher, player);
               }
            } else {
               it.remove();
               if (level != null && level.getEntity(session.launcherId()) instanceof StugnaLauncherEntity launcher) {
                  launcher.setOperator(null);
               }
            }
         }
      }
   }

   @Nullable
   private static String validate(ServerPlayer player, ServerLevel level, StugnaRemote.Session session) {
      if (player.isAlive() && player.level() == level) {
         Entity controller = level.getEntity(session.controllerId());
         if (controller instanceof StugnaControllerEntity && controller.isAlive()) {
            if (!(level.getEntity(session.launcherId()) instanceof StugnaLauncherEntity stugna && stugna.isAlive() && !stugna.isWreck())) {
               return "Launcher lost";
            } else if (!player.isPassenger() && !(player.distanceTo(controller) > 4.0)) {
               if (!stugna.isOperator(player)) {
                  stugna.setOperator(player);
               }

               return null;
            } else {
               return "Stugna-P disconnected";
            }
         } else {
            return "Control panel lost";
         }
      } else {
         return "Stugna-P disconnected";
      }
   }

   private static void steerMissiles(ServerLevel level, StugnaLauncherEntity launcher, ServerPlayer operator) {
      UUID launcherId = launcher.getUUID();
      AABB area = launcher.getBoundingBox().inflate(512.0);

      for (WireGuideMissileEntity missile : level.getEntitiesOfClass(
         WireGuideMissileEntity.class,
         area,
         m -> operator.equals(m.getOwner()) && (m.getLauncherVehicleUUID() == null || launcherId.equals(m.getLauncherVehicleUUID()))
      )) {
         if (missile.getLauncherVehicleUUID() == null) {
            missile.setLauncherVehicleUUID(launcherId);
         }

         Vec3 origin = launcher.getShootPosForHud(operator, 1.0F);
         Vec3 beam = launcher.getBarrelVector(1.0F).normalize();
         Vec3 pos = missile.position();
         double along = pos.subtract(origin).dot(beam);
         Vec3 aimPoint = origin.add(beam.scale(Math.max(0.0, along) + 6.0));
         Vec3 velocity = missile.getDeltaMovement();
         double speed = velocity.length();
         if (!(speed < 0.001)) {
            Vec3 desired = aimPoint.subtract(pos).normalize().scale(speed);
            Vec3 steered = velocity.add(desired.subtract(velocity).scale(0.35)).normalize().scale(speed);
            missile.setDeltaMovement(steered);
            double horizontal = Math.sqrt(steered.x * steered.x + steered.z * steered.z);
            missile.setYRot((float)Math.toDegrees(Math.atan2(-steered.x, steered.z)));
            missile.setXRot((float)Math.toDegrees(-Math.atan2(steered.y, horizontal)));
            missile.hurtMarked = true;
         }
      }
   }

   @SubscribeEvent
   public static void onHurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && SESSIONS.containsKey(player.getUUID())) {
         stop(player, "Stugna-P disconnected - you were hit");
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         stop(player, null);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         stop(player, null);
      }
   }

   @SubscribeEvent
   public static void onChangeDimension(PlayerChangedDimensionEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         stop(player, null);
      }
   }

   private record Session(ResourceKey<Level> dimension, int controllerId, int launcherId) {
   }
}
