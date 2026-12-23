package noppes.npcs.api.overlay;

import net.minecraft.nbt.CompoundTag;

public interface IOverlayComponent {
   int getId();

   int getPosX();

   int getPosY();

   IOverlayComponent setPos(int var1, int var2);

   int getType();

   void toNbt(CompoundTag var1);

   void fromNbt(CompoundTag var1);
}
