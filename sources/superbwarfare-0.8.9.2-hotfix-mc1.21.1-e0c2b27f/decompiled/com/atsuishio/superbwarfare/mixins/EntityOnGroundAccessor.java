package com.atsuishio.superbwarfare.mixins;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityOnGroundAccessor {
   @Accessor("onGround")
   void sbw$setOnGroundRaw(boolean var1);
}
