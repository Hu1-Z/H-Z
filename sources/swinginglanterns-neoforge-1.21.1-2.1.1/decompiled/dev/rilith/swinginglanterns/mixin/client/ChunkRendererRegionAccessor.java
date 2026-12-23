package dev.rilith.swinginglanterns.mixin.client;

import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderChunkRegion.class)
public interface ChunkRendererRegionAccessor {
   @Accessor("world")
   Level swinginglanterns$getWorld();
}
