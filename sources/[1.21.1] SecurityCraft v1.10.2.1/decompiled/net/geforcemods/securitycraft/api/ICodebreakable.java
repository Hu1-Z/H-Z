package net.geforcemods.securitycraft.api;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.components.CodebreakerData;
import net.geforcemods.securitycraft.items.CodebreakerItem;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface ICodebreakable {
   boolean shouldAttemptCodebreak(Player var1);

   void useCodebreaker(Player var1);

   default boolean handleCodebreaking(Player player, InteractionHand hand) {
      ItemStack codebreaker = player.getItemInHand(hand);
      double chance = CodebreakerItem.getSuccessChance(codebreaker);
      if (chance < 0.0) {
         PlayerUtils.sendMessageToPlayer(
            player,
            Utils.localize(((CodebreakerItem)SCContent.CODEBREAKER.get()).getDescriptionId()),
            Utils.localize("messages.securitycraft:codebreakerDisabled"),
            ChatFormatting.RED
         );
      } else {
         if (!this.shouldAttemptCodebreak(player)) {
            return false;
         }

         if (!codebreaker.is((Item)SCContent.CODEBREAKER.get())) {
            return false;
         }

         boolean canBypass = player.isCreative() || player.isSpectator();
         if (this instanceof IOwnable ownable && ownable.isOwnedBy(player) && !canBypass) {
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(((CodebreakerItem)SCContent.CODEBREAKER.get()).getDescriptionId()),
               Utils.localize("messages.securitycraft:codebreaker.owned"),
               ChatFormatting.RED
            );
            return false;
         }

         if (!canBypass && ((CodebreakerData)codebreaker.getOrDefault(SCContent.CODEBREAKER_DATA, CodebreakerData.DEFAULT)).wasRecentlyUsed()) {
            return false;
         }

         boolean isSuccessful = canBypass || SecurityCraft.RANDOM.nextDouble() < chance;
         if (!canBypass) {
            codebreaker.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
         }

         codebreaker.set(SCContent.CODEBREAKER_DATA, new CodebreakerData(System.currentTimeMillis(), isSuccessful));
         if (!isSuccessful) {
            PlayerUtils.sendMessageToPlayer(
               player,
               Component.translatable(((CodebreakerItem)SCContent.CODEBREAKER.get()).getDescriptionId()),
               Utils.localize("messages.securitycraft:codebreaker.failed"),
               ChatFormatting.RED
            );
            return false;
         }

         this.useCodebreaker(player);
      }

      return true;
   }
}
