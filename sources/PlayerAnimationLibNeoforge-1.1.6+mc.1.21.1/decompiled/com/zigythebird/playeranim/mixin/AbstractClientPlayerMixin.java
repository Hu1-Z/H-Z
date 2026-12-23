package com.zigythebird.playeranim.mixin;

import com.zigythebird.playeranim.accessors.IAnimatedPlayer;
import com.zigythebird.playeranim.animation.PlayerAnimManager;
import com.zigythebird.playeranim.animation.PlayerAnimationProcessor;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.AnimationProcessor;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin implements IAnimatedPlayer {
   @Unique
   private final Map<ResourceLocation, IAnimation> playerAnimLib$modAnimationData = new HashMap<>();
   @Unique
   private final PlayerAnimManager playerAnimLib$animationManager = this.playerAnimLib$createAnimationStack();
   @Unique
   private final AnimationProcessor playerAnimLib$animationProcessor = new PlayerAnimationProcessor((AbstractClientPlayer)this);

   @Unique
   private PlayerAnimManager playerAnimLib$createAnimationStack() {
      PlayerAnimManager manager = new PlayerAnimManager((AbstractClientPlayer)this);
      PlayerAnimationFactory.ANIMATION_DATA_FACTORY.prepareAnimations((AbstractClientPlayer)this, manager, this.playerAnimLib$modAnimationData);
      PlayerAnimationAccess.REGISTER_ANIMATION_EVENT.invoker().registerAnimation((AbstractClientPlayer)this, manager);
      return manager;
   }

   @Override
   public PlayerAnimManager playerAnimLib$getAnimManager() {
      return this.playerAnimLib$animationManager;
   }

   @Override
   public IAnimation playerAnimLib$getAnimation(ResourceLocation id) {
      return this.playerAnimLib$modAnimationData.containsKey(id) ? this.playerAnimLib$modAnimationData.get(id) : null;
   }

   @Inject(method = "tick()V", at = @At("TAIL"))
   private void tick(CallbackInfo ci) {
      this.playerAnimLib$animationProcessor.handleAnimations(0.0F, true);
   }

   @Override
   public AnimationProcessor playerAnimLib$getAnimProcessor() {
      return this.playerAnimLib$animationProcessor;
   }
}
