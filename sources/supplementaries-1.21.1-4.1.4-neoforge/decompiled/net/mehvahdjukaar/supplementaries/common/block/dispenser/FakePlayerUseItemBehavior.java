package net.mehvahdjukaar.supplementaries.common.block.dispenser;

import net.mehvahdjukaar.moonlight.api.util.FakePlayerManager;
import net.mehvahdjukaar.moonlight.api.util.DispenserHelper.AdditionalDispenserBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

class FakePlayerUseItemBehavior extends AdditionalDispenserBehavior {
   protected FakePlayerUseItemBehavior(Item item) {
      super(item);
   }

   protected InteractionResultHolder<ItemStack> customBehavior(BlockSource source, ItemStack stack) {
      ServerLevel level = source.level();
      Direction dir = (Direction)source.state().getValue(DispenserBlock.FACING);
      BlockPos pos = source.pos().relative(dir);
      Player fp = FakePlayerManager.getDefault(level);
      fp.setItemInHand(InteractionHand.MAIN_HAND, stack);
      UseOnContext context = new UseOnContext(fp, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), dir, pos, false));
      InteractionResult v = stack.useOn(context);
      return v.consumesAction() ? InteractionResultHolder.sidedSuccess(stack, false) : InteractionResultHolder.fail(stack);
   }
}
