package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.mines.BouncingBettyBlock;
import net.geforcemods.securitycraft.blocks.mines.IMSBlock;
import net.geforcemods.securitycraft.entity.IMSBomb;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.TargetingMode;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;

public class IMSBlockEntity extends CustomizableBlockEntity implements ITickingBlockEntity {
   private Option.IntOption range = new Option.IntOption("range", 15, 1, 30, 1);
   private Option.DisabledOption disabled = new Option.DisabledOption(false);
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private Option.TargetingModeOption targetingMode = new Option.TargetingModeOption(TargetingMode.PLAYERS_AND_MOBS);
   private Option.RespectInvisibilityOption respectInvisibility = new Option.RespectInvisibilityOption();
   private int bombsRemaining = 4;
   private boolean updateBombCount = false;
   private int attackTime = this.getAttackInterval();

   public IMSBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.IMS_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (!level.isClientSide && this.updateBombCount) {
         int mineCount = (Integer)state.getValue(IMSBlock.MINES);
         if (mineCount != this.bombsRemaining) {
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(IMSBlock.MINES, this.bombsRemaining));
         }

         if (this.bombsRemaining < 4) {
            BlockEntity be = level.getBlockEntity(pos.below());
            if (be != null) {
               IItemHandler handler = (IItemHandler)level.getCapability(ItemHandler.BLOCK, pos, be.getBlockState(), be, Direction.UP);
               if (handler != null) {
                  for (int i = 0; i < handler.getSlots(); i++) {
                     if (handler.getStackInSlot(i).getItem() == ((BouncingBettyBlock)SCContent.BOUNCING_BETTY.get()).asItem()) {
                        handler.extractItem(i, 1, false);
                        this.bombsRemaining++;
                        return;
                     }
                  }
               }
            }
         } else {
            this.updateBombCount = false;
         }
      }

      if (!this.isDisabled() && this.attackTime-- == 0) {
         this.attackTime = this.getAttackInterval();
         this.launchMine(level, pos);
      }
   }

   private void launchMine(Level level, BlockPos pos) {
      if (this.bombsRemaining > 0) {
         AABB area = new AABB(pos).inflate(((Integer)this.range.get()).intValue());
         TargetingMode mode = this.getTargetingMode();
         level.getEntitiesOfClass(
               LivingEntity.class,
               area,
               e -> (e instanceof Player || e instanceof Monster) && mode.canAttackEntity(e, this, this.respectInvisibility::isConsideredInvisible)
            )
            .stream()
            .findFirst()
            .ifPresent(
               e -> {
                  double addToX = this.bombsRemaining != 4 && this.bombsRemaining != 3 ? 0.0 : 0.84375;
                  double addToZ = this.bombsRemaining != 4 && this.bombsRemaining != 2 ? 0.0 : 0.84375;
                  int launchHeight = this.getLaunchHeight();
                  double accelerationX = e.getX() - pos.getX();
                  double accelerationY = e.getBoundingBox().minY + e.getBbHeight() / 2.0F - pos.getY() - launchHeight;
                  double accelerationZ = e.getZ() - pos.getZ();
                  if (!level.isClientSide) {
                     level.addFreshEntity(
                        new IMSBomb(
                           level,
                           pos.getX() + addToX,
                           pos.getY(),
                           pos.getZ() + addToZ,
                           new Vec3(accelerationX, accelerationY, accelerationZ),
                           launchHeight,
                           this
                        )
                     );
                     level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F);
                  }

                  this.bombsRemaining--;
                  this.updateBombCount = true;
                  this.setChanged();
               }
            );
      }
   }

   private int getLaunchHeight() {
      int height;
      for (height = 1; height <= 9; height++) {
         BlockState state = this.getLevel().getBlockState(this.getBlockPos().above(height));
         if (state != null && !state.isAir()) {
            break;
         }
      }

      return height;
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      tag.putInt("bombsRemaining", this.bombsRemaining);
      tag.putBoolean("updateBombCount", this.updateBombCount);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.bombsRemaining = tag.getInt("bombsRemaining");
      this.updateBombCount = tag.getBoolean("updateBombCount");
      if (tag.contains("targetingOption")) {
         this.targetingMode.setValue(TargetingMode.values()[tag.getInt("targetingOption")]);
      }
   }

   public void setBombsRemaining(int bombsRemaining) {
      this.bombsRemaining = bombsRemaining;
      this.setChanged();
   }

   public TargetingMode getTargetingMode() {
      return (TargetingMode)this.targetingMode.get();
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST, ModuleType.SPEED};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.range, this.disabled, this.ignoreOwner, this.targetingMode, this.respectInvisibility};
   }

   public int getAttackInterval() {
      return this.isModuleEnabled(ModuleType.SPEED) ? 40 : 80;
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }
}
