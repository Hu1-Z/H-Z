package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.MapDecorationEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.MapDecorationEntryView;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;

public class MapDecorationEntryController extends EntryController<MapDecorationEntryModel, MapDecorationEntryView> {
   private boolean updating = false;
   private List<MapDecorationEntryModel.DecorationTypeOption> typeOptions = List.of();
   private Map<String, MapDecorationEntryModel.DecorationTypeOption> typeOptionById = Map.of();

   public MapDecorationEntryController(MapDecorationEntryModel model, MapDecorationEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getNameField().textProperty().addListener(this.model.nameProperty()::setValue);
      this.model.nameProperty().addListener(this.view.getNameField()::setText);
      this.view.getNameField().setValidator(v -> v == null || v.isBlank() || !v.contains("|"));
      RegistryLookup<MapDecorationType> decorationLookup = (RegistryLookup<MapDecorationType>)ClientUtil.registryAccess()
         .lookup(Registries.MAP_DECORATION_TYPE)
         .orElse(null);
      this.typeOptions = MapDecorationEntryModel.DecorationTypeOption.collect(decorationLookup);
      this.view.setTypeOptions(this.typeOptions);
      this.typeOptions = List.copyOf(this.view.getTypeSelector().getValues());
      this.typeOptionById = this.typeOptions.stream().collect(LinkedHashMap::new, (map, option) -> map.put(option.getResourceId(), option), Map::putAll);
      this.view.getTypeSelector().valueProperty().addListener(val -> {
         if (!this.updating) {
            if (val != null) {
               String id = val.getResourceId();
               if (id != null && !id.isBlank()) {
                  this.updating = true;
                  this.model.typeProperty().setValue(id);
                  this.updating = false;
               }
            }
         }
      });
      this.model.typeProperty().addListener(value -> {
         if (!this.updating) {
            if (value != null && !value.isBlank()) {
               MapDecorationEntryModel.DecorationTypeOption option = this.resolveOption(value);
               if (option != null) {
                  if (option != this.view.getTypeSelector().getValue()) {
                     this.updating = true;
                     this.view.getTypeSelector().setValue(option);
                     this.updating = false;
                  }
               }
            }
         }
      });
      this.view.getXField().textProperty().addListener(this.model.xTextProperty()::setValue);
      this.model.xTextProperty().addListener(this.view.getXField()::setText);
      this.view.getZField().textProperty().addListener(this.model.zTextProperty()::setValue);
      this.model.zTextProperty().addListener(this.view.getZField()::setText);
      this.view.getRotationField().textProperty().addListener(this.model.rotationTextProperty()::setValue);
      this.model.rotationTextProperty().addListener(this.view.getRotationField()::setText);
      this.view.getNameField().setText(this.model.nameProperty().getValue());
      this.view.getXField().setText(this.model.xTextProperty().getValue());
      this.view.getZField().setText(this.model.zTextProperty().getValue());
      this.view.getRotationField().setText(this.model.rotationTextProperty().getValue());
      MapDecorationEntryModel.DecorationTypeOption initType = null;
      String typeId = this.model.typeProperty().getValue();
      if (typeId != null && !typeId.isBlank()) {
         initType = this.resolveOption(typeId);
      }

      this.updating = true;
      if (initType != null) {
         this.view.getTypeSelector().setValue(initType);
      } else {
         MapDecorationEntryModel.DecorationTypeOption fallback = this.view.getTypeSelector().getValue();
         if (fallback == null && !this.typeOptions.isEmpty()) {
            fallback = this.typeOptions.get(0);
            this.view.getTypeSelector().setValue(fallback);
         }

         if (fallback != null) {
            this.model.typeProperty().setValue(fallback.getResourceId());
         } else {
            this.model.typeProperty().setValue("");
         }
      }

      this.updating = false;
   }

   private MapDecorationEntryModel.DecorationTypeOption resolveOption(String resourceId) {
      if (resourceId != null && !resourceId.isBlank()) {
         MapDecorationEntryModel.DecorationTypeOption direct = this.typeOptionById.get(resourceId);
         if (direct != null) {
            return direct;
         }

         ResourceLocation normalized = MapDecorationEntryModel.DecorationTypeOption.normalizeId(resourceId);
         return normalized == null ? null : this.typeOptionById.get(normalized.toString());
      } else {
         return null;
      }
   }
}
