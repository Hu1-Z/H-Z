package com.moulberry.axiom.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.core_rendering.AxiomBufferUsage;
import com.moulberry.axiom.core_rendering.AxiomDrawBuffer;
import com.moulberry.axiom.core_rendering.AxiomGpuTexture;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.StringProperty;
import com.moulberry.axiom.displayentity.DisplayEntityObject;
import com.moulberry.axiom.displayentity.ItemList;
import com.moulberry.axiom.editor.BlockList;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.render.BlockRenderCache;
import com.moulberry.axiom.render.VertexConsumerProvider;
import com.moulberry.axiom.utils.ColourUtils;
import com.moulberry.axiom.utils.IntWrapper;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import com.moulberry.axiom.utils.StringUtils;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.class_1661;
import net.minecraft.class_1767;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2746;
import net.minecraft.class_2754;
import net.minecraft.class_2758;
import net.minecraft.class_2769;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_3532;
import net.minecraft.class_3542;
import net.minecraft.class_357;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_4590;
import net.minecraft.class_5244;
import net.minecraft.class_5676;
import net.minecraft.class_6382;
import net.minecraft.class_746;
import net.minecraft.class_7529;
import net.minecraft.class_8016;
import net.minecraft.class_8104;
import net.minecraft.class_811;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_5676.class_5677;
import net.minecraft.class_8113.class_8114;
import net.minecraft.class_8113.class_8123.class_8124;
import org.apache.commons.lang3.text.WordUtils;
import org.joml.Matrix4f;

public class CreateDisplayEntityScreen extends class_437 {
   private static final class_2960 SCROLLER_SPRITE = class_2960.method_60654("container/creative_inventory/scroller");
   private static final class_2960 SCROLLER_DISABLED_SPRITE = class_2960.method_60654("container/creative_inventory/scroller_disabled");
   private static final class_2960[] UNSELECTED_TOP_TABS = new class_2960[]{
      class_2960.method_60654("container/creative_inventory/tab_top_unselected_1"),
      class_2960.method_60654("container/creative_inventory/tab_top_unselected_2"),
      class_2960.method_60654("container/creative_inventory/tab_top_unselected_3")
   };
   private static final class_2960[] SELECTED_TOP_TABS = new class_2960[]{
      class_2960.method_60654("container/creative_inventory/tab_top_selected_1"),
      class_2960.method_60654("container/creative_inventory/tab_top_selected_2"),
      class_2960.method_60654("container/creative_inventory/tab_top_selected_3")
   };
   private static final int SCROLLER_SIZE = 15;
   private static final class_2960 BACKGROUND = class_2960.method_60654("axiom:background");
   private static final class_2960 SELECT_ITEM = class_2960.method_60654("axiom:select_item");
   private static final class_2960 SELECT_BLOCK = class_2960.method_60654("axiom:select_block");
   private static final class_2960 SELECT_SPRITE_TOP = class_2960.method_60654("axiom:select_sprite_top");
   private static final class_2960 SELECT_SPRITE_MID = class_2960.method_60654("axiom:select_sprite_mid");
   private static final class_2960 SELECT_SPRITE_BOTTOM = class_2960.method_60654("axiom:select_sprite_bottom");
   private static final class_2960 FILTER_OFF = class_2960.method_60654("axiom:filter_off");
   private static final class_2960 SLOT = class_2960.method_60654("axiom:slot");
   private static final int SCREEN_TYPE_ITEM = 0;
   private static final int SCREEN_TYPE_BLOCK = 1;
   private static final int SCREEN_TYPE_TEXT = 2;
   private static final int SCREEN_TYPE_SPRITE = 3;
   private static final int SCREEN_TYPE_SELECT_ITEM = 4;
   private static final int SCREEN_TYPE_SELECT_BLOCK = 5;
   private static final int SCREEN_TYPE_SELECT_SPRITE = 6;
   private static final int SCREEN_TYPE_ADDITIONAL = 7;
   private int lastScreenType = 0;
   private int screenType = 0;
   private static final int HOVERED_ITEM_SLOT = 0;
   private static final int HOVERED_FILTER_CUSTOMMODELDATA_ITEMS = 1;
   private static final int HOVERED_SCROLLER = 2;
   private static final int HOVERED_ITEM_DISPLAY_TAB = 3;
   private static final int HOVERED_BLOCK_DISPLAY_TAB = 4;
   private static final int HOVERED_TEXT_DISPLAY_TAB = 5;
   private static final int HOVERED_SPRITE_DISPLAY_TAB = 6;
   private static final int HOVERED_BLOCK_SLOT = 7;
   private int hovered = -1;
   private class_342 searchBox = null;
   private float scrollOffset = 0.0F;
   private boolean scrolling = false;
   private boolean onlyCustomItems = false;
   private int leftPos;
   private int topPos;
   private int menuWidth;
   private int menuHeight;
   private List<List<CreateDisplayEntityScreen.AtlasButton>> atlasRows = null;
   private class_339 selectedAtlasButton = null;
   private class_1799 item = new class_1799(class_1802.field_20391);
   private class_811 itemDisplayContext = class_811.field_4315;
   private CustomBlockState blockState = (CustomBlockState)class_2246.field_10340.method_9564();
   private class_8124 textAlignment = class_8124.field_42450;
   private String jsonText = "";
   private boolean defaultBackground = false;
   private int backgroundColour = 1073741824;
   private boolean changedBackgroundColour = false;
   private int lineWidth = 200;
   private boolean seeThrough = false;
   private boolean shadow = false;
   private int textOpacity = 255;
   private class_8114 billboardConstraints = class_8114.field_42406;
   private class_4590 defaultItemDisplayTransformation = null;
   private class_8104 defaultItemDisplayBrightness = null;
   private boolean overrideBrightness = false;
   private int overrideBrightnessBlock = 0;
   private int overrideBrightnessSky = 0;
   private int glowColourOverride = -1;
   private float displayEntityHeight = 0.0F;
   private float displayEntityWidth = 0.0F;
   private int interpolationDuration = 0;
   private int teleportDuration = 0;
   private float shadowRadius = 0.0F;
   private float shadowStrength = 1.0F;
   private float viewRange = 1.0F;
   private boolean canSwitchType;
   private Consumer<DisplayEntityObject> callback;
   private boolean callbackOnClose;
   private static final class_811[] REORDERED_ITEM_DISPLAY_CONTEXT = new class_811[]{
      class_811.field_4315,
      class_811.field_4316,
      class_811.field_4317,
      class_811.field_4318,
      class_811.field_4319,
      class_811.field_4323,
      class_811.field_4320,
      class_811.field_4321,
      class_811.field_4322
   };
   private static final class_1799[] TAB_ITEM_STACKS = new class_1799[]{
      new class_1799(class_1802.field_8143), new class_1799(class_1802.field_20391), new class_1799(class_1802.field_8674)
   };

