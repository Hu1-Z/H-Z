package com.mrcrayfish.furniture.refurbished.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public interface IHomeControlDevice {
   BlockPos getDevicePos();

   boolean isDeviceEnabled();

   void toggleDeviceState();

   void setDeviceState(boolean var1);

   Component getDeviceName();
}
