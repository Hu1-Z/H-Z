package com.tacz.guns.inventory;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.config.sync.SyncConfig;
import com.tacz.guns.crafting.GunSmithTableIngredient;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.network.message.ServerMessageCraft;
import com.tacz.guns.resource.filter.RecipeFilter;
import com.tacz.guns.resource.index.CommonBlockIndex;
import com.tacz.guns.resource.pojo.data.block.TabConfig;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.network.IContainerFactory;

public class GunSmithTableMenu extends AbstractContainerMenu {
   public static final MenuType<GunSmithTableMenu> TYPE = new MenuType((IContainerFactory)(id, inventory, buf) -> {
      ResourceLocation resourceLocation = null;
      if (buf != null) {
         resourceLocation = buf.readResourceLocation();
      }

      return new GunSmithTableMenu(id, inventory, resourceLocation);
   }, FeatureFlags.DEFAULT_FLAGS);
   private final ResourceLocation blockId;
   private final RecipeFilter filter;
   @Nullable
   private ResourceLocation requestedRecipeId;

   public GunSmithTableMenu(int id, Inventory inventory, @Nullable ResourceLocation resourceLocation) {
      super(TYPE, id);
      this.blockId = resourceLocation;
      this.filter = TimelessAPI.getCommonBlockIndex(this.getBlockId()).map(CommonBlockIndex::getFilter).orElse(null);
   }

   @Nullable
   public ResourceLocation getBlockId() {
      return this.blockId;
   }

   public boolean canSelectRecipe(ResourceLocation recipeId, RecipeManager recipeManager) {
      if (this.blockId != null && !TimelessAPI.getCommonBlockIndex(this.blockId).isEmpty()) {
         GunSmithTableRecipe recipe = this.getRecipe(recipeId, recipeManager);
         if (recipe == null) {
            return false;
         } else {
            return DefaultAssets.DEFAULT_BLOCK_ID.equals(this.blockId) && !SyncConfig.ENABLE_TABLE_FILTER.get()
               ? TabConfig.DEFAULT_TABS.stream().anyMatch(tab -> tab.id().equals(recipe.getTab()))
               : true;
         }
      } else {
         return false;
      }
   }

   public void requestRecipeSelection(ResourceLocation recipeId) {
      this.requestedRecipeId = recipeId;
   }

   @Nullable
   public ResourceLocation consumeRecipeSelection() {
      ResourceLocation recipeId = this.requestedRecipeId;
      this.requestedRecipeId = null;
      return recipeId;
   }

   public ItemStack quickMoveStack(Player player, int pIndex) {
      return ItemStack.EMPTY;
   }

   public boolean stillValid(Player player) {
      return player.isAlive();
   }

   @Nullable
   private GunSmithTableRecipe getRecipe(ResourceLocation recipeId, RecipeManager recipeManager) {
      if ((!DefaultAssets.DEFAULT_BLOCK_ID.equals(this.getBlockId()) || (Boolean)SyncConfig.ENABLE_TABLE_FILTER.get())
         && this.filter != null
         && !this.filter.contains(recipeId)) {
         return null;
      }

      RecipeHolder<?> holder = (RecipeHolder<?>)recipeManager.byKey(recipeId).orElse(null);
      if (holder != null && holder.value() instanceof GunSmithTableRecipe gunSmithTableRecipe) {
         boolean flag = TimelessAPI.getCommonBlockIndex(this.getBlockId())
            .map(blockIndex -> blockIndex.getData().getTabs().stream().noneMatch(tab -> tab.id().equals(gunSmithTableRecipe.getTab())))
            .orElse(true);
         if (DefaultAssets.DEFAULT_BLOCK_ID.equals(this.getBlockId()) && !(Boolean)SyncConfig.ENABLE_TABLE_FILTER.get()) {
            flag = false;
         }

         return flag ? null : gunSmithTableRecipe;
      } else {
         return null;
      }
   }

   public void doCraft(ResourceLocation recipeId, Player player) {
      GunSmithTableRecipe recipe = this.getRecipe(recipeId, player.level().getRecipeManager());
      if (recipe != null) {
         Optional.ofNullable((IItemHandler)player.getCapability(ItemHandler.ENTITY, null)).ifPresent(handler -> {
            if (!player.isCreative()) {
               Int2IntArrayMap recordCount = new Int2IntArrayMap();

               for (GunSmithTableIngredient ingredient : recipe.getInputs()) {
                  int count = 0;

                  for (int slotIndex = 0; slotIndex < handler.getSlots(); slotIndex++) {
                     ItemStack stack = handler.getStackInSlot(slotIndex);
                     int stackCount = stack.getCount();
                     if (!stack.isEmpty() && ingredient.getIngredient().test(stack)) {
                        count += stackCount;
                        if (count > ingredient.getCount()) {
                           int remaining = count - ingredient.getCount();
                           recordCount.put(slotIndex, stackCount - remaining);
                           break;
                        }

                        recordCount.put(slotIndex, stackCount);
                     }
                  }

                  if (count < ingredient.getCount()) {
                     return;
                  }
               }

               IntIterator var15 = recordCount.keySet().iterator();

               while (var15.hasNext()) {
                  int slotIndex = (Integer)var15.next();
                  handler.extractItem(slotIndex, recordCount.get(slotIndex), false);
               }
            }

            Level level = player.level();
            if (!level.isClientSide) {
               ItemStack result = recipe.getResultItem(level.registryAccess());
               int stackLimit = Math.max(1, Math.min(result.getMaxStackSize(), 127));

               while (!result.isEmpty()) {
                  ItemStack stack = result.split(stackLimit);
                  ItemEntity itemEntity = new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), stack);
                  itemEntity.setPickUpDelay(0);
                  level.addFreshEntity(itemEntity);
               }
            }

            player.inventoryMenu.broadcastFullState();
            NetworkHandler.sendToClientPlayer(new ServerMessageCraft(this.containerId), player);
         });
      }
   }
}
