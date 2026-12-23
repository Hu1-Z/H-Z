package com.concorddeco.wire;

import com.concorddeco.init.ModEffects;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent.Post;

@EventBusSubscriber(modid = "concord_deco")
public final class Snag {
   public static final double SLACK = 0.2;
   public static final int ESCAPE_TICKS = 80;
   private static final double LOST = 2.0;
   private static final Map<LivingEntity, Snag.Hold> SERVER = new WeakHashMap<>();
   private static final Map<LivingEntity, Snag.Hold> CLIENT = new WeakHashMap<>();

   private Snag() {
   }

   private static Map<LivingEntity, Snag.Hold> holds(LivingEntity entity) {
      return entity.level().isClientSide ? CLIENT : SERVER;
   }

   private static boolean heldHere(LivingEntity entity) {
      return entity.level().isClientSide ? entity.isControlledByLocalInstance() : !(entity instanceof Player);
   }

   public static float progress(LivingEntity entity) {
      Snag.Hold hold = holds(entity).get(entity);
      return hold != null && !hold.free ? Math.min(1.0F, hold.pulled / 80.0F) : -1.0F;
   }

   @SubscribeEvent
   public static void onLivingTick(Post event) {
      if (event.getEntity() instanceof LivingEntity entity) {
         if (heldHere(entity)) {
            Map<LivingEntity, Snag.Hold> holds = holds(entity);
            Snag.Hold hold = holds.get(entity);
            if (entity.hasEffect(ModEffects.ENTANGLED.holder()) && Wire.catches(entity)) {
               Vec3 position = entity.position();
               if (hold == null) {
                  holds.put(entity, new Snag.Hold(position));
               } else if (!hold.free) {
                  if (!entity.isPassenger() && !(position.distanceTo(hold.anchor) > 2.0)) {
                     double dx = position.x - hold.anchor.x;
                     double dz = position.z - hold.anchor.z;
                     double distance = Math.sqrt(dx * dx + dz * dz);
                     double before = Math.sqrt(Math.pow(hold.last.x - hold.anchor.x, 2.0) + Math.pow(hold.last.z - hold.anchor.z, 2.0));
                     boolean pulling = distance > before + 1.0E-4;
                     if (distance > 0.2) {
                        double back = 0.2 / distance;
                        entity.setPos(hold.anchor.x + dx * back, position.y, hold.anchor.z + dz * back);
                        Vec3 motion = entity.getDeltaMovement();
                        entity.setDeltaMovement(0.0, motion.y, 0.0);
                        pulling = true;
                     }

                     hold.last = entity.position();
                     if (pulling) {
                        hold.pulled++;
                        if (hold.pulled >= 80) {
                           hold.free = true;
                           entity.playSound(SoundEvents.CHAIN_BREAK, 0.8F, 1.3F);
                        } else if (hold.pulled % 10 == 0) {
                           entity.playSound(SoundEvents.CHAIN_STEP, 0.6F, 0.8F + entity.getRandom().nextFloat() * 0.4F);
                        }
                     }
                  } else {
                     hold.free = true;
                  }
               }
            } else {
               if (hold != null) {
                  holds.remove(entity);
               }
            }
         }
      }
   }

   private static final class Hold {
      final Vec3 anchor;
      Vec3 last;
      int pulled;
      boolean free;

      Hold(Vec3 anchor) {
         this.anchor = anchor;
         this.last = anchor;
      }
   }
}
