package com.tryken.trydeas_meleez.client.screen;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tryken.trydeas_meleez.client.gui.widget.CustomColorButton;
import com.tryken.trydeas_meleez.client.renderer.InventorTableDisplay;
import com.tryken.trydeas_meleez.container.InventorTableContainer;
import com.tryken.trydeas_meleez.network.PacketCraftItemC2S;
import com.tryken.trydeas_meleez.recipe.GuiRecipeLoader;
import com.tryken.trydeas_meleez.util.WeaponList;
import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import com.tryken.trydeas_meleez.util.WeaponStats;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.network.PacketDistributor;

public class InventorTableScreen extends AbstractContainerScreen<InventorTableContainer> {
   private int lastInventoryUpdateCount = -1;
   private final List<ItemStack[]> recipeDisplayList = new ArrayList<>();
   private final List<Boolean> ingredientStatusList = new ArrayList<>();
   private ItemStack hoveredIngredientStack = ItemStack.EMPTY;
   private int hoveredIngredientIndex = -1;
   private final List<String> ingredientTagNames = new ArrayList<>();
   private static final int INGREDIENT_ROWS = 2;
   private static final int INGREDIENT_COLUMNS = 4;
   private static final int INGREDIENT_SLOT_SIZE = 18;
   private static final int INGREDIENT_GRID_X = 162;
   private static final int INGREDIENT_GRID_Y = 101;
   private static final int INGREDIENT_GRID_W = 72;
   private static final int INGREDIENT_GRID_H = 36;
   private static final int INGREDIENT_SCROLLBAR_WIDTH = 5;
   private float ingredientScrollOffset = 0.0F;
   private boolean draggingIngredientScrollbar = false;
   private float ingredientScrollbarDragStartOffset = 0.0F;
   private double ingredientScrollbarDragStartY = 0.0;
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "textures/gui/inventor_table_gui.png");
   private static final int TEX_W = 255;
   private static final int TEX_H = 166;
   private static final int LIST_X = 12;
   private static final int LIST_Y = 18;
   private static final int LIST_W = 72;
   private static final int LIST_H = 133;
   private static final int ITEM_SIZE = 18;
   private static final int ITEMS_PER_ROW = 4;
   private static final int ROW_H_NEW = 18;
   private static final int BORDER_COLOR = -13421773;
   private static final int BORDER_COLOR_SLOT = -12303292;
   private static final int BORDER_COLOR_OUT = -5855578;
   private static final int ITEM_POS_X = 170;
   private static final int ITEM_POS_Y = 52;
   private static final float ITEM_SCALE = 40.0F;
   private static final int VIEWER_AREA_W = 130;
   private static final int VIEWER_AREA_H = 70;
   private static final int SCROLLBAR_WIDTH = 6;
   private static final int SCROLLBAR_X_OFFSET = 0;
   private static final int SCROLLBAR_COLOR_TRACK = -13421773;
   private static final int SCROLLBAR_COLOR_THUMB = -7829368;
   private static final int SCROLLBAR_COLOR_THUMB_HOVER = -4473925;
   private ItemStack hoveredStack = ItemStack.EMPTY;
   private boolean dragging = false;
   private double lastMouseX;
   private float rotX = 0.0F;
   private boolean draggingScrollbar = false;
   private float scrollbarDragStartOffset;
   private double scrollbarDragStartY;
   private List<ItemStack> weaponList = new ArrayList<>();
   private int selectedIndex = -1;
   private ItemStack selectedStack = ItemStack.EMPTY;
   private float scrollOffset = 0.0F;

   public InventorTableScreen(InventorTableContainer menu, Inventory inv, Component title) {
      super(menu, inv, title);
      this.imageWidth = 255;
      this.imageHeight = 166;
   }

   private int getDurability(ItemStack stack) {
      return stack.getMaxDamage() - stack.getDamageValue();
   }

   private double getWeaponDamage(ItemStack stack) {
      if (stack.isEmpty()) {
         return 0.0;
      }

      double total = 0.0;
      ItemAttributeModifiers attributeModifiers = stack.getAttributeModifiers();

      for (Entry entry : attributeModifiers.modifiers()) {
         if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)) {
            total += entry.modifier().amount();
         }
      }

      return total;
   }

   private double getWeaponSpeed(ItemStack stack) {
      if (stack.isEmpty()) {
         return 0.0;
      }

      double total = 0.0;
      ItemAttributeModifiers attributeModifiers = stack.getAttributeModifiers();

      for (Entry entry : attributeModifiers.modifiers()) {
         if (entry.attribute().equals(Attributes.ATTACK_SPEED)) {
            total += entry.modifier().amount();
         }
      }

      return total;
   }

   private void loadRecipeFor(ItemStack weapon) {
      this.recipeDisplayList.clear();
      this.ingredientStatusList.clear();
      this.ingredientTagNames.clear();
      if (weapon != null && !weapon.isEmpty()) {
         List<GuiRecipeLoader.RecipeIngredient> ingredients = GuiRecipeLoader.getRecipeFor(weapon);
         Player player = Minecraft.getInstance().player;
         if (player != null) {
            Inventory playerInventory = player.getInventory();

            for (GuiRecipeLoader.RecipeIngredient ing : ingredients) {
               Ingredient ingredient = ing.ingredient();
               ItemStack[] itemsFromIngredient = ingredient.getItems();
               if (itemsFromIngredient.length > 0) {
                  this.ingredientTagNames.add(ing.tagName());
                  ItemStack[] displayStacks = new ItemStack[itemsFromIngredient.length];

                  for (int i = 0; i < itemsFromIngredient.length; i++) {
                     displayStacks[i] = new ItemStack(itemsFromIngredient[i].getItem(), ing.count());
                  }

                  this.recipeDisplayList.add(displayStacks);
                  int countNeeded = ing.count();
                  int countFound = 0;

                  for (ItemStack stackInInventory : playerInventory.items) {
                     if (ingredient.test(stackInInventory)) {
                        countFound += stackInInventory.getCount();
                     }
                  }

                  this.ingredientStatusList.add(player.isCreative() || countFound >= countNeeded);
               }
            }
         }
      }
   }

   private void drawScaledString(GuiGraphics g, Component text, int x, int y, int color, float scale) {
      PoseStack ps = g.pose();
      ps.pushPose();
      ps.translate(x, y, 0.0F);
      ps.scale(scale, scale, 1.0F);
      g.drawString(this.font, text, 0, 0, color, false);
      ps.popPose();
   }

   protected void init() {
      super.init();
      this.titleLabelX = 10;
      this.titleLabelY = 6;
      this.weaponList = WeaponList.WEAPONS_TO_DISPLAY;
      if (!this.weaponList.isEmpty()) {
         this.selectedIndex = 0;
         this.selectedStack = this.weaponList.get(0).copy();
         this.loadRecipeFor(this.selectedStack);
      }

      int buttonX = this.leftPos + 166;
      int buttonY = this.topPos + 139;
      int baseColor = -12566464;
      int hoverColor = -11184811;
      this.addRenderableWidget(
         new CustomColorButton(
            buttonX,
            buttonY,
            65,
            14,
            Component.translatable("gui.trydeas_meleez.inventor_table.craft_button"),
            this::onCraftButtonPressed,
            baseColor,
            hoverColor,
            -5855578
         )
      );
   }

   private void onCraftButtonPressed(Button button) {
      if (this.selectedIndex != -1) {
         Item selectedItem = this.weaponList.get(this.selectedIndex).getItem();
         ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(selectedItem);
         if (itemId != null) {
            PacketDistributor.sendToServer(new PacketCraftItemC2S(itemId), new CustomPacketPayload[0]);
         }
      }

      this.setFocused(null);
   }

   protected void renderBg(GuiGraphics g, float partialTicks, int mouseX, int mouseY) {
      g.blit(TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 255, 166);
      this.renderScrollableList(g, mouseX, mouseY);
      this.renderSelectedItem3D(g);
      this.renderIngredientGrid(g, mouseX, mouseY);
      if (this.selectedStack != null && !this.selectedStack.isEmpty()) {
         int x = this.leftPos + 20;
         int y = this.topPos + 101;
         DecimalFormat df = new DecimalFormat("#.#");
         double damage = this.getWeaponDamage(this.selectedStack) + 1.0;
         double speed = this.getWeaponSpeed(this.selectedStack) + 4.0;
         float s = 0.5F;
         float m = 0.65F;
         this.drawScaledString(g, Component.translatable("gui.trydeas_meleez.inventor_table.stats"), x + 84, y - 8, -13421773, m);
         this.drawScaledString(g, Component.translatable("gui.trydeas_meleez.inventor_table.ingredients"), x + 141, y - 8, -13421773, m);
         this.drawScaledString(
            g, Component.translatable("gui.trydeas_meleez.inventor_table.damage", new Object[]{df.format(damage)}), x + 87, y + 7, 12303291, s
         );
         this.drawScaledString(
            g,
            Component.translatable("gui.trydeas_meleez.inventor_table.durability", new Object[]{this.getDurability(this.selectedStack)}),
            x + 87,
            y + 14,
            12303291,
            s
         );
         this.drawScaledString(
            g, Component.translatable("gui.trydeas_meleez.inventor_table.speed", new Object[]{df.format(speed)}), x + 87, y + 21, 12303291, s
         );

         try {
            Class.forName("net.bettercombat.api.WeaponAttributesHelper");
            double reach = WeaponStats.getReach(this.selectedStack);
            if (reach > 0.0) {
               this.drawScaledString(
                  g,
                  Component.translatable("gui.trydeas_meleez.inventor_table.reach", new Object[]{new DecimalFormat("#.#").format(reach)}),
                  x + 87,
                  y + 28,
                  12303291,
                  s
               );
            }
         } catch (ClassNotFoundException var16) {
         }
      }
   }

   private void renderScrollableList(GuiGraphics g, int mouseX, int mouseY) {
      int x = this.leftPos + 12;
      int y = this.topPos + 18;
      this.hoveredStack = ItemStack.EMPTY;
      g.fill(x, y, x + 72, y + 133, -13750738);
      g.fill(x - 2, y - 2, x + 72 + 7, y - 1, -5855578);
      g.fill(x - 2, y - 1, x - 1, y + 133 + 2, -5855578);
      g.fill(x + 72 + 1, y - 1, x + 72 + 7, y + 133 + 2, -5855578);
      g.fill(x - 2, y + 133 + 1, x + 72 + 5, y + 133 + 2, -5855578);
      g.fill(x - 1, y - 1, x + 72 + 6, y, -13421773);
      g.fill(x - 1, y, x, y + 133, -13421773);
      g.fill(x - 1, y + 133, x + 72 + 6, y + 133 + 1, -13421773);
      this.enableScissor(x, y, 72, 133);
      int firstRowVisible = (int)(this.scrollOffset / 18.0F);
      int itemsToSkip = firstRowVisible * 4;

      for (int i = itemsToSkip; i < this.weaponList.size(); i++) {
         int localIndexInView = i - itemsToSkip;
         int col = localIndexInView % 4;
         int row = localIndexInView / 4;
         int itemRenderX = x + col * 18;
         int itemRenderY = y + row * 18 - (int)(this.scrollOffset % 18.0F);
         if (itemRenderY >= y + 133) {
            break;
         }

         boolean isSelected = i == this.selectedIndex;
         boolean isHover = this.isPointInRect(mouseX, mouseY, itemRenderX, itemRenderY, 18, 18);
         if (isHover) {
            this.hoveredStack = this.weaponList.get(i);
         }

         int bg = isSelected ? -9141634 : (isHover ? 587202559 : 285212672);
         g.fill(itemRenderX, itemRenderY, itemRenderX + 18, itemRenderY + 18, bg);
         g.fill(itemRenderX + 18 - 1, itemRenderY, itemRenderX + 18, itemRenderY + 18, -12303292);
         g.fill(itemRenderX, itemRenderY + 18 - 1, itemRenderX + 18, itemRenderY + 18, -12303292);
         ItemStack stack = this.weaponList.get(i);
         g.renderItem(stack, itemRenderX + 1, itemRenderY + 1);
         if (stack.getCount() > 1) {
            g.renderItemDecorations(this.font, stack, itemRenderX + 1, itemRenderY + 1);
         }
      }

      g.flush();
      this.disableScissor();
      int scrollbarX = x + 72 + 0;
      int scrollbarY = y;
      int scrollbarHeight = 133;
      g.fill(scrollbarX, scrollbarY, scrollbarX + 6, scrollbarY + scrollbarHeight, -13421773);
      int totalContentHeight = (int)Math.ceil(this.weaponList.size() / 4.0) * 18;
      if (totalContentHeight > 133) {
         float thumbHeightRatio = 133.0F / totalContentHeight;
         int thumbHeight = Math.max(10, (int)(scrollbarHeight * thumbHeightRatio));
         float scrollRatio = this.scrollOffset / (totalContentHeight - 133);
         int thumbY = scrollbarY + (int)((scrollbarHeight - thumbHeight) * scrollRatio);
         boolean isHoveringScrollbar = this.isPointInRect(mouseX, mouseY, scrollbarX, thumbY, 6, thumbHeight);
         int thumbColor = isHoveringScrollbar ? -4473925 : -7829368;
         g.fill(scrollbarX + 1, thumbY, scrollbarX + 6 - 1, thumbY + thumbHeight, thumbColor);
      }
   }

   private void enableScissor(int x, int y, int w, int h) {
      Minecraft mc = Minecraft.getInstance();
      Window window = mc.getWindow();
      double scale = window.getGuiScale();
      RenderSystem.enableScissor((int)(x * scale), (int)(window.getHeight() - (y + h) * scale), (int)(w * scale), (int)(h * scale));
   }

   private void disableScissor() {
      RenderSystem.disableScissor();
   }

   private boolean isPointInRect(double mx, double my, int rx, int ry, int rw, int rh) {
      return mx >= rx && mx < rx + rw && my >= ry && my < ry + rh;
   }

   private void renderSelectedItem3D(GuiGraphics g) {
      if (!this.selectedStack.isEmpty()) {
         int viewerX = this.leftPos + 170 - 65;
         int viewerY = this.topPos + 52 - 35;
         g.fill(viewerX - 1, viewerY - 1, viewerX + 130 + 1, viewerY + 70 + 1, -5855578);
         g.fill(viewerX, viewerY, viewerX + 130, viewerY + 70, -14540254);
         int brightnessBaseColor = 282975709;
         int steps = 8;

         for (int i = 0; i < steps; i++) {
            int inset = (int)(i * (Math.min(130, 70) * 0.075F));
            int alpha = (brightnessBaseColor >>> 24) * (steps - i) / steps;
            int colorWithAlpha = alpha << 24 | brightnessBaseColor & 16777215;
            g.fill(viewerX + inset, viewerY + inset, viewerX + 130 - inset, viewerY + 70 - inset, colorWithAlpha);
         }

         PoseStack pose = g.pose();
         pose.pushPose();
         pose.translate(this.leftPos + 170, this.topPos + 52, 150.0F);
         pose.scale(40.0F, -40.0F, 40.0F);
         long time = System.currentTimeMillis() / 20L;
         pose.mulPose(Axis.YP.rotationDegrees((float)(time % 360L)));
         pose.mulPose(Axis.XP.rotationDegrees(-30.0F));
         pose.last().normal().identity().rotateY((float)Math.toRadians(time % 360L)).rotateX((float)Math.toRadians(-30.0));
         RenderSystem.enableDepthTest();
         Lighting.setupForFlatItems();
         BakedModel previewModel = InventorTableDisplay.getPreviewModel(this.selectedStack);
         BufferSource renderBuffer = Minecraft.getInstance().renderBuffers().bufferSource();
         Minecraft.getInstance()
            .getItemRenderer()
            .render(this.selectedStack, ItemDisplayContext.FIXED, false, pose, renderBuffer, 15728880, OverlayTexture.NO_OVERLAY, previewModel);
         renderBuffer.endBatch();
         pose.popPose();
      }
   }

   private void renderIngredientGrid(GuiGraphics g, int mouseX, int mouseY) {
      if (!this.recipeDisplayList.isEmpty()) {
         int startX = this.leftPos + 162;
         int startY = this.topPos + 101;
         int totalRows = (int)Math.ceil(this.recipeDisplayList.size() / 4.0);
         int totalContentHeight = totalRows * 18;
         boolean needsScrollbar = this.recipeDisplayList.size() > 8;
         if (!needsScrollbar) {
            this.ingredientScrollOffset = 0.0F;

            for (int row = 0; row < 2; row++) {
               for (int col = 0; col < 4; col++) {
                  int index = row * 4 + col;
                  if (index >= this.recipeDisplayList.size()) {
                     return;
                  }

                  int x = startX + col * 18;
                  int y = startY + row * 18;
                  ItemStack[] displayStacks = this.recipeDisplayList.get(index);
                  if (displayStacks.length != 0) {
                     int displayIndex = (int)(System.currentTimeMillis() / 1000L % displayStacks.length);
                     ItemStack stackToRender = displayStacks[displayIndex];
                     boolean playerHasIngredient = this.ingredientStatusList.get(index);
                     if (!playerHasIngredient) {
                        g.fill(x + 1, y + 1, x + 18, y + 18, 1442775040);
                     }

                     g.hLine(x, x + 18, y, -12303292);
                     g.hLine(x, x + 18, y + 18, -12303292);
                     g.vLine(x, y, y + 18, -12303292);
                     g.vLine(x + 18, y, y + 18, -12303292);
                     g.renderItem(stackToRender, x + 1, y + 1);
                     g.renderItemDecorations(this.font, stackToRender, x + 1, y + 1);
                  }
               }
            }
         } else {
            int maxScroll = Math.max(0, totalContentHeight - 36);
            this.ingredientScrollOffset = Math.max(0.0F, Math.min(maxScroll, this.ingredientScrollOffset));
            this.enableScissor(startX, startY, 73, 37);
            int firstRowVisible = (int)(this.ingredientScrollOffset / 18.0F);
            int itemsToSkip = firstRowVisible * 4;

            for (int index = itemsToSkip; index < this.recipeDisplayList.size(); index++) {
               int localIndex = index - itemsToSkip;
               int col = localIndex % 4;
               int row = localIndex / 4;
               int x = startX + col * 18;
               int y = startY + row * 18 - (int)(this.ingredientScrollOffset % 18.0F);
               if (y >= startY + 36) {
                  break;
               }

               ItemStack[] displayStacks = this.recipeDisplayList.get(index);
               if (displayStacks.length != 0) {
                  int displayIndex = (int)(System.currentTimeMillis() / 1000L % displayStacks.length);
                  ItemStack stackToRender = displayStacks[displayIndex];
                  boolean playerHasIngredient = this.ingredientStatusList.get(index);
                  if (!playerHasIngredient) {
                     g.fill(x + 1, y + 1, x + 18, y + 18, 1442775040);
                  }

                  g.hLine(x, x + 18, y, -12303292);
                  g.hLine(x, x + 18, y + 18, -12303292);
                  g.vLine(x, y, y + 18, -12303292);
                  g.vLine(x + 18, y, y + 18, -12303292);
                  g.renderItem(stackToRender, x + 1, y + 1);
                  g.renderItemDecorations(this.font, stackToRender, x + 1, y + 1);
               }
            }

            g.flush();
            this.disableScissor();
            if (needsScrollbar && totalContentHeight > 36) {
               int scrollbarX = startX + 72 + 2;
               int scrollbarY = startY;
               int scrollbarHeight = 37;
               g.fill(scrollbarX - 1, scrollbarY - 1, scrollbarX + 5 + 1, scrollbarY + scrollbarHeight + 1, -5855578);
               g.fill(scrollbarX, scrollbarY, scrollbarX + 5, scrollbarY + scrollbarHeight, -13421773);
               float thumbHeightRatio = 36.0F / totalContentHeight;
               int thumbHeight = Math.max(8, (int)(scrollbarHeight * thumbHeightRatio));
               float scrollRatio = this.ingredientScrollOffset / (totalContentHeight - 36);
               int thumbY = scrollbarY + (int)((scrollbarHeight - thumbHeight) * scrollRatio);
               boolean isHoveringThumb = this.isPointInRect(mouseX, mouseY, scrollbarX, thumbY, 5, thumbHeight);
               int thumbColor = !isHoveringThumb && !this.draggingIngredientScrollbar ? -7829368 : -4473925;
               g.fill(scrollbarX + 1, thumbY, scrollbarX + 5 - 1, thumbY + thumbHeight, thumbColor);
            }
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         int listX = this.leftPos + 12;
         int listY = this.topPos + 18;
         if (this.isPointInRect(mouseX, mouseY, listX, listY, 72, 133)) {
            int localY = (int)(mouseY - listY + this.scrollOffset);
            int localX = (int)(mouseX - listX);
            int row = localY / 18;
            int col = localX / 18;
            int clickedIndex = row * 4 + col;
            if (clickedIndex >= 0 && clickedIndex < this.weaponList.size()) {
               this.selectedIndex = clickedIndex;
               this.selectedStack = this.weaponList.get(clickedIndex).copy();
               this.ingredientScrollOffset = 0.0F;
               this.loadRecipeFor(this.selectedStack);
               this.minecraft.player.playSound((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 0.2F, 1.0F);
               return true;
            }
         }

         int viewerLeft = this.leftPos + 170 - 65;
         int viewerTop = this.topPos + 52 - 35;
         if (this.isPointInRect(mouseX, mouseY, viewerLeft, viewerTop, 130, 70)) {
            this.dragging = true;
            this.lastMouseX = mouseX;
            return true;
         }

         int scrollbarX = listX + 72 + 0;
         int scrollbarY = listY;
         int scrollbarHeight = 133;
         int totalContentHeight = (int)Math.ceil(this.weaponList.size() / 4.0) * 18;
         if (totalContentHeight > 133) {
            float thumbHeightRatio = 133.0F / totalContentHeight;
            int thumbHeight = (int)Math.max(10.0F, scrollbarHeight * thumbHeightRatio);
            float scrollRatio = this.scrollOffset / (totalContentHeight - 133);
            int currentThumbY = scrollbarY + (int)((scrollbarHeight - thumbHeight) * scrollRatio);
            if (this.isPointInRect(mouseX, mouseY, scrollbarX, currentThumbY, 6, thumbHeight)) {
               this.draggingScrollbar = true;
               this.scrollbarDragStartY = mouseY;
               this.scrollbarDragStartOffset = this.scrollOffset;
               return true;
            }
         }

         if (this.recipeDisplayList.size() > 8) {
            int ingStartX = this.leftPos + 162;
            int ingStartY = this.topPos + 101;
            int ingScrollbarX = ingStartX + 72 + 2;
            int ingScrollbarY = ingStartY;
            int ingScrollbarHeight = 37;
            int ingTotalRows = (int)Math.ceil(this.recipeDisplayList.size() / 4.0);
            int ingTotalContentHeight = ingTotalRows * 18;
            if (ingTotalContentHeight > 36) {
               float thumbHeightRatio = 36.0F / ingTotalContentHeight;
               int thumbHeight = Math.max(8, (int)(ingScrollbarHeight * thumbHeightRatio));
               float scrollRatio = this.ingredientScrollOffset / (ingTotalContentHeight - 36);
               int currentThumbY = ingScrollbarY + (int)((ingScrollbarHeight - thumbHeight) * scrollRatio);
               if (this.isPointInRect(mouseX, mouseY, ingScrollbarX, currentThumbY, 5, thumbHeight)) {
                  this.draggingIngredientScrollbar = true;
                  this.ingredientScrollbarDragStartY = mouseY;
                  this.ingredientScrollbarDragStartOffset = this.ingredientScrollOffset;
                  return true;
               }
            }
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button == 0) {
         this.dragging = false;
         this.draggingScrollbar = false;
         this.draggingIngredientScrollbar = false;
         return true;
      } else {
         return super.mouseReleased(mouseX, mouseY, button);
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (this.dragging && button == 0) {
         this.rotX = this.rotX + (float)(mouseX - this.lastMouseX);
         this.lastMouseX = mouseX;
         return true;
      } else if (this.draggingScrollbar && button == 0) {
         int totalContentHeight = (int)Math.ceil(this.weaponList.size() / 4.0) * 18;
         int maxScroll = Math.max(0, totalContentHeight - 133);
         int scrollbarHeight = 133;
         float thumbHeightRatio = 133.0F / totalContentHeight;
         int thumbHeight = Math.max(10, (int)(scrollbarHeight * thumbHeightRatio));
         float scrollFactor = (float)maxScroll / (scrollbarHeight - thumbHeight);
         float newScrollOffset = this.scrollbarDragStartOffset + (float)((mouseY - this.scrollbarDragStartY) * scrollFactor);
         this.scrollOffset = Math.max(0.0F, Math.min(maxScroll, newScrollOffset));
         return true;
      } else if (this.draggingIngredientScrollbar && button == 0) {
         int ingScrollbarHeight = 37;
         int ingTotalRows = (int)Math.ceil(this.recipeDisplayList.size() / 4.0);
         int ingTotalContentHeight = ingTotalRows * 18;
         int maxScroll = Math.max(0, ingTotalContentHeight - 36);
         float thumbHeightRatio = 36.0F / ingTotalContentHeight;
         int thumbHeight = Math.max(8, (int)(ingScrollbarHeight * thumbHeightRatio));
         double dragDeltaY = mouseY - this.ingredientScrollbarDragStartY;
         float scrollFactor = (float)maxScroll / Math.max(1, ingScrollbarHeight - thumbHeight);
         float newScrollOffset = this.ingredientScrollbarDragStartOffset + (float)(dragDeltaY * scrollFactor);
         this.ingredientScrollOffset = Math.max(0.0F, Math.min(maxScroll, newScrollOffset));
         return true;
      } else {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      int x = this.leftPos + 12;
      int y = this.topPos + 18;
      if (this.isPointInRect(mouseX, mouseY, x, y, 72, 133)) {
         int totalRows = (int)Math.ceil(this.weaponList.size() / 4.0);
         int contentHeight = totalRows * 18;
         int maxScroll = Math.max(0, contentHeight - 133);
         this.scrollOffset = (float)Math.max(0.0, Math.min(maxScroll, this.scrollOffset - scrollY * 18.0));
         return true;
      }

      if (this.recipeDisplayList.size() > 8) {
         int ingX = this.leftPos + 162;
         int ingY = this.topPos + 101;
         if (this.isPointInRect(mouseX, mouseY, ingX, ingY, 80, 36)) {
            int totalRows = (int)Math.ceil(this.recipeDisplayList.size() / 4.0);
            int contentHeight = totalRows * 18;
            int maxScroll = Math.max(0, contentHeight - 36);
            this.ingredientScrollOffset = (float)Math.max(0.0, Math.min(maxScroll, this.ingredientScrollOffset - scrollY * 18.0));
            return true;
         }
      }

      return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
   }

   public void containerTick() {
      super.containerTick();
      Inventory playerInventory = Minecraft.getInstance().player.getInventory();
      if (playerInventory.getTimesChanged() != this.lastInventoryUpdateCount) {
         this.loadRecipeFor(this.selectedStack);
         this.lastInventoryUpdateCount = playerInventory.getTimesChanged();
      }
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.hoveredIngredientStack = ItemStack.EMPTY;
      this.hoveredIngredientIndex = -1;
      this.renderBackground(g, mouseX, mouseY, partialTick);
      if (!this.recipeDisplayList.isEmpty()) {
         int startX = this.leftPos + 162;
         int startY = this.topPos + 101;
         if (this.isPointInRect(mouseX, mouseY, startX, startY, 72, 36)) {
            int localX = mouseX - startX;
            int localY = (int)(mouseY - startY + this.ingredientScrollOffset);
            int col = localX / 18;
            int row = localY / 18;
            int index = row * 4 + col;
            if (col >= 0 && col < 4 && index >= 0 && index < this.recipeDisplayList.size()) {
               ItemStack[] displayStacks = this.recipeDisplayList.get(index);
               if (displayStacks.length > 0) {
                  int displayIndex = (int)(System.currentTimeMillis() / 1000L % displayStacks.length);
                  this.hoveredIngredientStack = displayStacks[displayIndex];
                  this.hoveredIngredientIndex = index;
               }
            }
         }
      }

      super.render(g, mouseX, mouseY, partialTick);
      if (!this.hoveredIngredientStack.isEmpty() && this.hoveredIngredientIndex != -1) {
         String tagName = this.ingredientTagNames.get(this.hoveredIngredientIndex);
         if (tagName != null) {
            List<Component> tooltipLines = new ArrayList<>();
            tooltipLines.add(this.hoveredIngredientStack.getHoverName());
            tooltipLines.add(Component.literal(""));
            tooltipLines.add(Component.translatable("gui.trydeas_meleez.tooltip.accepts_tag", new Object[]{tagName}).withStyle(ChatFormatting.GRAY));
            ItemStack[] allItems = this.recipeDisplayList.get(this.hoveredIngredientIndex);
            int limit = 5;

            for (int i = 0; i < Math.min(allItems.length, limit); i++) {
               tooltipLines.add(Component.literal(" - ").append(allItems[i].getHoverName()).withStyle(ChatFormatting.DARK_GRAY));
            }

            if (allItems.length > limit) {
               tooltipLines.add(
                  Component.translatable("gui.trydeas_meleez.tooltip.and_x_more", new Object[]{allItems.length - limit}).withStyle(ChatFormatting.DARK_GRAY)
               );
            }

            g.renderTooltip(this.font, tooltipLines, Optional.empty(), mouseX, mouseY);
         } else {
            g.renderTooltip(this.font, this.hoveredIngredientStack, mouseX, mouseY);
         }
      } else if (!this.hoveredStack.isEmpty()) {
         List<Component> lines = this.hoveredStack
            .getTooltipLines(TooltipContext.of(Minecraft.getInstance().level), Minecraft.getInstance().player, TooltipFlag.NORMAL);
         if (!lines.isEmpty()) {
            g.renderTooltip(this.font, List.of(lines.get(0)), Optional.empty(), mouseX, mouseY);
         }
      }
   }

   protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
      if (!this.selectedStack.isEmpty()) {
         Component weaponName = WeaponRarityHelper.formatName(this.selectedStack, this.selectedStack.getHoverName());
         int color = WeaponRarityHelper.isCustomRarity(this.selectedStack) ? WeaponRarityHelper.getColorInt(this.selectedStack) : 4210752;
         int centerPointX = 170;
         int textWidth = this.font.width(weaponName);
         float scale = 1.0F;
         int maxAllowedWidth = (centerPointX - (this.titleLabelX + this.font.width(this.title) + 5)) * 2;
         if (textWidth > maxAllowedWidth) {
            scale = Math.max(0.5F, (float)maxAllowedWidth / textWidth);
         }

         int scaledWidth = (int)(textWidth * scale);
         int finalX = centerPointX - scaledWidth / 2;
         int finalY = this.titleLabelY + (int)((1.0F - scale) * (9.0F / 2.0F));
         PoseStack ps = guiGraphics.pose();
         ps.pushPose();
         ps.translate(finalX, finalY, 0.0F);
         ps.scale(scale, scale, 1.0F);
         guiGraphics.drawString(this.font, weaponName, 0, 0, color, false);
         ps.popPose();
      }
   }
}
