package frontline.combat.fcp.entity.vehicle.Trailers.ExampleTrailer;

import frontline.combat.fcp.entity.vehicle.Trailers.AbstractTrailerEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ExampleTrailerEntity extends AbstractTrailerEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public ExampleTrailerEntity(EntityType<ExampleTrailerEntity> type, Level world) {
      super(type, world);
   }

   public void registerControllers(ControllerRegistrar reg) {
      reg.add(new AnimationController(this, "base", 0, state -> PlayState.STOP));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
