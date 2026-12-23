package com.mrcrayfish.framework.platform;

import com.mrcrayfish.framework.FrameworkNeoForge;
import com.mrcrayfish.framework.entity.sync.DataHolder;
import com.mrcrayfish.framework.platform.services.IEntityHelper;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class NeoForgeEntityHelper implements IEntityHelper {
   @Nullable
   @Override
   public DataHolder getDataHolder(Entity entity, boolean old) {
      return ((DataHolder)entity.getData(FrameworkNeoForge.DATA_HOLDER)).setup(entity);
   }
}
