package top.cnpcplus.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.renderer.RenderCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.cnpcplus.stats.HideDelayStore;

@OnlyIn(Dist.CLIENT)
@Mixin(value = RenderCustomNpc.class, remap = false)
public abstract class MixinRenderCustomNpcSimpleRenderHide {
   @Shadow(remap = false)
   private EntityNPCInterface npc;

   @Redirect(
      method = "render(Lnoppes/npcs/entity/EntityCustomNpc;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
      ),
      require = 1,
      remap = false
   )
   private void cnpcplus$hideSimpleCorpse(
      EntityRenderer<?> renderer, Entity entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight
   ) {
      if (!this.cnpcplus$isCorpseHidden()) {
         renderer.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
      }
   }

   @Redirect(
      method = "render(Lnoppes/npcs/entity/EntityCustomNpc;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/client/renderer/RenderCustomNpc;renderNameTag(Lnoppes/npcs/entity/EntityNPCInterface;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V"
      ),
      require = 1,
      remap = false
   )
   private void cnpcplus$hideSimpleCorpseNameTag(
      RenderCustomNpc<?, ?> self,
      EntityNPCInterface npcArg,
      Component text,
      PoseStack matrixStack,
      MultiBufferSource buffer,
      int packedLight,
      float partialTick
   ) {
      if (!this.cnpcplus$isCorpseHidden()) {
         self.renderNameTag(npcArg, text, matrixStack, buffer, packedLight, partialTick);
      }
   }

   @Unique
   private boolean cnpcplus$isCorpseHidden() {
      EntityNPCInterface npc = this.npc;
      if (npc == null) {
         return false;
      } else if (!npc.isKilled()) {
         return false;
      } else {
         return npc.stats != null && npc.stats.hideKilledBody ? npc.deathTime >= HideDelayStore.get(npc.stats) : false;
      }
   }
}
