package com.sk89q.worldedit.fabric.internal;

import javax.annotation.Nullable;
import net.minecraft.class_2338;
import net.minecraft.class_2680;

public interface ExtendedChunk {
   @Nullable
   class_2680 setBlockState(class_2338 pos, class_2680 state, boolean moved, boolean update);
}
