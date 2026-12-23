package com.tacz.guns.compat.emi;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.BlockItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.compat.jei.entry.AmmoQueryEntry;
import com.tacz.guns.compat.jei.entry.AttachmentQueryData;
import com.tacz.guns.compat.jei.entry.AttachmentQueryEntry;
import com.tacz.guns.compat.jei.entry.GunAmmoQueryEntry;
import com.tacz.guns.compat.jei.entry.GunAttachmentQueryEntry;
import com.tacz.guns.crafting.AmmoStorageUpgradeRecipe;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.init.ModCreativeTabs;
import com.tacz.guns.init.ModRecipe;
import com.tacz.guns.inventory.GunSmithTableMenu;
import com.tacz.guns.resource.index.CommonBlockIndex;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

@EmiEntrypoint
public class GunModEmiPlugin implements EmiPlugin {
   private static final ResourceLocation ATTACHMENT_QUERY = id("attachment_query");
   private static final ResourceLocation GUN_ATTACHMENT_QUERY = id("gun_attachment_query");
   private static final ResourceLocation GUN_AMMO_QUERY = id("gun_ammo_query");
   private static final ResourceLocation AMMO_QUERY = id("ammo_query");

   public void register(EmiRegistry registry) {
      this.registerStackComparisons(registry);
      Map<ResourceLocation, EmiRecipeCategory> workbenchCategories = this.registerWorkbenches(registry);
      this.registerWorkbenchRecipes(registry, workbenchCategories);
      this.registerAmmoStorageRecipes(registry);
      AttachmentQueryData attachmentQueries = AttachmentQueryData.load();
      this.registerAttachmentQueries(registry, attachmentQueries.attachmentQueries());
      this.registerGunAttachmentQueries(registry, attachmentQueries.gunAttachmentQueries());
      this.registerAmmoQueries(registry);
      registry.addRecipeHandler(GunSmithTableMenu.TYPE, new GunSmithTableEmiRecipeHandler());
   }

   private void registerStackComparisons(EmiRegistry registry) {
      TimelessAPI.getAllCommonGunIndex()
         .forEach(
            entry -> this.registerIdentifierComparison(
               registry, GunItemBuilder.create().setId(entry.getKey()).build(), stack -> stack.getItem() instanceof IGun gun ? gun.getGunId(stack) : null
            )
         );
      TimelessAPI.getAllCommonAttachmentIndex()
         .forEach(
            entry -> this.registerIdentifierComparison(
               registry,
               AttachmentItemBuilder.create().setId(entry.getKey()).build(),
               stack -> stack.getItem() instanceof IAttachment attachment ? attachment.getAttachmentId(stack) : null
            )
         );
      TimelessAPI.getAllCommonAmmoIndex()
         .forEach(
            entry -> this.registerIdentifierComparison(
               registry, AmmoItemBuilder.create().setId(entry.getKey()).build(), stack -> stack.getItem() instanceof IAmmo ammo ? ammo.getAmmoId(stack) : null
            )
         );
   }

   private void registerIdentifierComparison(EmiRegistry registry, ItemStack stack, Function<ItemStack, ResourceLocation> identifier) {
      if (!stack.isEmpty()) {
         registry.setDefaultComparison(EmiStack.of(stack), Comparison.compareData(emiStack -> identifier.apply(emiStack.getItemStack())));
      }
   }

   private Map<ResourceLocation, EmiRecipeCategory> registerWorkbenches(EmiRegistry registry) {
      Map<ResourceLocation, EmiRecipeCategory> categories = new HashMap<>();

      for (Entry<ResourceLocation, CommonBlockIndex> entry : TimelessAPI.getAllCommonBlockIndex()) {
         BlockItem block = entry.getValue().getBlock();
         ItemStack icon = BlockItemBuilder.create(block).setId(entry.getKey()).build();
         ResourceLocation categoryId = id("gun_smith_table/" + entry.getKey().toString().replace(':', '_'));
         EmiRecipeCategory category = new TaczEmiCategory(categoryId, EmiStack.of(icon), block.getName(icon));
         registry.addCategory(category);
         registry.addWorkstation(category, EmiStack.of(icon));
         categories.put(entry.getKey(), category);
      }

      return categories;
   }

