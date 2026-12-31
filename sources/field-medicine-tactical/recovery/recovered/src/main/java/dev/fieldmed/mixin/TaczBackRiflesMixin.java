package dev.fieldmed.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.renderer.other.HumanoidOffhandRender;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {HumanoidOffhandRender.class},
   remap = false
)
abstract class TaczBackRiflesMixin {
   @Invoker("renderHotbarGun")
   public static void fieldmed$renderOther(LivingEntity entity, PoseStack pose, MultiBufferSource buffer, int light, ItemStack stack, int index) {
      throw new AssertionError();
   }

   @Inject(
      method = {"renderHotbarGun(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void fieldmed$rifles(LivingEntity var0, PoseStack var1, MultiBufferSource var2, int var3, CallbackInfo var4) {
      if (var0 instanceof Player var5) {
         Inventory var6 = var5.getInventory();

         for (int var7 = 2; var7 < 9; var7++) {
            if (var7 != var6.selected) {
               fieldmed$renderOther(var0, var1, var2, var3, var6.getItem(var7), var7);
            }
         }

         var4.cancel();
      }
   }
}
