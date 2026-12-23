package com.mrh0.createaddition.compat.computercraft;

import com.mrh0.createaddition.blocks.electric_motor.ElectricMotorBlockEntity;
import com.mrh0.createaddition.config.CommonConfig;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ElectricMotorPeripheral implements IPeripheral {
   protected final List<IComputerAccess> connected = new ArrayList<>();
   protected String type;
   protected ElectricMotorBlockEntity tileEntity;

   public ElectricMotorPeripheral(String type, ElectricMotorBlockEntity tileEntity) {
      this.type = type;
      this.tileEntity = tileEntity;
   }

   public List<IComputerAccess> getConnectedComputers() {
      return this.connected;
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

   public boolean equals(IPeripheral iPeripheral) {
      return iPeripheral == this;
   }

   @LuaFunction
   public final String getType() {
      return this.type;
   }

   @LuaFunction(mainThread = true)
   public final void setSpeed(double rpm) throws LuaException {
      if (!Double.isFinite(rpm)) {
         throw new LuaException("Speed must be a finite number.");
      }

      if ((float)rpm != this.getSpeed()) {
         if (this.tileEntity != null && !this.tileEntity.setRPM((float)rpm)) {
            throw new LuaException("Speed is set too many times per second (Anti Spam).");
         }
      }
   }

   @LuaFunction(mainThread = true)
   public final void stop() throws LuaException {
      this.setSpeed(0.0);
   }

   @LuaFunction(mainThread = true)
   public final float getSpeed() throws LuaException {
      return this.tileEntity != null ? this.tileEntity.getRPM() : 0.0F;
   }

   @LuaFunction(mainThread = true)
   public final int getStressCapacity() throws LuaException {
      return this.tileEntity != null ? this.tileEntity.getGeneratedStress() : 0;
   }

   @LuaFunction(mainThread = true)
   public final float getEnergyConsumption() throws LuaException {
      return this.tileEntity != null ? this.tileEntity.getEnergyConsumption() : 0.0F;
   }

   @LuaFunction(mainThread = true)
   public final float rotate(double deg, Optional<Double> rpm) throws LuaException {
      if (!Double.isFinite(deg)) {
         throw new LuaException("Angle must be a finite number.");
      }

      if (this.tileEntity != null) {
         double _rpm = rpm.orElse((double)this.getSpeed());
         if (rpm.isPresent()) {
            this.setSpeed(deg < 0.0 ? -_rpm : _rpm);
         }

         return ElectricMotorBlockEntity.getDurationAngle((float)deg, 0.0F, (float)_rpm) / 20.0F;
      } else {
         return 0.0F;
      }
   }

   @LuaFunction(mainThread = true)
   public final float translate(double dist, Optional<Double> rpm) throws LuaException {
      if (!Double.isFinite(dist)) {
         throw new LuaException("Distance must be a finite number.");
      }

      if (this.tileEntity != null) {
         double _rpm = rpm.orElse((double)this.getSpeed());
         if (rpm.isPresent()) {
            this.setSpeed(dist < 0.0 ? -_rpm : _rpm);
         }

         return ElectricMotorBlockEntity.getDurationDistance((float)dist, 0.0F, (float)_rpm) / 20.0F;
      } else {
         return 0.0F;
      }
   }

   @LuaFunction(mainThread = true)
   public final int getMaxInsert() {
      return (Integer)CommonConfig.ELECTRIC_MOTOR_MAX_INPUT.get();
   }

   @LuaFunction(mainThread = true)
   public final int getMaxExtract() {
      return 0;
   }
}
