package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.image.PaletteImage;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public interface IPaintable {
   void setImage(PaletteImage var1);

   @Nullable
   PaletteImage getImage();

   @Nullable
   Player getPainter();

   void setPainter(@Nullable Player var1);

   boolean isEditable();

   void setEditable(boolean var1);

   boolean isValid(Player var1);
}
