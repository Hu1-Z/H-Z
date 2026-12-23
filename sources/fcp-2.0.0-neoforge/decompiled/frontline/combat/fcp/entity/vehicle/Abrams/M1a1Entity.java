package frontline.combat.fcp.entity.vehicle.Abrams;

import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import frontline.combat.fcp.vehicle.CamoNetVehicle;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import frontline.combat.fcp.vehicle.humvee.HumveeVehicle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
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

public class M1a1Entity extends CamoVehicleBase implements HumveeVehicle, CamoNetVehicle {
   public int INVENTORY_SIZE = 9;
   private static final EntityDataAccessor<Float> STEERING_ANGLE = SynchedEntityData.defineId(M1a1Entity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<String> ATTACHMENTS = SynchedEntityData.defineId(M1a1Entity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> CAMO_NET = SynchedEntityData.defineId(M1a1Entity.class, EntityDataSerializers.INT);
   public static final int CAMO_NET_VARIANTS = 3;
   private static final EntityDataAccessor<Integer> CAMO_NET_COLOR = SynchedEntityData.defineId(M1a1Entity.class, EntityDataSerializers.INT);
   public static final int CAMO_NET_COLORS = 5;
   private boolean attachmentsInitialized = false;
   private float prevSteeringAngle = 0.0F;
   private float wheelRotation = 0.0F;
   private float prevWheelRotation = 0.0F;
   public static final int LOADER_SEAT = 3;
   public static final String LOADER_BARREL = "LoaderBarrel";
   private static final double[] LOADER_YAW_POS = new double[]{0.4126, 0.2166, -0.7731};
   private static final double[] LOADER_PITCH_POS = new double[]{0.4426, 0.4666, -0.2482};
   private static final double[] AIM_LOADER_YAW_POS = new double[]{0.4226, 0.2166, -0.7931};
   private static final double[] AIM_LOADER_PITCH_POS = new double[]{0.4376, 0.5116, -0.3282};

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public M1a1Entity(EntityType<M1a1Entity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(STEERING_ANGLE, 0.0F);
      builder.define(ATTACHMENTS, "");
      builder.define(CAMO_NET, 0);
      builder.define(CAMO_NET_COLOR, 1);
   }

   @Override
   public String camoNetName() {
      return this.humveeName();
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
      boolean aim = "m1a1_aim".equals(this.humveeName());
      double[] yawPos = aim ? AIM_LOADER_YAW_POS : LOADER_YAW_POS;
      double[] pitchPos = aim ? AIM_LOADER_PITCH_POS : LOADER_PITCH_POS;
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

   @Override
   public String humveeName() {
      return HumveeAttachments.vehicleName(this.getType());
   }

   private Map<String, Integer> parseAttachments() {
      Map<String, Integer> map = new LinkedHashMap<>();
      String raw = (String)this.entityData.get(ATTACHMENTS);
      if (raw != null && !raw.isEmpty()) {
         for (String part : raw.split(";")) {
            int eq = part.indexOf(61);
            if (eq > 0) {
               try {
                  map.put(part.substring(0, eq), Integer.parseInt(part.substring(eq + 1)));
               } catch (NumberFormatException var9) {
               }
            }
         }

         return map;
      } else {
         return map;
      }
   }

   private void writeAttachments(Map<String, Integer> map) {
      StringBuilder sb = new StringBuilder();

      for (Entry<String, Integer> e : map.entrySet()) {
         if (sb.length() > 0) {
            sb.append(';');
         }

         sb.append(e.getKey()).append('=').append(e.getValue());
      }

      this.entityData.set(ATTACHMENTS, sb.toString());
   }

   @Override
   public int getAttachmentIndex(String category) {
      return this.parseAttachments().getOrDefault(category, 0);
   }

   @Override
   public void cycleAttachment(String category, int variantCount) {
      if (variantCount > 0) {
         Map<String, Integer> map = this.parseAttachments();
         map.put(category, (map.getOrDefault(category, 0) + 1) % variantCount);
         this.writeAttachments(map);
      }
   }

   private void randomizeAttachments() {
      Map<String, Integer> map = new LinkedHashMap<>();

      for (HumveeAttachments.Category c : HumveeAttachments.categories(this.humveeName())) {
         if (c.variantCount > 0) {
            map.put(c.name, this.random.nextInt(c.variantCount));
         }
      }

      this.writeAttachments(map);
   }

   public float getSteeringAngle() {
      return (Float)this.entityData.get(STEERING_ANGLE);
   }

   public void setSteeringAngle(float angle) {
      this.entityData.set(STEERING_ANGLE, angle);
   }

   public float getPrevSteeringAngle() {
      return this.prevSteeringAngle;
   }

   public float getWheelRotation() {
      return this.wheelRotation;
   }

   public float getPrevWheelRotation() {
      return this.prevWheelRotation;
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("SteeringAngle", this.getSteeringAngle());
      compound.putString("Attachments", (String)this.entityData.get(ATTACHMENTS));
      compound.putBoolean("AttachmentsInit", this.attachmentsInitialized);
      compound.putInt("CamoNet", this.getCamoNet());
      compound.putInt("CamoNetColor", this.getCamoNetColor());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("SteeringAngle")) {
         this.setSteeringAngle(compound.getFloat("SteeringAngle"));
      }

      if (compound.contains("Attachments")) {
         this.entityData.set(ATTACHMENTS, compound.getString("Attachments"));
      }

      this.attachmentsInitialized = compound.getBoolean("AttachmentsInit") || compound.contains("Attachments");
      if (compound.contains("CamoNet")) {
         this.entityData.set(CAMO_NET, compound.getInt("CamoNet") % 3);
      }

      if (compound.contains("CamoNetColor")) {
         this.entityData.set(CAMO_NET_COLOR, compound.getInt("CamoNetColor") % 5);
      }
   }

   public boolean GetWeaponState(String WeaponName, int Count) {
      return this.getAmmoCount(WeaponName) == Count ? true : this.getAmmoCount(WeaponName) < Count;
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide() && this.isWreck() && this.getCamoNet() != 0) {
         this.entityData.set(CAMO_NET, 0);
      }

      if (!this.level().isClientSide() && !this.attachmentsInitialized) {
         this.randomizeAttachments();
         this.attachmentsInitialized = true;
      }

      this.prevSteeringAngle = this.getSteeringAngle();
      float currentAngle = this.getSteeringAngle();
      double speed = Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
      boolean isMoving = speed > 0.05;
      boolean turningLeft = this.leftInputDown();
      boolean turningRight = this.rightInputDown();
      if (turningLeft && !turningRight) {
         float var9 = currentAngle + 2.0F;
         currentAngle = Math.min(45.0F, var9);
         this.setSteeringAngle(currentAngle);
      } else if (turningRight && !turningLeft) {
         float var8 = currentAngle - 2.0F;
         currentAngle = Math.max(-45.0F, var8);
         this.setSteeringAngle(currentAngle);
      } else if (isMoving && Math.abs(currentAngle) > 0.5F) {
         currentAngle *= 0.9F;
         this.setSteeringAngle(currentAngle);
      }

      if (isMoving && Math.abs(currentAngle) > 1.0F) {
         float turnAmount = currentAngle * 0.009F * (float)speed;
         this.setYRot(this.getYRot() + turnAmount);
      }

      this.prevWheelRotation = this.wheelRotation;
      this.wheelRotation += (float)(speed * 20.0);
   }
}
