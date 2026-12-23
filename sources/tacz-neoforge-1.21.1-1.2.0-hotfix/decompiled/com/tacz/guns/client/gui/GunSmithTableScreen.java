package com.tacz.guns.client.gui;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IBlock;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gui.components.FlatColorButton;
import com.tacz.guns.client.gui.components.GuiTextureHelper;
import com.tacz.guns.client.gui.components.GunPackList;
import com.tacz.guns.client.gui.components.smith.ImageButton;
import com.tacz.guns.client.gui.components.smith.ResultButton;
import com.tacz.guns.client.gui.components.smith.TypeButton;
import com.tacz.guns.client.resource.ClientAssetsManager;
import com.tacz.guns.client.resource.pojo.PackInfo;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.config.sync.SyncConfig;
import com.tacz.guns.crafting.GunSmithTableIngredient;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.init.ModRecipe;
import com.tacz.guns.inventory.GunSmithTableMenu;
import com.tacz.guns.network.message.ClientMessageCraft;
import com.tacz.guns.resource.filter.RecipeFilter;
import com.tacz.guns.resource.pojo.data.block.TabConfig;
import com.tacz.guns.util.ContentPackOrder;
import com.tacz.guns.util.RenderHelper;
import com.tacz.guns.util.time.GunTime;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag.Default;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4fStack;

