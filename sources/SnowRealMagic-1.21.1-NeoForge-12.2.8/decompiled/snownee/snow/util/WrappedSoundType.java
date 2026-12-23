package snownee.snow.util;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.world.level.block.SoundType;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public final class WrappedSoundType extends SoundType {
   private static final Map<SoundType, SoundType> wrappedSounds = Maps.newConcurrentMap();

   private WrappedSoundType(SoundType type) {
      super(
         type.getVolume(),
         type.getPitch(),
         type.getBreakSound(),
         SoundType.SNOW.getStepSound(),
         SoundType.SNOW.getFallSound(),
         SoundType.SNOW.getPlaceSound(),
         type.getHitSound()
      );
   }

   public static SoundType get(SoundType soundType) {
      return soundType != SoundType.SNOW && !(soundType instanceof WrappedSoundType)
         ? wrappedSounds.computeIfAbsent(soundType, WrappedSoundType::new)
         : soundType;
   }
}
