package com.mrh0.createaddition.blocks.liquid_blaze_burner;

import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.index.CALang;
import com.mrh0.createaddition.index.CARecipes;
import com.mrh0.createaddition.network.IObserveBlockEntity;
import com.mrh0.createaddition.network.ObservePacketPayload;
import com.mrh0.createaddition.network.TimeRemainingPacketPayload;
import com.mrh0.createaddition.recipe.FluidRecipeWrapper;
import com.mrh0.createaddition.recipe.liquid_burning.LiquidBurningRecipe;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import java.util.List;
import java.util.Optional;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

public class LiquidBlazeBurnerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, IObserveBlockEntity {
   public static int MAX_HEAT_CAPACITY = (Integer)CommonConfig.LIQUID_BLAZE_BURNER_MAX_HEAT_CAPACITY.get();
   protected LiquidBlazeBurnerBlockEntity.FuelType activeFuel;
   protected int remainingBurnTime;
   protected LerpedFloat headAnimation;
   protected LerpedFloat headAngle;
   protected boolean isCreative;
   protected boolean goggles;
   protected boolean hat;
   public final boolean stockKeeper = false;
   HeatLevel heatLevel;
   protected FluidTank tankInventory;
   private Optional<RecipeHolder<LiquidBurningRecipe>> recipeCache = Optional.empty();
   private Fluid lastFluid = null;
   public boolean first = true;

