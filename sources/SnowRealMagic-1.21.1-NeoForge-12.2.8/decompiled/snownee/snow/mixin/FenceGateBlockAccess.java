package snownee.snow.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FenceGateBlock.class)
public interface FenceGateBlockAccess {
   @Accessor
   WoodType getType();

   @Accessor
   @Mutable
   void setType(WoodType var1);

   @Accessor
   SoundEvent getOpenSound();

   @Accessor
   @Mutable
   void setOpenSound(SoundEvent var1);

   @Accessor
   SoundEvent getCloseSound();

   @Accessor
   @Mutable
   void setCloseSound(SoundEvent var1);
}
