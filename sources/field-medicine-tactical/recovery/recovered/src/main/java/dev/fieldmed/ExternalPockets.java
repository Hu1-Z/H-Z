package dev.fieldmed;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class ExternalPockets {
   private final Inventory inventory;
   private final Player owner;
   private final boolean server;
   private final boolean restrictedAtOpen;
   private final SimpleContainer mirror = new SimpleContainer(27);
   private final ItemStack[] bound = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
   private final ItemContainerContents[] previous = new ItemContainerContents[3];
   private final Slot[] nativeSlots = new Slot[27];
   private int flags;
   private int capacities;
   private final DataSlot capacityState=new DataSlot(){
      public int get(){return ExternalPockets.this.capacities;}
      public void set(int value){ExternalPockets.this.capacities=value;}
   };
   private boolean refreshing;
   private final DataSlot state = new DataSlot() {
      public int get() {
         return ExternalPockets.this.flags;
      }

      public void set(int value) {
         boolean first = !ExternalPocketLayout.ready(ExternalPockets.this.flags);
         ExternalPockets.this.flags = value;
         if (!ExternalPockets.this.server && first && ExternalPockets.this.ready() && !ExternalPockets.this.restricted()) {
            for (int i = 0; i < 27; i++) {
               if (ExternalPockets.this.nativeSlots[i] != null) {
                  ExternalPockets.this.nativeSlots[i].set(ExternalPockets.this.mirror.getItem(i).copy());
               }
            }
         }
      }
   };

   public ExternalPockets(Inventory inventory) {
      this.inventory = inventory;
      this.owner = inventory.player;
      this.server = this.owner instanceof ServerPlayer;
      this.restrictedAtOpen = this.server && Kit.active(this.owner);
      if (this.server) {
         this.refresh();
      }
   }

   public static boolean storageMenu(AbstractContainerMenu menu) {
      Class<?> type = menu.getClass();
      return type == ChestMenu.class || type == ShulkerBoxMenu.class || type == HopperMenu.class || type == DispenserMenu.class;
   }

   public static boolean supports(AbstractContainerMenu menu) {
      return storageMenu(menu) || menu instanceof CraftingMenu || Pockets.FP && menu.getClass().getName().equals("com.raiiiden.fracturepoint.gear.GearMenu");
   }

   public static ExternalPockets of(AbstractContainerMenu menu) {
      return ((ExternalPocketAccess)menu).fieldmed$pockets();
   }

   public DataSlot data() {
      return this.state;
   }

   public DataSlot capacityData(){return this.capacityState;}

   public boolean ready() {
      return ExternalPocketLayout.ready(this.flags);
   }

   public boolean restricted() {
      return ExternalPocketLayout.restricted(this.flags);
   }

   public boolean available(int group) {
      return this.capacity(group)>0;
   }

   public int capacity(int group){
      if(!this.ready())return 0;
      return this.restricted()?ClothPocketCapacity.decode(this.capacities,group):9;
   }
   public boolean available(int group,int cell){return cell>=0&&cell<this.capacity(group);}

   public boolean validMode() {
      return !this.server || this.restrictedAtOpen == Kit.active(this.owner);
   }

   public Player owner() {
      return this.owner;
   }

   public Slot wrap(Slot slot) {
      int index = slot.getContainerSlot();
      this.nativeSlots[index - 9] = slot;
      return new ExternalPockets.PocketSlot(slot, index);
   }

   public void refresh() {
      if (this.server) {
         if (!this.restrictedAtOpen) {
            this.flags = 16;
         } else {
            ItemStack[] worn = Pockets.worn(this.owner);
            int next = 24;
            int nextCap=0;
            this.refreshing = true;

            try {
               for (int group = 0; group < 3; group++) {
                  ItemStack stack = worn[group];
                  int capacity=Pockets.capacity(stack);
                  nextCap=ClothPocketCapacity.encode(nextCap,group,capacity);
                  if(capacity>0)next |= 1 << group;

                  ItemContainerContents content = (ItemContainerContents)stack.get(DataComponents.CONTAINER);
                  if (this.bound[group] != stack || this.previous[group] != content) {
                     this.bound[group] = stack;
                     this.previous[group] = content;
                     NonNullList<ItemStack> items = Pockets.contents(stack);

                     for (int i = 0; i < 9; i++) {
                        this.mirror.setItem(group * 9 + i, (ItemStack)items.get(i));
                     }
                  }
               }
            } finally {
               this.refreshing = false;
            }

            this.capacities=nextCap;
            this.flags = next;
         }
      }
   }

   private void write(int group) {
      if (this.server && !this.refreshing && this.restrictedAtOpen && !this.bound[group].isEmpty()) {
         NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);

         for (int i = 0; i < 9; i++) {
            items.set(i, this.mirror.getItem(group * 9 + i));
         }

         Pockets.store(this.bound[group], items);
         this.previous[group] = (ItemContainerContents)this.bound[group].get(DataComponents.CONTAINER);
         this.inventory.setChanged();
      }
   }

   public final class PocketSlot extends Slot {
      private final Slot nativeSlot;
      private final int index;
      private final int group;

      PocketSlot(Slot original, int index) {
         super(ExternalPockets.this.mirror, index - 9, ExternalPocketLayout.x(index), ExternalPocketLayout.y(index));
         this.nativeSlot = original;
         this.index = index - 9;
         this.group = ExternalPocketLayout.group(index);
      }

      public int group() {
         return this.group;
      }

      private boolean nativeMode() {
         return ExternalPockets.this.ready() && !ExternalPockets.this.restricted();
      }

      public boolean isActive() {
         return ExternalPockets.this.available(this.group,this.index%9);
      }

      public boolean mayPlace(ItemStack stack) {
         return this.isActive() && (this.nativeMode() ? this.nativeSlot.mayPlace(stack) : Pockets.accepts(stack));
      }

      public boolean mayPickup(Player player) {
         return this.isActive() && (!this.nativeMode() || this.nativeSlot.mayPickup(player));
      }

      public ItemStack getItem() {
         if (this.nativeMode()) {
            return this.nativeSlot.getItem();
         } else {
            return this.isActive() ? ExternalPockets.this.mirror.getItem(this.index) : ItemStack.EMPTY;
         }
      }

      public void set(ItemStack stack) {
         if (!ExternalPockets.this.server) {
            ExternalPockets.this.mirror.setItem(this.index, stack);
            if (this.nativeMode()) {
               this.nativeSlot.set(stack);
            }
         } else if (this.nativeMode()) {
            this.nativeSlot.set(stack);
         } else if (this.isActive()) {
            ExternalPockets.this.mirror.setItem(this.index, stack);
            ExternalPockets.this.write(this.group);
         }
      }

      public void setByPlayer(ItemStack stack) {
         this.set(stack);
      }

      public void setByPlayer(ItemStack stack, ItemStack oldStack) {
         this.set(stack);
      }

      public ItemStack remove(int count) {
         if (!this.isActive()) {
            return ItemStack.EMPTY;
         } else if (this.nativeMode()) {
            return this.nativeSlot.remove(count);
         } else {
            ItemStack removed = ExternalPockets.this.mirror.removeItem(this.index, count);
            ExternalPockets.this.write(this.group);
            return removed;
         }
      }

      public void setChanged() {
         if (this.nativeMode()) {
            this.nativeSlot.setChanged();
         } else {
            ExternalPockets.this.write(this.group);
         }
      }

      public int getMaxStackSize() {
         return this.nativeMode() ? this.nativeSlot.getMaxStackSize() : super.getMaxStackSize();
      }

      public int getMaxStackSize(ItemStack stack) {
         return this.nativeMode() ? this.nativeSlot.getMaxStackSize(stack) : super.getMaxStackSize(stack);
      }

      public void onTake(Player player, ItemStack stack) {
         if (this.nativeMode()) {
            this.nativeSlot.onTake(player, stack);
         } else {
            super.onTake(player, stack);
         }
      }
   }
}

