package com.mrcrayfish.framework.platform.services;

import com.mrcrayfish.framework.entity.sync.DataHolder;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public interface IEntityHelper {
   @Nullable
   DataHolder getDataHolder(Entity var1, boolean var2);
}
