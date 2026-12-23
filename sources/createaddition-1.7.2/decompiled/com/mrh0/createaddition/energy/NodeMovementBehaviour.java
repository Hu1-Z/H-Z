package com.mrh0.createaddition.energy;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

public class NodeMovementBehaviour implements MovementBehaviour {
   public void startMoving(MovementContext context) {
      context.blockEntityData.putBoolean("contraption", true);
   }
}
