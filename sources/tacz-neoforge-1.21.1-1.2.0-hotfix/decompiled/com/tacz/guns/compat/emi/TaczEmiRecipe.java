package com.tacz.guns.compat.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class TaczEmiRecipe implements EmiRecipe {
   private final EmiRecipeCategory category;
   private final ResourceLocation id;
   private final TaczEmiRecipe.Layout layout;
   private final List<EmiIngredient> inputs;
   private final List<EmiStack> outputs;
   private final Component header;
   private final Component footer;
   private final EmiIngredient extraInput;
   private final ResourceLocation selectionRecipeId;

   public TaczEmiRecipe(
      EmiRecipeCategory category,
      ResourceLocation id,
      TaczEmiRecipe.Layout layout,
      List<EmiIngredient> inputs,
      List<EmiStack> outputs,
      Component header,
      Component footer,
      EmiIngredient extraInput,
      ResourceLocation selectionRecipeId
   ) {
      this.category = category;
      this.id = id;
      this.layout = layout;
      this.inputs = List.copyOf(inputs);
      this.outputs = List.copyOf(outputs);
      this.header = header;
      this.footer = footer;
      this.extraInput = extraInput;
      this.selectionRecipeId = selectionRecipeId;
   }

   public EmiRecipeCategory getCategory() {
      return this.category;
   }

   public ResourceLocation getId() {
      return this.id;
   }

   public List<EmiIngredient> getInputs() {
      return this.extraInput != null && !this.extraInput.isEmpty() ? Stream.concat(this.inputs.stream(), Stream.of(this.extraInput)).toList() : this.inputs;
   }

   public List<EmiStack> getOutputs() {
      return this.outputs;
   }

   public int getDisplayWidth() {
      return this.layout == TaczEmiRecipe.Layout.GUN_SMITH_TABLE ? 180 : 162;
   }

   public int getDisplayHeight() {
      return switch (this.layout) {
         case GUN_SMITH_TABLE -> 54;
         case ATTACHMENT_QUERY -> 204;
         case GUN_ATTACHMENT_QUERY, AMMO_QUERY -> 156;
         case GUN_AMMO_QUERY -> 58;
      };
   }

   public boolean supportsRecipeTree() {
      return this.layout == TaczEmiRecipe.Layout.GUN_SMITH_TABLE;
   }

   public boolean isGunSmithTableRecipe() {
      return this.layout == TaczEmiRecipe.Layout.GUN_SMITH_TABLE && this.selectionRecipeId != null;
   }

   public ResourceLocation getSelectionRecipeId() {
      return this.selectionRecipeId;
   }

   public void addWidgets(WidgetHolder widgets) {
      switch (this.layout) {
         case GUN_SMITH_TABLE:
            this.addGunSmithTableWidgets(widgets);
            break;
         case ATTACHMENT_QUERY:
            this.addAttachmentQueryWidgets(widgets);
            break;
         case GUN_ATTACHMENT_QUERY:
         case AMMO_QUERY:
            this.addGridWidgets(widgets);
            break;
         case GUN_AMMO_QUERY:
            this.addGunAmmoWidgets(widgets);
      }
   }

   private void addGunSmithTableWidgets(WidgetHolder widgets) {
      this.addOutput(widgets, 3, 12);
      widgets.addTexture(EmiTexture.EMPTY_ARROW, 30, 12);
      int size = this.inputs.size();
      if (size < 7) {
         for (int i = 0; i < size; i++) {
            widgets.addSlot(this.inputs.get(i), 55 + 20 * i, 12);
         }
      } else {
         for (int i = 0; i < size; i++) {
            int row = i < 6 ? 0 : 1;
            int column = i < 6 ? i : i - 6;
            widgets.addSlot(this.inputs.get(i), 55 + 20 * column, 2 + 20 * row);
         }
      }
   }

   private void addAttachmentQueryWidgets(WidgetHolder widgets) {
      this.addOutput(widgets, 72, 20);
      this.addGridInputs(widgets, 0, 56, 9);
      if (this.extraInput != null && !this.extraInput.isEmpty()) {
         int lastIndex = this.inputs.size();
         int column = lastIndex % 9;
         int row = lastIndex / 9;
         widgets.addSlot(this.extraInput, column * 18, 56 + row * 18);
         widgets.addText(Component.translatable("jei.tacz.attachment_query.more"), 118, 186, 5592405, false);
      }
   }

   private void addGridWidgets(WidgetHolder widgets) {
      this.addOutput(widgets, 73, 1);
      if (this.header != null) {
         widgets.addText(this.header, 1, 22, 5592405, false);
      }

      this.addGridInputs(widgets, 1, 35, 9);
      if (this.footer != null) {
         widgets.addText(this.footer, 1, 145, 5592405, false);
      }
   }

   private void addGunAmmoWidgets(WidgetHolder widgets) {
      this.addOutput(widgets, 73, 1);
      if (this.header != null) {
         widgets.addText(this.header, 1, 24, 5592405, false);
      }

      if (!this.inputs.isEmpty()) {
         widgets.addSlot(this.inputs.getFirst(), 73, 39);
      }
   }

   private void addGridInputs(WidgetHolder widgets, int xOffset, int yOffset, int columns) {
      for (int i = 0; i < this.inputs.size(); i++) {
         widgets.addSlot(this.inputs.get(i), xOffset + i % columns * 18, yOffset + i / columns * 18);
      }
   }

   private void addOutput(WidgetHolder widgets, int x, int y) {
      if (!this.outputs.isEmpty()) {
         widgets.addSlot((EmiIngredient)this.outputs.getFirst(), x, y).large(true).recipeContext(this);
      }
   }

   public enum Layout {
      GUN_SMITH_TABLE,
      ATTACHMENT_QUERY,
      GUN_ATTACHMENT_QUERY,
      GUN_AMMO_QUERY,
      AMMO_QUERY;
   }
}
