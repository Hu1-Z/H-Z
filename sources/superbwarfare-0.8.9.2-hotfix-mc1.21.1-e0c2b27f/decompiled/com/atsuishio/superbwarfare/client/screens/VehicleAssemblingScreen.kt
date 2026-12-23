package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.block.ContainerBlock
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.animation.AnimationCurves
import com.atsuishio.superbwarfare.client.animation.AnimationTimer
import com.atsuishio.superbwarfare.client.animation.ValueAnimator
import com.atsuishio.superbwarfare.client.screens.component.AssembleButton
import com.atsuishio.superbwarfare.client.screens.component.CategoryButton
import com.atsuishio.superbwarfare.client.screens.component.PageButton
import com.atsuishio.superbwarfare.client.screens.component.RecipeButton
import com.atsuishio.superbwarfare.client.screens.component.ScaleButton
import com.atsuishio.superbwarfare.compat.jei.JeiCompatHolder
import com.atsuishio.superbwarfare.compat.jei.SbwJEIPlugin
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModRecipes
import com.atsuishio.superbwarfare.inventory.menu.VehicleAssemblingMenu
import com.atsuishio.superbwarfare.network.message.send.AssembleVehicleMessage
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingIngredient
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe.Category
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.RenderDistanceHelper
import com.google.common.collect.Maps
import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.platform.Window
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.phys.Vec2
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Matrix4fStack
import org.joml.Quaternionfc

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nVehicleAssemblingScreen.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleAssemblingScreen.kt\ncom/atsuishio/superbwarfare/client/screens/VehicleAssemblingScreen\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,793:1\n37#2,2:794\n37#2,2:805\n37#2,2:816\n37#2,2:827\n739#3,9:796\n739#3,9:807\n739#3,9:818\n*S KotlinDebug\n*F\n+ 1 VehicleAssemblingScreen.kt\ncom/atsuishio/superbwarfare/client/screens/VehicleAssemblingScreen\n*L\n103#1:794,2\n694#1:805,2\n698#1:816,2\n699#1:827,2\n694#1:796,9\n697#1:807,9\n698#1:818,9\n*E\n"])
public class VehicleAssemblingScreen(pMenu: VehicleAssemblingMenu, pPlayerInventory: Inventory, pTitle: Component) : AbstractContainerScreen(
      pMenu, pPlayerInventory, pTitle
   ) {
   private final val recipes: MutableMap<Category?, MutableList<ResourceLocation?>?>
   private final var currentCategory: Category
   private final var currentRecipes: MutableList<ResourceLocation?>?
   private final var currentRecipe: RecipeHolder<VehicleAssemblingRecipe>?
   private final var materialCount: Int2IntArrayMap?
   private final var pageIndex: Int
   private final var entityNameCache: String
   private final var entityCache: Entity?
   private final val scaleAnimator: ValueAnimator<Float>
   private final val modelPosAnimator: ValueAnimator<Vec2>

   init {
      var var6: ResourceLocation
      run label16@{
         val var10001: LinkedHashMap = Maps.newLinkedHashMap()
         this.recipes = var10001
         this.currentCategory = VehicleAssemblingRecipe.Category.LAND
         this.currentRecipes = ArrayList<>()
         this.entityNameCache = ""
         var var4: AnimationTimer = ValueAnimator<>(300L, 50.0F).animation(AnimationCurves.EASE_OUT_EXPO)
         this.scaleAnimator = var4 as ValueAnimator<java.lang.Float>
         var4 = ValueAnimator<>(300L, Vec2(234.0F, 80.0F)).animation(AnimationCurves.EASE_OUT_EXPO)
         this.modelPosAnimator = var4 as ValueAnimator<Vec2>
         this.imageWidth = 356
         this.imageHeight = 181
         this.initRecipes()
         this.pageIndex = 0
         if (this.currentRecipes != null) {
            val var10002: java.util.List = this.currentRecipes
            if (!var10002.isEmpty()) {
               val var7: java.util.List = this.currentRecipes
               var6 = var7.get(0) as ResourceLocation
               return@label16
            }
         }

         var6 = null
      }

      this.currentRecipe = this.getRecipeById(var6)
      this.calculateMaterialCount(this.currentRecipe)
   }

   protected open fun init() {
      super.init()
      this.initRecipes()
      this.clearWidgets()
      val posX: Int = (this.width - this.imageWidth) / 2
      val posY: Int = (this.height - this.imageHeight) / 2
      this.addCategoryButtons(posX, (this.height - this.imageHeight) / 2)
      this.addRecipeButtons(posX, posY)
      this.addPageButtons(posX, posY)
      this.addAssembleButton(posX, posY)
      this.addScaleButtons(posX, posY)
   }

   public fun initRecipes() {
      this.recipes.clear()
      val var10000: ClientLevel = clientLevel
      if (var10000 != null) {
         for (recipe in var10000.getRecipeManager().getAllRecipesFor(ModRecipes.VEHICLE_ASSEMBLING_TYPE.get() as RecipeType)) {
            val var6: Any = this.recipes.computeIfAbsent((recipe.value() as VehicleAssemblingRecipe).category, { p0: Any ->
               `$tmp0`(p0) as java.util.List
            })
            (var6 as java.util.List).add(recipe.id())
         }

         this.currentRecipes = this.recipes.get(this.currentCategory)
      }
   }

   public fun addCategoryButtons(posX: Int, posY: Int) {
      val var3: Array<VehicleAssemblingRecipe.Category> = (VehicleAssemblingRecipe.Category.getEntries() as java.util.Collection).toArray(arrayOfNulls(0))
      var var9: Int = 0

      for (var10 in var3.length..var9) {
         val category: VehicleAssemblingRecipe.Category = var3[var9]
         val button: CategoryButton = CategoryButton(posX, posY + 21 + var9 * 23, var3[var9], { var2: Button ->
            var var3: ResourceLocation
            run label16@{
               `this$0`.currentCategory = `$category`
               `this$0`.currentRecipes = `this$0`.recipes.get(`$category`)
               if (`this$0`.currentRecipes != null) {
                  val var10002: java.util.List = `this$0`.currentRecipes
                  if (!var10002.isEmpty()) {
                     val var4: java.util.List = `this$0`.currentRecipes
                     var3 = var4.get(0) as ResourceLocation
                     return@label16
                  }
               }

               var3 = null
            }

            `this$0`.currentRecipe = `this$0`.getRecipeById(var3)
            `this$0`.pageIndex = 0
            `this$0`.calculateMaterialCount(`this$0`.currentRecipe)
            `this$0`.init()
         })
         if (this.currentCategory === category) {
            button.setSelected(true)
         }

         this.addRenderableWidget(button as GuiEventListener)
      }
   }

   public open fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      this.renderBackground(guiGraphics, mouseX, mouseY, partialTick)
      super.render(guiGraphics, mouseX, mouseY, partialTick)
      this.renderTooltip(guiGraphics, mouseX, mouseY)
      val currentRecipe: RecipeHolder = this.currentRecipe
      if (this.currentRecipe != null) {
         this.renderModel(this.currentRecipe, guiGraphics)
         this.renderRecipeInfo(currentRecipe, guiGraphics, mouseX, mouseY)
         guiGraphics.drawString(
            this.font,
            Component.translatable(
               "container.superbwarfare.vehicle_assembling_table.count",
               arrayOf((currentRecipe.value() as VehicleAssemblingRecipe).result.getResult().getCount())
            ) as Component,
            this.leftPos + 214,
            this.topPos + 164,
            5592405,
            false
         )
      }

      if (this.currentRecipes != null && !this.currentRecipes.isEmpty()) {
         this.renderIngredients(guiGraphics, mouseX, mouseY)
      }

      this.renderables.stream().filter({ p0: Any ->
         `$tmp0`(p0)
      }).forEach({ p0: Any ->
         `$tmp0`(p0)
      })
   }

   protected open fun renderBg(pGuiGraphics: GuiGraphics, pPartialTick: Float, pMouseX: Int, pMouseY: Int) {
      pGuiGraphics.blit(
         TEXTURE, (this.width - this.imageWidth) / 2, (this.height - this.imageHeight) / 2, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 356, 356
      )
   }

   protected open fun renderLabels(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int) {
   }

   private fun getRecipeById(recipeId: ResourceLocation?): RecipeHolder<VehicleAssemblingRecipe>? {
      if (recipeId == null) {
         return null
      } else {
         val level: ClientLevel = clientLevel
         if (level != null) {
            val var10000: RecipeHolder = level.getRecipeManager().byKey(recipeId).orElse(null) as RecipeHolder
            if (var10000 == null) {
               return null
            }

            if (var10000.value() is VehicleAssemblingRecipe) {
               return var10000
            }
         }

         return null
      }
   }

   public fun calculateMaterialCount(holder: RecipeHolder<VehicleAssemblingRecipe>?) {
      val player: LocalPlayer = Minecraft.getInstance().player
      if (player != null && holder != null) {
         val ingredients: java.util.List = (holder.value() as VehicleAssemblingRecipe).inputs
         val size: Int = ingredients.size()
         this.materialCount = Int2IntArrayMap(size)

         repeat(size) { i ->
            val ingredient: VehicleAssemblingIngredient = ingredients.get(i) as VehicleAssemblingIngredient
            var count: Int = 0
            val var10000: java.util.Iterator = player.getInventory().items.iterator()
            val var9: java.util.Iterator = var10000

            while (var9.hasNext()) {
               val stack: ItemStack = var9.next() as ItemStack
               if (!stack.isEmpty() && ingredient.ingredient.test(stack)) {
                  count += stack.getCount()
               }
            }

            val var11: Int2IntArrayMap = this.materialCount
            var11.put(i, count)
         }
      }
   }

   public fun addRecipeButtons(posX: Int, posY: Int) {
      val currentRecipes: java.util.List = this.currentRecipes
      if (this.currentRecipes as java.util.Collection != null && !this.currentRecipes.isEmpty()) {
         repeat(8) { var9 ->
            val index: Int = var9 + this.pageIndex * 9
            if (var9 + this.pageIndex * 9 >= currentRecipes.size()) {
               break
            }

            val var10000: RecipeHolder = this.getRecipeById(currentRecipes.get(index) as ResourceLocation)
            if (var10000 == null) {
               break
            }

            val button: RecipeButton = this.addRenderableWidget(
               RecipeButton(posX + 26, posY + 21 + var9 * 17, (var10000.value() as VehicleAssemblingRecipe).result.getResult(), { var2: Button ->
                  `this$0`.currentRecipe = `$recipe`
                  `this$0`.calculateMaterialCount(`$recipe`)
                  `this$0`.init()
               }) as GuiEventListener
            ) as RecipeButton
            if (var10000 == this.currentRecipe) {
               button.setSelected(true)
            }
         }
      }
   }

   private fun renderIngredients(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
      if (this.currentRecipe != null) {
         val var10000: VehicleAssemblingRecipe = this.currentRecipe.value() as VehicleAssemblingRecipe
         if (var10000 != null && var10000.inputs != null) {
            val inputs: java.util.List = var10000.inputs
            val x: Int = (this.width - this.imageWidth) / 2
            val y: Int = (this.height - this.imageHeight) / 2

            repeat(2) { i ->
               repeat(3) { j ->
                  val index: Int = i * 4 + j
                  if (i * 4 + j >= inputs.size()) {
                     return
                  }

                  val posX: Int = x + 215 + j * 34
                  val posY: Int = y + 118 + i * 14
                  val input: VehicleAssemblingIngredient = inputs.get(index) as VehicleAssemblingIngredient
                  val items: Array<ItemStack> = input.ingredient.getItems()
                  if (items.length != 0) {
                     val itemIndex: Int = (int)(System.currentTimeMillis() / 1000L) % items.length
                     val var26: ItemStack = items[itemIndex]
                     val pose: PoseStack = guiGraphics.pose()
                     pose.pushPose()
                     pose.scale(0.8F, 0.8F, 1.0F)
                     guiGraphics.renderFakeItem(var26, (int)((float)posX * 1.25F), (int)((float)posY * 1.25F))
                     pose.popPose()
                     if (mouseX >= posX && mouseY >= posY && mouseX < posX + 12.8F && mouseY < posY + 12.8F) {
                        guiGraphics.renderTooltip(this.font, var26, mouseX, mouseY)
                     }

                     pose.pushPose()
                     pose.scale(0.5F, 0.5F, 1.0F)
                     pose.translate(0.0F, 0.0F, 200.0F)
                     val count: Int = input.count
                     val player: LocalPlayer = localPlayer
                     if (player != null && player.isCreative()) {
                        guiGraphics.drawString(this.font, Component.literal("$count/∞") as Component, (posX + 14) * 2, (posY + 8) * 2, 2896193, false)
                     } else {
                        var hasCount: Int = 0
                        val materialCount: Int2IntArrayMap = this.materialCount
                        if (this.materialCount != null && index < this.materialCount.size()) {
                           hasCount = materialCount.get(index)
                        }

                        val color: Int = if (hasCount >= count) 2896193 else 16010593
                        val var27: MutableComponent = Component.literal("$count/$hasCount")
                        guiGraphics.drawString(this.font, var27 as Component, (posX + 14) * 2, (posY + 8) * 2, color, false)
                     }

                     pose.popPose()
                  }
               }
            }

            return
         }
      }
   }

   public open fun mouseDragged(pMouseX: Double, pMouseY: Double, pButton: Int, pDragX: Double, pDragY: Double): Boolean {
      if (pMouseX >= this.leftPos + 114 && pMouseX <= this.leftPos + 354 && pMouseY >= this.topPos && pMouseY <= this.topPos + 99) {
         val newVec: Vec2 = this.modelPosAnimator.newValue()
         this.modelPosAnimator
            .update(Vec2((float)Mth.clamp((double)newVec.x + pDragX, 34.0, 434.0), (float)Mth.clamp((double)newVec.y + pDragY, -70.0, 230.0)))
            return true
      } else {
         return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY)
      }
   }

   public open fun mouseScrolled(pMouseX: Double, pMouseY: Double, scrollX: Double, scrollY: Double): Boolean {
      if (pMouseX >= this.leftPos + 26 && pMouseX <= this.leftPos + 106 && pMouseY >= this.topPos + 21 && pMouseY <= this.topPos + 175) {
         if (scrollY > 0.0) {
            this.pageIndex = Math.max(0, this.pageIndex - 1)
         } else if (this.currentRecipes != null) {
            val var10000: java.util.List = this.currentRecipes
            if (!var10000.isEmpty()) {
               val var10001: java.util.List = this.currentRecipes
               this.pageIndex = Math.min((var10001.size() - 1) / 9, this.pageIndex + 1)
            }
         }

         this.init()
         return true
      } else if (pMouseX >= this.leftPos + 114 && pMouseX <= this.leftPos + 354 && pMouseY >= this.topPos && pMouseY <= this.topPos + 99) {
         var targetScale: Float = 0.0F
         if (scrollY > 0.0) {
            targetScale = Math.min(
               this.scaleAnimator.lerp(this.scaleAnimator.oldValue().floatValue(), this.scaleAnimator.newValue().floatValue(), System.currentTimeMillis())
                  + (float)20,
               200.0F
            )
         } else {
            targetScale = Math.max(
               this.scaleAnimator.lerp(this.scaleAnimator.oldValue().floatValue(), this.scaleAnimator.newValue().floatValue(), System.currentTimeMillis())
                  - (float)20,
               10.0F
            )
         }

         this.scaleAnimator.update(targetScale)
         this.scaleAnimator.beginForward(System.currentTimeMillis())
         return true
      } else {
         return super.mouseScrolled(pMouseX, pMouseY, scrollX, scrollY)
      }
   }

   public open fun mouseClicked(pMouseX: Double, pMouseY: Double, pButton: Int): Boolean {
      val list: java.util.List = this.getIngredientAreas()
      if (!list.isEmpty()
         && pMouseX >= this.leftPos + 214
         && pMouseY >= this.topPos + 117
         && pMouseX <= this.leftPos + 350
         && pMouseY <= this.topPos + 160
         && JeiCompatHolder.hasJEI()) {
         val ingredientArea: Optional = list.stream().filter({ p0: Any ->
            `$tmp0`(p0)
         }).findFirst()
         if (ingredientArea.isPresent()) {
            val var10000: Ingredient = (ingredientArea.get() as VehicleAssemblingScreen.IngredientArea).ingredient
            val items: Array<ItemStack> = var10000.getItems()
            val itemIndex: Int = (int)(System.currentTimeMillis() / 1000L) % items.length
            val var10: SbwJEIPlugin.Companion = SbwJEIPlugin.Companion
            val var10001: ItemStack = items[itemIndex]
            var10.showRecipes(var10001)
            return true
         }
      }

      return super.mouseClicked(pMouseX, pMouseY, pButton)
   }

   public fun addPageButtons(posX: Int, posY: Int) {
      val left: PageButton = this.addRenderableWidget(PageButton(posX + 95, posY - 1, true, { var1: Button ->
         `this$0`.pageIndex = Math.max(0, `this$0`.pageIndex - 1)
         `this$0`.init()
      }) as GuiEventListener) as PageButton
      val currentRecipes: java.util.List = this.currentRecipes
      val right: PageButton = this.addRenderableWidget(PageButton(posX + 103, posY - 1, false, { var2: Button ->
         if (`$currentRecipes` != null && !`$currentRecipes`.isEmpty()) {
            `this$0`.pageIndex = Math.min((`$currentRecipes`.size() - 1) / 9, `this$0`.pageIndex + 1)
            `this$0`.init()
         }
      }) as GuiEventListener) as PageButton
      if (currentRecipes != null && !currentRecipes.isEmpty()) {
         left.active = this.pageIndex > 0
         right.active = this.pageIndex < (currentRecipes.size() - 1) / 9
      } else {
         left.active = false
         right.active = false
      }
   }

   public fun addAssembleButton(posX: Int, posY: Int) {
      this.addRenderableWidget(AssembleButton(posX + 295, posY + 163, lambda_12@{ var3: Button ->
         if (`$currentRecipe` != null && `$materialCount` != null) {
            val inputs: java.util.List = (`$currentRecipe`.value() as VehicleAssemblingRecipe).inputs
            val size: Int = inputs.size()

            repeat(size) { i ->
               if (i >= `$materialCount`.size()) {
                  return@lambda_12
               }

               val hasCount: Int = `$materialCount`.get(i)
               val needCount: Int = (inputs.get(i) as VehicleAssemblingIngredient).count
               val player: LocalPlayer = localPlayer
               if (hasCount < needCount && (player == null || !player.isCreative())) {
                  return@lambda_12
               }
            }

            val var10002: RecipeHolder = `this$0`.currentRecipe
            val var11: ResourceLocation = var10002.id()
            MinecraftUtil.sendPacketToServer(AssembleVehicleMessage(var11, (`this$0`.menu as VehicleAssemblingMenu).containerId))
         }
      }) as GuiEventListener)
   }

   public fun finishAssembling() {
      if (this.currentRecipe != null) {
         this.calculateMaterialCount(this.currentRecipe)
      }

      this.init()
   }

   public fun addScaleButtons(posX: Int, posY: Int) {
      this.addRenderableWidget(ScaleButton(posX + 324, posY + 90, 149, 182, { var1: Button ->
         val time: Long = System.currentTimeMillis()
         `this$0`.scaleAnimator.update(50.0F)
         `this$0`.scaleAnimator.beginForward(time)
         `this$0`.modelPosAnimator.update(Vec2(234.0F, 80.0F))
         `this$0`.modelPosAnimator.beginForward(time)
      }) as GuiEventListener)
      this.addRenderableWidget(
         ScaleButton(
            posX + 334,
            posY + 90,
            159,
            182,
            { var1: Button ->
               `this$0`.scaleAnimator
                  .update(
                     Math.max(
                        `this$0`.scaleAnimator
                              .lerp(`this$0`.scaleAnimator.oldValue().floatValue(), `this$0`.scaleAnimator.newValue().floatValue(), System.currentTimeMillis())
                           - (float)20,
                        10.0F
                     )
                  )
                  `this$0`.scaleAnimator.beginForward(System.currentTimeMillis())
            }
         ) as GuiEventListener
      )
      this.addRenderableWidget(
         ScaleButton(
            posX + 344,
            posY + 90,
            169,
            182,
            { var1: Button ->
               `this$0`.scaleAnimator
                  .update(
                     Math.min(
                        `this$0`.scaleAnimator
                              .lerp(`this$0`.scaleAnimator.oldValue().floatValue(), `this$0`.scaleAnimator.newValue().floatValue(), System.currentTimeMillis())
                           + (float)20,
                        200.0F
                     )
                  )
                  `this$0`.scaleAnimator.beginForward(System.currentTimeMillis())
            }
         ) as GuiEventListener
      )
   }

   public fun renderModel(holder: RecipeHolder<VehicleAssemblingRecipe>, guiGraphics: GuiGraphics) {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level != null) {
         val level: ClientLevel = mc.level
         RenderDistanceHelper.markGuiRenderTimestamp()
         val stack: ItemStack = (holder.value() as VehicleAssemblingRecipe).result.getResult()
         var renderEntity: Entity = null
         if (stack.is(ModItems.CONTAINER.get() as Item)) {
            val data: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
            val tag: CompoundTag = if (data != null) data.copyTag() else null
            if (tag != null && tag.contains("EntityType")) {
               val key: java.lang.String = tag.getString("EntityType")
               if (this.entityNameCache == key && this.entityCache != null) {
                  renderEntity = this.entityCache
               } else {
                  renderEntity = EntityType.byString(key).map({ p0: Any ->
                     `$tmp0`(p0) as Entity
                  }).orElse(null)
                  if (renderEntity != null) {
                     this.entityNameCache = key
                     this.entityCache = renderEntity
                     this.scaleAnimator.update(50.0F)
                     this.modelPosAnimator.update(Vec2(234.0F, 80.0F))
                  }
               }
            }
         }

         if (renderEntity == null) {
            this.renderDefaultItemModel(stack)
         } else {
            this.renderEntityModel(guiGraphics, renderEntity)
         }
      }
   }

   private fun renderDefaultItemModel(stack: ItemStack) {
      val window: Window = Minecraft.getInstance().getWindow()
      val windowGuiScale: Double = window.getGuiScale()
      RenderSystem.enableScissor(
         (int)((double)(this.leftPos + 114) * windowGuiScale),
         (int)((double)window.getHeight() - (double)(this.topPos + 99) * windowGuiScale),
         (int)((double)240 * windowGuiScale),
         (int)((double)99 * windowGuiScale)
      )
      Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).setFilter(false, false)
      RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS)
      RenderSystem.enableBlend()
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA)
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      val posestack: Matrix4fStack = RenderSystem.getModelViewStack()
      posestack.pushMatrix()
      val oldVec: Vec2 = this.modelPosAnimator.oldValue()
      val newVec: Vec2 = this.modelPosAnimator.newValue()
      posestack.translate(
         (float)this.leftPos + this.modelPosAnimator.lerp(oldVec.x, newVec.x, System.currentTimeMillis()),
         (float)this.topPos + this.modelPosAnimator.lerp(oldVec.y, newVec.y, System.currentTimeMillis()) - (float)20,
         200.0F
      )
      posestack.translate(8.0F, 8.0F, 0.0F)
      posestack.scale(1.0F, -1.0F, 1.0F)
      val currentScale: Float = this.scaleAnimator
         .lerp(this.scaleAnimator.oldValue().floatValue(), this.scaleAnimator.newValue().floatValue(), System.currentTimeMillis())
         posestack.scale(currentScale, currentScale, currentScale)
      val rot: Float = (float)(System.currentTimeMillis() % (int)(8.0F * 1000.0F)) * (360.0F / (8.0F * 1000.0F))
      posestack.rotate(Axis.XP.rotationDegrees(15.0F) as Quaternionfc)
      posestack.rotate(Axis.YP.rotationDegrees(rot) as Quaternionfc)
      RenderSystem.applyModelViewMatrix()
      val tmpPose: PoseStack = PoseStack()
      val bufferSource: BufferSource = Minecraft.getInstance().renderBuffers().bufferSource()
      Lighting.setupForFlatItems()
      Minecraft.getInstance()
         .getItemRenderer()
         .renderStatic(stack, ItemDisplayContext.FIXED, 15728880, OverlayTexture.NO_OVERLAY, tmpPose, bufferSource as MultiBufferSource, null, 0)
         bufferSource.endBatch()
      RenderSystem.enableDepthTest()
      Lighting.setupFor3DItems()
      posestack.popMatrix()
      RenderSystem.applyModelViewMatrix()
      RenderSystem.disableScissor()
   }

   private fun renderEntityModel(guiGraphics: GuiGraphics, renderEntity: Entity?) {
      if (renderEntity != null) {
         val posestack: PoseStack = guiGraphics.pose()
         val window: Window = Minecraft.getInstance().getWindow()
         val windowGuiScale: Double = window.getGuiScale()
         RenderSystem.enableScissor(
            (int)((double)(this.leftPos + 114) * windowGuiScale),
            (int)((double)window.getHeight() - (double)(this.topPos + 99) * windowGuiScale),
            (int)((double)240 * windowGuiScale),
            (int)((double)99 * windowGuiScale)
         )
         posestack.pushPose()
         val oldVec: Vec2 = this.modelPosAnimator.oldValue()
         val newVec: Vec2 = this.modelPosAnimator.newValue()
         posestack.translate(
            (float)this.leftPos + this.modelPosAnimator.lerp(oldVec.x, newVec.x, System.currentTimeMillis()),
            (float)this.topPos + this.modelPosAnimator.lerp(oldVec.y, newVec.y, System.currentTimeMillis()),
            50.0F
         )
         val currentScale: Float = this.scaleAnimator
            .lerp(this.scaleAnimator.oldValue().floatValue(), this.scaleAnimator.newValue().floatValue(), System.currentTimeMillis())
            posestack.scale(currentScale, currentScale, -currentScale)
         val resizeScale: Float = 1.0F / Math.max((float)renderEntity.getBoundingBox().getSize(), 1.25F)
         posestack.scale(resizeScale, resizeScale, resizeScale)
         Lighting.setupForEntityInInventory()
         val entityrenderdispatcher: EntityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher()
         val rot: Float = (float)(System.currentTimeMillis() % (int)(12.0F * 1000.0F)) * (360.0F / (12.0F * 1000.0F))
         posestack.mulPose(Axis.XP.rotationDegrees(195.0F))
         posestack.mulPose(Axis.YP.rotationDegrees(rot))
         entityrenderdispatcher.setRenderShadow(false)
         entityrenderdispatcher.render(renderEntity, 0.0, 0.0, 0.0, 0.0F, 1.0F, posestack, guiGraphics.bufferSource() as MultiBufferSource, 15728880)
         guiGraphics.flush()
         entityrenderdispatcher.setRenderShadow(true)
         posestack.popPose()
         Lighting.setupFor3DItems()
         RenderSystem.disableScissor()
      }
   }

   public fun renderRecipeInfo(holder: RecipeHolder<VehicleAssemblingRecipe>, guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
      val stack: ItemStack = (holder.value() as VehicleAssemblingRecipe).result.getResult()
      var renderItemName: Boolean = true
      if (stack.is(ModItems.CONTAINER.get() as Item)) {
         val pose: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
         val modName: CompoundTag = if (pose != null) pose.copyTag() else null
         if (modName != null && modName.contains("EntityType")) {
            val modInfo: java.lang.String = modName.getString("EntityType")
            if (EntityType.byString(modInfo).orElse(null) as EntityType != null) {
               this.renderContainerInfo(modInfo, guiGraphics, mouseX, mouseY)
               renderItemName = false
            }
         }
      }

      val var11: PoseStack = guiGraphics.pose()
      var11.pushPose()
      var11.scale(0.75F, 0.75F, 1.0F)
      if (renderItemName) {
         RenderHelper.renderScrollingString(
            guiGraphics,
            this.font,
            Component.empty().append(stack.getHoverName()).withStyle(ChatFormatting.UNDERLINE).withStyle(ChatFormatting.YELLOW) as Component,
            0.75F,
            (int)((float)(this.leftPos + 122) / 0.75F),
            (int)((float)(this.topPos + 119) / 0.75F),
            (int)((float)(this.leftPos + 198) / 0.75F),
            (int)((float)(this.topPos + 130) / 0.75F),
            16777215
         )
      }

      RenderHelper.renderScrollingString(
         guiGraphics,
         this.font,
         Component.translatable(
            "container.superbwarfare.mod_info",
            arrayOf(
               Component.translatableWithFallback("info.${holder.id().getNamespace()}.mod_id", holder.id().getNamespace())
                  .withStyle(ChatFormatting.ITALIC)
                  .withStyle(ChatFormatting.AQUA)
            )
         ) as Component,
         0.75F,
         (int)((float)(this.leftPos + 122) / 0.75F),
         (int)((float)(this.topPos + 167) / 0.75F),
         (int)((float)(this.leftPos + 198) / 0.75F),
         (int)((float)(this.topPos + 178) / 0.75F),
         16777215
      )
      var11.popPose()
   }

   private fun renderContainerInfo(typeName: String, guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
      val pose: PoseStack = guiGraphics.pose()
      var var10000: java.lang.String = ContainerBlock.Companion.getEntityTranslationKey(typeName)
      if (var10000 != null) {
         run label115@{
            val var14: java.util.List = Regex(":").split(typeName, 0)
            if (!var14.isEmpty()) {
               val var26: java.util.ListIterator = var14.listIterator(var14.size())

               while (var26.hasPrevious()) {
                  if ((var26.previous() as java.lang.String).length() != 0) {
                     var47 = CollectionsKt.take(var14, var26.nextIndex() + 1)
                     return@label115
                  }
               }
            }

            var47 = CollectionsKt.emptyList()
         }

         if (var47.toArray(arrayOfNulls(0)).length >= 2) {
            run label120@{
               val var20: java.util.List = Regex(":").split(typeName, 0)
               if (!var20.isEmpty()) {
                  val var36: java.util.ListIterator = var20.listIterator(var20.size())

                  while (var36.hasPrevious()) {
                     if ((var36.previous() as java.lang.String).length() != 0) {
                        var48 = CollectionsKt.take(var20, var36.nextIndex() + 1)
                        return@label120
                     }
                  }
               }

               var48 = CollectionsKt.emptyList()
            }

            run label125@{
               var10000 = var48.toArray(arrayOfNulls(0))[0]
               val var23: java.util.List = Regex(":").split(typeName, 0)
               if (!var23.isEmpty()) {
                  val var39: java.util.ListIterator = var23.listIterator(var23.size())

                  while (var39.hasPrevious()) {
                     if ((var39.previous() as java.lang.String).length() != 0) {
                        var50 = CollectionsKt.take(var23, var39.nextIndex() + 1)
                        return@label125
                     }
                  }
               }

               var50 = CollectionsKt.emptyList()
            }

            val var16: MutableComponent = Component.translatableWithFallback(
               "info.$var10000.${var50.toArray(arrayOfNulls(0))[1]}", Component.translatable("info.superbwarfare.no_info").getString()
            )
            val var25: java.util.List = this.font.split(FormattedText.of(var16.getString()), 100)
            pose.pushPose()
            pose.scale(0.75F, 0.75F, 1.0F)
            RenderHelper.renderScrollingString(
               guiGraphics,
               this.font,
               Component.translatable(var10000).withStyle(ChatFormatting.UNDERLINE).withStyle(ChatFormatting.YELLOW) as Component,
               0.75F,
               (int)((float)(this.leftPos + 122) / 0.75F),
               (int)((float)(this.topPos + 119) / 0.75F),
               (int)((float)(this.leftPos + 198) / 0.75F),
               (int)((float)(this.topPos + 130) / 0.75F),
               16777215
            )
            guiGraphics.enableScissor(this.leftPos + 120, this.topPos + 129, this.leftPos + 198, this.topPos + 165)
            var var41: Int = 0

            for (var44 in var25.size()..var41) {
               guiGraphics.drawString(
                  this.font,
                  if (var41 > 3) Component.literal("...").getVisualOrderText() else var25.get(var41) as FormattedCharSequence,
                  (int)((float)(this.leftPos + 122) / 0.75F),
                  (int)(((float)(this.topPos + 129) + (float)var41 * 7.5F) / 0.75F),
                  2896193,
                  false
               )
            }

            guiGraphics.disableScissor()
            pose.popPose()
            if (mouseX >= this.leftPos + 120 && mouseX <= this.leftPos + 200 && mouseY >= this.topPos + 117 && mouseY <= this.topPos + 175) {
               guiGraphics.renderTooltip(this.font, this.font.split(FormattedText.of(var16.getString()), 200), mouseX, mouseY)
            }
         }
      }
   }

   public fun getCurrentRecipe(): VehicleAssemblingRecipe? {
      return if (this.currentRecipe != null) this.currentRecipe.value() as VehicleAssemblingRecipe else null
   }

   public fun getIngredientAreas(): MutableList<com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen.IngredientArea> {
      val areas: java.util.List = ArrayList()
      if (this.currentRecipe != null) {
         val inputs: java.util.List = (this.currentRecipe.value() as VehicleAssemblingRecipe).inputs

         repeat(2) { i ->
            repeat(3) { j ->
               val index: Int = i * 4 + j
               if (i * 4 + j >= inputs.size()) {
                  return areas
               }

               val ingredient: Ingredient = (inputs.get(index) as VehicleAssemblingIngredient).ingredient
               if (ingredient.getItems().length != 0) {
                  areas.add(
                     VehicleAssemblingScreen.IngredientArea(ingredient, (double)(this.leftPos + 215 + j * 34), (double)(this.topPos + 118 + i * 14), 12.8, 12.8)
                  )
               }
            }
         }
      }

      return areas
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public const val IMAGE_SIZE: Int = 356
      public const val PAGE_SIZE: Int = 9
      public const val DEFAULT_MODEL_SCALE: Float = 50.0F
      public const val MIN_MODEL_SCALE: Float = 10.0F
      public const val MAX_MODEL_SCALE: Float = 200.0F
      public const val DEFAULT_MODEL_X: Int = 234
      public const val DEFAULT_MODEL_Y: Int = 80
   }

   @JvmRecord
   public data class IngredientArea(ingredient: Ingredient?, x: Double, y: Double, width: Double, height: Double) : Record {
      public final val ingredient: Ingredient?
      public final val x: Double
      public final val y: Double
      public final val width: Double
      public final val height: Double

      init {
         this.ingredient = ingredient
         this.x = x
         this.y = y
         this.width = width
         this.height = height
      }

      public fun contains(mouseX: Double, mouseY: Double): Boolean {
         return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height
      }

      public operator fun component1(): Ingredient? {
         return this.ingredient
      }

      public operator fun component2(): Double {
         return this.x
      }

      public operator fun component3(): Double {
         return this.y
      }

      public operator fun component4(): Double {
         return this.width
      }

      public operator fun component5(): Double {
         return this.height
      }

      public fun copy(
         ingredient: Ingredient? = this.ingredient,
         x: Double = this.x,
         y: Double = this.y,
         width: Double = this.width,
         height: Double = this.height
      ): com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen.IngredientArea {
         return VehicleAssemblingScreen.IngredientArea(ingredient, x, y, width, height)
      }

      public override fun toString(): String {
         return "IngredientArea(ingredient=${this.ingredient}, x=${this.x}, y=${this.y}, width=${this.width}, height=${this.height})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           ((if (this.ingredient == null) 0 else this.ingredient.hashCode()) * 31 + java.lang.Double.hashCode(this.x)) * 31
                              + java.lang.Double.hashCode(this.y)
                        )
                        * 31
                     + java.lang.Double.hashCode(this.width)
               )
               * 31
            + java.lang.Double.hashCode(this.height)
         }

      public override operator fun equals(other: Any?): Boolean {
         label46@
         if (this === other) {
            return true
         } else {
            return other is VehicleAssemblingScreen.IngredientArea
               && this.ingredient == (other as VehicleAssemblingScreen.IngredientArea).ingredient
               && java.lang.Double.compare(this.x, (other as VehicleAssemblingScreen.IngredientArea).x) == 0
               && java.lang.Double.compare(this.y, (other as VehicleAssemblingScreen.IngredientArea).y) == 0
               && java.lang.Double.compare(this.width, (other as VehicleAssemblingScreen.IngredientArea).width) == 0
               && java.lang.Double.compare(this.height, (other as VehicleAssemblingScreen.IngredientArea).height) == 0
            }
      }
   }
}
