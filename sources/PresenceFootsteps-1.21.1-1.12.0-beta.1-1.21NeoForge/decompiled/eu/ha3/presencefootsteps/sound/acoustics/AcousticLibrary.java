package eu.ha3.presencefootsteps.sound.acoustics;

import eu.ha3.presencefootsteps.sound.Options;
import eu.ha3.presencefootsteps.sound.State;
import eu.ha3.presencefootsteps.world.Association;
import eu.ha3.presencefootsteps.world.SoundsKey;
import net.minecraft.world.entity.LivingEntity;

public interface AcousticLibrary {
   void addAcoustic(String var1, Acoustic var2);

   void playStep(Association var1, State var2, Options var3);

   void playAcoustic(LivingEntity var1, SoundsKey var2, State var3, Options var4);

   void think();
}
