package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.tools.CustomExplosion;
import frontline.combat.fcp.balance.VehicleArmor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CustomExplosion.class)
public abstract class FragBlockDamageMixin {
   @ModifyVariable(method = "processBlockList", at = @At("HEAD"), argsOnly = true, remap = false)
   private Collection<BlockPos> fcp$shrinkFragCrater(Collection<BlockPos> blocks) {
      Explosion self = (Explosion)this;
      float scale = VehicleArmor.blockScale(self.getDirectSourceEntity());
      if (!(scale >= 1.0F) && !blocks.isEmpty()) {
         if (scale <= 0.0F) {
            return List.of();
         }

         CustomExplosion e = (CustomExplosion)this;
         double max = 0.0;

         for (BlockPos pos : blocks) {
            max = Math.max(max, pos.distToCenterSqr(e.getX(), e.getY(), e.getZ()));
         }

         double limit = max * scale * scale;
         List<BlockPos> kept = new ArrayList<>();

         for (BlockPos pos : blocks) {
            if (pos.distToCenterSqr(e.getX(), e.getY(), e.getZ()) <= limit) {
               kept.add(pos);
            }
         }

         return kept;
      } else {
         return blocks;
      }
   }
}
