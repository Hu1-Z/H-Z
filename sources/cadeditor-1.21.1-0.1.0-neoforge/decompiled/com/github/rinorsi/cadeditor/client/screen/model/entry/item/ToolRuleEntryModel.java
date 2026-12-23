package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemEditorCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.component.Tool.Rule;
import net.minecraft.world.level.block.Block;

public class ToolRuleEntryModel extends EntryModel {
   private final List<ResourceLocation> blockIds = new ArrayList<>();
   private final List<ResourceLocation> tagIds = new ArrayList<>();
   private final List<ResourceLocation> defaultBlockIds = new ArrayList<>();
   private final List<ResourceLocation> defaultTagIds = new ArrayList<>();
   private final ObjectProperty<ToolRuleEntryModel.DropBehavior> behaviorProperty = ObjectProperty.create(ToolRuleEntryModel.DropBehavior.INHERIT);
   private ToolRuleEntryModel.DropBehavior defaultBehavior = ToolRuleEntryModel.DropBehavior.INHERIT;
   private String speedText = "";
   private Float speedValue;
   private String defaultSpeedText = "";
   private Float defaultSpeedValue;

   public ToolRuleEntryModel(ItemEditorCategoryModel category) {
      this(category, null);
   }

   public ToolRuleEntryModel(ItemEditorCategoryModel category, Rule rule) {
      super(category);
      if (rule != null) {
         rule.blocks().unwrapKey().ifPresent(tagKey -> this.tagIds.add(tagKey.location()));
         if (this.tagIds.isEmpty()) {
            rule.blocks()
               .stream()
               .map(holder -> holder.unwrapKey().map(ResourceKey::location).orElse(null))
               .filter(id -> id != null)
               .forEach(this.blockIds::add);
         }

         rule.speed().ifPresent(value -> {
            this.speedValue = value;
            this.speedText = this.trimFloat(value);
         });
         this.behaviorProperty.setValue(ToolRuleEntryModel.DropBehavior.fromOptional(rule.correctForDrops()));
      }

      this.captureDefaults();
   }

   public List<ResourceLocation> getBlockIds() {
      return List.copyOf(this.blockIds);
   }

   public void setBlockIds(List<ResourceLocation> ids) {
      this.blockIds.clear();
      ids.stream().distinct().forEach(this.blockIds::add);
   }

   public List<ResourceLocation> getTagIds() {
      return List.copyOf(this.tagIds);
   }

   public void setTagIds(List<ResourceLocation> ids) {
      this.tagIds.clear();
      ids.stream().distinct().forEach(this.tagIds::add);
   }

   public void clearSelections() {
      this.blockIds.clear();
      this.tagIds.clear();
   }

   public ToolRuleEntryModel.DropBehavior getBehavior() {
      return this.behaviorProperty.getValue();
   }

   public ObjectProperty<ToolRuleEntryModel.DropBehavior> behaviorProperty() {
      return this.behaviorProperty;
   }

   public void setBehavior(ToolRuleEntryModel.DropBehavior behavior) {
      this.behaviorProperty.setValue(behavior == null ? ToolRuleEntryModel.DropBehavior.INHERIT : behavior);
   }

   public String getSpeedText() {
      return this.speedText;
   }

   public boolean setSpeedText(String text) {
      String trimmed = text == null ? "" : text.trim();
      this.speedText = trimmed;
      if (trimmed.isEmpty()) {
         this.speedValue = null;
         return true;
      }

      try {
         this.speedValue = Float.parseFloat(trimmed);
         return true;
      } catch (NumberFormatException ex) {
         this.speedValue = null;
         return false;
      }
   }

   public boolean hasSelection() {
      return !this.blockIds.isEmpty() || !this.tagIds.isEmpty();
   }

