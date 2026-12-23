package bin.cnpcplus.mixin.anvil;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.anvil.AnvilCraftHandler;
import top.cnpcplus.anvil.AnvilRecipeData;
import top.cnpcplus.anvil.AnvilRecipeRegistry;
import top.cnpcplus.anvil.client.AnvilClientData;
import top.cnpcplus.craftingview.RecipeAvailability;
import top.cnpcplus.quest.ItemProductionEvent;
import top.cnpcplus.quest.ItemProductionEvents;
import top.cnpcplus.quest.ProductionSlotAccess;

@Mixin(value = AnvilMenu.class, remap = false)
public abstract class MixinAnvilMenu extends ItemCombinerMenu {
   @Unique
   private String cnpcplus$productionRecipeId = "";

   protected MixinAnvilMenu(MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access) {
      super(type, id, inventory, access);
   }

   @Inject(method = "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"), require = 1, remap = false)
   private void cnpcplus$rewardCreativeNegativeCost(Player player, ItemStack stack, CallbackInfo ci) {
      this.cnpcplus$productionRecipeId = "";
      if (!player.level().isClientSide) {
         for (AnvilRecipeData recipe : AnvilRecipeRegistry.list(player.registryAccess())) {
            boolean direct = AnvilCraftHandler.matchesSlot(recipe.inputA, this.inputSlots.getItem(0), recipe.nameOnly)
               && AnvilCraftHandler.matchesSlot(recipe.inputB, this.inputSlots.getItem(1), recipe.nameOnly);
            boolean reverse = recipe.shapeless
               && AnvilCraftHandler.matchesSlot(recipe.inputA, this.inputSlots.getItem(1), recipe.nameOnly)
               && AnvilCraftHandler.matchesSlot(recipe.inputB, this.inputSlots.getItem(0), recipe.nameOnly);
            if (!recipe.result.isEmpty() && (direct || reverse) && RecipeAvailability.allows(recipe.availability, player)) {
               this.cnpcplus$productionRecipeId = Integer.toString(recipe.id);
               break;
            }
         }
      }

      int cost = ((AnvilMenu)this).getCost();
      if (!player.level().isClientSide && player.getAbilities().instabuild && cost < 0) {
         player.giveExperienceLevels(-cost);
      }
   }

   @Inject(method = "onTake", at = @At("TAIL"), require = 1, remap = false)
   private void cnpcplus$postProduction(Player player, ItemStack stack, CallbackInfo ci) {
      if (!player.level().isClientSide) {
         ItemStack output = ((ProductionSlotAccess)this.getSlot(this.getResultSlot())).cnpcplus$takeProduction(stack);
         if (!this.cnpcplus$productionRecipeId.isBlank()) {
            ItemProductionEvents.post(player, output, ItemProductionEvent.Source.ANVIL, this.access, "anvil", this.cnpcplus$productionRecipeId);
         }

         this.cnpcplus$productionRecipeId = "";
      }
   }

   @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
   private void cnpcplus$allowZeroNegativeCost(Player player, boolean canTake, CallbackInfoReturnable<Boolean> cir) {
      AnvilMenu self = (AnvilMenu)this;

      for (AnvilRecipeData recipe : player.level().isClientSide ? AnvilClientData.get() : AnvilRecipeRegistry.list(player.registryAccess())) {
         if (!recipe.result.isEmpty()
            && !recipe.inputA.isEmpty()
            && !recipe.inputB.isEmpty()
            && AnvilCraftHandler.matchesSlot(recipe.inputA, this.inputSlots.getItem(0), recipe.nameOnly)
            && AnvilCraftHandler.matchesSlot(recipe.inputB, this.inputSlots.getItem(1), recipe.nameOnly)) {
            if (!RecipeAvailability.allows(recipe.availability, player)) {
               cir.setReturnValue(false);
               return;
            }
            break;
         }
      }

      cir.setReturnValue(player.getAbilities().instabuild || player.experienceLevel >= self.getCost());
   }
}
