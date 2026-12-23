package bin.cnpcplus.mixin.smithing;

import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.craftingview.RecipeAvailability;
import top.cnpcplus.smithing.CustomSmithingRecipe;
import top.cnpcplus.smithing.SmithingMenuAccess;

@Mixin(value = SmithingMenu.class, remap = false)
public abstract class MixinSmithingMenu extends ItemCombinerMenu implements SmithingMenuAccess {
   @Shadow
   @Final
   private Level level;
   @Shadow
   @Final
   @Mutable
   private List<RecipeHolder<SmithingRecipe>> recipes;
   @Shadow
   private RecipeHolder<SmithingRecipe> selectedRecipe;

   protected MixinSmithingMenu(MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access) {
      super(type, id, inventory, access);
   }

   @Shadow
   public abstract void createResult();

   @Inject(method = "createResult", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$availableResult(CallbackInfo ci) {
      SmithingRecipeInput input = new SmithingRecipeInput(this.inputSlots.getItem(0), this.inputSlots.getItem(1), this.inputSlots.getItem(2));
      this.selectedRecipe = null;
      this.resultSlots.setItem(0, ItemStack.EMPTY);

      for (RecipeHolder<SmithingRecipe> holder : this.level.getRecipeManager().getRecipesFor(RecipeType.SMITHING, input, this.level)) {
         if (!(holder.value() instanceof CustomSmithingRecipe recipe && !RecipeAvailability.allows(recipe.availability, this.player))) {
            ItemStack output = ((SmithingRecipe)holder.value()).assemble(input, this.level.registryAccess());
            if (output.isItemEnabled(this.level.enabledFeatures())) {
               this.selectedRecipe = holder;
               this.resultSlots.setRecipeUsed(holder);
               this.resultSlots.setItem(0, output);
               break;
            }
         }
      }

      ci.cancel();
   }

   @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$availablePickup(Player player, boolean hasStack, CallbackInfoReturnable<Boolean> cir) {
      if (this.selectedRecipe != null
         && this.selectedRecipe.value() instanceof CustomSmithingRecipe recipe
         && !RecipeAvailability.allows(recipe.availability, player)) {
         cir.setReturnValue(false);
      }
   }

   @Override
   public void cnpcplus$refreshRecipes() {
      this.recipes = this.level.getRecipeManager().getAllRecipesFor(RecipeType.SMITHING);
      this.selectedRecipe = null;
      this.createResult();
   }
}
