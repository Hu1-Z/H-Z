package com.mrh0.createaddition.index;

import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.blocks.liquid_blaze_burner.LiquidBlazeBurnerBlock;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes.DepositOnlyArmInteractionPoint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CAArmInteractions {
   private static <T extends ArmInteractionPointType> void register(String name, T type) {
      Registry.register(CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE, CreateAddition.asResource(name), type);
   }

   public static void register() {
   }

   static {
      register("liquid_blaze_burner", new CAArmInteractions.LiquidBlazeBurnerType());
   }

   public static class LiquidBlazeBurnerPoint extends DepositOnlyArmInteractionPoint {
      public LiquidBlazeBurnerPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state) {
         super(type, level, pos, state);
      }

      public ItemStack insert(ArmBlockEntity armBlockEntity, ItemStack stack, boolean simulate) {
         ItemStack input = stack.copy();
         InteractionResultHolder<ItemStack> res = LiquidBlazeBurnerBlock.tryInsert(this.cachedState, this.level, this.pos, input, false, false, simulate);
         ItemStack remainder = (ItemStack)res.getObject();
         if (input.isEmpty()) {
            return remainder;
         }

         if (!simulate) {
            Containers.dropItemStack(this.level, this.pos.getX(), this.pos.getY(), this.pos.getZ(), remainder);
         }

         return input;
      }
   }

   public static class LiquidBlazeBurnerType extends ArmInteractionPointType {
      public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
         return CABlocks.LIQUID_BLAZE_BURNER.has(state);
      }

      public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
         return new CAArmInteractions.LiquidBlazeBurnerPoint(this, level, pos, state);
      }
   }
}
