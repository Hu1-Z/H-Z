package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class BloodCleaning {
   public static final double SPRAY_RANGE = 4.5;
   private static final double SPRAY_COS = Math.cos(Math.toRadians(22.0));

   private BloodCleaning() {
   }

   public static boolean isSprayBottle(ItemStack s) {
      PotionContents pc = (PotionContents)s.get(DataComponents.POTION_CONTENTS);
      return s.is(Items.POTION) && pc != null && pc.is(Potions.WATER);
   }

   public static boolean isSponge(ItemStack s) {
      return s.is(Items.WET_SPONGE);
   }

   public static boolean use(Player player, ItemStack stack, BlockHitResult blockHit) {
      if (!player.isShiftKeyDown()) {
         return false;
      } else {
         boolean spray = isSprayBottle(stack);
         boolean sponge = isSponge(stack);
         if (!spray && !sponge) {
            return false;
         } else if (!(player.level() instanceof ServerLevel level)) {
            return true;
         } else {
            Vec3 var15 = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            if (spray) {
               AABB box = player.getBoundingBox().inflate(4.5);

               for (Entity e : level.getEntities(player, box)) {
                  if (e instanceof LivingEntity le) {
                     Vec3 to = le.getBoundingBox().getCenter().subtract(var15);
                     double d = to.length();
                     if (!(d > 4.5) && !(d < 0.001) && !(to.scale(1.0 / d).dot(look) < SPRAY_COS)) {
                        BloodHitHandler.washAll(le);
                     }
                  }
               }

               if (look.y < -0.85) {
                  BloodHitHandler.washAll(player);
                  if (player instanceof ServerPlayer sp) {
                     BloodHitHandler.cleanWeapon(sp);
                  }
               }

               BloodNetworking.sendNear(level, var15, new CleanPacket(var15.x, var15.y, var15.z, (float)look.x, (float)look.y, (float)look.z, (byte)0));
               useUpWater(player, stack);
            } else if (blockHit != null) {
               Vec3 p = blockHit.getLocation();
               Vec3i n = blockHit.getDirection().getNormal();
               BloodNetworking.sendNear(level, p, new CleanPacket(p.x, p.y, p.z, n.getX(), n.getY(), n.getZ(), (byte)1));
            } else {
               BloodHitHandler.washAll(player);
               if (player instanceof ServerPlayer sp) {
                  BloodHitHandler.cleanWeapon(sp);
               }
            }

            player.swing(InteractionHand.MAIN_HAND, true);
            return true;
         }
      }
   }

   private static void useUpWater(Player player, ItemStack stack) {
      if (!player.getAbilities().instabuild) {
         CompoundTag data = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
         int used = data.getInt("bbo_sprays") + 1;
         if (used >= 8) {
            stack.shrink(1);
            ItemStack empty = new ItemStack(Items.GLASS_BOTTLE);
            if (!player.getInventory().add(empty)) {
               player.drop(empty, false);
            }
         } else {
            data.putInt("bbo_sprays", used);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
         }
      }
   }
}
