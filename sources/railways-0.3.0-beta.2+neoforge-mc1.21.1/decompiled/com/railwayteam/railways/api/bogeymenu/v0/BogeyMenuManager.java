package com.railwayteam.railways.api.bogeymenu.v0;

import com.railwayteam.railways.api.bogeymenu.v0.entry.BogeyEntry;
import com.railwayteam.railways.api.bogeymenu.v0.entry.CategoryEntry;
import com.railwayteam.railways.impl.bogeymenu.v0.BogeyMenuManagerImpl;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface BogeyMenuManager {
   BogeyMenuManager INSTANCE = new BogeyMenuManagerImpl();

   CategoryEntry registerCategory(@NotNull Component var1, @NotNull ResourceLocation var2);

   @Nullable
   CategoryEntry getCategoryById(@NotNull ResourceLocation var1);

   BogeyEntry addToCategory(@NotNull CategoryEntry var1, @NotNull BogeyStyle var2, @Nullable ResourceLocation var3);

   BogeyEntry addToCategory(@NotNull CategoryEntry var1, @NotNull BogeyStyle var2, @Nullable ResourceLocation var3, float var4);

   void setScalesForBogeySizes(BogeyStyle var1, BogeySize var2, float var3);
}
