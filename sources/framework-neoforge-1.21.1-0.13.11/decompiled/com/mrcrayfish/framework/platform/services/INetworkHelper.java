package com.mrcrayfish.framework.platform.services;

import com.mrcrayfish.framework.api.menu.IMenuData;
import com.mrcrayfish.framework.api.network.FrameworkNetworkBuilder;
import java.util.OptionalInt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;

public interface INetworkHelper {
   FrameworkNetworkBuilder createNetworkBuilder(ResourceLocation var1, int var2);

   <D extends IMenuData<D>> OptionalInt openMenuWithData(ServerPlayer var1, MenuProvider var2, D var3);
}
