package com.railwayteam.railways.mixin;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.RepaintingTarget;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SandPaperItem.class)
public class MixinSandPaperItem {
   @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
   private void stripLocometal(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState state = level.getBlockState(pos);
      RepaintingTarget target = RepaintingTarget.get(level, pos, state);
      if (target != null) {
         if (!target.getColor().isNetherite()) {
            Player player = context.getPlayer();
            ItemStack stack = context.getItemInHand();
            target.repaint(PalettesColor.NETHERITE);
            AllSoundEvents.SANDING_LONG.play(level, player, pos, 1.0F, 1.0F + (level.random.nextFloat() * 0.5F - 1.0F) / 5.0F);
            level.levelEvent(player, 3005, pos, 0);
            if (player != null) {
               stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
            }

            cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
         }
      }
   }
}