public class GunSmithTableScreen extends AbstractContainerScreen<GunSmithTableMenu> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/gui/gun_smith_table.png");
   private static final ResourceLocation SIDE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/gui/gun_smith_table_side.png");
   private static final Comparator<GunSmithTableScreen.RecipeSortKey> RECIPE_ORDER = Comparator.comparing(
         GunSmithTableScreen.RecipeSortKey::namespace, ContentPackOrder.NAMESPACE_ORDER
      )
      .thenComparingInt(GunSmithTableScreen.RecipeSortKey::sort)
      .thenComparing(GunSmithTableScreen.RecipeSortKey::recipeId);
   private final LinkedHashMap<ResourceLocation, TabConfig> recipeKeys = Maps.newLinkedHashMap();
   private final Map<ResourceLocation, List<ResourceLocation>> recipes = Maps.newLinkedHashMap();
   private int typePage;
   private ResourceLocation selectedType = null;
   private List<ResourceLocation> selectedRecipeList = new ArrayList<>();
   private int indexPage;
   @Nullable
   private RecipeHolder<GunSmithTableRecipe> selectedRecipe;
   @Nullable
   private Int2IntArrayMap playerIngredientCount;
   private int scale = 70;
   private boolean filterEnabled = false;
   private GunPackList filterList;
   private boolean autoByHandFilterApplied = false;
   private List<FormattedCharSequence> emptyByHandFilterMessage = List.of();
   private int emptyByHandFilterMessageY;

   public GunSmithTableScreen(GunSmithTableMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageWidth = 344;
      this.imageHeight = 186;
      this.classifyRecipes();
      this.typePage = 0;
      this.indexPage = 0;
      this.selectedRecipe = this.getSelectedRecipe(
         this.selectedRecipeList != null && !this.selectedRecipeList.isEmpty() ? this.selectedRecipeList.get(0) : null
      );
      this.getPlayerIngredientCount(this.selectedRecipe);
   }

   public static void drawModCenteredString(GuiGraphics gui, Font font, Component component, int pX, int pY, int color) {
      FormattedCharSequence text = component.getVisualOrderText();
      gui.drawString(font, text, pX - font.width(text) / 2, pY, color, false);
   }

   private void classifyRecipes() {
      this.recipes.clear();
      this.recipeKeys.clear();
      ResourceLocation blockId = ((GunSmithTableMenu)this.menu).getBlockId();
      if (blockId != null) {
         Map<ResourceLocation, List<ResourceLocation>> recipes = Maps.newLinkedHashMap();
         Map<ResourceLocation, TabConfig> recipeKeys = Maps.newLinkedHashMap();
         TimelessAPI.getCommonBlockIndex(blockId).ifPresent(blockIndex -> {
            List<TabConfig> tabs = blockIndex.getData().getTabs();
            if (DefaultAssets.DEFAULT_BLOCK_ID.equals(blockId) && !(Boolean)SyncConfig.ENABLE_TABLE_FILTER.get()) {
               tabs = TabConfig.DEFAULT_TABS;
            }

            for (TabConfig tab : tabs) {
               recipes.put(tab.id(), Lists.newArrayList());
               recipeKeys.put(tab.id(), tab);
            }
         });
         List<Pair<ResourceLocation, ResourceLocation>> recipeIds = Lists.newArrayList();
         Map<ResourceLocation, GunSmithTableScreen.RecipeSortKey> recipeSortKeys = new HashMap<>();
         if (Minecraft.getInstance().level != null) {
            RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();
            List<RecipeHolder<GunSmithTableRecipe>> recipeList = recipeManager.getAllRecipesFor((RecipeType)ModRecipe.GUN_SMITH_TABLE_CRAFTING.get());
            Set<String> namespaces = this.filterList != null ? this.filterList.namespaceList() : null;

            for (RecipeHolder<GunSmithTableRecipe> holder : recipeList) {
               GunSmithTableRecipe recipe = (GunSmithTableRecipe)holder.value();
               ResourceLocation id = holder.id();
               if ((namespaces == null || namespaces.contains(id.getNamespace())) && this.isSuitableForMainHand(recipe) && this.isNameMatch(recipe)) {
                  ResourceLocation groupName = recipe.getResult().getGroup();
                  if (recipeKeys.containsKey(groupName)) {
                     recipeIds.add(Pair.of(groupName, id));
                     recipeSortKeys.put(id, getRecipeSortKey(holder));
                  }
               }
            }
         }

         TimelessAPI.getCommonBlockIndex(((GunSmithTableMenu)this.menu).getBlockId()).map(blockIndex -> {
            if (((GunSmithTableMenu)this.menu).getBlockId().equals(DefaultAssets.DEFAULT_BLOCK_ID) && !(Boolean)SyncConfig.ENABLE_TABLE_FILTER.get()) {
               return null;
            }

            RecipeFilter filter = blockIndex.getFilter();
            return filter != null ? filter.filter(recipeIds, Pair::value) : null;
         }).orElse(recipeIds).forEach(entryx -> {
            ResourceLocation groupNamex = (ResourceLocation)entryx.key();
            if (recipeKeys.containsKey(groupNamex)) {
               recipes.computeIfAbsent(groupNamex, g -> Lists.newArrayList()).add((ResourceLocation)entryx.value());
            }
         });
         Comparator<ResourceLocation> recipeOrder = Comparator.comparing(recipeSortKeys::get, Comparator.nullsLast(RECIPE_ORDER));

         for (Entry<ResourceLocation, List<ResourceLocation>> entry : recipes.entrySet()) {
            if (!entry.getValue().isEmpty()) {
               entry.getValue().sort(recipeOrder);
               this.recipes.put(entry.getKey(), entry.getValue());
               this.recipeKeys.put(entry.getKey(), recipeKeys.get(entry.getKey()));
            }
         }

         if (!this.recipeKeys.containsKey(this.selectedType)) {
            this.selectedType = null;
            this.selectedRecipeList = null;
            this.indexPage = 0;
         }

         if (!this.recipeKeys.keySet().isEmpty() && this.selectedType == null) {
            this.selectedType = this.recipeKeys.keySet().iterator().next();
         }

         if (this.selectedType != null) {
            this.selectedRecipeList = this.recipes.get(this.selectedType);
         }
      }
   }

   @Nullable
   private static GunSmithTableScreen.RecipeSortKey getRecipeSortKey(RecipeHolder<GunSmithTableRecipe> holder) {
      ItemStack output = ((GunSmithTableRecipe)holder.value()).getOutput();
      String recipeId = holder.id().toString();
      if (output.getItem() instanceof IGun gun) {
         ResourceLocation id = gun.getGunId(output);
         return TimelessAPI.getCommonGunIndex(id)
            .map(index -> new GunSmithTableScreen.RecipeSortKey(id.getNamespace(), index.getSort(), recipeId))
            .orElse(null);
      } else if (output.getItem() instanceof IAmmo ammo) {
         ResourceLocation id = ammo.getAmmoId(output);
         return TimelessAPI.getCommonAmmoIndex(id)
            .map(index -> new GunSmithTableScreen.RecipeSortKey(id.getNamespace(), index.getSort(), recipeId))
            .orElse(null);
      } else if (output.getItem() instanceof IAttachment attachment) {
         ResourceLocation id = attachment.getAttachmentId(output);
         return TimelessAPI.getCommonAttachmentIndex(id)
            .map(index -> new GunSmithTableScreen.RecipeSortKey(id.getNamespace(), index.getSort(), recipeId))
            .orElse(null);
      } else if (output.getItem() instanceof IBlock block) {
         ResourceLocation id = block.getBlockId(output);
         return TimelessAPI.getCommonBlockIndex(id).map(index -> new GunSmithTableScreen.RecipeSortKey(id.getNamespace(), 0, recipeId)).orElse(null);
      } else {
         return null;
      }
   }

   private boolean isNameMatch(GunSmithTableRecipe recipe) {
      if (this.filterList != null && StringUtils.isNotBlank(this.filterList.getSearchText())) {
         String searchText = this.filterList.getSearchText().toLowerCase();
         Component name = recipe.getResult().getResult().getHoverName();
         return name.getString().toLowerCase().contains(searchText);
      } else {
         return true;
      }
   }

   private boolean isSuitableForMainHand(GunSmithTableRecipe recipe) {
      if (this.filterList != null && this.filterList.isByHandSelected()) {
         ItemStack result = recipe.getResult().getResult();
         Minecraft minecraft = Minecraft.getInstance();
         ItemStack stack = minecraft.player != null ? minecraft.player.getMainHandItem() : ItemStack.EMPTY;
         if (stack.getItem() instanceof IGun igun) {
            if (result.getItem() instanceof IAmmo iAmmo) {
               return iAmmo.isAmmoOfGun(stack, result);
            }

            if (result.getItem() instanceof IAttachment) {
               return igun.allowAttachment(stack, result);
            }

            return false;
         }

         if (stack.getItem() instanceof IAttachment) {
            if (result.getItem() instanceof IGun iGun) {
               return iGun.allowAttachment(result, stack);
            }

            return false;
         }

         if (stack.getItem() instanceof IAmmo iAmmo) {
            if (result.getItem() instanceof IGun) {
               return iAmmo.isAmmoOfGun(result, stack);
            }

            return false;
         }
      }

      return true;
   }

   private boolean shouldFilterByMainHand() {
      Minecraft minecraft = Minecraft.getInstance();
      ItemStack stack = minecraft.player != null ? minecraft.player.getMainHandItem() : ItemStack.EMPTY;
      Item item = stack.getItem();
      return item instanceof IGun || item instanceof IAttachment || item instanceof IAmmo;
   }

   private void updateSelectedRecipeAfterFiltering() {
      if (this.selectedRecipeList != null && !this.selectedRecipeList.isEmpty()) {
         boolean selectedRecipeExists = this.selectedRecipe != null && this.selectedRecipeList.contains(this.selectedRecipe.id());
         if (!selectedRecipeExists) {
            this.selectedRecipe = this.getSelectedRecipe(this.selectedRecipeList.get(0));
         }

         this.getPlayerIngredientCount(this.selectedRecipe);
      } else {
         this.selectedRecipe = null;
         this.playerIngredientCount = null;
      }
   }

   private void applyRequestedRecipeSelection() {
      ResourceLocation recipeId = ((GunSmithTableMenu)this.menu).consumeRecipeSelection();
      if (recipeId != null && this.minecraft.level != null && ((GunSmithTableMenu)this.menu).canSelectRecipe(recipeId, this.minecraft.level.getRecipeManager())
         )
       {
         RecipeHolder<GunSmithTableRecipe> recipe = this.getSelectedRecipe(recipeId);
         if (recipe != null) {
            ResourceLocation type = ((GunSmithTableRecipe)recipe.value()).getTab();
            List<ResourceLocation> recipeList = this.recipes.get(type);
            if (recipeList == null || !recipeList.contains(recipeId)) {
               this.filterList.clearFilters();
               this.classifyRecipes();
               recipeList = this.recipes.get(type);
            }

            if (recipeList != null && recipeList.contains(recipeId)) {
               this.selectedType = type;
               this.selectedRecipeList = recipeList;
               this.selectedRecipe = recipe;
               this.typePage = new ArrayList<>(this.recipeKeys.keySet()).indexOf(type) / 7;
               this.indexPage = recipeList.indexOf(recipeId) / 6;
               this.filterEnabled = false;
            }
         }
      }
   }

   public void setIndexPage(int indexPage) {
      this.indexPage = indexPage;
   }

   @Nullable
   private RecipeHolder<GunSmithTableRecipe> getSelectedRecipe(ResourceLocation recipeId) {
      if (Minecraft.getInstance().level != null) {
         RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();
         RecipeHolder<?> holder = (RecipeHolder<?>)recipeManager.byKey(recipeId).orElse(null);
         if (holder != null && holder.value() instanceof GunSmithTableRecipe) {
            return (RecipeHolder<GunSmithTableRecipe>)holder;
         }
      }

      return null;
   }

   private void getPlayerIngredientCount(RecipeHolder<GunSmithTableRecipe> holder) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && holder != null) {
         List<GunSmithTableIngredient> ingredients = ((GunSmithTableRecipe)holder.value()).getInputs();
         int size = ingredients.size();
         this.playerIngredientCount = new Int2IntArrayMap(size);

         for (int i = 0; i < size; i++) {
            GunSmithTableIngredient ingredient = ingredients.get(i);
            Inventory inventory = player.getInventory();
            int count = 0;

            for (ItemStack stack : inventory.items) {
               if (!stack.isEmpty() && ingredient.getIngredient().test(stack)) {
                  count += stack.getCount();
               }
            }

            this.playerIngredientCount.put(i, count);
         }
      }
   }

   public void updateIngredientCount() {
      if (this.selectedRecipe != null) {
         this.getPlayerIngredientCount(this.selectedRecipe);
      }

      this.init();
   }

   public void init() {
      super.init();
      if (this.filterList == null) {
         this.filterList = new GunPackList(this.minecraft, 134, this.imageHeight, this.topPos, this.topPos + this.imageHeight + 1, 15, this.recipes, this);
      }

      if (!this.autoByHandFilterApplied && (Boolean)RenderConfig.AUTO_SELECT_GUN_SMITH_TABLE_FILTER.get()) {
         this.filterList.setByHandSelected(this.shouldFilterByMainHand());
         this.autoByHandFilterApplied = true;
      }

      this.filterList.setSize(134, this.imageHeight);
      this.filterList.setPosition(this.leftPos, this.topPos);
      this.classifyRecipes();
      this.applyRequestedRecipeSelection();
      this.updateSelectedRecipeAfterFiltering();
      this.clearWidgets();
      this.addTypePageButtons();
      this.addTypeButtons();
      this.addIndexPageButtons();
      this.addIndexButtons();
      this.addRenderableWidget(new FlatColorButton(this.leftPos - 10, this.topPos, 9, 9, Component.literal("F"), b -> {
         this.filterEnabled = !this.filterEnabled;
         this.init();
      }).setTooltips("gui.tacz.gun_smith_table.filter"));
      if (this.filterEnabled) {
         this.addRenderableWidget(this.filterList);
      } else {
         this.addScaleButtons();
         this.addUrlButton();
      }

      this.addEmptyByHandFilterHint();
      if (this.emptyByHandFilterMessage.isEmpty()) {
         this.addCraftButton();
      }
   }

   private void addEmptyByHandFilterHint() {
      this.emptyByHandFilterMessage = List.of();
      if (this.recipes.isEmpty() && this.filterList.isByHandSelected() && this.shouldFilterByMainHand()) {
         this.emptyByHandFilterMessage = this.font.split(Component.translatable("gui.tacz.gun_smith_table.filter.hand.empty"), 184);
         int messageHeight = this.emptyByHandFilterMessage.size() * (9 + 2);
         this.emptyByHandFilterMessageY = this.topPos + (this.imageHeight + 1 - messageHeight - 10 - 18) / 2;
         this.addRenderableWidget(
            new FlatColorButton(
               this.leftPos + 190,
               this.emptyByHandFilterMessageY + messageHeight + 10,
               100,
               18,
               Component.translatable("gui.tacz.gun_smith_table.filter.hand.clear"),
               b -> {
                  this.filterList.setByHandSelected(false);
                  this.typePage = 0;
                  this.indexPage = 0;
                  this.init();
               }
            )
         );
      }
   }

   private void addCraftButton() {
      boolean hasRecipe = this.selectedRecipe != null;
      ImageButton craftButton = (ImageButton)this.addRenderableWidget(
         new ImageButton(
            this.leftPos + 289,
            this.topPos + 162,
            48,
            18,
            138,
            164,
            hasRecipe ? 18 : 0,
            TEXTURE,
            b -> {
               if (this.selectedRecipe != null && this.playerIngredientCount != null) {
                  List<GunSmithTableIngredient> inputs = ((GunSmithTableRecipe)this.selectedRecipe.value()).getInputs();
                  int size = inputs.size();

                  for (int i = 0; i < size; i++) {
                     if (i >= this.playerIngredientCount.size()) {
                        return;
                     }

                     int hasCount = this.playerIngredientCount.get(i);
                     int needCount = inputs.get(i).getCount();
                     boolean isCreative = Minecraft.getInstance().player != null && Minecraft.getInstance().player.isCreative();
                     if (hasCount < needCount && !isCreative) {
                        return;
                     }
                  }

                  PacketDistributor.sendToServer(
                     new ClientMessageCraft(this.selectedRecipe.id(), ((GunSmithTableMenu)this.menu).containerId), new CustomPacketPayload[0]
                  );
               }
            }
         )
      );
      craftButton.active = hasRecipe;
   }

   private void addUrlButton() {
      this.addRenderableWidget(new ImageButton(this.leftPos + 112, this.topPos + 164, 18, 18, 149, 211, 18, TEXTURE, b -> {
         if (this.selectedRecipe != null) {
            ItemStack output = ((GunSmithTableRecipe)this.selectedRecipe.value()).getOutput();
            Item item = output.getItem();
            ResourceLocation id;
            if (item instanceof IGun iGun) {
               id = iGun.getGunId(output);
            } else if (item instanceof IAttachment iAttachment) {
               id = iAttachment.getAttachmentId(output);
            } else {
               if (!(item instanceof IAmmo iAmmo)) {
                  return;
               }

               id = iAmmo.getAmmoId(output);
            }

            PackInfo packInfo = ClientAssetsManager.INSTANCE.getPackInfo(id);
            if (packInfo == null) {
               return;
            }

            String url = packInfo.getUrl();
            if (StringUtils.isNotBlank(url) && this.minecraft != null) {
               this.minecraft.setScreen(new ConfirmLinkScreen(yes -> {
                  if (yes) {
                     Util.getPlatform().openUri(url);
                  }

                  this.minecraft.setScreen(this);
               }, url, false));
            }
         }
      }));
   }

   private void addIndexButtons() {
      if (this.selectedRecipeList != null && !this.selectedRecipeList.isEmpty()) {
         for (int i = 0; i < 6; i++) {
            int finalIndex = i + this.indexPage * 6;
            if (finalIndex >= this.selectedRecipeList.size()) {
               break;
            }

            int yOffset = this.topPos + 66 + 17 * i;
            ResourceLocation recipeId = this.selectedRecipeList.get(finalIndex);
            RecipeHolder<GunSmithTableRecipe> holder = this.getSelectedRecipe(recipeId);
            if (holder != null) {
               ResultButton button = (ResultButton)this.addRenderableWidget(
                  new ResultButton(this.leftPos + 144, yOffset, ((GunSmithTableRecipe)holder.value()).getOutput(), b -> {
                     this.selectedRecipe = holder;
                     this.getPlayerIngredientCount(this.selectedRecipe);
                     this.init();
                  })
               );
               if (this.selectedRecipe != null && holder.id().equals(this.selectedRecipe.id())) {
                  button.setSelected(true);
               }
            }
         }
      }
   }

   private void addTypeButtons() {
      List<TabConfig> list = Arrays.asList(this.recipeKeys.values().toArray(new TabConfig[0]));

      for (int i = 0; i < 7; i++) {
         int typeIndex = this.typePage * 7 + i;
         if (typeIndex >= this.recipes.size()) {
            return;
         }

         TabConfig tabConfig = list.get(typeIndex);
         ResourceLocation type = tabConfig.id();
         int xOffset = this.leftPos + 157 + 24 * i;
         ItemStack icon = tabConfig.icon();
         TypeButton typeButton = new TypeButton(xOffset, this.topPos + 2, icon, b -> {
            this.selectedType = type;
            this.selectedRecipeList = this.recipes.get(type);
            this.indexPage = 0;
            this.selectedRecipe = this.getSelectedRecipe(this.selectedRecipeList.isEmpty() ? null : this.selectedRecipeList.get(0));
            this.getPlayerIngredientCount(this.selectedRecipe);
            this.init();
         });
         typeButton.setTooltip(Tooltip.create(tabConfig.getName(), tabConfig.getName()));
         if (this.selectedType.equals(type)) {
            typeButton.setSelected(true);
         }

         this.addRenderableWidget(typeButton);
      }
   }

   private void addIndexPageButtons() {
      if (this.selectedRecipeList != null && !this.selectedRecipeList.isEmpty()) {
         this.addRenderableWidget(new ImageButton(this.leftPos + 143, this.topPos + 56, 96, 6, 40, 166, 6, TEXTURE, b -> {
            if (this.indexPage > 0) {
               this.indexPage--;
               this.init();
            }
         }));
         this.addRenderableWidget(new ImageButton(this.leftPos + 143, this.topPos + 171, 96, 6, 40, 186, 6, TEXTURE, b -> {
            if (this.selectedRecipeList != null && !this.selectedRecipeList.isEmpty()) {
               int maxIndexPage = (this.selectedRecipeList.size() - 1) / 6;
               if (this.indexPage < maxIndexPage) {
                  this.indexPage++;
                  this.init();
               }
            }
         }));
      }
   }

   private void addTypePageButtons() {
      if (!this.recipes.isEmpty()) {
         this.addRenderableWidget(new ImageButton(this.leftPos + 136, this.topPos + 4, 18, 20, 0, 162, 20, TEXTURE, b -> {
            if (this.typePage > 0) {
               this.typePage--;
               this.init();
            }
         }));
         this.addRenderableWidget(new ImageButton(this.leftPos + 327, this.topPos + 4, 18, 20, 20, 162, 20, TEXTURE, b -> {
            int maxIndexPage = (this.recipes.size() - 1) / 7;
            if (this.typePage < maxIndexPage) {
               this.typePage++;
               this.init();
            }
         }));
      }
   }

   private void addScaleButtons() {
      this.addRenderableWidget(
         new ImageButton(this.leftPos + 5, this.topPos + 5, 10, 10, 188, 173, 10, TEXTURE, b -> this.scale = Math.min(this.scale + 20, 200))
      );
      this.addRenderableWidget(
         new ImageButton(this.leftPos + 17, this.topPos + 5, 10, 10, 200, 173, 10, TEXTURE, b -> this.scale = Math.max(this.scale - 20, 10))
      );
      this.addRenderableWidget(new ImageButton(this.leftPos + 29, this.topPos + 5, 10, 10, 212, 173, 10, TEXTURE, b -> this.scale = 70));
   }

   public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY) {
      if (this.selectedRecipeList != null
         && !this.selectedRecipeList.isEmpty()
         && pMouseX > this.leftPos + 143
         && pMouseX < this.leftPos + 143 + 94
         && pMouseY > this.topPos + 66
         && pMouseY < this.topPos + 66 + 85) {
         if (pScrollY > 0.0) {
            this.indexPage = Math.max(0, this.indexPage - 1);
         } else {
            int maxIndexPage = (this.selectedRecipeList.size() - 1) / 6;
            this.indexPage = Math.min(maxIndexPage, this.indexPage + 1);
         }

         this.init();
         return true;
      } else {
         return super.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY);
      }
   }

   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      drawModCenteredString(graphics, this.font, Component.translatable("gui.tacz.gun_smith_table.preview"), this.leftPos + 108, this.topPos + 5, 5592405);
      if (this.emptyByHandFilterMessage.isEmpty()) {
         if (this.selectedType != null) {
            TabConfig config = this.recipeKeys.get(this.selectedType);
            if (config != null) {
               graphics.drawString(this.font, config.getName(), this.leftPos + 150, this.topPos + 32, 5592405, false);
            }
         }

         graphics.drawString(this.font, Component.translatable("gui.tacz.gun_smith_table.ingredient"), this.leftPos + 254, this.topPos + 50, 5592405, false);
         drawModCenteredString(
            graphics,
            this.font,
            Component.translatable("gui.tacz.gun_smith_table.craft"),
            this.leftPos + 312,
            this.topPos + 167,
            this.selectedRecipe != null ? 16777215 : 8947848
         );
         if (!this.filterEnabled && this.selectedRecipe != null) {
            this.renderLeftModel((GunSmithTableRecipe)this.selectedRecipe.value());
            this.renderPackInfo(graphics, this.selectedRecipe);
            graphics.drawString(
               this.font,
               Component.translatable(
                  "gui.tacz.gun_smith_table.count", new Object[]{((GunSmithTableRecipe)this.selectedRecipe.value()).getResult().getResult().getCount()}
               ),
               this.leftPos + 254,
               this.topPos + 140,
               5592405,
               false
            );
         }

         if (this.selectedRecipeList != null && !this.selectedRecipeList.isEmpty()) {
            this.renderIngredient(graphics);
         }

         this.renderables
            .stream()
            .filter(w -> w instanceof ResultButton)
            .forEach(w -> ((ResultButton)w).renderTooltips(stack -> graphics.renderTooltip(this.font, stack, mouseX, mouseY)));
         this.renderIngredientTooltip(graphics, mouseX, mouseY);
      } else {
         int hintY = this.emptyByHandFilterMessageY;

         for (FormattedCharSequence line : this.emptyByHandFilterMessage) {
            graphics.drawString(this.font, line, this.leftPos + 240 - this.font.width(line) / 2, hintY, 4473924, false);
            hintY += 9 + 2;
         }
      }
   }

   private void renderPackInfo(GuiGraphics gui, RecipeHolder<GunSmithTableRecipe> holder) {
      ItemStack output = ((GunSmithTableRecipe)holder.value()).getOutput();
      Item item = output.getItem();
      ResourceLocation id;
      if (item instanceof IGun iGun) {
         id = iGun.getGunId(output);
      } else if (item instanceof IAttachment iAttachment) {
         id = iAttachment.getAttachmentId(output);
      } else {
         if (!(item instanceof IAmmo iAmmo)) {
            return;
         }

         id = iAmmo.getAmmoId(output);
      }

      PackInfo packInfo = ClientAssetsManager.INSTANCE.getPackInfo(id);
      PoseStack poseStack = gui.pose();
      if (packInfo != null) {
         poseStack.pushPose();
         poseStack.scale(0.75F, 0.75F, 1.0F);
         Component nameText = Component.translatable(packInfo.getName());
         gui.drawString(this.font, nameText, (int)((this.leftPos + 6) / 0.75F), (int)((this.topPos + 122) / 0.75F), ChatFormatting.DARK_GRAY.getColor(), false);
         poseStack.popPose();
         poseStack.pushPose();
         poseStack.scale(0.5F, 0.5F, 1.0F);
         int offsetX = (this.leftPos + 6) * 2;
         int offsetY = (this.topPos + 123) * 2;
         int nameWidth = this.font.width(nameText);
         Component ver = Component.literal("v" + packInfo.getVersion()).withStyle(ChatFormatting.UNDERLINE);
         gui.drawString(this.font, ver, (int)(offsetX + nameWidth * 0.75F / 0.5F + 5.0F), offsetY, ChatFormatting.DARK_GRAY.getColor(), false);
         offsetY += 14;
         String descKey = packInfo.getDescription();
         if (StringUtils.isNoneBlank(new CharSequence[]{descKey})) {
            Component desc = Component.translatable(descKey);

            for (FormattedCharSequence charSequence : this.font.split(desc, 245)) {
               gui.drawString(this.font, charSequence, offsetX, offsetY, ChatFormatting.DARK_GRAY.getColor(), false);
               offsetY += 9;
            }

            offsetY += 3;
         }

         gui.drawString(
            this.font,
            Component.translatable("gui.tacz.gun_smith_table.license").append(Component.literal(packInfo.getLicense()).withStyle(ChatFormatting.DARK_GRAY)),
            offsetX,
            offsetY,
            ChatFormatting.DARK_GRAY.getColor(),
            false
         );
         offsetY += 12;
         List<String> authors = packInfo.getAuthors();
         if (!authors.isEmpty()) {
            gui.drawString(
               this.font,
               Component.translatable("gui.tacz.gun_smith_table.authors")
                  .append(Component.literal(StringUtils.join(authors, ", ")).withStyle(ChatFormatting.DARK_GRAY)),
               offsetX,
               offsetY,
               ChatFormatting.DARK_GRAY.getColor(),
               false
            );
            offsetY += 12;
         }

         gui.drawString(
            this.font,
            Component.translatable("gui.tacz.gun_smith_table.date").append(Component.literal(packInfo.getDate()).withStyle(ChatFormatting.DARK_GRAY)),
            offsetX,
            offsetY,
            ChatFormatting.DARK_GRAY.getColor(),
            false
         );
         poseStack.popPose();
      } else {
         ResourceLocation recipeId = holder.id();
         gui.drawString(
            this.font,
            Component.translatable("gui.tacz.gun_smith_table.error").withStyle(ChatFormatting.DARK_RED),
            this.leftPos + 6,
            this.topPos + 122,
            11468800,
            false
         );
         gui.drawString(
            this.font,
            Component.translatable("gui.tacz.gun_smith_table.error.id", new Object[]{recipeId.toString()}).withStyle(ChatFormatting.DARK_RED),
            this.leftPos + 6,
            this.topPos + 134,
            16777215,
            false
         );
         PackInfo errorPackInfo = ClientAssetsManager.INSTANCE.getPackInfo(id);
         if (errorPackInfo != null) {
            gui.drawString(
               this.font,
               Component.translatable(errorPackInfo.getName()).withStyle(ChatFormatting.DARK_RED),
               this.leftPos + 6,
               this.topPos + 146,
               11468800,
               false
            );
         }
      }
   }

   private void renderIngredient(GuiGraphics gui) {
      if (this.selectedRecipe != null) {
         List<GunSmithTableIngredient> inputs = ((GunSmithTableRecipe)this.selectedRecipe.value()).getInputs();

         for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 2; j++) {
               int index = i * 2 + j;
               if (index >= inputs.size()) {
                  return;
               }

               int offsetX = this.leftPos + 254 + 45 * j;
               int offsetY = this.topPos + 62 + 17 * i;
               GunSmithTableIngredient smithTableIngredient = inputs.get(index);
               Ingredient ingredient = smithTableIngredient.getIngredient();
               ItemStack[] items = ingredient.getItems();
               int itemIndex = (int)(GunTime.nowMillis() / 1000L) % items.length;
               ItemStack item = items[itemIndex];
               gui.renderFakeItem(item, offsetX, offsetY);
               PoseStack poseStack = gui.pose();
               poseStack.pushPose();
               poseStack.translate(0.0F, 0.0F, 200.0F);
               poseStack.scale(0.5F, 0.5F, 1.0F);
               int count = smithTableIngredient.getCount();
               if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isCreative()) {
                  gui.drawString(this.font, String.format("%d/∞", count), (offsetX + 17) * 2, (offsetY + 10) * 2, 16777215, false);
               } else {
                  int hasCount = 0;
                  if (this.playerIngredientCount != null && index < this.playerIngredientCount.size()) {
                     hasCount = this.playerIngredientCount.get(index);
                  }

                  int color = count <= hasCount ? 16777215 : 16711680;
                  gui.drawString(this.font, String.format("%d/%d", count, hasCount), (offsetX + 17) * 2, (offsetY + 10) * 2, color, false);
               }

               poseStack.popPose();
            }
         }
      }
   }

   private void renderIngredientTooltip(GuiGraphics gui, int mouseX, int mouseY) {
      if (this.selectedRecipe != null) {
         List<GunSmithTableIngredient> inputs = ((GunSmithTableRecipe)this.selectedRecipe.value()).getInputs();

         for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 2; j++) {
               int index = i * 2 + j;
               if (index >= inputs.size()) {
                  return;
               }

               int offsetX = this.leftPos + 254 + 45 * j;
               int offsetY = this.topPos + 62 + 17 * i;
               if (mouseX >= offsetX && mouseX < offsetX + 16 && mouseY >= offsetY && mouseY < offsetY + 16) {
                  ItemStack[] items = inputs.get(index).getIngredient().getItems();
                  if (items.length == 0) {
                     return;
                  }

                  int itemIndex = (int)(GunTime.nowMillis() / 1000L) % items.length;
                  ItemStack item = items[itemIndex];
                  if (!item.isEmpty()) {
                     gui.renderComponentTooltip(this.font, this.getIngredientTooltip(item), mouseX, mouseY, item);
                  }

                  return;
               }
            }
         }
      }
   }

   private List<Component> getIngredientTooltip(ItemStack item) {
      LocalPlayer player = Minecraft.getInstance().player;
      TooltipFlag tooltipFlag = Minecraft.getInstance().options.advancedItemTooltips ? Default.ADVANCED : Default.NORMAL;
      List<Component> tooltip = new ArrayList<>(item.getTooltipLines(TooltipContext.of(player.level()), player, tooltipFlag));

      for (CreativeModeTab tab : CreativeModeTabRegistry.getSortedCreativeModeTabs()) {
         if (!tab.hasSearchBar() && tab.contains(item)) {
            tooltip.add(Math.min(1, tooltip.size()), tab.getDisplayName().copy().withStyle(ChatFormatting.BLUE));
            break;
         }
      }

      return tooltip;
   }

   private void renderLeftModel(GunSmithTableRecipe recipe) {
      float rotationPeriod = 8.0F;
      int xPos = this.leftPos + 60;
      int yPos = this.topPos + 50;
      int startX = this.leftPos + 3;
      int startY = this.topPos + 16;
      int width = 128;
      int height = 99;
      float rotPitch = 15.0F;
      Window window = Minecraft.getInstance().getWindow();
      double windowGuiScale = window.getGuiScale();
      int scissorX = (int)(startX * windowGuiScale);
      int scissorY = (int)(window.getHeight() - (startY + height) * windowGuiScale);
      int scissorW = (int)(width * windowGuiScale);
      int scissorH = (int)(height * windowGuiScale);
      RenderSystem.enableScissor(scissorX, scissorY, scissorW, scissorH);
      Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).setFilter(false, false);
      RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      Matrix4fStack posestack = RenderSystem.getModelViewStack();
      posestack.pushMatrix();
      posestack.translate(xPos, yPos, 200.0F);
      posestack.translate(8.0F, 8.0F, 0.0F);
      posestack.scale(1.0F, -1.0F, 1.0F);
      posestack.scale(this.scale, this.scale, this.scale);
      float rot = (float)(GunTime.nowMillis() % (int)(rotationPeriod * 1000.0F)) * (360.0F / (rotationPeriod * 1000.0F));
      posestack.rotate(Axis.XP.rotationDegrees(rotPitch));
      posestack.rotate(Axis.YP.rotationDegrees(rot));
      RenderSystem.applyModelViewMatrix();
      PoseStack tmpPose = new PoseStack();
      MultiBufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
      Lighting.setupForFlatItems();
      Minecraft.getInstance()
         .getItemRenderer()
         .renderStatic(recipe.getOutput(), ItemDisplayContext.FIXED, 15728880, OverlayTexture.NO_OVERLAY, tmpPose, bufferSource, null, 0);
      RenderHelper.endBatch(bufferSource);
      RenderSystem.enableDepthTest();
      Lighting.setupFor3DItems();
      posestack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.disableScissor();
   }

   protected void renderLabels(@NotNull GuiGraphics gui, int mouseX, int mouseY) {
   }

   protected void renderBg(@NotNull GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
      gui.blit(SIDE, this.leftPos, this.topPos, 0, 0, 134, 187);
      if (!this.emptyByHandFilterMessage.isEmpty()) {
         GuiTextureHelper.blitNineSliced(gui, TEXTURE, this.leftPos + 136, this.topPos, 208, this.imageHeight + 1, 4, 96, 107, 112, 19);
      } else {
         gui.blit(TEXTURE, this.leftPos + 136, this.topPos + 27, 0, 0, 208, 160);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private record RecipeSortKey(String namespace, int sort, String recipeId) {
   }
}
