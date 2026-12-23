package bin.cnpcplus.mixin.corpse;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCInterfaceRespawnY {
   @Redirect(method = "reset", at = @At(value = "INVOKE", target = "Lnoppes/npcs/entity/EntityNPCInterface;getStartYPos()D"), require = 1)
   private double cnpcplus$groundYForRespawn(EntityNPCInterface npc) {
      double ground = cnpcplus$findGroundY(npc);
      return Double.isNaN(ground) ? npc.getStartYPos() : ground;
   }

   @Unique
   private static double cnpcplus$findGroundY(EntityNPCInterface npc) {
      if (npc != null && npc.ais != null) {
         Level level = npc.level();
         if (level == null) {
            return Double.NaN;
         }

         BlockPos startPos = npc.ais.startPos();
         if (startPos == null) {
            return Double.NaN;
         }

         BlockPos pos = startPos;

         while (pos.getY() > level.getMinBuildHeight()) {
            BlockState state = level.getBlockState(pos);
            VoxelShape shape = state.getShape(level, pos);
            if (shape.isEmpty()) {
               pos = pos.below();
            } else {
               AABB bb = shape.bounds().move(pos);
               if (npc.ais.movementType != 2) {
                  return bb.maxY;
               }

               if (startPos.getY() > pos.getY()) {
                  return bb.maxY;
               }

               if (!state.is(Blocks.WATER)) {
                  return bb.maxY;
               }

               pos = pos.below();
            }
         }

         return Double.NaN;
      } else {
         return Double.NaN;
      }
   }
}
