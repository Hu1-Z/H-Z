package snownee.kiwi.client;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntConsumer;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import snownee.kiwi.Kiwi;
import snownee.kiwi.KiwiClientConfig;
import snownee.kiwi.config.KiwiConfigManager;
import snownee.kiwi.item.ModItem;
import snownee.kiwi.loader.Platform;
import snownee.kiwi.util.KUtil;

public final class TooltipEvents {
   public static final String disableDebugTooltipCommand = "@kiwi disable debugTooltip";
   private static final TooltipEvents.DebugTooltipCache cache = new TooltipEvents.DebugTooltipCache();
   private static boolean firstSeenDebugTooltip = true;
   private static long latestPressF3;
   private static boolean holdAlt;
   private static long holdAltStart;
   private static boolean showTagsBeforeAlt;

   private TooltipEvents() {
   }

   public static void globalTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
      if (KiwiClientConfig.globalTooltip) {
         ModItem.addTip(stack, tooltip, flag);
      }
   }

   public static void debugTooltip(ItemStack itemStack, TooltipContext context, TooltipFlag flag, List<Component> tooltip) {
      if (flag.isAdvanced()) {
         Minecraft mc = Minecraft.getInstance();
         long millis = Util.getMillis();
         if (KiwiClientConfig.f3CopyInInventory
            && mc.player != null
            && millis - latestPressF3 > 500L
            && InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 292)) {
            latestPressF3 = millis;
            MutableComponent component = Component.literal(BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString());
            mc.keyboardHandler.setClipboard(component.getString());
            mc.player.displayClientMessage(KUtil.clickToCopy(component), false);
            if (KiwiClientConfig.printDataComponentsWhenCopy) {
               try {
                  printDataComponents(itemStack, context.registries());
               } catch (Exception e) {
                  mc.player.displayClientMessage(Component.literal("Failed to print data components: " + e), false);
                  Kiwi.LOGGER.error("Failed to print data components", e);
               }
            }
         }

         if (KiwiClientConfig.hideDataComponentsTooltip) {
            tooltip.removeIf(c -> c.getContents() instanceof TranslatableContents && "item.components".equals(((TranslatableContents)c.getContents()).getKey()));
         }

         if (KiwiClientConfig.tagsTooltip) {
            cache.maybeUpdateTags(itemStack);
            boolean alt = Screen.hasAltDown();
            if (!holdAlt && alt) {
               holdAltStart = millis;
               showTagsBeforeAlt = cache.showTags;
            } else if (holdAlt && !alt && cache.showTags && millis - holdAltStart < 500L) {
               cache.pageNow = cache.pageNow + (Screen.hasControlDown() ? -1 : 1);
               cache.needUpdatePreferredType = true;
            }

            if (alt && millis - holdAltStart >= 500L) {
               cache.showTags = !showTagsBeforeAlt;
               cache.lastShowTags = millis;
            }

            holdAlt = alt;
            if (!cache.pages.isEmpty()) {
               trySendTipMsg(mc);
               cache.appendTagsTooltip(tooltip);
            }
         }
      }
   }

   private static void printDataComponents(ItemStack itemStack, Provider registries) {
      List<DataComponentType<?>> list = itemStack.getComponents()
         .keySet()
         .stream()
         .sorted(
            Comparator.comparing(DataComponentType::isTransient)
               .thenComparing($ -> Objects.equals(itemStack.getComponents().get($), DataComponents.COMMON_ITEM_COMPONENTS.get($)))
               .thenComparing($ -> Objects.requireNonNull(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey($)))
         )
         .toList();
      Font font = Minecraft.getInstance().font;
      RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);

      for (DataComponentType<?> type : list) {
         ResourceLocation id = Objects.requireNonNull(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type));
         boolean isTransient = type.isTransient();
         Component hoverText;
         if (isTransient) {
            hoverText = Component.literal("<transient>");
         } else {
            hoverText = NbtUtils.toPrettyComponent((Tag)type.codecOrThrow().encodeStart(ops, itemStack.get(type)).getOrThrow())
               .copy()
               .withStyle(ChatFormatting.WHITE);
         }

         ChatFormatting color;
         if (isTransient) {
            color = ChatFormatting.YELLOW;
         } else if (Objects.equals(itemStack.getComponents().get(type), DataComponents.COMMON_ITEM_COMPONENTS.get(type))) {
            color = ChatFormatting.GRAY;
         } else {
            color = ChatFormatting.GREEN;
         }

         Component value;
         if (font.width(hoverText) > 300) {
            FormattedText text = font.substrByWidth(hoverText, 300);
            List<MutableComponent> parts = Lists.newArrayList();
            text.visit((style, s) -> {
               parts.add(Component.literal(s).setStyle(style));
               return Optional.empty();
            }, Style.EMPTY);
            value = parts.stream().reduce(Component.empty(), MutableComponent::append).append(Component.literal("...").withStyle(ChatFormatting.GRAY));
         } else {
            value = hoverText;
         }

         Objects.requireNonNull(Minecraft.getInstance().player)
            .displayClientMessage(
               KUtil.clickToCopy(Component.literal("- %s: ".formatted(id)).withStyle(color).append(value), hoverText, hoverText.getString()), false
            );
      }
   }

   private static void trySendTipMsg(Minecraft mc) {
      if (firstSeenDebugTooltip && mc.player != null) {
         firstSeenDebugTooltip = false;
         if (KiwiClientConfig.debugTooltipMsg) {
            MutableComponent clickHere = Component.translatable("tip.kiwi.click_here")
               .withStyle($ -> $.withClickEvent(new ClickEvent(Action.COPY_TO_CLIPBOARD, "@kiwi disable debugTooltip")));
            mc.player.sendSystemMessage(Component.translatable("tip.kiwi.debug_tooltip", new Object[]{clickHere.withStyle(ChatFormatting.AQUA)}));
            KiwiClientConfig.debugTooltipMsg = false;
            KiwiConfigManager.getHandler(KiwiClientConfig.class).save();
         }
      }
   }

   private static class DebugTooltipCache {
      private final List<String> pageTypes = Lists.newArrayList();
      private final List<List<String>> pages = Lists.newArrayList();
      private final List<List<String>> translatedPages = Lists.newArrayList();
      private int pageNow = 0;
      private ItemStack itemStack = ItemStack.EMPTY;
      private boolean showTags;
      private long lastShowTags;
      private String preferredType;
      public boolean needUpdatePreferredType;

      public void maybeUpdateTags(ItemStack itemStack) {
         if (this.itemStack != itemStack) {
            this.itemStack = itemStack;
            this.pages.clear();
            this.translatedPages.clear();
            this.pageTypes.clear();
            this.pageNow = 0;
            this.addPages("item", itemStack.getTags());
            Item item = itemStack.getItem();
            Block block = Block.byItem(item);
            if (block != Blocks.AIR) {
               this.addPages("block", getTags(BuiltInRegistries.BLOCK, block));
            }

            if (item instanceof SpawnEggItem spawnEggItem) {
               EntityType<?> type = spawnEggItem.getType(itemStack);
               this.addPages("entity_type", getTags(BuiltInRegistries.ENTITY_TYPE, type));
            } else if (item instanceof BucketItem bucketItem) {
               this.addPages("fluid", getTags(BuiltInRegistries.FLUID, Platform.getFluidFromBucket(bucketItem)));
            }

            for (int i = 0; i < this.pages.size(); i++) {
               if (this.pageTypes.get(i).equals(this.preferredType)) {
                  this.pageNow = i;
                  break;
               }
            }
         }
      }

      private static <T> Stream<TagKey<T>> getTags(Registry<T> registry, T object) {
         return registry.getResourceKey(object).flatMap(registry::getHolder).stream().flatMap(Holder::tags);
      }

      public void addPages(String type, Stream<? extends TagKey<?>> stream) {
         List<? extends TagKey<?>> tags = stream.sorted(Comparator.comparing($ -> $.location())).toList();
         if (!tags.isEmpty()) {
            int i = 0;
            List<String> page = Lists.newArrayList();
            List<String> translatedPage = Lists.newArrayList();

            for (TagKey<?> tag : tags) {
               page.add("#" + tag.location());
               String translationKey = Platform.getTagTranslationKey(tag);
               if (I18n.exists(translationKey)) {
                  translatedPage.add("#" + I18n.get(translationKey, new Object[0]));
               } else {
                  translatedPage.add("#" + tag.location());
               }

               if (++i == KiwiClientConfig.tagsTooltipTagsPerPage) {
                  this.pages.add(page);
                  this.translatedPages.add(translatedPage);
                  this.pageTypes.add(type);
                  page = Lists.newArrayList();
                  translatedPage = Lists.newArrayList();
                  i = 0;
               }
            }

            if (!page.isEmpty()) {
               this.pages.add(page);
               this.translatedPages.add(translatedPage);
               this.pageTypes.add(type);
            }
         }
      }

      public void appendTagsTooltip(List<Component> tooltip) {
         if (!this.pages.isEmpty()) {
            if (this.showTags && Util.getMillis() - this.lastShowTags > 60000L) {
               this.showTags = false;
            }

            if (!this.showTags) {
               if (KiwiClientConfig.tagsTooltipAppendKeybindHint) {
                  this.findIdLine(tooltip, i -> tooltip.set(i, tooltip.get(i).copy().append(" (alt)")));
               }
            } else {
               this.lastShowTags = Util.getMillis();
               List<Component> sub = Lists.newArrayList();
               this.pageNow = Math.floorMod(this.pageNow, this.pages.size());
               if (this.needUpdatePreferredType) {
                  this.needUpdatePreferredType = false;
                  this.preferredType = this.pageTypes.get(this.pageNow);
               }

               boolean showTranslatedTags = KiwiClientConfig.showTranslatedTagsByDefault ^ Screen.hasControlDown();

               for (String tag : showTranslatedTags ? this.translatedPages.get(this.pageNow) : this.pages.get(this.pageNow)) {
                  sub.add(Component.literal(tag).withStyle(ChatFormatting.DARK_GRAY));
               }

               int index = this.findIdLine(tooltip, i -> {
                  String type = this.pageTypes.get(this.pageNow);
                  tooltip.set(i, tooltip.get(i).copy().append(" (%s/%s...%s)".formatted(this.pageNow + 1, this.pages.size(), type)));
               });
               index = index == -1 ? tooltip.size() : index + 1;
               tooltip.addAll(index, sub);
            }
         }
      }

      private int findIdLine(List<Component> tooltip, IntConsumer consumer) {
         String id = BuiltInRegistries.ITEM.getKey(this.itemStack.getItem()).toString();

         for (int i = 0; i < tooltip.size(); i++) {
            Component component = tooltip.get(i);
            if (component.getString().equals(id)) {
               consumer.accept(i);
               return i;
            }
         }

         return -1;
      }
   }
}
