package noppes.npcs.mixin;

import java.util.EnumSet;
import java.util.Map;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GoalSelector.class)
public interface GoalSelectorMixin {
   @Accessor("lockedFlags")
   Map<Flag, WrappedGoal> lockedFlags();

   @Accessor("disabledFlags")
   EnumSet<Flag> disabledFlags();
}
