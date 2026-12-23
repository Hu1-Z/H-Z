package fi.dy.masa.malilib.util;

import net.minecraft.world.entity.Entity;

public interface IEntityOwnedInventory {
   Entity malilib$getEntityOwner();

   void malilib$setEntityOwner(Entity var1);
}
