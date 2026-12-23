package com.mrcrayfish.furniture.refurbished.blockentity;

import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public interface INameable {
   void setName(@Nullable ServerPlayer var1, String var2);
}
