package net.conczin.immersive_furniture.network.c2s;

import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.Sounds;
import net.conczin.immersive_furniture.config.Config;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.item.FurnitureItem;
import net.conczin.immersive_furniture.item.Items;
import net.conczin.immersive_furniture.network.ImmersivePayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record CraftRequest(FurnitureData data, boolean shift) implements ImmersivePayload {
   private static long lastSoundTime = 0L;
   public static final Type<CraftRequest> TYPE = new Type(Common.locate("craft_request"));
   public static final StreamCodec<FriendlyByteBuf, CraftRequest> STREAM_CODEC = StreamCodec.composite(
      FurnitureData.STREAM_CODEC, CraftRequest::data, ByteBufCodecs.BOOL, CraftRequest::shift, CraftRequest::new
   );

   @Override
   public void handle(Player e) {
      if (isValid(this.data)) {
         if (!e.hasPermissions(Config.getInstance().requiredCraftingPermissionLevel)) {
            e.displayClientMessage(Component.translatable("immersive_furniture.no_permission"), true);
         } else {
            int cost = this.data.getCost();
            int available = this.getResources(e);
            if (e.isCreative()) {
               available = Integer.MAX_VALUE;
            }

            int amount = 1;
            if (this.shift) {
               amount = Math.min(available / cost, 64);
            }

            if (amount != 0) {
               if (available < cost * amount) {
                  e.displayClientMessage(Component.translatable("immersive_furniture.not_enough_material"), true);
               } else {
                  if (!e.isCreative()) {
                     this.useResources(e, amount * cost);
                  }

                  this.giveFurniture(e, this.data, amount);
                  long time = System.currentTimeMillis();
                  float volume = Math.min(1.0F, (float)Math.abs(lastSoundTime - time) / 1000.0F);
                  if (volume > 0.05F) {
                     lastSoundTime = time;
                     e.level()
                        .playSound(
                           null,
                           e.getOnPos(),
                           Sounds.ASSEMBLE,
                           SoundSource.BLOCKS,
                           (e.getRandom().nextFloat() * 0.2F + 0.8F) * volume,
                           e.getRandom().nextFloat() * 0.5F + 0.75F
                        );
                  }
               }
            }
         }
      }
   }

   private static boolean isValid(FurnitureData data) {
      return data != null;
   }

   private static boolean isValidItem(ItemStack stack) {
      return stack.getItem() == Items.CRAFTING_MATERIAL;
   }

   private int getResources(Player e) {
      int amount = 0;
      Inventory inventory = e.getInventory();

      for (int i = 0; i < inventory.getContainerSize(); i++) {
         ItemStack stack = inventory.getItem(i);
         if (isValidItem(stack)) {
            amount += stack.getCount();
         }
      }

      return amount;
   }

   private void useResources(Player e, int amount) {
      Inventory inventory = e.getInventory();

      for (int i = 0; i < inventory.getContainerSize(); i++) {
         ItemStack stack = inventory.getItem(i);
         if (isValidItem(stack)) {
            if (stack.getCount() >= amount) {
               stack.shrink(amount);
               return;
            }

            amount -= stack.getCount();
            inventory.setItem(i, ItemStack.EMPTY);
         }
      }
   }

   private void giveFurniture(Player e, FurnitureData data, int count) {
      ItemStack stack = new ItemStack(Items.FURNITURE, count);
      FurnitureItem.setData(stack, data);
      if (!e.getInventory().add(stack)) {
         e.drop(stack, false);
      }
   }

   public Type<CraftRequest> type() {
      return TYPE;
   }
}
