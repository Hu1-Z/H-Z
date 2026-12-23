package fi.dy.masa.litematica.mixin.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface IMixinKeyBinding {
   @Accessor("key")
   Key litematica_getBoundKey();
}
