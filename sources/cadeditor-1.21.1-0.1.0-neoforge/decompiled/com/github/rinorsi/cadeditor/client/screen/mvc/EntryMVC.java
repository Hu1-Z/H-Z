package com.github.rinorsi.cadeditor.client.screen.mvc;

import com.github.franckyi.guapi.api.mvc.MVC;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.ActionEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.AddListEntryEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.BooleanEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntityEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EnumEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.FilteredSelectionEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.NumberEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.SelectionEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.StringEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.TextEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.entity.EntityEquipmentEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.entity.VillagerTradeItemsEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.entity.VillagerTradeValuesEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.ArmorColorEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.AttributeModifierEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.EnchantmentEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.FireworkColorEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.FoodEffectEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.FoodUsingConvertsToEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.HideFlagEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.ItemContainerSlotEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.MapDecorationEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.PotionEffectEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.PotionSelectionEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.ToolRuleEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.item.WritableBookPagesEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.vault.VaultEntityEntryController;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.vault.VaultItemEntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ActionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.AddListEntryEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntityEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EnumEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.FilteredSelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.NumberEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.SelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.StringEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.TextEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.EntityEquipmentEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.VillagerTradeItemsEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.VillagerTradeValuesEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.ArmorColorEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.AttributeModifierEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.EnchantmentEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.FireworkColorEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.FoodEffectEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.FoodUsingConvertsToEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.HideFlagEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.ItemContainerSlotEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.MapDecorationEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.PotionSelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.ToolRuleEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.WritableBookPagesEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.vault.VaultEntityEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.vault.VaultItemEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.ActionEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.AddListEntryEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.BooleanEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntityEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EnumEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.NumberEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.SelectionEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.StringEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.TextEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.entity.EntityEquipmentEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.entity.VillagerTradeItemsEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.entity.VillagerTradeValuesEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.ArmorColorEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.AttributeModifierEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.EnchantmentEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.FireworkColorEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.FoodEffectEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.FoodUsingConvertsToEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.HideFlagEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.ItemContainerSlotEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.MapDecorationEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.PotionEffectEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.PotionSelectionEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.ToolRuleEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.WritableBookPagesEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.vault.VaultEntityEntryView;
import com.github.rinorsi.cadeditor.client.screen.view.entry.vault.VaultItemEntryView;

public final class EntryMVC implements MVC<EntryModel, EntryView, EntryController<EntryModel, EntryView>> {
   public static final EntryMVC INSTANCE = new EntryMVC();