   public Component getSummaryComponent() {
      if (!this.hasSelection()) {
         return ModTexts.gui("tool_rule_blocks_empty").copy().withStyle(ChatFormatting.GRAY);
      }

      List<Component> entries = this.buildSummaryEntries();
      if (entries.isEmpty()) {
         return ModTexts.gui("tool_rule_blocks_empty").copy().withStyle(ChatFormatting.GRAY);
      }

      MutableComponent first = entries.get(0).copy();
      String text = first.getString();
      int maxLength = 255;
      if (text.length() > maxLength) {
         first = Component.literal(text.substring(0, maxLength - 1) + "...").withStyle(first.getStyle());
      }

      if (entries.size() > 1) {
         first.append(Component.literal(" +" + (entries.size() - 1)).withStyle(ChatFormatting.DARK_GRAY));
      }

      return first;
   }

   public List<Component> getSummaryTooltip() {
      List<Component> tooltip = new ArrayList<>();
      if (!this.hasSelection()) {
         tooltip.add(ModTexts.gui("tool_rule_blocks_empty").copy().withStyle(ChatFormatting.GRAY));
      } else {
         this.addSectionLines(tooltip, ModTexts.gui("tool_rule_tags").copy(), this.tagIds, true);
         this.addSectionLines(tooltip, ModTexts.gui("tool_rule_blocks").copy(), this.blockIds, false);
      }

      tooltip.add(Component.empty());
      tooltip.add(this.buildSpeedTooltip());
      tooltip.add(this.buildBehaviorTooltip());
      return tooltip;
   }

   private List<Component> buildSummaryEntries() {
      List<Component> entries = new ArrayList<>();
      this.tagIds.forEach(id -> entries.add(Component.literal("#" + id).withStyle(ChatFormatting.AQUA)));
      this.blockIds.forEach(id -> entries.add(Component.literal(id.toString()).withStyle(ChatFormatting.WHITE)));
      return entries;
   }

   private void addSectionLines(List<Component> tooltip, MutableComponent title, List<ResourceLocation> ids, boolean tags) {
      if (!ids.isEmpty()) {
         tooltip.add(
            title.withStyle(ChatFormatting.GRAY)
               .append(Component.literal(": ").withStyle(ChatFormatting.DARK_GRAY))
               .append(Component.literal(Integer.toString(ids.size())).withStyle(ChatFormatting.GOLD))
         );
         ids.forEach(id -> {
            String text = tags ? "#" + id : id.toString();
            tooltip.add(Component.literal("  " + text).withStyle(tags ? ChatFormatting.AQUA : ChatFormatting.WHITE));
         });
      }
   }

   private MutableComponent buildSpeedTooltip() {
      MutableComponent line = ModTexts.gui("tool_rule_speed")
         .copy()
         .withStyle(ChatFormatting.GRAY)
         .append(Component.literal(": ").withStyle(ChatFormatting.DARK_GRAY));
      if (this.speedValue != null) {
         line.append(Component.literal(this.trimFloat(this.speedValue)).withStyle(ChatFormatting.GOLD));
      } else if (!this.speedText.isEmpty()) {
         line.append(Component.literal(this.speedText).withStyle(ChatFormatting.RED));
      } else {
         line.append(Component.literal("-").withStyle(ChatFormatting.DARK_GRAY));
      }

      return line;
   }

   private MutableComponent buildBehaviorTooltip() {
      return ModTexts.gui("tool_rule_behavior")
         .copy()
         .withStyle(ChatFormatting.GRAY)
         .append(Component.literal(": ").withStyle(ChatFormatting.DARK_GRAY))
         .append(this.behaviorProperty.getValue().getText().copy())
         .append(Component.literal(" ").withStyle(ChatFormatting.DARK_GRAY))
         .append(this.behaviorProperty.getValue().getDescription().copy());
   }

