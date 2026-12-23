package com.moulberry.axiom.mixin.block_attributes;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.StaticValues;
import net.minecraft.class_2248;
import net.minecraft.class_2350;
import net.minecraft.class_2464;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2758;
import net.minecraft.class_3726;
import net.minecraft.class_3727;
import net.minecraft.class_6089;
import net.minecraft.class_746;
import net.minecraft.class_4970.class_2251;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_6089.class)
public class MixinLightBlock extends class_2248 {
   @Shadow
   @Final
   public static class_2758 field_31187;
   @Unique
   private static final class_265 SHAPE = class_2248.method_9541(2.0, 2.0, 2.0, 14.0, 14.0, 14.0);

   public MixinLightBlock(class_2251 properties) {
      super(properties);
   }

   @ModifyReturnValue(method = "method_9604", at = @At("RETURN"))
   public class_2464 getShape(class_2464 voxelShape) {
      return StaticValues.gameHasTicked && AxiomClient.isAxiomActive() && Axiom.configuration.blockAttributes.showLightBlocks
         ? class_2464.field_11458
         : voxelShape;
   }

   @ModifyReturnValue(method = "method_9530", at = @At("RETURN"))
   public class_265 getShape(class_265 voxelShape, @Local(argsOnly = true) class_3726 context) {
      return StaticValues.gameHasTicked
            && AxiomClient.isAxiomActive()
            && Axiom.configuration.blockAttributes.showLightBlocks
            && context instanceof class_3727 entityCollisionContext
            && entityCollisionContext.method_32480() instanceof class_746
         ? SHAPE
         : voxelShape;
   }

   public boolean method_9522(class_2680 blockState, class_2680 blockState2, class_2350 direction) {
      return blockState2.method_27852(this) && ((Integer)blockState2.method_11654(field_31187)).equals(blockState.method_11654(field_31187));
   }
}
