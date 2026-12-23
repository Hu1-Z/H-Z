package com.railwayteam.railways.content.conductor.remote_lens;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.util.TextUtils;
import com.simibubi.create.AllSoundEvents;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class RemoteLensItem extends Item {
   public RemoteLensItem(Properties properties) {
      super(properties);
   }

   public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
      super.appendHoverText(stack, context, tooltip, flag);
      CustomData customData = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
      CompoundTag tag = customData.copyTag();
      if (tag.hasUUID("SelectedConductor")) {
         UUID conductorId = tag.getUUID("SelectedConductor");
         tooltip.add(Component.translatable("railways.whistle.tool.bound").withStyle(ChatFormatting.DARK_GREEN));
         tooltip.add(TextUtils.translateWithFormatting("railways.whistle.tool.conductor_id", conductorId.toString().substring(0, 5)));
         tooltip.add(Component.translatable("railways.remote_lens.tool.bound_usage"));
      } else {
         tooltip.add(Component.translatable("railways.remote_lens.tool.not_bound").withStyle(ChatFormatting.DARK_RED));
      }
   }

   @NotNull
   public InteractionResult interactLivingEntity(
      @NotNull ItemStack pStack, @NotNull Player pPlayer, @NotNull LivingEntity pInteractionTarget, @NotNull InteractionHand pUsedHand
   ) {
      if (pPlayer.level().isClientSide) {
         return InteractionResult.CONSUME;
      } else if (pInteractionTarget instanceof ConductorEntity conductor && conductor.getJob() == ConductorEntity.Job.SPY) {
         CustomData customData = (CustomData)pStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
         CompoundTag stackTag = customData.copyTag();
         stackTag.putUUID("SelectedConductor", conductor.getUUID());
         pPlayer.displayClientMessage(Component.translatable("railways.remote_lens.set"), true);
         pStack.set(DataComponents.CUSTOM_DATA, CustomData.of(stackTag));
         pPlayer.setItemInHand(pUsedHand, pStack);
         AllSoundEvents.PECULIAR_BELL_USE.play(pPlayer.level(), null, conductor.getX(), conductor.getY(), conductor.getZ(), 0.5F, 1.1F);
         return InteractionResult.SUCCESS;
      } else {
         return super.interactLivingEntity(pStack, pPlayer, pInteractionTarget, pUsedHand);
      }
   }

   @NotNull
   public InteractionResult useOn(UseOnContext context) {
      return context.getPlayer() == null ? InteractionResult.FAIL : this.use(context.getLevel(), context.getPlayer(), context.getHand()).getResult();
   }

   @NotNull
   public InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand usedHand) {
      ItemStack stack = player.getItemInHand(usedHand);
      if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
         CustomData customData = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
         CompoundTag stackTag = customData.copyTag();
         if (!stackTag.hasUUID("SelectedConductor")) {
            return InteractionResultHolder.fail(stack);
         } else {
            UUID conductorId = stackTag.getUUID("SelectedConductor");
            if (player.isShiftKeyDown()) {
               stackTag.remove("SelectedConductor");
               stack.set(DataComponents.CUSTOM_DATA, CustomData.of(stackTag));
               AllSoundEvents.CONTROLLER_CLICK.play(level, null, player.blockPosition(), 0.5F, 1.1F);
               player.displayClientMessage(Component.translatable("railways.remote_lens.clear"), true);
               return InteractionResultHolder.success(stack);
            } else if (serverLevel.getEntity(conductorId) instanceof ConductorEntity conductor && conductor.getJob() == ConductorEntity.Job.SPY) {
               return conductor.startViewing(serverPlayer) ? InteractionResultHolder.success(stack) : InteractionResultHolder.fail(stack);
            } else {
               return InteractionResultHolder.fail(stack);
            }
         }
      } else {
         return InteractionResultHolder.success(stack);
      }
   }
}
