package com.tacz.guns.compat.jei;

import com.tacz.guns.GunMod;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.builder.BlockItemBuilder;
import com.tacz.guns.api.item.gun.GunItemManager;
import com.tacz.guns.compat.jei.category.AmmoQueryCategory;
import com.tacz.guns.compat.jei.category.AttachmentQueryCategory;
import com.tacz.guns.compat.jei.category.GunAmmoQueryCategory;
import com.tacz.guns.compat.jei.category.GunAttachmentQueryCategory;
import com.tacz.guns.compat.jei.category.GunSmithTableCategory;
import com.tacz.guns.compat.jei.entry.AmmoQueryEntry;
import com.tacz.guns.compat.jei.entry.AttachmentQueryData;
import com.tacz.guns.compat.jei.entry.GunAmmoQueryEntry;
import com.tacz.guns.compat.jei.transfer.GunSmithTableTransferHandler;
import com.tacz.guns.crafting.AmmoStorageUpgradeRecipe;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.init.ModItems;
import com.tacz.guns.init.ModRecipe;
import com.tacz.guns.resource.index.CommonBlockIndex;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

@JeiPlugin
public class GunModPlugin implements IModPlugin {
   private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("tacz", "jei");
   private Map<ResourceLocation, RecipeType<RecipeHolder<GunSmithTableRecipe>>> recipeTypeMap = new HashMap<>();

   public void registerCategories(IRecipeCategoryRegistration registration) {
      this.recipeTypeMap.clear();

      for (Entry<ResourceLocation, CommonBlockIndex> entry : TimelessAPI.getAllCommonBlockIndex()) {
         BlockItem item = entry.getValue().getBlock();
         ItemStack icon = BlockItemBuilder.create(item).setId(entry.getKey()).build();
         RecipeType<RecipeHolder<GunSmithTableRecipe>> type = RecipeType.createRecipeHolderType(
            ResourceLocation.fromNamespaceAndPath("tacz", "gun_smith_table/" + entry.getKey().toString().replace(':', '_'))
         );
         registration.addRecipeCategories(
            new IRecipeCategory[]{new GunSmithTableCategory(registration.getJeiHelpers().getGuiHelper(), icon, type, item.getName(icon))}
         );
         this.recipeTypeMap.put(entry.getKey(), type);
      }

      registration.addRecipeCategories(new IRecipeCategory[]{new AttachmentQueryCategory(registration.getJeiHelpers().getGuiHelper())});
      registration.addRecipeCategories(new IRecipeCategory[]{new GunAttachmentQueryCategory(registration.getJeiHelpers().getGuiHelper())});
      registration.addRecipeCategories(new IRecipeCategory[]{new GunAmmoQueryCategory(registration.getJeiHelpers().getGuiHelper())});
      registration.addRecipeCategories(new IRecipeCategory[]{new AmmoQueryCategory(registration.getJeiHelpers().getGuiHelper())});
   }

