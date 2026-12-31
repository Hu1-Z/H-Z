package dev.fieldmed;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

final class HealingScene {
   static final int DURATION = 160;
   private static final int INTERVAL = 5;
   private static final int HOLD = 2;
   private static final float HEAD_DOWN = 48.0F;
   private static final AttributeModifier IMMOBILE = new AttributeModifier(FieldMedicine.id("treatment_scene"), -1.0, Operation.ADD_MULTIPLIED_TOTAL);
   private static final String ACTOR_TAG = "fieldmed_healing_actor";
   private static final Map<ServerLevel, Map<UUID, HealingScene.Active>> SCENES = new WeakHashMap<>();

   private HealingScene() {
   }

   static boolean isActor(Entity var0) {
      return var0 instanceof Villager && var0.getTags().contains("fieldmed_healing_actor");
   }

   static void discardOrphan(EntityJoinLevelEvent var0) {
      if (var0.loadedFromDisk() && !var0.getLevel().isClientSide() && isActor(var0.getEntity())) {
         var0.setCanceled(true);
      }
   }

   static void start(ServerPlayer var0) {
      if (FieldMedicine.state(var0).expanded && find(var0) == null && !var0.isSpectator() && var0.isAlive()) {
         HealthState var1 = FieldMedicine.state(var0);
         if (var0.onGround() && !var0.isPassenger() && !var0.getAbilities().flying && (var0.getForcedPose() == null || var1.ownsPronePose)) {
            ServerLevel var2 = var0.serverLevel();
            Vec3 var3 = var0.position();
            float var4 = var0.getYRot();
            Vec3 var5 = Vec3.directionFromRotation(0.0F, var4);
            Vec3 var6 = new Vec3(var5.z, 0.0, -var5.x);
            ArrayList<Villager> var7 = new ArrayList<>(3);

            for (int var8 = -1; var8 <= 1; var8++) {
               Vec3 var9 = var3.subtract(var5.scale(var8 == 0 ? 0.76 : 0.65)).add(var6.scale((double)var8 * 0.66));
               if (!var2.hasChunkAt(BlockPos.containing(var9))) {
                  break;
               }

               Villager var10 = (Villager)EntityType.VILLAGER.create(var2);
               if (var10 == null) {
                  break;
               }

               var10.moveTo(var9.x, var9.y, var9.z, var4, 0.0F);
               var10.setYHeadRot(var4);
               var10.setYBodyRot(var4);
               if (!var2.noCollision(var10, var10.getBoundingBox())) {
                  break;
               }

               var10.setNoAi(true);
               var10.setNoGravity(true);
               var10.setInvulnerable(true);
               var10.setSilent(true);
               var10.addTag("fieldmed_healing_actor");
               var10.setCustomName(Component.literal("fieldmed_healing_actor"));
               if (!var2.addFreshEntity(var10)) {
                  break;
               }

               var7.add(var10);
            }

            if (var7.size() != 3) {
               var7.forEach(Entity::discard);
               blocked(var0);
            } else {
               SCENES.computeIfAbsent(var2, var0x -> new HashMap<>())
                  .put(var0.getUUID(), new HealingScene.Active(var0.tickCount, var3, var0.getForcedPose(), var0.getXRot(), List.copyOf(var7)));
               AttributeInstance var11 = var0.getAttribute(Attributes.MOVEMENT_SPEED);
               if (var11 != null) {
                  var11.addTransientModifier(IMMOBILE);
               }

               var0.setForcedPose(Pose.CROUCHING);
               var0.setPose(Pose.CROUCHING);
               var0.setXRot(48.0F);
               HealthNetwork.healing(var0, 160);
            }
         } else {
            blocked(var0);
         }
      }
   }

   private static HealingScene.Active find(ServerPlayer var0) {
      for (Map var1 : SCENES.values()) {
         HealingScene.Active var3 = (HealingScene.Active)var1.get(var0.getUUID());
         if (var3 != null) {
            return var3;
         }
      }

      return null;
   }

   static void tick(ServerPlayer var0) {
      HealingScene.Active var1 = find(var0);
      if (var1 != null) {
         if (var0.isAlive()
            && !var0.isSpectator()
            && !var0.isPassenger()
            && !var0.getAbilities().flying
            && !(var0.position().distanceToSqr(var1.origin) > 1.0)
            && !var1.actors.stream().anyMatch(var1x -> var1x.isRemoved() || var1x.level() != var0.level())) {
            int var2 = var0.tickCount - var1.started;
            if (var2 >= 160) {
               cancel(var0);
               HealthNetwork.sceneOutcome(var0);
            } else {
               var0.setXRot(48.0F);
               var0.setDeltaMovement(var0.getDeltaMovement().multiply(0.0, 1.0, 0.0));
               var0.setSprinting(false);
               boolean var3 = var2 % 5 < 2;

               for (Villager var4 : var1.actors) {
                  var4.setShiftKeyDown(var3);
                  var4.setPose(var3 ? Pose.CROUCHING : Pose.STANDING);
                  if (var2 % 5 == 0) {
                     sceneParticles(var0, var4);
                  }
               }
            }
         } else {
            cancel(var0);
         }
      }
   }

   private static void sceneParticles(ServerPlayer var0, Villager var1) {
      Vec3 var2 = var1.position().add(0.0, 0.55, 0.0);
      Vec3 var3 = var0.position().add(0.0, 0.25, 0.0);
      RandomSource var4 = var0.getRandom();

      for (int var5 = 0; var5 < 7; var5++) {
         Vec3 var6 = var3.add((var4.nextDouble() - 0.5) * 0.58, var4.nextDouble() * 0.68, (var4.nextDouble() - 0.5) * 0.58).subtract(var2).normalize();
         var0.serverLevel().sendParticles(ParticleTypes.SNOWFLAKE, var2.x, var2.y, var2.z, 0, var6.x, var6.y, var6.z, 0.28 + var4.nextDouble() * 0.12);
      }

      var0.serverLevel().sendParticles(ParticleTypes.SNOWFLAKE, var3.x, var3.y, var3.z, 11, 0.4, 0.16, 0.4, 0.08);
   }

   static void cancel(ServerPlayer var0) {
      HealingScene.Active var1 = find(var0);
      if (var1 != null) {
         for (Map var2 : SCENES.values()) {
            var2.remove(var0.getUUID());
         }

         var1.actors.forEach(Entity::discard);
         if (var0.getForcedPose() == Pose.CROUCHING) {
            var0.setForcedPose(FieldMedicine.state(var0).ownsPronePose ? var1.previousPose : null);
         }

         AttributeInstance var4 = var0.getAttribute(Attributes.MOVEMENT_SPEED);
         if (var4 != null) {
            var4.removeModifier(IMMOBILE.id());
         }

         var0.setXRot(var1.pitch);
         HealthNetwork.healing(var0, 0);
      }
   }

   private static void blocked(ServerPlayer var0) {
      var0.displayClientMessage(Component.translatable("fieldmed.heal.blocked"), true);
   }

   private static record Active(int started, Vec3 origin, Pose previousPose, float pitch, List<Villager> actors) {
   }
}
