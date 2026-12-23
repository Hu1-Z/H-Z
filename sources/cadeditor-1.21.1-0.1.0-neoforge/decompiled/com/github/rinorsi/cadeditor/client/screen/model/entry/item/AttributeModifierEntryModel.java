package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.StringProperty;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.network.chat.MutableComponent;

public class AttributeModifierEntryModel extends EntryModel {
   private final StringProperty attributeNameProperty;
   private final ObjectProperty<AttributeModifierEntryModel.Slot> slotProperty;
   private final ObjectProperty<AttributeModifierEntryModel.Operation> operationProperty;
   private final ObjectProperty<Double> amountProperty;
   private final UUID uuid;
   private final AttributeModifierEntryModel.AttributeModifierAction action;
   private final String defaultAttributeName;
   private final AttributeModifierEntryModel.Slot defaultSlot;
   private final AttributeModifierEntryModel.Operation defaultOperation;
   private final double defaultAmount;

   public AttributeModifierEntryModel(CategoryModel category, AttributeModifierEntryModel.AttributeModifierAction action) {
      this(category, "", AttributeModifierEntryModel.Slot.MAINHAND, AttributeModifierEntryModel.Operation.ADD, 0.0, UUID.randomUUID(), action);
   }

   public AttributeModifierEntryModel(
      CategoryModel category,
      String attributeName,
      String slot,
      int operation,
      double amount,
      UUID uuid,
      AttributeModifierEntryModel.AttributeModifierAction action
   ) {
      this(category, attributeName, AttributeModifierEntryModel.Slot.from(slot), AttributeModifierEntryModel.Operation.from(operation), amount, uuid, action);
   }

   public AttributeModifierEntryModel(
      CategoryModel category,
      String attributeName,
      AttributeModifierEntryModel.Slot slot,
      AttributeModifierEntryModel.Operation operation,
      double amount,
      UUID uuid,
      AttributeModifierEntryModel.AttributeModifierAction action
   ) {
      super(category);
      this.attributeNameProperty = StringProperty.create(attributeName);
      this.slotProperty = ObjectProperty.create(slot);
      this.operationProperty = ObjectProperty.create(operation);
      this.amountProperty = ObjectProperty.create(amount);
      this.uuid = uuid;
      this.action = action;
      this.defaultAttributeName = attributeName;
      this.defaultSlot = slot;
      this.defaultOperation = operation;
      this.defaultAmount = amount;
   }

   public String getAttributeName() {
      return this.attributeNameProperty().getValue();
   }

   public StringProperty attributeNameProperty() {
      return this.attributeNameProperty;
   }

   public void setAttributeName(String value) {
      this.attributeNameProperty().setValue(value);
   }

   public AttributeModifierEntryModel.Slot getSlot() {
      return this.slotProperty().getValue();
   }

   public ObjectProperty<AttributeModifierEntryModel.Slot> slotProperty() {
      return this.slotProperty;
   }

   public void setSlot(AttributeModifierEntryModel.Slot value) {
      this.slotProperty().setValue(value);
   }

   public AttributeModifierEntryModel.Operation getOperation() {
      return this.operationProperty().getValue();
   }

   public ObjectProperty<AttributeModifierEntryModel.Operation> operationProperty() {
      return this.operationProperty;
   }

   public void setOperation(AttributeModifierEntryModel.Operation value) {
      this.operationProperty().setValue(value);
   }

   public double getAmount() {
      return this.amountProperty().getValue();
   }

   public ObjectProperty<Double> amountProperty() {
      return this.amountProperty;
   }

   public void setAmount(Double value) {
      this.amountProperty().setValue(value);
   }

   @Override
   public void apply() {
      this.action
         .apply(
            this.attributeNameProperty.getValue(),
            this.slotProperty.getValue().getValue(),
            this.operationProperty.getValue().getValue(),
            this.amountProperty.getValue(),
            this.uuid
         );
   }

   @Override
   public void reset() {
      this.amountProperty().unbind();
      this.setAttributeName(this.defaultAttributeName);
      this.setSlot(this.defaultSlot);
      this.setOperation(this.defaultOperation);
      this.setAmount(this.defaultAmount);
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.ATTRIBUTE_MODIFIER;
   }

   @FunctionalInterface
   public interface AttributeModifierAction {
      void apply(String var1, String var2, int var3, double var4, UUID var6);
   }

   public enum Operation {
      ADD,
      MULTIPLY_BASE,
      MULTIPLY;

      private final MutableComponent text = ModTexts.attributeModifierOperationText(this.getValue());
      private final MutableComponent tooltip = ModTexts.attributeModifierOperationTooltip(this.getValue());

      public static AttributeModifierEntryModel.Operation from(int value) {
         for (AttributeModifierEntryModel.Operation operation : values()) {
            if (operation.getValue() == value) {
               return operation;
            }
         }

         return null;
      }

      public int getValue() {
         return this.ordinal();
      }

      public MutableComponent getText() {
         return this.text;
      }

      public MutableComponent getTooltip() {
         return this.tooltip;
      }

      @Override
      public String toString() {
         return this.name();
      }
   }

   public enum Slot {
      MAINHAND,
      OFFHAND,
      FEET,
      LEGS,
      CHEST,
      HEAD,
      ALL;

      private final MutableComponent text = ModTexts.gui(this.getValue());

      public static AttributeModifierEntryModel.Slot from(String value) {
         for (AttributeModifierEntryModel.Slot slot : values()) {
            if (Objects.equals(slot.getValue(), value)) {
               return slot;
            }
         }

         return ALL;
      }

      public String getValue() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public MutableComponent getText() {
         return this.text;
      }

      @Override
      public String toString() {
         return this.name();
      }
   }
}