   public void registerRecipes(IRecipeRegistration registration) {
      if (Minecraft.getInstance().level != null) {
         RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();
         List<RecipeHolder<GunSmithTableRecipe>> recipes = recipeManager.getAllRecipesFor(
            (net.minecraft.world.item.crafting.RecipeType)ModRecipe.GUN_SMITH_TABLE_CRAFTING.get()
         );
         long workbenchStart = System.nanoTime();

         for (Entry<ResourceLocation, RecipeType<RecipeHolder<GunSmithTableRecipe>>> entry : this.recipeTypeMap.entrySet()) {
            TimelessAPI.getCommonBlockIndex(entry.getKey())
               .ifPresent(
                  blockIndex -> {
                     List<RecipeHolder<GunSmithTableRecipe>> recipeList = blockIndex.getFilter()
                        .filter(recipes, RecipeHolder::id)
                        .stream()
                        .collect(Collectors.toList());
                     recipeList.removeIf(
                        recipe -> blockIndex.getData()
                           .getTabs()
                           .stream()
                           .noneMatch(tab -> Objects.equals(tab.id(), ((GunSmithTableRecipe)recipe.value()).getResult().getGroup()))
                     );
                     registration.addRecipes(entry.getValue(), recipeList);
                  }
               );
         }

         List<RecipeHolder<CraftingRecipe>> ammoStorageUpgradeRecipes = recipeManager.getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING)
            .stream()
            .filter(recipe -> recipe.value() instanceof AmmoStorageUpgradeRecipe)
            .map(GunModPlugin::expandToShapedRecipe)
            .toList();
         registration.addRecipes(RecipeTypes.CRAFTING, ammoStorageUpgradeRecipes);
         long workbenchNanos = System.nanoTime() - workbenchStart;
         long attachmentStart = System.nanoTime();
         AttachmentQueryData attachmentQueries = AttachmentQueryData.load();
         long attachmentBuildNanos = System.nanoTime() - attachmentStart;
         long attachmentRegisterNanos = registerTimed(registration, AttachmentQueryCategory.ATTACHMENT_QUERY, attachmentQueries.attachmentQueries());
         long gunAttachmentRegisterNanos = registerTimed(
            registration, GunAttachmentQueryCategory.GUN_ATTACHMENT_QUERY, attachmentQueries.gunAttachmentQueries()
         );
         long gunAmmoStart = System.nanoTime();
         List<GunAmmoQueryEntry> gunAmmoEntries = GunAmmoQueryEntry.getAllGunAmmoQueryEntries();
         long gunAmmoBuildNanos = System.nanoTime() - gunAmmoStart;
         long gunAmmoRegisterNanos = registerTimed(registration, GunAmmoQueryCategory.GUN_AMMO_QUERY, gunAmmoEntries);
         long ammoStart = System.nanoTime();
         List<AmmoQueryEntry> ammoEntries = AmmoQueryEntry.getAllAmmoQueryEntries(gunAmmoEntries);
         long ammoBuildNanos = System.nanoTime() - ammoStart;
         long ammoRegisterNanos = registerTimed(registration, AmmoQueryCategory.AMMO_QUERY, ammoEntries);
         GunMod.LOGGER
            .info(
               "JEI query timings (ms): workbench/crafting={}, attachment build={} ({} guns, {} attachments, {} checks), attachment register={}, gun-attachment register={}, gun-ammo build={}, gun-ammo register={}, ammo build={}, ammo register={}",
               new Object[]{
                  TimeUnit.NANOSECONDS.toMillis(workbenchNanos),
                  TimeUnit.NANOSECONDS.toMillis(attachmentBuildNanos),
                  attachmentQueries.gunCount(),
                  attachmentQueries.attachmentCount(),
                  attachmentQueries.compatibilityChecks(),
                  TimeUnit.NANOSECONDS.toMillis(attachmentRegisterNanos),
                  TimeUnit.NANOSECONDS.toMillis(gunAttachmentRegisterNanos),
                  TimeUnit.NANOSECONDS.toMillis(gunAmmoBuildNanos),
                  TimeUnit.NANOSECONDS.toMillis(gunAmmoRegisterNanos),
                  TimeUnit.NANOSECONDS.toMillis(ammoBuildNanos),
                  TimeUnit.NANOSECONDS.toMillis(ammoRegisterNanos)
               }
            );
      }
   }

   private static <T> long registerTimed(IRecipeRegistration registration, RecipeType<T> type, List<T> recipes) {
      long start = System.nanoTime();
      registration.addRecipes(type, recipes);
      return System.nanoTime() - start;
   }

   private static RecipeHolder<CraftingRecipe> expandToShapedRecipe(RecipeHolder<CraftingRecipe> holder) {
      AmmoStorageUpgradeRecipe recipe = (AmmoStorageUpgradeRecipe)holder.value();
      RegistryAccess registryAccess = Minecraft.getInstance().level.registryAccess();
      ShapedRecipePattern pattern = new ShapedRecipePattern(recipe.getRecipeWidth(), recipe.getRecipeHeight(), recipe.getIngredients(), Optional.empty());
      return new RecipeHolder(holder.id(), new ShapedRecipe("", CraftingBookCategory.MISC, pattern, recipe.getResultItem(registryAccess)));
   }

   public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
      for (Entry<ResourceLocation, RecipeType<RecipeHolder<GunSmithTableRecipe>>> entry : this.recipeTypeMap.entrySet()) {
         TimelessAPI.getCommonBlockIndex(entry.getKey()).ifPresent(blockIndex -> {
            ItemStack stack = BlockItemBuilder.create(blockIndex.getBlock()).setId(entry.getKey()).build();
            registration.addRecipeCatalyst(stack, new RecipeType[]{entry.getValue()});
         });
      }
   }

   public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
      for (RecipeType<RecipeHolder<GunSmithTableRecipe>> type : this.recipeTypeMap.values()) {
         registration.addRecipeTransferHandler(new GunSmithTableTransferHandler(type, registration.getTransferHelper()), type);
      }
   }

   public void registerItemSubtypes(ISubtypeRegistration registration) {
      registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, (Item)ModItems.AMMO.get(), GunModSubtype.getAmmoSubtype());
      registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, (Item)ModItems.ATTACHMENT.get(), GunModSubtype.getAttachmentSubtype());
      registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, (Item)ModItems.AMMO_BOX.get(), GunModSubtype.getAmmoBoxSubtype());
      registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, (Item)ModItems.WORKBENCH_111.get(), GunModSubtype.getTableSubType());
      registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, (Item)ModItems.WORKBENCH_121.get(), GunModSubtype.getTableSubType());
      registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, (Item)ModItems.WORKBENCH_211.get(), GunModSubtype.getTableSubType());
      GunItemManager.getAllGunItems()
         .forEach(item -> registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, (Item)item.get(), GunModSubtype.getGunSubtype()));
   }

   public ResourceLocation getPluginUid() {
      return UID;
   }
}
