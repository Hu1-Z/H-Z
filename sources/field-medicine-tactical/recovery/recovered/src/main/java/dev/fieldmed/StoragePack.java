package dev.fieldmed;

import com.raiiiden.fracturepoint.gear.GearStorage;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class StoragePack {
   public static final int ABSENT = 0;
   public static final int CLOSED = 1;
   public static final int OPENING = 2;
   public static final int OPEN = 3;
   private final Player owner;
   private final boolean server;
   private final SimpleContainer mirror = new SimpleContainer(9);
   private ItemStack bound = ItemStack.EMPTY;
   private int status = 0;
   private int capacity;
   private int page;
   private int limit = 64;
   private int deadline;
   private Vec3 origin = Vec3.ZERO;
   private float health;
   private final DataSlot statusData = new DataSlot() {
      public int get() {
         return StoragePack.this.status;
      }

      public void set(int v) {
         StoragePack.this.status = v;
      }
   };
   private final DataSlot capacityData = new DataSlot() {
      public int get() {
         return StoragePack.this.capacity;
      }

      public void set(int v) {
         StoragePack.this.capacity = Math.max(0, v);
      }
   };
   private final DataSlot pageData = new DataSlot() {
      public int get() {
         return StoragePack.this.page;
      }

      public void set(int v) {
         StoragePack.this.page = Math.max(0, v);
      }
   };
   private final DataSlot limitData = new DataSlot() {
      public int get() {
         return StoragePack.this.limit;
      }

      public void set(int v) {
         StoragePack.this.limit = Math.max(1, v);
      }
   };

   public StoragePack(Player owner, Consumer<Slot> slots, Consumer<DataSlot> data) {
      this.owner = owner;
      this.server = owner instanceof ServerPlayer;
      data.accept(this.statusData);
      data.accept(this.capacityData);
      data.accept(this.pageData);
      data.accept(this.limitData);

      for (int i = 0; i < 9; i++) {
         slots.accept(new StoragePack.PackSlot(i));
      }

      if (this.server) {
         this.refresh();
      }
   }

   public static StoragePack of(AbstractContainerMenu menu) {
      return menu instanceof ExternalPackAccess access ? access.fieldmed$pack() : null;
   }

   public int status() {
      return this.status;
   }

   public boolean opened() {
      return this.status == 3;
   }

   public int page() {
      return this.page;
   }

   public int pages() {
      return StoragePackLayout.pages(this.capacity);
   }

   private int index(int cell) {
      return StoragePackLayout.index(this.page, cell);
   }

   private boolean active(int cell) {
      return this.opened() && this.index(cell) < this.capacity;
   }

   private ItemStack worn() {
      if (Pockets.FP && this.owner.isAlive() && !this.owner.isSpectator()) {
         ItemStack bag = Pockets.worn(this.owner)[3];
         return StoragePack.Bridge.backpack(bag) ? bag : ItemStack.EMPTY;
      } else {
         return ItemStack.EMPTY;
      }
   }

   private void reset(ItemStack bag) {
      this.bound = bag;
      this.status = bag.isEmpty() ? 0 : 1;
      this.page = 0;
      this.capacity = 0;
      this.deadline = 0;
      this.mirror.clearContent();
   }

   public void refresh() {
      if (this.server) {
         ItemStack bag = this.worn();
         if (bag != this.bound) {
            this.reset(bag);
         }

         if (!bag.isEmpty()) {
            if (this.status == 2) {
               this.capacity = Math.min(Math.max((this.deadline - this.owner.tickCount + 19) / 20, 1), 4);
               if (this.owner.getHealth() < this.health || this.owner.hurtTime > 0 || this.owner.position().distanceToSqr(this.origin) > 0.64) {
                  this.status = 1;
                  this.deadline = 0;
                  this.capacity = 0;
               } else if (this.owner.tickCount >= this.deadline) {
                  this.status = 3;
                  this.deadline = 0;
                  this.capacity = 0;
               }
            }

            if (this.status == 3) {
               if (!StoragePack.Bridge.read(this, bag)) {
                  this.reset(ItemStack.EMPTY);
               }
            }
         }
      }
   }

   public boolean button(int id) {
      if (this.server && StoragePackLayout.button(id)) {
         this.refresh();
         if (id == 200) {
            if (this.status == 0) {
               return false;
            }

            if (this.status == 1) {
               if (this.owner.isCreative()) {
                  this.status = 3;
               } else {
                  this.status = 2;
                  this.deadline = this.owner.tickCount + 80;
                  this.origin = this.owner.position();
                  this.health = this.owner.getHealth();
               }
            } else {
               this.status = 1;
               this.page = 0;
               this.capacity = 0;
               this.deadline = 0;
               this.mirror.clearContent();
            }
         } else {
            if (!this.opened()) {
               return false;
            }

            this.page = Math.clamp((long)(this.page + (id == 202 ? 1 : -1)), 0, this.pages() - 1);
         }

         this.refresh();
         return true;
      } else {
         return false;
      }
   }

   private boolean write(int cell, ItemStack value) {
      if (!this.server) {
         this.mirror.setItem(cell, value);
         return true;
      } else if (this.active(cell) && !this.bound.isEmpty() && this.worn() == this.bound) {
         if (!StoragePack.Bridge.write(this.bound, this.index(cell), value)) {
            return false;
         } else {
            this.mirror.setItem(cell, value);
            this.owner.getInventory().setChanged();
            return true;
         }
      } else {
         return false;
      }
   }

   public String openingLabel() {
      return "Открытие: " + Math.min(Math.max(this.capacity, 1), 4) + " с";
   }

   private static final class Bridge {
      static boolean backpack(ItemStack stack) {
         ArmorDefinition definition = Gear.of(stack);
         return definition != null && definition.category().name().equals("BACKPACK") && definition.storage() != null;
      }

      static boolean read(StoragePack panel, ItemStack bag) {
         GearStorage storage = (GearStorage)GearStorage.of(bag).orElse(null);
         if (storage == null) {
            return false;
         } else {
            panel.capacity = Math.min(32767, storage.unlockedSlots());
            panel.page = Math.clamp((long)panel.page, 0, panel.pages() - 1);
            panel.limit = Math.clamp((long)storage.getSlotLimit(0), 1, 32767);

            for (int i = 0; i < 9; i++) {
               int index = panel.index(i);
               panel.mirror.setItem(i, index < panel.capacity ? storage.getStackInSlot(index).copy() : ItemStack.EMPTY);
            }

            return true;
         }
      }

      static boolean candidate(ItemStack stack) {
         ArmorDefinition gear = Gear.of(stack);
         return (gear == null || gear.storage() == null) && stack.getItem().canFitInsideContainerItems();
      }

      static boolean valid(ItemStack bag, int index, ItemStack stack) {
         return GearStorage.of(bag).map(s -> index < s.unlockedSlots() && s.isItemValid(index, stack)).orElse(false);
      }

      static boolean write(ItemStack bag, int index, ItemStack stack) {
         GearStorage storage = (GearStorage)GearStorage.of(bag).orElse(null);
         if (storage != null && index < storage.unlockedSlots()) {
            storage.setStackInSlot(index, stack.copy());
            return true;
         } else {
            return false;
         }
      }
   }

   public final class PackSlot extends Slot {
      private final int cell;

      PackSlot(int cell) {
         super(StoragePack.this.mirror, cell, StoragePackLayout.x(cell), 141);
         this.cell = cell;
      }

      public boolean isActive() {
         return StoragePack.this.active(this.cell);
      }

      public ItemStack getItem() {
         return this.isActive() ? StoragePack.this.mirror.getItem(this.cell) : ItemStack.EMPTY;
      }

      public boolean mayPickup(Player p) {
         return p == StoragePack.this.owner && this.isActive();
      }

      public boolean mayPlace(ItemStack stack) {
         if (this.isActive() && Pockets.FP) {
            return StoragePack.this.server
               ? StoragePack.Bridge.valid(StoragePack.this.bound, StoragePack.this.index(this.cell), stack)
               : StoragePack.Bridge.candidate(stack);
         } else {
            return false;
         }
      }

      public int getMaxStackSize() {
         return this.isActive() ? StoragePack.this.limit : 0;
      }

      public void set(ItemStack stack) {
         if (!StoragePack.this.server) {
            StoragePack.this.mirror.setItem(this.cell, stack);
         } else {
            StoragePack.this.write(this.cell, stack);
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
         } else {
            ItemStack remainder = this.getItem().copy();
            ItemStack taken = remainder.split(count);
            return StoragePack.this.write(this.cell, remainder) ? taken : ItemStack.EMPTY;
         }
      }

      public void setChanged() {
         if (StoragePack.this.server && this.isActive()) {
            StoragePack.this.write(this.cell, StoragePack.this.mirror.getItem(this.cell));
         }
      }
   }
}
