package snownee.snow.mixin.client;

import net.fabricmc.fabric.impl.client.indigo.renderer.render.BlockRenderInfo;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockRenderInfo.class)
public interface BlockRenderInfoAccess {
   @Accessor(remap = false)
   void setDefaultLayer(RenderType var1);
}
