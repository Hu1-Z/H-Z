package snownee.kiwi.mixin.customization.fastsuite;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import snownee.kiwi.customization.block.family.StonecutterRecipeMaker;

@Pseudo
@Mixin(targets = "dev.shadowsoffire.fastsuite.AuxRecipeManager")
public class AuxRecipeManagerMixin {
   @ModifyReturnValue(method = "getRecipesFor", at = @At("RETURN"))
   private <C extends RecipeInput, T extends Recipe<C>> List<RecipeHolder<T>> kiwi$addFakeStonecutterRecipes(
      List<RecipeHolder<T>> recipes, RecipeType<T> pRecipeType, C pInventory
   ) {
      return pRecipeType == RecipeType.STONECUTTING ? StonecutterRecipeMaker.appendRecipesFor(recipes, pInventory) : recipes;
   }

   @ModifyReturnValue(method = "getRecipeFor", at = @At("RETURN"))
   private <C extends RecipeInput, T extends Recipe<C>> Optional<RecipeHolder<T>> kiwi$injectFakeStonecutterRecipe(
      Optional<RecipeHolder<T>> original, RecipeType<T> pRecipeType, C pInventory, Level level, @Nullable RecipeHolder<T> pLastRecipe
   ) {
      return pRecipeType == RecipeType.STONECUTTING && original.isEmpty()
         ? StonecutterRecipeMaker.appendRecipesFor(List.of(), pInventory).stream().findAny()
         : original;
   }
}
