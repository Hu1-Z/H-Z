package com.tacz.guns.client.gui;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.client.animation.screen.RefitTransform;
import com.tacz.guns.client.gui.components.FlatColorButton;
import com.tacz.guns.client.gui.components.refit.GunAttachmentSlot;
import com.tacz.guns.client.gui.components.refit.GunPropertyDiagrams;
import com.tacz.guns.client.gui.components.refit.HSVSliderGroup;
import com.tacz.guns.client.gui.components.refit.IComponentTooltip;
import com.tacz.guns.client.gui.components.refit.IStackTooltip;
import com.tacz.guns.client.gui.components.refit.InventoryAttachmentSlot;
import com.tacz.guns.client.gui.components.refit.RefitTurnPageButton;
import com.tacz.guns.client.gui.components.refit.RefitUnloadButton;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.client.sound.SoundPlayManager;
import com.tacz.guns.network.message.ClientMessageInstallVirtualAttachment;
import com.tacz.guns.network.message.ClientMessageLaserColor;
import com.tacz.guns.network.message.ClientMessageRefitGun;
import com.tacz.guns.network.message.ClientMessageSetAttachmentVariant;
import com.tacz.guns.network.message.ClientMessageSetSlotAdapter;
import com.tacz.guns.network.message.ClientMessageUnloadAttachment;
import com.tacz.guns.resource.index.CommonAttachmentVariantIndex;
import com.tacz.guns.resource.index.CommonSlotAdapterIndex;
import com.tacz.guns.sound.SoundManager;
import com.tacz.guns.util.SlotAdapterHelper;
import com.tacz.guns.util.VariantHelper;
import com.tacz.guns.util.VirtualOemAttachment;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

public class GunRefitScreen extends Screen {
   public static final ResourceLocation SLOT_TEXTURE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/gui/refit_slot.png");
   public static final ResourceLocation TURN_PAGE_TEXTURE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/gui/refit_turn_page.png");
   public static final ResourceLocation UNLOAD_TEXTURE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/gui/refit_unload.png");
   public static final ResourceLocation ICONS_TEXTURE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/gui/refit_slot_icons.png");
   public static final int ICON_UV_SIZE = 32;
   public static final int SLOT_SIZE = 18;
   private static final int VARIANT_BUTTON_WIDTH = 78;
   private static final int VARIANT_BUTTON_HEIGHT = 12;
   private static final int VARIANT_BUTTON_SPACING = 1;
   private static final int INVENTORY_ATTACHMENT_START_Y = 50;
   private static final int LIST_COLUMN_GAP = 4;
   private static final int INVENTORY_ATTACHMENT_SLOT_COUNT = 8;
   private static boolean HIDE_GUN_PROPERTY_DIAGRAMS = true;
   private int currentPage = 0;

   public GunRefitScreen() {
      super(Component.literal("Gun Refit Screen"));
      RefitTransform.init();
   }

   public static int getSlotTextureXOffset(ItemStack gunItem, AttachmentType attachmentType) {
      IGun iGun = IGun.getIGunOrNull(gunItem);
      if (iGun == null) {
         return -1;
      }

      if (!iGun.allowAttachmentType(gunItem, attachmentType)) {
         return 192;
      }

      switch (attachmentType) {
         case GRIP:
            return 0;
         case LASER:
            return 32;
         case MUZZLE:
            return 64;
         case SCOPE:
            return 96;
         case STOCK:
            return 128;
         case EXTENDED_MAG:
            return 160;
         default:
            return -1;
      }
   }

   public static int getSlotsTextureWidth() {
      return 224;
   }

