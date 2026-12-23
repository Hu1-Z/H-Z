package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.item.FsbShieldItem;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "fracturepoint")
public final class ShieldGuard {
   public static final float PIXEL = 0.045F;
   public static final float AHEAD = 0.5F;
   public static final float ASIDE = 0.12F;
   public static final float FOOT = 0.42F;
   public static final float PLATE_BOTTOM = 4.0F;
   public static final float PLATE_TOP = 35.0F;
   public static final float PLATE_HALF = 6.5F;
   public static final float LAMP_Y = 26.0F;
   public static final float LAMP_OUT = 3.1F;
   public static final float CROUCH_DROP = 0.125F;
   public static final float BRACED_ASIDE = 0.03F;
   public static final float BRACED_KNOCKBACK = 0.25F;
   private static final Map<LivingEntity, Integer> LAST = new WeakHashMap<>();

   public static float aside(LivingEntity holder) {
      return FsbShieldItem.side(holder) * (FsbShieldItem.braced(holder) ? 0.03F : 0.12F);
   }

   private ShieldGuard() {
   }

   public static Vec3 forward(LivingEntity holder) {
      return Vec3.directionFromRotation(0.0F, holder.getYHeadRot());
   }

   public static Vec3 left(Vec3 forward) {
      return new Vec3(forward.z, 0.0, -forward.x);
   }

   public static float base(LivingEntity holder) {
      return 0.23999998F - (holder.isCrouching() ? 0.125F : 0.0F);
   }

   @Nullable
   public static float[] strike(LivingEntity holder, Vec3 from, Vec3 velocity) {
      if (velocity.lengthSqr() < 1.0E-6) {
         return null;
      }

      Vec3 dir = velocity.normalize();
      Vec3 forward = forward(holder);
      double along = dir.dot(forward);
      if (along > -0.05) {
         return null;
      }

      Vec3 face = holder.position().add(forward.scale(0.5));
      Vec3 at = from.add(dir.scale(face.subtract(from).dot(forward) / along)).subtract(holder.position());
      float up = (float)((at.y - base(holder)) / 0.045F);
      float across = (float)((at.dot(left(forward)) - aside(holder)) / 0.045F);
      return !(up < 4.0F) && !(up > 35.0F) && !(Math.abs(across) > 6.5F) ? new float[]{up, across} : null;
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onAttack(LivingIncomingDamageEvent event) {
      LivingEntity holder = event.getEntity();
      if (!holder.level().isClientSide()) {
         ItemStack shield = FsbShieldItem.carried(holder);
         if (!shield.isEmpty()) {
            if (!BulletHoles.isBullet(event.getSource())) {
               if (FsbShieldItem.braced(holder) && fromAhead(holder, event.getSource())) {
                  event.setCanceled(true);
                  holder.level()
                     .playSound(
                        null,
                        holder.getX(),
                        holder.getEyeY(),
                        holder.getZ(),
                        SoundEvents.SHIELD_BLOCK,
                        SoundSource.PLAYERS,
                        0.8F,
                        0.8F + holder.getRandom().nextFloat() * 0.2F
                     );
                  shield.hurtAndBreak(Math.max(1, (int)(event.getAmount() / 4.0F)), holder, EquipmentSlot.OFFHAND);
               }
            } else {
               Entity bullet = event.getSource().getDirectEntity();
               float[] hit = strike(holder, bullet.position(), bullet.getDeltaMovement());
               if (hit != null) {
                  event.setCanceled(true);
                  Integer last = LAST.put(holder, bullet.getId());
                  if (last == null || last != bullet.getId()) {
                     BulletHoles.shieldHit(holder, shield, bullet.position(), bullet.getDeltaMovement());
                     Vec3 forward = forward(holder);
                     Vec3 at = holder.position().add(forward.scale(0.55)).add(left(forward).scale(aside(holder)));
                     double y = holder.getY() + base(holder) + hit[0] * 0.045F;
                     holder.level()
                        .playSound(null, at.x, y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.9F, 0.75F + holder.getRandom().nextFloat() * 0.2F);
                     if (holder.level() instanceof ServerLevel level) {
                        level.sendParticles(ParticleTypes.CRIT, at.x, y, at.z, 6, 0.05, 0.05, 0.05, 0.25);
                     }

                     shield.hurtAndBreak(1, holder, EquipmentSlot.OFFHAND);
                  }
               }
            }
         }
      }
   }

   private static boolean fromAhead(LivingEntity holder, DamageSource source) {
      if (source.is(DamageTypeTags.BYPASSES_SHIELD)) {
         return false;
      }

      Vec3 from = source.getSourcePosition();
      if (from == null) {
         return false;
      }

      Vec3 to = new Vec3(from.x - holder.getX(), 0.0, from.z - holder.getZ());
      return to.lengthSqr() > 1.0E-4 && to.normalize().dot(forward(holder)) > 0.35;
   }

   @SubscribeEvent
   public static void onKnockBack(LivingKnockBackEvent event) {
      if (FsbShieldItem.braced(event.getEntity())) {
         event.setStrength(event.getStrength() * 0.25F);
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      Player player = event.getEntity();
      if (!FsbShieldItem.carried(player).isEmpty()) {
         player.yBodyRot = player.getYHeadRot();
      }
   }
}
