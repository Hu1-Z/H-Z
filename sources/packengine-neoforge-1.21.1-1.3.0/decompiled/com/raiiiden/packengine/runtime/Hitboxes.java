package com.raiiiden.packengine.runtime;

import com.mojang.logging.LogUtils;
import com.raiiiden.packengine.event.AnimationEvent;
import com.raiiiden.packengine.event.EventTarget;
import com.raiiiden.packengine.event.HitboxEvent;
import com.raiiiden.packengine.network.HitboxPacket;
import com.raiiiden.packengine.platform.Platform;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Vector3f;
import org.slf4j.Logger;

public final class Hitboxes {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final float SWEEP_STEP_DEGREES = 10.0F;
   private static final int SUBSTEPS = 4;
   private static final Map<UUID, Hitboxes.Swing> SWINGS = new HashMap<>();
   private static final Map<UUID, List<Hitboxes.Active>> ACTIVE = new HashMap<>();
   private static final Set<ResourceLocation> WARNED = new HashSet<>();

   private Hitboxes() {
   }

   public static void beginSwing(Player player, int maxTargets, int durabilityPerHit, float multiplier, float attackStrength) {
      finishAll(player);
      SWINGS.put(player.getUUID(), new Hitboxes.Swing(maxTargets, durabilityPerHit, multiplier, attackStrength));
   }

   public static void start(Player user, HitboxEvent hitbox, ItemStack stack, String clip, int tick) {
      if (user.level() instanceof ServerLevel) {
         Hitboxes.Swing swing = SWINGS.get(user.getUUID());
         if (swing == null) {
            swing = new Hitboxes.Swing(0, 0, 1.0F, 1.0F);
            SWINGS.put(user.getUUID(), swing);
         }

         Hitboxes.Active active = new Hitboxes.Active(hitbox, stack, clip, tick, swing);
         test(user, active);
         if (hitbox.duration() > 1) {
            ACTIVE.computeIfAbsent(user.getUUID(), id -> new ArrayList<>()).add(active);
         } else {
            finish(user, active);
         }
      }
   }

   public static void tick(Player player) {
      List<Hitboxes.Active> list = ACTIVE.get(player.getUUID());
      if (list != null) {
         Iterator<Hitboxes.Active> it = list.iterator();

         while (it.hasNext()) {
            Hitboxes.Active active = it.next();
            if (player.getMainHandItem() == active.stack && player.isAlive()) {
               active.age++;
               test(player, active);
               if (active.age >= active.hitbox.duration() - 1) {
                  it.remove();
                  finish(player, active);
               }
            } else {
               it.remove();
            }
         }

         if (list.isEmpty()) {
            ACTIVE.remove(player.getUUID());
         }
      }
   }

   public static void clear(UUID player) {
      SWINGS.remove(player);
      ACTIVE.remove(player);
   }

   private static void finishAll(Player player) {
      List<Hitboxes.Active> list = ACTIVE.remove(player.getUUID());
      if (list != null) {
         for (Hitboxes.Active active : list) {
            finish(player, active);
         }
      }
   }

   private static void finish(Player user, Hitboxes.Active active) {
      if (active.hit.isEmpty() && user.isAlive()) {
         for (AnimationEvent event : active.hitbox.onMiss()) {
            event.action().execute(user, user, active.stack);
         }
      }
   }

