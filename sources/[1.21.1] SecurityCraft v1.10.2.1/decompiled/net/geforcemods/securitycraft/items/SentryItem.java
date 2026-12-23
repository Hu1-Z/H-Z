package net.geforcemods.securitycraft.items;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.entity.sentry.Sentry;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

public class SentryItem extends Item {
   public SentryItem(Properties properties) {
      super(properties);
   }

   public InteractionResult useOn(UseOnContext ctx) {
      Level level = ctx.getLevel();
      BlockPos pos = ctx.getClickedPos();
      ItemStack stack = ctx.getItemInHand();
      boolean replacesTargetedBlock = level.getBlockState(pos).canBeReplaced(new BlockPlaceContext(ctx));
      if (!replacesTargetedBlock) {
         pos = pos.relative(ctx.getClickedFace());
         BlockState stateAtPlacePos = level.getBlockState(pos);
         if (!stateAtPlacePos.isAir() && !(stateAtPlacePos.getBlock() instanceof LiquidBlock)) {
            return InteractionResult.PASS;
         }
      }

      Player player = ctx.getPlayer();
      BlockPos downPos = pos.below();
      if (!level.isEmptyBlock(downPos) && !level.noCollision(new AABB(downPos))) {
         if (replacesTargetedBlock) {
            level.removeBlock(pos, false);
         }

         Sentry entity = (Sentry)((EntityType)SCContent.SENTRY_ENTITY.get()).create(level);
         entity.setPos(pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F);
         entity.setUpSentry(player);
         if (level instanceof ServerLevel serverLevel) {
            EntityType.createDefaultStackConfig(serverLevel, stack, player).accept(entity);
         }

         level.addFreshEntity(entity);
         entity.gameEvent(GameEvent.ENTITY_PLACE, player);
         player.displayClientMessage(
            Utils.localize(Sentry.SentryMode.CAMOUFLAGE_HP.getModeKey()).append(Utils.localize(Sentry.SentryMode.CAMOUFLAGE_HP.getDescriptionKey())), true
         );
         if (!player.isCreative()) {
            stack.shrink(1);
         }

         return InteractionResult.SUCCESS;
      } else {
         PlayerUtils.sendMessageToPlayer(
            player,
            Utils.localize(((SentryItem)SCContent.SENTRY.get()).getDescriptionId()),
            Utils.localize("messages.securitycraft:sentry.needsBlockBelow"),
            ChatFormatting.DARK_RED
         );
         return InteractionResult.FAIL;
      }
   }
}
