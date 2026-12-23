package com.mrh0.createaddition.compat.computercraft;

import com.mrh0.createaddition.blocks.servo_motor.ServoMotorBlockEntity;
import com.mrh0.createaddition.config.CommonConfig;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import java.util.ArrayList;
import java.util.List;

public class ServoMotorPeripheral implements IPeripheral {
   protected final List<IComputerAccess> connected = new ArrayList<>();
   protected final ServoMotorBlockEntity tileEntity;

   public ServoMotorPeripheral(ServoMotorBlockEntity tileEntity) {
      this.tileEntity = tileEntity;
   }

   public String getType() {
      return "servo_motor";
   }

   public Object getTarget() {
      return this.tileEntity;
   }

   public void attach(IComputerAccess computer) {
      this.connected.add(computer);
   }

   public void detach(IComputerAccess computer) {
      this.connected.remove(computer);
   }

   public boolean equals(IPeripheral other) {
      return other == this;
   }

   @LuaFunction(mainThread = true)
   public final float getSpeed() {
      return this.tileEntity.getRPM();
   }

   @LuaFunction(mainThread = true)
   public final void setSpeed(double rpm) throws LuaException {
      if (!Double.isFinite(rpm)) {
         throw new LuaException("Speed must be a finite number.");
      }

      double limit = ((Integer)CommonConfig.ELECTRIC_MOTOR_RPM_RANGE.get()).intValue();
      if (Math.abs(rpm) > limit) {
         throw new LuaException("Speed out of range (max " + (int)limit + " RPM).");
      }

      this.tileEntity.setRPM((float)rpm);
   }

   @LuaFunction(mainThread = true)
   public final float getAngle() {
      return this.tileEntity.getCurrentAngle();
   }

   @LuaFunction(mainThread = true)
   public final float getTargetAngle() {
      return this.tileEntity.getTargetAngle();
   }

   @LuaFunction(mainThread = true)
   public final void setTargetAngle(double angle) throws LuaException {
      if (!Double.isFinite(angle)) {
         throw new LuaException("Angle must be a finite number.");
      }

      if (!(angle > 180.0) && !(angle < -180.0)) {
         if (angle >= 0.0) {
            this.tileEntity.setMinAngleDegrees(0);
            this.tileEntity.setMaxAngleDegrees((int)angle);
         } else {
            this.tileEntity.setMinAngleDegrees((int)Math.abs(angle));
            this.tileEntity.setMaxAngleDegrees(0);
         }
      } else {
         throw new LuaException("Angle must be between -180 and 180.");
      }
   }

   @LuaFunction(mainThread = true)
   public final float getMinAngle() {
      return this.tileEntity.getMinAngleDegrees();
   }

   @LuaFunction(mainThread = true)
   public final void setMinAngle(double degrees) throws LuaException {
      if (!Double.isFinite(degrees)) {
         throw new LuaException("Min angle must be a finite number.");
      }

      if (!(degrees < 0.0) && !(degrees > 180.0)) {
         this.tileEntity.setMinAngleDegrees((int)Math.abs(degrees));
      } else {
         throw new LuaException("Min angle must be between 0 and 180.");
      }
   }

   @LuaFunction(mainThread = true)
   public final float getMaxAngle() {
      return this.tileEntity.getMaxAngleDegrees();
   }

   @LuaFunction(mainThread = true)
   public final void setMaxAngle(double degrees) throws LuaException {
      if (!Double.isFinite(degrees)) {
         throw new LuaException("Max angle must be a finite number.");
      }

      if (!(degrees < 0.0) && !(degrees > 180.0)) {
         this.tileEntity.setMaxAngleDegrees((int)degrees);
      } else {
         throw new LuaException("Max angle must be between 0 and 180.");
      }
   }

   @LuaFunction(mainThread = true)
   public final boolean isAssembled() {
      return this.tileEntity.isRunning();
   }

   @LuaFunction(mainThread = true)
   public final void assemble() {
      if (!this.tileEntity.isRunning()) {
         this.tileEntity.triggerAssemble();
      }
   }

   @LuaFunction(mainThread = true)
   public final void disassemble() {
      if (this.tileEntity.isRunning()) {
         this.tileEntity.disassemble();
      }
   }

   @LuaFunction(mainThread = true)
   public final int getEnergyConsumption() {
      return this.tileEntity.getEnergyConsumption();
   }
}
