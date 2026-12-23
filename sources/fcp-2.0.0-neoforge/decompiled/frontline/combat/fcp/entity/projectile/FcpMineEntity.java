package frontline.combat.fcp.entity.projectile;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.Tm62Entity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.tools.CustomExplosion.Builder;
import frontline.combat.fcp.FcpWorldSettings;
import frontline.combat.fcp.balance.VehicleArmor;
import frontline.combat.fcp.init.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class FcpMineEntity extends Tm62Entity {
   public static final int DETONATION_DELAY = 10;
   public static final float DAMAGE = 77.600006F;
   public static final float MIN_DAMAGE = 24.25F;
   public static final double INNER_RADIUS = 5.0;
   public static final double OUTER_RADIUS = 10.0;
   private static final ResourceLocation CLICK = ResourceLocation.fromNamespaceAndPath("fcp", "squad.mine.click");
   private int fuse = -1;
   private boolean squadHit;

   public FcpMineEntity(EntityType<? extends Tm62Entity> type, Level level) {
      super(castType(type), level);
   }

   private static EntityType<Tm62Entity> castType(EntityType<? extends Tm62Entity> type) {
      return type;
   }

   public boolean squadHit() {
      return this.squadHit;
   }

   public void tick() {
      this.baseTick();
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.03, 0.0));
      if (!this.level().noCollision(this.getBoundingBox())) {
         this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ());
      }

      this.move(MoverType.SELF, this.getDeltaMovement());
      float friction = this.onGround()
         ? this.level()
               .getBlockState(this.getBlockPosBelowThatAffectsMyMovement())
               .getFriction(this.level(), this.getBlockPosBelowThatAffectsMyMovement(), this)
            * 0.98F
         : 0.98F;
      this.setDeltaMovement(this.getDeltaMovement().multiply(friction, 0.98, friction));
      if (this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, -0.9, 1.0));
      }

      this.refreshDimensions();
      if (this.level() instanceof ServerLevel server) {
         if (this.fuse < 0) {
            boolean destroyed = (Float)this.entityData.get(HEALTH) <= 0.0F;
            if (destroyed) {
               this.explode(server);
            } else if (this.tickCount >= 20 && this.onGround() && this.vehicleOnTop()) {
               this.fuse = 10;
               SoundEvent click = SoundEvent.createVariableRangeEvent(CLICK);
               server.playSound(null, this.getX(), this.getY(), this.getZ(), click, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
         } else if (this.fuse-- == 0) {
            this.explode(server);
         } else if (this.fuse % 4 == 0) {
            server.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.05, 0.02, 0.05, 0.01);
         }
      }
   }

   private boolean vehicleOnTop() {
      return !this.level().getEntitiesOfClass(VehicleEntity.class, this.getBoundingBox().inflate(0.2), v -> !v.isRemoved()).isEmpty();
   }

   private void explode(ServerLevel server) {
      if (!this.isRemoved()) {
         if (FcpWorldSettings.current().armorModel()) {
            AABB area = this.getBoundingBox().inflate(10.0);
            this.squadHit = true;

            try {
               for (VehicleEntity v : server.getEntitiesOfClass(VehicleEntity.class, area, vx -> !vx.isRemoved())) {
                  VehicleArmor.Profile profile = VehicleArmor.profile(v);
                  if (profile != null && profile.model()) {
                     float damage = damageAt(this.distanceTo(v.getBoundingBox()));
                     if (damage > 0.0F) {
                        v.hurt(ModDamageTypes.causeCustomExplosionDamage(server.registryAccess(), this, this.getOwner()), damage);
                     }
                  }
               }
            } finally {
               this.squadHit = false;
            }
         }

         new Builder(this)
            .attacker(this.getOwner())
            .damage(((Integer)ExplosionConfig.TM_62_EXPLOSION_DAMAGE.get()).intValue())
            .radius(((Integer)ExplosionConfig.TM_62_EXPLOSION_RADIUS.get()).intValue())
            .explode();
         this.discard();
      }
   }

   public static float damageAt(double distance) {
      if (distance > 10.0) {
         return 0.0F;
      } else {
         return distance <= 5.0 ? 77.600006F : (float)Mth.lerp((distance - 5.0) / 5.0, 77.600006F, 24.25);
      }
   }

   private double distanceTo(AABB box) {
      Vec3 c = this.position();
      double dx = Math.max(Math.max(box.minX - c.x, 0.0), c.x - box.maxX);
      double dy = Math.max(Math.max(box.minY - c.y, 0.0), c.y - box.maxY);
      double dz = Math.max(Math.max(box.minZ - c.z, 0.0), c.z - box.maxZ);
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

   public InteractionResult interact(Player player, InteractionHand hand) {
      if (this.isOwnedBy(player) && player.isShiftKeyDown() && this.fuse < 0) {
         if (!this.level().isClientSide()) {
            this.discard();
            if (!player.getAbilities().instabuild) {
               ItemHandlerHelper.giveItemToPlayer(player, new ItemStack((ItemLike)ModItems.MINE.get()));
            }
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide());
      } else {
         return InteractionResult.PASS;
      }
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("FcpFuse", this.fuse);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("FcpFuse")) {
         this.fuse = tag.getInt("FcpFuse");
      }
   }
}
