package frontline.combat.fcp.entity.vehicle.Puma;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.AtgmLauncherVehicle;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import frontline.combat.fcp.init.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;

public class PumaEntity extends CamoVehicleBase implements AtgmLauncherVehicle {
   public static final String ATGM_WEAPON = "ATGM";
   public static final String ATGM_BARREL = "AtgmBarrel";
   private static final double[] ATGM_PIVOT = new double[]{0.947, 0.3184, 0.2472};
   private static final EntityDataAccessor<Boolean> ATGM_RELOADING = SynchedEntityData.defineId(PumaEntity.class, EntityDataSerializers.BOOLEAN);
   public int INVENTORY_SIZE = 18;

   public PumaEntity(EntityType<PumaEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ATGM_RELOADING, false);
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide) {
         GunData atgm = this.getGunData("ATGM");
         this.entityData.set(ATGM_RELOADING, atgm != null && atgm.reloading());
      }
   }

   @Override
   public boolean hasAtgmLauncher() {
      return this.getType() == ModEntities.PUMA_ATGM.get();
   }

   @Override
   public String atgmWeapon() {
      return "ATGM";
   }

   @Override
   public boolean atgmReloading() {
      return (Boolean)this.entityData.get(ATGM_RELOADING);
   }

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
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

   public boolean GetWeaponState(String WeaponName, int Count) {
      return this.getAmmoCount(WeaponName) <= Count;
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }
}
