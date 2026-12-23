package com.vinlanx.explosionoverhaul.mixin;

import com.mojang.blaze3d.audio.Channel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = Channel.class, remap = false)
public interface ChannelAccessor {
   @Accessor(value = "source", remap = false)
   int explosionoverhaul$getSource();
}
