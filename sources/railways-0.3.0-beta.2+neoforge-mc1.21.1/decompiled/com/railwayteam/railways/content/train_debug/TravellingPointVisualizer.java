package com.railwayteam.railways.content.train_debug;

import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.Train;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class TravellingPointVisualizer {
   public static void debugTrain(Train train) {
      Minecraft mc = Minecraft.getInstance();
      Entity cameraEntity = mc.cameraEntity;
      if (cameraEntity != null) {
         for (Carriage carriage : train.carriages) {
            Color color = Color.rainbowColor(carriage.hashCode());

            for (CarriageBogey bogey : carriage.bogeys) {
               if (bogey != null && bogey.leading() != null && bogey.trailing() != null && bogey.leading().edge != null && bogey.trailing().edge != null) {
                  Vec3 leadPos = bogey.leading().getPosition(train.graph);
                  Vec3 trailPos = bogey.trailing().getPosition(train.graph);
                  mc.level.addParticle(new DustParticleOptions(new Vector3f(0.0F, 1.0F, 0.0F), 2.0F), leadPos.x, leadPos.y + 2.0, leadPos.z, 0.0, 0.0, 0.0);
                  mc.level.addParticle(new DustParticleOptions(new Vector3f(1.0F, 0.0F, 0.0F), 2.0F), trailPos.x, trailPos.y + 2.0, trailPos.z, 0.0, 0.0, 0.0);
                  Outliner.getInstance()
                     .showLine(
                        carriage.id * 2 + (bogey == carriage.leadingBogey() ? 0 : 1),
                        bogey.leading().getPosition(train.graph),
                        bogey.trailing().getPosition(train.graph)
                     )
                     .colored(color)
                     .lineWidth(0.125F);
               }
            }
         }
      }
   }
}
