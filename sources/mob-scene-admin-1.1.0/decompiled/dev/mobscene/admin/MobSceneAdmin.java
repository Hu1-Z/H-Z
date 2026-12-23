package dev.mobscene.admin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("mobsceneadmin")
public final class MobSceneAdmin {
   public static final String MOD_ID = "mobsceneadmin";
   public static final int PULSE_INTERVAL = 5;
   public static final int PULSE_HOLD = 2;
   public static final int PULSE_DURATION = 160;
   private static final int APPROACH_TIMEOUT = 100;
   public static final int MAX_SCENE_TICKS = 260;
   public static final float HEAD_DOWN = 48.0F;
   private static final int OP_LEVEL = 2;
   private static final double APPROACH_OFFSET = 0.625;
   private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "mobsceneadmin");
   private static final ResourceLocation SCENE_START_ID = ResourceLocation.fromNamespaceAndPath("mobsceneadmin", "scene_start");
   private static final Supplier<SoundEvent> SCENE_START = SOUNDS.register(SCENE_START_ID.getPath(), () -> SoundEvent.createVariableRangeEvent(SCENE_START_ID));
   private static final ResourceLocation FREEZE_ID = ResourceLocation.fromNamespaceAndPath("mobsceneadmin", "freeze");
   private static final AttributeModifier FREEZE = new AttributeModifier(FREEZE_ID, -1.0, Operation.ADD_MULTIPLIED_TOTAL);
   private final Map<UUID, MobSceneAdmin.Scene> actors = new HashMap<>();
   private final Map<UUID, MobSceneAdmin.Scene> targets = new HashMap<>();
   private static MobSceneAdmin instance;

   public MobSceneAdmin(IEventBus var1) {
      instance = this;
      SOUNDS.register(var1);
      var1.addListener(ScenePackets::register);
      NeoForge.EVENT_BUS.addListener(this::tick);
      NeoForge.EVENT_BUS.addListener(this::logout);
      NeoForge.EVENT_BUS.addListener(this::track);
      NeoForge.EVENT_BUS.addListener(this::shutdown);
      NeoForge.EVENT_BUS.addListener(MobSceneAdmin::login);
   }

   static void request(ServerPlayer var0, CompoundTag var1) {
      if (!var0.hasPermissions(2)) {
         var0.displayClientMessage(tr("status.op"), true);
      } else {
         switch (var1.getString("action")) {
            case "open":
               toolState(var0, true);
               break;
            case "set":
               ItemStack var4 = var0.getMainHandItem();
               if (var4.isEmpty()) {
                  var0.displayClientMessage(tr("status.hand_empty"), true);
                  return;
               }

               instance.finishFor(var0, false);
               SceneToolData.get(var0.server).select(BuiltInRegistries.ITEM.getKey(var4.getItem()));
               syncTools(var0);
               break;
            case "clear":
               SceneToolData.get(var0.server).select(null);
               instance.finishFor(var0, false);
               syncTools(var0);
               break;
            case "use":
               instance.use(var0, var1);
               break;
            case "cancel":
               instance.cancel(var0, var1);
         }
      }
   }

   private static void login(PlayerLoggedInEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1 && var1.hasPermissions(2)) {
         toolState(var1, false);
      }
   }

   private static void syncTools(ServerPlayer var0) {
      for (ServerPlayer var2 : var0.server.getPlayerList().getPlayers()) {
         if (var2.hasPermissions(2)) {
            toolState(var2, var2 == var0);
         }
      }
   }

   private static void toolState(ServerPlayer var0, boolean var1) {
      CompoundTag var2 = message(var1 ? "panel" : "tool");
      ResourceLocation var3 = SceneToolData.get(var0.server).item;
      if (var3 != null) {
         var2.putString("item", var3.toString());
      }

      send(var0, var2);
   }

   private boolean holdsTool(ServerPlayer var1) {
      ItemStack var2 = var1.getMainHandItem();
      return !var2.isEmpty() && BuiltInRegistries.ITEM.getKey(var2.getItem()).equals(SceneToolData.get(var1.server).item);
   }

   private void use(ServerPlayer var1, CompoundTag var2) {
      if (this.holdsTool(var1) && var1.isAlive() && !var1.isSpectator() && !var1.isPassenger() && !var1.getAbilities().flying && var2.hasUUID("mob")) {
         if (this.actors.containsKey(var1.getUUID())) {
            this.finishFor(var1, true);
         } else if (!(
            var1.serverLevel().getEntity(var2.getUUID("mob")) instanceof Mob var3
               && var3.isAlive()
               && !var3.isPassenger()
               && !var3.isVehicle()
               && var1.canInteractWithEntity(var3, 0.0)
               && var1.hasLineOfSight(var3)
               && !(Math.abs(var1.getY() - var3.getY()) > 1.0)
         )) {
            var1.displayClientMessage(tr("status.near"), true);
         } else if (this.targets.containsKey(var3.getUUID())) {
            var1.displayClientMessage(tr("status.busy"), true);
         } else {
            MobSceneAdmin.Scene var6 = new MobSceneAdmin.Scene(var1, var3);
            this.actors.put(var1.getUUID(), var6);
            this.targets.put(var3.getUUID(), var6);
            freeze(var3, true);
            pose(var6);
            PacketDistributor.sendToPlayersTrackingEntity(var3, new ScenePackets.Reply(poseTag(var6, "pose")), new CustomPacketPayload[0]);
            CompoundTag var5 = poseTag(var6, "start");
            var5.putDouble("distance", var6.stopDistance);
            send(var1, var5);
            var6.level.playSound(null, var3.getX(), var3.getY(), var3.getZ(), SCENE_START.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            var1.displayClientMessage(tr("status.started"), true);
         }
      }
   }

   private void cancel(ServerPlayer var1, CompoundTag var2) {
      MobSceneAdmin.Scene var3 = this.actors.get(var1.getUUID());
      if (var3 != null && var2.hasUUID("token") && var3.token.equals(var2.getUUID("token"))) {
         this.finishFor(var1, true);
      }
   }

   private static CompoundTag poseTag(MobSceneAdmin.Scene var0, String var1) {
      CompoundTag var2 = message(var1);
      var2.putUUID("token", var0.token);
      var2.putUUID("mob", var0.mob.getUUID());
      var2.putInt("entityId", var0.mob.getId());
      var2.putFloat("yaw", var0.yaw);
      return var2;
   }

   private static void freeze(Mob var0, boolean var1) {
      AttributeInstance var2 = var0.getAttribute(Attributes.MOVEMENT_SPEED);
      AttributeInstance var3 = var0.getAttribute(Attributes.FLYING_SPEED);
      if (var2 != null) {
         var2.removeModifier(FREEZE_ID);
         if (var1) {
            var2.addTransientModifier(FREEZE);
         }
      }

      if (var3 != null) {
         var3.removeModifier(FREEZE_ID);
         if (var1) {
            var3.addTransientModifier(FREEZE);
         }
      }
   }

   private static void pose(MobSceneAdmin.Scene var0) {
      Mob var1 = var0.mob;
      var1.getNavigation().stop();
      var1.setShiftKeyDown(true);
      var1.setYRot(var0.yaw);
      var1.setYBodyRot(var0.yaw);
      var1.setYHeadRot(var0.yaw);
      var1.setXRot(48.0F);
      var1.setDeltaMovement(var1.getDeltaMovement().multiply(0.0, 1.0, 0.0));
   }

   private void tick(Post var1) {
      int var2 = var1.getServer().getTickCount();

      for (MobSceneAdmin.Scene var4 : new ArrayList<>(this.actors.values())) {
         ServerPlayer var5 = var4.player;
         Mob var6 = var4.mob;
         if (var5.isAlive()
            && !var5.isPassenger()
            && !var5.getAbilities().flying
            && var5.hasPermissions(2)
            && this.holdsTool(var5)
            && var6.isAlive()
            && !var6.isRemoved()
            && var5.serverLevel() == var4.level
            && var6.level() == var4.level
            && !(var5.distanceToSqr(var6) > 64.0)
            && !(Math.abs(var5.getY() - var6.getY()) > 1.2)) {
            pose(var4);
            double var7 = var5.position().subtract(var6.position()).multiply(1.0, 0.0, 1.0).length();
            if (var4.pulseStarted < 0) {
               if (var7 <= var4.stopDistance + 0.08 && var5.onGround() && !var5.isShiftKeyDown()) {
                  var4.pulseStarted = var2;
                  send(var5, poseTag(var4, "pulse"));
               } else if (var2 - var4.started >= 100) {
                  this.finishFor(var5, false);
                  var5.displayClientMessage(tr("status.blocked"), true);
               }
            } else if (var2 - var4.pulseStarted >= 160 || var7 > var4.stopDistance + 1.5) {
               this.finishFor(var5, false);
               continue;
            }

            if (var4.pulseStarted >= 0 && (var2 - var4.pulseStarted) % 5 == 0) {
               emitParticles(var4);
            }
         } else {
            this.finishFor(var5, false);
         }
      }
   }

   private static void emitParticles(MobSceneAdmin.Scene var0) {
      Vec3 var1 = Vec3.directionFromRotation(0.0F, var0.yaw);
      Vec3 var2 = new Vec3(var1.z, 0.0, -var1.x);
      Vec3 var3 = var0.player.position().add(0.0, var0.player.getBbHeight() * 0.62, 0.0).add(var1.scale(var0.player.getBbWidth() * 0.4));
      Vec3 var4 = var0.mob.position();
      RandomSource var5 = var0.level.getRandom();

      for (int var6 = 0; var6 < 4; var6++) {
         double var7 = (var5.nextDouble() - 0.5) * Math.max(0.35, var0.mob.getBbWidth());
         Vec3 var9 = var4.add(var2.scale(var7));
         if (var6 < 2) {
            var9 = var9.add(0.0, var0.mob.getBbHeight() * (0.32 + var5.nextDouble() * 0.25), 0.0);
         } else {
            var9 = var9.subtract(var1.scale(var0.mob.getBbWidth() * 0.35)).add(0.0, 0.03, 0.0);
         }

         Vec3 var10 = var9.subtract(var3).normalize();
         var0.level.sendParticles(ParticleTypes.SNOWFLAKE, var3.x, var3.y, var3.z, 0, var10.x, var10.y, var10.z, 0.23 + var5.nextDouble() * 0.1);
      }
   }

   private void track(StartTracking var1) {
      MobSceneAdmin.Scene var2 = this.targets.get(var1.getTarget().getUUID());
      if (var2 != null && var1.getEntity() instanceof ServerPlayer var3) {
         send(var3, poseTag(var2, "pose"));
      }
   }

   private void logout(PlayerLoggedOutEvent var1) {
      if (var1.getEntity() instanceof ServerPlayer var2) {
         this.finishFor(var2, false);
      }
   }

   private void shutdown(ServerStoppingEvent var1) {
      for (MobSceneAdmin.Scene var3 : new ArrayList<>(this.actors.values())) {
         this.finishFor(var3.player, false);
      }
   }

   private void finishFor(ServerPlayer var1, boolean var2) {
      MobSceneAdmin.Scene var3 = this.actors.remove(var1.getUUID());
      if (var3 != null) {
         this.targets.remove(var3.mob.getUUID());
         freeze(var3.mob, false);
         var3.mob.setShiftKeyDown(var3.wasSneaking);
         var3.mob.setXRot(0.0F);
         if (!var3.mob.isRemoved()) {
            PacketDistributor.sendToPlayersTrackingEntity(var3.mob, new ScenePackets.Reply(poseTag(var3, "unpose")), new CustomPacketPayload[0]);
         }

         if (var1.connection != null && var1.connection.isAcceptingMessages()) {
            send(var1, poseTag(var3, "end"));
            if (var2) {
               var1.displayClientMessage(tr("status.stopped"), true);
            }
         }
      }
   }

   private static CompoundTag message(String var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putString("type", var0);
      return var1;
   }

   private static void send(ServerPlayer var0, CompoundTag var1) {
      PacketDistributor.sendToPlayer(var0, new ScenePackets.Reply(var1), new CustomPacketPayload[0]);
   }

   private static Component tr(String var0) {
      return Component.translatable("mobsceneadmin." + var0);
   }

   private static final class Scene {
      final UUID token = UUID.randomUUID();
      final ServerPlayer player;
      final Mob mob;
      final ServerLevel level;
      final double stopDistance;
      final float yaw;
      final boolean wasSneaking;
      final int started;
      int pulseStarted = -1;

      Scene(ServerPlayer var1, Mob var2) {
         this.player = var1;
         this.mob = var2;
         this.level = var1.serverLevel();
         this.started = var1.server.getTickCount();
         Vec3 var3 = var2.position().subtract(var1.position()).multiply(1.0, 0.0, 1.0);
         double var4 = (var1.getBbWidth() + var2.getBbWidth()) / 2.0;
         double var6 = Math.max(1.05, var4 + 0.4);
         double var8 = Math.max(Math.abs(var3.x), Math.abs(var3.z));
         double var10 = var8 > 0.001 ? var4 * var3.length() / var8 : var4;
         this.stopDistance = Math.max(var6 - 0.625, var10 + 0.04);
         this.yaw = Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(var3.z, var3.x)) - 90.0F);
         this.wasSneaking = var2.isShiftKeyDown();
      }
   }
}
