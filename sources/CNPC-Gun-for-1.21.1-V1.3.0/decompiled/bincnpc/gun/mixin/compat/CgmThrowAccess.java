package bincnpc.gun.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import top.ribs.scguns.entity.throwable.ThrowableItemEntity;

@Mixin(value = ThrowableItemEntity.class, remap = false)
public interface CgmThrowAccess {
   @Accessor("gravityVelocity")
   float cnpcgun$gravity();

   @Accessor("maxLife")
   int cnpcgun$life();
}
