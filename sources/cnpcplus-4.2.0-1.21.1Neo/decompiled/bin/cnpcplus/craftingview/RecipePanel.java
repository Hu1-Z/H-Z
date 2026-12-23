package bin.cnpcplus.craftingview;

import bin.cnpcplus.recipe.CraftUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import noppes.npcs.controllers.data.RecipeCarpentry;

public final class RecipePanel {
   public static final int PANEL_WIDTH = 110;
   public static final int VISIBLE_PER_PAGE = 10;
   private final boolean anvil;
   private final List<RecipeView> all = new ArrayList<>();
   private final List<RecipeView> filtered = new ArrayList<>();
   private int scrollOffset;
   private int selectedIndex = -1;
   private boolean collapsed;
   public final EditBox searchField;

   public RecipePanel(boolean anvil) {
      this.anvil = anvil;
      this.searchField = new EditBox(Minecraft.getInstance().font, 0, 0, 100, 12, Component.empty());
      this.searchField.setBordered(true);
      this.searchField.setMaxLength(64);
      this.searchField.setResponder(s -> this.rebuildFiltered());
      this.reload();
   }

   public boolean isAnvil() {
      return this.anvil;
   }

   public boolean isCollapsed() {
      return this.collapsed;
   }

   public void toggleCollapsed() {
      this.collapsed = !this.collapsed;
   }

   public void reload() {
      this.all.clear();
      this.all.addAll(this.anvil ? RecipeAccess.getAnvilRecipes() : RecipeAccess.getGlobalRecipes());
      this.rebuildFiltered();
   }

   public void rebuildFiltered() {
      String q = this.searchField.getValue();
      if (q == null) {
         q = "";
      }

      q = q.trim().toLowerCase(Locale.ROOT);
      this.filtered.clear();

      for (RecipeView r : this.all) {
         if (q.isEmpty() || this.matchSearch(r, q)) {
            this.filtered.add(r);
         }
      }

      this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, this.filtered.size() - 10));
      if (this.selectedIndex >= this.filtered.size()) {
         this.selectedIndex = -1;
      }
   }

   private boolean matchSearch(RecipeView r, String q) {
      if (r.name != null && r.name.toLowerCase(Locale.ROOT).contains(q)) {
         return true;
      }

      ItemStack out = r.getRecipeOutput();
      return out != null && !out.isEmpty() && out.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q);
   }

   public void scroll(int delta) {
      int max = Math.max(0, this.filtered.size() - 10);
      this.scrollOffset = Math.max(0, Math.min(max, this.scrollOffset + delta));
   }

   public int getScrollOffset() {
      return this.scrollOffset;
   }

   public int getFilteredSize() {
      return this.filtered.size();
   }

   public int getVisiblePerPage() {
      return 10;
   }

   public List<RecipeView> getVisible() {
      int from = Math.min(this.scrollOffset, this.filtered.size());
      int to = Math.min(from + 10, this.filtered.size());
      return this.filtered.subList(from, to);
   }

   public void selectRecipe(RecipeView recipe) {
      if (recipe == null) {
         this.selectedIndex = -1;
      } else {
         this.selectedIndex = this.filtered.indexOf(recipe);
      }
   }

   public RecipeView getSelectedRecipe() {
      return this.selectedIndex >= 0 && this.selectedIndex < this.filtered.size() ? this.filtered.get(this.selectedIndex) : null;
   }

   public int getSelectedVisibleIndex() {
      if (this.selectedIndex < 0) {
         return -1;
      }

      int vis = this.selectedIndex - this.scrollOffset;
      return vis >= 0 && vis < 10 ? vis : -1;
   }

   public int getPanelX(int guiLeft) {
      return guiLeft - 110 - 4;
   }

   public boolean isCraftable(RecipeView view) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) {
         return false;
      }

      Inventory inv = mc.player.getInventory();
      RecipeCarpentry recipe = this.anvil ? RecipeAccess.getAnvil(view.id) : RecipeAccess.getGlobal(view.id);
      if (recipe == null) {
         return false;
      }

      NonNullList<Ingredient> ings = recipe.getIngredients();
      if (ings == null) {
         return false;
      }

      for (Ingredient ing : ings) {
         if (ing != null && !ing.isEmpty()) {
            ItemStack[] arr = ing.getItems();
            if (arr.length != 0) {
               ItemStack required = arr[0];
               boolean found = false;

               for (int i = 0; i < inv.items.size(); i++) {
                  ItemStack s = (ItemStack)inv.items.get(i);
                  if (!s.isEmpty() && CraftUtils.matches(s, required, recipe.ignoreDamage, recipe.ignoreNBT)) {
                     found = true;
                     break;
                  }
               }

               if (!found) {
                  return false;
               }
            }
         }
      }

      return true;
   }
}
