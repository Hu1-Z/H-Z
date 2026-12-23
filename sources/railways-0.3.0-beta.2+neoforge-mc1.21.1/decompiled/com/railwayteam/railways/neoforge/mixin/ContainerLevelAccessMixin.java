package com.railwayteam.railways.neoforge.mixin;

import net.minecraft.world.inventory.ContainerLevelAccess;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ContainerLevelAccess.class, priority = 2000)
public interface ContainerLevelAccessMixin {
}
