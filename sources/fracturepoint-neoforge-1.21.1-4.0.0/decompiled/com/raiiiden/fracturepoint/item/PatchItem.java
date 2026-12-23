package com.raiiiden.fracturepoint.item;

import com.raiiiden.fracturepoint.client.gui.PatchEditorScreen;
import com.raiiiden.fracturepoint.client.render.GearClientExtensions;
import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.pack.PatchDefinition;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class PatchItem extends Item {
   public static final int SIZE = 16;
   public static final int TRANSPARENT = 0;
   private static final String PIXELS = "PatchPixels";
   private static final String AUTHOR = "PatchAuthor";
   private static final String AUTHOR_ID = "PatchAuthorId";
   private final PatchDefinition definition;

   public PatchItem(PatchDefinition definition) {
      super(new Properties().stacksTo(definition.custom() ? 1 : definition.info().stackSize()));
      this.definition = definition;
   }

   public PatchDefinition definition() {
      return this.definition;
   }

   public static int paletteColor(int index) {
      return index > 0 && index <= DyeColor.values().length ? 0xFF000000 | DyeColor.values()[index - 1].getTextColor() : 0;
   }

   public static byte[] pixels(ItemStack stack) {
      CompoundTag tag = StackData.tag(stack);
      byte[] stored = tag == null ? null : tag.getByteArray("PatchPixels");
      return stored != null && stored.length == 256 ? stored : new byte[256];
   }

   public static void setPixels(ItemStack stack, byte[] pixels) {
      if (pixels.length == 256) {
         StackData.edit(stack, tag -> tag.putByteArray("PatchPixels", (byte[])pixels.clone()));
      }
   }

   public static void setAuthor(ItemStack stack, String name, UUID id) {
      StackData.edit(stack, tag -> {
         tag.putString("PatchAuthor", name);
         tag.putUUID("PatchAuthorId", id);
      });
   }

   public static String author(ItemStack stack) {
      CompoundTag tag = StackData.tag(stack);
      return tag != null && tag.contains("PatchAuthor") ? tag.getString("PatchAuthor") : null;
   }

   public static boolean isPainted(ItemStack stack) {
      CompoundTag tag = StackData.tag(stack);
      return tag != null && tag.contains("PatchPixels");
   }

   public Component getName(ItemStack stack) {
      return this.definition.info().name();
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!this.definition.custom()) {
         return InteractionResultHolder.pass(stack);
      }

      if (!FPConfig.customPatches()) {
         if (level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.fracturepoint.patch.disabled"), true);
         }

         return InteractionResultHolder.fail(stack);
      } else {
         if (level.isClientSide) {
            PatchEditorScreen.open(hand, pixels(stack));
         }

         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      this.definition.info().appendLore(tooltip);
      if (this.definition.custom()) {
         tooltip.add(Component.translatable("tooltip.fracturepoint.patch.paint").withStyle(ChatFormatting.GRAY));
         String author = author(stack);
         if (author != null) {
            tooltip.add(Component.translatable("tooltip.fracturepoint.patch.author", new Object[]{author}).withStyle(ChatFormatting.GRAY));
         }
      }

      if (this.definition.infrared()) {
         tooltip.add(Component.translatable("tooltip.fracturepoint.patch.infrared").withStyle(ChatFormatting.DARK_GREEN));
      }

      tooltip.add(Component.translatable("tooltip.fracturepoint.patch.attach").withStyle(ChatFormatting.DARK_GRAY));
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(GearClientExtensions.patch());
   }
}
