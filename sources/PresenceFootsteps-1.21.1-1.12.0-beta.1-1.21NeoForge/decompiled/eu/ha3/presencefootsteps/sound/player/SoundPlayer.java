package eu.ha3.presencefootsteps.sound.player;

import eu.ha3.presencefootsteps.sound.Options;
import java.util.Random;
import net.minecraft.world.entity.LivingEntity;

public interface SoundPlayer {
   void playSound(LivingEntity var1, String var2, float var3, float var4, Options var5);

   Random getRNG();

   default void think() {
   }
}
