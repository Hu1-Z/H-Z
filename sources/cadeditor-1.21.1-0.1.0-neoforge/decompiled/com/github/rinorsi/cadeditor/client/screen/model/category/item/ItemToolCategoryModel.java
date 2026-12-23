package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.FloatEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.ToolRuleEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Tool.Rule;
import net.minecraft.world.level.block.Block;

public class ItemToolCategoryModel extends ItemEditorCategoryModel {
   private float defaultMiningSpeed;
   private int damagePerBlock;

   public ItemToolCategoryModel(ItemEditorModel editor) {
      super(ModTexts.TOOL, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      Tool tool = (Tool)stack.get(DataComponents.TOOL);
      if (tool != null) {
         this.defaultMiningSpeed = tool.defaultMiningSpeed();
         this.damagePerBlock = tool.damagePerBlock();
      } else if (stack.getItem() instanceof DiggerItem digger) {
         this.defaultMiningSpeed = digger.getTier().getSpeed();
         this.damagePerBlock = digger.getTier().getUses() > 0 ? 1 : 0;
      } else {
         this.defaultMiningSpeed = 1.0F;
         this.damagePerBlock = 0;
      }

      this.getEntries()
         .add(new FloatEntryModel(this, ModTexts.TOOL_MINING_SPEED, this.defaultMiningSpeed, value -> this.defaultMiningSpeed = value == null ? 1.0F : value));
      this.getEntries()
         .add(
            new IntegerEntryModel(
               this, ModTexts.TOOL_DAMAGE_PER_BLOCK, this.damagePerBlock, value -> this.damagePerBlock = value == null ? 0 : Math.max(0, value)
            )
         );
      if (tool != null) {
         tool.rules().forEach(rule -> this.getEntries().add(new ToolRuleEntryModel(this, rule)));
      }
   }

   @Override
   public int getEntryListStart() {
      return 2;
   }

   @Override
   public EntryModel createNewListEntry() {
      return new ToolRuleEntryModel(this);
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      RegistryLookup<Block> blockLookup = (RegistryLookup<Block>)ClientUtil.registryAccess().lookup(Registries.BLOCK).orElse(null);
      List<Rule> parsedRules = new ArrayList<>();
      boolean hasInvalid = false;

      for (EntryModel entry : this.getEntries()) {
         if (entry instanceof ToolRuleEntryModel rule) {
            if (!rule.hasSelection() && rule.getSpeedText().isBlank()) {
               rule.setValid(true);
            } else if (blockLookup == null) {
               rule.setValid(false);
               hasInvalid = true;
            } else {
               Optional<Rule> parsed = rule.toRule(blockLookup);
               if (parsed.isPresent()) {
                  parsedRules.add(parsed.get());
                  rule.setValid(true);
               } else {
                  rule.setValid(false);
                  hasInvalid = true;
               }
            }
         }
      }

      if (!hasInvalid) {
         if (parsedRules.isEmpty() && Math.abs(this.defaultMiningSpeed - 1.0F) < 1.0E-6 && this.damagePerBlock <= 0) {
            stack.remove(DataComponents.TOOL);
         } else {
            stack.set(DataComponents.TOOL, new Tool(parsedRules, this.defaultMiningSpeed, this.damagePerBlock));
         }

         CompoundTag tag = this.getData();
         if (tag != null && tag.contains("components")) {
            CompoundTag components = tag.getCompound("components");
            components.remove("minecraft:tool");
            if (components.isEmpty()) {
               tag.remove("components");
            }
         }
      }
   }
}
