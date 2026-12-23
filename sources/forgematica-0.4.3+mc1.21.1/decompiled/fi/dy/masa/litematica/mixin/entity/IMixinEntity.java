package fi.dy.masa.litematica.mixin.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface IMixinEntity {
   @Accessor("level")
   void litematica_setWorld(Level var1);

   @Invoker("readAdditionalSaveData")
   void litematica_readCustomDataFromNbt(CompoundTag var1);

   @Accessor("wasTouchingWater")
   boolean litematica_isTouchingWater();
}
