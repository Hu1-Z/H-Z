package top.cnpcplus.mixin;

import java.util.Arrays;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.station.StationRecipe;
import top.cnpcplus.station.StationRecipes;

@Mixin(value = CampfireBlockEntity.class, remap = false)
public class MixinCampfireRecipes {
   @Shadow
   @Final
   private NonNullList<ItemStack> items;
   @Shadow
   @Final
   private int[] cookingProgress;
   @Shadow
   @Final
   private int[] cookingTime;
   @Unique
   private final UUID[] cnpcplus$owners = new UUID[4];
   @Unique
   private final int[] cnpcplus$recipes = new int[4];

   @Inject(method = "<init>", at = @At("TAIL"), require = 1)
   private void cnpcplus$init(BlockPos pos, BlockState state, CallbackInfo ci) {
      Arrays.fill(this.cnpcplus$recipes, -1);
   }

   @Inject(method = "placeFood", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$place(LivingEntity entity, ItemStack stack, int time, CallbackInfoReturnable<Boolean> cir) {
      Player player = entity instanceof Player p ? p : null;
      CampfireBlockEntity block = (CampfireBlockEntity)this;
      boolean custom = StationRecipes.list(2, block.getLevel().isClientSide).stream().anyMatch(r -> r.matchesInputs(new ItemStack[]{stack}));
      StationRecipe recipe = custom ? StationRecipes.find(2, new ItemStack[]{stack}, player) : null;
      if (custom && recipe == null) {
         cir.setReturnValue(false);
      } else {
         for (int i = 0; i < 4; i++) {
            if (((ItemStack)this.items.get(i)).isEmpty()) {
               this.cnpcplus$owners[i] = player == null ? null : player.getUUID();
               this.cnpcplus$recipes[i] = recipe == null ? -1 : recipe.id;
               break;
            }
         }
      }
   }

   @Inject(method = "cookTick", at = @At("HEAD"), cancellable = true, require = 1)
   private static void cnpcplus$cook(Level level, BlockPos pos, BlockState state, CampfireBlockEntity block, CallbackInfo ci) {
      MixinCampfireRecipes self = (MixinCampfireRecipes)block;
      boolean changed = false;

      for (int i = 0; i < 4; i++) {
         ItemStack input = (ItemStack)self.items.get(i);
         if (!input.isEmpty()) {
            Player owner = self.cnpcplus$owners[i] == null ? null : level.getServer().getPlayerList().getPlayer(self.cnpcplus$owners[i]);
            boolean custom = self.cnpcplus$recipes[i] >= 0 || StationRecipes.hasMatch(2, new ItemStack[]{input});
            StationRecipe recipe = custom ? StationRecipes.find(2, new ItemStack[]{input}, owner) : null;
            if (!custom || recipe != null) {
               if (recipe != null) {
                  if (self.cnpcplus$recipes[i] != recipe.id) {
                     self.cookingProgress[i] = 0;
                  }

                  self.cnpcplus$recipes[i] = recipe.id;
                  self.cookingTime[i] = recipe.time;
               }

               changed = true;
               if (++self.cookingProgress[i] >= self.cookingTime[i]) {
                  SingleRecipeInput container = new SingleRecipeInput(input);
                  ItemStack output = recipe == null
                     ? level.getRecipeManager()
                        .getRecipeFor(RecipeType.CAMPFIRE_COOKING, container, level)
                        .map(r -> ((CampfireCookingRecipe)r.value()).assemble(container, level.registryAccess()))
                        .orElse(input.copy())
                     : recipe.outputs[0].copy();
                  if (output.isItemEnabled(level.enabledFeatures())) {
                     ItemEntity result = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, output);
                     result.setDefaultPickUpDelay();
                     if (self.cnpcplus$owners[i] != null) {
                        result.getPersistentData().putBoolean("CNPCPlusCampfireOutput", true);
                        result.getPersistentData().putUUID("CNPCPlusCampfireOwner", self.cnpcplus$owners[i]);
                        if (self.cnpcplus$recipes[i] >= 0) {
                           result.getPersistentData().putInt("CNPCPlusCampfireRecipe", self.cnpcplus$recipes[i]);
                        }
                     }

                     level.addFreshEntity(result);
                     self.items.set(i, ItemStack.EMPTY);
                     self.cnpcplus$owners[i] = null;
                     self.cnpcplus$recipes[i] = -1;
                     level.sendBlockUpdated(pos, state, state, 3);
                     level.gameEvent(GameEvent.BLOCK_CHANGE, pos, Context.of(state));
                  }
               }
            }
         }
      }

      if (changed) {
         block.setChanged();
      }

      ci.cancel();
   }

   @Inject(method = "loadAdditional", at = @At("TAIL"), require = 1)
   private void cnpcplus$load(CompoundTag tag, Provider registries, CallbackInfo ci) {
      for (int i = 0; i < 4; i++) {
         this.cnpcplus$owners[i] = tag.hasUUID("CNPCPlusOwner" + i) ? tag.getUUID("CNPCPlusOwner" + i) : null;
         this.cnpcplus$recipes[i] = tag.contains("CNPCPlusRecipe" + i) ? tag.getInt("CNPCPlusRecipe" + i) : -1;
      }
   }

   @Inject(method = "saveAdditional", at = @At("TAIL"), require = 1)
   private void cnpcplus$save(CompoundTag tag, Provider registries, CallbackInfo ci) {
      for (int i = 0; i < 4; i++) {
         if (this.cnpcplus$owners[i] != null) {
            tag.putUUID("CNPCPlusOwner" + i, this.cnpcplus$owners[i]);
         }

         tag.putInt("CNPCPlusRecipe" + i, this.cnpcplus$recipes[i]);
      }
   }
}