   public LiquidBlazeBurnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.activeFuel = LiquidBlazeBurnerBlockEntity.FuelType.NONE;
      this.remainingBurnTime = 0;
      this.headAnimation = LerpedFloat.linear();
      this.headAngle = LerpedFloat.angular();
      this.isCreative = false;
      this.goggles = false;
      this.headAngle
         .startWithValue((AngleHelper.horizontalAngle(state.getOptionalValue(LiquidBlazeBurnerBlock.FACING).orElse(Direction.SOUTH)) + 180.0F) % 360.0F);
      this.tankInventory = this.createInventory();
      this.heatLevel = this.getHeatLevelFromBlock();
   }

   public void addBehaviours(List<BlockEntityBehaviour> list) {
   }

   public HeatLevel getHeatLevelForRender() {
      return this.getHeatLevelFromBlock();
   }

   public static void registerCapability(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(FluidHandler.BLOCK, (BlockEntityType)CABlockEntities.LIQUID_BLAZE_BURNER.get(), (be, direction) -> be.tankInventory);
   }

   protected SmartFluidTank createInventory() {
      return new SmartFluidTank((Integer)CommonConfig.LIQUID_BLAZE_BURNER_MAX_LIQUID_CAPACITY.get(), this::onFluidStackChanged);
   }

   protected void onFluidStackChanged(FluidStack newFluidStack) {
      if (this.hasLevel()) {
         this.update(newFluidStack);
      }
   }

   private void update(FluidStack stack) {
      if (this.level != null) {
         if (!this.level.isClientSide()) {
            if (stack.getFluid() != this.lastFluid) {
               this.recipeCache = this.find(stack, this.level);
            }

            this.lastFluid = stack.getFluid();
         }
      }
   }

   public Optional<RecipeHolder<LiquidBurningRecipe>> find(@Nullable FluidStack stack, @Nullable Level level) {
      if (stack == null || level == null) {
         return Optional.empty();
      } else {
         return CARecipes.LIQUID_BURNING_TYPE.get() == null
            ? Optional.empty()
            : level.getRecipeManager().getRecipeFor(CARecipes.LIQUID_BURNING_TYPE.get(), new FluidRecipeWrapper(new FluidStack(stack.getFluid(), 1000)), level);
      }
   }

   public void burningTick() {
      if (this.level != null) {
         if (!this.level.isClientSide()) {
            if (this.first) {
               this.update(this.tankInventory.getFluid());
            }

            this.first = false;
            if (this.remainingBurnTime >= 1 || !this.recipeCache.isEmpty()) {
               if (this.tankInventory.getFluidAmount() >= 100) {
                  if (this.remainingBurnTime <= MAX_HEAT_CAPACITY) {
                     if (!this.recipeCache.isEmpty()) {
                        try {
                           LiquidBurningRecipe recipe = (LiquidBurningRecipe)this.recipeCache.get().value();
                           int burnTime = recipe.getBurnTime() / 10;
                           LiquidBlazeBurnerBlockEntity.FuelType fuelType = recipe.isSuperheated()
                              ? LiquidBlazeBurnerBlockEntity.FuelType.SPECIAL
                              : LiquidBlazeBurnerBlockEntity.FuelType.NORMAL;
                           this.remainingBurnTime = this.activeFuel == fuelType ? this.remainingBurnTime + burnTime : burnTime;
                           this.activeFuel = fuelType;
                        } catch (Exception e) {
                           e.printStackTrace();
                           return;
                        }

                        this.tankInventory.drain(100, FluidAction.EXECUTE);
                        HeatLevel prev = this.heatLevel;
                        this.playSound();
                        this.updateBlockState();
                        if (prev != this.heatLevel) {
                           this.level
                              .playSound(
                                 null,
                                 this.worldPosition,
                                 SoundEvents.BLAZE_AMBIENT,
                                 SoundSource.BLOCKS,
                                 0.125F + this.level.random.nextFloat() * 0.125F,
                                 1.15F - this.level.random.nextFloat() * 0.25F
                              );
                           this.spawnParticleBurst(this.activeFuel == LiquidBlazeBurnerBlockEntity.FuelType.SPECIAL);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public LiquidBlazeBurnerBlockEntity.FuelType getActiveFuel() {
      return this.activeFuel;
   }

   public int getRemainingBurnTime() {
      return this.remainingBurnTime;
   }

   public boolean isCreative() {
      return this.isCreative;
   }

   public void tick() {
      super.tick();
      if (this.level != null) {
         if (this.level.isClientSide) {
            this.tickAnimation();
            if (!this.isVirtual()) {
               this.spawnParticles(this.getHeatLevelForRender(), 1.0);
            }
         } else {
            this.burningTick();
            if (!this.isCreative) {
               if (this.remainingBurnTime > 0) {
                  this.remainingBurnTime--;
               }

               if (this.remainingBurnTime <= 0) {
                  if (this.activeFuel == LiquidBlazeBurnerBlockEntity.FuelType.SPECIAL) {
                     this.activeFuel = LiquidBlazeBurnerBlockEntity.FuelType.NORMAL;
                     this.remainingBurnTime = MAX_HEAT_CAPACITY / 2;
                  } else {
                     this.activeFuel = LiquidBlazeBurnerBlockEntity.FuelType.NONE;
                  }

                  this.updateBlockState();
               }
            }
         }
      }
   }

   public void lazyTick() {
      super.lazyTick();
   }

   @OnlyIn(Dist.CLIENT)
   void tickAnimation() {
      HeatLevel serverHeatLevel = this.getHeatLevelForRender();
      boolean active = serverHeatLevel.isAtLeast(HeatLevel.FADING) && this.isValidBlockAbove();
      if (!active) {
         float target = 0.0F;
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null && !player.isInvisible()) {
            double x;
            double z;
            if (this.isVirtual()) {
               x = -4.0;
               z = -10.0;
            } else {
               x = player.getX();
               z = player.getZ();
            }

            double dx = x - (this.getBlockPos().getX() + 0.5);
            double dz = z - (this.getBlockPos().getZ() + 0.5);
            target = AngleHelper.deg(-Mth.atan2(dz, dx)) - 90.0F;
         }

         target = this.headAngle.getValue() + AngleHelper.getShortestAngleDiff(this.headAngle.getValue(), target);
         this.headAngle.chase(target, 0.25, Chaser.exp(5.0));
         this.headAngle.tickChaser();
      } else {
         this.headAngle
            .chase(
               (AngleHelper.horizontalAngle(this.getBlockState().getOptionalValue(LiquidBlazeBurnerBlock.FACING).orElse(Direction.SOUTH)) + 180.0F) % 360.0F,
               0.125,
               Chaser.EXP
            );
         this.headAngle.tickChaser();
      }

      this.headAnimation.chase(active ? 1.0 : 0.0, 0.25, Chaser.exp(0.25));
      this.headAnimation.tickChaser();
   }

   public void write(CompoundTag tag, Provider registries, boolean clientPacket) {
      if (!this.isCreative) {
         tag.putInt("fuelLevel", this.activeFuel.ordinal());
         tag.putInt("burnTimeRemaining", this.remainingBurnTime);
      } else {
         tag.putBoolean("isCreative", true);
      }

      if (this.goggles) {
         tag.putBoolean("Goggles", true);
      }

      if (this.hat) {
         tag.putBoolean("TrainHat", true);
      }

      tag.put("TankContent", this.tankInventory.writeToNBT(registries, new CompoundTag()));
      super.write(tag, registries, clientPacket);
   }

   protected void read(CompoundTag tag, Provider registries, boolean clientPacket) {
      this.activeFuel = LiquidBlazeBurnerBlockEntity.FuelType.values()[tag.getInt("fuelLevel")];
      this.remainingBurnTime = tag.getInt("burnTimeRemaining");
      this.isCreative = tag.getBoolean("isCreative");
      this.goggles = tag.contains("Goggles");
      this.hat = tag.contains("TrainHat");
      this.tankInventory.readFromNBT(registries, tag.getCompound("TankContent"));
      super.read(tag, registries, clientPacket);
   }

   public HeatLevel getHeatLevelFromBlock() {
      return LiquidBlazeBurnerBlock.getHeatLevelOf(this.getBlockState());
   }

   public void updateBlockState() {
      this.setBlockHeat(this.getHeatLevelFromFuelType(this.activeFuel));
   }

   protected void setBlockHeat(HeatLevel heat) {
      if (this.level != null) {
         if (this.heatLevel != heat) {
            this.heatLevel = heat;
            this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, heat));
            this.notifyUpdate();
         }
      }
   }

   protected FluidActionResult tryEmptyFluidContainer(ItemStack itemStack, boolean simulate) {
      if (!this.isCreative && this.level != null) {
         ItemStack container = itemStack.copyWithCount(1);
         IFluidHandlerItem itemHandler = (IFluidHandlerItem)container.getCapability(FluidHandler.ITEM);
         if (itemHandler == null) {
            return FluidActionResult.FAILURE;
         }

         FluidStack contained = itemHandler.drain(Integer.MAX_VALUE, FluidAction.SIMULATE);
         if (!contained.isEmpty() && !this.find(contained, this.level).isEmpty()) {
            int accepted = this.tankInventory.fill(contained, FluidAction.SIMULATE);
            if (accepted <= 0) {
               return FluidActionResult.FAILURE;
            }

            FluidStack drained = itemHandler.drain(contained.copyWithAmount(accepted), FluidAction.EXECUTE);
            if (drained.isEmpty()) {
               return FluidActionResult.FAILURE;
            }

            if (!simulate && !this.level.isClientSide) {
               this.tankInventory.fill(drained, FluidAction.EXECUTE);
               this.level
                  .playSound(
                     null,
                     this.getBlockPos(),
                     SoundEvents.BUCKET_EMPTY,
                     SoundSource.BLOCKS,
                     0.125F + this.level.random.nextFloat() * 0.125F,
                     0.75F - this.level.random.nextFloat() * 0.25F
                  );
            }

            return new FluidActionResult(itemHandler.getContainer());
         } else {
            return FluidActionResult.FAILURE;
         }
      } else {
         return FluidActionResult.FAILURE;
      }
   }

   protected boolean tryUpdateFuel(ItemStack itemStack, boolean forceOverflow, boolean simulate) {
      if (this.isCreative) {
         return false;
      }

      LiquidBlazeBurnerBlockEntity.FuelType newFuel = LiquidBlazeBurnerBlockEntity.FuelType.NONE;
      int newBurnTime;
      if (AllItemTags.BLAZE_BURNER_FUEL_SPECIAL.matches(itemStack)) {
         newBurnTime = 3200;
         newFuel = LiquidBlazeBurnerBlockEntity.FuelType.SPECIAL;
      } else {
         newBurnTime = itemStack.getBurnTime(null);
         if (newBurnTime > 0) {
            newFuel = LiquidBlazeBurnerBlockEntity.FuelType.NORMAL;
         } else if (AllItemTags.BLAZE_BURNER_FUEL_REGULAR.matches(itemStack)) {
            newBurnTime = 1600;
            newFuel = LiquidBlazeBurnerBlockEntity.FuelType.NORMAL;
         }
      }

      if (newFuel == LiquidBlazeBurnerBlockEntity.FuelType.NONE) {
         return false;
      }

      if (newFuel.ordinal() < this.activeFuel.ordinal()) {
         return false;
      }

      if (this.activeFuel == LiquidBlazeBurnerBlockEntity.FuelType.SPECIAL && this.remainingBurnTime > 20) {
         return false;
      }

      if (newFuel == this.activeFuel) {
         if (this.remainingBurnTime + newBurnTime > MAX_HEAT_CAPACITY && !forceOverflow) {
            return false;
         }

         newBurnTime = Mth.clamp(this.remainingBurnTime + newBurnTime, 0, MAX_HEAT_CAPACITY);
      }

      if (simulate) {
         return true;
      }

      this.activeFuel = newFuel;
      this.remainingBurnTime = newBurnTime;
      if (this.level == null) {
         return false;
      }

      if (this.level.isClientSide) {
         this.spawnParticleBurst(this.activeFuel == LiquidBlazeBurnerBlockEntity.FuelType.SPECIAL);
         return true;
      }

      HeatLevel prev = this.heatLevel;
      this.playSound();
      this.updateBlockState();
      if (prev != this.heatLevel) {
         this.level
            .playSound(
               null,
               this.worldPosition,
               SoundEvents.BLAZE_AMBIENT,
               SoundSource.BLOCKS,
               0.125F + this.level.random.nextFloat() * 0.125F,
               1.15F - this.level.random.nextFloat() * 0.25F
            );
      }

      return true;
   }

   protected void applyCreativeFuel() {
      this.activeFuel = LiquidBlazeBurnerBlockEntity.FuelType.NONE;
      this.remainingBurnTime = 0;
      this.isCreative = true;
      HeatLevel next = this.heatLevel.nextActiveLevel();
      if (this.level.isClientSide) {
         this.spawnParticleBurst(next.isAtLeast(HeatLevel.SEETHING));
      } else {
         this.playSound();
         if (next == HeatLevel.FADING) {
            next = next.nextActiveLevel();
         }

         this.setBlockHeat(next);
      }
   }

   public boolean isCreativeFuel(ItemStack stack) {
      return AllItems.CREATIVE_BLAZE_CAKE.isIn(stack);
   }

   public boolean isValidBlockAbove() {
      BlockState blockState = this.level.getBlockState(this.worldPosition.above());
      return AllBlocks.BASIN.has(blockState) || blockState.getBlock() instanceof FluidTankBlock;
   }

   protected void playSound() {
      this.level
         .playSound(
            null,
            this.worldPosition,
            SoundEvents.BLAZE_SHOOT,
            SoundSource.BLOCKS,
            0.125F + this.level.random.nextFloat() * 0.125F,
            0.75F - this.level.random.nextFloat() * 0.25F
         );
   }

   protected HeatLevel getHeatLevelFromFuelType(LiquidBlazeBurnerBlockEntity.FuelType fuel) {
      HeatLevel level = HeatLevel.SMOULDERING;

      return switch (this.activeFuel) {
         case NORMAL -> {
            boolean lowPercent = (double)this.remainingBurnTime / MAX_HEAT_CAPACITY < 0.0125;
            yield lowPercent ? HeatLevel.FADING : HeatLevel.KINDLED;
         }
         case SPECIAL -> HeatLevel.SEETHING;
      };
   }

   protected void spawnParticles(HeatLevel heatLevel, double burstMult) {
      if (this.level != null) {
         if (heatLevel != HeatLevel.NONE) {
            RandomSource r = this.level.getRandom();
            Vec3 c = VecHelper.getCenterOf(this.worldPosition);
            Vec3 v = c.add(VecHelper.offsetRandomly(Vec3.ZERO, r, 0.125F).multiply(1.0, 0.0, 1.0));
            if (r.nextInt(3) == 0) {
               this.level.addParticle(ParticleTypes.LARGE_SMOKE, v.x, v.y, v.z, 0.0, 0.0, 0.0);
            }

            if (r.nextInt(2) == 0) {
               boolean empty = this.level.getBlockState(this.worldPosition.above()).getCollisionShape(this.level, this.worldPosition.above()).isEmpty();
               double yMotion = empty ? 0.0625 : r.nextDouble() * 0.0125F;
               Vec3 v2 = c.add(
                     VecHelper.offsetRandomly(Vec3.ZERO, r, 0.5F).multiply(1.0, 0.25, 1.0).normalize().scale((empty ? 0.25 : 0.5) + r.nextDouble() * 0.125)
                  )
                  .add(0.0, 0.5, 0.0);
               if (heatLevel.isAtLeast(HeatLevel.SEETHING)) {
                  this.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, v2.x, v2.y, v2.z, 0.0, yMotion, 0.0);
               } else if (heatLevel.isAtLeast(HeatLevel.FADING)) {
                  this.level.addParticle(ParticleTypes.FLAME, v2.x, v2.y, v2.z, 0.0, yMotion, 0.0);
               }
            }
         }
      }
   }

   public void spawnParticleBurst(boolean soulFlame) {
      Vec3 c = VecHelper.getCenterOf(this.worldPosition);
      RandomSource r = this.level.random;

      for (int i = 0; i < 20; i++) {
         Vec3 offset = VecHelper.offsetRandomly(Vec3.ZERO, r, 0.5F).multiply(1.0, 0.25, 1.0).normalize();
         Vec3 v = c.add(offset.scale(0.5 + r.nextDouble() * 0.125)).add(0.0, 0.125, 0.0);
         Vec3 m = offset.scale(0.03125);
         this.level.addParticle(soulFlame ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, v.x, v.y, v.z, m.x, m.y, m.z);
      }
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      if (this.level == null) {
         return false;
      }

      ObservePacketPayload.send(this.worldPosition, 0);
      this.containedFluidTooltip(tooltip, isPlayerSneaking, (IFluidHandler)this.level.getCapability(FluidHandler.BLOCK, this.getBlockPos(), null));
      if (TimeRemainingPacketPayload.clientTimeRemaining > 20) {
         CALang.builder()
            .add(
               Component.literal(" ")
                  .append(Component.translatable("createaddition.tooltip.liquid_burning.time_remaining").withStyle(ChatFormatting.GRAY))
                  .append(Component.literal(" " + Util.formatTime(TimeRemainingPacketPayload.clientTimeRemaining)).withStyle(ChatFormatting.AQUA))
            )
            .forGoggles(tooltip);
      }

      return true;
   }

   @Override
   public void onObserved(ServerPlayer player, ObservePacketPayload pack) {
      TimeRemainingPacketPayload.send(this.remainingBurnTime, player);
   }

   public enum FuelType {
      NONE,
      NORMAL,
      SPECIAL;
   }
}
