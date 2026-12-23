package fr.madu59.fwa.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LevelRenderer.class)
public interface SetSectionDirtyInvoker {
   @Invoker("setSectionDirty")
   void fwa$setSectionDirty(int var1, int var2, int var3, boolean var4);
}
