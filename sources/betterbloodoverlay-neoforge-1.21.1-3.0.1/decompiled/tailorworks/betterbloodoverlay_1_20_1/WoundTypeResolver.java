package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.neoforged.fml.ModList;

public final class WoundTypeResolver {
   private static final boolean TACZ = ModList.get().isLoaded("tacz");

   private WoundTypeResolver() {
   }

   public static WoundType resolve(DamageSource src) {
      Entity direct = src.getDirectEntity();
      Entity attacker = src.getEntity();
      if (TACZ && TaczCompat.isGunDamage(src)) {
         return WoundType.BULLET;
      }

      if (!(direct instanceof AbstractArrow) && !(direct instanceof ThrownTrident)) {
         if (attacker instanceof LivingEntity living && direct == attacker) {
            boolean armed = !living.getMainHandItem().isEmpty() || !living.getOffhandItem().isEmpty();
            if (armed) {
               return WoundType.SLASH;
            } else {
               return living instanceof Player ? WoundType.BLUNT : WoundType.BITE;
            }
         } else {
            return WoundType.GENERIC;
         }
      } else {
         return WoundType.PROJECTILE;
      }
   }
}
