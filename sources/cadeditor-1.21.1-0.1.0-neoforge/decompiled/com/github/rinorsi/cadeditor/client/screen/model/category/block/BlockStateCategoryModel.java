package com.github.rinorsi.cadeditor.client.screen.model.category.block;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.rinorsi.cadeditor.client.screen.model.BlockEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EnumEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.lang3.StringUtils;

public class BlockStateCategoryModel extends BlockEditorCategoryModel {
   public BlockStateCategoryModel(BlockEditorModel editor) {
      super(ModTexts.BLOCK_STATE, editor);
   }

   @Override
   protected void setupEntries() {
      for (Property<?> property : this.getBlockState().getProperties()) {
         MutableComponent name = GuapiHelper.text(StringUtils.capitalize(property.getName().toLowerCase()));
         if (property instanceof BooleanProperty booleanProperty) {
            this.getEntries()
               .add(
                  new BooleanEntryModel(this, name, (Boolean)this.getBlockState().getValue(booleanProperty), value -> this.updateState(booleanProperty, value))
               );
         } else if (property instanceof IntegerProperty integerProperty) {
            this.getEntries()
               .add(
                  new IntegerEntryModel(
                     this,
                     name,
                     (Integer)this.getBlockState().getValue(integerProperty),
                     value -> this.updateState(integerProperty, value),
                     integerProperty.getPossibleValues()::contains
                  )
               );
         } else {
            this.addEnumProperty(name, property);
         }
      }
   }

   private <E extends Comparable<E>> void addEnumProperty(MutableComponent text, Property<E> property) {
      this.getEntries()
         .add(
            new EnumEntryModel<>(this, text, property.getPossibleValues(), this.getBlockState().getValue(property), value -> this.updateState(property, value))
         );
   }
}
