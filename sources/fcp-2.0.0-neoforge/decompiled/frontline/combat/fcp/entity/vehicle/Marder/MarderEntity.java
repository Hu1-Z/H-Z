package frontline.combat.fcp.entity.vehicle.Marder;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.LauncherTube;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;

public class MarderEntity extends CamoVehicleBase {
   public static final String ATGM_WEAPON = "ATGM";
   public static final String ATGM_BARREL = "AtgmBarrel";
   private static final double[] ATGM_PIVOT = new double[]{-0.6666, 0.2105, 0.188};
   private static final EntityDataAccessor<Boolean> TUBE_OFF = SynchedEntityData.defineId(MarderEntity.class, EntityDataSerializers.BOOLEAN);
   public int INVENTORY_SIZE = 18;

   public MarderEntity(EntityType<MarderEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TUBE_OFF, false);
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide) {
         this.entityData.set(TUBE_OFF, LauncherTube.off(this, "ATGM"));
      }
   }

   public boolean launcherTubeOff() {
      return (Boolean)this.entityData.get(TUBE_OFF);
   }

   private Matrix4d atgmBarrelTransform(float partialTick) {
      Matrix4d t = this.getTurretTransform(partialTick);
      t.translate(ATGM_PIVOT[0], ATGM_PIVOT[1], ATGM_PIVOT[2]);
      t.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTick, this.getTurretXRotO(), this.getTurretXRot())));
      return t;
   }

   public Matrix4d getTransformFromString(@Nullable String string, float ticks) {
      return "AtgmBarrel".equals(string) ? this.atgmBarrelTransform(ticks) : super.getTransformFromString(string, ticks);
   }

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }
}
