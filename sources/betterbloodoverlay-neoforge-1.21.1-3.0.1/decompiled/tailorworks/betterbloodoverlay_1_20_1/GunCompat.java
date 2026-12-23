package tailorworks.betterbloodoverlay_1_20_1;

import java.util.Locale;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class GunCompat {
   private static final Set<String> GUN_MODS = Set.of(
      "pointblank",
      "cgm",
      "scguns",
      "superbwarfare",
      "ballistix",
      "jeg",
      "gunswithoutroses",
      "mw",
      "vicsmw",
      "tacz_addon",
      "hbm",
      "createbigcannons",
      "immersiveengineering_guns",
      "musketmod",
      "flintlockweapons",
      "ironsguns",
      "ashbornguns",
      "nullguns"
   );

   private GunCompat() {
   }

   private static boolean gunWord(String s) {
      return s.contains("bullet")
         || s.contains("gunshot")
         || s.contains("firearm")
         || s.equals("gun")
         || s.startsWith("gun_")
         || s.endsWith("_gun")
         || s.contains("_gun_")
         || s.contains("musket_ball")
         || s.contains("pellet") && !s.contains("snow");
   }

   private static boolean gunId(String id) {
      int c = id.indexOf(58);
      return c < 0 ? false : GUN_MODS.contains(id.substring(0, c)) || gunWord(id.substring(c + 1));
   }

   public static boolean isGunDamage(DamageSource src) {
      try {
         Entity direct = src.getDirectEntity();
         Entity attacker = src.getEntity();
         if (direct instanceof AbstractArrow && !isGunEntity(direct)) {
            return false;
         }

         String key = String.valueOf(src.typeHolder().unwrapKey().orElse(null));
         int sl = key.lastIndexOf(" / ");
         if (sl >= 0 && gunId(key.substring(sl + 3).replace("]", ""))) {
            return true;
         }

         if (gunWord(src.getMsgId().toLowerCase(Locale.ROOT))) {
            return true;
         }

         String cls = src.getClass().getName().toLowerCase(Locale.ROOT);

         for (String ns : GUN_MODS) {
            if (cls.contains("." + ns + ".")) {
               return true;
            }
         }

         if (direct != null && direct != attacker && isGunEntity(direct)) {
            return true;
         }

         if (attacker instanceof LivingEntity le && (direct == null || direct == attacker)) {
            return isGunItem(le.getMainHandItem());
         }
      } catch (Throwable var8) {
      }

      return false;
   }

   private static boolean isGunEntity(Entity e) {
      return gunId(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())))
         ? true
         : gunWord(e.getClass().getSimpleName().toLowerCase(Locale.ROOT).replace("entity", ""));
   }

   private static boolean isGunItem(ItemStack st) {
      if (st.isEmpty()) {
         return false;
      }

      String id = String.valueOf(BuiltInRegistries.ITEM.getKey(st.getItem()));
      if (GUN_MODS.contains(id.substring(0, Math.max(0, id.indexOf(58))))) {
         return true;
      }

      String cls = st.getItem().getClass().getSimpleName();
      return cls.endsWith("GunItem") || cls.equals("Gun") || cls.endsWith("FirearmItem") || cls.equals("ItemGun");
   }

   public static void wound(LivingEntity victim, DamageSource src, float damage) {
      Entity direct = src.getDirectEntity();
      Entity attacker = src.getEntity();
      Vec3 at;
      Vec3 dir;
      if (direct != null && direct != attacker) {
         at = direct.position();
         dir = direct.getDeltaMovement();
         if (dir.lengthSqr() < 1.0E-6 && attacker != null) {
            dir = victim.position().subtract(attacker.position());
         }
      } else if (attacker instanceof LivingEntity shooter) {
         Vec3 eye = shooter.getEyePosition();
         Vec3 look = shooter.getViewVector(1.0F);
         AABB box = victim.getBoundingBox().inflate(0.1);
         at = box.clip(eye, eye.add(look.scale(256.0))).orElse(victim.getBoundingBox().getCenter());
         dir = look;
      } else {
         at = victim.getBoundingBox().getCenter();
         dir = new Vec3(0.0, 0.0, 1.0);
      }

      boolean headshot = at.y > victim.getEyeY() - 0.25;
      BloodHitHandler.createBulletWound(victim, at, dir, headshot, damage);
   }
}