   public EntryView setup(EntryModel model) {
      return switch (model.getType()) {
         case STRING -> (StringEntryView)MVC.createViewAndBind((StringEntryModel)model, StringEntryView::new, StringEntryController::new);
         case NUMBER -> (NumberEntryView)MVC.createViewAndBind((NumberEntryModel)model, NumberEntryView::new, NumberEntryController::new);
         case TEXT -> (TextEntryView)MVC.createViewAndBind((TextEntryModel)model, TextEntryView::new, TextEntryController::new);
         case ENUM -> this.createEnumViewAndBind((EnumEntryModel)model);
         case ACTION -> (ActionEntryView)MVC.createViewAndBind((ActionEntryModel)model, ActionEntryView::new, ActionEntryController::new);
         case ADD_LIST_ENTRY -> (AddListEntryEntryView)MVC.createViewAndBind(
            (AddListEntryEntryModel)model, AddListEntryEntryView::new, AddListEntryEntryController::new
         );
         case BOOLEAN -> (BooleanEntryView)MVC.createViewAndBind((BooleanEntryModel)model, BooleanEntryView::new, BooleanEntryController::new);
         case ITEM -> throw new AssertionError("Not implemented");
         case ENTITY -> (EntityEntryView)MVC.createViewAndBind((EntityEntryModel)model, EntityEntryView::new, EntityEntryController::new);
         case ENCHANTMENT -> (EnchantmentEntryView)MVC.createViewAndBind(
            (EnchantmentEntryModel)model, EnchantmentEntryView::new, EnchantmentEntryController::new
         );
         case HIDE_FLAG -> (HideFlagEntryView)MVC.createViewAndBind((HideFlagEntryModel)model, HideFlagEntryView::new, HideFlagEntryController::new);
         case ATTRIBUTE_MODIFIER -> (AttributeModifierEntryView)MVC.createViewAndBind(
            (AttributeModifierEntryModel)model, AttributeModifierEntryView::new, AttributeModifierEntryController::new
         );
         case SELECTION -> (SelectionEntryView)MVC.createViewAndBind((SelectionEntryModel)model, SelectionEntryView::new, SelectionEntryController::new);
         case FILTERED_SELECTION -> (SelectionEntryView)MVC.createViewAndBind(
            (FilteredSelectionEntryModel)model, SelectionEntryView::new, FilteredSelectionEntryController::new
         );
         case SELECTION_POTION -> (PotionSelectionEntryView)MVC.createViewAndBind(
            (PotionSelectionEntryModel)model, PotionSelectionEntryView::new, PotionSelectionEntryController::new
         );
         case POTION_EFFECT -> (PotionEffectEntryView)MVC.createViewAndBind(
            (PotionEffectEntryModel)model, PotionEffectEntryView::new, PotionEffectEntryController::new
         );
         case FOOD_EFFECT -> {
            FoodEffectEntryModel foodModel = (FoodEffectEntryModel)model;
            foodModel.initalize();
            FoodEffectEntryView foodView = new FoodEffectEntryView();
            foodView.build();
            FoodEffectEntryController foodController = new FoodEffectEntryController(foodModel, foodView);
            foodController.bind();
            yield foodView;
         }
         case ARMOR_COLOR -> (ArmorColorEntryView)MVC.createViewAndBind((ArmorColorEntryModel)model, ArmorColorEntryView::new, ArmorColorEntryController::new);
         case FIREWORK_COLOR -> (FireworkColorEntryView)MVC.createViewAndBind(
            (FireworkColorEntryModel)model, FireworkColorEntryView::new, FireworkColorEntryController::new
         );
         case VAULT_ITEM -> (VaultItemEntryView)MVC.createViewAndBind((VaultItemEntryModel)model, VaultItemEntryView::new, VaultItemEntryController::new);
         case ENTITY_EQUIPMENT -> (EntityEquipmentEntryView)MVC.createViewAndBind(
            (EntityEquipmentEntryModel)model, EntityEquipmentEntryView::new, EntityEquipmentEntryController::new
         );
         case VAULT_ENTITY -> (VaultEntityEntryView)MVC.createViewAndBind(
            (VaultEntityEntryModel)model, VaultEntityEntryView::new, VaultEntityEntryController::new
         );
         case CONTAINER_SLOT -> (ItemContainerSlotEntryView)MVC.createViewAndBind(
            (ItemContainerSlotEntryModel)model, ItemContainerSlotEntryView::new, ItemContainerSlotEntryController::new
         );
         case MAP_DECORATION -> (MapDecorationEntryView)MVC.createViewAndBind(
            (MapDecorationEntryModel)model, MapDecorationEntryView::new, MapDecorationEntryController::new
         );
         case TOOL_RULE -> (ToolRuleEntryView)MVC.createViewAndBind((ToolRuleEntryModel)model, ToolRuleEntryView::new, ToolRuleEntryController::new);
         case FOOD_USING_CONVERTS_TO -> (FoodUsingConvertsToEntryView)MVC.createViewAndBind(
            (FoodUsingConvertsToEntryModel)model, FoodUsingConvertsToEntryView::new, FoodUsingConvertsToEntryController::new
         );
         case WRITABLE_BOOK_PAGES -> (WritableBookPagesEntryView)MVC.createViewAndBind(
            (WritableBookPagesEntryModel)model, WritableBookPagesEntryView::new, WritableBookPagesEntryController::new
         );
         case VILLAGER_TRADE_ITEMS -> (VillagerTradeItemsEntryView)MVC.createViewAndBind(
            (VillagerTradeItemsEntryModel)model, VillagerTradeItemsEntryView::new, VillagerTradeItemsEntryController::new
         );
         case VILLAGER_TRADE_VALUES -> (VillagerTradeValuesEntryView)MVC.createViewAndBind(
            (VillagerTradeValuesEntryModel)model, VillagerTradeValuesEntryView::new, VillagerTradeValuesEntryController::new
         );
         case VILLAGER_TRADE -> throw new IllegalStateException("Villager trade base model should not be instantiated as entry");
      };
   }

   private <E> EntryView createEnumViewAndBind(EnumEntryModel<E> model) {
      return MVC.createViewAndBind(model, EnumEntryView::new, EnumEntryController::new);
   }
}
