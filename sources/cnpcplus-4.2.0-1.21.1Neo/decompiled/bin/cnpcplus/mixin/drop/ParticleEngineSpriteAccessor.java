package bin.cnpcplus.mixin.drop;

import java.util.Map;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import top.cnpcplus.drop.fx.client.ParticleEngineSpriteAccess;

@Mixin(value = ParticleEngine.class, remap = false)
public interface ParticleEngineSpriteAccessor extends ParticleEngineSpriteAccess {
   @Accessor("spriteSets")
   @Override
   Map<ResourceLocation, ?> cnpcplus$getSpriteSets();
}
