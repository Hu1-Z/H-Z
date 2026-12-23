package frontline.combat.fcp.entity.vehicle.Ka52;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public class Ka52Entity extends CamoVehicleBase {
   public static final String CANNON = "Cannon";
   private static final Vec3 CANNON_PIVOT = new Vec3(-0.579, 1.0, -0.2879);
   private static final Vec3 CANNON_MUZZLE = new Vec3(-0.2653, -0.0689, 2.7435);
   public static final float CANNON_MIN_YAW = -30.0F;
   public static final float CANNON_MAX_YAW = 2.0F;
   public static final float CANNON_MAX_ELEVATION = 3.5F;
   public static final float CANNON_MAX_DEPRESSION = 37.0F;
   private static final float GEAR_TICKS = 40.0F;
   private static final double GEAR_HEIGHT = 6.0;
   public int INVENTORY_SIZE = 27;
   private float gear;
   private float gearO;

   public Ka52Entity(EntityType<Ka52Entity> type, Level world) {
      super(type, world);
      this.getPositionTransform().put("CannonBarrel", this::cannonTransform);
      this.getVectorTransform().put("CannonBarrel", pt -> forward(this.cannonTransform(pt)));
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
   protected Set<String> lockOnlyWeapons() {
      return Set.of("Igla");
   }

   public void vehicleShoot(@Nullable LivingEntity living, @Nullable UUID target, @Nullable Vec3 targetPos) {
      if (!this.refuseUnlocked(living, target)) {
         super.vehicleShoot(living, target, targetPos);
      }
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   public float cannonYaw(float partialTicks) {
      return Mth.clamp(Mth.lerp(partialTicks, this.getTurretYRotO(), this.getTurretYRot()), -30.0F, 2.0F);
   }

   public float cannonPitch(float partialTicks) {
      return Mth.clamp(Mth.lerp(partialTicks, this.getTurretXRotO(), this.getTurretXRot()), -3.5F, 37.0F);
   }

   private Matrix4d cannonTransform(float partialTicks) {
      Matrix4d t = this.getVehicleTransformWithCustomPitch(partialTicks);
      t.translate(CANNON_PIVOT.x, CANNON_PIVOT.y, CANNON_PIVOT.z);
      t.rotate(Axis.YP.rotationDegrees(this.cannonYaw(partialTicks)));
      t.rotate(Axis.XP.rotationDegrees(this.cannonPitch(partialTicks)));
      return t;
   }

   public Vec3 cannonMuzzle(float partialTicks) {
      Vector4d m = this.cannonTransform(partialTicks).transform(new Vector4d(CANNON_MUZZLE.x, CANNON_MUZZLE.y, CANNON_MUZZLE.z, 1.0));
      return new Vec3(m.x, m.y, m.z);
   }

   public Vec3 cannonDirection(float partialTicks) {
      return forward(this.cannonTransform(partialTicks)).normalize();
   }

   private static Vec3 forward(Matrix4d t) {
      Vector4d o = t.transform(new Vector4d(0.0, 0.0, 0.0, 1.0));
      Vector4d f = t.transform(new Vector4d(0.0, 0.0, 1.0, 1.0));
      return new Vec3(o.x, o.y, o.z).vectorTo(new Vec3(f.x, f.y, f.z));
   }

   public boolean fired(String weapon, int count) {
      return this.getAmmoCount(weapon) <= count;
   }

   public float gear(float partialTick) {
      float p = Mth.lerp(partialTick, this.gearO, this.gear);
      return p * p * (3.0F - 2.0F * p);
   }

   public void baseTick() {
      super.baseTick();
      if (this.level().isClientSide()) {
         this.gearO = this.gear;
         this.gear = Mth.approach(this.gear, this.airborne() ? 1.0F : 0.0F, 0.025F);
      }
   }

   private boolean airborne() {
      if (this.onGround()) {
         return false;
      }

      Vec3 from = this.position();
      Vec3 to = from.subtract(0.0, 6.0, 0.0);
      return this.level().clip(new ClipContext(from, to, Block.COLLIDER, Fluid.ANY, this)).getType() == Type.MISS;
   }
}
