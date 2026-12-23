package com.railwayteam.railways.content.animated_flywheel;

import com.railwayteam.railways.config.CRConfigs;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;

public class FlywheelMovementBehaviour implements MovementBehaviour {
   public boolean isActive(MovementContext context) {
      return true;
   }

   public boolean disableBlockEntityRendering() {
      return true;
   }

   public ActorVisual createVisual(VisualizationContext visualizationContext, VirtualRenderWorld simulationWorld, MovementContext context) {
      return !CRConfigs.client().animatedFlywheels.get() ? null : new FlywheelActorVisual(visualizationContext, simulationWorld, context);
   }
}
