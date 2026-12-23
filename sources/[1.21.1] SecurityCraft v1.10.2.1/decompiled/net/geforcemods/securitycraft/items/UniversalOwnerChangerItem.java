package net.geforcemods.securitycraft.items;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blockentities.DisplayCaseBlockEntity;
import net.geforcemods.securitycraft.components.OwnerData;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.ClientUtils;
import net.geforcemods.securitycraft.util.IBlockMine;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLEnvironment;

public class UniversalOwnerChangerItem extends Item {
   public UniversalOwnerChangerItem(Properties properties) {
      super(properties);
   }

   public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
      InteractionHand hand = ctx.getHand();
      Player player = ctx.getPlayer();
      if (hand == InteractionHand.MAIN_HAND && player.getOffhandItem().getItem() == SCContent.BRIEFCASE.get()) {
         return this.handleBriefcase(player, stack).getResult();
      }

      Level level = ctx.getLevel();
      BlockPos pos = ctx.getClickedPos();
      BlockState state = level.getBlockState(pos);
      Block block = state.getBlock();
      BlockEntity be = level.getBlockEntity(pos);
      String newOwner = stack.getHoverName().getString();
      if (be instanceof IOwnable ownable) {
         if (be instanceof DisplayCaseBlockEntity displayCase && displayCase.isOpen()) {
            return InteractionResult.PASS;
         } else {
            Owner owner = ownable.getOwner();
            boolean isDefault = owner.isDefaultOwner();
            if (!ownable.isOwnedBy(player) && !isDefault) {
               if (block instanceof IBlockMine
                  || be.getBlockState().getBlock() instanceof IDisguisable db
                     && !(((BlockItem)db.getDisguisedStack(level, pos).getItem()).getBlock() instanceof IDisguisable)) {
                  return InteractionResult.PASS;
               }

               PlayerUtils.sendMessageToPlayer(
                  player,
                  Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
                  Utils.localize("messages.securitycraft:universalOwnerChanger.notOwned"),
                  ChatFormatting.RED
               );
               return InteractionResult.FAIL;
            } else {
               if (!stack.has(DataComponents.CUSTOM_NAME) && !isDefault) {
                  PlayerUtils.sendMessageToPlayer(
                     player,
                     Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
                     Utils.localize("messages.securitycraft:universalOwnerChanger.noName"),
                     ChatFormatting.RED
                  );
                  return InteractionResult.FAIL;
               }

               if (isDefault) {
                  if (!(Boolean)ConfigHandler.SERVER.allowBlockClaim.get()) {
                     PlayerUtils.sendMessageToPlayer(
                        player,
                        Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
                        Utils.localize("messages.securitycraft:universalOwnerChanger.noBlockClaiming"),
                        ChatFormatting.RED
                     );
                     return InteractionResult.FAIL;
                  }

                  newOwner = player.getName().getString();
               }

               Owner oldOwner = ownable.getOwner().copy();
               ownable.setOwner(
                  PlayerUtils.isPlayerOnline(newOwner) ? PlayerUtils.<Player>getPlayerFromName(newOwner).getUUID().toString() : "ownerUUID", newOwner
               );
               ownable.onOwnerChanged(state, level, pos, player, oldOwner, ownable.getOwner());
               if (!level.isClientSide) {
                  level.sendBlockUpdated(pos, state, state, 3);
               } else {
                  ClientUtils.recompileChunk(pos);
               }

               if (FMLEnvironment.production && be instanceof IModuleInventory inv) {
                  for (ModuleType moduleType : inv.getInsertedModules()) {
                     ItemStack moduleStack = inv.getModule(moduleType);
                     inv.removeModule(moduleType, false);
                     Block.popResource(level, pos, moduleStack);
                  }
               }

               PlayerUtils.sendMessageToPlayer(
                  player,
                  Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
                  Utils.localize("messages.securitycraft:universalOwnerChanger.changed", newOwner),
                  ChatFormatting.GREEN
               );
               return InteractionResult.SUCCESS;
            }
         }
      } else {
         PlayerUtils.sendMessageToPlayer(
            player,
            Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
            Utils.localize("messages.securitycraft:universalOwnerChanger.cantChange"),
            ChatFormatting.RED
         );
         return InteractionResult.FAIL;
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack ownerChanger = player.getItemInHand(hand);
      if (!ownerChanger.has(DataComponents.CUSTOM_NAME)) {
         PlayerUtils.sendMessageToPlayer(
            player,
            Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
            Utils.localize("messages.securitycraft:universalOwnerChanger.noName"),
            ChatFormatting.RED
         );
         return InteractionResultHolder.fail(ownerChanger);
      } else {
         return hand == InteractionHand.MAIN_HAND && player.getOffhandItem().getItem() == SCContent.BRIEFCASE.get()
            ? this.handleBriefcase(player, ownerChanger)
            : InteractionResultHolder.pass(ownerChanger);
      }
   }

   private InteractionResultHolder<ItemStack> handleBriefcase(Player player, ItemStack ownerChanger) {
      ItemStack briefcase = player.getOffhandItem();
      if (BriefcaseItem.isOwnedBy(briefcase, player)) {
         String newOwner = ownerChanger.getHoverName().getString();
         briefcase.set(
            SCContent.OWNER_DATA,
            new OwnerData(
               newOwner, PlayerUtils.isPlayerOnline(newOwner) ? PlayerUtils.<Player>getPlayerFromName(newOwner).getUUID().toString() : "ownerUUID", true
            )
         );
         PlayerUtils.sendMessageToPlayer(
            player,
            Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
            Utils.localize("messages.securitycraft:universalOwnerChanger.changed", newOwner),
            ChatFormatting.GREEN
         );
         return InteractionResultHolder.success(ownerChanger);
      } else {
         PlayerUtils.sendMessageToPlayer(
            player,
            Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
            Utils.localize("messages.securitycraft:universalOwnerChanger.briefcase.notOwned"),
            ChatFormatting.RED
         );
         return InteractionResultHolder.consume(ownerChanger);
      }
   }
}
