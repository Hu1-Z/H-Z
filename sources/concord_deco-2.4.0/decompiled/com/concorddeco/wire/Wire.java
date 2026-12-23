package com.concorddeco.wire;

import com.concorddeco.block.WirePostBlock;
import com.concorddeco.block.entity.WirePostBlockEntity;
import com.concorddeco.init.ModEffects;
import com.concorddeco.platform.Ids;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class Wire {
   public static final int PATTERNS = 5;
   public static final double MAX_LENGTH = 5.0;
   public static final int MAX_LINKS = 16;
   public static final int HAND_CUT_TICKS = 160;
   public static final int CUTTER_CUT_TICKS = 20;
   public static final int HAND_HURT_EVERY = 20;
   public static final float PRICK = 2.0F;
   public static final float STRAND_DAMAGE = 2.0F;
   public static final float BLEED = 1.0F;
   public static final double REACH = 0.12;
   public static final Vec3 SLOWDOWN = new Vec3(0.45, 0.6, 0.45);
   public static final double FENCE_HEIGHT = 1.5;
   private static final double FENCE_HALF_WIDTH = 0.1;
   public static final int ENTANGLE_TICKS = 60;
   public static final double HOLD = 0.45;
   public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Ids.of("concord_deco", "barbed_wire"));
   public static final int SPOTS = 3;
   public static final float MAX_TIE = 5.0F;

   private Wire() {
   }

   public static DamageSource damage(Level level) {
      return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DAMAGE));
   }

   public static Vec3 anchor(BlockGetter level, BlockPos pos, float tie) {
      BlockState state = level.getBlockState(pos);
      Vec3 axis = state.getBlock() instanceof WirePostBlock post ? post.axis(state, tie) : new Vec3(0.5, height(tie), 0.5);
      return axis.add(pos.getX(), pos.getY(), pos.getZ());
   }

   public static float tieHeight(double y) {
      return (float)Mth.clamp(Math.round(y * 16.0), 1L, 15L) / 16.0F;
   }

   public static float tie(float height, int spot) {
      return Mth.clamp(height, 0.0F, 1.0F) + 2.0F * Mth.clamp(spot, 0, 2);
   }

   public static float height(float tie) {
      return tie - 2.0F * spot(tie);
   }

   public static int spot(float tie) {
      return Mth.clamp(Mth.floor(tie / 2.0F), 0, 2);
   }

   public static double sag(double length) {
      return 0.03 * length;
   }

   public static Vec3 point(Vec3 a, Vec3 b, double t) {
      double drop = sag(a.distanceTo(b)) * 4.0 * t * (1.0 - t);
      return new Vec3(Mth.lerp(t, a.x, b.x), Mth.lerp(t, a.y, b.y) - drop, Mth.lerp(t, a.z, b.z));
   }

   public static int segments(Vec3 a, Vec3 b) {
      return Math.max(2, Mth.ceil(a.distanceTo(b) * 3.0));
   }

   public static List<Vec3> curve(Vec3 a, Vec3 b) {
      int segments = segments(a, b);
      List<Vec3> points = new ArrayList<>(segments + 1);

      for (int i = 0; i <= segments; i++) {
         points.add(point(a, b, (double)i / segments));
      }

      return points;
   }

   public static boolean touches(AABB box, Vec3 a, Vec3 b) {
      AABB caught = box.inflate(0.12);
      List<Vec3> curve = curve(a, b);

      for (int i = 1; i < curve.size(); i++) {
         if (caught.contains(curve.get(i - 1)) || caught.clip(curve.get(i - 1), curve.get(i)).isPresent()) {
            return true;
         }
      }

      return false;
   }

   public static Vec3 nearest(Vec3 point, Vec3 a, Vec3 b) {
      List<Vec3> curve = curve(a, b);
      Vec3 best = curve.get(0);

      for (int i = 1; i < curve.size(); i++) {
         Vec3 candidate = nearestOnSegment(point, curve.get(i - 1), curve.get(i));
         if (candidate.distanceToSqr(point) < best.distanceToSqr(point)) {
            best = candidate;
         }
      }

      return best;
   }

   private static Vec3 nearestOnSegment(Vec3 point, Vec3 a, Vec3 b) {
      Vec3 ab = b.subtract(a);
      double length = ab.lengthSqr();
      double t = length < 1.0E-9 ? 0.0 : Mth.clamp(point.subtract(a).dot(ab) / length, 0.0, 1.0);
      return a.add(ab.scale(t));
   }

   public static double clip(Vec3 from, Vec3 to, Vec3 a, Vec3 b, double radius) {
      List<Vec3> curve = curve(a, b);
      double best = -1.0;

      for (int i = 1; i < curve.size(); i++) {
         double t = clipSegment(from, to, curve.get(i - 1), curve.get(i), radius);
         if (t >= 0.0 && (best < 0.0 || t < best)) {
            best = t;
         }
      }

      return best;
   }

   private static double clipSegment(Vec3 p0, Vec3 p1, Vec3 q0, Vec3 q1, double radius) {
      Vec3 d1 = p1.subtract(p0);
      Vec3 d2 = q1.subtract(q0);
      Vec3 r = p0.subtract(q0);
      double a = d1.dot(d1);
      double e = d2.dot(d2);
      double f = d2.dot(r);
      double s;
      double t;
      if (e < 1.0E-9) {
         s = Mth.clamp(-d1.dot(r) / a, 0.0, 1.0);
         t = 0.0;
      } else {
         double c = d1.dot(r);
         double b = d1.dot(d2);
         double denominator = a * e - b * b;
         s = denominator > 1.0E-9 ? Mth.clamp((b * f - c * e) / denominator, 0.0, 1.0) : 0.0;
         t = (b * s + f) / e;
         if (t < 0.0) {
            t = 0.0;
            s = Mth.clamp(-c / a, 0.0, 1.0);
         } else if (t > 1.0) {
            t = 1.0;
            s = Mth.clamp((b - c) / a, 0.0, 1.0);
         }
      }

      Vec3 onRay = p0.add(d1.scale(s));
      Vec3 onWire = q0.add(d2.scale(t));
      return onRay.distanceToSqr(onWire) <= radius * radius ? s : -1.0;
   }

   public static List<VoxelShape> withStrands(Level level, Entity entity, AABB area, List<VoxelShape> shapes) {
      if (!catches(entity)) {
         return shapes;
      }

      List<VoxelShape> result = null;

      for (WirePostBlockEntity post : WireIndex.near(level, area)) {
         for (WireLink link : post.ownedLinks()) {
            Vec3 a = anchor(level, post.getBlockPos(), link.here());
            Vec3 b = anchor(level, link.other(), link.there());
            if (new AABB(a, b).inflate(0.1).expandTowards(0.0, 1.5, 0.0).intersects(area)) {
               int pieces = Math.max(2, Mth.ceil(a.distanceTo(b) * 6.0));
               Vec3 previous = a;

               for (int i = 1; i <= pieces; i++) {
                  Vec3 next = point(a, b, (double)i / pieces);
                  AABB piece = new AABB(
                     Math.min(previous.x, next.x) - 0.1,
                     Math.min(previous.y, next.y) - 0.05,
                     Math.min(previous.z, next.z) - 0.1,
                     Math.max(previous.x, next.x) + 0.1,
                     Math.max(previous.y, next.y) + 1.5,
                     Math.max(previous.z, next.z) + 0.1
                  );
                  if (piece.intersects(area)) {
                     if (result == null) {
                        result = new ArrayList<>(shapes);
                     }

                     result.add(Shapes.create(piece));
                  }

                  previous = next;
               }
            }
         }
      }

      return result == null ? shapes : result;
   }

   public static boolean catches(Entity entity) {
      return entity instanceof LivingEntity && entity.isAlive()
         ? !(entity instanceof Player player && (player.isCreative() || player.isSpectator() || player.getAbilities().flying))
         : false;
   }

   public static void entangle(Entity entity, BlockState state, Vec3 slowdown, float damage) {
      if (catches(entity)) {
         entity.makeStuckInBlock(state, slowdown);
         if (!entity.level().isClientSide) {
            entangle((LivingEntity)entity);
            if (damage > 0.0F) {
               entity.hurt(damage(entity.level()), damage);
            }
         }
      }
   }

   public static void entangle(LivingEntity entity) {
      MobEffectInstance current = entity.getEffect(ModEffects.ENTANGLED.holder());
      if (current == null || current.getDuration() < 55) {
         entity.addEffect(new MobEffectInstance(ModEffects.ENTANGLED.holder(), 60, 0, false, false, true));
      }
   }

   public static void prickHands(Player player, int ticks) {
      if (!player.level().isClientSide && !player.isCreative() && ticks % 20 == 0) {
         player.hurt(damage(player.level()), 2.0F);
      }
   }

   @Nullable
   public static WirePostBlockEntity post(Level level, BlockPos pos) {
      return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof WirePostBlockEntity post ? post : null;
   }

   @Nullable
   public static String problem(Level level, BlockPos from, float fromTie, BlockPos to, float toTie) {
      WirePostBlockEntity first = post(level, from);
      WirePostBlockEntity second = post(level, to);
      if (first == null || second == null) {
         return "no_post";
      } else if (from.equals(to)) {
         return "same_post";
      } else if (anchor(level, from, fromTie).distanceTo(anchor(level, to, toTie)) > 5.000001) {
         return "too_far";
      } else {
         return first.links().size() < 16 && second.links().size() < 16 ? null : "full";
      }
   }

   public static void connect(Level level, BlockPos from, float fromTie, BlockPos to, float toTie, int pattern) {
      WirePostBlockEntity first = post(level, from);
      WirePostBlockEntity second = post(level, to);
      if (first != null && second != null) {
         WireLink link = new WireLink(to, fromTie, toTie, pattern, level.random.nextInt());
         first.addLink(link);
         second.addLink(link.mirrored(from));
         level.playSound(null, to, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.0F, 1.2F);
      }
   }

   public static void cut(Level level, BlockPos post, WireLink link) {
      WirePostBlockEntity here = post(level, post);
      WirePostBlockEntity there = post(level, link.other());
      if (here != null) {
         here.removeLink(link.id());
      }

      if (there != null) {
         there.removeLink(link.id());
      }
   }
}
