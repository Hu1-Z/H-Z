package fi.dy.masa.malilib.mixin.entity;

import fi.dy.masa.malilib.util.IEntityOwnedInventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SimpleContainer.class)
public abstract class MixinSimpleInventory implements IEntityOwnedInventory, Container {
   @Unique
   Entity entityOwner;

   @Override
   public Entity malilib$getEntityOwner() {
      return this.entityOwner;
   }

   @Override
   public void malilib$setEntityOwner(Entity entityOwner) {
      this.entityOwner = entityOwner;
   }
}
