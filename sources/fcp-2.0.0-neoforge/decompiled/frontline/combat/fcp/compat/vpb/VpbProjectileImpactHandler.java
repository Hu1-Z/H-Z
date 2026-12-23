package frontline.combat.fcp.compat.vpb;

import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.CustomExplosion.Builder;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "fcp")
public final class VpbProjectileImpactHandler {
   private static final Logger LOGGER = LogUtils.getLogger();

   private VpbProjectileImpactHandler() {
   }

   @SubscribeEvent
   public static void onProjectileImpact(ProjectileImpactEvent event) {
      if (VpbIntegration.isVpbLoaded()) {
         VpbIntegrationConfig cfg = VpbIntegrationConfig.get();
         if (!cfg.projectileWarheads.isEmpty()) {
            Projectile projectile = event.getProjectile();
            if (projectile != null) {
               ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType());
               WarheadStats stats = cfg.projectileWarheads.get(id);
               if (stats == null) {
                  if (cfg.debugLogging && id != null && "pointblank".equals(id.getNamespace())) {
                     LOGGER.info("[FCP/VPB] Unmapped pointblank projectile impact: {} (add it to projectileWarheads to replace its impact)", id);
                  }
               } else {
                  event.setCanceled(true);
                  Level level = projectile.level();
                  HitResult result = event.getRayTraceResult();
                  Vec3 pos = result.getLocation();
                  if (!level.isClientSide) {
                     Entity shooter = projectile.getOwner();
                     if (stats.type != null) {
                        CompoundTag round = new CompoundTag();
                        round.putString("type", stats.type);
                        round.putFloat("pen", stats.penetration);
                        if (stats.blockDamage >= 0.0F) {
                           round.putFloat("block", stats.blockDamage);
                        }

                        projectile.getPersistentData().put("fcp_round", round);
                     }

                     if (stats.hasDirectHit() && result instanceof EntityHitResult entityHit) {
                        Entity target = entityHit.getEntity();
                        if (target != null) {
                           DamageHandler.doDamage(
                              target, ModDamageTypes.causeProjectileHitDamage(level.registryAccess(), projectile, shooter), stats.directDamage
                           );
                        }
                     }

                     if (stats.hasExplosion()) {
                        Builder builder = new Builder(projectile)
                           .attacker(shooter)
                           .damage(stats.explosionDamage)
                           .radius(stats.explosionRadius)
                           .withParticleType(stats.resolveExplosionParticle())
                           .fireTime(stats.fireTime)
                           .position(pos);
                        if (!stats.destroyBlocks) {
                           builder.keepBlock();
                        }

                        builder.explode();
                     }

                     if (cfg.debugLogging) {
                        LOGGER.info("[FCP/VPB] {} -> SBW warhead {} at {}", new Object[]{id, stats, pos});
                     }
                  }

                  projectile.discard();
               }
            }
         }
      }
   }
}
