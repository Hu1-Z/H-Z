package frontline.combat.fcp.entity.vehicle.M113;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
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

public class M113Entity extends CamoVehicleBase implements HumveeVehicle {
   public int INVENTORY_SIZE = 9;
   private static final EntityDataAccessor<String> ATTACHMENTS = SynchedEntityData.defineId(M113Entity.class, EntityDataSerializers.STRING);
   private boolean attachmentsInitialized = false;

   public M113Entity(EntityType<M113Entity> type, Level world) {
      super(type, world);
   }

   public String variant() {
      return EntityType.getKey(this.getType()).getPath();
   }

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ATTACHMENTS, "");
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

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide() && !this.attachmentsInitialized) {
         this.randomizeAttachments();
         this.attachmentsInitialized = true;
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Attachments", (String)this.entityData.get(ATTACHMENTS));
      compound.putBoolean("AttachmentsInit", this.attachmentsInitialized);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Attachments")) {
         this.entityData.set(ATTACHMENTS, compound.getString("Attachments"));
      }

      this.attachmentsInitialized = compound.getBoolean("AttachmentsInit") || compound.contains("Attachments");
   }
}
