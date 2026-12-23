package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractBogeyBlock.class, remap = false)
public abstract class MixinAbstractBogeyBlock {
   @Unique
   private final ThreadLocal<TrackType> railways$trackType = new ThreadLocal<>();

   @Inject(
      method = "getNextStyle(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lcom/simibubi/create/content/trains/bogey/BogeyStyle;",
      at = @At("HEAD"),
      remap = true
   )
   private void storeSupportType(Level level, BlockPos pos, CallbackInfoReturnable<BogeyStyle> cir) {
      AbstractBogeyBlock<?> $this = (AbstractBogeyBlock<?>)this;
      BlockPos trackPos = $this.isUpsideDown(level.getBlockState(pos)) ? pos.above() : pos.below();
      if (level.getBlockState(trackPos).getBlock() instanceof ITrackBlock trackBlock) {
         this.railways$trackType.set(trackBlock.getMaterial().trackType);
      } else {
         this.railways$trackType.remove();
      }
   }

   @Inject(
      method = "getNextStyle(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lcom/simibubi/create/content/trains/bogey/BogeyStyle;",
      at = @At("RETURN"),
      remap = true
   )
   private void clearSupportType(Level level, BlockPos pos, CallbackInfoReturnable<BogeyStyle> cir) {
      this.railways$trackType.remove();
   }

   @Inject(
      method = "use",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/bogey/AbstractBogeyBlock;getNextStyle(Lcom/simibubi/create/content/trains/bogey/BogeyStyle;)Lcom/simibubi/create/content/trains/bogey/BogeyStyle;"
      ),
      remap = true
   )
   private void storeSupportTypeUse(
      BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir
   ) {
      AbstractBogeyBlock<?> $this = (AbstractBogeyBlock<?>)this;
      BlockPos trackPos = $this.isUpsideDown(state) ? pos.above() : pos.below();
      if (level.getBlockState(trackPos).getBlock() instanceof ITrackBlock trackBlock) {
         this.railways$trackType.set(trackBlock.getMaterial().trackType);
      } else {
         this.railways$trackType.remove();
      }
   }

   @Inject(method = "use", at = @At("RETURN"), remap = true)
   private void clearSupportTypeUse(
      BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir
   ) {
      this.railways$trackType.remove();
   }

   @WrapOperation(
      method = "getNextStyle(Lcom/simibubi/create/content/trains/bogey/BogeyStyle;)Lcom/simibubi/create/content/trains/bogey/BogeyStyle;",
      at = @At(value = "INVOKE", target = "Ljava/util/Map;values()Ljava/util/Collection;")
   )
   private Collection<BogeyStyle> filterStyles(Map<ResourceLocation, BogeyStyle> instance, Operation<Collection<BogeyStyle>> original) {
      TrackType trackType = this.railways$trackType.get();
      return trackType == null
         ? (Collection)original.call(new Object[]{instance})
         : ((Collection)original.call(new Object[]{instance})).stream().filter(style -> CRBogeyStyles.styleFitsTrack(style, trackType)).toList();
   }

   @WrapOperation(
      method = "getNextStyle(Lcom/simibubi/create/content/trains/bogey/BogeyStyle;)Lcom/simibubi/create/content/trains/bogey/BogeyStyle;",
      at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/data/Iterate;cycleValue(Ljava/util/List;Ljava/lang/Object;)Ljava/lang/Object;")
   )
   private Object wrapCycleWithFallback(List<Object> list, Object style, Operation<Object> original) {
      try {
         return original.call(new Object[]{list, style});
      } catch (IllegalArgumentException e) {
         return list.get(0);
      }
   }
}