   private void registerWorkbenchRecipes(EmiRegistry registry, Map<ResourceLocation, EmiRecipeCategory> categories) {
      List<RecipeHolder<GunSmithTableRecipe>> recipes = registry.getRecipeManager().getAllRecipesFor((RecipeType)ModRecipe.GUN_SMITH_TABLE_CRAFTING.get());

      for (Entry<ResourceLocation, EmiRecipeCategory> entry : categories.entrySet()) {
         TimelessAPI.getCommonBlockIndex(entry.getKey())
            .ifPresent(
               blockIndex -> {
                  for (RecipeHolder<GunSmithTableRecipe> holder : blockIndex.getFilter()
                     .filter(recipes, RecipeHolder::id)
                     .stream()
                     .filter(
                        recipe -> blockIndex.getData()
                           .getTabs()
                           .stream()
                           .anyMatch(tab -> Objects.equals(tab.id(), ((GunSmithTableRecipe)recipe.value()).getResult().getGroup()))
                     )
                     .toList()) {
                     List<EmiIngredient> inputs = ((GunSmithTableRecipe)holder.value())
                        .getInputs()
                        .stream()
                        .map(input -> EmiIngredient.of(input.getIngredient(), input.getCount()))
                        .toList();
                     registry.addRecipe(
                        new TaczEmiRecipe(
                           entry.getValue(),
                           syntheticId("gun_smith_table", entry.getKey() + "/" + holder.id()),
                           TaczEmiRecipe.Layout.GUN_SMITH_TABLE,
                           inputs,
                           List.of(EmiStack.of(((GunSmithTableRecipe)holder.value()).getOutput())),
                           null,
                           null,
                           null,
                           holder.id()
                        )
                     );
                  }
               }
            );
      }
   }

   private void registerAmmoStorageRecipes(EmiRegistry registry) {
      for (RecipeHolder<CraftingRecipe> holder : registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
         if (holder.value() instanceof AmmoStorageUpgradeRecipe recipe) {
            List<EmiIngredient> inputs = recipe.getIngredients().stream().<EmiIngredient>map(EmiIngredient::of).toList();
            registry.addRecipe(
               new EmiCraftingRecipe(inputs, EmiStack.of(recipe.getResultItem(RegistryAccess.EMPTY)), syntheticId("ammo_storage_upgrade", holder.id()), false)
            );
         }
      }
   }

   private void registerAttachmentQueries(EmiRegistry registry, List<AttachmentQueryEntry> entries) {
      EmiRecipeCategory category = this.queryCategory(
         registry,
         ATTACHMENT_QUERY,
         Component.translatable("jei.tacz.attachment_query.title"),
         ((CreativeModeTab)ModCreativeTabs.ATTACHMENT_SCOPE_TAB.get()).getIconItem()
      );

      for (int i = 0; i < entries.size(); i++) {
         AttachmentQueryEntry entry = entries.get(i);
         EmiIngredient extraInput = entry.getExtraAllowGunStacks().isEmpty()
            ? null
            : EmiIngredient.of(entry.getExtraAllowGunStacks().stream().map(EmiStack::of).toList());
         registry.addRecipe(
            new TaczEmiRecipe(
               category,
               syntheticId("attachment_query", Integer.toString(i)),
               TaczEmiRecipe.Layout.ATTACHMENT_QUERY,
               entry.getAllowGunStacks().stream().<EmiStack>map(EmiStack::of).map(ingredient -> (EmiIngredient)ingredient).toList(),
               List.of(EmiStack.of(entry.getAttachmentStack())),
               null,
               null,
               extraInput,
               null
            )
         );
      }
   }

