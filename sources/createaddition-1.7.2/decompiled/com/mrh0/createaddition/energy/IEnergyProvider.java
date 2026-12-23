package com.mrh0.createaddition.energy;

import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.energy.IEnergyStorage;

public interface IEnergyProvider {
   IEnergyStorage getEnergyStorage(@Nullable Direction var1);
}
