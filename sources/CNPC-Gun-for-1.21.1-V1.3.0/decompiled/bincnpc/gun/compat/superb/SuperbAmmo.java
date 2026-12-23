package bincnpc.gun.compat.superb;

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType;
import com.atsuishio.superbwarfare.item.ammo.AmmoBoxItem;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

public final class SuperbAmmo {
   private SuperbAmmo() {
   }

   public static AmmoConsumer selected(GunData data) {
      AmmoConsumer consumer = data.selectedAmmoConsumer();
      if (!consumer.initialized()) {
         consumer.init();
      }

      return consumer;
   }

   public static boolean inventory(GunData data) {
      return inventory(selected(data));
   }

   public static boolean inventory(AmmoConsumer consumer) {
      return consumer.getType() == AmmoConsumeType.PLAYER_AMMO && consumer.getPlayerAmmoType() != null
         || consumer.getType() == AmmoConsumeType.ITEM && !consumer.getStack().isEmpty();
   }

   public static String reserveKey(GunData data) {
      AmmoConsumer consumer = selected(data);
      if (inventory(consumer) && consumer.getAmmo() != null) {
         String key = "superbwarfare:" + consumer.getAmmo();
         if (key.length() <= 224) {
            return key;
         }

         try {
            return "superbwarfare:nbt/" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8)));
         } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
         }
      } else {
         return null;
      }
   }

   public static int itemUnits(GunData data, ItemStack item) {
      if (item != null && !item.isEmpty()) {
         AmmoConsumer consumer = selected(data);
         if (!inventory(consumer)) {
            return 0;
         }

         if (consumer.getType() == AmmoConsumeType.PLAYER_AMMO && item.getItem() instanceof AmmoBoxItem) {
            return 0;
         }

         int nativeCount = consumer.count(data, new SuperbAmmo.SingleItem(item.copy()));
         return (int)Math.min(100001L, (long)nativeCount * Math.max(1, consumer.getLoadAmount()));
      } else {
         return 0;
      }
   }

   public static int extractUnits(GunData data, ItemStack item, int requested) {
      int count = Math.min(Math.max(0, Math.min(100000, requested)), itemUnits(data, item));
      if (count == 0) {
         return 0;
      }

      AmmoConsumer consumer = selected(data);
      int load = Math.max(1, consumer.getLoadAmount());
      SuperbAmmo.SingleItem inventory = new SuperbAmmo.SingleItem(item);
      int before = consumer.count(data, inventory);
      int remainder = Math.max(0, data.virtualAmmo.get());
      consumer.consume(data, inventory, (int)((count + load - 1L) / load));
      long removed = Math.max(0L, (long)before - consumer.count(data, inventory)) * load;
      int taken = (int)Math.min(count, removed);
      data.virtualAmmo.set((int)Math.min(2147483647L, remainder + removed - taken));
      data.cachedBackupAmmo = -1;
      data.save();
      return taken;
   }

   private static final class SingleItem implements IItemHandler {
      private final ItemStack item;

      private SingleItem(ItemStack item) {
         this.item = item;
      }

      public int getSlots() {
         return 1;
      }

      public ItemStack getStackInSlot(int slot) {
         check(slot);
         return this.item;
      }

      public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
         check(slot);
         return stack;
      }

      public ItemStack extractItem(int slot, int amount, boolean simulate) {
         check(slot);
         int count = Math.min(this.item.getCount(), Math.max(0, amount));
         if (count == 0) {
            return ItemStack.EMPTY;
         }

         ItemStack extracted = this.item.copyWithCount(count);
         if (!simulate) {
            this.item.shrink(count);
         }

         return extracted;
      }

      public int getSlotLimit(int slot) {
         check(slot);
         return this.item.getMaxStackSize();
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         check(slot);
         return false;
      }

      private static void check(int slot) {
         if (slot != 0) {
            throw new IndexOutOfBoundsException(slot);
         }
      }
   }
}
