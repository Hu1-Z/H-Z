package frontline.combat.fcp.entity.vehicle.Stugna;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplacementEntity;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class StugnaLauncherEntity extends EmplacementEntity {
   private static final EntityDataAccessor<String> OPERATOR = SynchedEntityData.defineId(StugnaLauncherEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Float> AIM_YAW = SynchedEntityData.defineId(StugnaLauncherEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> AIM_PITCH = SynchedEntityData.defineId(StugnaLauncherEntity.class, EntityDataSerializers.FLOAT);

   public StugnaLauncherEntity(EntityType<StugnaLauncherEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(OPERATOR, "");
      builder.define(AIM_YAW, 0.0F);
      builder.define(AIM_PITCH, 0.0F);
   }

   public void setAim(float yaw, float pitch) {
      this.entityData.set(AIM_YAW, Mth.wrapDegrees(yaw));
      this.entityData.set(AIM_PITCH, this.clampAimPitch(pitch));
   }

   public float clampAimPitch(float pitch) {
      return Mth.clamp(pitch, -this.getTurretMaxPitch(), -this.getTurretMinPitch());
   }

   public Vec3 getAimVector() {
      return Vec3.directionFromRotation((Float)this.entityData.get(AIM_PITCH), (Float)this.entityData.get(AIM_YAW));
   }

   public void adjustTurretAngle() {
      if (this.hasOperator()) {
         this.turretAutoAimFromVector(this.getAimVector());
      } else {
         super.adjustTurretAngle();
      }
   }

   @Override
   protected boolean usesInventoryReload() {
      return false;
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, s, dmg) -> this.getSourceAngle(s, 0.4F) * dmg);
   }

   public boolean hasOperator() {
      return !((String)this.entityData.get(OPERATOR)).isEmpty();
   }

   public void setOperator(@Nullable Player player) {
      this.entityData.set(OPERATOR, player == null ? "" : player.getUUID().toString());
   }

   @Nullable
   public Player getOperator() {
      String id = (String)this.entityData.get(OPERATOR);
      if (id.isEmpty()) {
         return null;
      }

      try {
         return this.level().getPlayerByUUID(UUID.fromString(id));
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public boolean isOperator(@Nullable Entity entity) {
      return entity instanceof Player && entity.getUUID().toString().equals(this.entityData.get(OPERATOR));
   }

   public Entity getNthEntity(int index) {
      if (index == 0) {
         Player operator = this.getOperator();
         if (operator != null) {
            return operator;
         }
      }

      return super.getNthEntity(index);
   }

   public int getSeatIndex(Entity entity) {
      return this.isOperator(entity) ? 0 : super.getSeatIndex(entity);
   }

   protected boolean canAddPassenger(Entity passenger) {
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide() && this.hasOperator() && !StugnaRemote.isOperating(this.getOperator(), this)) {
         this.setOperator(null);
      }
   }
}
