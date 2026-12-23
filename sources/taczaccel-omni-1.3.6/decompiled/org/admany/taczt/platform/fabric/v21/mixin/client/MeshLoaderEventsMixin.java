package org.admany.taczt.platform.fabric.v21.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.example.taczmeshloader.render.ShaderStateTracker", remap = false)
public abstract class MeshLoaderEventsMixin {
}