   public CreateDisplayEntityScreen(DisplayEntityObject editing, Consumer<DisplayEntityObject> callback, boolean callbackOnClose) {
      super(class_2561.method_43471("axiom.create_display_entity.title"));
      this.callbackOnClose = callbackOnClose;
      if (editing == null) {
         this.canSwitchType = true;
      } else {
         DisplayEntityObject.GenericDisplayEntityData genericData = editing.genericDisplayEntityData();
         this.billboardConstraints = genericData.billboardConstraints();
         this.overrideBrightness = genericData.overrideBrightness();
         this.overrideBrightnessBlock = genericData.overrideBrightnessBlock();
         this.overrideBrightnessSky = genericData.overrideBrightnessSky();
         this.glowColourOverride = genericData.glowColorOverride();
         this.displayEntityHeight = genericData.height();
         this.displayEntityWidth = genericData.width();
         this.interpolationDuration = genericData.interpolationDuration();
         this.teleportDuration = genericData.teleportDuration();
         this.shadowRadius = genericData.shadowRadius();
         this.shadowStrength = genericData.shadowStrength();
         this.viewRange = genericData.viewRange();
         if (editing instanceof DisplayEntityObject.DisplayEntityItemObject displayEntityItemObject) {
            this.canSwitchType = false;
            this.screenType = this.lastScreenType = 0;
            this.item = displayEntityItemObject.itemStack().method_7972();
            this.itemDisplayContext = displayEntityItemObject.itemDisplayContext();
         } else if (editing instanceof DisplayEntityObject.DisplayEntityBlockObject displayEntityBlockObject) {
            this.canSwitchType = false;
            this.screenType = this.lastScreenType = 1;
            this.blockState = (CustomBlockState)displayEntityBlockObject.blockState();
         } else {
            if (!(editing instanceof DisplayEntityObject.DisplayEntityTextObject displayEntityTextObject)) {
               throw new FaultyImplementationError();
            }

            this.canSwitchType = false;
            this.screenType = this.lastScreenType = 2;
            this.textAlignment = displayEntityTextObject.alignment();
            this.jsonText = displayEntityTextObject.text();
            this.defaultBackground = displayEntityTextObject.defaultBackground();
            this.backgroundColour = displayEntityTextObject.background();
            this.lineWidth = displayEntityTextObject.lineWidth();
            this.seeThrough = displayEntityTextObject.seeThrough();
            this.shadow = displayEntityTextObject.shadow();
            this.textOpacity = displayEntityTextObject.textOpacity() & 255;
         }
      }

      this.callback = callback;
   }

   protected void method_25426() {
      super.method_25426();
      this.searchBox = null;
      this.method_37067();
      switch (this.screenType) {
         case 0:
            this.initItem();
            break;
         case 1:
            this.initBlock();
            break;
         case 2:
            this.initText();
            break;
         case 3:
         case 6:
         default:
            throw new FaultyImplementationError();
         case 4:
            this.initSelectItem();
            break;
         case 5:
            this.initSelectBlock();
            break;
         case 7:
            this.initAdditional();
      }
   }

   private void initItem() {
      boolean hasDyeOptions = ItemStackDataHelper.canBeDyed(this.item);
      this.menuWidth = 195;
      this.menuHeight = 124;
      if (hasDyeOptions) {
         this.menuHeight += 32;
         this.menuHeight = this.menuHeight + (class_1767.values().length + 3) / 4 * 22;
      }

      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      int y = this.topPos + 36;
      class_5677<class_811> itemDisplayCycleButton = class_5676.method_32606(CreateDisplayEntityScreen::enumToComponent).method_32619(this.itemDisplayContext);
      this.method_37063(
         itemDisplayCycleButton.method_32624(REORDERED_ITEM_DISPLAY_CONTEXT)
            .method_32617(
               this.leftPos + 8,
               y,
               179,
               20,
               class_2561.method_43471("axiom.create_display_entity.item_display"),
               (button, value) -> this.itemDisplayContext = value
            )
      );
      if (hasDyeOptions) {
         int var14 = y + 22;
         class_2561 dyeColorComponent = class_2561.method_43471("axiom.create_display_entity.dye_color");
         this.method_37063(
            new CreateDisplayEntityScreen.BasicStringWidget(
               this.leftPos + 9,
               var14 + 1,
               0,
               0,
               dyeColorComponent.method_27661().method_27696(class_2583.field_24360.method_36139(-12566464)),
               this.field_22793
            )
         );
         y = var14 + 10;
         class_342 colourEditBox = new class_342(this.field_22793, this.leftPos + 8, y, 179, 20, dyeColorComponent);
         colourEditBox.method_1852(String.format("%06x", ItemStackDataHelper.getDyeColor(this.item) & 16777215));
         colourEditBox.method_1863(string -> {
            try {
               int newDyedColour = (int)(Long.parseLong(string, 16) & 16777215L);
               ItemStackDataHelper.setDyeColor(this.item, newDyedColour);
               colourEditBox.method_1868(-1);
            } catch (Exception e) {
               colourEditBox.method_1868(-65536);
            }
         });
         this.method_37063(colourEditBox);
         int index = 0;

         for (class_1767 dyeColor : class_1767.values()) {
            int xIndex = index % 4;
            if (xIndex == 0) {
               y += 22;
            }

            int x = this.leftPos + 8 + 45 * xIndex;
            String name = dyeColor.method_7792().replace("_", " ");
            name = WordUtils.capitalizeFully(name);
            this.method_37063(class_4185.method_46430(class_2561.method_43470(name), a -> {
               int rgb = dyeColor.method_7787();
               colourEditBox.method_1852(String.format("%06x", rgb & 16777215));
               colourEditBox.method_1868(-1);
               ItemStackDataHelper.setDyeColor(this.item, rgb);
            }).method_46434(x, y, 43, 20).method_46431());
            index++;
         }
      }

      this.initGenericEnd(y, 179);
   }

   private void initBlock() {
      this.menuWidth = 195;
      this.menuHeight = 102 + this.blockState.getProperties().size() * 22;
      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      int y = this.topPos + 14;

      for (final class_2769<?> property : this.blockState.getProperties()) {
         y += 22;
         Comparable<?> propertyValue = this.blockState.getProperty((class_2769<Comparable<?>>)property);
         final String propertyName = StringUtils.convertSnakeToWords(property.method_11899());
         if (property instanceof class_2754<?> enumProperty) {
            Collection<?> values = enumProperty.method_11898();
            class_5677<Object> cycleButton = class_5676.method_32606(CreateDisplayEntityScreen::enumToComponent).method_32619(propertyValue);
            this.method_37063(
               cycleButton.method_32624(values.toArray(new Object[0]))
                  .method_32617(
                     this.leftPos + 8,
                     y,
                     179,
                     20,
                     class_2561.method_43470(propertyName),
                     (button, value) -> this.blockState = this.blockState.setPropertyUnsafe(property, (Comparable<?>)value)
                  )
            );
         } else if (property instanceof StringProperty stringProperty) {
            Collection<String> values = stringProperty.method_11898();
            class_5677<String> cycleButton = class_5676.method_32606(CreateDisplayEntityScreen::stringToComponent).method_32619(propertyValue);
            this.method_37063(
               cycleButton.method_32624((String[])values.toArray(new String[0]))
                  .method_32617(
                     this.leftPos + 8,
                     y,
                     179,
                     20,
                     class_2561.method_43470(propertyName),
                     (button, value) -> this.blockState = this.blockState.setPropertyUnsafe(property, value)
                  )
            );
         } else if (property instanceof class_2758 integerProperty) {
            final int min = integerProperty.field_37655;
            final int max = integerProperty.field_37656;
            final IntWrapper current = new IntWrapper((Integer)propertyValue);
            this.method_37063(
               new class_357(
                  this.leftPos + 8, y, 179, 20, class_2561.method_43470(propertyName + ": " + current.value), (float)(current.value - min) / (max - min)
               ) {
                  protected void method_25346() {
                     this.method_25355(class_2561.method_43470(propertyName + ": " + current.value));
                  }

                  protected void method_25344() {
                     current.value = (int)(this.field_22753 * (max - min) + min);
                     CreateDisplayEntityScreen.this.blockState = CreateDisplayEntityScreen.this.blockState.setPropertyUnsafe(property, current.value);
                  }
               }
            );
         } else if (property instanceof class_2746) {
            class_5677<Boolean> cycleButton = class_5676.method_32606(CreateDisplayEntityScreen::booleanToComponent).method_32619(propertyValue);
            this.method_37063(
               cycleButton.method_32624(new Boolean[]{Boolean.TRUE, Boolean.FALSE})
                  .method_32617(
                     this.leftPos + 8,
                     y,
                     179,
                     20,
                     class_2561.method_43470(propertyName),
                     (button, value) -> this.blockState = this.blockState.setPropertyUnsafe(property, value)
                  )
            );
         }
      }

      this.initGenericEnd(y, 179);
   }

