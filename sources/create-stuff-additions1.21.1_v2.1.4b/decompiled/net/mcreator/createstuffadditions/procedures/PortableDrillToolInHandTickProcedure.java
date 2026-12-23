package net.mcreator.createstuffadditions.procedures;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class PortableDrillToolInHandTickProcedure {
   public static void execute(Entity entity, ItemStack itemstack) {
      if (entity != null) {
         if ((
               ((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() <= 0
                  || ((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(1).getAmount() <= 0
            )
            && entity instanceof LivingEntity _entity
            && !_entity.level().isClientSide()) {
            _entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2, 2, false, false));
         }
      }
   }
}
