package dev.fieldmed;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class KitMenu extends AbstractContainerMenu {
   public static final int BAG = 46;
   public static final int RESERVE = 154;
   private final DataSlot mask;
   private final DataSlot mode;
   private final Player owner;
   private final Remains bag;
   private final SimpleContainer pockets;
   private final ItemStack[] bound;
   private final ItemContainerContents[] previous;
   private boolean refreshing;

   public KitMenu(int var1, Inventory var2) {
      this(var1, var2, null);
   }

   KitMenu(int var1, Inventory var2, Remains var3) {
      super(Kit.MENU.get(), var1);
      this.mask = DataSlot.standalone();
      this.mode = DataSlot.standalone();
      this.pockets = new SimpleContainer(27);
      this.bound = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
      this.previous = new ItemContainerContents[3];
      this.owner = var2.player;
      this.bag = var3;
      this.addDataSlot(this.mask);
      this.addDataSlot(this.mode);
      boolean var4 = this.owner instanceof ServerPlayer player && Kit.active(player);
      this.mode.set((var3 == null ? 0 : 1) | (var4 ? 2 : 0));

      for (int var7 = 0; var7 <= 8; var7++) {
         Slot nativeSlot=this.owner.inventoryMenu.getSlot(var7);
         this.addSlot(var7>=5?new KitChestSlot(nativeSlot,var7):nativeSlot);
      }

      for (int var9 = 0; var9 < 27; var9++) {
         final int var8 = var9 / 9;
         final int cell=var9%9;
         this.addSlot(new Slot(this.pockets, var9, 0, 0) {
            public boolean mayPlace(ItemStack var1) {
               return KitMenu.this.available(var8,cell) && Pockets.accepts(var1);
            }

            public boolean mayPickup(Player var1) {
               return KitMenu.this.available(var8,cell);
            }

            public boolean isActive() {
               return KitMenu.this.available(var8,cell);
            }
         });
      }

      for (int var10 = 36; var10 <= 45; var10++) {
         this.addSlot(this.owner.inventoryMenu.getSlot(var10));
      }

      SimpleContainer var11 = var3 == null ? new SimpleContainer(108) : var3.inventory;

      for (int var12 = 0; var12 < 108; var12++) {
         this.addSlot(new Slot(var11, var12, 0, 0) {
            public boolean mayPlace(ItemStack var1) {
               return false;
            }

            public boolean isActive() {
               return KitMenu.this.looting();
            }
         });
      }

      for (int var13 = 9; var13 < 36; var13++) {
         this.addSlot(new Slot(var2, var13, 0, 0) {
            public boolean mayPlace(ItemStack var1) {
               return !KitMenu.this.restricted();
            }
         });
      }

      KitAccessorySlots.append(this.owner, this::addSlot);

      if (this.owner instanceof ServerPlayer) {
         this.refresh();
         this.pockets.addListener(var1x -> this.writeChanges());
      }
   }

   public boolean available(int var1) {
      return this.capacity(var1)>0;
   }

   public int capacity(int group) { return ClothPocketCapacity.decode(this.mask.get(),group); }
   public boolean available(int group,int cell) { return cell>=0 && cell<this.capacity(group); }

   public boolean looting() {
      return (this.mode.get() & 1) != 0;
   }

   public boolean restricted() {
      return (this.mode.get() & 2) != 0;
   }

   private void refresh() {
      Player var2 = this.owner;
      if (this.owner instanceof ServerPlayer) {
         ServerPlayer var1 = (ServerPlayer)var2;
         if (this.restricted()) {
            ItemStack[] var3 = Pockets.worn(this.owner);
            int var4 = 0;
            this.refreshing = true;

            try {
               for (int var5 = 0; var5 < 3; var5++) {
                  var4=ClothPocketCapacity.encode(var4,var5,Pockets.capacity(var3[var5]));

                  if (var5 == 2) {
                     Pockets.migrate(var1, var3[var5]);
                  }

                  ItemContainerContents var6 = (ItemContainerContents)var3[var5].get(DataComponents.CONTAINER);
                  if (this.bound[var5] != var3[var5] || this.previous[var5] != var6) {
                     this.bound[var5] = var3[var5];
                     this.previous[var5] = var6;
                     NonNullList var7 = Pockets.contents(var3[var5]);

                     for (int var8 = 0; var8 < 9; var8++) {
                        this.pockets.setItem(var5 * 9 + var8, (ItemStack)var7.get(var8));
                     }
                  }
               }

               this.mask.set(var4);
            } finally {
               this.refreshing = false;
            }

            return;
         }
      }
   }

   private void writeChanges() {
      if (!this.refreshing) {
         for (int var1 = 0; var1 < 3; var1++) {
            if (!this.bound[var1].isEmpty()) {
               NonNullList var2 = NonNullList.withSize(9, ItemStack.EMPTY);

               for (int var3 = 0; var3 < 9; var3++) {
                  var2.set(var3, this.pockets.getItem(var1 * 9 + var3));
               }

               Pockets.store(this.bound[var1], var2);
               this.previous[var1] = (ItemContainerContents)this.bound[var1].get(DataComponents.CONTAINER);
            }
         }
      }
   }

   public void broadcastChanges() {
      this.refresh();
      super.broadcastChanges();
   }

   public boolean stillValid(Player var1) {
      if (var1 == this.owner && var1.isAlive() && !var1.isSpectator() && !var1.isCreative()) {
         return var1 instanceof ServerPlayer var2 && this.restricted() != Kit.active(var2)
            ? false
            : this.bag == null || this.bag.isAlive() && var1.level() == this.bag.level() && var1.distanceToSqr(this.bag) <= 25.0;
      } else {
         return false;
      }
   }

   public void clicked(int var1, int var2, ClickType var3, Player var4) {
      if (this.stillValid(var4)) {
         if (var1 >= KitAccessorySlots.MASK && var1 < this.slots.size() && !this.getSlot(var1).isActive()) return;
         this.refresh();
         if(var1>=9 && var1<36 && !this.getSlot(var1).isActive())return;
         if (var1 < 0 || var1 >= this.slots.size() || var3 != ClickType.SWAP || !this.restricted() || Pockets.allows(var2, this.getSlot(var1).getItem())) {
            super.clicked(var1, var2, var3, var4);
            this.refresh();
         }
      }
   }

   public ItemStack quickMoveStack(Player var1, int var2) {
      Slot var3 = this.getSlot(var2);
      if (var3.isActive() && var3.hasItem() && var3.mayPickup(var1)) {
         ItemStack var4 = var3.getItem();
         ItemStack var5 = var4.copy();
         boolean var6 = false;
         // Prefer the actual equipment slot; never displace worn gear.
         if (!KitEquipmentRules.isEquipment(var2)) {
            int target=KitEquipmentRouting.target(var4);
            if(target>=0){
               var6=this.tryEquip(var4,target);
            }else if(target==KitEquipmentRules.UNKNOWN){
               for(int i=KitAccessorySlots.MASK;i<=KitAccessorySlots.DOGTAG&&!var6;i++)var6=this.tryEquip(var4,i);
               for(int i=5;i<=8&&!var6;i++)var6=this.tryEquip(var4,i);
            }
         }

         if (!var6 && (var2 < 9 || var2 >= 36)) {
            if (!this.restricted() && (var2 < 154 || var2 >= KitAccessorySlots.MASK)) {
               var6 = this.moveItemStackTo(var4, 154, 181, false);
            } else if (this.restricted() && Pockets.accepts(var4)) {
               var6 = this.moveItemStackTo(var4, 9, 36, false);
            }
         }

         if (!var6 && (var2 < 36 || var2 >= 45)) {
            if (this.restricted() && Pockets.pistol(var4)) {
               var6 = this.moveItemStackTo(var4, 38, 39, false);
            }

            if (!var6) {
               var6 = this.moveItemStackTo(var4, 36, 45, !Pockets.gun(var4));
            }
         }

         if (var6 && var5.getCount() != var4.getCount()) {
            if (var4.isEmpty()) {
               var3.setByPlayer(ItemStack.EMPTY);
            } else {
               var3.setChanged();
            }

            var3.onTake(var1, var4);
            return var5;
         } else {
            return ItemStack.EMPTY;
         }
      } else {
         return ItemStack.EMPTY;
      }
   }

   private boolean tryEquip(ItemStack stack,int id){
      Slot destination=this.getSlot(id);
      return destination.isActive()&&!destination.hasItem()&&destination.mayPlace(stack)
         &&this.moveItemStackTo(stack,id,id+1,false);
   }

   public void removed(Player var1) {
      super.removed(var1);
      if (!var1.level().isClientSide) {
         var1.inventoryMenu.removed(var1);
      }
   }
}

