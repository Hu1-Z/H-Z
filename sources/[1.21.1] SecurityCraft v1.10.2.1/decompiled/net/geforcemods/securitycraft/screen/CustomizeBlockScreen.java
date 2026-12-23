package net.geforcemods.securitycraft.screen;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Consumer;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.api.ICustomizable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.inventory.CustomizeBlockMenu;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.network.server.ToggleModule;
import net.geforcemods.securitycraft.network.server.ToggleOption;
import net.geforcemods.securitycraft.network.server.UpdateSliderValue;
import net.geforcemods.securitycraft.screen.components.CallbackSlider;
import net.geforcemods.securitycraft.screen.components.PictureButton;
import net.geforcemods.securitycraft.util.IHasExtraAreas;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class CustomizeBlockScreen extends AbstractContainerScreen<CustomizeBlockMenu> implements IHasExtraAreas, ContainerListener {
   private static final ResourceLocation CONFIRM_SPRITE = SecurityCraft.mcResLoc("container/beacon/confirm");
   private static final ResourceLocation CANCEL_SPRITE = SecurityCraft.mcResLoc("container/beacon/cancel");
   private final List<Rect2i> extraAreas = new ArrayList<>();
   private final int maxNumberOfModules;
   private final ResourceLocation texture;
   private final PictureButton[] descriptionButtons;
   private IModuleInventory moduleInv;
   private AbstractWidget[] optionButtons;
   private EnumMap<ModuleType, Boolean> indicators = new EnumMap<>(ModuleType.class);

   public CustomizeBlockScreen(CustomizeBlockMenu menu, Inventory inv, Component title) {
      super(menu, inv, title);
      this.moduleInv = menu.moduleInv;
      this.maxNumberOfModules = this.moduleInv.getMaxNumberOfModules();
      this.texture = SecurityCraft.resLoc("textures/gui/container/customize" + this.maxNumberOfModules + ".png");
      this.descriptionButtons = new PictureButton[this.maxNumberOfModules];
      menu.addSlotListener(this);

      for (ModuleType type : ModuleType.values()) {
         if (this.moduleInv.hasModule(type)) {
            this.indicators.put(type, this.moduleInv.isModuleEnabled(type));
         } else {
            this.indicators.put(type, true);
         }
      }
   }

   public void init() {
      super.init();
      int numberOfColumns = 2;

      for (int i = 0; i < this.maxNumberOfModules; i++) {
         int column = i % 2;
         this.descriptionButtons[i] = (PictureButton)this.addRenderableWidget(
            new CustomizeBlockScreen.ModuleButton(
               this.leftPos + 127 + column * 22,
               this.topPos + 16 + Math.floorDiv(i, 2) * 22,
               20,
               20,
               this.moduleInv.acceptedModules()[i].getItem(),
               this::moduleButtonClicked
            )
         );
         this.descriptionButtons[i].setTooltip(Tooltip.create(this.getModuleTooltipText(i)));
         this.descriptionButtons[i].active = this.moduleInv.hasModule(this.moduleInv.acceptedModules()[i]);
      }

      if (this.moduleInv instanceof ICustomizable customizable) {
         Option<?>[] options = customizable.customOptions();
         if (options.length > 0) {
            this.optionButtons = new AbstractWidget[options.length];

            for (int i = 0; i < options.length; i++) {
               final Option<?> option = options[i] instanceof Option.EntityDataWrappedOption wrapped ? wrapped.getWrapped() : options[i];
               if (option.isSlider()) {
                  if (option instanceof Option.DoubleOption doubleOption) {
                     int sliderIndex = i;
                     this.optionButtons[i] = new CallbackSlider(
                        this.leftPos + 178,
                        this.topPos + 10 + i * 25,
                        120,
                        20,
                        Utils.localize(option.getKey(Utils.getLanguageKeyDenotation(this.moduleInv)), ""),
                        Component.empty(),
                        (Double)doubleOption.getMin(),
                        (Double)doubleOption.getMax(),
                        (Double)doubleOption.get(),
                        (Double)doubleOption.getIncrement(),
                        0,
                        true,
                        slider -> {
                           doubleOption.setValue(slider.getValue());
                           this.optionButtons[sliderIndex].setTooltip(Tooltip.create(this.getOptionDescription(sliderIndex)));
                           if (((CustomizeBlockMenu)this.menu).entityId == -1) {
                              PacketDistributor.sendToServer(
                                 new UpdateSliderValue(this.moduleInv.myPos(), option, (Double)doubleOption.get()), new CustomPacketPayload[0]
                              );
                           } else {
                              PacketDistributor.sendToServer(
                                 new UpdateSliderValue(((CustomizeBlockMenu)this.menu).entityId, option, (Double)doubleOption.get()),
                                 new CustomPacketPayload[0]
                              );
                           }
                        }
                     ) {
                        protected void updateMessage() {
                           this.setMessage(CustomizeBlockScreen.this.getOptionButtonTitle(option));
                        }
                     };
                  } else if (option instanceof Option.IntOption intOption) {
                     int sliderIndex = i;
                     this.optionButtons[i] = new CallbackSlider(
                        this.leftPos + 178,
                        this.topPos + 10 + i * 25,
                        120,
                        20,
                        Utils.localize(option.getKey(Utils.getLanguageKeyDenotation(this.moduleInv)), ""),
                        Component.empty(),
                        ((Integer)intOption.getMin()).intValue(),
                        ((Integer)intOption.getMax()).intValue(),
                        ((Integer)intOption.get()).intValue(),
                        true,
                        slider -> {
                           intOption.setValue(slider.getValueInt());
                           this.optionButtons[sliderIndex].setTooltip(Tooltip.create(this.getOptionDescription(sliderIndex)));
                           if (((CustomizeBlockMenu)this.menu).entityId == -1) {
                              PacketDistributor.sendToServer(
                                 new UpdateSliderValue(this.moduleInv.myPos(), option, ((Integer)intOption.get()).intValue()), new CustomPacketPayload[0]
                              );
                           } else {
                              PacketDistributor.sendToServer(
                                 new UpdateSliderValue(((CustomizeBlockMenu)this.menu).entityId, option, ((Integer)intOption.get()).intValue()),
                                 new CustomPacketPayload[0]
                              );
                           }
                        }
                     ) {
                        protected void updateMessage() {
                           this.setMessage(CustomizeBlockScreen.this.getOptionButtonTitle(option));
                        }
                     };
                  }

                  this.optionButtons[i].setFGColor(14737632);
               } else {
                  this.optionButtons[i] = new Button(
                     this.leftPos + 178,
                     this.topPos + 10 + i * 25,
                     120,
                     20,
                     this.getOptionButtonTitle(option),
                     this::optionButtonClicked,
                     Button.DEFAULT_NARRATION
                  );
                  this.optionButtons[i].setFGColor(option.toString().equals(option.getDefaultValue().toString()) ? 16777120 : 14737632);
               }

               this.addRenderableWidget(this.optionButtons[i]);
               this.optionButtons[i].setTooltip(Tooltip.create(this.getOptionDescription(i)));
            }

            for (AbstractWidget button : this.optionButtons) {
               this.extraAreas.add(new Rect2i(button.getX(), button.getY(), button.getWidth(), button.getHeight()));
            }
         }
      }
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);

      for (int i = 36; i < ((CustomizeBlockMenu)this.menu).getMaxSlots(); i++) {
         Slot slot = (Slot)((CustomizeBlockMenu)this.menu).slots.get(i);
         if (!slot.getItem().isEmpty()) {
            ModuleType type = ((ModuleItem)slot.getItem().getItem()).getModuleType();
            if (this.indicators.containsKey(type)) {
               guiGraphics.blitSprite(this.indicators.get(type) ? CONFIRM_SPRITE : CANCEL_SPRITE, this.leftPos + slot.x, this.topPos + slot.y + 16, 18, 18);
            }
         }
      }

      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      guiGraphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title) / 2, 6, 4210752, false);
      guiGraphics.drawString(this.font, Utils.INVENTORY_TEXT, 8, this.imageHeight - 96 + 2, 4210752, false);
   }

   protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
      guiGraphics.blit(this.texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      return this.getFocused() != null && this.isDragging() && button == 0 && this.getFocused().mouseDragged(mouseX, mouseY, button, dragX, dragY)
         || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
   }

   public void slotChanged(AbstractContainerMenu menu, int slotIndex, ItemStack stack) {
      if (slotIndex >= 36) {
         for (int i = 0; i < this.moduleInv.getMaxNumberOfModules(); i++) {
            if (this.descriptionButtons[i] != null) {
               ModuleType type = this.moduleInv.acceptedModules()[i];
               this.descriptionButtons[i].active = this.moduleInv.hasModule(type);
               if (!this.descriptionButtons[i].active) {
                  this.indicators.remove(type);
               } else {
                  this.indicators.computeIfAbsent(type, t -> true);
               }
            }
         }
      }
   }

   private void moduleButtonClicked(Button button) {
      ModuleType moduleType = ((CustomizeBlockScreen.ModuleButton)button).getModule().getModuleType();
      if (this.moduleInv.isModuleEnabled(moduleType)) {
         this.indicators.put(moduleType, false);
         this.moduleInv.removeModule(moduleType, true);
      } else {
         this.indicators.put(moduleType, true);
         this.moduleInv.insertModule(this.moduleInv.getModule(moduleType), true);
      }

      if (((CustomizeBlockMenu)this.menu).entityId == -1) {
         PacketDistributor.sendToServer(new ToggleModule(this.moduleInv.myPos(), moduleType), new CustomPacketPayload[0]);
      } else {
         PacketDistributor.sendToServer(new ToggleModule(((CustomizeBlockMenu)this.menu).entityId, moduleType), new CustomPacketPayload[0]);
      }
   }

   private void optionButtonClicked(Button button) {
      for (int i = 0; i < this.optionButtons.length; i++) {
         if (button == this.optionButtons[i]) {
            Option<?> tempOption = ((ICustomizable)this.moduleInv).customOptions()[i];
            tempOption.toggle();
            button.setFGColor(tempOption.toString().equals(tempOption.getDefaultValue().toString()) ? 16777120 : 14737632);
            button.setMessage(this.getOptionButtonTitle(tempOption));
            this.optionButtons[i].setTooltip(Tooltip.create(this.getOptionDescription(i)));
            if (((CustomizeBlockMenu)this.menu).entityId == -1) {
               PacketDistributor.sendToServer(new ToggleOption(this.moduleInv.myPos(), i), new CustomPacketPayload[0]);
            } else {
               PacketDistributor.sendToServer(new ToggleOption(((CustomizeBlockMenu)this.menu).entityId, i), new CustomPacketPayload[0]);
            }

            return;
         }
      }
   }

   private Component getModuleTooltipText(int moduleId) {
      return Utils.localize(this.descriptionButtons[moduleId].getItemStack().getDescriptionId())
         .append(Component.literal(":"))
         .withStyle(ChatFormatting.RESET)
         .append(Component.literal("\n\n"))
         .append(
            Utils.localize(
               this.moduleInv
                  .getModuleDescriptionId(
                     Utils.getLanguageKeyDenotation(this.moduleInv), ((ModuleItem)this.descriptionButtons[moduleId].getItemStack().getItem()).getModuleType()
                  )
            )
         );
   }

   private Component getOptionDescription(int optionId) {
      Option<?> option = ((ICustomizable)this.moduleInv).customOptions()[optionId];
      return Utils.localize(
         "gui.securitycraft:customize.tooltip",
         Component.translatable(option.getDescriptionKey(Utils.getLanguageKeyDenotation(this.moduleInv))),
         Component.translatable("gui.securitycraft:customize.currentSetting", new Object[]{option.getValueText()})
      );
   }

   private Component getOptionButtonTitle(Option<?> option) {
      return Utils.localize(option.getKey(Utils.getLanguageKeyDenotation(this.moduleInv)), option.getValueText());
   }

   @Override
   public List<Rect2i> getExtraAreas() {
      return this.extraAreas;
   }

   public void dataChanged(AbstractContainerMenu menu, int slotIndex, int value) {
   }

   private class ModuleButton extends PictureButton {
      private final ModuleItem module;

      public ModuleButton(int xPos, int yPos, int width, int height, ModuleItem itemToRender, OnPress onPress) {
         super(xPos, yPos, width, height, new ItemStack(itemToRender), onPress);
         this.module = itemToRender;
      }

      public ModuleItem getModule() {
         return this.module;
      }
   }
}
