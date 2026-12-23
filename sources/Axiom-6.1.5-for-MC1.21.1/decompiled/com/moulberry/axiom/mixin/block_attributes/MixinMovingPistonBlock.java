package com.moulberry.axiom.mixin.block_attributes;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.StaticValues;
import net.minecraft.class_2237;
import net.minecraft.class_2464;
import net.minecraft.class_2667;
import net.minecraft.class_2680;
import net.minecraft.class_4970.class_2251;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(class_2667.class)
public abstract class MixinMovingPistonBlock extends class_2237 {
   protected MixinMovingPistonBlock(class_2251 properties) {
      super(properties);
   }

   public class_2464 method_9604(class_2680 blockState) {
      return StaticValues.gameHasTicked && AxiomClient.isAxiomActive() && Axiom.configuration.blockAttributes.showMovingPistonBlocks
         ? class_2464.field_11458
         : super.method_9604(blockState);
   }
}
