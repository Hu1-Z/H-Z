package frontline.combat.fcp.entity.vehicle.Emplacement;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.OBB.Part;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4d;

public abstract class ClampedTurretEntity extends EmplacementEntity {
   private static final EntityDataAccessor<Float> BODY_YAW = SynchedEntityData.defineId(ClampedTurretEntity.class, EntityDataSerializers.FLOAT);
   public OBB body;
   public OBB leg1;
   public OBB leg2;
   private double interactionTick;

   public ClampedTurretEntity(EntityType<? extends VehicleEntity> type, Level world) {
      super(type, world);
      double[] bb = this.bodyBox();
      this.body = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(bb[0], bb[1], bb[2]), new Quaterniond(), Part.BODY);
      this.leg1 = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.2, 0.35, 0.2), new Quaterniond(), Part.INTERACTIVE);
      this.leg2 = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.2, 0.35, 0.2), new Quaterniond(), Part.INTERACTIVE);
   }

   protected abstract double[] legOffset();

   protected double[] bodyBox() {
      return new double[]{0.4, 0.42, 0.4, 0.0, 0.42, 0.0};
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(BODY_YAW, 0.0F);
   }

   public float getBodyYaw() {
      return (Float)this.entityData.get(BODY_YAW);
   }

   public void setBodyYaw(float v) {
      this.entityData.set(BODY_YAW, v);
   }

   @Override
   public InteractionResult interact(Player player, InteractionHand hand) {
      if (player.getMainHandItem().isEmpty() && player.isShiftKeyDown()) {
         OBB looking = OBB.getLookingObb(player, player.entityInteractionRange());
         if (looking == this.leg1 || looking == this.leg2) {
            if (player.level() instanceof ServerLevel) {
               float dir = looking == this.leg1 ? 0.2F : -0.2F;
               this.setBodyYaw(this.getBodyYaw() + dir * (float)this.interactionTick);
               this.interactionTick++;
            }

            player.swing(hand);
            return InteractionResult.SUCCESS;
         }
      }

      return super.interact(player, hand);
   }

   public List<OBB> getOBBs() {
      List<OBB> list = new ArrayList<>(super.getOBBs());
      if (this.body != null) {
         list.add(this.body);
      }

      if (this.leg1 != null) {
         list.add(this.leg1);
      }

      if (this.leg2 != null) {
         list.add(this.leg2);
      }

      return list;
   }

   public void updateOBB() {
      super.updateOBB();
      if (this.leg1 != null && this.leg2 != null && this.body != null) {
         Matrix4d transform = this.getVehicleTransform(1.0F);
         double[] bb = this.bodyBox();
         Vector4d wb = this.transformPosition(transform, bb[3], bb[4], bb[5]);
         this.body.center.set(new Vector3f((float)wb.x, (float)wb.y, (float)wb.z));
         this.body.updateRotation(VectorTool.combineRotations(1.0F, this));
         double[] o = this.legOffset();
         Vector4d w1 = this.transformPosition(transform, o[0], o[1], o[2]);
         this.leg1.center.set(new Vector3f((float)w1.x, (float)w1.y, (float)w1.z));
         this.leg1.updateRotation(VectorTool.combineRotations(1.0F, this));
         Vector4d w2 = this.transformPosition(transform, -o[0], o[1], o[2]);
         this.leg2.center.set(new Vector3f((float)w2.x, (float)w2.y, (float)w2.z));
         this.leg2.updateRotation(VectorTool.combineRotations(1.0F, this));
      }
   }

   @Override
   public void baseTick() {
      super.baseTick();
      this.interactionTick *= 0.94;
      this.setBodyYaw(this.getBodyYaw() * 0.8F);
      this.setYRot(this.getYRot() + this.getBodyYaw());
   }

   @Override
   public void addAdditionalSaveData(CompoundTag c) {
      super.addAdditionalSaveData(c);
      c.putFloat("BodyYaw", this.getBodyYaw());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag c) {
      super.readAdditionalSaveData(c);
      if (c.contains("BodyYaw")) {
         this.setBodyYaw(c.getFloat("BodyYaw"));
      }
   }
}