   public Optional<Rule> toRule(RegistryLookup<Block> lookup) {
      if (this.hasSelection() && lookup != null) {
         if (this.tagIds.size() == 1 && this.blockIds.isEmpty()) {
            TagKey<Block> tagKey = TagKey.create(Registries.BLOCK, this.tagIds.get(0));
            Optional<Named<Block>> named = lookup.get(tagKey);
            return named.isEmpty()
               ? Optional.empty()
               : Optional.of(new Rule((HolderSet)named.get(), Optional.ofNullable(this.speedValue), this.behaviorProperty.getValue().toOptional()));
         }

         Set<Holder<Block>> holders = new LinkedHashSet<>();

         for (ResourceLocation tagId : this.tagIds) {
            TagKey<Block> tagKey = TagKey.create(Registries.BLOCK, tagId);
            Optional<Named<Block>> named = lookup.get(tagKey);
            if (named.isEmpty()) {
               return Optional.empty();
            }

            named.get().stream().forEach(holders::add);
         }

         for (ResourceLocation blockId : this.blockIds) {
            ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, blockId);
            Optional<Reference<Block>> holder = lookup.get(key);
            if (holder.isEmpty()) {
               return Optional.empty();
            }

            holders.add((Holder<Block>)holder.get());
         }

         if (holders.isEmpty()) {
            return Optional.empty();
         }

         HolderSet<Block> blockSet = HolderSet.direct(new ArrayList<>(holders));
         return Optional.of(new Rule(blockSet, Optional.ofNullable(this.speedValue), this.behaviorProperty.getValue().toOptional()));
      } else {
         return Optional.empty();
      }
   }

   public void setFromRule(Rule rule) {
      this.tagIds.clear();
      this.blockIds.clear();
      if (rule.blocks().unwrapKey().isPresent()) {
         this.tagIds.add(((TagKey)rule.blocks().unwrapKey().get()).location());
      } else {
         rule.blocks().stream().map(holder -> holder.unwrapKey().map(ResourceKey::location).orElse(null)).filter(id -> id != null).forEach(this.blockIds::add);
      }

      rule.speed().ifPresentOrElse(value -> {
         this.speedValue = value;
         this.speedText = this.trimFloat(value);
      }, () -> {
         this.speedValue = null;
         this.speedText = "";
      });
      this.behaviorProperty.setValue(ToolRuleEntryModel.DropBehavior.fromOptional(rule.correctForDrops()));
      this.captureDefaults();
   }

   @Override
   public void reset() {
      this.blockIds.clear();
      this.blockIds.addAll(this.defaultBlockIds);
      this.tagIds.clear();
      this.tagIds.addAll(this.defaultTagIds);
      this.behaviorProperty.setValue(this.defaultBehavior);
      this.speedValue = this.defaultSpeedValue;
      this.speedText = this.defaultSpeedText;
      this.setValid(true);
   }

   @Override
   public void apply() {
      this.captureDefaults();
      this.setValid(true);
   }

   private void captureDefaults() {
      this.defaultBlockIds.clear();
      this.defaultBlockIds.addAll(this.blockIds);
      this.defaultTagIds.clear();
      this.defaultTagIds.addAll(this.tagIds);
      this.defaultBehavior = this.behaviorProperty.getValue();
      this.defaultSpeedValue = this.speedValue;
      this.defaultSpeedText = this.speedText;
   }

   private String trimFloat(float value) {
      String text = Float.toString(value);
      if (text.indexOf(46) >= 0) {
         while (text.endsWith("0")) {
            text = text.substring(0, text.length() - 1);
         }

         if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
         }
      }

      return text;
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.TOOL_RULE;
   }

   public enum DropBehavior {
      INHERIT("inherit"),
      ALLOW("allow"),
      DENY("deny");

      private final String translationSuffix;

      DropBehavior(String translationSuffix) {
         this.translationSuffix = translationSuffix;
      }

      public Component getText() {
         return Component.translatable("cadeditor.gui.tool_rule_behavior." + this.translationSuffix);
      }

      public MutableComponent getDescription() {
         return Component.translatable("cadeditor.gui.tool_rule_behavior.desc." + this.translationSuffix).withStyle(ChatFormatting.DARK_GRAY);
      }

      public Optional<Boolean> toOptional() {
         return switch (this) {
            case INHERIT -> Optional.empty();
            case ALLOW -> Optional.of(true);
            case DENY -> Optional.of(false);
         };
      }

      public static ToolRuleEntryModel.DropBehavior fromOptional(Optional<Boolean> optional) {
         if (optional.isEmpty()) {
            return INHERIT;
         } else {
            return optional.get() ? ALLOW : DENY;
         }
      }
   }
}
