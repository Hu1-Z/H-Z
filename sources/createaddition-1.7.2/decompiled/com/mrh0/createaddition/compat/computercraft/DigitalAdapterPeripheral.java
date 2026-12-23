package com.mrh0.createaddition.compat.computercraft;

import com.mrh0.createaddition.blocks.digital_adapter.DigitalAdapterBlockEntity;
import com.mrh0.createaddition.blocks.electric_motor.ElectricMotorBlockEntity;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorColumn;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactBlock;
import com.simibubi.create.content.contraptions.elevator.ElevatorContraption;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyBlockEntity;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlockEntity;
import com.simibubi.create.content.contraptions.pulley.PulleyBlockEntity;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.content.kinetics.gauge.SpeedGaugeBlockEntity;
import com.simibubi.create.content.kinetics.gauge.StressGaugeBlockEntity;
import com.simibubi.create.infrastructure.config.AllConfigs;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.IntAttached;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DigitalAdapterPeripheral implements IPeripheral {
   private final String type;
   private final DigitalAdapterBlockEntity tileEntity;

   public DigitalAdapterPeripheral(String type, DigitalAdapterBlockEntity tileEntity) {
      this.type = type;
      this.tileEntity = tileEntity;
   }

   @NotNull
   public String getType() {
      return this.type;
   }

   public boolean equals(@Nullable IPeripheral iPeripheral) {
      return iPeripheral == this;
   }

   @Nullable
   public Object getTarget() {
      return this.tileEntity;
   }

   @LuaFunction(mainThread = true)
   public final void clearLine() {
      this.tileEntity.clearLine(this.tileEntity.getLine());
   }

   @LuaFunction(mainThread = true)
   public final void clear() {
      this.tileEntity.clearAll();
   }

   @LuaFunction(mainThread = true)
   public final void print(String text) {
      this.tileEntity.setTextLine(this.tileEntity.getLine(), Component.literal(text.substring(0, Math.min(text.length(), 128))));
      this.tileEntity.incrementLine();
   }

   @LuaFunction(mainThread = true)
   public final int getLine() {
      return this.tileEntity.getLine();
   }

   @LuaFunction(mainThread = true)
   public final int setLine(int ln) {
      return this.tileEntity.setLine(ln);
   }

   @LuaFunction(mainThread = true)
   public final int getMaxLines() {
      return 16;
   }

   @LuaFunction(mainThread = true)
   public final void setTargetSpeed(String direction, int speed) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir != null) {
         this.tileEntity.setTargetSpeed(dir, speed);
      }
   }

   @LuaFunction(mainThread = true)
   public final int getTargetSpeed(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      return dir == null ? 0 : this.tileEntity.getTargetSpeed(dir);
   }

   @LuaFunction(mainThread = true)
   public final float getKineticStress(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return 0.0F;
      }

      StressGaugeBlockEntity sg = this.tileEntity.getStressGauge(dir);
      return sg == null ? 0.0F : sg.getNetworkStress();
   }

   @LuaFunction(mainThread = true)
   public final float getKineticCapacity(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return 0.0F;
      }

      StressGaugeBlockEntity sg = this.tileEntity.getStressGauge(dir);
      return sg == null ? 0.0F : sg.getNetworkCapacity();
   }

   @LuaFunction(mainThread = true)
   public final float getKineticSpeed(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return 0.0F;
      }

      SpeedGaugeBlockEntity sg = this.tileEntity.getSpeedGauge(dir);
      return sg == null ? 0.0F : sg.getSpeed();
   }

   @LuaFunction(mainThread = true)
   public final int getKineticTopSpeed() {
      return (Integer)AllConfigs.server().kinetics.maxRotationSpeed.get();
   }

   @LuaFunction(mainThread = true)
   public final float getPulleyDistance(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return 0.0F;
      } else {
         PulleyBlockEntity rp = this.tileEntity.getRopePulley(dir);
         HosePulleyBlockEntity hp = this.tileEntity.getHosePulley(dir);
         ElevatorPulleyBlockEntity ep = this.tileEntity.getElevatorPulley(dir);
         if (rp != null) {
            return rp.getInterpolatedOffset(0.5F);
         } else if (hp != null) {
            return hp.getInterpolatedOffset(0.5F);
         } else {
            return ep != null ? ep.getInterpolatedOffset(0.5F) : 0.0F;
         }
      }
   }

   @LuaFunction(mainThread = true)
   public final float getPistonDistance(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return 0.0F;
      }

      MechanicalPistonBlockEntity mp = this.tileEntity.getMechanicalPiston(dir);
      return mp == null ? 0.0F : mp.getInterpolatedOffset(0.5F);
   }

   @LuaFunction(mainThread = true)
   public final float getBearingAngle(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return 0.0F;
      }

      MechanicalBearingBlockEntity mp = this.tileEntity.getMechanicalBearing(dir);
      return mp == null ? 0.0F : mp.getInterpolatedAngle(0.5F);
   }

   @Nullable
   public final ElevatorContraption getElevatorContraption(ElevatorPulleyBlockEntity ep) {
      if (ep == null) {
         return null;
      } else if (ep.movedContraption == null) {
         return null;
      } else if (ep.movedContraption.getContraption() == null) {
         return null;
      } else {
         return ep.movedContraption.getContraption() instanceof ElevatorContraption ec ? ec : null;
      }
   }

   @LuaFunction(mainThread = true)
   public final int getElevatorFloor(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return 0;
      }

      ElevatorPulleyBlockEntity ep = this.tileEntity.getElevatorPulley(dir);
      if (ep == null) {
         return 0;
      }

      ElevatorContraption ec = this.getElevatorContraption(ep);
      if (ec == null) {
         return 0;
      }

      for (int i = 0; i < ec.namesList.size(); i++) {
         if ((Integer)((IntAttached)ec.namesList.get(i)).getFirst() == ec.getCurrentTargetY(ep.getLevel())) {
            return i;
         }
      }

      return 0;
   }

   @LuaFunction(mainThread = true)
   public final boolean hasElevatorArrived(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return false;
      }

      ElevatorPulleyBlockEntity ep = this.tileEntity.getElevatorPulley(dir);
      if (ep == null) {
         return false;
      }

      ElevatorContraption ec = this.getElevatorContraption(ep);
      return ec == null ? false : ec.arrived;
   }

   @LuaFunction(mainThread = true)
   public final int getElevatorFloors(String direction) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return 0;
      }

      ElevatorPulleyBlockEntity ep = this.tileEntity.getElevatorPulley(dir);
      if (ep == null) {
         return 0;
      }

      ElevatorContraption ec = this.getElevatorContraption(ep);
      return ec == null ? 0 : ec.namesList.size();
   }

   @LuaFunction(mainThread = true)
   public final String getElevatorFloorName(String direction, int index) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return String.valueOf(index);
      } else {
         ElevatorPulleyBlockEntity ep = this.tileEntity.getElevatorPulley(dir);
         if (ep == null) {
            return String.valueOf(index);
         } else {
            ElevatorContraption ec = this.getElevatorContraption(ep);
            if (ec == null) {
               return String.valueOf(index);
            } else if (index >= ec.namesList.size()) {
               return String.valueOf(index);
            } else {
               return index < 0 ? String.valueOf(index) : (String)((Couple)((IntAttached)ec.namesList.get(index)).getSecond()).getFirst();
            }
         }
      }
   }

   @LuaFunction(mainThread = true)
   public final int gotoElevatorFloor(String direction, int index) {
      Direction dir = Helpers.nameToDir(direction);
      if (dir == null) {
         return 0;
      }

      ElevatorPulleyBlockEntity ep = this.tileEntity.getElevatorPulley(dir);
      if (ep == null) {
         return 0;
      }

      ElevatorContraption ec = this.getElevatorContraption(ep);
      if (ec == null) {
         return 0;
      }

      if (index >= ec.namesList.size()) {
         return 0;
      }

      if (index < 0) {
         return 0;
      }

      Level level = this.tileEntity.getLevel();
      int oldTargetY = ec.getCurrentTargetY(level);
      int targetY = (Integer)((IntAttached)ec.namesList.get(index)).getFirst();
      ElevatorColumn elevatorColumn = ElevatorColumn.get(level, ec.getGlobalColumn());
      if (!ec.isTargetUnreachable(targetY)) {
         BlockPos pos = elevatorColumn.contactAt(targetY);
         BlockState blockState = level.getBlockState(pos);
         if (blockState.getBlock() instanceof ElevatorContactBlock ecb) {
            ecb.callToContactAndUpdate(elevatorColumn, blockState, level, pos, false);
         }
      }

      return targetY - oldTargetY;
   }

   @LuaFunction(mainThread = true)
   public final float getDurationAngle(int deg, int rpm) throws LuaException {
      return ElectricMotorBlockEntity.getDurationAngle(deg, 0.0F, rpm) / 20.0F;
   }

   @LuaFunction(mainThread = true)
   public final float getDurationDistance(int blocks, int rpm) throws LuaException {
      return ElectricMotorBlockEntity.getDurationDistance(blocks, 0.0F, rpm) / 20.0F;
   }
}