   private void initText() {
      if (this.canSwitchType && !this.changedBackgroundColour && this.backgroundColour == 0) {
         this.backgroundColour = 1073741824;
      }

      this.menuWidth = 320;
      this.menuHeight = 198;
      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      int itemWidth = 150;
      class_2561 name = class_2561.method_43471("axiom.create_display_entity.text");
      class_7529 textEditBox = new class_7529(this.field_22793, this.leftPos + 8, this.topPos + 19, itemWidth, 110, name, name);
      textEditBox.method_44400(this.jsonText);
      textEditBox.method_44401(string -> this.jsonText = string);
      this.method_37063(textEditBox);
      this.initGenericText();
   }

   private void initGenericText() {
      int itemWidth = 150;
      int x = this.leftPos + 8 + 160 - 6;
      int y = this.topPos + 19;
      class_2561 backgroundColorComponent = class_2561.method_43471("axiom.create_display_entity.background_color");
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, backgroundColorComponent.method_27661().method_27696(class_2583.field_24360.method_36139(-12566464)), this.field_22793
         )
      );
      y += 10;
      this.method_37063(
         class_5676.method_32613(this.defaultBackground)
            .method_32617(x, y, itemWidth, 20, class_2561.method_43471("axiom.create_display_entity.default_background"), (button, bool) -> {
               this.defaultBackground = bool;
               this.method_25426();
            })
      );
      if (!this.defaultBackground) {
         y += 20;
         class_342 backgroundColourEditBox = new class_342(this.field_22793, x, y, itemWidth, 20, backgroundColorComponent);
         backgroundColourEditBox.method_1852(ColourUtils.formatHex(this.backgroundColour));
         backgroundColourEditBox.method_1863(string -> {
            this.changedBackgroundColour = true;

            try {
               this.backgroundColour = (int)Long.parseLong(string, 16);
               backgroundColourEditBox.method_1868(-1);
            } catch (Exception e) {
               this.backgroundColour = 1073741824;
               backgroundColourEditBox.method_1868(-65536);
            }
         });
         this.method_37063(backgroundColourEditBox);
      }

      y += 22;
      class_2561 lineWidthComponent = class_2561.method_43471("axiom.create_display_entity.line_width");
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, lineWidthComponent.method_27661().method_27696(class_2583.field_24360.method_36139(-12566464)), this.field_22793
         )
      );
      y += 10;
      class_342 lineWidthEditBox = new class_342(this.field_22793, x, y, itemWidth, 20, lineWidthComponent);
      lineWidthEditBox.method_1852(Long.toString(this.lineWidth & 4294967295L));
      lineWidthEditBox.method_1863(string -> {
         try {
            this.lineWidth = (int)Long.parseLong(string);
            lineWidthEditBox.method_1868(-1);
         } catch (Exception e) {
            this.lineWidth = 200;
            lineWidthEditBox.method_1868(-65536);
         }
      });
      this.method_37063(lineWidthEditBox);
      y += 22;
      class_5677<class_3542> alignmentButtonBuilder = class_5676.method_32606(CreateDisplayEntityScreen::toComponent).method_32619(this.textAlignment);
      class_5676<?> alignmentButton = alignmentButtonBuilder.method_32624(class_8124.values())
         .method_32617(
            x, y, itemWidth, 20, class_2561.method_43471("axiom.create_display_entity.alignment"), (button, value) -> this.textAlignment = (class_8124)value
         );
      this.method_37063(alignmentButton);
      y += 22;
      this.method_37063(
         class_5676.method_32613(this.seeThrough)
            .method_32617(x, y, itemWidth, 20, class_2561.method_43471("axiom.create_display_entity.see_through"), (button, bool) -> this.seeThrough = bool)
      );
      y += 22;
      this.method_37063(
         class_5676.method_32613(this.shadow)
            .method_32617(x, y, itemWidth, 20, class_2561.method_43471("axiom.create_display_entity.shadow"), (button, bool) -> this.shadow = bool)
      );
      y += 22;
      class_2561 initialTextOpacityTitle = class_2561.method_43469(
         "axiom.create_display_entity.text_opacity", new Object[]{class_2561.method_43470(String.valueOf(this.textOpacity))}
      );
      this.method_37063(
         new class_357(x, y, itemWidth, 20, initialTextOpacityTitle, this.textOpacity / 255.0F) {
            protected void method_25346() {
               class_2561 title = class_2561.method_43469(
                  "axiom.create_display_entity.text_opacity", new Object[]{class_2561.method_43470(String.valueOf(CreateDisplayEntityScreen.this.textOpacity))}
               );
               this.method_25355(title);
            }

            protected void method_25344() {
               CreateDisplayEntityScreen.this.textOpacity = class_3532.method_15340((int)(this.field_22753 * 255.0), 0, 255);
            }
         }
      );
      y -= 60;
      this.initGenericEnd(y, itemWidth);
   }

   private void initGenericEnd(int y, int width) {
      y += 30;
      this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.create_display_entity.additional_settings"), button -> {
         this.lastScreenType = this.screenType;
         this.screenType = 7;
         this.method_25426();
      }).method_46434(this.leftPos + 8, y, width, 20).method_46431());
      y += 30;
      this.method_37063(
         class_4185.method_46430(class_5244.field_24335, button -> class_310.method_1551().field_1705.field_2035.method_1507(null))
            .method_46434(this.leftPos + 8, y, (width - 1) / 2, 20)
            .method_46431()
      );
      this.method_37063(class_4185.method_46430(class_5244.field_24334, button -> {
         class_310.method_1551().field_1705.field_2035.method_1507(null);
         this.callback.accept(this.createDisplayEntityObject());
      }).method_46434(this.leftPos + 8 + (width + 1) / 2, y, (width - 1) / 2, 20).method_46431());
   }

   private DisplayEntityObject createDisplayEntityObject() {
      DisplayEntityObject.GenericDisplayEntityData genericDisplayEntityData = new DisplayEntityObject.GenericDisplayEntityData(
         this.displayEntityWidth,
         this.displayEntityHeight,
         this.interpolationDuration,
         this.teleportDuration,
         this.glowColourOverride,
         this.billboardConstraints,
         this.overrideBrightness,
         this.overrideBrightnessBlock,
         this.overrideBrightnessSky,
         this.shadowRadius,
         this.shadowStrength,
         this.viewRange
      );
      if (this.screenType == 0 || this.screenType == 4) {
         return new DisplayEntityObject.DisplayEntityItemObject(
            this.item, this.itemDisplayContext, genericDisplayEntityData, this.defaultItemDisplayTransformation, this.defaultItemDisplayBrightness
         );
      }

      if (this.screenType == 1 || this.screenType == 5) {
         return new DisplayEntityObject.DisplayEntityBlockObject(this.blockState.getVanillaState(), genericDisplayEntityData);
      }

      if (this.screenType != 2 && this.screenType != 3 && this.screenType != 6) {
         throw new FaultyImplementationError();
      }

      Matrix4f defaultTransform = new Matrix4f();
      return new DisplayEntityObject.DisplayEntityTextObject(
         this.jsonText,
         this.defaultBackground,
         this.backgroundColour,
         this.lineWidth,
         this.textAlignment,
         this.seeThrough,
         this.shadow,
         (byte)Math.max(0, Math.min(255, this.textOpacity)),
         genericDisplayEntityData,
         defaultTransform
      );
   }

   private void initSelectItem() {
      this.menuWidth = 195;
      this.menuHeight = 151;
      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      ItemList.INSTANCE.search("", this.onlyCustomItems);
      this.searchBox = new class_342(this.field_22793, this.leftPos + 82, this.topPos + 6, 80, 9, class_2561.method_43471("itemGroup.search"));
      this.searchBox.method_1880(50);
      this.searchBox.method_1858(false);
      this.searchBox.method_1868(-1);
      this.searchBox.method_1862(true);
      this.searchBox.method_1856(false);
      this.searchBox.method_25365(true);
      this.method_25429(this.searchBox);
   }

   private void initSelectBlock() {
      this.menuWidth = 195;
      this.menuHeight = 136;
      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      EditorUI.getBlockList().search("");
      this.searchBox = new class_342(this.field_22793, this.leftPos + 87, this.topPos + 6, 75, 9, class_2561.method_43471("itemGroup.search"));
      this.searchBox.method_1880(50);
      this.searchBox.method_1858(false);
      this.searchBox.method_1868(-1);
      this.searchBox.method_1862(true);
      this.searchBox.method_1856(false);
      this.searchBox.method_25365(true);
      this.method_25429(this.searchBox);
   }

   private void searchBoxUpdated() {
      switch (this.screenType) {
         case 4:
            ItemList.INSTANCE.search(this.searchBox.method_1882(), this.onlyCustomItems);
            break;
         case 5:
            EditorUI.getBlockList().search(this.searchBox.method_1882());
      }
   }

   public boolean method_25400(char character, int modifiers) {
      if (this.searchBox != null) {
         String string = this.searchBox.method_1882();
         if (this.searchBox.method_25400(character, modifiers)) {
            if (!Objects.equals(string, this.searchBox.method_1882())) {
               this.searchBoxUpdated();
            }

            return true;
         }
      }

      return super.method_25400(character, modifiers);
   }

   public boolean method_25404(int key, int scancode, int modifiers) {
      if (this.searchBox != null) {
         String string = this.searchBox.method_1882();
         if (this.searchBox.method_25404(key, scancode, modifiers)) {
            if (!Objects.equals(string, this.searchBox.method_1882())) {
               this.searchBoxUpdated();
            }

            return true;
         }

         if (this.searchBox.method_25370() && this.searchBox.method_1885() && key != 256) {
            return true;
         }
      }

      return super.method_25404(key, scancode, modifiers);
   }

   public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (this.screenType == 4) {
         int rows = (int)Math.ceil(ItemList.INSTANCE.getItems().size() / 9.0F) - 5;
         this.scrollOffset = class_3532.method_15363(this.scrollOffset - (float)(scrollY / rows), 0.0F, 1.0F);
      } else if (this.screenType == 5) {
         int rows = (int)Math.ceil(EditorUI.getBlockList().getBlocks().size() / 9.0F) - 5;
         this.scrollOffset = class_3532.method_15363(this.scrollOffset - (float)(scrollY / rows), 0.0F, 1.0F);
      }

      return super.method_25401(mouseX, mouseY, scrollX, scrollY);
   }

   private void initAdditional() {
      this.menuWidth = 320;
      this.menuHeight = 194;
      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      int itemWidth = 150;
      int x = this.leftPos + 8;
      int y = this.topPos + 6;
      class_2561 cullingWidthComponent = class_2561.method_43471("axiom.create_display_entity.culling_width");
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, cullingWidthComponent.method_27661().method_27696(class_2583.field_24360.method_36139(-12566464)), this.field_22793
         )
      );
      y += 10;
      class_342 widthEditBox = new class_342(this.field_22793, x, y, itemWidth, 20, cullingWidthComponent);
      widthEditBox.method_1852(String.format(Locale.ROOT, "%.4f", this.displayEntityWidth));
      widthEditBox.method_1863(string -> {
         try {
            this.displayEntityWidth = Float.parseFloat(string);
            widthEditBox.method_1868(-1);
         } catch (Exception e) {
            this.displayEntityWidth = 0.0F;
            widthEditBox.method_1868(-65536);
         }
      });
      this.method_37063(widthEditBox);
      y += 22;
      class_2561 cullingHeightComponent = class_2561.method_43471("axiom.create_display_entity.culling_height");
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, cullingHeightComponent.method_27661().method_27696(class_2583.field_24360.method_36139(-12566464)), this.field_22793
         )
      );
      y += 10;
      class_342 heightEditBox = new class_342(this.field_22793, x, y, itemWidth, 20, cullingHeightComponent);
      heightEditBox.method_1852(String.format(Locale.ROOT, "%.4f", this.displayEntityHeight));
      heightEditBox.method_1863(string -> {
         try {
            this.displayEntityHeight = Float.parseFloat(string);
            heightEditBox.method_1868(-1);
         } catch (Exception e) {
            this.displayEntityHeight = 0.0F;
            heightEditBox.method_1868(-65536);
         }
      });
      this.method_37063(heightEditBox);
      y += 22;
      class_2561 interpolationTicksComponent = class_2561.method_43471("axiom.create_display_entity.interpolation_ticks");
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, interpolationTicksComponent.method_27661().method_27696(class_2583.field_24360.method_36139(-12566464)), this.field_22793
         )
      );
      y += 10;
      class_342 interpolationDurationEditBox = new class_342(this.field_22793, x, y, itemWidth, 20, interpolationTicksComponent);
      interpolationDurationEditBox.method_1852(Long.toString(this.interpolationDuration & 4294967295L));
      interpolationDurationEditBox.method_1863(string -> {
         try {
            this.interpolationDuration = (int)Long.parseLong(string);
            interpolationDurationEditBox.method_1868(-1);
         } catch (Exception e) {
            this.interpolationDuration = 0;
            interpolationDurationEditBox.method_1868(-65536);
         }
      });
      this.method_37063(interpolationDurationEditBox);
      y += 22;
      class_2561 teleportTicksComponent = class_2561.method_43471("axiom.create_display_entity.teleport_ticks");
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, teleportTicksComponent.method_27661().method_27696(class_2583.field_24360.method_36139(-12566464)), this.field_22793
         )
      );
      y += 10;
      class_342 teleportDurationEditBox = new class_342(this.field_22793, x, y, itemWidth, 20, teleportTicksComponent);
      teleportDurationEditBox.method_1852(Long.toString(this.teleportDuration & 4294967295L));
      teleportDurationEditBox.method_1863(string -> {
         try {
            this.teleportDuration = (int)Long.parseLong(string);
            teleportDurationEditBox.method_1868(-1);
         } catch (Exception e) {
            this.teleportDuration = 0;
            teleportDurationEditBox.method_1868(-65536);
         }
      });
      this.method_37063(teleportDurationEditBox);
      y += 22;
      class_2561 glowColorOverrideComponent = class_2561.method_43471("axiom.create_display_entity.glow_color_override");
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, glowColorOverrideComponent.method_27661().method_27696(class_2583.field_24360.method_36139(-12566464)), this.field_22793
         )
      );
      y += 10;
      class_342 glowColorOverrideEditBox = new class_342(this.field_22793, x, y, itemWidth, 20, glowColorOverrideComponent);
      glowColorOverrideEditBox.method_1852(ColourUtils.formatHex(this.glowColourOverride));
      glowColorOverrideEditBox.method_1863(string -> {
         try {
            this.glowColourOverride = (int)Long.parseLong(string, 16);
            glowColorOverrideEditBox.method_1868(-1);
         } catch (Exception e) {
            this.glowColourOverride = 0;
            glowColorOverrideEditBox.method_1868(-65536);
         }
      });
      this.method_37063(glowColorOverrideEditBox);
      x = this.leftPos + 8 + 160 - 6;
      y = this.topPos + 8;
      class_5677<class_3542> billboardButtonBuilder = class_5676.method_32606(CreateDisplayEntityScreen::toComponent).method_32619(this.billboardConstraints);
      class_5676<?> billboardButton = billboardButtonBuilder.method_32624(class_8114.values())
         .method_32617(
            x,
            y,
            itemWidth,
            20,
            class_2561.method_43471("axiom.create_display_entity.billboard"),
            (button, value) -> this.billboardConstraints = (class_8114)value
         );
      this.method_37063(billboardButton);
      y += 22;
      this.method_37063(
         class_5676.method_32613(this.overrideBrightness)
            .method_32617(x, y, itemWidth, 20, class_2561.method_43471("axiom.create_display_entity.override_brightness"), (button, bool) -> {
               this.overrideBrightness = bool;
               this.method_25426();
            })
      );
      if (this.overrideBrightness) {
         int var32 = y + 19;
         class_2561 initialBlockBrightnessTitle = class_2561.method_43469(
            "axiom.create_display_entity.block_brightness", new Object[]{class_2561.method_43470(String.valueOf(this.overrideBrightnessBlock))}
         );
         this.method_37063(
            new class_357(x, var32, itemWidth, 20, initialBlockBrightnessTitle, this.overrideBrightnessBlock / 15.0F) {
               protected void method_25346() {
                  class_2561 title = class_2561.method_43469(
                     "axiom.create_display_entity.block_brightness",
                     new Object[]{class_2561.method_43470(String.valueOf(CreateDisplayEntityScreen.this.overrideBrightnessBlock))}
                  );
                  this.method_25355(title);
               }

               protected void method_25344() {
                  CreateDisplayEntityScreen.this.overrideBrightnessBlock = class_3532.method_15340((int)(this.field_22753 * 15.0), 0, 15);
               }
            }
         );
         y = var32 + 19;
         class_2561 initialSkyBrightnessTitle = class_2561.method_43469(
            "axiom.create_display_entity.sky_brightness", new Object[]{class_2561.method_43470(String.valueOf(this.overrideBrightnessSky))}
         );
         this.method_37063(
            new class_357(x, y, itemWidth, 20, initialSkyBrightnessTitle, this.overrideBrightnessSky / 15.0F) {
               protected void method_25346() {
                  class_2561 title = class_2561.method_43469(
                     "axiom.create_display_entity.sky_brightness",
                     new Object[]{class_2561.method_43470(String.valueOf(CreateDisplayEntityScreen.this.overrideBrightnessSky))}
                  );
                  this.method_25355(title);
               }

               protected void method_25344() {
                  CreateDisplayEntityScreen.this.overrideBrightnessSky = class_3532.method_15340((int)(this.field_22753 * 15.0), 0, 15);
               }
            }
         );
      }

      y += 22;
      class_2561 shadowRadiusComponent = class_2561.method_43471("axiom.create_display_entity.shadow_radius");
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, shadowRadiusComponent.method_27661().method_27696(class_2583.field_24360.method_36139(-12566464)), this.field_22793
         )
      );
      y += 10;
      class_342 shadowRadiusEditBox = new class_342(this.field_22793, x, y, itemWidth, 20, shadowRadiusComponent);
      shadowRadiusEditBox.method_1852(String.format(Locale.ROOT, "%.4f", this.shadowRadius));
      shadowRadiusEditBox.method_1863(string -> {
         try {
            this.shadowRadius = Float.parseFloat(string);
            shadowRadiusEditBox.method_1868(-1);
         } catch (Exception e) {
            this.shadowRadius = 0.0F;
            shadowRadiusEditBox.method_1868(-65536);
         }
      });
      this.method_37063(shadowRadiusEditBox);
      y += 22;
      class_2561 initialShadowStrengthTitle = class_2561.method_43469(
         "axiom.create_display_entity.shadow_strength", new Object[]{class_2561.method_43470(String.format("%.4f", this.shadowStrength))}
      );
      this.method_37063(
         new class_357(x, y, itemWidth, 20, initialShadowStrengthTitle, this.shadowStrength / 2.0F) {
            protected void method_25346() {
               class_2561 title = class_2561.method_43469(
                  "axiom.create_display_entity.shadow_strength",
                  new Object[]{class_2561.method_43470(String.format("%.4f", CreateDisplayEntityScreen.this.shadowStrength))}
               );
               this.method_25355(title);
            }

            protected void method_25344() {
               CreateDisplayEntityScreen.this.shadowStrength = (float)this.field_22753 * 2.0F;
            }
         }
      );
      y += 22;
      class_2561 initialViewRangeTitle = class_2561.method_43469(
         "axiom.create_display_entity.view_range", new Object[]{class_2561.method_43470(String.format("%.4f", this.viewRange))}
      );
      this.method_37063(
         new class_357(x, y, itemWidth, 20, initialViewRangeTitle, this.viewRange / 2.0F) {
            protected void method_25346() {
               class_2561 title = class_2561.method_43469(
                  "axiom.create_display_entity.view_range",
                  new Object[]{class_2561.method_43470(String.format("%.4f", CreateDisplayEntityScreen.this.viewRange))}
               );
               this.method_25355(title);
            }

            protected void method_25344() {
               CreateDisplayEntityScreen.this.viewRange = (float)this.field_22753 * 2.0F;
            }
         }
      );
      y += 22;
      this.method_37063(class_4185.method_46430(class_5244.field_24334, button -> {
         this.screenType = this.lastScreenType;
         this.method_25426();
      }).method_46434(this.leftPos + 8, this.topPos + this.menuHeight - 28, this.menuWidth - 16, 20).method_46431());
   }

   private static class_2561 booleanToComponent(Boolean bool) {
      return class_2561.method_43470(bool.toString().toUpperCase(Locale.ROOT));
   }

   private static class_2561 stringToComponent(String string) {
      return class_2561.method_43470(string.toUpperCase(Locale.ROOT));
   }

   private static class_2561 enumToComponent(Object object) {
      return toComponent((class_3542)object);
   }

   public static class_2561 toComponent(class_3542 stringRepresentable) {
      return class_2561.method_43470(stringRepresentable.method_15434().toUpperCase(Locale.ROOT));
   }

   public void method_25420(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.method_25420(guiGraphics, mouseX, mouseY, partialTick);
      if (this.canSwitchType && (this.screenType == 0 || this.screenType == 1 || this.screenType == 2 || this.screenType == 3)) {
         for (int i = 0; i < UNSELECTED_TOP_TABS.length; i++) {
            if (i != this.screenType) {
               class_2960 resourceLocation = UNSELECTED_TOP_TABS[i];
               VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, resourceLocation, this.leftPos + 27 * i, this.topPos - 28, 26, 32);
            }
         }
      }

      if (this.screenType == 4) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, SELECT_ITEM, this.leftPos, this.topPos, this.menuWidth, this.menuHeight);
      } else if (this.screenType == 5) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, SELECT_BLOCK, this.leftPos, this.topPos, this.menuWidth, this.menuHeight);
      } else if (this.screenType == 6) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, SELECT_SPRITE_TOP, this.leftPos, this.topPos, this.menuWidth, 16);
         VersionUtilsClient.genericBlitSprite(
            guiGraphics, Dummy.GUI_TEXTURED, SELECT_SPRITE_MID, this.leftPos, this.topPos + 16, this.menuWidth, 22 * this.atlasRows.size()
         );
         VersionUtilsClient.genericBlitSprite(
            guiGraphics, Dummy.GUI_TEXTURED, SELECT_SPRITE_BOTTOM, this.leftPos, this.topPos + 16 + 22 * this.atlasRows.size(), this.menuWidth, 110
         );
      } else {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, this.menuWidth, this.menuHeight);
      }
   }

   public void method_25419() {
      switch (this.screenType) {
         case 4:
            this.screenType = 0;
            this.method_25426();
            break;
         case 5:
            this.screenType = 1;
            this.method_25426();
            break;
         case 6:
         default:
            super.method_25419();
            if (this.callbackOnClose) {
               this.callback.accept(this.createDisplayEntityObject());
            }
            break;
         case 7:
            this.screenType = this.lastScreenType;
            this.method_25426();
      }
   }

   public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.method_25394(guiGraphics, mouseX, mouseY, partialTick);
      this.updateHovered(mouseX, mouseY);
      if (this.searchBox != null) {
         this.searchBox.method_25394(guiGraphics, mouseX, mouseY, partialTick);
      }

      class_2561 itemDisplay = class_2561.method_43471("axiom.create_display_entity.item_display");
      class_2561 blockDisplay = class_2561.method_43471("axiom.create_display_entity.block_display");
      class_2561 textDisplay = class_2561.method_43471("axiom.create_display_entity.text_display");
      class_2561 spriteDisplay = class_2561.method_43471("axiom.create_display_entity.sprite_display");
      if (this.canSwitchType && (this.screenType == 0 || this.screenType == 1 || this.screenType == 2 || this.screenType == 3)) {
         for (int i = 0; i < TAB_ITEM_STACKS.length; i++) {
            if (i == this.screenType) {
               class_2960 resourceLocation = SELECTED_TOP_TABS[this.screenType];
               VersionUtilsClient.genericBlitSprite(
                  guiGraphics, Dummy.GUI_TEXTURED, resourceLocation, this.leftPos + 27 * this.screenType, this.topPos - 28, 26, 32
               );
            }

            guiGraphics.method_51427(TAB_ITEM_STACKS[i], this.leftPos + 27 * i + 5, this.topPos - 28 + 8);
         }

         if (this.hovered == 3) {
            guiGraphics.method_51438(this.field_22793, itemDisplay, mouseX, mouseY);
         } else if (this.hovered == 4) {
            guiGraphics.method_51438(this.field_22793, blockDisplay, mouseX, mouseY);
         } else if (this.hovered == 5) {
            guiGraphics.method_51438(this.field_22793, textDisplay, mouseX, mouseY);
         } else if (this.hovered == 6) {
            guiGraphics.method_51438(this.field_22793, spriteDisplay, mouseX, mouseY);
         }
      }

      int y = this.topPos + 6;
      if (this.screenType == 0) {
         guiGraphics.method_51439(this.field_22793, itemDisplay, this.leftPos + 8, y, -12566464, false);
         y += 11;
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, SLOT, this.leftPos + 8, y, 18, 18);
         guiGraphics.method_51439(this.field_22793, class_2561.method_43471("axiom.create_display_entity.item"), this.leftPos + 28, y + 5, -12566464, false);
         guiGraphics.method_51427(this.item, this.leftPos + 9, y + 1);
         if (this.hovered == 0) {
            int x = this.leftPos + 9;
            guiGraphics.method_25294(x, y + 1, x + 16, y + 1 + 16, -2130706433);
         }
      } else if (this.screenType == 1) {
         guiGraphics.method_51439(this.field_22793, blockDisplay, this.leftPos + 8, y, -12566464, false);
         y += 11;
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, SLOT, this.leftPos + 8, y, 18, 18);
         guiGraphics.method_51439(this.field_22793, class_2561.method_43471("axiom.create_display_entity.block"), this.leftPos + 28, y + 5, -12566464, false);
         double size = 16.0 * class_310.method_1551().method_22683().method_4495();
         AxiomGpuTexture img = BlockRenderCache.requestTexture(this.blockState, (int)Math.ceil(size), (int)Math.ceil(size), true);
         if (img != null) {
            int left = this.leftPos + 9;
            int top = y + 1;
            renderFlippedImage(guiGraphics, img, left, top);
         }

         if (this.hovered == 7) {
            int x = this.leftPos + 9;
            guiGraphics.method_25294(x, y + 1, x + 16, y + 1 + 16, -2130706433);
         }
      } else if (this.screenType == 2) {
         guiGraphics.method_51439(this.field_22793, textDisplay, this.leftPos + 8, y, -12566464, false);
         y += 11;
      } else if (this.screenType == 3) {
         guiGraphics.method_51439(this.field_22793, spriteDisplay, this.leftPos + 8, y, -12566464, false);
         y += 11;
      } else if (this.screenType == 4) {
         guiGraphics.method_51439(this.field_22793, class_2561.method_43471("itemGroup.search"), this.leftPos + 8, y, -12566464, false);
         List<ItemList.Entry> items = ItemList.INSTANCE.getItems();
         int rows = (int)Math.ceil(items.size() / 9.0F) - 5;
         if (rows <= 0) {
            this.scrollOffset = 0.0F;
         }

         class_2960 resourceLocation = rows > 0 ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE;
         VersionUtilsClient.genericBlitSprite(
            guiGraphics, Dummy.GUI_TEXTURED, resourceLocation, this.leftPos + 175, this.topPos + 33 + (int)(95.0F * this.scrollOffset), 12, 15
         );
         y += 12;
         if (!this.onlyCustomItems) {
            VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, FILTER_OFF, this.leftPos + 10, y, 13, 12);
         }

         y += 2;
         guiGraphics.method_51439(
            this.field_22793, class_2561.method_43471("axiom.create_display_entity.filter_custom_items"), this.leftPos + 28, y, -12566464, false
         );
         int rowOffset = Math.round(this.scrollOffset * rows);
         if (rowOffset < 0) {
            rowOffset = 0;
         }

         for (int gridX = 0; gridX < 9; gridX++) {
            for (int gridY = 0; gridY < 5; gridY++) {
               int index = gridX + gridY * 9 + rowOffset * 9;
               if (index >= items.size()) {
                  break;
               }

               class_1799 itemStack = items.get(index).itemStack();
               int left = this.leftPos + 9 + gridX * 18;
               int top = this.topPos + 33 + gridY * 18;
               guiGraphics.method_51427(itemStack, left, top);
               if (mouseX >= left - 1 && mouseX < left + 17 && mouseY >= top - 1 && mouseY < top + 17) {
                  guiGraphics.method_25294(left, top, left + 16, top + 16, -2130706433);
                  guiGraphics.method_51446(this.field_22793, itemStack, mouseX, mouseY);
               }
            }
         }

         class_746 player = class_310.method_1551().field_1724;
         class_1661 inventory = player.method_31548();

         for (int invX = 0; invX < 9; invX++) {
            class_1799 itemStack = inventory.method_5438(invX);
            if (!itemStack.method_7960()) {
               int left = this.leftPos + 9 + invX * 18;
               int top = this.topPos + 127;
               guiGraphics.method_51427(itemStack, left, top);
               if (mouseX >= left - 1 && mouseX < left + 17 && mouseY >= top - 1 && mouseY < top + 17) {
                  guiGraphics.method_51446(this.field_22793, itemStack, mouseX, mouseY);
               }
            }
         }
      } else if (this.screenType == 5) {
         guiGraphics.method_51439(this.field_22793, class_2561.method_43471("axiom.create_display_entity.search_blocks"), this.leftPos + 8, y, -12566464, false);
         List<BlockList.Entry> blocks = EditorUI.getBlockList().getBlocks();
         int rows = (int)Math.ceil(blocks.size() / 9.0F) - 5;
         if (rows <= 0) {
            this.scrollOffset = 0.0F;
         }

         class_2960 resourceLocation = rows > 0 ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE;
         VersionUtilsClient.genericBlitSprite(
            guiGraphics, Dummy.GUI_TEXTURED, resourceLocation, this.leftPos + 175, this.topPos + 18 + (int)(95.0F * this.scrollOffset), 12, 15
         );
         int rowOffset = Math.round(this.scrollOffset * rows);
         if (rowOffset < 0) {
            rowOffset = 0;
         }

         for (int gridX = 0; gridX < 9; gridX++) {
            for (int gridY = 0; gridY < 5; gridY++) {
               int index = gridX + gridY * 9 + rowOffset * 9;
               if (index >= blocks.size()) {
                  break;
               }

               CustomBlockState customBlockState = blocks.get(index).state();
               int left = this.leftPos + 9 + gridX * 18;
               int top = this.topPos + 18 + gridY * 18;
               double size = 16.0 * class_310.method_1551().method_22683().method_4495();
               AxiomGpuTexture img = BlockRenderCache.requestTexture(customBlockState, (int)Math.ceil(size), (int)Math.ceil(size), false);
               if (img != null) {
                  renderFlippedImage(guiGraphics, img, left, top);
               }

               if (mouseX >= left - 1 && mouseX < left + 17 && mouseY >= top - 1 && mouseY < top + 17) {
                  guiGraphics.method_25294(left, top, left + 16, top + 16, -2130706433);
                  guiGraphics.method_51438(this.field_22793, class_2561.method_43471(customBlockState.getCustomBlock().axiom$translationKey()), mouseX, mouseY);
               }
            }
         }

         class_746 player = class_310.method_1551().field_1724;
         class_1661 inventory = player.method_31548();

         for (int invX = 0; invX < 9; invX++) {
            class_1799 itemStack = inventory.method_5438(invX);
            if (!itemStack.method_7960()) {
               int left = this.leftPos + 9 + invX * 18;
               int top = this.topPos + 112;
               guiGraphics.method_51427(itemStack, left, top);
               if (mouseX >= left - 1 && mouseX < left + 17 && mouseY >= top - 1 && mouseY < top + 17) {
                  guiGraphics.method_51446(this.field_22793, itemStack, mouseX, mouseY);
               }
            }
         }
      }
   }

   private static void renderFlippedImage(class_332 guiGraphics, AxiomGpuTexture img, int left, int top) {
      RenderSystem.setShaderTexture(0, img.glId());
      Matrix4f matrix = guiGraphics.method_51448().method_23760().method_23761();
      VertexConsumerProvider provider = VertexConsumerProvider.shared();
      class_287 bufferBuilder = provider.begin(class_5596.field_27382, class_290.field_1585);
      bufferBuilder.method_22918(matrix, left, top, 0.0F).method_22913(0.0F, 1.0F);
      bufferBuilder.method_22918(matrix, left, top + 16, 0.0F).method_22913(0.0F, 0.0F);
      bufferBuilder.method_22918(matrix, left + 16, top + 16, 0.0F).method_22913(1.0F, 0.0F);
      bufferBuilder.method_22918(matrix, left + 16, top, 0.0F).method_22913(1.0F, 1.0F);

      try (AxiomDrawBuffer buffer = new AxiomDrawBuffer(AxiomBufferUsage.STATIC_WRITE)) {
         buffer.upload(provider.build());
         AxiomRenderPipelines.POSITION_TEX.render(buffer);
      }
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      if (button == 0) {
         this.scrolling = false;
         return true;
      } else {
         return super.method_25406(mouseX, mouseY, button);
      }
   }

   public boolean method_25403(double mouseX, double mouseY, int button, double dx, double dy) {
      if (this.scrolling) {
         int offset = switch (this.screenType) {
            case 4 -> 33;
            case 5 -> 18;
            case 6 -> 30 + (this.atlasRows == null ? 0 : 22 * this.atlasRows.size());
            default -> 18;
         };

         int scrollSize = switch (this.screenType) {
            case 6 -> 88;
            default -> 110;
         };
         int top = this.topPos + offset;
         this.scrollOffset = ((float)mouseY - 7.5F - top) / (scrollSize - 15.0F);
         this.scrollOffset = class_3532.method_15363(this.scrollOffset, 0.0F, 1.0F);
         return true;
      } else {
         return super.method_25403(mouseX, mouseY, button, dx, dy);
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (this.screenType == 4) {
         int gridLeft = this.leftPos + 9;
         int gridRight = gridLeft + 162;
         int gridTop = this.topPos + 33;
         int gridBottom = gridTop + 90;
         if (mouseX >= gridLeft && mouseX < gridRight) {
            int gridX = (int)((mouseX - gridLeft) / (gridRight - gridLeft) * 9.0);
            if (mouseY >= gridTop && mouseY < gridBottom) {
               int gridY = (int)((mouseY - gridTop) / (gridBottom - gridTop) * 5.0);
               List<ItemList.Entry> items = ItemList.INSTANCE.getItems();
               int rows = (int)Math.ceil(items.size() / 9.0F) - 5;
               int rowOffset = Math.round(this.scrollOffset * rows);
               if (rowOffset < 0) {
                  rowOffset = 0;
               }

               int index = gridX + gridY * 9 + rowOffset * 9;
               if (index < items.size()) {
                  this.item = items.get(index).itemStack();
                  this.defaultItemDisplayTransformation = items.get(index).defaultItemDisplayTransformation();
                  this.defaultItemDisplayBrightness = items.get(index).defaultItemDisplayBrightness();
                  this.screenType = 0;
                  this.method_25426();
                  return true;
               }
            } else if (mouseY >= this.topPos + 127 && mouseY < this.topPos + 127 + 18) {
               class_746 player = class_310.method_1551().field_1724;
               class_1661 inventory = player.method_31548();
               class_1799 itemStack = inventory.method_5438(gridX);
               if (itemStack.method_7960()) {
                  return true;
               }

               this.item = itemStack;
               this.screenType = 0;
               this.method_25426();
               return true;
            }
         }
      } else if (this.screenType == 5) {
         int gridLeft = this.leftPos + 9;
         int gridRight = gridLeft + 162;
         int gridTop = this.topPos + 18;
         int gridBottom = gridTop + 90;
         if (mouseX >= gridLeft && mouseX < gridRight) {
            int gridX = (int)((mouseX - gridLeft) / (gridRight - gridLeft) * 9.0);
            if (mouseY >= gridTop && mouseY < gridBottom) {
               int gridY = (int)((mouseY - gridTop) / (gridBottom - gridTop) * 5.0);
               List<BlockList.Entry> blocks = EditorUI.getBlockList().getBlocks();
               int rows = (int)Math.ceil(blocks.size() / 9.0F) - 5;
               int rowOffset = Math.round(this.scrollOffset * rows);
               if (rowOffset < 0) {
                  rowOffset = 0;
               }

               int index = gridX + gridY * 9 + rowOffset * 9;
               if (index < blocks.size()) {
                  this.blockState = blocks.get(index).state();
                  this.screenType = 1;
                  this.method_25426();
                  return true;
               }
            } else if (mouseY >= this.topPos + 112 && mouseY < this.topPos + 112 + 18) {
               class_746 player = class_310.method_1551().field_1724;
               class_1661 inventory = player.method_31548();
               class_1799 itemStack = inventory.method_5438(gridX);
               if (itemStack.method_7960()) {
                  return true;
               }

               this.blockState = (CustomBlockState)class_2248.method_9503(itemStack.method_7909()).method_9564();
               this.screenType = 1;
               this.method_25426();
               return true;
            }
         }
      }

      this.updateHovered((int)mouseX, (int)mouseY);
      switch (this.hovered) {
         case 0:
            this.lastScreenType = this.screenType;
            this.screenType = 4;
            this.method_25426();
            return true;
         case 1:
            this.onlyCustomItems = !this.onlyCustomItems;
            ItemList.INSTANCE.search(this.searchBox.method_1882(), this.onlyCustomItems);
            return true;
         case 2:
            this.scrolling = true;
            return true;
         case 3:
            if (this.screenType != 0) {
               this.lastScreenType = this.screenType;
               this.screenType = 0;
               this.method_25426();
               return true;
            }

            return false;
         case 4:
            if (this.screenType != 1) {
               this.lastScreenType = this.screenType;
               this.screenType = 1;
               this.method_25426();
               return true;
            }

            return false;
         case 5:
            if (this.screenType != 2) {
               this.lastScreenType = this.screenType;
               this.screenType = 2;
               this.method_25426();
               return true;
            }

            return false;
         case 6:
            if (this.screenType != 3) {
               this.lastScreenType = this.screenType;
               this.screenType = 3;
               this.method_25426();
               return true;
            }

            return false;
         case 7:
            this.lastScreenType = this.screenType;
            this.screenType = 5;
            this.method_25426();
            return true;
         default:
            boolean superResult = super.method_25402(mouseX, mouseY, button);
            if (superResult) {
               return true;
            } else {
               class_8016 componentPath = this.method_48218();
               if (componentPath != null) {
                  componentPath.method_48195(false);
               }

               return false;
            }
      }
   }

   private void updateHovered(int mouseX, int mouseY) {
      this.hovered = -1;
      if (this.canSwitchType
         && (this.screenType == 0 || this.screenType == 1 || this.screenType == 2 || this.screenType == 3)
         && mouseY >= this.topPos - 28
         && mouseY < this.topPos) {
         if (mouseX >= this.leftPos && mouseX <= this.leftPos + 26) {
            this.hovered = 3;
            return;
         }

         if (mouseX >= this.leftPos + 27 && mouseX <= this.leftPos + 26 + 27) {
            this.hovered = 4;
            return;
         }

         if (mouseX >= this.leftPos + 54 && mouseX <= this.leftPos + 26 + 54) {
            this.hovered = 5;
            return;
         }
      }

      if (this.screenType == 4) {
         if (mouseX >= this.leftPos + 10 && mouseX <= this.leftPos + 23 && mouseY >= this.topPos + 18 && mouseY <= this.topPos + 30) {
            this.hovered = 1;
            return;
         }

         List<ItemList.Entry> items = ItemList.INSTANCE.getItems();
         int rows = (int)Math.ceil(items.size() / 9.0F) - 5;
         if (rows > 0) {
            int scrollerY = this.topPos + 33 + (int)(95.0F * this.scrollOffset);
            if (mouseX >= this.leftPos + 175 && mouseX <= this.leftPos + 175 + 12 && mouseY >= scrollerY && mouseY <= scrollerY + 15) {
               this.hovered = 2;
            }
         }
      } else if (this.screenType == 5) {
         List<BlockList.Entry> blocks = EditorUI.getBlockList().getBlocks();
         int rows = (int)Math.ceil(blocks.size() / 9.0F) - 5;
         if (rows > 0) {
            int scrollerY = this.topPos + 18 + (int)(95.0F * this.scrollOffset);
            if (mouseX >= this.leftPos + 175 && mouseX <= this.leftPos + 175 + 12 && mouseY >= scrollerY && mouseY <= scrollerY + 15) {
               this.hovered = 2;
            }
         }
      } else if (this.screenType == 0) {
         if (mouseX >= this.leftPos + 8 && mouseX <= this.leftPos + 26 && mouseY >= this.topPos + 17 && mouseY <= this.topPos + 35) {
            this.hovered = 0;
         }
      } else if (this.screenType == 1 && mouseX >= this.leftPos + 8 && mouseX <= this.leftPos + 26 && mouseY >= this.topPos + 17 && mouseY <= this.topPos + 35) {
         this.hovered = 7;
      }
   }

   private record AtlasButton(class_2960 atlas, int offset, int width) {
   }

   public static final class BasicStringWidget extends class_339 {
      private final class_327 font;

      public BasicStringWidget(int i, int j, int k, int l, class_2561 component, class_327 font) {
         super(i, j, k, l, component);
         this.font = font;
      }

      protected void method_48579(class_332 guiGraphics, int mouseX, int mouseY, float a) {
         guiGraphics.method_51430(this.font, this.method_25369().method_30937(), this.method_46426(), this.method_46427(), -1, false);
      }

      protected void method_47399(class_6382 narrationElementOutput) {
      }
   }
}
