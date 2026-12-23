package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.mixin_interfaces.IDeployAnywayBlockItem;
import com.simibubi.create.content.kinetics.deployer.DeployerHandler;
import net.minecraft.world.item.BlockItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;

@Mixin(DeployerHandler.class)
public class MixinDeployerHandler {
   @WrapOperation(method = "activateInner", constant = @Constant(classValue = BlockItem.class, ordinal = 0))
   private static boolean handcarsAreDeployable(Object object, Operation<Boolean> original) {
      return object instanceof IDeployAnywayBlockItem ? false : (Boolean)original.call(new Object[]{object});
   }
}
