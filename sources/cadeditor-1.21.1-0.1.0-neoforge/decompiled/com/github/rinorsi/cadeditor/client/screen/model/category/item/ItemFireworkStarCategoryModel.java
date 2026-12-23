package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ActionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EnumEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.FireworkColorEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.FireworkExplosion.Shape;

public class ItemFireworkStarCategoryModel extends ItemEditorCategoryModel {
   private final FireworkExplosionEditor explosion = new FireworkExplosionEditor();
   private boolean loadedFromStack;

   public ItemFireworkStarCategoryModel(ItemEditorModel editor) {
      super(ModTexts.FIREWORK_STAR, editor);
   }

   @Override
   protected void setupEntries() {
      if (!this.loadedFromStack) {
         this.loadFromStack();
         this.loadedFromStack = true;
      }

      EnumEntryModel<Shape> shapeEntry = new EnumEntryModel<>(
         this, ModTexts.FIREWORK_SHAPE, Shape.values(), this.explosion.getShape(), this.explosion::setShape
      );
      BooleanEntryModel trailEntry = new BooleanEntryModel(this, ModTexts.FIREWORK_TRAIL, this.explosion.hasTrail(), this.explosion::setHasTrail);
      BooleanEntryModel twinkleEntry = new BooleanEntryModel(this, ModTexts.FIREWORK_TWINKLE, this.explosion.hasTwinkle(), this.explosion::setHasTwinkle);
      this.getEntries().add(shapeEntry);
      this.getEntries().add(trailEntry);
      this.getEntries().add(twinkleEntry);
      this.addColorEntries(this.explosion.getColors(), true);
      this.getEntries().add(new ActionEntryModel(this, ModTexts.FIREWORK_ADD_PRIMARY_COLOR, () -> this.addColor(this.explosion.getColors())));
      this.addColorEntries(this.explosion.getFadeColors(), false);
      this.getEntries().add(new ActionEntryModel(this, ModTexts.FIREWORK_ADD_FADE_COLOR, () -> this.addColor(this.explosion.getFadeColors())));
   }

   private void loadFromStack() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      FireworkExplosion current = (FireworkExplosion)stack.get(DataComponents.FIREWORK_EXPLOSION);
      if (current != null) {
         this.explosion.setShape(current.shape());
         this.copyList(current.colors(), this.explosion.getColors());
         this.copyList(current.fadeColors(), this.explosion.getFadeColors());
         this.explosion.setHasTrail(current.hasTrail());
         this.explosion.setHasTwinkle(current.hasTwinkle());
      } else {
         this.explosion.getColors().clear();
         this.explosion.getFadeColors().clear();
         this.explosion.setShape(Shape.SMALL_BALL);
         this.explosion.setHasTrail(false);
         this.explosion.setHasTwinkle(false);
      }
   }

   private void addColorEntries(List<Integer> colors, boolean primary) {
      for (int i = 0; i < colors.size(); i++) {
         int index = i;
         FireworkColorEntryModel entry = new FireworkColorEntryModel(
            this,
            primary ? ModTexts.fireworkPrimaryColor(index + 1) : ModTexts.fireworkFadeColor(index + 1),
            colors.get(i),
            value -> colors.set(index, value),
            () -> this.removeColor(colors, index)
         );
         this.getEntries().add(entry);
      }
   }

   private void addColor(List<Integer> colors) {
      colors.add(Integer.MIN_VALUE);
      this.initalize();
   }

   private void removeColor(List<Integer> colors, int index) {
      if (index >= 0 && index < colors.size()) {
         colors.remove(index);
         this.initalize();
      }
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (this.explosion.getColors().isEmpty()) {
         stack.remove(DataComponents.FIREWORK_EXPLOSION);
      } else {
         stack.set(DataComponents.FIREWORK_EXPLOSION, this.explosion.toComponent());
      }
   }

   private void copyList(IntList source, List<Integer> destination) {
      destination.clear();
      if (source != null) {
         for (int i = 0; i < source.size(); i++) {
            destination.add(source.getInt(i));
         }
      }
   }
}
