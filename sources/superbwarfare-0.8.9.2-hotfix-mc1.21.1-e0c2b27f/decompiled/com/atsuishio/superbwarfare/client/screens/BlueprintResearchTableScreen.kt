package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.block.entity.BlueprintResearchTableBlockEntity
import com.atsuishio.superbwarfare.init.ModRecipes
import com.atsuishio.superbwarfare.inventory.menu.BlueprintResearchTableMenu
import com.atsuishio.superbwarfare.network.message.send.BlueprintCraftMessage
import com.atsuishio.superbwarfare.network.message.send.BlueprintSetIndexMessage
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.ArrayList
import java.util.Optional
import kotlin.jvm.optionals.OptionalsKt
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.item.crafting.RecipeManager
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.Level
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.items.IItemHandler
import net.neoforged.neoforge.items.ItemStackHandler
import net.neoforged.neoforge.items.wrapper.RecipeWrapper

@OnlyIn(Dist.CLIENT)
public class BlueprintResearchTableScreen(menu: BlueprintResearchTableMenu, playerInventory: Inventory, title: Component) : AbstractContainerScreen(
      menu, playerInventory, title
   ) {
   private final var currentResultList: MutableList<Item> = ArrayList() as java.util.List
   private final var currentPage: Int

   init {
      this.imageWidth = 240
      this.imageHeight = 177
      this.titleLabelY = 2
   }

   protected open fun init() {
      super.init()
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      this.addRenderableWidget(BlueprintResearchTableScreen.CraftButton(i + 73, (this.height - this.imageHeight) / 2 + 75) as GuiEventListener)
      this.addRenderableWidget(BlueprintResearchTableScreen.PageButton(i + 182, j + 160, false) as GuiEventListener)
      this.addRenderableWidget(BlueprintResearchTableScreen.PageButton(i + 207, j + 160, true) as GuiEventListener)
   }

   protected open fun renderLabels(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int) {
      pGuiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false)
   }

   protected open fun renderBg(guiGraphics: GuiGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
      guiGraphics.blit(TEXTURE, (this.width - this.imageWidth) / 2, (this.height - this.imageHeight) / 2, 0, 0, this.imageWidth, this.imageHeight)
      this.renderProgresses(guiGraphics, mouseX, mouseY, partialTick)
      this.renderRecipeOutputs(guiGraphics, mouseX, mouseY, partialTick)
   }

   public open fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      this.renderBackground(guiGraphics, mouseX, mouseY, partialTick)
      super.render(guiGraphics, mouseX, mouseY, partialTick)
      this.renderTooltip(guiGraphics, mouseX, mouseY)
   }

   public fun renderProgresses(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      if ((this.menu as BlueprintResearchTableMenu).getSlot(0).hasItem()) {
         guiGraphics.blit(TEXTURE, i + 29, j + 19, 0, 178, 35, 20)
      }

      guiGraphics.blit(
         TEXTURE,
         i + 68,
         j + 27,
         11,
         237,
         (int)((double)40 * ((double)(this.menu as BlueprintResearchTableMenu).getFuel() / (double)BlueprintResearchTableBlockEntity.MAX_FUEL)),
         4
      )
      if ((this.menu as BlueprintResearchTableMenu).getSlot(5).hasItem()) {
         guiGraphics.blit(TEXTURE, i + 127, j + 40, 11, 234, 20, 2)
      }

      guiGraphics.blit(
         TEXTURE,
         i + 25,
         j + 42,
         0,
         200,
         (int)(
            (double)128
               * RangesKt.coerceIn(
                  (double)(this.menu as BlueprintResearchTableMenu).getTick() / (double)(this.menu as BlueprintResearchTableMenu).getMaxProcessTick(), 0.0, 1.0
               )
         ),
         32
      )
      if ((this.menu as BlueprintResearchTableMenu).isActivated()) {
         guiGraphics.blit(TEXTURE, i + 91, j + 77, 11, 242, 2, 2)
      } else {
         guiGraphics.blit(TEXTURE, i + 99, j + 77, 19, 242, 2, 2)
      }

      val var10000: RecipeHolder = this.getRecipe()
      if (var10000 != null) {
         val var17: ResearchingRecipe = var10000.value() as ResearchingRecipe
         if (var17 != null) {
            val color: Int = var17.color
            if (color != 0 && color <= 4) {
               var var18: Int
               when (color) {
                  1, 3 -> var18 = 129
                  2 -> var18 = 166
                  else -> var18 = 166
               }

               var var19: Int
               when (color) {
                  1, 2 -> var19 = 178
                  else -> var19 = 203
               }

               guiGraphics.blit(TEXTURE, i + 70, j + 46, var18, var19, 36, 24)
            }
         }
      }
   }

   public fun renderRecipeOutputs(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      val recipe: RecipeHolder = this.getRecipe()
      if (recipe == null) {
         this.currentPage = 0
         this.currentResultList = ArrayList<>()
      } else {
         val value: ResearchingRecipe = recipe.value() as ResearchingRecipe
         if (value == null) {
            this.currentPage = 0
            this.currentResultList = ArrayList<>()
         } else {
            val result: ResearchingRecipe.Result = value.result
            if (result.isRandom()) {
               this.currentResultList = result.getResultList()
               if (!this.currentResultList.isEmpty()) {
                  repeat(26) { ix ->
                     val index: Int = this.currentPage * 27 + ix
                     if (this.currentPage * 27 + ix >= this.currentResultList.size()) {
                        break
                     }

                     val itemX: Int = i + 182 + ix % 3 * 17
                     val itemY: Int = j + 8 + ix / 3 % 9 * 17
                     val stack: ItemStack = this.currentResultList.get(index).getDefaultInstance()
                     guiGraphics.renderFakeItem(stack, itemX, itemY)
                     if (value.selectable && (this.menu as BlueprintResearchTableMenu).getLastSelectedIndex() == index) {
                        guiGraphics.blit(TEXTURE, itemX - 1, itemY - 1, 207, 215, 18, 18)
                     }

                     if (itemX <= mouseX && mouseX <= itemX + 16 && itemY <= mouseY && mouseY <= itemY + 16) {
                        if (value.selectable) {
                           guiGraphics.blit(TEXTURE, itemX - 1, itemY - 1, 207, 196, 18, 18)
                        }

                        guiGraphics.renderTooltip(this.font, stack, mouseX, mouseY)
                     }
                  }
               }
            }
         }
      }
   }

   public open fun mouseClicked(mouseX: Double, mouseY: Double, pButton: Int): Boolean {
      if (!this.currentResultList.isEmpty()) {
         val var10000: RecipeHolder = this.getRecipe()
         if (var10000 == null) {
            return super.mouseClicked(mouseX, mouseY, pButton)
         }

         val var17: ResearchingRecipe = var10000.value() as ResearchingRecipe
         if (var17 == null) {
            return super.mouseClicked(mouseX, mouseY, pButton)
         }

         if (!var17.selectable || (this.menu as BlueprintResearchTableMenu).isActivated()) {
            return super.mouseClicked(mouseX, mouseY, pButton)
         }

         val i: Int = (this.width - this.imageWidth) / 2
         val j: Int = (this.height - this.imageHeight) / 2

         repeat(26) { ix ->
            val index: Int = this.currentPage * 27 + ix
            if (this.currentPage * 27 + ix >= this.currentResultList.size()) {
               break
            }

            if (mouseX <= i + 182 + ix % 3 * 17 + 16.0
               && i + 182 + ix % 3 * 17 <= mouseX
               && mouseY <= j + 8 + ix / 3 % 9 * 17 + 16.0
               && j + 8 + ix / 3 % 9 * 17 <= mouseY) {
               MinecraftUtil.sendPacketToServer(BlueprintSetIndexMessage(index))
            }
         }
      }

      return super.mouseClicked(mouseX, mouseY, pButton)
   }

   public fun getRecipe(): RecipeHolder<ResearchingRecipe>? {
      val var10000: ClientLevel = clientLevel
      if (var10000 == null) {
         return null
      } else {
         val manager: RecipeManager = var10000.getRecipeManager()
         val inventory: ItemStackHandler = ItemStackHandler(4)
         inventory.setStackInSlot(0, (this.menu as BlueprintResearchTableMenu).getSlot(1).getItem())
         inventory.setStackInSlot(1, (this.menu as BlueprintResearchTableMenu).getSlot(2).getItem())
         inventory.setStackInSlot(2, (this.menu as BlueprintResearchTableMenu).getSlot(3).getItem())
         inventory.setStackInSlot(3, (this.menu as BlueprintResearchTableMenu).getSlot(4).getItem())
         val optionalRecipe: Optional = manager.getRecipeFor(
            ModRecipes.RESEARCHING_TYPE.get() as RecipeType, RecipeWrapper(inventory as IItemHandler) as RecipeInput, var10000 as Level
         )
         return OptionalsKt.getOrNull(optionalRecipe) as RecipeHolder<ResearchingRecipe>
      }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public const val PAGE_SIZE: Int = 27
   }

   private class CraftButton(x: Int, y: Int) : AbstractButton(x, y, 10, 10, Component.empty() as Component) {
      public open fun onPress() {
         MinecraftUtil.sendPacketToServer(BlueprintCraftMessage.INSTANCE)
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         if (!this.isHovered) {
            pGuiGraphics.blit(BlueprintResearchTableScreen.Companion.TEXTURE, this.getX(), this.getY(), 0, 234, 9, 9)
         }
      }
   }

   private inner class PageButton(x: Int, y: Int, forward: Boolean) : AbstractButton(x, y, 25, 8, Component.empty() as Component) {
      public final val forward: Boolean

      init {
         this.forward = forward
      }

      public open fun onPress() {
         val var10000: RecipeHolder = BlueprintResearchTableScreen.this.getRecipe()
         if (var10000 != null) {
            val var5: ResearchingRecipe = var10000.value() as ResearchingRecipe
            if (var5 != null) {
               if (var5.result.isRandom()) {
                  val size: Int = var5.result.getResultList().size()
                  if (size >= 27) {
                     val pages: Int = size / 27
                     if (this.forward) {
                        BlueprintResearchTableScreen.this.currentPage = RangesKt.coerceAtMost(BlueprintResearchTableScreen.this.currentPage + 1, pages)
                     } else {
                        BlueprintResearchTableScreen.this.currentPage = RangesKt.coerceAtLeast(BlueprintResearchTableScreen.this.currentPage - 1, 0)
                     }
                  }
               }
            }
         }
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         if (this.isHovered) {
            val var10000: RecipeHolder = BlueprintResearchTableScreen.this.getRecipe()
            if (var10000 != null) {
               val var9: ResearchingRecipe = var10000.value() as ResearchingRecipe
               if (var9 != null) {
                  if (var9.result.isRandom()) {
                     val pages: Int = var9.result.getResultList().size() / 27
                     if (this.forward) {
                        if (BlueprintResearchTableScreen.this.currentPage < pages) {
                           pGuiGraphics.blit(BlueprintResearchTableScreen.Companion.TEXTURE, this.getX(), this.getY(), 207, 178, 25, 8)
                        }
                     } else if (BlueprintResearchTableScreen.this.currentPage > 0) {
                        pGuiGraphics.blit(BlueprintResearchTableScreen.Companion.TEXTURE, this.getX(), this.getY(), 207, 187, 25, 8)
                     }
                  }
               }
            }
         }
      }
   }
}
