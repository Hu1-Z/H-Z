package com.moulberry.axiom.mixin.block_attributes;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.StaticValues;
import net.minecraft.class_2464;
import net.minecraft.class_2518;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_2518.class)
public class MixinStructureVoidBlock {
   @ModifyReturnValue(method = "method_9604", at = @At("RETURN"))
   public class_2464 getShape(class_2464 voxelShape) {
      return StaticValues.gameHasTicked && AxiomClient.isAxiomActive() && Axiom.configuration.blockAttributes.showStructureVoidBlocks
         ? class_2464.field_11458
         : voxelShape;
   }
}
