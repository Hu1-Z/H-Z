package net.geforcemods.securitycraft.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.screen.BlockChangeDetectorScreen;
import net.geforcemods.securitycraft.screen.BlockPocketManagerScreen;
import net.geforcemods.securitycraft.screen.BlockReinforcerScreen;
import net.geforcemods.securitycraft.screen.CustomizeBlockScreen;
import net.geforcemods.securitycraft.screen.DisguiseModuleScreen;
import net.geforcemods.securitycraft.screen.InventoryScannerScreen;
import net.geforcemods.securitycraft.screen.ProjectorScreen;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

@JeiPlugin
public class SCJEIPlugin implements IModPlugin {
   public static final RecipeType<ReinforcerRecipe> VTS = RecipeType.create("securitycraft", "vanilla_to_securitycraft", ReinforcerRecipe.class);
   public static final RecipeType<ReinforcerRecipe> STV = RecipeType.create("securitycraft", "securitycraft_to_vanilla", ReinforcerRecipe.class);

   public void registerRecipes(IRecipeRegistration registration) {
      registration.addIngredientInfo(
         new ItemStack((ItemLike)SCContent.ADMIN_TOOL.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Utils.localize("gui.securitycraft:scManual.recipe.admin_tool")}
      );
      registration.addIngredientInfo(
         new ItemStack((ItemLike)SCContent.KEYPAD.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Utils.localize("gui.securitycraft:scManual.recipe." + Utils.getRegistryName((Block)SCContent.KEYPAD.get()).getPath())}
      );
      registration.addIngredientInfo(
         new ItemStack((ItemLike)SCContent.KEYPAD_CHEST.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Utils.localize("gui.securitycraft:scManual.recipe." + Utils.getRegistryName((Block)SCContent.KEYPAD_CHEST.get()).getPath())}
      );
      registration.addIngredientInfo(
         new ItemStack((ItemLike)SCContent.KEYPAD_FURNACE.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Utils.localize("gui.securitycraft:scManual.recipe." + Utils.getRegistryName((Block)SCContent.KEYPAD_FURNACE.get()).getPath())}
      );
      registration.addIngredientInfo(
         new ItemStack((ItemLike)SCContent.KEYPAD_SMOKER.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Utils.localize("gui.securitycraft:scManual.recipe." + Utils.getRegistryName((Block)SCContent.KEYPAD_SMOKER.get()).getPath())}
      );
      registration.addIngredientInfo(
         new ItemStack((ItemLike)SCContent.KEYPAD_BLAST_FURNACE.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Utils.localize("gui.securitycraft:scManual.recipe." + Utils.getRegistryName((Block)SCContent.KEYPAD_BLAST_FURNACE.get()).getPath())}
      );
      registration.addIngredientInfo(
         new ItemStack((ItemLike)SCContent.KEYPAD_TRAPDOOR.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Utils.localize("gui.securitycraft:scManual.recipe." + Utils.getRegistryName((Block)SCContent.KEYPAD_TRAPDOOR.get()).getPath())}
      );
      registration.addRecipes(
         VTS,
         IReinforcedBlock.VANILLA_TO_SECURITYCRAFT
            .entrySet()
            .stream()
            .filter(entry -> entry.getKey().asItem() != Items.AIR && entry.getValue().asItem() != Items.AIR)
            .map(entry -> new ReinforcerRecipe(entry.getKey(), entry.getValue()))
            .toList()
      );
      registration.addRecipes(
         STV,
         IReinforcedBlock.SECURITYCRAFT_TO_VANILLA
            .entrySet()
            .stream()
            .filter(entry -> entry.getKey().asItem() != Items.AIR && entry.getValue().asItem() != Items.AIR)
            .map(entry -> new ReinforcerRecipe(entry.getValue(), entry.getKey()))
            .toList()
      );
   }

   public void registerCategories(IRecipeCategoryRegistration registration) {
      registration.addRecipeCategories(new IRecipeCategory[]{new VanillaToSecurityCraftCategory(registration.getJeiHelpers().getGuiHelper())});
      registration.addRecipeCategories(new IRecipeCategory[]{new SecurityCraftToVanillaCategory(registration.getJeiHelpers().getGuiHelper())});
   }

   public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
      registration.addRecipeCatalyst(new ItemStack((ItemLike)SCContent.KEYPAD_FURNACE.get()), new RecipeType[]{RecipeTypes.SMELTING});
      registration.addRecipeCatalyst(new ItemStack((ItemLike)SCContent.KEYPAD_SMOKER.get()), new RecipeType[]{RecipeTypes.SMOKING});
      registration.addRecipeCatalyst(new ItemStack((ItemLike)SCContent.KEYPAD_BLAST_FURNACE.get()), new RecipeType[]{RecipeTypes.BLASTING});
      registration.addRecipeCatalyst(new ItemStack((ItemLike)SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL_1.get()), new RecipeType[]{VTS});
      registration.addRecipeCatalyst(new ItemStack((ItemLike)SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL_2.get()), new RecipeType[]{VTS, STV});
      registration.addRecipeCatalyst(new ItemStack((ItemLike)SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL_3.get()), new RecipeType[]{VTS, STV});
   }

   public void registerGuiHandlers(IGuiHandlerRegistration registration) {
      registration.addGuiContainerHandler(BlockChangeDetectorScreen.class, new SlotMover());
      registration.addGuiContainerHandler(BlockPocketManagerScreen.class, new SlotMover());
      registration.addGuiContainerHandler(BlockReinforcerScreen.class, new SlotMover());
      registration.addGuiContainerHandler(CustomizeBlockScreen.class, new SlotMover());
      registration.addGuiContainerHandler(DisguiseModuleScreen.class, new SlotMover());
      registration.addGuiContainerHandler(ProjectorScreen.class, new SlotMover());
      registration.addGhostIngredientHandler(InventoryScannerScreen.class, new InventoryScannerGhostIngredientHandler());
   }

   public ResourceLocation getPluginUid() {
      return SecurityCraft.resLoc("securitycraft");
   }
}
