package top.cnpcplus.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import noppes.npcs.ai.NpcGroundPathNavigator;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import top.cnpcplus.ai.ReturnHomeState;

@Mixin(value = NpcGroundPathNavigator.class, remap = false)
public abstract class MixinNpcGroundPathNavigatorReturnTolerance extends PathNavigation {
   protected MixinNpcGroundPathNavigatorReturnTolerance(Mob mob, Level level) {
      super(mob, level);
   }

   @ModifyConstant(method = "followThePath", constant = @Constant(doubleValue = 0.5), require = 2)
   private double cnpcplus$returnWaypointCenter(double original) {
      return this.mob instanceof EntityNPCInterface npc && ReturnHomeState.target(npc) != null ? (int)(this.mob.getBbWidth() + 1.0F) * 0.5 : original;
   }
}
