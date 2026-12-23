package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.EnumButton;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.MapDecorationEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.List;
import net.minecraft.network.chat.Component;

public class MapDecorationEntryView extends EntryView {
   private static final int LABEL_WIDTH = 110;
   private static final int FIELD_PREF_WIDTH = 180;
   private TextField nameField;
   private TextField xField;
   private TextField zField;
   private TextField rotationField;
   private EnumButton<MapDecorationEntryModel.DecorationTypeOption> typeSelector;

   @Override
   protected Node createContent() {
      return GuapiHelper.vBox(
            content -> {
               content.add(this.buildRow(ModTexts.MAP_DECORATION_NAME, this.nameField = this.sizedTextField(ModTexts.MAP_DECORATION_NAME)));
               content.add(this.buildRow(ModTexts.MAP_DECORATION_X, this.xField = this.sizedTextField(ModTexts.MAP_DECORATION_X)));
               content.add(this.buildRow(ModTexts.MAP_DECORATION_Z, this.zField = this.sizedTextField(ModTexts.MAP_DECORATION_Z)));
               content.add(this.buildRow(ModTexts.MAP_DECORATION_ROTATION, this.rotationField = this.sizedTextField(ModTexts.MAP_DECORATION_ROTATION)));
               content.add(
                  this.buildRow(
                     ModTexts.MAP_DECORATION_TYPE,
                     this.typeSelector = GuapiHelper.enumButton(MapDecorationEntryModel.DecorationTypeOption.defaults())
                        .prefHeight(16)
                        .prefWidth(180)
                        .maxWidth(Integer.MAX_VALUE)
                        .textFactory(MapDecorationEntryModel.DecorationTypeOption::getDisplayName)
                        .tooltip(ModTexts.MAP_DECORATION_TYPE)
                  )
               );
               content.spacing(4);
            }
         )
         .maxWidth(Integer.MAX_VALUE);
   }

   private TextField sizedTextField(Component placeholderText) {
      return GuapiHelper.textField().prefHeight(16).prefWidth(180).maxWidth(Integer.MAX_VALUE).placeholder(placeholderText);
   }

   private Node buildRow(Component labelText, Node field) {
      return GuapiHelper.hBox(row -> {
         row.add(this.createLabel(labelText));
         row.add(field, 1);
         row.spacing(6).align(GuapiHelper.CENTER_LEFT);
      }).maxWidth(Integer.MAX_VALUE);
   }

   private Label createLabel(Component labelText) {
      return GuapiHelper.label().label(labelText).prefWidth(110).textAlign(GuapiHelper.CENTER_RIGHT);
   }

   public void setTypeOptions(List<MapDecorationEntryModel.DecorationTypeOption> options) {
      MapDecorationEntryModel.DecorationTypeOption current = this.typeSelector.getValue();
      this.typeSelector.getValues().setAll(options);
      if (options.isEmpty()) {
         this.typeSelector.setValue(null);
      } else {
         if (current != null) {
            MapDecorationEntryModel.DecorationTypeOption matched = MapDecorationEntryModel.DecorationTypeOption.find(options, current.getResourceId());
            if (matched != null) {
               this.typeSelector.setValue(matched);
               return;
            }
         }

         this.typeSelector.setValue(options.get(0));
      }
   }

   public TextField getNameField() {
      return this.nameField;
   }

   public TextField getXField() {
      return this.xField;
   }

   public TextField getZField() {
      return this.zField;
   }

   public TextField getRotationField() {
      return this.rotationField;
   }

   public EnumButton<MapDecorationEntryModel.DecorationTypeOption> getTypeSelector() {
      return this.typeSelector;
   }
}