   private static void test(Player user, Hitboxes.Active active) {
      ServerLevel level = (ServerLevel)user.level();
      HitboxEvent hitbox = active.hitbox;
      double radius = hitbox.radius();
      Vec3 eye = user.getEyePosition();
      List<Vec3[]> segments = hitbox.follow() != null ? boneSegments(level, user, active) : lookSegments(level, user, hitbox);
      Map<LivingEntity, Double> found = new HashMap<>();

      for (Vec3[] segment : segments) {
         Vec3 start = segment[0];
         Vec3 end = segment[1];
         AABB search = new AABB(start, end).inflate(radius + 0.5);

         for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, search, e -> canHit(user, hitbox, e))) {
            if (!active.hit.contains(entity.getUUID())) {
               AABB box = entity.getBoundingBox().inflate(radius);
               if (box.contains(start) || box.clip(start, end).isPresent()) {
                  found.merge(entity, entity.distanceToSqr(eye), Math::min);
               }
            }
         }
      }

      int landed = 0;
      if (!found.isEmpty()) {
         List<Entry<LivingEntity, Double>> sorted = new ArrayList<>(found.entrySet());
         sorted.sort(Entry.comparingByValue());

         for (Entry<LivingEntity, Double> entry : sorted) {
            LivingEntity target = entry.getKey();
            if (hitbox.maxTargets() > 0 && active.hit.size() >= hitbox.maxTargets()) {
               break;
            }

            if (!active.swing.full(target.getUUID())) {
               active.hit.add(target.getUUID());
               active.swing.hit.add(target.getUUID());
               if (hit(level, user, active, target)) {
                  landed++;
               }
            }
         }
      }

      if (user instanceof ServerPlayer player) {
         double[] flat = new double[segments.size() * 6];

         for (int i = 0; i < segments.size(); i++) {
            Vec3[] s = segments.get(i);
            flat[i * 6] = s[0].x;
            flat[i * 6 + 1] = s[0].y;
            flat[i * 6 + 2] = s[0].z;
            flat[i * 6 + 3] = s[1].x;
            flat[i * 6 + 4] = s[1].y;
            flat[i * 6 + 5] = s[1].z;
         }

         float[] kick = hitbox.cameraKick();
         Platform.get().sendToPlayer(player, new HitboxPacket(flat, (float)radius, landed, landed > 0 ? kick[0] : 0.0F, landed > 0 ? kick[1] : 0.0F));
      }
   }

   private static boolean canHit(Player user, HitboxEvent hitbox, LivingEntity entity) {
      if (entity == user || !entity.isAlive() || !entity.isPickable() || entity.isSpectator()) {
         return false;
      } else if (user.isAlliedTo(entity) || entity.isPassengerOfSameVehicle(user)) {
         return false;
      } else {
         return entity instanceof Player && !hitbox.hitPlayers() ? false : hitbox.targets().allows(entity);
      }
   }

   private static List<Vec3[]> lookSegments(ServerLevel level, Player user, HitboxEvent hitbox) {
      Vec3 eye = user.getEyePosition();
      float yaw = user.getYRot();
      float pitch = user.getXRot();
      double far = hitbox.offset() + hitbox.length();
      float sweep = hitbox.sweep();
      int steps = sweep <= 0.0F ? 0 : Math.max(1, (int)Math.ceil(sweep / 10.0F));
      List<Vec3[]> segments = new ArrayList<>(steps + 1);

      for (int i = 0; i <= steps; i++) {
         float yawOffset = steps == 0 ? 0.0F : -sweep / 2.0F + sweep * i / steps;
         Vec3 dir = Vec3.directionFromRotation(pitch, yaw + yawOffset);
         Vec3 end = clip(level, user, eye, eye.add(dir.scale(far)));
         if (!(eye.distanceTo(end) <= hitbox.offset())) {
            segments.add(new Vec3[]{eye.add(dir.scale(hitbox.offset())), end});
         }
      }

      return segments;
   }

   private static List<Vec3[]> boneSegments(ServerLevel level, Player user, Hitboxes.Active active) {
      BoneFollow follow = active.hitbox.follow();
      Vec3 eye = user.getEyePosition();
      Vec3 forward = Vec3.directionFromRotation(user.getXRot(), user.getYRot());
      double yawRad = Math.toRadians(user.getYRot());
      Vec3 right = new Vec3(-Math.cos(yawRad), 0.0, -Math.sin(yawRad));
      Vec3 up = right.cross(forward);
      double mirror = user.getMainArm() == HumanoidArm.LEFT ? -1.0 : 1.0;
      List<Vec3[]> segments = new ArrayList<>(4);
      Vector3f grip = new Vector3f();
      Vector3f tip = new Vector3f();

      for (int s = 0; s < 4; s++) {
         double tick = active.startTick + active.age + s / 4.0;
         if (!follow.sample(active.clip, tick, grip, tip)) {
            break;
         }

         Vec3 worldGrip = toWorld(eye, right, up, forward, grip, mirror);
         Vec3 worldTip = toWorld(eye, right, up, forward, tip, mirror);
         Vec3 reach = clip(level, user, eye, worldGrip);
         if (reach.equals(worldGrip)) {
            segments.add(new Vec3[]{worldGrip, clip(level, user, worldGrip, worldTip)});
         }
      }

      return segments;
   }

   private static Vec3 toWorld(Vec3 eye, Vec3 right, Vec3 up, Vec3 forward, Vector3f view, double mirror) {
      return eye.add(right.scale(view.x * mirror)).add(up.scale(view.y)).add(forward.scale(-view.z));
   }

   private static Vec3 clip(ServerLevel level, Player user, Vec3 from, Vec3 to) {
      BlockHitResult wall = level.clip(new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, user));
      return wall.getType() == Type.MISS ? to : wall.getLocation();
   }

   private static boolean hit(ServerLevel level, Player user, Hitboxes.Active active, LivingEntity target) {
      HitboxEvent hitbox = active.hitbox;
      ItemStack weapon = active.stack;
      DamageSource source = damageSource(level, user, hitbox.damageType());
      float damage = hitbox.damage() * active.swing.multiplier;
      float knockback = hitbox.knockback();
      boolean crit = false;
      if (hitbox.vanillaDamage()) {
         float strength = active.swing.attackStrength;
         damage *= 0.2F + strength * strength * 0.8F;
         damage = VanillaMelee.enchantedDamage(level, weapon, target, source, damage);
         crit = strength > 0.9F
            && user.fallDistance > 0.0F
            && !user.onGround()
            && !user.onClimbable()
            && !user.isInWater()
            && !user.hasEffect(MobEffects.BLINDNESS)
            && !user.isPassenger()
            && !user.isSprinting();
         if (crit) {
            damage *= 1.5F;
         }

         knockback = VanillaMelee.enchantedKnockback(level, weapon, target, source, user, knockback);
      }

      boolean landed = damage <= 0.0F || target.hurt(source, damage);
      if (!landed) {
         return false;
      }

      if (knockback > 0.0F) {
         double yaw = Math.toRadians(user.getYRot());
         target.knockback(knockback, Math.sin(yaw), -Math.cos(yaw));
      }

      if (crit) {
         user.crit(target);
         level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, user.getSoundSource(), 1.0F, 1.0F);
      }

      if (hitbox.vanillaDamage()) {
         VanillaMelee.postAttack(level, user, target, source, weapon);
      }

      if (hitbox.particle() != null) {
         spawnParticle(level, hitbox, target);
      }

      if (active.swing.durabilityPerHit > 0 && !user.getAbilities().instabuild && weapon.isDamageableItem()) {
         VanillaMelee.wear(weapon, active.swing.durabilityPerHit, user);
      }

      user.causeFoodExhaustion(0.1F);

      for (AnimationEvent event : hitbox.onHit()) {
         LivingEntity resolved = (LivingEntity)(event.target() == EventTarget.INTERACTED ? target : user);
         if (resolved.isAlive()) {
            event.action().execute(user, resolved, weapon);
         }
      }

      return true;
   }

   private static DamageSource damageSource(ServerLevel level, Player user, ResourceLocation type) {
      if (type == null) {
         return user.damageSources().playerAttack(user);
      }

      Optional<Reference<DamageType>> holder = level.registryAccess()
         .registryOrThrow(Registries.DAMAGE_TYPE)
         .getHolder(ResourceKey.create(Registries.DAMAGE_TYPE, type));
      if (holder.isEmpty()) {
         if (WARNED.add(type)) {
            LOGGER.warn("PackEngine: unknown damage_type {}, using a player attack", type);
         }

         return user.damageSources().playerAttack(user);
      } else {
         return new DamageSource((Holder)holder.get(), user);
      }
   }

   private static void spawnParticle(ServerLevel level, HitboxEvent hitbox, LivingEntity target) {
      ParticleType<?> type = (ParticleType<?>)BuiltInRegistries.PARTICLE_TYPE.get(hitbox.particle());
      if (type instanceof ParticleOptions options) {
         double spread = target.getBbWidth() * 0.25;
         level.sendParticles(
            options, target.getX(), target.getY(0.5), target.getZ(), Math.max(1, hitbox.particleCount()), spread, target.getBbHeight() * 0.2, spread, 0.1
         );
      } else {
         if (WARNED.add(hitbox.particle())) {
            LOGGER.warn("PackEngine: particle {} needs extra settings and can't be used by a hitbox", hitbox.particle());
         }
      }
   }

   private static final class Active {
      final HitboxEvent hitbox;
      final ItemStack stack;
      final String clip;
      final int startTick;
      final Hitboxes.Swing swing;
      final Set<UUID> hit = new HashSet<>();
      int age;

      Active(HitboxEvent hitbox, ItemStack stack, String clip, int startTick, Hitboxes.Swing swing) {
         this.hitbox = hitbox;
         this.stack = stack;
         this.clip = clip;
         this.startTick = startTick;
         this.swing = swing;
      }
   }

   private static final class Swing {
      final int maxTargets;
      final int durabilityPerHit;
      final float multiplier;
      final float attackStrength;
      final Set<UUID> hit = new HashSet<>();

      Swing(int maxTargets, int durabilityPerHit, float multiplier, float attackStrength) {
         this.maxTargets = maxTargets;
         this.durabilityPerHit = durabilityPerHit;
         this.multiplier = multiplier;
         this.attackStrength = attackStrength;
      }

      boolean full(UUID target) {
         return this.maxTargets > 0 && this.hit.size() >= this.maxTargets && !this.hit.contains(target);
      }
   }
}
