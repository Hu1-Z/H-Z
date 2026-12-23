package dev.rilith.swinginglanterns.mixin.client;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.SortedSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.server.level.BlockDestructionProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface WorldRendererAccessor {
   @Accessor("blockBreakingProgressions")
   Long2ObjectMap<SortedSet<BlockDestructionProgress>> swinginglanterns$getBlockBreakingProgressions();

   @Accessor("bufferBuilders")
   RenderBuffers swinginglanterns$getBufferBuilders();

   @Accessor("frustum")
   Frustum swinginglanterns$getFrustum();

   @Accessor("capturedFrustum")
   Frustum swinginglanterns$getCapturedFrustum();
}
