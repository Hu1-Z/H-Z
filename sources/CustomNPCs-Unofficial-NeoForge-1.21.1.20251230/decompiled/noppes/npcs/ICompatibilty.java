package noppes.npcs;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;

public interface ICompatibilty {
   int getVersion();

   void setVersion(int var1);

   CompoundTag save(Provider var1, CompoundTag var2);
}
