package com.raiiiden.packengine.mixin;

import com.raiiiden.packengine.client.armor.ArmorIconAtlas;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public class GuiGraphicsArmorIconMixin {
   @Inject(
      method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;IIII)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void packengine$drawArmorIcon(LivingEntity entity, Level level, ItemStack stack, int x, int y, int seed, int guiOffset, CallbackInfo ci) {
      if (ArmorIconAtlas.draw(((GuiGraphics)this).pose(), stack, x, y)) {
         ci.cancel();
      }
   }
}
