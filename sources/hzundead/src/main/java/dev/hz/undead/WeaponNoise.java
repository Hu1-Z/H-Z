package dev.hz.undead;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.resource.modifier.custom.SilenceModifier;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** One source per projectile. Do not also subscribe to fire events or general sounds. */
record WeaponNoise(EliteRules.SoundClass category, boolean suppressed) {
    private static final WeaponNoise DEFAULT = new WeaponNoise(EliteRules.SoundClass.UNKNOWN, false);
    private static final WeaponNoise HEAVY = new WeaponNoise(EliteRules.SoundClass.HEAVY, false);
    int radius() { return category.radius(suppressed); }

    static WeaponNoise inspect(Entity entity) {
        String name = entity.getClass().getName();
        if (name.equals("com.tacz.guns.entity.EntityKineticBullet")) {
            try {
                return Tacz.read(entity);
            } catch (LinkageError | RuntimeException unavailable) {
                return DEFAULT;
            }
        }
        if (!name.startsWith("com.atsuishio.superbwarfare.entity.projectile.")) return null;
        // Only actual gun projectiles, not the whole package (also contains medkits, mines, grenades).
        String type = entity.getClass().getSimpleName();
        if (type.contains("Rocket") || type.contains("Missile") || type.contains("Shell")
                || type.equals("GunGrenadeEntity")) return HEAVY;
        return type.equals("ProjectileEntity") || type.contains("Bullet") || type.equals("GrapeshotEntity")
                ? DEFAULT : null;
    }

    // Kept out of the outer class's method signatures so TACZ remains optional.
    private static class Tacz {
        static WeaponNoise read(Entity entity) {
            EntityKineticBullet bullet = (EntityKineticBullet) entity;
            var ammo = bullet.getAmmoId();
            boolean quiet = false;
            if (bullet.getOwner() instanceof LivingEntity owner && owner instanceof IGunOperator operator) {
                var cache = operator.getCacheProperty();
                if (cache != null) {
                    try {
                        Object value = cache.getCache(SilenceModifier.ID);
                        quiet = value instanceof Pair<?, ?> pair && Boolean.TRUE.equals(pair.right());
                    } catch (NullPointerException missingKey) {
                        // 1.2.0-hotfix dereferences a missing cache entry. Keep the known ammo class.
                    }
                }
            }
            return new WeaponNoise(EliteRules.ammo(ammo == null ? null : ammo.getPath()), quiet);
        }
    }
}