   public void init() {
      this.clearWidgets();
      this.addAttachmentTypeButtons();
      this.addInventoryAttachmentButtons();
      if (HIDE_GUN_PROPERTY_DIAGRAMS) {
         this.addRenderableWidget(
            new FlatColorButton(11, 11, 288, 16, Component.translatable("gui.tacz.gun_refit.property_diagrams.show"), b -> this.switchHideButton())
         );
      } else {
         this.addRenderableWidget(new FlatColorButton(14, 14, 12, 12, Component.literal("S"), b -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && !player.isSpectator()) {
               if (IGun.mainHandHoldGun(player)) {
                  IClientPlayerGunOperator.fromLocalPlayer(player).fireSelect();
                  this.init();
               }
            }
         }).setTooltips(Component.translatable("gui.tacz.gun_refit.property_diagrams.fire_mode.switch")));
         int buttonYOffset = GunPropertyDiagrams.getHidePropertyButtonYOffset();
         this.addRenderableWidget(
            new FlatColorButton(11, buttonYOffset, 288, 12, Component.translatable("gui.tacz.gun_refit.property_diagrams.hide"), b -> this.switchHideButton())
         );
      }
   }

   protected void renderBlurredBackground(float partialTick) {
   }

   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
   }

   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float pPartialTick) {
      super.render(graphics, mouseX, mouseY, pPartialTick);
      if (!HIDE_GUN_PROPERTY_DIAGRAMS) {
         GunPropertyDiagrams.draw(graphics, this.font, 11, 11);
      }

      this.renderables
         .stream()
         .filter(w -> w instanceof IComponentTooltip)
         .forEach(w -> ((IComponentTooltip)w).renderTooltip(component -> graphics.renderComponentTooltip(this.font, component, mouseX, mouseY)));
      this.renderables
         .stream()
         .filter(w -> w instanceof IStackTooltip)
         .forEach(w -> ((IStackTooltip)w).renderTooltip(stack -> this.renderAttachmentTooltip(graphics, stack, mouseX, mouseY)));
   }

   private void renderAttachmentTooltip(GuiGraphics graphics, ItemStack stack, int mouseX, int mouseY) {
      if (!isBuiltinOemAttachment(stack)) {
         graphics.renderTooltip(this.font, stack, mouseX, mouseY);
      } else {
         List<Component> tooltip = getTooltipFromItem(this.getMinecraft(), stack);
         if (!tooltip.isEmpty()) {
            tooltip.set(0, tooltip.get(0).copy().append(Component.translatable("gui.tacz.refit.builtin_suffix")));
         }

         graphics.renderTooltip(this.font, tooltip, stack.getTooltipImage(), stack, mouseX, mouseY);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void addInventoryAttachmentButtons() {
      LocalPlayer player = this.getMinecraft().player;
      if (RefitTransform.getCurrentTransformType() != AttachmentType.NONE && player != null) {
         int startX = this.width - 30;
         int startY = 50;
         int pageStart = this.currentPage * 8;
         int count = 0;
         int currentY = startY;
         Inventory inventory = player.getInventory();
         ItemStack gunItem = player.getMainHandItem();
         IGun iGun = IGun.getIGunOrNull(gunItem);
         if (iGun != null) {
            AttachmentType attachmentType = RefitTransform.getCurrentTransformType();
            Set<ResourceLocation> displayedAttachmentIds = new HashSet<>();
            List<GunRefitScreen.RefitAttachmentEntry> attachmentEntries = new ArrayList<>();

            for (int i = 0; i < inventory.getContainerSize(); i++) {
               ItemStack inventoryItem = inventory.getItem(i);
               IAttachment attachment = IAttachment.getIAttachmentOrNull(inventoryItem);
               if (attachment != null && attachment.getType(inventoryItem) == attachmentType && iGun.allowAttachment(gunItem, inventoryItem)) {
                  displayedAttachmentIds.add(attachment.getAttachmentId(inventoryItem));
                  attachmentEntries.add(new GunRefitScreen.RefitAttachmentEntry(i, inventoryItem, false));
               }
            }

            getVirtualOemAttachments(gunItem, iGun, attachmentType, displayedAttachmentIds)
               .forEach(attachment -> attachmentEntries.add(new GunRefitScreen.RefitAttachmentEntry(-1, attachment, true)));
            attachmentEntries.sort(Comparator.comparingInt(entry -> isBuiltinOemAttachment(entry.stack()) ? 0 : 1));

            for (GunRefitScreen.RefitAttachmentEntry entry : attachmentEntries) {
               count++;
               if (count > pageStart && count <= pageStart + 8) {
                  InventoryAttachmentSlot button;
                  if (entry.virtualOem()) {
                     button = new InventoryAttachmentSlot(
                        startX,
                        currentY,
                        entry.stack(),
                        inventory,
                        b -> {
                           ItemStack attachmentStack = ((InventoryAttachmentSlot)b).getItemStack();
                           IAttachment attachment = IAttachment.getIAttachmentOrNull(attachmentStack);
                           if (attachment != null) {
                              SoundPlayManager.playerRefitSound(attachmentStack, player, SoundManager.INSTALL_SOUND);
                              ClientMessageInstallVirtualAttachment message = new ClientMessageInstallVirtualAttachment(
                                 inventory.selected, attachmentType, attachment.getAttachmentId(attachmentStack)
                              );
                              PacketDistributor.sendToServer(message, new CustomPacketPayload[0]);
                           }
                        }
                     );
                  } else {
                     button = new InventoryAttachmentSlot(startX, currentY, entry.slotIndex(), inventory, b -> {
                        int slotIndex = ((InventoryAttachmentSlot)b).getSlotIndex();
                        SoundPlayManager.playerRefitSound(inventory.getItem(slotIndex), player, SoundManager.INSTALL_SOUND);
                        ClientMessageRefitGun message = new ClientMessageRefitGun(slotIndex, inventory.selected, attachmentType);
                        PacketDistributor.sendToServer(message, new CustomPacketPayload[0]);
                     });
                  }

                  this.addRenderableWidget(button);
                  currentY += 18;
               }
            }

            int totalPage = (count - 1) / 8;
            RefitTurnPageButton turnPageButtonUp = new RefitTurnPageButton(startX, startY - 10, true, b -> {
               if (this.currentPage > 0) {
                  this.currentPage--;
                  this.init();
               }
            });
            RefitTurnPageButton turnPageButtonDown = new RefitTurnPageButton(startX, startY + 144 + 2, false, b -> {
               if (this.currentPage < totalPage) {
                  this.currentPage++;
                  this.init();
               }
            });
            if (this.currentPage < totalPage) {
               this.addRenderableWidget(turnPageButtonDown);
            }

            if (this.currentPage > 0) {
               this.addRenderableWidget(turnPageButtonUp);
            }
         }
      }
   }

   private void addAttachmentTypeButtons() {
      LocalPlayer player = this.getMinecraft().player;
      if (player != null) {
         IGun iGun = IGun.getIGunOrNull(player.getMainHandItem());
         if (iGun != null) {
            int startX = this.width - 30;
            int startY = 10;
            Inventory inventory = player.getInventory();

            for (AttachmentType type : AttachmentType.values()) {
               if (type == AttachmentType.NONE) {
                  if (RefitTransform.getCurrentTransformType() == AttachmentType.NONE) {
                     TimelessAPI.getGunDisplay(player.getMainHandItem())
                        .map(GunDisplayInstance::getLaserConfig)
                        .ifPresent(
                           laserConfig -> {
                              if (laserConfig.canEdit()) {
                                 HSVSliderGroup hsvSliderGroup = new HSVSliderGroup(
                                    this.width - 140, this.height - 64, 120, 16, inventory, inventory.selected, AttachmentType.NONE
                                 );
                                 this.addRenderableWidget(hsvSliderGroup.getHueSlider());
                                 this.addRenderableWidget(hsvSliderGroup.getSaturationSlider());
                              }
                           }
                        );
                  }
               } else {
                  GunAttachmentSlot button = new GunAttachmentSlot(startX, startY, type, inventory.selected, inventory, b -> {
                     AttachmentType buttonType = ((GunAttachmentSlot)b).getType();
                     if (!((GunAttachmentSlot)b).isAllow()) {
                        if (RefitTransform.changeRefitScreenView(AttachmentType.NONE)) {
                           this.init();
                        }
                     } else if (RefitTransform.getCurrentTransformType() == buttonType && buttonType != AttachmentType.NONE) {
                        if (RefitTransform.changeRefitScreenView(AttachmentType.NONE)) {
                           this.init();
                        }
                     } else {
                        if (RefitTransform.changeRefitScreenView(buttonType)) {
                           this.init();
                        }
                     }
                  });
                  if (RefitTransform.getCurrentTransformType() == type) {
                     button.setSelected(true);
                     int adapterListX = this.width - 30 - 78 - 4;
                     boolean hasSlotAdapters = !SlotAdapterHelper.getAvailableSlotAdapters(player.getMainHandItem(), type).isEmpty();
                     int variantListX = hasSlotAdapters ? adapterListX - 78 - 4 : startX + 18 - 78;
                     RefitUnloadButton unloadButton = new RefitUnloadButton(
                        startX + 5,
                        startY + 18 + 2,
                        b -> {
                           ItemStack attachmentItem = button.getAttachmentItem();
                           if (!attachmentItem.isEmpty()) {
                              int freeSlot = inventory.getFreeSlot();
                              if (freeSlot == -1 && !VirtualOemAttachment.isMarked(attachmentItem)) {
                                 player.sendSystemMessage(Component.translatable("gui.tacz.gun_refit.unload.no_space"));
                              } else {
                                 SoundPlayManager.playerRefitSound(attachmentItem, player, SoundManager.UNINSTALL_SOUND);
                                 ClientMessageUnloadAttachment message = new ClientMessageUnloadAttachment(
                                    inventory.selected, RefitTransform.getCurrentTransformType()
                                 );
                                 PacketDistributor.sendToServer(message, new CustomPacketPayload[0]);
                              }
                           }
                        }
                     );
                     if (!button.getAttachmentItem().isEmpty()) {
                        this.addRenderableWidget(unloadButton);
                        this.addVariantButtons(type, button.getAttachmentItem(), inventory, variantListX, startY + 18 + 14);
                        if (button.getAttachmentItem().getItem() instanceof IAttachment iAttachment) {
                           TimelessAPI.getClientAttachmentIndex(iAttachment.getAttachmentId(button.getAttachmentItem()))
                              .map(ClientAttachmentIndex::getLaserConfig)
                              .ifPresent(
                                 laserConfig -> {
                                    if (laserConfig.canEdit()) {
                                       HSVSliderGroup hsvSliderGroup = new HSVSliderGroup(
                                          this.width - 140, this.height - 64, 120, 16, inventory, inventory.selected, type
                                       );
                                       this.addRenderableWidget(hsvSliderGroup.getHueSlider());
                                       this.addRenderableWidget(hsvSliderGroup.getSaturationSlider());
                                    }
                                 }
                              );
                        }
                     }

                     this.addSlotAdapterButtons(type, button.getAttachmentItem(), inventory, adapterListX, 50);
                  }

                  this.addRenderableWidget(button);
                  startX -= 18;
               }
            }
         }
      }
   }

   private void addVariantButtons(AttachmentType type, ItemStack attachmentItem, Inventory inventory, int x, int y) {
      if (attachmentItem.getItem() instanceof IAttachment attachment) {
         ResourceLocation var17 = attachment.getAttachmentId(attachmentItem);
         List<Entry<ResourceLocation, CommonAttachmentVariantIndex>> variants = TimelessAPI.getAllCommonAttachmentVariantIndex()
            .stream()
            .filter(entryx -> ((CommonAttachmentVariantIndex)entryx.getValue()).appliesTo(var17))
            .sorted(Comparator.comparingInt(entryx -> ((CommonAttachmentVariantIndex)entryx.getValue()).getSort()))
            .toList();
         if (!variants.isEmpty()) {
            ResourceLocation current = VariantHelper.getVariant(attachmentItem);
            Component standardLabel = current == null
               ? Component.literal("> ").append(Component.translatable("gui.tacz.refit.variant_default"))
               : Component.translatable("gui.tacz.refit.variant_default");
            this.addRenderableWidget(new FlatColorButton(x, y, 78, 12, standardLabel, b -> {
               PacketDistributor.sendToServer(new ClientMessageSetAttachmentVariant(inventory.selected, type, null), new CustomPacketPayload[0]);
               this.init();
            }));
            int currentY = y + 12 + 1;

            for (Entry<ResourceLocation, CommonAttachmentVariantIndex> entry : variants) {
               ResourceLocation variantId = entry.getKey();
               Component name = Component.translatable(entry.getValue().getPojo().getName());
               Component label = (Component)(variantId.equals(current) ? Component.literal("> ").append(name) : name);
               this.addRenderableWidget(new FlatColorButton(x, currentY, 78, 12, label, b -> {
                  PacketDistributor.sendToServer(new ClientMessageSetAttachmentVariant(inventory.selected, type, variantId), new CustomPacketPayload[0]);
                  this.init();
               }));
               currentY += 13;
            }
         }
      }
   }

   private void addSlotAdapterButtons(AttachmentType type, ItemStack attachmentItem, Inventory inventory, int x, int y) {
      ItemStack gunItem = inventory.getItem(inventory.selected);
      List<Entry<ResourceLocation, CommonSlotAdapterIndex>> adapters = SlotAdapterHelper.getAvailableSlotAdapters(gunItem, type);
      if (!adapters.isEmpty()) {
         ResourceLocation attachmentId = null;
         if (!attachmentItem.isEmpty()) {
            IAttachment attachment = IAttachment.getIAttachmentOrNull(attachmentItem);
            if (attachment == null || attachment.getType(attachmentItem) != type) {
               return;
            }

            attachmentId = attachment.getAttachmentId(attachmentItem);
         }

         ResourceLocation current = SlotAdapterHelper.getSelectedAvailableSlotAdapter(gunItem, type);
         ResourceLocation currentAttachmentId = attachmentId;
         int currentY = y;
         boolean noneSelected = current == null;
         Component noneLabel = noneSelected
            ? Component.literal("> ").append(Component.translatable("gui.tacz.refit.adapter_none"))
            : Component.translatable("gui.tacz.refit.adapter_none");
         FlatColorButton noneButton = new FlatColorButton(x, currentY, 78, 12, noneLabel, b -> {
            this.currentPage = 0;
            PacketDistributor.sendToServer(new ClientMessageSetSlotAdapter(inventory.selected, type, null), new CustomPacketPayload[0]);
            this.init();
         });
         if (currentAttachmentId != null && !SlotAdapterHelper.allowsDirectAttachment(gunItem, currentAttachmentId)) {
            noneButton.active = false;
            noneButton.setTooltips(Component.translatable("gui.tacz.refit.adapter_requires_unload"));
         }

         this.addRenderableWidget(noneButton);
         currentY += 13;

         for (Entry<ResourceLocation, CommonSlotAdapterIndex> entry : adapters) {
            ResourceLocation adapterId = entry.getKey();
            Component name = Component.translatable(entry.getValue().getPojo().getName());
            Component label = (Component)(adapterId.equals(current) ? Component.literal("> ").append(name) : name);
            FlatColorButton adapterButton = new FlatColorButton(x, currentY, 78, 12, label, b -> {
               this.currentPage = 0;
               PacketDistributor.sendToServer(new ClientMessageSetSlotAdapter(inventory.selected, type, adapterId), new CustomPacketPayload[0]);
               this.init();
            });
            if (currentAttachmentId != null && !entry.getValue().allowsAttachment(currentAttachmentId)) {
               adapterButton.active = false;
               adapterButton.setTooltips(Component.translatable("gui.tacz.refit.adapter_requires_unload"));
            }

            this.addRenderableWidget(adapterButton);
            currentY += 13;
         }
      }
   }

   public void onClose() {
      LocalPlayer player = this.getMinecraft().player;
      if (player != null) {
         ItemStack gun = player.getMainHandItem();
         if (player.getMainHandItem().getItem() instanceof IGun) {
            ClientMessageLaserColor message = new ClientMessageLaserColor(gun, player.getInventory().selected);
            PacketDistributor.sendToServer(message, new CustomPacketPayload[0]);
         }
      }

      super.onClose();
   }

   private void switchHideButton() {
      HIDE_GUN_PROPERTY_DIAGRAMS = !HIDE_GUN_PROPERTY_DIAGRAMS;
      this.init();
   }

   private static List<ItemStack> getVirtualOemAttachments(ItemStack gunItem, IGun iGun, AttachmentType type, Set<ResourceLocation> excludedAttachmentIds) {
      ResourceLocation currentAttachmentId = iGun.getAttachmentId(gunItem, type);
      return TimelessAPI.getAllCommonAttachmentIndex()
         .stream()
         .filter(entry -> entry.getValue().getType() == type)
         .filter(entry -> VirtualOemAttachment.isAllowedVirtualOem(iGun.getGunId(gunItem), entry.getKey(), type))
         .filter(entry -> VirtualOemAttachment.shouldShowIcon(iGun.getGunId(gunItem), entry.getKey(), type))
         .filter(entry -> !excludedAttachmentIds.contains(entry.getKey()))
         .sorted(Comparator.comparingInt(entry -> entry.getValue().getSort()))
         .map(entry -> Pair.of(entry.getKey(), AttachmentItemBuilder.create().setId(entry.getKey()).build()))
         .filter(pair -> !((ResourceLocation)pair.getKey()).equals(currentAttachmentId))
         .filter(pair -> iGun.allowAttachment(gunItem, (ItemStack)pair.getValue()))
         .<ItemStack>map(Pair::getValue)
         .toList();
   }

   private static boolean isBuiltinOemAttachment(ItemStack attachmentStack) {
      IAttachment attachment = IAttachment.getIAttachmentOrNull(attachmentStack);
      return attachment == null ? false : VirtualOemAttachment.isBuiltinAttachment(attachment.getAttachmentId(attachmentStack));
   }

   private record RefitAttachmentEntry(int slotIndex, ItemStack stack, boolean virtualOem) {
   }
}
