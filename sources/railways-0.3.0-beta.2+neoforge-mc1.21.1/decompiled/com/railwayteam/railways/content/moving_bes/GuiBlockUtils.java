package com.railwayteam.railways.content.moving_bes;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class GuiBlockUtils {
   public static void checkAccess(ContainerLevelAccess containerLevelAccess, Player player, CallbackInfoReturnable<Boolean> cir) {
      if (containerLevelAccess instanceof GuiBlockLevelAccess) {
         cir.setReturnValue(
            (Boolean)containerLevelAccess.evaluate((level, pos) -> player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0, true)
         );
      }
   }

   @Nullable
   public static GuiBlockLevelAccess createNewGuiContraptionWorld(Level level) {
      return level instanceof GuiBlockContraptionWorld guiBlockContraptionWorld
         ? new GuiBlockLevelAccess(guiBlockContraptionWorld.getLevel(), guiBlockContraptionWorld.contraption.entity, guiBlockContraptionWorld.blockPos)
         : null;
   }
}
