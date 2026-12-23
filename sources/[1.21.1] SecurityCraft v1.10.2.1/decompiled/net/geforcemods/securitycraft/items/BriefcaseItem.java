package net.geforcemods.securitycraft.items;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.components.OwnerData;
import net.geforcemods.securitycraft.components.PasscodeData;
import net.geforcemods.securitycraft.inventory.BriefcaseMenu;
import net.geforcemods.securitycraft.inventory.ItemContainer;
import net.geforcemods.securitycraft.network.client.OpenScreen;
import net.geforcemods.securitycraft.util.PasscodeUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

public class BriefcaseItem extends Item {
   public BriefcaseItem(Properties properties) {
      super(properties);
   }

   public InteractionResult useOn(UseOnContext ctx) {
      this.handle(ctx.getItemInHand(), ctx.getLevel(), ctx.getPlayer());
      return InteractionResult.CONSUME;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      this.handle(stack, level, player);
      return InteractionResultHolder.consume(stack);
   }

   private void handle(ItemStack stack, Level level, Player player) {
      if (!level.isClientSide) {
         PacketDistributor.sendToPlayer(
            (ServerPlayer)player,
            new OpenScreen(
               stack.has(SCContent.PASSCODE_DATA) ? OpenScreen.DataType.CHECK_PASSCODE_FOR_BRIEFCASE : OpenScreen.DataType.SET_PASSCODE_FOR_BRIEFCASE
            ),
            new CustomPacketPayload[0]
         );
      }
   }

   public static void checkPasscode(Player player, ItemStack briefcase, String incomingCode, PasscodeData passcodeData) {
      PasscodeUtils.setOnCooldown(player);
      passcodeData.checkPasscode(briefcase, incomingCode, () -> {
         if (!briefcase.has(SCContent.OWNER_DATA)) {
            briefcase.set(SCContent.OWNER_DATA, OwnerData.fromPlayer(player, true));
         }

         player.openMenu(new MenuProvider() {
            public AbstractContainerMenu createMenu(int windowId, Inventory inv, Player playerx) {
               return new BriefcaseMenu(windowId, inv, ItemContainer.briefcase(briefcase));
            }

            public Component getDisplayName() {
               return briefcase.getHoverName();
            }
         });
      });
   }

   public static boolean isOwnedBy(ItemStack briefcase, Player player) {
      OwnerData ownerData = (OwnerData)briefcase.get(SCContent.OWNER_DATA);
      if (ownerData == null) {
         return false;
      }

      Owner briefcaseOwner = ownerData.toOwner();
      return ownerData.name().isEmpty()
         || briefcaseOwner.isTreatedTheSameAs(new Owner(player)) && briefcaseOwner.isTreatedTheSameAs(PlayerUtils.getOwnerFromPlayerOrMask(player));
   }
}
