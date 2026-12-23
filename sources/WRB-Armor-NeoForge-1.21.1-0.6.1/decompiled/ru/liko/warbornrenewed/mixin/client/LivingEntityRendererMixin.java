package ru.liko.warbornrenewed.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.liko.warbornrenewed.client.shader.VisionShaderManager;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;

@OnlyIn(Dist.CLIENT)
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> extends EntityRenderer<T> implements RenderLayerParent<T, M> {
   private static final int FULL_BRIGHT_LIGHT = 15728880;

   protected LivingEntityRendererMixin(Context context) {
      super(context);
   }

   @ModifyVariable(
      method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD"),
      argsOnly = true,
      index = 6
   )
   private int warbornrenewed$forceFullBright(int packedLight) {
      return this.warbornrenewed$isThermalVisionActive() ? 15728880 : packedLight;
   }

   @Unique
   private boolean warbornrenewed$isThermalVisionActive() {
      if (!VisionShaderManager.isThermalShaderActive()) {
         return false;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.player != null) {
         ItemStack helmet = minecraft.player.getItemBySlot(EquipmentSlot.HEAD);
         if (!(!helmet.isEmpty() && helmet.getItem() instanceof WarbornArmorItem armorItem)) {
            return false;
         } else {
            return !armorItem.hasVisionCapability("thermal") ? false : !WarbornArmorItem.isHelmetOpen(helmet);
         }
      } else {
         return false;
      }
   }
}
