package net.mcreator.createstuffadditions.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Entity.class, priority = 1501)
public class NetheriteFireImuneMixin {
   @ModifyReturnValue(method = "fireImmune()Z", at = @At("RETURN"))
   public boolean create$onFireImmune(boolean original) {
      return ((Entity)this).getPersistentData().getBoolean("CreateStuffFireImmune") || original;
   }
}
