package frontline.combat.fcp.entity.vehicle.JohnDeere;

import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.SteerableVehicle;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import org.joml.Vector4d;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CombineEntity extends CamoVehicleBase implements FarmingVehicle, SteerableVehicle {
   private static final EntityDataAccessor<Boolean> FARMING = SynchedEntityData.defineId(CombineEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> STEERING_ANGLE = SynchedEntityData.defineId(CombineEntity.class, EntityDataSerializers.FLOAT);
   private static final float FARM_POWER = 0.23333333F;
   private float prevSteeringAngle = 0.0F;
   public static final String AUGER_WEAPON = "Auger";
   private static final EntityDataAccessor<Boolean> AUGER_ON = SynchedEntityData.defineId(CombineEntity.class, EntityDataSerializers.BOOLEAN);
   private static final float AUGER_OUT_TICKS = 126.0F;
   private static final float AUGER_IN_TICKS = 113.2F;
   private static final SoundEvent AUGER_UP = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("fcp", "squad.bradley.tow.up_ext"));
   private static final SoundEvent AUGER_DOWN = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("fcp", "squad.bradley.tow.down_ext"));
   private static final double[] SPOUT_TIP = new double[]{-7.0004, 3.9419, -4.931};
   private float augerProgress;
   private float augerProgressO;
   private boolean augerWasOn;
   private static final int INVENTORY_CAPACITY = 306000;
   private static final int INVENTORY_SIZE = 4781;
   private static final double ROW_HALF_WIDTH = 3.0;
   private static final double ROW_SPACING = 1.0;
   private static final double HEADER_FORWARD = 6.0;
   private static final int SEARCH_DEPTH = 3;
   private static final int SEARCH_UP = 2;
   private static final double REAP_STEP = 0.5;
   private static final int MAX_STEPS = 8;
   private static final double TELEPORT_DISTANCE = 12.0;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private double lastReapX = Double.NaN;
   private double lastReapZ = Double.NaN;

   public CombineEntity(EntityType<CombineEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected double renderCullPadding() {
      return 12.0;
   }

   @Override
   public int inventorySize() {
      return 4781;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.BULK;
   }

   @Override
   public int bulkChannels() {
      return 6;
   }

   public void registerControllers(ControllerRegistrar reg) {
      reg.add(new AnimationController(this, "base", 0, state -> PlayState.STOP));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FARMING, false);
      builder.define(STEERING_ANGLE, 0.0F);
      builder.define(AUGER_ON, false);
   }

   @Override
   public boolean isFarming() {
      return (Boolean)this.entityData.get(FARMING);
   }

   @Override
   public float farmPowerCap() {
      return 0.23333333F;
   }

   @Override
   public float getSteeringAngle() {
      return (Float)this.entityData.get(STEERING_ANGLE);
   }

   @Override
   public float getPrevSteeringAngle() {
      return this.prevSteeringAngle;
   }

   private void updateSteering() {
      this.prevSteeringAngle = this.getSteeringAngle();
      float angle = this.getSteeringAngle();
      boolean left = this.leftInputDown();
      boolean right = this.rightInputDown();
      if (left && !right) {
         angle = Math.min(30.0F, angle + 2.0F);
      } else if (right && !left) {
         angle = Math.max(-30.0F, angle - 2.0F);
      } else {
         angle *= 0.85F;
      }

      if (Math.abs(angle) < 0.05F) {
         angle = 0.0F;
      }

      this.entityData.set(STEERING_ANGLE, angle);
   }

   public boolean isAugerOn() {
      return (Boolean)this.entityData.get(AUGER_ON);
   }

   public float augerOut(float partialTick) {
      float t = Mth.lerp(partialTick, this.augerProgressO, this.augerProgress);
      return t * t * (3.0F - 2.0F * t);
   }

   private void tickAuger() {
      boolean on = this.isAugerOn();
      if (this.level().isClientSide() && on != this.augerWasOn && this.tickCount > 1) {
         this.level().playLocalSound(this.getX(), this.getY() + 3.0, this.getZ(), on ? AUGER_UP : AUGER_DOWN, SoundSource.NEUTRAL, 1.0F, 1.0F, false);
      }

      this.augerWasOn = on;
      this.augerProgressO = this.augerProgress;
      this.augerProgress = on ? Math.min(1.0F, this.augerProgress + 0.007936508F) : Math.max(0.0F, this.augerProgress - 0.008833922F);
      if (!this.level().isClientSide() && on && !(this.augerProgress < 1.0F)) {
         SimpleContainer hold = this.getVehicleInventory();

         for (int slot = 0; slot < hold.getContainerSize(); slot++) {
            ItemStack stack = hold.getItem(slot);
            if (!stack.isEmpty()) {
               Vector4d tip = this.transformPosition(this.getVehicleTransform(1.0F), SPOUT_TIP[0], SPOUT_TIP[1], SPOUT_TIP[2]);
               ItemEntity item = new ItemEntity(this.level(), tip.x, tip.y, tip.z, hold.removeItemNoUpdate(slot));
               item.setDeltaMovement(this.getDeltaMovement().x, -0.1, this.getDeltaMovement().z);
               item.setDefaultPickUpDelay();
               this.level().addFreshEntity(item);
               hold.setChanged();
               return;
            }
         }
      }
   }

   public void baseTick() {
      super.baseTick();
      this.updateSteering();
      if (!this.level().isClientSide()) {
         this.entityData.set(FARMING, FarmingVehicle.switchedOn(this));
         this.entityData.set(AUGER_ON, FarmingVehicle.switchedOn(this, "Auger"));
      }

      FarmingVehicle.capPower(this);
      this.tickAuger();
      if (!this.level().isClientSide()) {
         if (this.isFarming() && !Double.isNaN(this.lastReapX)) {
            double dx = this.getX() - this.lastReapX;
            double dz = this.getZ() - this.lastReapZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 12.0) {
               this.lastReapX = this.getX();
               this.lastReapZ = this.getZ();
            } else if (!(dist < 0.5)) {
               int steps = (int)Math.min(8.0, Math.ceil(dist / 0.5));
               float yaw = this.getYRot();
               float prevYaw = this.yRotO;

               for (int s = 1; s <= steps; s++) {
                  float t = (float)s / steps;
                  this.reapRow(this.lastReapX + dx * t, this.lastReapZ + dz * t, Mth.rotLerp(t, prevYaw, yaw));
               }

               this.lastReapX = this.getX();
               this.lastReapZ = this.getZ();
            }
         } else {
            this.lastReapX = this.getX();
            this.lastReapZ = this.getZ();
         }
      }
   }

   private void reapRow(double cx, double cz, float yaw) {
      int count = (int)Math.floor(6.0) + 1;
      double theta = Math.toRadians(yaw);
      double cos = Math.cos(theta);
      double sin = Math.sin(theta);
      double pitch = Math.toRadians(this.getXRot());
      double lz = 6.0 * Math.cos(pitch);
      double ly = -6.0 * Math.sin(pitch);

      for (int i = 0; i < count; i++) {
         double lx = -3.0 + i * 1.0;
         double wx = cx + (lx * cos - lz * sin);
         double wz = cz + (lx * sin + lz * cos);
         this.reapAt(wx, this.getY() + ly, wz);
      }
   }

   private void reapAt(double wx, double wy, double wz) {
      Level level = this.level();
      if (level instanceof ServerLevel serverLevel) {
         BlockPos base = BlockPos.containing(wx, wy, wz);
         if (level.hasChunkAt(base)) {
            for (int dy = 2; dy >= -3; dy--) {
               BlockPos pos = base.offset(0, dy, 0);
               BlockState state = level.getBlockState(pos);
               if (state.getBlock() instanceof CropBlock crop) {
                  if (!crop.isMaxAge(state)) {
                     return;
                  }

                  this.harvest(serverLevel, crop, state, pos);
                  return;
               }
            }
         }
      }
   }

   private void harvest(ServerLevel level, CropBlock crop, BlockState state, BlockPos pos) {
      List<ItemStack> drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos));
      if (this.wouldFit(drops)) {
         level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

         for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
               ItemStack leftover = this.getVehicleInventory().addItem(drop);
               if (!leftover.isEmpty()) {
                  Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, leftover);
               }
            }
         }

         level.gameEvent(GameEvent.BLOCK_DESTROY, pos, Context.of(this, state));
         level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.5F, 1.0F);
      }
   }

   private boolean wouldFit(List<ItemStack> drops) {
      SimpleContainer scratch = new SimpleContainer(this.getVehicleInventory().getContainerSize());

      for (int i = 0; i < scratch.getContainerSize(); i++) {
         scratch.setItem(i, this.getVehicleInventory().getItem(i).copy());
      }

      for (ItemStack drop : drops) {
         if (!drop.isEmpty()) {
            ItemStack leftover = scratch.addItem(drop.copy());
            if (!leftover.isEmpty()) {
               return false;
            }
         }
      }

      return true;
   }
}
