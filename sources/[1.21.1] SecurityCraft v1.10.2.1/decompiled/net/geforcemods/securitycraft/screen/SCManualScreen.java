package net.geforcemods.securitycraft.screen;

import com.mojang.blaze3d.vertex.Tesselator;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.api.ICustomizable;
import net.geforcemods.securitycraft.api.IExplosive;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.api.IViewActivated;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedHopperBlock;
import net.geforcemods.securitycraft.items.SCManualItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.PageGroup;
import net.geforcemods.securitycraft.misc.SCManualPage;
import net.geforcemods.securitycraft.screen.components.HoverChecker;
import net.geforcemods.securitycraft.screen.components.IngredientDisplay;
import net.geforcemods.securitycraft.screen.components.TextHoverChecker;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.widget.ScrollPanel;

public class SCManualScreen extends Screen {
   private static final ResourceLocation PAGE = SecurityCraft.resLoc("textures/gui/info_book_texture.png");
   private static final ResourceLocation PAGE_WITH_SCROLL = SecurityCraft.resLoc("textures/gui/info_book_texture_special.png");
   private static final ResourceLocation TITLE_PAGE = SecurityCraft.resLoc("textures/gui/info_book_title_page.png");
   private static final ResourceLocation OWNABLE_SPRITE = SecurityCraft.resLoc("sc_manual/ownable");
   private static final ResourceLocation OWNABLE_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("sc_manual/ownable_highlighted");
   private static final ResourceLocation PASSCODE_PROTECTED_SPRITE = SecurityCraft.resLoc("sc_manual/passcode_protected");
   private static final ResourceLocation PASSCODE_PROTECTED_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("sc_manual/passcode_protected_highlighted");
   private static final ResourceLocation VIEW_ACTIVATED_SPRITE = SecurityCraft.resLoc("sc_manual/view_activated");
   private static final ResourceLocation VIEW_ACTIVATED_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("sc_manual/view_activated_highlighted");
   private static final ResourceLocation EXPLOSIVE_SPRITE = SecurityCraft.resLoc("sc_manual/explosive");
   private static final ResourceLocation EXPLOSIVE_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("sc_manual/explosive_highlighted");
   private static final ResourceLocation HAS_OPTIONS_SPRITE = SecurityCraft.resLoc("sc_manual/has_options");
   private static final ResourceLocation HAS_OPTIONS_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("sc_manual/has_options_highlighted");
   private static final ResourceLocation HAS_MODULES_SPRITE = SecurityCraft.resLoc("sc_manual/has_modules");
   private static final ResourceLocation HAS_MODULES_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("sc_manual/has_modules_highlighted");
   private static final ResourceLocation LOCKABLE_SPRITE = SecurityCraft.resLoc("sc_manual/lockable");
   private static final ResourceLocation LOCKABLE_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("sc_manual/lockable_highlighted");
   private static final ResourceLocation CUSTOMIZABLE_SPRITE = SecurityCraft.resLoc("sc_manual/customizable");
   private static final ResourceLocation CUSTOMIZABLE_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("sc_manual/customizable_highlighted");
   private static final ResourceLocation LINK_OUT_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("sc_manual/link_out_highlighted");
   private static final ResourceLocation LINK_OUT_SPRITE = SecurityCraft.resLoc("sc_manual/link_out");
   private static final ResourceLocation PAGE_FORWARD_HIGHLIGHTED_SPRITE = SecurityCraft.mcResLoc("widget/page_forward_highlighted");
   private static final ResourceLocation PAGE_FORWARD_SPRITE = SecurityCraft.mcResLoc("widget/page_forward");
   private static final ResourceLocation PAGE_BACKWARD_HIGHLIGHTED_SPRITE = SecurityCraft.mcResLoc("widget/page_backward_highlighted");
   private static final ResourceLocation PAGE_BACKWARD_SPRITE = SecurityCraft.mcResLoc("widget/page_backward");
   private static final int SUBPAGE_LENGTH = 1285;
   private static int lastPage = -1;
   private final MutableComponent intro1 = Utils.localize("gui.securitycraft:scManual.intro.1").setStyle(Style.EMPTY.withUnderlined(true));
   private final Component ourPatrons = Utils.localize("gui.securitycraft:scManual.patreon.title");
   private List<HoverChecker> hoverCheckers = new ArrayList<>();
   private int currentPage = lastPage;
   private NonNullList<Ingredient> recipe;
   private IngredientDisplay[] displays = new IngredientDisplay[9];
   private int startX = -1;
   private List<FormattedText> subpages = new ArrayList<>();
   private List<FormattedCharSequence> author = new ArrayList<>();
   private int currentSubpage = 0;
   private List<FormattedCharSequence> intro2;
   private SCManualScreen.PatronList patronList;
   private Button patreonLinkButton;
   private Button nextSubpage;
   private Button previousSubpage;
   private boolean explosive;
   private boolean ownable;
   private boolean passcodeProtected;
   private boolean viewActivated;
   private boolean hasOptions;
   private boolean lockable;
   private boolean hasModules;
   private IngredientDisplay pageIcon;
   private Component pageTitle;
   private Component designedBy;

