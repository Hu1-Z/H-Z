package noppes.npcs.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntityRenderer.class)
public interface LivingRenderer3Mixin<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayerParent<T, M> {
   @Invoker
   void callScale(T var1, PoseStack var2, float var3);

   @Invoker
   float callGetBob(T var1, float var2);
}