   private void registerGunAttachmentQueries(EmiRegistry registry, List<GunAttachmentQueryEntry> entries) {
      EmiRecipeCategory category = this.queryCategory(
         registry,
         GUN_ATTACHMENT_QUERY,
         Component.translatable("jei.tacz.gun_attachment_query.title"),
         ((CreativeModeTab)ModCreativeTabs.GUN_RIFLE_TAB.get()).getIconItem()
      );

      for (int i = 0; i < entries.size(); i++) {
         GunAttachmentQueryEntry entry = entries.get(i);
         Component typeName = Component.translatable("tacz.type." + entry.getAttachmentType().name().toLowerCase(Locale.ROOT) + ".name");
         Component header = Component.translatable("jei.tacz.gun_attachment_query.group", new Object[]{typeName, entry.getTotalAttachmentCount()});
         Component footer = pageText("jei.tacz.gun_attachment_query.page", entry.getPageNumber(), entry.getPageCount());
         registry.addRecipe(
            new TaczEmiRecipe(
               category,
               syntheticId("gun_attachment_query", Integer.toString(i)),
               TaczEmiRecipe.Layout.GUN_ATTACHMENT_QUERY,
               entry.getAttachmentStacks().stream().<EmiStack>map(EmiStack::of).map(ingredient -> (EmiIngredient)ingredient).toList(),
               List.of(EmiStack.of(entry.getGunStack())),
               header,
               footer,
               null,
               null
            )
         );
      }
   }

   private void registerAmmoQueries(EmiRegistry registry) {
      EmiRecipeCategory gunAmmoCategory = this.queryCategory(
         registry,
         GUN_AMMO_QUERY,
         Component.translatable("jei.tacz.gun_ammo_query.title"),
         ((CreativeModeTab)ModCreativeTabs.GUN_RIFLE_TAB.get()).getIconItem()
      );
      EmiRecipeCategory ammoCategory = this.queryCategory(
         registry, AMMO_QUERY, Component.translatable("jei.tacz.ammo_query.title"), ((CreativeModeTab)ModCreativeTabs.AMMO_TAB.get()).getIconItem()
      );
      List<GunAmmoQueryEntry> gunAmmoEntries = GunAmmoQueryEntry.getAllGunAmmoQueryEntries();

      for (int i = 0; i < gunAmmoEntries.size(); i++) {
         GunAmmoQueryEntry entry = gunAmmoEntries.get(i);
         registry.addRecipe(
            new TaczEmiRecipe(
               gunAmmoCategory,
               syntheticId("gun_ammo_query", Integer.toString(i)),
               TaczEmiRecipe.Layout.GUN_AMMO_QUERY,
               List.of(EmiStack.of(entry.getAmmoStack())),
               List.of(EmiStack.of(entry.getGunStack())),
               Component.translatable("jei.tacz.gun_ammo_query.ammo"),
               null,
               null,
               null
            )
         );
      }

      List<AmmoQueryEntry> ammoEntries = AmmoQueryEntry.getAllAmmoQueryEntries(gunAmmoEntries);

      for (int i = 0; i < ammoEntries.size(); i++) {
         AmmoQueryEntry entry = ammoEntries.get(i);
         Component header = Component.translatable("jei.tacz.ammo_query.guns", new Object[]{entry.getTotalGunCount()});
         Component footer = pageText("jei.tacz.ammo_query.page", entry.getPageNumber(), entry.getPageCount());
         registry.addRecipe(
            new TaczEmiRecipe(
               ammoCategory,
               syntheticId("ammo_query", Integer.toString(i)),
               TaczEmiRecipe.Layout.AMMO_QUERY,
               entry.getGunStacks().stream().<EmiStack>map(EmiStack::of).map(ingredient -> (EmiIngredient)ingredient).toList(),
               List.of(EmiStack.of(entry.getAmmoStack())),
               header,
               footer,
               null,
               null
            )
         );
      }
   }

   private EmiRecipeCategory queryCategory(EmiRegistry registry, ResourceLocation id, Component title, ItemStack icon) {
      EmiRecipeCategory category = new TaczEmiCategory(id, EmiStack.of(icon), title);
      registry.addCategory(category);
      return category;
   }

   private static Component pageText(String key, int page, int pageCount) {
      return pageCount > 1 ? Component.translatable(key, new Object[]{page, pageCount}) : null;
   }

   private static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("tacz", path);
   }

   private static ResourceLocation syntheticId(String category, Object key) {
      return id("/emi/" + category + "/" + key.toString().replace(':', '_'));
   }
}
