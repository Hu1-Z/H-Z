package frontline.combat.fcp.entity.vehicle.JohnDeere;

import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import frontline.combat.fcp.entity.vehicle.Trailers.AbstractTrailerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class SeederEntity extends AbstractTrailerEntity {
   private static final int SEED_CAPACITY = 30600;
   private static final int INVENTORY_SIZE = 478;
   private static final double ROW_HALF_WIDTH = 9.0;
   private static final double ROW_SPACING = 1.0;
   private static final double ROW_LOCAL_Z = -4.0;
   private static final int SEARCH_DEPTH = 3;
   private static final int SEARCH_UP = 2;
   private static final double PLANT_STEP = 0.5;
   private static final int MAX_STEPS = 8;
   private static final double TELEPORT_DISTANCE = 12.0;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private double lastSeedX = Double.NaN;
   private double lastSeedZ = Double.NaN;

   public SeederEntity(EntityType<SeederEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected double renderCullPadding() {
      return 10.0;
   }

   @Override
   public int inventorySize() {
      return 478;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.BULK;
   }

   @Override
   public int bulkChannels() {
      return 1;
   }

   @Override
   public boolean canStoreItem(ItemStack stack) {
      return isPlantableOnFarmland(this.level(), stack);
   }

   private static boolean isCrop(Block block) {
      return block instanceof CropBlock || block instanceof StemBlock;
   }

   public static boolean isPlantableOnFarmland(BlockGetter level, ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      } else if (stack.getItem() instanceof BlockItem blockItem) {
         Block block = blockItem.getBlock();
         return isCrop(block);
      } else {
         return false;
      }
   }

   public void registerControllers(ControllerRegistrar reg) {
      reg.add(new AnimationController(this, "base", 0, state -> PlayState.STOP));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @Override
   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide()) {
         if (!this.towedForWork()) {
            this.lastSeedX = Double.NaN;
            this.lastSeedZ = Double.NaN;
         } else if (Double.isNaN(this.lastSeedX)) {
            this.lastSeedX = this.getX();
            this.lastSeedZ = this.getZ();
         } else {
            double dx = this.getX() - this.lastSeedX;
            double dz = this.getZ() - this.lastSeedZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 12.0) {
               this.lastSeedX = this.getX();
               this.lastSeedZ = this.getZ();
            } else if (!(dist < 0.5)) {
               int steps = (int)Math.min(8.0, Math.ceil(dist / 0.5));

               for (int s = 1; s <= steps; s++) {
                  double t = (double)s / steps;
                  this.plantRow(this.lastSeedX + dx * t, this.lastSeedZ + dz * t);
               }

               this.lastSeedX = this.getX();
               this.lastSeedZ = this.getZ();
            }
         }
      }
   }

   private void plantRow(double cx, double cz) {
      int count = (int)Math.floor(18.0) + 1;

      for (int i = 0; i < count; i++) {
         double lx = -9.0 + i * 1.0;
         Vec3 off = this.rotateBodyLocal(lx, 0.0, -4.0);
         this.plantAt(cx + off.x, this.getY() + off.y, cz + off.z);
      }
   }

   private void plantAt(double wx, double wy, double wz) {
      Level level = this.level();
      BlockPos base = BlockPos.containing(wx, wy, wz);
      if (level.hasChunkAt(base)) {
         for (int dy = 2; dy >= -3; dy--) {
            BlockPos soil = base.offset(0, dy, 0);
            BlockState soilState = level.getBlockState(soil);
            if (soilState.is(Blocks.FARMLAND)) {
               BlockPos cropPos = soil.above();
               if (!level.getBlockState(cropPos).isAir()) {
                  return;
               }

               this.tryPlant(soilState, soil, cropPos);
               return;
            }
         }
      }
   }

   private boolean tryPlant(BlockState soilState, BlockPos soil, BlockPos cropPos) {
      Level level = this.level();
      SimpleContainer inventory = this.getVehicleInventory();

      for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            if (isCrop(block)) {
               BlockState crop = block.defaultBlockState();
               if (crop.canSurvive(level, cropPos)) {
                  level.setBlock(cropPos, crop, 3);
                  level.gameEvent(GameEvent.BLOCK_PLACE, cropPos, Context.of(this, crop));
                  level.playSound(null, cropPos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.5F, 1.0F);
                  stack.shrink(1);
                  if (stack.isEmpty()) {
                     inventory.setItem(slot, ItemStack.EMPTY);
                  }

                  inventory.setChanged();
                  return true;
               }
            }
         }
      }

      return false;
   }
}
