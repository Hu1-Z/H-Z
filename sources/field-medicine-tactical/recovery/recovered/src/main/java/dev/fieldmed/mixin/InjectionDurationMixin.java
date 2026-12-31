package dev.fieldmed.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({LivingEntity.class})
abstract class InjectionDurationMixin {
   @ModifyVariable(
      method = {"addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private MobEffectInstance fieldmed$minute(MobEffectInstance var1) {
      if (!((Object)this instanceof ServerPlayer)) {
         return var1;
      } else {
         ResourceLocation var2 = var1.getEffect().getKey().location();
         return var2.getNamespace().equals("fracturepoint") && (var2.getPath().equals("cure") || var2.getPath().equals("propital"))
            ? new MobEffectInstance(var1.getEffect(), 1200, var1.getAmplifier(), var1.isAmbient(), var1.isVisible(), var1.showIcon())
            : var1;
      }
   }
}
