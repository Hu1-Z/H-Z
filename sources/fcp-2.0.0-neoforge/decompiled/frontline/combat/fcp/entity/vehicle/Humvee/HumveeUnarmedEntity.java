package frontline.combat.fcp.entity.vehicle.Humvee;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.SteerableVehicle;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import frontline.combat.fcp.vehicle.humvee.HumveeVehicle;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class HumveeUnarmedEntity extends CamoVehicleBase implements HumveeVehicle, SteerableVehicle {
   public int INVENTORY_SIZE = 9;
   private static final EntityDataAccessor<Float> STEERING_ANGLE = SynchedEntityData.defineId(HumveeUnarmedEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<String> ATTACHMENTS = SynchedEntityData.defineId(HumveeUnarmedEntity.class, EntityDataSerializers.STRING);
   private float prevSteeringAngle = 0.0F;
   private float wheelRotation = 0.0F;
   private float prevWheelRotation = 0.0F;
   private boolean attachmentsInitialized = false;

   @Override
   public int inventorySize() {
      String name = this.humveeName();
      if (name.equals("hmmwv_cargo") || name.equals("hmmwv_shelter")) {
         return 27;
      } else {
         return !name.equals("hmmwv_ambulance") && !name.startsWith("caiman") ? this.INVENTORY_SIZE : 18;
      }
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public HumveeUnarmedEntity(EntityType<HumveeUnarmedEntity> type, Level world) {
      super(type, world);
   }

   @Override
   public String humveeName() {
      return HumveeAttachments.vehicleName(this.getType());
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(STEERING_ANGLE, 0.0F);
      builder.define(ATTACHMENTS, "");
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

   private void randomizeAttachments() {
      Map<String, Integer> map = new LinkedHashMap<>();

      for (HumveeAttachments.Category c : HumveeAttachments.categories(this.humveeName())) {
         if (c.variantCount > 0) {
            map.put(c.name, this.random.nextInt(c.variantCount));
         }
      }

      this.writeAttachments(map);
   }

   @Override
   public void cycleAttachment(String category, int variantCount) {
      if (variantCount > 0) {
         Map<String, Integer> map = this.parseAttachments();
         int next = (map.getOrDefault(category, 0) + 1) % variantCount;
         map.put(category, next);
         this.writeAttachments(map);
      }
   }

   @Override
   public float getSteeringAngle() {
      return (Float)this.entityData.get(STEERING_ANGLE);
   }

   public void setSteeringAngle(float angle) {
      this.entityData.set(STEERING_ANGLE, angle);
   }

   @Override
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
   }

   public void baseTick() {
      super.baseTick();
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
         currentAngle = Math.min(45.0F, currentAngle + 2.0F);
         this.setSteeringAngle(currentAngle);
      } else if (turningRight && !turningLeft) {
         currentAngle = Math.max(-45.0F, currentAngle - 2.0F);
         this.setSteeringAngle(currentAngle);
      } else if (isMoving && Math.abs(currentAngle) > 0.5F) {
         currentAngle *= 0.9F;
         this.setSteeringAngle(currentAngle);
      }

      if (isMoving && Math.abs(currentAngle) > 1.0F) {
         this.setYRot(this.getYRot() + currentAngle * 0.009F * (float)speed);
      }

      this.prevWheelRotation = this.wheelRotation;
      double forwardComponent = this.getDeltaMovement().x * Math.sin(Math.toRadians(this.getYRot()))
         + this.getDeltaMovement().z * Math.cos(Math.toRadians(this.getYRot()));
      if (forwardComponent > 0.0) {
         this.wheelRotation += (float)(speed * 20.0);
      } else if (forwardComponent < 0.0) {
         this.wheelRotation -= (float)(speed * 20.0);
      }
   }
}
