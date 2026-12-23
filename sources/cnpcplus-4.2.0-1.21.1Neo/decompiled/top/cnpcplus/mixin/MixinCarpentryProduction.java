package top.cnpcplus.mixin;

import bin.cnpcplus.recipe.id.RecipeIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.containers.ContainerCarpentryBench;
import noppes.npcs.containers.SlotNpcCrafting;
import noppes.npcs.controllers.RecipeController;
import noppes.npcs.controllers.data.RecipeCarpentry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.quest.ItemProductionEvent;
import top.cnpcplus.quest.ItemProductionEvents;
import top.cnpcplus.quest.ProductionSlotAccess;

@Mixin(value = SlotNpcCrafting.class, remap = false)
public abstract class MixinCarpentryProduction {
   @Unique
   private String cnpcplus$recipeId = "";

   @Inject(method = "onTake", at = @At("HEAD"), remap = false, require = 1)
   private void cnpcplus$rememberRecipe(Player player, ItemStack stack, CallbackInfo ci) {
      this.cnpcplus$recipeId = "";
      if (!player.level().isClientSide && player.containerMenu instanceof ContainerCarpentryBench menu && RecipeController.instance != null) {
         RecipeCarpentry recipe = RecipeController.instance.findMatchingRecipe(menu.craftMatrix);
         if (recipe != null && !recipe.getResult().isEmpty()) {
            ResourceLocation id = RecipeIds.INSTANCE.locationOf(recipe);
            if (id != null) {
               this.cnpcplus$recipeId = id.toString();
            }
         }
      }
   }

   @Inject(method = "onTake", at = @At("TAIL"), remap = false, require = 1)
   private void cnpcplus$carpentryProduction(Player player, ItemStack stack, CallbackInfo ci) {
      if (!player.level().isClientSide && player.containerMenu instanceof ContainerCarpentryBench menu) {
         ItemStack var6 = ((ProductionSlotAccess)this).cnpcplus$takeProduction(stack);
         if (!this.cnpcplus$recipeId.isBlank()) {
            ItemProductionEvents.post(
               player,
               var6,
               ItemProductionEvent.Source.CARPENTRY,
               player.level(),
               ((CarpentryBenchAccess)menu).cnpcplus$pos(),
               var6.getCount(),
               "carpentry",
               this.cnpcplus$recipeId
            );
            this.cnpcplus$recipeId = "";
         }
      }
   }
}
