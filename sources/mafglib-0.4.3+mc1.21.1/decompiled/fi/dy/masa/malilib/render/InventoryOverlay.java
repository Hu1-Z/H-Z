package fi.dy.masa.malilib.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.mixin.item.IMixinContainerComponent;
import fi.dy.masa.malilib.util.IEntityOwnedInventory;
import fi.dy.masa.malilib.util.MathUtils;
import fi.dy.masa.malilib.util.WorldUtils;
import fi.dy.masa.malilib.util.game.wrap.GameWrap;
import fi.dy.masa.malilib.util.nbt.NbtBlockUtils;
import fi.dy.masa.malilib.util.nbt.NbtEntityUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.MinecartHopper;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

public class InventoryOverlay {
   public static final ResourceLocation TEXTURE_BREWING_STAND = ResourceLocation.withDefaultNamespace("textures/gui/container/brewing_stand.png");
   public static final ResourceLocation TEXTURE_CRAFTER = ResourceLocation.withDefaultNamespace("textures/gui/container/crafter.png");
   public static final ResourceLocation TEXTURE_DISPENSER = ResourceLocation.withDefaultNamespace("textures/gui/container/dispenser.png");
   public static final ResourceLocation TEXTURE_DOUBLE_CHEST = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
   public static final ResourceLocation TEXTURE_FURNACE = ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png");
   public static final ResourceLocation TEXTURE_HOPPER = ResourceLocation.withDefaultNamespace("textures/gui/container/hopper.png");
   public static final ResourceLocation TEXTURE_PLAYER_INV = ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");
   public static final ResourceLocation TEXTURE_SINGLE_CHEST = ResourceLocation.withDefaultNamespace("textures/gui/container/shulker_box.png");
   public static final ResourceLocation TEXTURE_EMPTY_SHIELD = ResourceLocation.withDefaultNamespace("item/empty_armor_slot_shield");
   public static final ResourceLocation TEXTURE_LOCKED_SLOT = ResourceLocation.withDefaultNamespace("container/crafter/disabled_slot");
   public static final ResourceLocation TEXTURE_EMPTY_HORSE_ARMOR = ResourceLocation.withDefaultNamespace("container/horse/armor_slot");
   public static final ResourceLocation TEXTURE_EMPTY_LLAMA_ARMOR = ResourceLocation.withDefaultNamespace("container/horse/llama_armor_slot");
   public static final ResourceLocation TEXTURE_EMPTY_SADDLE = ResourceLocation.withDefaultNamespace("container/horse/saddle_slot");
   public static final ResourceLocation TEXTURE_EMPTY_BREWER_FUEL = ResourceLocation.withDefaultNamespace("container/slot/brewing_fuel");
   public static final ResourceLocation TEXTURE_EMPTY_POTION = ResourceLocation.withDefaultNamespace("container/slot/potion");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_AMETHYST = ResourceLocation.withDefaultNamespace("item/empty_slot_amethyst_shard");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_AXE = ResourceLocation.withDefaultNamespace("item/empty_slot_axe");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_DIAMOND = ResourceLocation.withDefaultNamespace("item/empty_slot_diamond");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_EMERALD = ResourceLocation.withDefaultNamespace("item/empty_slot_emerald");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_HOE = ResourceLocation.withDefaultNamespace("item/empty_slot_hoe");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_INGOT = ResourceLocation.withDefaultNamespace("item/empty_slot_ingot");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_LAPIS = ResourceLocation.withDefaultNamespace("item/empty_slot_lapis_lazuli");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_PICKAXE = ResourceLocation.withDefaultNamespace("item/empty_slot_pickaxe");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_QUARTZ = ResourceLocation.withDefaultNamespace("item/empty_slot_quartz");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_REDSTONE = ResourceLocation.withDefaultNamespace("item/empty_slot_redstone_dust");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_SHOVEL = ResourceLocation.withDefaultNamespace("item/empty_slot_shovel");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_ARMOR_TRIM = ResourceLocation.withDefaultNamespace("item/empty_slot_smithing_template_armor_trim");
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_UPGRADE = ResourceLocation.withDefaultNamespace(
      "item/empty_slot_smithing_template_netherite_upgrade"
   );
   public static final ResourceLocation TEXTURE_EMPTY_SLOT_SWORD = ResourceLocation.withDefaultNamespace("item/empty_slot_sword");
   private static final EquipmentSlot[] VALID_EQUIPMENT_SLOTS = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   public static final InventoryOverlay.InventoryProperties INV_PROPS_TEMP = new InventoryOverlay.InventoryProperties();
   private static final ResourceLocation[] EMPTY_SLOT_TEXTURES = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("item/empty_armor_slot_boots"),
      ResourceLocation.withDefaultNamespace("item/empty_armor_slot_leggings"),
      ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate"),
      ResourceLocation.withDefaultNamespace("item/empty_armor_slot_helmet")
   };
   private static ItemStack hoveredStack = null;

   public static void renderInventoryBackground(InventoryOverlay.InventoryRenderType type, int x, int y, int slotsPerRow, int totalSlots, Minecraft mc) {
      RenderUtils.setupBlend();
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.applyModelViewMatrix();
      if (type == InventoryOverlay.InventoryRenderType.FURNACE) {
         RenderUtils.bindTexture(TEXTURE_FURNACE);
         RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 4, 64, buffer);
         RenderUtils.drawTexturedRectBatched(x + 4, y, 84, 0, 92, 4, buffer);
         RenderUtils.drawTexturedRectBatched(x, y + 64, 0, 162, 92, 4, buffer);
         RenderUtils.drawTexturedRectBatched(x + 92, y + 4, 172, 102, 4, 64, buffer);
         RenderUtils.drawTexturedRectBatched(x + 4, y + 4, 52, 13, 88, 60, buffer);
      } else if (type == InventoryOverlay.InventoryRenderType.BREWING_STAND) {
         RenderUtils.bindTexture(TEXTURE_BREWING_STAND);
         RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 4, 68, buffer);
         RenderUtils.drawTexturedRectBatched(x + 4, y, 63, 0, 113, 4, buffer);
         RenderUtils.drawTexturedRectBatched(x, y + 68, 0, 162, 113, 4, buffer);
         RenderUtils.drawTexturedRectBatched(x + 113, y + 4, 172, 98, 4, 68, buffer);
         RenderUtils.drawTexturedRectBatched(x + 4, y + 4, 13, 13, 109, 64, buffer);
      } else if (type == InventoryOverlay.InventoryRenderType.CRAFTER) {
         RenderUtils.bindTexture(TEXTURE_DISPENSER);
         RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 7, 61, buffer);
         RenderUtils.drawTexturedRectBatched(x + 7, y, 115, 0, 61, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x, y + 61, 0, 159, 61, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x + 61, y + 7, 169, 105, 7, 61, buffer);
         RenderUtils.drawTexturedRectBatched(x + 7, y + 7, 61, 16, 54, 54, buffer);
      } else if (type == InventoryOverlay.InventoryRenderType.DISPENSER) {
         RenderUtils.bindTexture(TEXTURE_DISPENSER);
         RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 7, 61, buffer);
         RenderUtils.drawTexturedRectBatched(x + 7, y, 115, 0, 61, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x, y + 61, 0, 159, 61, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x + 61, y + 7, 169, 105, 7, 61, buffer);
         RenderUtils.drawTexturedRectBatched(x + 7, y + 7, 61, 16, 54, 54, buffer);
      } else if (type == InventoryOverlay.InventoryRenderType.HOPPER) {
         RenderUtils.bindTexture(TEXTURE_HOPPER);
         RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 7, 25, buffer);
         RenderUtils.drawTexturedRectBatched(x + 7, y, 79, 0, 97, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x, y + 25, 0, 126, 97, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x + 97, y + 7, 169, 108, 7, 25, buffer);
         RenderUtils.drawTexturedRectBatched(x + 7, y + 7, 43, 19, 90, 18, buffer);
      } else if (type == InventoryOverlay.InventoryRenderType.VILLAGER) {
         RenderUtils.bindTexture(TEXTURE_DOUBLE_CHEST);
         RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 7, 79, buffer);
         RenderUtils.drawTexturedRectBatched(x + 7, y, 133, 0, 43, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x, y + 79, 0, 215, 43, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x + 43, y + 7, 169, 143, 7, 79, buffer);
         RenderUtils.drawTexturedRectBatched(x + 7, y + 7, 7, 17, 36, 72, buffer);
      } else if (type == InventoryOverlay.InventoryRenderType.FIXED_27) {
         renderInventoryBackground27(x, y, buffer, mc);
      } else if (type == InventoryOverlay.InventoryRenderType.FIXED_54) {
         renderInventoryBackground54(x, y, buffer, mc);
      } else {
         RenderUtils.bindTexture(TEXTURE_DOUBLE_CHEST);
         int rows = (int)Math.ceil((double)totalSlots / slotsPerRow);
         int bgw = Math.min(totalSlots, slotsPerRow) * 18 + 7;
         int bgh = rows * 18 + 7;
         RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 7, bgh, buffer);
         RenderUtils.drawTexturedRectBatched(x + 7, y, 176 - bgw, 0, bgw, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x, y + bgh, 0, 215, bgw, 7, buffer);
         RenderUtils.drawTexturedRectBatched(x + bgw, y + 7, 169, 222 - bgh, 7, bgh, buffer);

         for (int row = 0; row < rows; row++) {
            int rowLen = Mth.clamp(totalSlots - row * slotsPerRow, 1, slotsPerRow);
            RenderUtils.drawTexturedRectBatched(x + 7, y + row * 18 + 7, 7, 17, rowLen * 18, 18, buffer);
            if (rows > 1 && rowLen < slotsPerRow) {
               RenderUtils.drawTexturedRectBatched(x + rowLen * 18 + 7, y + row * 18 + 7, 7, 3, (slotsPerRow - rowLen) * 18, 9, buffer);
               RenderUtils.drawTexturedRectBatched(x + rowLen * 18 + 7, y + row * 18 + 16, 7, 3, (slotsPerRow - rowLen) * 18, 9, buffer);
            }
         }
      }

      RenderSystem.enableDepthTest();
      RenderSystem.enableBlend();

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var14) {
      }
   }

   public static void renderInventoryBackground27(int x, int y, BufferBuilder buffer, Minecraft mc) {
      RenderUtils.bindTexture(TEXTURE_SINGLE_CHEST);
      RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 7, 61, buffer);
      RenderUtils.drawTexturedRectBatched(x + 7, y, 7, 0, 169, 7, buffer);
      RenderUtils.drawTexturedRectBatched(x, y + 61, 0, 159, 169, 7, buffer);
      RenderUtils.drawTexturedRectBatched(x + 169, y + 7, 169, 105, 7, 61, buffer);
      RenderUtils.drawTexturedRectBatched(x + 7, y + 7, 7, 17, 162, 54, buffer);
   }

   public static void renderInventoryBackground54(int x, int y, BufferBuilder buffer, Minecraft mc) {
      RenderUtils.bindTexture(TEXTURE_DOUBLE_CHEST);
      RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 7, 115, buffer);
      RenderUtils.drawTexturedRectBatched(x + 7, y, 7, 0, 169, 7, buffer);
      RenderUtils.drawTexturedRectBatched(x, y + 115, 0, 215, 169, 7, buffer);
      RenderUtils.drawTexturedRectBatched(x + 169, y + 7, 169, 107, 7, 115, buffer);
      RenderUtils.drawTexturedRectBatched(x + 7, y + 7, 7, 17, 162, 108, buffer);
   }

   public static void renderInventoryBackgroundSlots(InventoryOverlay.InventoryRenderType type, Container inv, int x, int y, GuiGraphics drawContext) {
      if (type == InventoryOverlay.InventoryRenderType.HORSE) {
         renderHorseArmorBackgroundSlots(inv, x, y, drawContext);
      } else if (type == InventoryOverlay.InventoryRenderType.LLAMA) {
         renderLlamaArmorBackgroundSlots(inv, x, y, drawContext);
      } else if (type == InventoryOverlay.InventoryRenderType.WOLF) {
         renderWolfArmorBackgroundSlots(inv, x, y, drawContext);
      }
   }

   private static void renderBrewerBackgroundSlots(Container inv, int x, int y, GuiGraphics drawContext) {
      renderBrewerBackgroundSlots(inv, x, y, 0.9F, drawContext, 0.0, 0.0);
   }

   private static void renderBrewerBackgroundSlots(Container inv, int x, int y, float scale, GuiGraphics drawContext, double mouseX, double mouseY) {
      if (inv.getItem(0).isEmpty()) {
         renderBackgroundSlotAt(x + 47, y + 42, scale, TEXTURE_EMPTY_POTION, drawContext, mouseX, mouseY);
      }

      if (inv.getItem(1).isEmpty()) {
         renderBackgroundSlotAt(x + 70, y + 49, scale, TEXTURE_EMPTY_POTION, drawContext, mouseX, mouseY);
      }

      if (inv.getItem(2).isEmpty()) {
         renderBackgroundSlotAt(x + 93, y + 42, scale, TEXTURE_EMPTY_POTION, drawContext, mouseX, mouseY);
      }

      if (inv.getItem(4).isEmpty()) {
         renderBackgroundSlotAt(x + 8, y + 8, scale, TEXTURE_EMPTY_BREWER_FUEL, drawContext, mouseX, mouseY);
      }
   }

   public static void renderHorseArmorBackgroundSlots(Container inv, int x, int y, GuiGraphics drawContext) {
      renderHorseArmorBackgroundSlots(inv, x, y, 0.9F, drawContext, 0.0, 0.0);
   }

   public static void renderHorseArmorBackgroundSlots(Container inv, int x, int y, float scale, GuiGraphics drawContext, double mouseX, double mouseY) {
      if (inv.getItem(0).isEmpty()) {
         renderBackgroundSlotAt(x, y, scale, TEXTURE_EMPTY_HORSE_ARMOR, drawContext, mouseX, mouseY);
      }

      if (inv.getItem(1).isEmpty()) {
         renderBackgroundSlotAt(x, y + 18, scale, TEXTURE_EMPTY_SADDLE, drawContext, mouseX, mouseY);
      }
   }

   public static void renderLlamaArmorBackgroundSlots(Container inv, int x, int y, GuiGraphics drawContext) {
      renderLlamaArmorBackgroundSlots(inv, x, y, 0.9F, drawContext, 0.0, 0.0);
   }

   public static void renderLlamaArmorBackgroundSlots(Container inv, int x, int y, float scale, GuiGraphics drawContext, double mouseX, double mouseY) {
      if (inv.getItem(0).isEmpty()) {
         renderBackgroundSlotAt(x, y, scale, TEXTURE_EMPTY_LLAMA_ARMOR, drawContext, mouseX, mouseY);
      }
   }

   public static void renderWolfArmorBackgroundSlots(Container inv, int x, int y, GuiGraphics drawContext) {
      renderWolfArmorBackgroundSlots(inv, x, y, 0.9F, drawContext, 0.0, 0.0);
   }

   public static void renderWolfArmorBackgroundSlots(Container inv, int x, int y, float scale, GuiGraphics drawContext, double mouseX, double mouseY) {
      if (inv.getItem(0).isEmpty()) {
         renderBackgroundSlotAt(x, y, scale, TEXTURE_EMPTY_HORSE_ARMOR, drawContext, mouseX, mouseY);
      }
   }

   public static void renderEquipmentOverlayBackground(int x, int y, LivingEntity entity, GuiGraphics drawContext) {
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.applyModelViewMatrix();
      RenderUtils.bindTexture(TEXTURE_DISPENSER);
      RenderUtils.drawTexturedRectBatched(x, y, 0, 0, 50, 83, buffer);
      RenderUtils.drawTexturedRectBatched(x + 50, y, 173, 0, 3, 83, buffer);
      RenderUtils.drawTexturedRectBatched(x, y + 83, 0, 163, 50, 3, buffer);
      RenderUtils.drawTexturedRectBatched(x + 50, y + 83, 173, 163, 3, 3, buffer);
      int i = 0;
      int xOff = 7;

      for (int yOff = 7; i < 4; yOff += 18) {
         RenderUtils.drawTexturedRectBatched(x + xOff, y + yOff, 61, 16, 18, 18, buffer);
         i++;
      }

      RenderUtils.drawTexturedRectBatched(x + 28, y + 36 + 7, 61, 16, 18, 18, buffer);
      RenderUtils.drawTexturedRectBatched(x + 28, y + 54 + 7, 61, 16, 18, 18, buffer);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var12) {
      }

      RenderUtils.bindTexture(InventoryMenu.BLOCK_ATLAS);
      if (entity.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
         RenderUtils.renderSprite(x + 28 + 1, y + 36 + 7 + 1, 16, 16, InventoryMenu.BLOCK_ATLAS, TEXTURE_EMPTY_SLOT_SWORD, drawContext);
      }

      if (entity.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty()) {
         RenderUtils.renderSprite(x + 28 + 1, y + 54 + 7 + 1, 16, 16, InventoryMenu.BLOCK_ATLAS, TEXTURE_EMPTY_SHIELD, drawContext);
      }

      i = 0;
      xOff = 7;

      for (int yOff = 7; i < 4; yOff += 18) {
         EquipmentSlot eqSlot = VALID_EQUIPMENT_SLOTS[i];
         if (entity.getItemBySlot(eqSlot).isEmpty()) {
            ResourceLocation texture = EMPTY_SLOT_TEXTURES[eqSlot.getIndex()];
            RenderUtils.renderSprite(x + xOff + 1, y + yOff + 1, 16, 16, InventoryMenu.BLOCK_ATLAS, texture, drawContext);
         }

         i++;
      }
   }

   public static InventoryOverlay.InventoryRenderType getInventoryType(Container inv) {
      if (inv instanceof ShulkerBoxBlockEntity) {
         return InventoryOverlay.InventoryRenderType.FIXED_27;
      }

      if (inv instanceof CompoundContainer) {
         return InventoryOverlay.InventoryRenderType.FIXED_54;
      }

      if (inv instanceof ChestBoat) {
         return InventoryOverlay.InventoryRenderType.FIXED_27;
      }

      if (inv instanceof MinecartChest) {
         return InventoryOverlay.InventoryRenderType.FIXED_27;
      }

      if (inv instanceof AbstractFurnaceBlockEntity) {
         return InventoryOverlay.InventoryRenderType.FURNACE;
      }

      if (inv instanceof BrewingStandBlockEntity) {
         return InventoryOverlay.InventoryRenderType.BREWING_STAND;
      }

      if (inv instanceof CrafterBlockEntity) {
         return InventoryOverlay.InventoryRenderType.CRAFTER;
      }

      if (inv instanceof DispenserBlockEntity) {
         return InventoryOverlay.InventoryRenderType.DISPENSER;
      }

      if (inv instanceof HopperBlockEntity) {
         return InventoryOverlay.InventoryRenderType.HOPPER;
      }

      if (inv instanceof MinecartHopper) {
         return InventoryOverlay.InventoryRenderType.HOPPER;
      }

      if (inv instanceof Inventory) {
         return InventoryOverlay.InventoryRenderType.PLAYER;
      }

      if (inv instanceof IEntityOwnedInventory inventory) {
         if (inventory.malilib$getEntityOwner() instanceof Llama) {
            return InventoryOverlay.InventoryRenderType.LLAMA;
         }

         if (inventory.malilib$getEntityOwner() instanceof Wolf) {
            return InventoryOverlay.InventoryRenderType.WOLF;
         }

         if (inventory.malilib$getEntityOwner() instanceof AbstractHorse) {
            return InventoryOverlay.InventoryRenderType.HORSE;
         }

         if (inventory.malilib$getEntityOwner() instanceof Piglin) {
            return InventoryOverlay.InventoryRenderType.VILLAGER;
         }
      }

      return InventoryOverlay.InventoryRenderType.GENERIC;
   }

   public static InventoryOverlay.InventoryRenderType getInventoryType(ItemStack stack) {
      Item item = stack.getItem();
      ItemContainerContents container = (ItemContainerContents)stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
      if (item instanceof BlockItem) {
         Block block = ((BlockItem)item).getBlock();
         if (!(block instanceof ShulkerBoxBlock) && !(block instanceof ChestBlock) && !(block instanceof BarrelBlock)) {
            if (block instanceof AbstractFurnaceBlock) {
               return InventoryOverlay.InventoryRenderType.FURNACE;
            }

            if (block instanceof DispenserBlock) {
               return InventoryOverlay.InventoryRenderType.DISPENSER;
            }

            if (block instanceof HopperBlock) {
               return InventoryOverlay.InventoryRenderType.HOPPER;
            }

            if (block instanceof BrewingStandBlock) {
               return InventoryOverlay.InventoryRenderType.BREWING_STAND;
            }

            if (block instanceof CrafterBlock) {
               return InventoryOverlay.InventoryRenderType.CRAFTER;
            }

            if (block instanceof DecoratedPotBlock || block instanceof JukeboxBlock || block instanceof LecternBlock) {
               return InventoryOverlay.InventoryRenderType.SINGLE_ITEM;
            }

            if (block instanceof ChiseledBookShelfBlock) {
               return InventoryOverlay.InventoryRenderType.BOOKSHELF;
            }

            if (block instanceof EnderChestBlock) {
               return InventoryOverlay.InventoryRenderType.ENDER_CHEST;
            }
         } else {
            int size = ((IMixinContainerComponent)container).malilib_getStacks().size();
            if (size >= 0 && size <= 27) {
               return InventoryOverlay.InventoryRenderType.FIXED_27;
            }

            if (size > 27 && size <= 54) {
               return InventoryOverlay.InventoryRenderType.FIXED_54;
            }

            if (size > 54 && size < 256) {
               return InventoryOverlay.InventoryRenderType.GENERIC;
            }
         }
      } else if (item instanceof BundleItem) {
         return InventoryOverlay.InventoryRenderType.BUNDLE;
      }

      return InventoryOverlay.InventoryRenderType.GENERIC;
   }

   public static InventoryOverlay.InventoryRenderType getInventoryType(@Nonnull CompoundTag nbt) {
      BlockEntityType<?> blockType = NbtBlockUtils.getBlockEntityTypeFromNbt(nbt);
      if (blockType != null) {
         if (blockType.equals(BlockEntityType.SHULKER_BOX)
            || blockType.equals(BlockEntityType.BARREL)
            || blockType.equals(BlockEntityType.CHEST)
            || blockType.equals(BlockEntityType.TRAPPED_CHEST)) {
            if (nbt.contains("Items")) {
               ListTag list = nbt.getList("Items", 10);
               if (list.size() > 27) {
                  return InventoryOverlay.InventoryRenderType.FIXED_54;
               }
            }

            return InventoryOverlay.InventoryRenderType.FIXED_27;
         }

         if (blockType.equals(BlockEntityType.FURNACE) || blockType.equals(BlockEntityType.BLAST_FURNACE) || blockType.equals(BlockEntityType.SMOKER)) {
            return InventoryOverlay.InventoryRenderType.FURNACE;
         }

         if (blockType.equals(BlockEntityType.DISPENSER) || blockType.equals(BlockEntityType.DROPPER)) {
            return InventoryOverlay.InventoryRenderType.DISPENSER;
         }

         if (blockType.equals(BlockEntityType.HOPPER)) {
            return InventoryOverlay.InventoryRenderType.HOPPER;
         }

         if (blockType.equals(BlockEntityType.BREWING_STAND)) {
            return InventoryOverlay.InventoryRenderType.BREWING_STAND;
         }

         if (blockType.equals(BlockEntityType.CRAFTER)) {
            return InventoryOverlay.InventoryRenderType.CRAFTER;
         }

         if (blockType.equals(BlockEntityType.DECORATED_POT) || blockType.equals(BlockEntityType.JUKEBOX) || blockType.equals(BlockEntityType.LECTERN)) {
            return InventoryOverlay.InventoryRenderType.SINGLE_ITEM;
         }

         if (blockType.equals(BlockEntityType.CHISELED_BOOKSHELF)) {
            return InventoryOverlay.InventoryRenderType.BOOKSHELF;
         }

         if (blockType.equals(BlockEntityType.ENDER_CHEST)) {
            return InventoryOverlay.InventoryRenderType.ENDER_CHEST;
         }
      }

      EntityType<?> entityType = NbtEntityUtils.getEntityTypeFromNbt(nbt);
      if (entityType != null) {
         if (entityType.equals(EntityType.CHEST_MINECART) || entityType.equals(EntityType.CHEST_BOAT)) {
            return InventoryOverlay.InventoryRenderType.FIXED_27;
         }

         if (entityType.equals(EntityType.HOPPER_MINECART)) {
            return InventoryOverlay.InventoryRenderType.HOPPER;
         }

         if (entityType.equals(EntityType.HORSE)
            || entityType.equals(EntityType.DONKEY)
            || entityType.equals(EntityType.MULE)
            || entityType.equals(EntityType.CAMEL)
            || entityType.equals(EntityType.SKELETON_HORSE)
            || entityType.equals(EntityType.ZOMBIE_HORSE)) {
            return InventoryOverlay.InventoryRenderType.HORSE;
         }

         if (entityType.equals(EntityType.LLAMA) || entityType.equals(EntityType.TRADER_LLAMA)) {
            return InventoryOverlay.InventoryRenderType.LLAMA;
         }

         if (entityType.equals(EntityType.WOLF)) {
            return InventoryOverlay.InventoryRenderType.WOLF;
         }

         if (entityType.equals(EntityType.VILLAGER)
            || entityType.equals(EntityType.ALLAY)
            || entityType.equals(EntityType.PILLAGER)
            || entityType.equals(EntityType.PIGLIN)
            || entityType.equals(EntityType.WANDERING_TRADER)
            || entityType.equals(EntityType.ZOMBIE_VILLAGER)) {
            return InventoryOverlay.InventoryRenderType.VILLAGER;
         }

         if (entityType.equals(EntityType.PLAYER)) {
            return InventoryOverlay.InventoryRenderType.PLAYER;
         }

         if (entityType.equals(EntityType.ARMOR_STAND)) {
            return InventoryOverlay.InventoryRenderType.ARMOR_STAND;
         }

         if (nbt.contains("attributes") || nbt.contains("active_effects") || nbt.contains("ArmorItems")) {
            return InventoryOverlay.InventoryRenderType.LIVING_ENTITY;
         }
      }

      return InventoryOverlay.InventoryRenderType.GENERIC;
   }

   public static InventoryOverlay.InventoryRenderType getBestInventoryType(@Nonnull Container inv, @Nonnull CompoundTag nbt) {
      InventoryOverlay.InventoryRenderType i = getInventoryType(inv);
      InventoryOverlay.InventoryRenderType n = getInventoryType(nbt);
      return i != n && i == InventoryOverlay.InventoryRenderType.GENERIC ? n : i;
   }

   public static InventoryOverlay.InventoryRenderType getBestInventoryType(@Nonnull Container inv, @Nonnull CompoundTag nbt, InventoryOverlay.Context ctx) {
      InventoryOverlay.InventoryRenderType i = getInventoryType(inv);
      InventoryOverlay.InventoryRenderType n = getInventoryType(nbt);
      if (i != n && i == InventoryOverlay.InventoryRenderType.GENERIC) {
         return n != ctx.type() && ctx.type() != InventoryOverlay.InventoryRenderType.GENERIC ? ctx.type() : n;
      } else {
         return i;
      }
   }

   public static InventoryOverlay.InventoryProperties getInventoryPropsTemp(InventoryOverlay.InventoryRenderType type, int totalSlots) {
      return getInventoryPropsTemp(type, totalSlots, 9);
   }

   public static InventoryOverlay.InventoryProperties getInventoryPropsTemp(InventoryOverlay.InventoryRenderType type, int totalSlots, int slotsPerARow) {
      INV_PROPS_TEMP.totalSlots = totalSlots;
      if (type == InventoryOverlay.InventoryRenderType.FURNACE) {
         INV_PROPS_TEMP.slotsPerRow = 1;
         INV_PROPS_TEMP.slotOffsetX = 0;
         INV_PROPS_TEMP.slotOffsetY = 0;
         INV_PROPS_TEMP.width = 96;
         INV_PROPS_TEMP.height = 68;
      } else if (type == InventoryOverlay.InventoryRenderType.BREWING_STAND) {
         INV_PROPS_TEMP.slotsPerRow = 9;
         INV_PROPS_TEMP.slotOffsetX = 0;
         INV_PROPS_TEMP.slotOffsetY = 0;
         INV_PROPS_TEMP.width = 109;
         INV_PROPS_TEMP.height = 72;
      } else if (type == InventoryOverlay.InventoryRenderType.CRAFTER || type == InventoryOverlay.InventoryRenderType.DISPENSER) {
         INV_PROPS_TEMP.slotsPerRow = 3;
         INV_PROPS_TEMP.slotOffsetX = 8;
         INV_PROPS_TEMP.slotOffsetY = 8;
         INV_PROPS_TEMP.width = 68;
         INV_PROPS_TEMP.height = 68;
      } else if (type == InventoryOverlay.InventoryRenderType.HORSE
         || type == InventoryOverlay.InventoryRenderType.LLAMA
         || type == InventoryOverlay.InventoryRenderType.WOLF) {
         INV_PROPS_TEMP.slotsPerRow = Math.max(1, totalSlots / 3);
         INV_PROPS_TEMP.slotOffsetX = 8;
         INV_PROPS_TEMP.slotOffsetY = 8;
         INV_PROPS_TEMP.width = totalSlots * 18 / 3 + 14;
         INV_PROPS_TEMP.height = 68;
      } else if (type == InventoryOverlay.InventoryRenderType.HOPPER) {
         INV_PROPS_TEMP.slotsPerRow = 5;
         INV_PROPS_TEMP.slotOffsetX = 8;
         INV_PROPS_TEMP.slotOffsetY = 8;
         INV_PROPS_TEMP.width = 105;
         INV_PROPS_TEMP.height = 32;
      } else if (type == InventoryOverlay.InventoryRenderType.VILLAGER) {
         INV_PROPS_TEMP.slotsPerRow = 2;
         INV_PROPS_TEMP.slotOffsetX = 8;
         INV_PROPS_TEMP.slotOffsetY = 8;
         INV_PROPS_TEMP.width = 50;
         INV_PROPS_TEMP.height = 86;
      } else if (type == InventoryOverlay.InventoryRenderType.SINGLE_ITEM) {
         INV_PROPS_TEMP.slotsPerRow = 1;
         INV_PROPS_TEMP.slotOffsetX = 8;
         INV_PROPS_TEMP.slotOffsetY = 8;
         INV_PROPS_TEMP.width = 32;
         INV_PROPS_TEMP.height = 32;
      } else if (type == InventoryOverlay.InventoryRenderType.BOOKSHELF) {
         INV_PROPS_TEMP.slotsPerRow = 3;
         INV_PROPS_TEMP.slotOffsetX = 8;
         INV_PROPS_TEMP.slotOffsetY = 8;
         INV_PROPS_TEMP.width = 68;
         INV_PROPS_TEMP.height = 50;
         INV_PROPS_TEMP.totalSlots = 6;
      } else if (type == InventoryOverlay.InventoryRenderType.BUNDLE) {
         INV_PROPS_TEMP.slotsPerRow = slotsPerARow != 9 ? MathUtils.clamp(slotsPerARow, 6, 9) : 9;
         INV_PROPS_TEMP.slotOffsetX = 8;
         INV_PROPS_TEMP.slotOffsetY = 8;
         int rows = (int)Math.ceil((double)totalSlots / INV_PROPS_TEMP.slotsPerRow);
         INV_PROPS_TEMP.width = Math.min(INV_PROPS_TEMP.slotsPerRow, totalSlots) * 18 + 14;
         INV_PROPS_TEMP.height = rows * 18 + 14;
         INV_PROPS_TEMP.totalSlots = rows * INV_PROPS_TEMP.slotsPerRow;
      } else {
         if (type == InventoryOverlay.InventoryRenderType.FIXED_27
            || type == InventoryOverlay.InventoryRenderType.PLAYER
            || type == InventoryOverlay.InventoryRenderType.ENDER_CHEST) {
            totalSlots = 27;
         } else if (type == InventoryOverlay.InventoryRenderType.FIXED_54) {
            totalSlots = 54;
         }

         INV_PROPS_TEMP.slotsPerRow = 9;
         INV_PROPS_TEMP.slotOffsetX = 8;
         INV_PROPS_TEMP.slotOffsetY = 8;
         int rows = (int)Math.ceil((double)totalSlots / INV_PROPS_TEMP.slotsPerRow);
         INV_PROPS_TEMP.width = Math.min(INV_PROPS_TEMP.slotsPerRow, totalSlots) * 18 + 14;
         INV_PROPS_TEMP.height = rows * 18 + 14;
      }

      return INV_PROPS_TEMP;
   }

   public static void renderInventoryStacks(
      InventoryOverlay.InventoryRenderType type,
      Container inv,
      int startX,
      int startY,
      int slotsPerRow,
      int startSlot,
      int maxSlots,
      Minecraft mc,
      GuiGraphics drawContext
   ) {
      renderInventoryStacks(type, inv, startX, startY, slotsPerRow, startSlot, maxSlots, Set.of(), mc, drawContext, 0.0, 0.0);
   }

   public static void renderInventoryStacks(
      InventoryOverlay.InventoryRenderType type,
      Container inv,
      int startX,
      int startY,
      int slotsPerRow,
      int startSlot,
      int maxSlots,
      Set<Integer> disabledSlots,
      Minecraft mc,
      GuiGraphics drawContext
   ) {
      renderInventoryStacks(type, inv, startX, startY, slotsPerRow, startSlot, maxSlots, disabledSlots, mc, drawContext, 0.0, 0.0);
   }

   public static void renderInventoryStacks(
      InventoryOverlay.InventoryRenderType type,
      Container inv,
      int startX,
      int startY,
      int slotsPerRow,
      int startSlot,
      int maxSlots,
      Minecraft mc,
      GuiGraphics drawContext,
      double mouseX,
      double mouseY
   ) {
      renderInventoryStacks(type, inv, startX, startY, slotsPerRow, startSlot, maxSlots, Set.of(), mc, drawContext, mouseX, mouseY);
   }

   public static void renderInventoryStacks(
      InventoryOverlay.InventoryRenderType type,
      Container inv,
      int startX,
      int startY,
      int slotsPerRow,
      int startSlot,
      int maxSlots,
      Set<Integer> disabledSlots,
      Minecraft mc,
      GuiGraphics drawContext,
      double mouseX,
      double mouseY
   ) {
      if (inv == null) {
         inv = new SimpleContainer(maxSlots > 0 ? maxSlots : INV_PROPS_TEMP.totalSlots);
      }

      if (type == InventoryOverlay.InventoryRenderType.FURNACE) {
         renderStackAt(inv.getItem(0), startX + 8, startY + 8, 1.0F, mc, drawContext, mouseX, mouseY);
         renderStackAt(inv.getItem(1), startX + 8, startY + 44, 1.0F, mc, drawContext, mouseX, mouseY);
         renderStackAt(inv.getItem(2), startX + 68, startY + 26, 1.0F, mc, drawContext, mouseX, mouseY);
      } else if (type == InventoryOverlay.InventoryRenderType.BREWING_STAND) {
         renderStackAt(inv.getItem(0), startX + 47, startY + 42, 1.0F, mc, drawContext, mouseX, mouseY);
         renderStackAt(inv.getItem(1), startX + 70, startY + 49, 1.0F, mc, drawContext, mouseX, mouseY);
         renderStackAt(inv.getItem(2), startX + 93, startY + 42, 1.0F, mc, drawContext, mouseX, mouseY);
         renderStackAt(inv.getItem(3), startX + 70, startY + 8, 1.0F, mc, drawContext, mouseX, mouseY);
         renderStackAt(inv.getItem(4), startX + 8, startY + 8, 1.0F, mc, drawContext, mouseX, mouseY);
      } else {
         int slots = inv.getContainerSize();
         int x = startX;
         int y = startY;
         if (maxSlots < 0) {
            maxSlots = slots;
         }

         int slot = startSlot;

         for (int i = 0; slot < slots && i < maxSlots; y += 18) {
            for (int column = 0; column < slotsPerRow && slot < slots && i < maxSlots; i++) {
               ItemStack stack = inv.getItem(slot).copy();
               if (disabledSlots.contains(slot)) {
                  renderLockedSlotAt(x - 1, y - 1, 1.0F, drawContext, mouseX, mouseY);
               } else if (!stack.isEmpty()) {
                  renderStackAt(stack, x, y, 1.0F, mc, drawContext, mouseX, mouseY);
               }

               x += 18;
               column++;
               slot++;
            }

            x = startX;
         }
      }

      if (hoveredStack != null) {
         ItemStack stack = hoveredStack.copy();
         hoveredStack = null;
         renderStackToolTipStyled((int)mouseX, (int)mouseY, stack, mc, drawContext);
      }
   }

   public static void renderEquipmentStacks(LivingEntity entity, int x, int y, Minecraft mc, GuiGraphics drawContext) {
      renderEquipmentStacks(entity, x, y, mc, drawContext, 0.0, 0.0);
   }

   public static void renderEquipmentStacks(LivingEntity entity, int x, int y, Minecraft mc, GuiGraphics drawContext, double mouseX, double mouseY) {
      int i = 0;
      int xOff = 7;

      for (int yOff = 7; i < 4; yOff += 18) {
         EquipmentSlot eqSlot = VALID_EQUIPMENT_SLOTS[i];
         ItemStack stack = entity.getItemBySlot(eqSlot);
         if (!stack.isEmpty()) {
            renderStackAt(stack.copy(), x + xOff + 1, y + yOff + 1, 1.0F, mc, drawContext, mouseX, mouseY);
         }

         i++;
      }

      ItemStack stack = entity.getItemBySlot(EquipmentSlot.MAINHAND);
      if (!stack.isEmpty()) {
         renderStackAt(stack.copy(), x + 28, y + 36 + 7 + 1, 1.0F, mc, drawContext, mouseX, mouseY);
      }

      ItemStack var15 = entity.getItemBySlot(EquipmentSlot.OFFHAND);
      if (!var15.isEmpty()) {
         renderStackAt(var15.copy(), x + 28, y + 54 + 7 + 1, 1.0F, mc, drawContext, mouseX, mouseY);
      }

      if (hoveredStack != null) {
         ItemStack var16 = hoveredStack.copy();
         hoveredStack = null;
         renderStackToolTipStyled((int)mouseX, (int)mouseY, var16, mc, drawContext);
      }
   }

   public static void renderItemStacks(
      NonNullList<ItemStack> items, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, Minecraft mc, GuiGraphics drawContext
   ) {
      renderItemStacks(items, startX, startY, slotsPerRow, startSlot, maxSlots, Set.of(), mc, drawContext);
   }

   public static void renderItemStacks(
      NonNullList<ItemStack> items,
      int startX,
      int startY,
      int slotsPerRow,
      int startSlot,
      int maxSlots,
      Set<Integer> disabledSlots,
      Minecraft mc,
      GuiGraphics drawContext
   ) {
      int slots = items.size();
      int x = startX;
      int y = startY;
      if (maxSlots < 0) {
         maxSlots = slots;
      }

      int slot = startSlot;

      for (int i = 0; slot < slots && i < maxSlots; y += 18) {
         for (int column = 0; column < slotsPerRow && slot < slots && i < maxSlots; i++) {
            ItemStack stack = ((ItemStack)items.get(slot)).copy();
            if (disabledSlots.contains(slot)) {
               renderLockedSlotAt(x - 1, y - 1, 1.0F, drawContext, 0.0, 0.0);
            } else if (!stack.isEmpty()) {
               renderStackAt(stack, x, y, 1.0F, mc, drawContext);
            }

            x += 18;
            column++;
            slot++;
         }

         x = startX;
      }
   }

   public static void renderStackAt(ItemStack stack, float x, float y, float scale, Minecraft mc, GuiGraphics drawContext) {
      renderStackAt(stack, x, y, scale, mc, drawContext, 0.0, 0.0);
   }

   public static void renderStackAt(ItemStack stack, float x, float y, float scale, Minecraft mc, GuiGraphics drawContext, double mouseX, double mouseY) {
      PoseStack matrixStack = drawContext.pose();
      matrixStack.pushPose();
      matrixStack.translate(x, y, 0.0F);
      matrixStack.scale(scale, scale, 1.0F);
      RenderUtils.enableDiffuseLightingGui3D();
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      drawContext.renderItem(stack.copy(), 0, 0);
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      drawContext.renderItemDecorations(mc.font, stack.copyWithCount(stack.getCount()), 0, 0);
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      matrixStack.popPose();
      if (mouseX >= x && mouseX < x + 16.0F * scale && mouseY >= y && mouseY < y + 16.0F * scale) {
         hoveredStack = stack.copy();
      }
   }

   public static void renderLockedSlotAt(float x, float y, float scale, GuiGraphics drawContext, double mouseX, double mouseY) {
      PoseStack matrixStack = drawContext.pose();
      matrixStack.pushPose();
      matrixStack.translate(x, y, 0.0F);
      matrixStack.scale(scale, scale, 1.0F);
      RenderUtils.enableDiffuseLightingGui3D();
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      drawContext.blitSprite(TEXTURE_LOCKED_SLOT, 0, 0, 18, 18, 18);
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      matrixStack.popPose();
      if (mouseX >= x && mouseX < x + 16.0F * scale && mouseY >= y && mouseY < y + 16.0F * scale) {
         hoveredStack = null;
      }
   }

   public static void renderBackgroundSlotAt(float x, float y, ResourceLocation texture, GuiGraphics drawContext) {
      renderBackgroundSlotAt(x, y, 0.9F, texture, drawContext, 0.0, 0.0);
   }

   public static void renderBackgroundSlotAt(float x, float y, float scale, ResourceLocation texture, GuiGraphics drawContext, double mouseX, double mouseY) {
      PoseStack matrixStack = drawContext.pose();
      matrixStack.pushPose();
      matrixStack.translate(x, y, 0.0F);
      matrixStack.scale(scale, scale, 1.0F);
      RenderUtils.enableDiffuseLightingGui3D();
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      drawContext.blitSprite(texture, 0, 0, 18, 18, 18);
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      matrixStack.popPose();
      if (mouseX >= x && mouseX < x + 16.0F * scale && mouseY >= y && mouseY < y + 16.0F * scale) {
         hoveredStack = null;
      }
   }

   public static void renderStackToolTip(int x, int y, ItemStack stack, Minecraft mc, GuiGraphics drawContext) {
      List<Component> list = stack.getTooltipLines(
         TooltipContext.of(mc.level), mc.player, mc.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL
      );
      List<String> lines = new ArrayList<>();

      for (int i = 0; i < list.size(); i++) {
         if (i == 0) {
            lines.add(stack.getRarity().color() + list.get(i).getString());
         } else {
            lines.add(GuiBase.TXT_DARK_GRAY + list.get(i).getString());
         }
      }

      RenderUtils.drawHoverText(x, y, lines, drawContext);
   }

   public static void renderStackToolTipStyled(int x, int y, ItemStack stack, Minecraft mc, GuiGraphics drawContext) {
      if (!stack.isEmpty() && mc.level != null && mc.player != null) {
         List<Component> toolTips = stack.getTooltipLines(
            TooltipContext.of(WorldUtils.getBestWorld(mc)), mc.player, mc.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL
         );
         drawContext.renderTooltip(mc.font, toolTips, stack.getTooltipImage(), x, y);
         ((RenderEventHandler)RenderEventHandler.getInstance()).onRenderTooltipLast(drawContext, stack, x, y);
      }
   }

   private static void dumpStack(ItemStack stack, @Nullable List<Component> list) {
      if (stack.isEmpty()) {
         System.out.printf("dumpStack(): [%s]\n", ItemStack.EMPTY.toString());
      } else {
         System.out.printf("dumpStack(): [%s]\n", stack.save(WorldUtils.getBestWorld(GameWrap.getClient()).registryAccess()).toString());
         if (list != null && !list.isEmpty()) {
            int i = 0;

            for (Component entry : list) {
               System.out.printf("ToolTip[%d]: %s\n", i, entry.getString());
               i++;
            }
         }
      }
   }

   public record Context(
      InventoryOverlay.InventoryRenderType type,
      @Nullable Container inv,
      @Nullable BlockEntity be,
      @Nullable LivingEntity entity,
      @Nullable CompoundTag nbt,
      InventoryOverlay.Refresher handler
   ) {
   }

   public static class InventoryProperties {
      public int totalSlots = 1;
      public int width = 176;
      public int height = 83;
      public int slotsPerRow = 9;
      public int slotOffsetX = 8;
      public int slotOffsetY = 8;
   }

   public enum InventoryRenderType {
      BREWING_STAND,
      CRAFTER,
      DISPENSER,
      FURNACE,
      HOPPER,
      HORSE,
      LLAMA,
      WOLF,
      FIXED_27,
      FIXED_54,
      VILLAGER,
      PLAYER,
      ENDER_CHEST,
      BOOKSHELF,
      SINGLE_ITEM,
      BUNDLE,
      ARMOR_STAND,
      LIVING_ENTITY,
      GENERIC;
   }

   public interface Refresher {
      InventoryOverlay.Context onContextRefresh(InventoryOverlay.Context var1, Level var2);
   }
}
