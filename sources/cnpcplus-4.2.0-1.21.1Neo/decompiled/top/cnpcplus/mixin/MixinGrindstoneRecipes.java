package top.cnpcplus.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.quest.ItemProductionEvent;
import top.cnpcplus.quest.ItemProductionEvents;
import top.cnpcplus.quest.ProductionSlotAccess;
import top.cnpcplus.station.StationRecipe;
import top.cnpcplus.station.StationRecipes;

@Mixin(value = GrindstoneMenu.class, remap = false)
public abstract class MixinGrindstoneRecipes extends AbstractContainerMenu {
   @Shadow
   @Final
   private Container resultSlots;
   @Shadow
   @Final
   private Container repairSlots;
   @Shadow
   @Final
   private ContainerLevelAccess access;
   @Unique
   private Player cnpcplus$player;

   protected MixinGrindstoneRecipes(MenuType<?> type, int id) {
      super(type, id);
   }

   @Inject(
      method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
      at = @At("TAIL"),
      require = 1
   )
   private void cnpcplus$slots(int id, Inventory inventory, ContainerLevelAccess levelAccess, CallbackInfo ci) {
      this.cnpcplus$player = inventory.player;

      for (int i = 0; i < 2; i++) {
         Slot old = (Slot)this.slots.get(i);
         Slot slot = new Slot(this.repairSlots, i, old.x, old.y);
         slot.index = i;
         this.slots.set(i, slot);
      }

      final Slot old = (Slot)this.slots.get(2);
      Slot slot = new Slot(this.resultSlots, 0, old.x, old.y) {
         public boolean mayPlace(ItemStack stack) {
            return false;
         }

         public boolean mayPickup(Player player) {
            ItemStack[] inputs = new ItemStack[]{MixinGrindstoneRecipes.this.repairSlots.getItem(0), MixinGrindstoneRecipes.this.repairSlots.getItem(1)};
            boolean custom = StationRecipes.list(0, player.level().isClientSide).stream().anyMatch(r -> r.matchesInputs(inputs));
            StationRecipe recipe = StationRecipes.find(0, inputs, player);
            return !custom || recipe != null && (player.getAbilities().instabuild || player.experienceLevel >= recipe.experience);
         }

         public void onTake(Player player, ItemStack stack) {
            StationRecipe recipe = StationRecipes.find(
               0, new ItemStack[]{MixinGrindstoneRecipes.this.repairSlots.getItem(0), MixinGrindstoneRecipes.this.repairSlots.getItem(1)}, player
            );
            if (recipe == null) {
               old.onTake(player, stack);
            } else {
               if (!player.level().isClientSide) {
                  ItemStack output = ((ProductionSlotAccess)this).cnpcplus$takeProduction(stack);
                  ItemProductionEvents.post(
                     player, output, ItemProductionEvent.Source.GRINDSTONE, MixinGrindstoneRecipes.this.access, "grindstone", Integer.toString(recipe.id)
                  );
                  if (!player.getAbilities().instabuild) {
                     player.giveExperienceLevels(-recipe.experience);
                  }

                  ItemStack top = MixinGrindstoneRecipes.this.repairSlots.getItem(0).copy();
                  ItemStack bottom = MixinGrindstoneRecipes.this.repairSlots.getItem(1).copy();
                  int[] matched = recipe.matchSlots(new ItemStack[]{top, bottom});
                  top.shrink(recipe.inputs[matched[0]].getCount());
                  bottom.shrink(recipe.inputs[matched[1]].getCount());
                  MixinGrindstoneRecipes.this.repairSlots.setItem(0, top);
                  MixinGrindstoneRecipes.this.repairSlots.setItem(1, bottom);
                  MixinGrindstoneRecipes.this.access.execute((level, pos) -> level.levelEvent(1042, pos, 0));
               }
            }
         }
      };
      slot.index = 2;
      this.slots.set(2, slot);
   }

   @Inject(method = "createResult", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$result(CallbackInfo ci) {
      ItemStack[] inputs = new ItemStack[]{this.repairSlots.getItem(0), this.repairSlots.getItem(1)};
      if (this.cnpcplus$player != null && StationRecipes.list(0, this.cnpcplus$player.level().isClientSide).stream().anyMatch(r -> r.matchesInputs(inputs))) {
         StationRecipe recipe = StationRecipes.find(0, inputs, this.cnpcplus$player);
         this.resultSlots.setItem(0, recipe == null ? ItemStack.EMPTY : recipe.outputs[0].copy());
         this.broadcastChanges();
         ci.cancel();
      }
   }

   @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$quickTake(Player player, int slot, CallbackInfoReturnable<ItemStack> cir) {
      if (slot == 2 && !((Slot)this.slots.get(2)).mayPickup(player)) {
         cir.setReturnValue(ItemStack.EMPTY);
      }
   }
}