   public SCManualScreen() {
      super(Component.translatable(((SCManualItem)SCContent.SC_MANUAL.get()).getDescriptionId()));
   }

   public void init() {
      byte startY = 2;
      this.startX = (this.width - 256) / 2;
      this.patreonLinkButton = (Button)this.addRenderableWidget(
         new SCManualScreen.HyperlinkButton(
            this.startX + 225,
            143,
            16,
            16,
            Component.empty(),
            b -> this.handleComponentClicked(Style.EMPTY.withClickEvent(new ClickEvent(Action.OPEN_URL, "https://www.patreon.com/Geforce")))
         )
      );
      this.patronList = (SCManualScreen.PatronList)this.addRenderableWidget(new SCManualScreen.PatronList(this.minecraft, 112, 90, 50, this.startX + 130));
      this.previousSubpage = (Button)this.addRenderableWidget(
         new SCManualScreen.ChangePageButton(
            this.startX + 155, startY + 95, PAGE_BACKWARD_SPRITE, PAGE_BACKWARD_HIGHLIGHTED_SPRITE, b -> this.previousSubpage()
         )
      );
      this.nextSubpage = (Button)this.addRenderableWidget(
         new SCManualScreen.ChangePageButton(this.startX + 180, startY + 95, PAGE_FORWARD_SPRITE, PAGE_FORWARD_HIGHLIGHTED_SPRITE, b -> this.nextSubpage())
      );
      this.addRenderableWidget(
         new SCManualScreen.ChangePageButton(this.startX + 22, startY + 188, PAGE_BACKWARD_SPRITE, PAGE_BACKWARD_HIGHLIGHTED_SPRITE, b -> this.previousPage())
      );
      this.addRenderableWidget(
         new SCManualScreen.ChangePageButton(this.startX + 210, startY + 188, PAGE_FORWARD_SPRITE, PAGE_FORWARD_HIGHLIGHTED_SPRITE, b -> this.nextPage())
      );

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            this.displays[i * 3 + j] = (IngredientDisplay)this.addRenderableOnly(new IngredientDisplay(this.startX + 101 + j * 19, 145 + i * 19));
         }
      }

      this.pageIcon = (IngredientDisplay)this.addRenderableOnly(new IngredientDisplay(this.startX + 19, 22));
      this.updateRecipeAndIcons();
      SCManualItem.PAGES.sort((page1, page2) -> {
         String key1 = page1.title().getString();
         String key2 = page2.title().getString();
         return key1.compareTo(key2);
      });
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      this.renderTransparentBackground(guiGraphics);
      guiGraphics.blit(
         this.currentPage == -1 ? TITLE_PAGE : (this.recipe != null && !this.recipe.isEmpty() ? PAGE : PAGE_WITH_SCROLL), this.startX, 5, 0, 0, 256, 250
      );

      for (Renderable renderable : this.renderables) {
         renderable.render(guiGraphics, mouseX, mouseY, partialTicks);
      }

      if (this.currentPage > -1) {
         String pageNumberText = this.currentPage + 2 + "/" + (SCManualItem.PAGES.size() + 1);
         if (this.subpages.size() > 1) {
            guiGraphics.drawString(this.font, this.currentSubpage + 1 + "/" + this.subpages.size(), this.startX + 205, 100, 9339504, false);
         }

         if (this.designedBy != null) {
            guiGraphics.drawWordWrap(this.font, this.designedBy, this.startX + 18, 150, 75, 0);
         }

         guiGraphics.drawString(this.font, this.pageTitle, this.startX + 39, 27, 0, false);
         guiGraphics.drawWordWrap(this.font, this.subpages.get(this.currentSubpage), this.startX + 18, 45, 225, 0);
         guiGraphics.drawString(this.font, pageNumberText, this.startX + 240 - this.font.width(pageNumberText), 182, 9339504, false);
         guiGraphics.blitSprite(this.ownable ? OWNABLE_HIGHLIGHTED_SPRITE : OWNABLE_SPRITE, this.startX + 29, 118, 16, 16);
         guiGraphics.blitSprite(this.passcodeProtected ? PASSCODE_PROTECTED_HIGHLIGHTED_SPRITE : PASSCODE_PROTECTED_SPRITE, this.startX + 56, 118, 16, 16);
         guiGraphics.blitSprite(this.viewActivated ? VIEW_ACTIVATED_HIGHLIGHTED_SPRITE : VIEW_ACTIVATED_SPRITE, this.startX + 82, 118, 16, 16);
         guiGraphics.blitSprite(this.explosive ? EXPLOSIVE_HIGHLIGHTED_SPRITE : EXPLOSIVE_SPRITE, this.startX + 107, 116, 18, 18);
         guiGraphics.blitSprite(this.hasOptions ? HAS_OPTIONS_HIGHLIGHTED_SPRITE : HAS_OPTIONS_SPRITE, this.startX + 136, 118, 16, 16);
         guiGraphics.blitSprite(this.hasModules ? HAS_MODULES_HIGHLIGHTED_SPRITE : HAS_MODULES_SPRITE, this.startX + 163, 118, 16, 16);
         guiGraphics.blitSprite(this.lockable ? LOCKABLE_HIGHLIGHTED_SPRITE : LOCKABLE_SPRITE, this.startX + 189, 118, 16, 16);
         guiGraphics.blitSprite(!this.hasOptions && !this.hasModules ? CUSTOMIZABLE_SPRITE : CUSTOMIZABLE_HIGHLIGHTED_SPRITE, this.startX + 213, 117, 16, 16);

         for (int i = 0; i < this.hoverCheckers.size(); i++) {
            HoverChecker chc = this.hoverCheckers.get(i);
            if (chc != null && chc.checkHover(mouseX, mouseY)) {
               if (chc instanceof TextHoverChecker thc && thc.getName() != null) {
                  guiGraphics.renderComponentTooltip(this.font, thc.getLines(), mouseX, mouseY);
                  break;
               }

               if (i < this.displays.length && !this.displays[i].getCurrentStack().isEmpty()) {
                  guiGraphics.renderTooltip(this.font, this.displays[i].getCurrentStack(), mouseX, mouseY);
                  break;
               }
            }
         }
      } else {
         String pageNumberText = "1/" + (SCManualItem.PAGES.size() + 1);
         guiGraphics.drawString(this.font, this.intro1, this.width / 2 - this.font.width(this.intro1) / 2, 22, 0, false);

         for (int i = 0; i < this.intro2.size(); i++) {
            FormattedCharSequence text = this.intro2.get(i);
            guiGraphics.drawString(this.font, text, this.width / 2 - this.font.width(text) / 2, 150 + 10 * i, 0, false);
         }

         for (int i = 0; i < this.author.size(); i++) {
            FormattedCharSequence text = this.author.get(i);
            guiGraphics.drawString(this.font, text, this.width / 2 - this.font.width(text) / 2, 180 + 10 * i, 0, false);
         }

         guiGraphics.drawString(this.font, pageNumberText, this.startX + 240 - this.font.width(pageNumberText), 182, 9339504, false);
         guiGraphics.drawString(this.font, this.ourPatrons, this.width / 2 - this.font.width(this.ourPatrons) / 2 + 34, 40, 0, false);
      }
   }

   public void tick() {
      super.tick();
      this.pageIcon.tick();

      for (IngredientDisplay display : this.displays) {
         display.tick();
      }
   }

   public void removed() {
      super.removed();
      lastPage = this.currentPage;
   }

   private void hideSubpageButtonsOnMainPage() {
      this.nextSubpage.visible = this.currentPage != -1 && this.subpages.size() > 1;
      this.previousSubpage.visible = this.currentPage != -1 && this.subpages.size() > 1;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (Screen.hasShiftDown()) {
         for (IngredientDisplay display : this.displays) {
            if (display != null) {
               display.changeRenderingStack(-scrollY);
            }
         }

         if (this.pageIcon != null) {
            this.pageIcon.changeRenderingStack(-scrollY);
         }

         return true;
      } else {
         if (this.currentPage == -1 && this.patronList != null && this.patronList.isMouseOver(mouseX, mouseY) && !this.patronList.patrons.isEmpty()) {
            this.patronList.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
            return true;
         }

         if (Screen.hasControlDown() && this.subpages.size() > 1) {
            switch ((int)Math.signum(scrollY)) {
               case -1:
                  this.nextSubpage();
                  break;
               case 1:
                  this.previousSubpage();
            }

            return true;
         } else {
            switch ((int)Math.signum(scrollY)) {
               case -1:
                  this.nextPage();
                  break;
               case 1:
                  this.previousPage();
            }

            this.nextSubpage.visible = this.currentPage != -1 && this.subpages.size() > 1;
            this.previousSubpage.visible = this.currentPage != -1 && this.subpages.size() > 1;
            return true;
         }
      }
   }

   private void nextPage() {
      this.currentPage++;
      if (this.currentPage > SCManualItem.PAGES.size() - 1) {
         this.currentPage = -1;
      }

      this.updateRecipeAndIcons();
      this.hideSubpageButtonsOnMainPage();
   }

   private void previousPage() {
      this.currentPage--;
      if (this.currentPage < -1) {
         this.currentPage = SCManualItem.PAGES.size() - 1;
      }

      this.updateRecipeAndIcons();
      this.hideSubpageButtonsOnMainPage();
   }

   private void nextSubpage() {
      this.currentSubpage++;
      if (this.currentSubpage == this.subpages.size()) {
         this.currentSubpage = 0;
      }
   }

   private void previousSubpage() {
      this.currentSubpage--;
      if (this.currentSubpage == -1) {
         this.currentSubpage = this.subpages.size() - 1;
      }
   }

   private void updateRecipeAndIcons() {
      this.currentSubpage = 0;
      this.hoverCheckers.clear();
      this.patreonLinkButton.visible = this.currentPage == -1;
      if (this.currentPage < 0) {
         for (IngredientDisplay display : this.displays) {
            display.setIngredient(Ingredient.EMPTY);
         }

         this.pageIcon.setIngredient(Ingredient.EMPTY);
         this.recipe = null;
         this.nextSubpage.visible = false;
         this.previousSubpage.visible = false;
         if (I18n.exists("gui.securitycraft:scManual.author")) {
            this.author = this.font.split(Utils.localize("gui.securitycraft:scManual.author"), 180);
         } else {
            this.author.clear();
         }

         this.intro2 = this.font.split(Utils.localize("gui.securitycraft:scManual.intro.2"), 202);
         this.patronList.fetchPatrons();
      } else {
         SCManualPage page = SCManualItem.PAGES.get(this.currentPage);
         String designerName = page.designedBy();
         Item item = page.item();
         PageGroup pageGroup = page.group();
         if (designerName != null && !designerName.isEmpty()) {
            this.designedBy = Utils.localize("gui.securitycraft:scManual.designedBy", designerName);
         } else {
            this.designedBy = null;
         }

         this.recipe = null;
         if (pageGroup == PageGroup.NONE) {
            Level level = Minecraft.getInstance().level;
            RegistryAccess registryAccess = level.registryAccess();

            for (RecipeHolder<?> recipeHolder : level.getRecipeManager().getRecipes()) {
               if (recipeHolder.value() instanceof ShapedRecipe shapedRecipe) {
                  ItemStack resultItem = shapedRecipe.getResultItem(registryAccess);
                  if (resultItem.is(item) && (!resultItem.is((Item)SCContent.LENS.get()) || !resultItem.has(DataComponents.DYED_COLOR))) {
                     NonNullList<Ingredient> ingredients = shapedRecipe.getIngredients();
                     NonNullList<Ingredient> recipeItems = NonNullList.withSize(9, Ingredient.EMPTY);

                     for (int i = 0; i < ingredients.size(); i++) {
                        recipeItems.set(this.getCraftMatrixPosition(i, shapedRecipe.getWidth(), shapedRecipe.getHeight()), (Ingredient)ingredients.get(i));
                     }

                     this.recipe = recipeItems;
                     break;
                  }
               } else if (recipeHolder.value() instanceof ShapelessRecipe shapelessRecipe
                  && shapelessRecipe.getResultItem(registryAccess).is(item)
                  && !recipeHolder.id().getPath().endsWith("_reset")) {
                  NonNullList<Ingredient> recipeItems = NonNullList.withSize(shapelessRecipe.getIngredients().size(), Ingredient.EMPTY);

                  for (int i = 0; i < recipeItems.size(); i++) {
                     recipeItems.set(i, (Ingredient)shapelessRecipe.getIngredients().get(i));
                  }

                  this.recipe = recipeItems;
                  break;
               }
            }
         } else if (pageGroup.hasRecipeGrid()) {
            Level level = Minecraft.getInstance().level;
            RegistryAccess registryAccess = level.registryAccess();
            Map<Integer, ItemStack[]> recipeStacks = new HashMap<>();
            List<Item> pageItems = Arrays.stream(pageGroup.getItems().getItems()).<Item>map(ItemStack::getItem).toList();
            int stacksLeft = pageItems.size();

            for (int i = 0; i < 9; i++) {
               recipeStacks.put(i, new ItemStack[pageItems.size()]);
            }

            for (RecipeHolder<?> recipeHolder : Minecraft.getInstance().level.getRecipeManager().getRecipes()) {
               if (stacksLeft == 0) {
                  break;
               }

               if (recipeHolder.value() instanceof ShapedRecipe shapedRecipe) {
                  if (!shapedRecipe.getResultItem(registryAccess).isEmpty() && pageItems.contains(shapedRecipe.getResultItem(registryAccess).getItem())) {
                     NonNullList<Ingredient> ingredients = shapedRecipe.getIngredients();

                     for (int i = 0; i < ingredients.size(); i++) {
                        ItemStack[] items = ((Ingredient)ingredients.get(i)).getItems();
                        if (items.length != 0) {
                           int indexToAddAt = pageItems.indexOf(shapedRecipe.getResultItem(registryAccess).getItem());
                           recipeStacks.get(this.getCraftMatrixPosition(i, shapedRecipe.getWidth(), shapedRecipe.getHeight()))[indexToAddAt] = items[0];
                        }
                     }

                     stacksLeft--;
                  }
               } else if (recipeHolder.value() instanceof ShapelessRecipe shapelessRecipe
                  && !shapelessRecipe.getResultItem(registryAccess).isEmpty()
                  && pageItems.contains(shapelessRecipe.getResultItem(registryAccess).getItem())
                  && !recipeHolder.id().getPath().endsWith("_reset")) {
                  NonNullList<Ingredient> ingredients = shapelessRecipe.getIngredients();

                  for (int i = 0; i < ingredients.size(); i++) {
                     ItemStack[] items = ((Ingredient)ingredients.get(i)).getItems();
                     if (items.length != 0) {
                        int indexToAddAt = pageItems.indexOf(shapelessRecipe.getResultItem(registryAccess).getItem());
                        recipeStacks.get(i)[indexToAddAt] = items[0];
                     }
                  }

                  stacksLeft--;
               }
            }

            this.recipe = NonNullList.withSize(9, Ingredient.EMPTY);
            recipeStacks.forEach((ix, stackArray) -> this.recipe.set(ix, Ingredient.of(Arrays.stream(stackArray).map(s -> s == null ? ItemStack.EMPTY : s))));
         }

         if (page.hasRecipeDescription()) {
            String name = Utils.getRegistryName(page.item()).getPath();
            this.hoverCheckers
               .add(new TextHoverChecker(144, 200, this.startX + 100, this.startX + 100 + 40 + 16, Utils.localize("gui.securitycraft:scManual.recipe." + name)));
         } else if (pageGroup == PageGroup.REINFORCED || item == ((ReinforcedHopperBlock)SCContent.REINFORCED_HOPPER.get()).asItem()) {
            this.recipe = null;
            this.hoverCheckers
               .add(
                  new TextHoverChecker(144, 200, this.startX + 100, this.startX + 100 + 40 + 16, Utils.localize("gui.securitycraft:scManual.recipe.reinforced"))
               );
         } else if (this.recipe != null) {
            for (int row = 0; row < 3; row++) {
               for (int column = 0; column < 3; column++) {
                  this.hoverCheckers
                     .add(new HoverChecker(144 + row * 19, 144 + row * 19 + 16, this.startX + 101 + column * 19, this.startX + 101 + column * 19 + 16));
               }
            }
         } else {
            this.hoverCheckers
               .add(new TextHoverChecker(144, 200, this.startX + 100, this.startX + 100 + 40 + 16, Utils.localize("gui.securitycraft:scManual.disabled")));
         }

         this.pageTitle = page.title();
         if (pageGroup != PageGroup.NONE) {
            this.pageIcon.setIngredient(pageGroup.getItems());
         } else {
            this.pageIcon.setIngredient(Ingredient.of(new ItemLike[]{page.item()}));
         }

         this.resetBlockEntityInfo();
         if (item instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            this.explosive = block instanceof IExplosive;
            if (this.explosive) {
               this.hoverCheckers
                  .add(new TextHoverChecker(118, 134, this.startX + 107, this.startX + 107 + 16, Utils.localize("gui.securitycraft:scManual.explosiveBlock")));
            }
         }

         Object inWorldObject = page.getInWorldObject();
         if (inWorldObject != null) {
            this.ownable = inWorldObject instanceof IOwnable;
            this.passcodeProtected = inWorldObject instanceof IPasscodeProtected;
            this.viewActivated = inWorldObject instanceof IViewActivated;
            this.lockable = inWorldObject instanceof ILockable;
            if (this.ownable) {
               this.hoverCheckers
                  .add(new TextHoverChecker(118, 134, this.startX + 29, this.startX + 29 + 16, Utils.localize("gui.securitycraft:scManual.ownableBlock")));
            }

            if (this.passcodeProtected) {
               this.hoverCheckers
                  .add(
                     new TextHoverChecker(
                        118, 134, this.startX + 55, this.startX + 55 + 16, Utils.localize("gui.securitycraft:scManual.passcodeProtectedBlock")
                     )
                  );
            }

            if (this.viewActivated) {
               this.hoverCheckers
                  .add(new TextHoverChecker(118, 134, this.startX + 81, this.startX + 81 + 16, Utils.localize("gui.securitycraft:scManual.viewActivatedBlock")));
            }

            if (inWorldObject instanceof ICustomizable customizableObj) {
               Option<?>[] options = customizableObj.customOptions();
               if (options.length > 0) {
                  List<Component> display = new ArrayList<>();
                  this.hasOptions = true;
                  display.add(Utils.localize("gui.securitycraft:scManual.options"));
                  display.add(Component.literal("---"));

                  for (Option<?> option : options) {
                     display.add(
                        Component.translatable(
                           "gui.securitycraft:scManual.option_text",
                           new Object[]{
                              Component.translatable(option.getDescriptionKey(Utils.getLanguageKeyDenotation(customizableObj))), option.getDefaultInfo()
                           }
                        )
                     );
                     display.add(Component.empty());
                  }

                  display.remove(display.size() - 1);
                  this.hoverCheckers.add(new TextHoverChecker(118, 134, this.startX + 136, this.startX + 136 + 16, display));
               }
            }

            if (inWorldObject instanceof IModuleInventory moduleInv && moduleInv.acceptedModules() != null && moduleInv.acceptedModules().length > 0) {
               List<Component> display = new ArrayList<>();
               this.hasModules = true;
               display.add(Utils.localize("gui.securitycraft:scManual.modules"));
               display.add(Component.literal("---"));

               for (ModuleType module : moduleInv.acceptedModules()) {
                  display.add(
                     Component.literal("- ").append(Utils.localize(moduleInv.getModuleDescriptionId(Utils.getLanguageKeyDenotation(moduleInv), module)))
                  );
                  display.add(Component.empty());
               }

               display.remove(display.size() - 1);
               this.hoverCheckers.add(new TextHoverChecker(118, 134, this.startX + 163, this.startX + 163 + 16, display));
            }

            if (this.lockable) {
               this.hoverCheckers
                  .add(new TextHoverChecker(118, 134, this.startX + 189, this.startX + 189 + 16, Utils.localize("gui.securitycraft:scManual.lockable")));
            }

            if (this.hasOptions || this.hasModules) {
               this.hoverCheckers
                  .add(
                     new TextHoverChecker(118, 134, this.startX + 213, this.startX + 213 + 16, Utils.localize("gui.securitycraft:scManual.customizableBlock"))
                  );
            }
         }

         if (this.recipe != null && !this.recipe.isEmpty()) {
            for (int i = 0; i < 3; i++) {
               for (int j = 0; j < 3; j++) {
                  int index = i * 3 + j;
                  if (index >= this.recipe.size()) {
                     this.displays[index].setIngredient(Ingredient.EMPTY);
                  } else {
                     this.displays[index].setIngredient((Ingredient)this.recipe.get(index));
                  }
               }
            }
         } else {
            for (IngredientDisplay display : this.displays) {
               display.setIngredient(Ingredient.EMPTY);
            }
         }

         this.subpages = this.font.getSplitter().splitLines(page.helpInfo(), 1285, Style.EMPTY);
         this.nextSubpage.visible = this.currentPage != -1 && this.subpages.size() > 1;
         this.previousSubpage.visible = this.currentPage != -1 && this.subpages.size() > 1;
      }
   }

   private void resetBlockEntityInfo() {
      this.explosive = false;
      this.ownable = false;
      this.passcodeProtected = false;
      this.viewActivated = false;
      this.hasOptions = false;
      this.lockable = false;
      this.hasModules = false;
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.patronList != null) {
         this.patronList.mouseClicked(mouseX, mouseY, button);
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (this.patronList != null) {
         this.patronList.mouseReleased(mouseX, mouseY, button);
      }

      return super.mouseReleased(mouseX, mouseY, button);
   }

   private int getCraftMatrixPosition(int i, int width, int height) {
      int index;
      if (width == 1) {
         if (height == 3) {
            index = i * 3 + 1;
         } else if (height == 2) {
            index = i * 3 + 1;
         } else {
            index = 4;
         }
      } else if (height == 1) {
         index = i + 3;
      } else if (width == 2) {
         index = i;
         if (i > 1) {
            index++;
            if (i > 3) {
               index++;
            }
         }
      } else if (height == 2) {
         index = i + 3;
      } else {
         index = i;
      }

      return index;
   }

   static class ChangePageButton extends Button {
      private final ResourceLocation normalSprite;
      private final ResourceLocation highlightedSprite;

      public ChangePageButton(int xPos, int yPos, ResourceLocation normalSprite, ResourceLocation highlightedSprite, OnPress onPress) {
         super(xPos, yPos, 23, 13, Component.empty(), onPress, DEFAULT_NARRATION);
         this.normalSprite = normalSprite;
         this.highlightedSprite = highlightedSprite;
      }

      public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
         guiGraphics.blitSprite(this.isHoveredOrFocused() ? this.highlightedSprite : this.normalSprite, this.getX(), this.getY(), 23, 13);
      }
   }

   static class HyperlinkButton extends Button {
      public HyperlinkButton(int xPos, int yPos, int width, int height, Component displayString, OnPress handler) {
         super(xPos, yPos, width, height, displayString, handler, s -> Component.empty());
      }

      public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partial) {
         this.isHovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
         guiGraphics.blitSprite(
            this.isHoveredOrFocused() ? SCManualScreen.LINK_OUT_HIGHLIGHTED_SPRITE : SCManualScreen.LINK_OUT_SPRITE, this.getX(), this.getY(), 16, 16
         );
      }
   }

   class PatronList extends ScrollPanel {
      private static final String PATRON_LIST_LINK = FMLEnvironment.production
         ? "https://gist.githubusercontent.com/bl4ckscor3/bdda6596012b1206816db034350b5717/raw"
         : "https://gist.githubusercontent.com/bl4ckscor3/3196e6740774e386871a74a9606eaa61/raw";
      private static final int SLOT_HEIGHT = 12;
      private final ExecutorService executor = Executors.newSingleThreadExecutor();
      private Future<List<String>> patronRequestFuture;
      private List<String> patrons = new ArrayList<>();
      private boolean patronsAvailable = false;
      private boolean error = false;
      private boolean patronsRequested;
      private final List<FormattedCharSequence> fetchErrorLines;
      private final List<FormattedCharSequence> noPatronsLines;
      private final Component loadingText = Utils.localize("gui.securitycraft:scManual.patreon.loading");

      public PatronList(Minecraft client, int width, int height, int top, int left) {
         super(client, width, height, top, left, 4, 6, -7437712, -8359851, -3031135);
         this.fetchErrorLines = SCManualScreen.this.font.split(Utils.localize("gui.securitycraft:scManual.patreon.error"), width);
         this.noPatronsLines = SCManualScreen.this.font.split(Utils.localize("advancements.empty"), width - 10);
      }

      protected int getContentHeight() {
         int height = this.patrons.size() * (9 + 3);
         if (height < this.bottom - this.top - 4) {
            height = this.bottom - this.top - 4;
         }

         return height;
      }

      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
         if (SCManualScreen.this.currentPage == -1) {
            if (this.patronsAvailable) {
               super.render(guiGraphics, mouseX, mouseY, partialTicks);
               int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border);
               int slotIndex = mouseListY / 12;
               if (mouseX >= this.left
                  && mouseX < this.right - 6
                  && slotIndex >= 0
                  && mouseListY >= 0
                  && slotIndex < this.patrons.size()
                  && mouseY >= this.top
                  && mouseY <= this.bottom) {
                  String patron = this.patrons.get(slotIndex);
                  int length = SCManualScreen.this.font.width(patron);
                  int baseY = this.top + this.border - (int)this.scrollDistance;
                  if (length >= this.width - 6) {
                     guiGraphics.renderTooltip(
                        SCManualScreen.this.font, List.of(Component.literal(patron)), Optional.empty(), this.left - 10, baseY + 12 * slotIndex + 12
                     );
                  }
               }

               if (this.patrons.isEmpty()) {
                  for (int i = 0; i < this.noPatronsLines.size(); i++) {
                     FormattedCharSequence line = this.noPatronsLines.get(i);
                     guiGraphics.drawString(
                        SCManualScreen.this.font,
                        line,
                        this.left + this.width / 2 - SCManualScreen.this.font.width(line) / 2,
                        this.top + 30 + i * 10,
                        -13421773,
                        false
                     );
                  }
               }
            } else if (this.error) {
               for (int i = 0; i < this.fetchErrorLines.size(); i++) {
                  FormattedCharSequence line = this.fetchErrorLines.get(i);
                  guiGraphics.drawString(
                     SCManualScreen.this.font,
                     line,
                     this.left + this.width / 2 - SCManualScreen.this.font.width(line) / 2,
                     this.top + 30 + i * 10,
                     -5242623,
                     false
                  );
               }
            } else if (this.patronRequestFuture != null && this.patronRequestFuture.isDone()) {
               try {
                  this.patrons = this.patronRequestFuture.get();
                  this.executor.shutdown();
                  this.patronsAvailable = true;
               } catch (InterruptedException | ExecutionException e) {
                  this.error = true;
               }
            } else {
               guiGraphics.drawString(
                  SCManualScreen.this.font,
                  this.loadingText,
                  this.left + this.width / 2 - SCManualScreen.this.font.width(this.loadingText) / 2,
                  this.top + 30,
                  0,
                  false
               );
            }
         }
      }

      protected void drawPanel(GuiGraphics guiGraphics, int entryRight, int relativeY, Tesselator tesselator, int mouseX, int mouseY) {
         for (int i = 0; i < this.patrons.size(); i++) {
            String patron = this.patrons.get(i);
            if (patron != null && !patron.isEmpty()) {
               guiGraphics.drawString(SCManualScreen.this.font, patron, this.left + 2, relativeY + 12 * i, 0, false);
            }
         }
      }

      public void fetchPatrons() {
         if (!this.patronsRequested) {
            this.patronRequestFuture = this.executor.submit(() -> {
               try (BufferedReader reader = new BufferedReader(new InputStreamReader(new URL(PATRON_LIST_LINK).openStream()))) {
                  return reader.lines().toList();
               } catch (IOException e) {
                  this.error = true;
                  return new ArrayList<>();
               }
            });
            this.patronsRequested = true;
         }
      }

      public NarrationPriority narrationPriority() {
         return NarrationPriority.NONE;
      }

      public void updateNarration(NarrationElementOutput narrationElementOutput) {
      }
   }
}
