package com.railwayteam.railways.content.moving_bes;

import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class GuiBlockMovingInteractionBehaviour extends MovingInteractionBehaviour {
   public boolean handlePlayerInteraction(Player player, InteractionHand activeHand, BlockPos localPos, AbstractContraptionEntity contraptionEntity) {
      if (player.level().isClientSide()) {
         return true;
      }

      Contraption contraption = contraptionEntity.getContraption();
      StructureBlockInfo info = (StructureBlockInfo)contraption.getBlocks().get(localPos);
      info.state()
         .useItemOn(
            player.getItemInHand(activeHand),
            new GuiBlockContraptionWorld(player.level(), contraption, localPos),
            player,
            activeHand,
            new BlockHitResult(Vec3.atCenterOf(localPos), Direction.DOWN, localPos, false)
         );
      return true;
   }
}
