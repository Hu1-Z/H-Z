package frontline.combat.fcp.entity.vehicle.Leopard2;

import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import frontline.combat.fcp.vehicle.CamoNetVehicle;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;

public class Leopard2Entity extends CamoVehicleBase implements CamoNetVehicle {
   public int INVENTORY_SIZE = 9;
   private static final EntityDataAccessor<Integer> CAMO_NET = SynchedEntityData.defineId(Leopard2Entity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> CAMO_NET_COLOR = SynchedEntityData.defineId(Leopard2Entity.class, EntityDataSerializers.INT);
   private static final int CAMO_NET_VARIANTS = 3;
   private static final int CAMO_NET_COLORS = 5;
   public static final int LOADER_SEAT = 3;
   public static final String LOADER_BARREL = "LoaderBarrel";
   private static final double[] A4_YAW_POS = new double[]{0.5118, 0.9494, -0.6097};
   private static final double[] A4_PITCH_POS = new double[]{0.2423, 1.1518, -0.3815};
   private static final double[] A6_YAW_POS = new double[]{0.5734, 0.9441, -0.6099};
   private static final double[] A6_PITCH_POS = new double[]{0.3039, 1.1466, -0.3816};
   private static final double[] A7V_YAW_POS = new double[]{0.5691, 0.9441, -0.6031};
   private static final double[] A7V_PITCH_POS = new double[]{0.2996, 1.1466, -0.3748};

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public Leopard2Entity(EntityType<Leopard2Entity> type, Level world) {
      super(type, world);
   }

   public String variantName() {
      return HumveeAttachments.vehicleName(this.getType());
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(CAMO_NET, 0);
      builder.define(CAMO_NET_COLOR, 1);
   }

   @Override
   public int getCamoNet() {
      return (Integer)this.entityData.get(CAMO_NET);
   }

   @Override
   public int cycleCamoNet() {
      int next = (this.getCamoNet() + 1) % 3;
      this.entityData.set(CAMO_NET, next);
      return next;
   }

   @Override
   public int getCamoNetColor() {
      return (Integer)this.entityData.get(CAMO_NET_COLOR);
   }

   @Override
   public int cycleCamoNetColor() {
      int next = (this.getCamoNetColor() + 1) % 5;
      this.entityData.set(CAMO_NET_COLOR, next);
      return next;
   }

   @Override
   public String camoNetName() {
      return this.variantName();
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("CamoNet", this.getCamoNet());
      compound.putInt("CamoNetColor", this.getCamoNetColor());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("CamoNet")) {
         this.entityData.set(CAMO_NET, compound.getInt("CamoNet") % 3);
      }

      if (compound.contains("CamoNetColor")) {
         this.entityData.set(CAMO_NET_COLOR, compound.getInt("CamoNetColor") % 5);
      }
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide() && this.isWreck() && this.getCamoNet() != 0) {
         this.entityData.set(CAMO_NET, 0);
      }
   }

   public float[] loaderAim(float partialTick) {
      Entity loader = this.getNthEntity(3);
      List<SeatInfo> seats = this.computed().seats();
      if (loader != null && seats.size() > 3) {
         SeatInfo seat = seats.get(3);
         Vec3 turret = this.getTurretVector(partialTick);
         float turretYaw = (float)(-Mth.atan2(turret.x, turret.z) * 180.0F / (float)Math.PI);
         float turretPitch = (float)(-Mth.atan2(turret.y, turret.horizontalDistance()) * 180.0F / (float)Math.PI);
         float yaw = Mth.clamp(Mth.wrapDegrees(loader.getViewYRot(partialTick) - turretYaw), seat.getMinYaw(), seat.getMaxYaw());
         float pitch = Mth.clamp(loader.getViewXRot(partialTick) - turretPitch, -seat.getMaxPitch(), -seat.getMinPitch());
         return new float[]{yaw, pitch};
      } else {
         return new float[]{0.0F, 0.0F};
      }
   }

   private Matrix4d loaderBarrelTransform(float partialTick) {
      String name = this.variantName();
      double[] yawPos = name.startsWith("leopard2a4") ? A4_YAW_POS : (name.equals("leopard2a7v") ? A7V_YAW_POS : A6_YAW_POS);
      double[] pitchPos = name.startsWith("leopard2a4") ? A4_PITCH_POS : (name.equals("leopard2a7v") ? A7V_PITCH_POS : A6_PITCH_POS);
      float[] a = this.loaderAim(partialTick);
      Matrix4d t = this.getTurretTransform(partialTick);
      t.translate(yawPos[0], yawPos[1], yawPos[2]);
      t.rotate(Axis.YP.rotationDegrees(-a[0]));
      t.translate(pitchPos[0] - yawPos[0], pitchPos[1] - yawPos[1], pitchPos[2] - yawPos[2]);
      t.rotate(Axis.XP.rotationDegrees(a[1]));
      return t;
   }

   public Matrix4d getTransformFromString(@Nullable String string, float ticks) {
      return "LoaderBarrel".equals(string) ? this.loaderBarrelTransform(ticks) : super.getTransformFromString(string, ticks);
   }

   public void copyEntityData(Entity entity) {
      super.copyEntityData(entity);
      if (this.getSeatIndex(entity) == 3) {
         Vec3 turret = this.getTurretVector(1.0F);
         float turretYaw = (float)(-Mth.atan2(turret.x, turret.z) * 180.0F / (float)Math.PI);
         entity.setYBodyRot(turretYaw + this.loaderAim(1.0F)[0]);
      }
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }
}
