package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.railwayteam.railways.annotation.mixin.ConditionalMixin;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.content.animated_flywheel.FlywheelMovementBehaviour;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.tterrag.registrate.builders.BlockBuilder;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@ConditionalMixin(mods = Mods.EXTENDEDFLYWHEELS, applyIfPresent = false)
@Mixin(AllBlocks.class)
public class MixinAllBlocks {
   @ModifyExpressionValue(
      method = "<clinit>",
      at = @At(
         value = "INVOKE",
         target = "Lcom/tterrag/registrate/builders/BlockBuilder;properties(Lcom/tterrag/registrate/util/nullness/NonNullUnaryOperator;)Lcom/tterrag/registrate/builders/BlockBuilder;",
         ordinal = 2
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=sequenced_gearshift")),
      remap = false
   )
   private static <T extends Block, P> BlockBuilder<T, P> railways$addFlywheelMovementBehaviour(BlockBuilder<T, P> original) {
      return (BlockBuilder<T, P>)original.onRegister(MovementBehaviour.movementBehaviour(new FlywheelMovementBehaviour()));
   }
}
