package com.railwayteam.railways.content.fuel.tank;

import com.railwayteam.railways.content.fuel.LiquidFuelTrainHandler;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.advancement.CreateAdvancement;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer.Fluid;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.infrastructure.config.AllConfigs;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class FuelTankBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, Fluid {
   private static final int MAX_SIZE = 3;
   protected boolean forceFluidLevelUpdate;
   protected FuelTankBlockEntity.FuelFluidHandler tankInventory = this.createInventory();
   protected BlockPos controller;
   protected BlockPos lastKnownPos;
   protected boolean updateConnectivity;
   protected boolean updateCapability;
   protected boolean window;
   protected int luminosity;
   protected int width;
   protected int height;
   private static final int SYNC_RATE = 8;
   protected int syncCooldown;
   protected boolean queuedSync;
   private LerpedFloat fluidLevel;

   public FuelTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.forceFluidLevelUpdate = true;
      this.updateConnectivity = false;
      this.updateCapability = false;
      this.window = true;
      this.height = 1;
      this.width = 1;
      this.refreshCapability();
   }

   protected FuelTankBlockEntity.FuelFluidHandler createInventory() {
      return new FuelTankBlockEntity.FuelFluidHandler(getCapacityMultiplier(), this::onFluidStackChanged);
   }

   protected void updateConnectivity() {
      this.updateConnectivity = false;
      if (!this.level.isClientSide) {
         if (this.isController()) {
            ConnectivityHandler.formMulti(this);
         }
      }
   }

   public void tick() {
      super.tick();
      if (this.syncCooldown > 0) {
         this.syncCooldown--;
         if (this.syncCooldown == 0 && this.queuedSync) {
            this.sendData();
         }
      }

      if (this.lastKnownPos == null) {
         this.lastKnownPos = this.getBlockPos();
      } else if (!this.lastKnownPos.equals(this.worldPosition) && this.worldPosition != null) {
         this.onPositionChanged();
         return;
      }

      if (this.updateCapability) {
         this.updateCapability = false;
         this.refreshCapability();
      }

      if (this.updateConnectivity) {
         this.updateConnectivity();
      }

      if (this.fluidLevel != null) {
         this.fluidLevel.tickChaser();
      }
   }

   public BlockPos getLastKnownPos() {
      return this.lastKnownPos;
   }

   public boolean isController() {
      return this.controller == null
         || this.worldPosition.getX() == this.controller.getX()
            && this.worldPosition.getY() == this.controller.getY()
            && this.worldPosition.getZ() == this.controller.getZ();
   }

   public void initialize() {
      super.initialize();
      this.sendData();
      if (this.level.isClientSide) {
         this.invalidateRenderBoundingBox();
      }
   }

   private void onPositionChanged() {
      this.removeController(true);
      this.lastKnownPos = this.worldPosition;
   }

   protected void onFluidStackChanged(FluidStack newFluidStack) {
      if (this.hasLevel()) {
         FluidType attributes = newFluidStack.getFluid().getFluidType();
         int luminosity = (int)(attributes.getLightLevel(newFluidStack) / 1.2F);
         boolean reversed = attributes.isLighterThanAir();
         int maxY = (int)(this.getFillState() * this.height + 1.0F);

         for (int yOffset = 0; yOffset < this.height; yOffset++) {
            boolean isBright = reversed ? this.height - yOffset <= maxY : yOffset < maxY;
            int actualLuminosity = isBright ? luminosity : (luminosity > 0 ? 1 : 0);

            for (int xOffset = 0; xOffset < this.width; xOffset++) {
               for (int zOffset = 0; zOffset < this.width; zOffset++) {
                  BlockPos pos = this.worldPosition.offset(xOffset, yOffset, zOffset);
                  FuelTankBlockEntity tankAt = (FuelTankBlockEntity)ConnectivityHandler.partAt(this.getType(), this.level, pos);
                  if (tankAt != null) {
                     this.level.updateNeighbourForOutputSignal(pos, tankAt.getBlockState().getBlock());
                     if (tankAt.luminosity != actualLuminosity) {
                        tankAt.setLuminosity(actualLuminosity);
                     }
                  }
               }
            }
         }

         if (!this.level.isClientSide) {
            this.setChanged();
            this.sendData();
         }

         if (this.isVirtual()) {
            if (this.fluidLevel == null) {
               this.fluidLevel = LerpedFloat.linear().startWithValue(this.getFillState());
            }

            this.fluidLevel.chase(this.getFillState(), 0.5, Chaser.EXP);
         }
      }
   }

   protected void setLuminosity(int luminosity) {
      if (!this.level.isClientSide) {
         if (this.luminosity != luminosity) {
            this.luminosity = luminosity;
            this.sendData();
         }
      }
   }

   public FuelTankBlockEntity getControllerBE() {
      if (this.isController()) {
         return this;
      }

      BlockEntity blockEntity = this.level.getBlockEntity(this.controller);
      return blockEntity instanceof FuelTankBlockEntity ? (FuelTankBlockEntity)blockEntity : null;
   }

   public void applyFluidTankSize(int blocks) {
      this.tankInventory.setCapacity(blocks * getCapacityMultiplier());
      int overflow = this.tankInventory.getFluidAmount() - this.tankInventory.getCapacity();
      if (overflow > 0) {
         this.tankInventory.drain(overflow, FluidAction.EXECUTE);
      }

      this.forceFluidLevelUpdate = true;
   }

   public void removeController(boolean keepFluids) {
      if (!this.level.isClientSide) {
         this.updateConnectivity = true;
         if (!keepFluids) {
            this.applyFluidTankSize(1);
         }

         this.controller = null;
         this.width = 1;
         this.height = 1;
         this.onFluidStackChanged(this.tankInventory.getFluid());
         BlockState state = this.getBlockState();
         if (FuelTankBlock.isTank(state)) {
            state = (BlockState)state.setValue(FuelTankBlock.BOTTOM, true);
            state = (BlockState)state.setValue(FuelTankBlock.TOP, true);
            state = (BlockState)state.setValue(FuelTankBlock.SHAPE, this.window ? FuelTankBlock.Shape.WINDOW : FuelTankBlock.Shape.PLAIN);
            this.getLevel().setBlock(this.worldPosition, state, 22);
         }

         this.refreshCapability();
         this.setChanged();
         this.sendData();
      }
   }

   public void toggleWindows() {
      FuelTankBlockEntity be = this.getControllerBE();
      if (be != null) {
         be.setWindows(!be.window);
      }
   }

   public void sendDataImmediately() {
      this.syncCooldown = 0;
      this.queuedSync = false;
      this.sendData();
   }

   public void sendData() {
      if (this.syncCooldown > 0) {
         this.queuedSync = true;
      } else {
         super.sendData();
         this.queuedSync = false;
         this.syncCooldown = 8;
      }
   }

   public void setWindows(boolean window) {
      this.window = window;

      for (int yOffset = 0; yOffset < this.height; yOffset++) {
         for (int xOffset = 0; xOffset < this.width; xOffset++) {
            for (int zOffset = 0; zOffset < this.width; zOffset++) {
               BlockPos pos = this.worldPosition.offset(xOffset, yOffset, zOffset);
               BlockState blockState = this.level.getBlockState(pos);
               if (FuelTankBlock.isTank(blockState)) {
                  FuelTankBlock.Shape shape = FuelTankBlock.Shape.PLAIN;
                  if (window) {
                     if (this.width == 1) {
                        shape = FuelTankBlock.Shape.WINDOW;
                     }

                     if (this.width == 2) {
                        shape = xOffset == 0
                           ? (zOffset == 0 ? FuelTankBlock.Shape.WINDOW_NW : FuelTankBlock.Shape.WINDOW_SW)
                           : (zOffset == 0 ? FuelTankBlock.Shape.WINDOW_NE : FuelTankBlock.Shape.WINDOW_SE);
                     }

                     if (this.width == 3 && Math.abs(Math.abs(xOffset) - Math.abs(zOffset)) == 1) {
                        shape = FuelTankBlock.Shape.WINDOW;
                     }
                  }

                  this.level.setBlock(pos, (BlockState)blockState.setValue(FuelTankBlock.SHAPE, shape), 22);
                  this.level.getChunkSource().getLightEngine().checkBlock(pos);
               }
            }
         }
      }
   }

   public void setController(BlockPos controller) {
      if (!this.level.isClientSide || this.isVirtual()) {
         if (!controller.equals(this.controller)) {
            this.controller = controller;
            this.refreshCapability();
            this.setChanged();
            this.sendData();
         }
      }
   }

   private void refreshCapability() {
      if (this.level != null) {
         this.invalidateAllPartsCapabilities();
      }
   }

   private IFluidHandler handlerForCapability() {
      return (IFluidHandler)(this.isController()
         ? this.tankInventory
         : (this.getControllerBE() != null ? this.getControllerBE().handlerForCapability() : new FluidTank(0)));
   }

   public BlockPos getController() {
      return this.isController() ? this.worldPosition : this.controller;
   }

   protected AABB createRenderBoundingBox() {
      return this.isController()
         ? super.createRenderBoundingBox().expandTowards(this.width - 1, this.height - 1, this.width - 1)
         : super.createRenderBoundingBox();
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      FuelTankBlockEntity controllerBE = this.getControllerBE();
      return controllerBE == null ? false : this.containedFluidTooltip(tooltip, isPlayerSneaking, controllerBE.getFluidHandler(null));
   }

   protected void read(CompoundTag compound, Provider provider, boolean clientPacket) {
      super.read(compound, provider, clientPacket);
      BlockPos controllerBefore = this.controller;
      int prevSize = this.width;
      int prevHeight = this.height;
      int prevLum = this.luminosity;
      this.updateConnectivity = compound.contains("Uninitialized");
      this.luminosity = compound.getInt("Luminosity");
      this.controller = null;
      this.lastKnownPos = null;
      if (compound.contains("LastKnownPos")) {
         this.lastKnownPos = (BlockPos)NbtUtils.readBlockPos(compound, "LastKnownPos").orElse(null);
      }

      if (compound.contains("Controller")) {
         this.controller = (BlockPos)NbtUtils.readBlockPos(compound, "Controller").orElse(null);
      }

      if (this.isController()) {
         this.window = compound.getBoolean("Window");
         this.width = compound.getInt("Size");
         this.height = compound.getInt("Height");
         this.tankInventory.setCapacity(this.getTotalTankSize() * getCapacityMultiplier());
         this.tankInventory.readFromNBT(provider, compound.getCompound("TankContent"));
         if (this.tankInventory.getSpace() < 0) {
            this.tankInventory.drain(-this.tankInventory.getSpace(), FluidAction.EXECUTE);
         }
      }

      if (compound.contains("ForceFluidLevel") || this.fluidLevel == null) {
         this.fluidLevel = LerpedFloat.linear().startWithValue(this.getFillState());
      }

      this.updateCapability = true;
      if (clientPacket) {
         boolean changeOfController = !Objects.equals(controllerBefore, this.controller);
         if (changeOfController || prevSize != this.width || prevHeight != this.height) {
            if (this.hasLevel()) {
               this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 16);
            }

            if (this.isController()) {
               this.tankInventory.setCapacity(getCapacityMultiplier() * this.getTotalTankSize());
            }

            this.invalidateRenderBoundingBox();
         }

         if (this.isController()) {
            float fillState = this.getFillState();
            if (compound.contains("ForceFluidLevel") || this.fluidLevel == null) {
               this.fluidLevel = LerpedFloat.linear().startWithValue(fillState);
            }

            this.fluidLevel.chase(fillState, 0.5, Chaser.EXP);
         }

         if (this.luminosity != prevLum && this.hasLevel()) {
            this.level.getChunkSource().getLightEngine().checkBlock(this.worldPosition);
         }

         if (compound.contains("LazySync")) {
            this.fluidLevel.chase(this.fluidLevel.getChaseTarget(), 0.125, Chaser.EXP);
         }
      }
   }

   public float getFillState() {
      return (float)this.tankInventory.getFluidAmount() / this.tankInventory.getCapacity();
   }

   public void write(CompoundTag compound, Provider provider, boolean clientPacket) {
      if (this.updateConnectivity) {
         compound.putBoolean("Uninitialized", true);
      }

      if (this.lastKnownPos != null) {
         compound.put("LastKnownPos", NbtUtils.writeBlockPos(this.lastKnownPos));
      }

      if (!this.isController()) {
         compound.put("Controller", NbtUtils.writeBlockPos(this.controller));
      }

      if (this.isController()) {
         compound.putBoolean("Window", this.window);
         compound.put("TankContent", this.tankInventory.writeToNBT(provider, new CompoundTag()));
         compound.putInt("Size", this.width);
         compound.putInt("Height", this.height);
      }

      compound.putInt("Luminosity", this.luminosity);
      super.write(compound, provider, clientPacket);
      if (clientPacket) {
         if (this.forceFluidLevelUpdate) {
            compound.putBoolean("ForceFluidLevel", true);
         }

         if (this.queuedSync) {
            compound.putBoolean("LazySync", true);
         }

         this.forceFluidLevelUpdate = false;
      }
   }

   public void invalidate() {
      super.invalidate();
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      this.registerAwardables(behaviours, new CreateAdvancement[]{AllAdvancements.STEAM_ENGINE_MAXED, AllAdvancements.PIPE_ORGAN});
   }

   public FluidTank getTankInventory() {
      return this.tankInventory;
   }

   public int getTotalTankSize() {
      return this.width * this.width * this.height;
   }

   public static int getMaxSize() {
      return 3;
   }

   public static int getCapacityMultiplier() {
      return (Integer)AllConfigs.server().fluids.fluidTankCapacity.get() * 1000;
   }

   public static int getMaxHeight() {
      return (Integer)AllConfigs.server().fluids.fluidTankMaxHeight.get();
   }

   public LerpedFloat getFluidLevel() {
      return this.fluidLevel;
   }

   public void setFluidLevel(LerpedFloat fluidLevel) {
      this.fluidLevel = fluidLevel;
   }

   public void preventConnectivityUpdate() {
      this.updateConnectivity = false;
   }

   public void notifyMultiUpdated() {
      BlockState state = this.getBlockState();
      if (FuelTankBlock.isTank(state)) {
         state = (BlockState)state.setValue(FuelTankBlock.BOTTOM, this.getController().getY() == this.getBlockPos().getY());
         state = (BlockState)state.setValue(FuelTankBlock.TOP, this.getController().getY() + this.height - 1 == this.getBlockPos().getY());
         this.level.setBlock(this.getBlockPos(), state, 6);
      }

      if (this.isController()) {
         this.setWindows(this.window);
      }

      this.onFluidStackChanged(this.tankInventory.getFluid());
      this.setChanged();
   }

   public void setExtraData(@Nullable Object data) {
      if (data instanceof Boolean) {
         this.window = (Boolean)data;
      }
   }

   @Nullable
   public Object getExtraData() {
      return this.window;
   }

   public Object modifyExtraData(Object data) {
      return data instanceof Boolean windows ? windows | this.window : data;
   }

   public Axis getMainConnectionAxis() {
      return Axis.Y;
   }

   public int getMaxLength(Axis longAxis, int width) {
      return longAxis == Axis.Y ? getMaxHeight() : this.getMaxWidth();
   }

   public int getMaxWidth() {
      return 3;
   }

   public int getHeight() {
      return this.height;
   }

   public void setHeight(int height) {
      this.height = height;
   }

   public int getWidth() {
      return this.width;
   }

   public void setWidth(int width) {
      this.width = width;
   }

   public boolean hasTank() {
      return true;
   }

   public int getTankSize(int tank) {
      return getCapacityMultiplier();
   }

   public void setTankSize(int tank, int blocks) {
      this.applyFluidTankSize(blocks);
   }

   public IFluidTank getTank(int tank) {
      return this.tankInventory;
   }

   public FluidStack getFluid(int tank) {
      return this.tankInventory.getFluid().copy();
   }

   public IFluidHandler getFluidHandler(@Nullable Direction side) {
      return this.handlerForCapability();
   }

   private void invalidateAllPartsCapabilities() {
      if (this.level != null) {
         if (this.isController()) {
            for (int yOffset = 0; yOffset < this.height; yOffset++) {
               for (int xOffset = 0; xOffset < this.width; xOffset++) {
                  for (int zOffset = 0; zOffset < this.width; zOffset++) {
                     BlockPos pos = this.worldPosition.offset(xOffset, yOffset, zOffset);
                     this.level.invalidateCapabilities(pos);
                  }
               }
            }
         } else {
            this.level.invalidateCapabilities(this.worldPosition);
         }
      }
   }

   public static class FuelFluidHandler extends SmartFluidTank {
      public FuelFluidHandler(int capacity, Consumer<FluidStack> updateCallback) {
         super(capacity, updateCallback);
      }

      public boolean isFluidValid(FluidStack stack) {
         return LiquidFuelTrainHandler.isFuelForTanks(stack.getFluid());
      }

      public int fill(FluidStack resource, FluidAction action) {
         return !this.isFluidValid(resource) ? 0 : super.fill(resource, action);
      }
   }
}
