package com.railwayteam.railways.registry;

import com.google.common.collect.ImmutableList;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.api.bogeymenu.v0.BogeyMenuManager;
import com.railwayteam.railways.api.bogeymenu.v0.entry.CategoryEntry;
import com.railwayteam.railways.content.custom_bogeys.renderer.narrow.NarrowDoubleScotchYokeBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.narrow.NarrowScotchYokeBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.narrow.NarrowSmallBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.HandcarBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.ArchbarBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.BlombergBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.FreightBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.ModernBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.PassengerBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.Y25BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.large.LargeCreateStyled0100Display;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.large.LargeCreateStyled0120Display;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.large.LargeCreateStyled040Display;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.large.LargeCreateStyled060Display;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.large.LargeCreateStyled080Display;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.Medium10010TenderDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.Medium202TrailingDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.Medium404TrailingDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.Medium606TenderDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.Medium606TrailingDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.Medium808TenderDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.MediumQuadrupleWheelDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.MediumQuintupleWheelDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.MediumSingleWheelDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.MediumStandardDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium.MediumTripleWheelDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.single_axle.CoilspringBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.single_axle.LeafspringBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.single_axle.SingleaxleBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.triple_axle.HeavyweightBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.standard.triple_axle.RadialBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.wide.WideComicallyLargeScotchYokeBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.wide.WideDefaultBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.wide.WideScotchYokeBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.special.invisible.InvisibleBogeyRenderer;
import com.railwayteam.railways.content.custom_bogeys.special.invisible.InvisibleBogeyVisual;
import com.railwayteam.railways.content.custom_bogeys.special.monobogey.InvisibleMonoBogeyBlock;
import com.railwayteam.railways.content.custom_bogeys.special.monobogey.MonoBogeyDisplay;
import com.railwayteam.railways.util.Utils;
import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.trains.CubeParticleData;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.bogey.BogeyStyle.Builder;
import com.simibubi.create.content.trains.bogey.BogeyStyle.SizeRenderer;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.createmod.catnip.data.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class CRBogeyStyles {
   public static final String SINGLEAXLE_CYCLE_GROUP = "singleaxles";
   public static final String DOUBLEAXLE_CYCLE_GROUP = "doubleaxles";
   public static final String TRIPLEAXLE_CYCLE_GROUP = "tripleaxles";
   public static final String QUADRUPLEAXLE_CYCLE_GROUP = "quadrupleaxles";
   public static final String QUINTUPLEAXLE_CYCLE_GROUP = "quintupleaxles";
   public static final String SEXTUPLEAXLE_CYCLE_GROUP = "sextupleaxles";
   public static final CategoryEntry STANDARD_CATEGORY = registerCategory(AllBogeyStyles.STANDARD_CYCLE_GROUP);
   public static final CategoryEntry SINGLEAXLE_CATEGORY = registerCategory("singleaxles");
   public static final CategoryEntry DOUBLEAXLE_CATEGORY = registerCategory("doubleaxles");
   public static final CategoryEntry TRIPLEAXLE_CATEGORY = registerCategory("tripleaxles");
   public static final CategoryEntry QUADRUPLEAXLE_CATEGORY = registerCategory("quadrupleaxles");
   public static final CategoryEntry QUINTUPLEAXLE_CATEGORY = registerCategory("quintupleaxles");
   public static final CategoryEntry SEXTUPLEAXLE_CATEGORY = registerCategory("sextupleaxles");
   private static final Map<Pair<BogeyStyle, TrackType>, BogeyStyle> STYLES_FOR_GAUGES = new HashMap<>();
   private static final Map<BogeyStyle, BogeyStyle> STYLES_TO_STANDARD_GAUGE = new HashMap<>();
   private static final Set<BogeyStyle> SUB_LISTED_STYLES = new HashSet<>();
   private static final Map<BogeyStyle, List<BogeyStyle>> SUB_STYLES = new HashMap<>();
   private static final List<BogeyStyle> EMPTY = ImmutableList.of();
   public static final BogeyStyle MONOBOGEY = create("monobogey", "monobogey")
      .displayName(Component.translatable("railways.bogeys.styles.monobogey"))
      .size(BogeySizes.SMALL, CRBlocks.MONO_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(MonoBogeyDisplay::new))
      .build();
   public static final BogeyStyle INVISIBLE = create("invisible", AllBogeyStyles.STANDARD_CYCLE_GROUP)
      .displayName(Component.translatable("railways.bogeys.styles.invisible"))
      .size(BogeySizes.SMALL, CRBlocks.INVISIBLE_BOGEY, () -> () -> new SizeRenderer(new InvisibleBogeyRenderer(), InvisibleBogeyVisual::new))
      .contactParticle(new CubeParticleData())
      .build();
   public static final BogeyStyle INVISIBLE_MONOBOGEY = create("invisible_monobogey", "monobogey")
      .displayName(Component.translatable("railways.bogeys.styles.invisible_monobogey"))
      .size(BogeySizes.SMALL, CRBlocks.INVISIBLE_MONO_BOGEY, () -> () -> new SizeRenderer(new InvisibleBogeyRenderer(), InvisibleBogeyVisual::new))
      .contactParticle(new CubeParticleData())
      .build();
   public static final BogeyStyle SINGLEAXLE = create("singleaxle", "singleaxles")
      .size(BogeySizes.SMALL, CRBlocks.SINGLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(SingleaxleBogeyDisplay::new))
      .build();
   public static final BogeyStyle LEAFSPRING = create("leafspring", "singleaxles")
      .size(BogeySizes.SMALL, CRBlocks.SINGLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(LeafspringBogeyDisplay::new))
      .build();
   public static final BogeyStyle COILSPRING = create("coilspring", "singleaxles")
      .size(BogeySizes.SMALL, CRBlocks.SINGLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(CoilspringBogeyDisplay::new))
      .build();
   public static final BogeyStyle FREIGHT = create("freight", "doubleaxles")
      .size(BogeySizes.SMALL, CRBlocks.LARGE_PLATFORM_DOUBLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(FreightBogeyDisplay::new))
      .build();
   public static final BogeyStyle ARCHBAR = create("archbar", "doubleaxles")
      .size(BogeySizes.SMALL, CRBlocks.LARGE_PLATFORM_DOUBLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(ArchbarBogeyDisplay::new))
      .build();
   public static final BogeyStyle PASSENGER = create("passenger", "doubleaxles")
      .size(BogeySizes.SMALL, CRBlocks.DOUBLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(PassengerBogeyDisplay::new))
      .build();
   public static final BogeyStyle MODERN = create("modern", "doubleaxles")
      .size(BogeySizes.SMALL, CRBlocks.DOUBLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(ModernBogeyDisplay::new))
      .build();
   public static final BogeyStyle BLOMBERG = create("blomberg", "doubleaxles")
      .size(BogeySizes.SMALL, CRBlocks.DOUBLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(BlombergBogeyDisplay::new))
      .build();
   public static final BogeyStyle Y25 = create("y25", "doubleaxles")
      .size(BogeySizes.SMALL, CRBlocks.LARGE_PLATFORM_DOUBLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(Y25BogeyDisplay::new))
      .build();
   public static final BogeyStyle HEAVYWEIGHT = create("heavyweight", "tripleaxles")
      .size(BogeySizes.SMALL, CRBlocks.TRIPLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(HeavyweightBogeyDisplay::new))
      .build();
   public static final BogeyStyle RADIAL = create("radial", "tripleaxles")
      .size(BogeySizes.SMALL, CRBlocks.TRIPLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(RadialBogeyDisplay::new))
      .build();
   public static final BogeyStyle WIDE_DEFAULT = create("wide_default", AllBogeyStyles.STANDARD_CYCLE_GROUP)
      .displayName(Component.translatable("railways.bogeys.styles.wide_default"))
      .size(BogeySizes.SMALL, CRBlocks.WIDE_DOUBLEAXLE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(WideDefaultBogeyDisplay::new))
      .size(BogeySizes.LARGE, CRBlocks.WIDE_SCOTCH_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(WideScotchYokeBogeyDisplay::new))
      .build();
   public static final BogeyStyle WIDE_COMICALLY_LARGE = create("wide_comically_large", AllBogeyStyles.STANDARD_CYCLE_GROUP)
      .displayName(Component.translatable("railways.bogeys.styles.wide_comically_large"))
      .size(BogeySizes.LARGE, CRBlocks.WIDE_COMICALLY_LARGE_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(WideComicallyLargeScotchYokeBogeyDisplay::new))
      .build();
   public static final BogeyStyle NARROW_DEFAULT = create("narrow_default", AllBogeyStyles.STANDARD_CYCLE_GROUP)
      .displayName(Component.translatable("railways.bogeys.styles.narrow_default"))
      .size(BogeySizes.SMALL, CRBlocks.NARROW_SMALL_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(NarrowSmallBogeyDisplay::new))
      .size(BogeySizes.LARGE, CRBlocks.NARROW_SCOTCH_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(NarrowScotchYokeBogeyDisplay::new))
      .build();
   public static final BogeyStyle NARROW_DOUBLE_SCOTCH = create("narrow_double_scotch", AllBogeyStyles.STANDARD_CYCLE_GROUP)
      .displayName(Component.translatable("railways.bogeys.styles.narrow_double_scotch"))
      .size(BogeySizes.LARGE, CRBlocks.NARROW_DOUBLE_SCOTCH_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(NarrowDoubleScotchYokeBogeyDisplay::new))
      .build();
   public static final BogeyStyle HANDCAR = create("handcar", "handcar_cycle_group")
      .size(BogeySizes.SMALL, CRBlocks.HANDCAR, () -> () -> BogeyDisplay.createSizeRenderer(HandcarBogeyDisplay::new))
      .soundEvent(AllSoundEvents.COGS::getMainEvent)
      .build();
   public static final BogeyStyle MEDIUM_STANDARD = create("medium_standard", "doubleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_standard"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(MediumStandardDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_SINGLE_WHEEL = create("medium_single_wheel", "singleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_single_wheel"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_BOGEY, () -> () -> BogeyDisplay.createSizeRenderer(MediumSingleWheelDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_TRIPLE_WHEEL = create("medium_triple_wheel", "tripleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_triple_wheel"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_TRIPLE_WHEEL, () -> () -> BogeyDisplay.createSizeRenderer(MediumTripleWheelDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_QUADRUPLE_WHEEL = create("medium_quadruple_wheel", "quadrupleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_quadruple_wheel"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_QUADRUPLE_WHEEL, () -> () -> BogeyDisplay.createSizeRenderer(MediumQuadrupleWheelDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_QUINTUPLE_WHEEL = create("medium_quintuple_wheel", "quintupleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_quintuple_wheel"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_QUINTUPLE_WHEEL, () -> () -> BogeyDisplay.createSizeRenderer(MediumQuintupleWheelDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_2_0_2_TRAILING = create("medium_2_0_2_trailing", "singleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_2_0_2_trailing"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_2_0_2_TRAILING, () -> () -> BogeyDisplay.createSizeRenderer(Medium202TrailingDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_4_0_4_TRAILING = create("medium_4_0_4_trailing", "doubleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_4_0_4_trailing"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_4_0_4_TRAILING, () -> () -> BogeyDisplay.createSizeRenderer(Medium404TrailingDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_6_0_6_TRAILING = create("medium_6_0_6_trailing", "tripleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_6_0_6_trailing"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_TRIPLE_WHEEL, () -> () -> BogeyDisplay.createSizeRenderer(Medium606TrailingDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_6_0_6_TENDER = create("medium_6_0_6_tender", "tripleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_6_0_6_tender"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_TRIPLE_WHEEL, () -> () -> BogeyDisplay.createSizeRenderer(Medium606TenderDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_8_0_8_TENDER = create("medium_8_0_8_tender", "quadrupleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_8_0_8_tender"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_QUADRUPLE_WHEEL, () -> () -> BogeyDisplay.createSizeRenderer(Medium808TenderDisplay::new))
      .build();
   public static final BogeyStyle MEDIUM_10_0_10_TENDER = create("medium_10_0_10_tender", "quintupleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.medium_10_0_10_tender"))
      .size(BogeySizes.SMALL, CRBlocks.MEDIUM_QUINTUPLE_WHEEL, () -> () -> BogeyDisplay.createSizeRenderer(Medium10010TenderDisplay::new))
      .build();
   public static final BogeyStyle LARGE_CREATE_STYLED_0_4_0 = create("large_create_style_0_4_0", "doubleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.large_create_style_0_4_0"))
      .size(BogeySizes.LARGE, CRBlocks.LARGE_CREATE_STYLE_0_4_0, () -> () -> BogeyDisplay.createSizeRenderer(LargeCreateStyled040Display::new))
      .build();
   public static final BogeyStyle LARGE_CREATE_STYLED_0_6_0 = create("large_create_style_0_6_0", "tripleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.large_create_style_0_6_0"))
      .size(BogeySizes.LARGE, CRBlocks.LARGE_CREATE_STYLE_0_6_0, () -> () -> BogeyDisplay.createSizeRenderer(LargeCreateStyled060Display::new))
      .build();
   public static final BogeyStyle LARGE_CREATE_STYLED_0_8_0 = create("large_create_style_0_8_0", "quadrupleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.large_create_style_0_8_0"))
      .size(BogeySizes.LARGE, CRBlocks.LARGE_CREATE_STYLE_0_8_0, () -> () -> BogeyDisplay.createSizeRenderer(LargeCreateStyled080Display::new))
      .build();
   public static final BogeyStyle LARGE_CREATE_STYLED_0_10_0 = create("large_create_style_0_10_0", "quintupleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.large_create_style_0_10_0"))
      .size(BogeySizes.LARGE, CRBlocks.LARGE_CREATE_STYLE_0_10_0, () -> () -> BogeyDisplay.createSizeRenderer(LargeCreateStyled0100Display::new))
      .build();
   public static final BogeyStyle LARGE_CREATE_STYLED_0_12_0 = create("large_create_style_0_12_0", "sextupleaxles")
      .displayName(Component.translatable("railways.bogeys.styles.large_create_style_0_12_0"))
      .size(BogeySizes.LARGE, CRBlocks.LARGE_CREATE_STYLE_0_12_0, () -> () -> BogeyDisplay.createSizeRenderer(LargeCreateStyled0120Display::new))
      .build();

   public static void map(BogeyStyle from, TrackType toType, BogeyStyle toStyle) {
      map(from, toType, toStyle, true);
   }

   public static void map(BogeyStyle from, TrackType toType, BogeyStyle toStyle, boolean reverseToStandardGauge) {
      STYLES_FOR_GAUGES.put(Pair.of(from, toType), toStyle);
      if (reverseToStandardGauge) {
         mapReverse(toStyle, from);
      }
   }

   public static void mapReverse(BogeyStyle gaugeStyle, BogeyStyle standardStyle) {
      STYLES_TO_STANDARD_GAUGE.put(gaugeStyle, standardStyle);
   }

   public static boolean styleFitsTrack(BogeyStyle style, TrackType trackType) {
      AbstractBogeyBlock<?> bogeyBlock = getNextBlock(style);
      return bogeyBlock.getValidPathfindingTypes(style).contains(trackType)
         && trackType != CRTrackMaterials.CRTrackType.MONORAIL ^ bogeyBlock instanceof InvisibleMonoBogeyBlock;
   }

   public static Optional<BogeyStyle> getMapped(BogeyStyle from, TrackType toType) {
      return getMappedRecursive(from, toType, false);
   }

   private static Optional<BogeyStyle> getMappedRecursive(BogeyStyle from, TrackType toType, boolean recursive) {
      if (getNextBlock(from).getValidPathfindingTypes(from).contains(toType)) {
         return Optional.of(from);
      } else {
         Pair<BogeyStyle, TrackType> key = Pair.of(from, toType);
         if (STYLES_FOR_GAUGES.containsKey(key)) {
            return Optional.of(STYLES_FOR_GAUGES.get(key));
         } else if (toType == TrackType.STANDARD && STYLES_TO_STANDARD_GAUGE.containsKey(from)) {
            return Optional.of(STYLES_TO_STANDARD_GAUGE.get(from));
         } else {
            return toType != TrackType.STANDARD && !recursive
               ? getMappedRecursive(from, TrackType.STANDARD, true).flatMap(standardStyle -> getMappedRecursive(standardStyle, toType, true))
               : Optional.empty();
         }
      }
   }

   public static Optional<BogeyStyle> getMapped(BogeyStyle from, TrackType toType, boolean forceFit) {
      Optional<BogeyStyle> mapped = getMapped(from, toType);
      if (forceFit && (toType != TrackType.STANDARD || !mapped.isEmpty())) {
         return !mapped.isEmpty() && getNextBlock(mapped.get()).getValidPathfindingTypes(mapped.get()).contains(toType)
            ? mapped
            : AllBogeyStyles.BOGEY_STYLES.values().stream().filter(style -> styleFitsTrack(style, toType)).findFirst();
      } else {
         return mapped;
      }
   }

   public static AbstractBogeyBlock<?> getNextBlock(BogeyStyle style) {
      return style.getNextBlock(style.validSizes().stream().max((a, b) -> Float.compare(a.wheelRadius(), b.wheelRadius())).orElseThrow());
   }

   public static void listUnder(BogeyStyle target, BogeyStyle parent) {
      SUB_LISTED_STYLES.add(target);
      List<BogeyStyle> sub = SUB_STYLES.computeIfAbsent(parent, s -> new ArrayList<>());
      if (!sub.contains(target)) {
         sub.add(target);
      }
   }

   public static boolean hideInSelectionMenu(BogeyStyle style) {
      return SUB_LISTED_STYLES.contains(style);
   }

   public static List<BogeyStyle> getSubStyles(BogeyStyle style) {
      return SUB_STYLES.getOrDefault(style, EMPTY);
   }

   public static Builder create(String name, String cycleGroup) {
      return create(Railways.asResource(name), Railways.asResource(cycleGroup)).displayName(Component.translatable("railways.bogeys.styles." + name));
   }

   public static Builder create(String name, ResourceLocation cycleGroup) {
      return create(Railways.asResource(name), cycleGroup);
   }

   public static Builder create(ResourceLocation name, ResourceLocation cycleGroup) {
      return new Builder(name, cycleGroup);
   }

   public static CategoryEntry registerCategory(String name) {
      return registerCategory("railways", name);
   }

   public static CategoryEntry registerCategory(ResourceLocation id) {
      return registerCategory(id.getNamespace(), id.getPath());
   }

   public static CategoryEntry registerCategory(String modid, String name) {
      Component categoryName = Component.translatable(modid + ".gui.bogey_menu.category." + name);
      ResourceLocation categoryId = ResourceLocation.fromNamespaceAndPath(modid, "bogey_menu/category/" + name);
      return BogeyMenuManager.INSTANCE.registerCategory(categoryName, categoryId);
   }

   private static void addToCategory(CategoryEntry category, BogeyStyle style) {
      addToCategory(category, style, 23.0F);
   }

   private static void addToCategory(CategoryEntry category, BogeyStyle style, float scale) {
      String bogeyName = style.id.getPath();
      if (style == AllBogeyStyles.STANDARD) {
         bogeyName = "default";
      }

      ResourceLocation icon = Railways.asResource("textures/gui/bogey_icons/" + bogeyName + "_icon.png");
      BogeyMenuManager.INSTANCE.addToCategory(category, style, icon, scale);
   }

   private static void setScalesForSizes(BogeyStyle style, BogeySize size, float scale) {
      BogeyMenuManager.INSTANCE.setScalesForBogeySizes(style, size, scale);
   }

   public static void register() {
      Railways.LOGGER.info("Registered bogey styles from railways");
      map(AllBogeyStyles.STANDARD, CRTrackMaterials.CRTrackType.WIDE_GAUGE, WIDE_DEFAULT);
      map(AllBogeyStyles.STANDARD, CRTrackMaterials.CRTrackType.NARROW_GAUGE, NARROW_DEFAULT);
      mapReverse(NARROW_DOUBLE_SCOTCH, AllBogeyStyles.STANDARD);
      mapReverse(WIDE_COMICALLY_LARGE, AllBogeyStyles.STANDARD);
      listUnder(WIDE_DEFAULT, AllBogeyStyles.STANDARD);
      listUnder(NARROW_DEFAULT, AllBogeyStyles.STANDARD);
      setScalesForSizes(WIDE_DEFAULT, BogeySizes.SMALL, 20.0F);
      addToCategory(STANDARD_CATEGORY, INVISIBLE);
      addToCategory(STANDARD_CATEGORY, WIDE_COMICALLY_LARGE, 17.0F);
      addToCategory(STANDARD_CATEGORY, AllBogeyStyles.STANDARD);
      addToCategory(STANDARD_CATEGORY, NARROW_DOUBLE_SCOTCH);
      addToCategory(SINGLEAXLE_CATEGORY, SINGLEAXLE);
      addToCategory(SINGLEAXLE_CATEGORY, COILSPRING);
      addToCategory(SINGLEAXLE_CATEGORY, LEAFSPRING);
      addToCategory(SINGLEAXLE_CATEGORY, MEDIUM_SINGLE_WHEEL);
      addToCategory(SINGLEAXLE_CATEGORY, MEDIUM_2_0_2_TRAILING);
      addToCategory(DOUBLEAXLE_CATEGORY, MODERN);
      addToCategory(DOUBLEAXLE_CATEGORY, BLOMBERG);
      addToCategory(DOUBLEAXLE_CATEGORY, Y25);
      addToCategory(DOUBLEAXLE_CATEGORY, FREIGHT);
      addToCategory(DOUBLEAXLE_CATEGORY, PASSENGER);
      addToCategory(DOUBLEAXLE_CATEGORY, ARCHBAR);
      addToCategory(DOUBLEAXLE_CATEGORY, MEDIUM_STANDARD);
      addToCategory(DOUBLEAXLE_CATEGORY, MEDIUM_4_0_4_TRAILING);
      addToCategory(DOUBLEAXLE_CATEGORY, LARGE_CREATE_STYLED_0_4_0);
      addToCategory(TRIPLEAXLE_CATEGORY, HEAVYWEIGHT, 20.0F);
      addToCategory(TRIPLEAXLE_CATEGORY, RADIAL, 20.0F);
      addToCategory(TRIPLEAXLE_CATEGORY, MEDIUM_6_0_6_TRAILING, 20.0F);
      addToCategory(TRIPLEAXLE_CATEGORY, MEDIUM_6_0_6_TENDER, 20.0F);
      addToCategory(TRIPLEAXLE_CATEGORY, LARGE_CREATE_STYLED_0_6_0, 20.0F);
      addToCategory(QUADRUPLEAXLE_CATEGORY, MEDIUM_QUADRUPLE_WHEEL, 19.0F);
      addToCategory(QUADRUPLEAXLE_CATEGORY, MEDIUM_8_0_8_TENDER, 19.0F);
      addToCategory(QUADRUPLEAXLE_CATEGORY, LARGE_CREATE_STYLED_0_8_0, 17.0F);
      addToCategory(QUINTUPLEAXLE_CATEGORY, MEDIUM_QUINTUPLE_WHEEL, 17.0F);
      addToCategory(QUINTUPLEAXLE_CATEGORY, MEDIUM_10_0_10_TENDER, 17.0F);
      addToCategory(QUINTUPLEAXLE_CATEGORY, LARGE_CREATE_STYLED_0_10_0, 15.0F);
      addToCategory(SEXTUPLEAXLE_CATEGORY, LARGE_CREATE_STYLED_0_12_0, 13.0F);
      if (Utils.isDevEnv()) {
         CategoryEntry ALL_TEST_CATEGORY = registerCategory("railways", "all_test");

         for (BogeyStyle style : AllBogeyStyles.BOGEY_STYLES.values()) {
            if (!hideInSelectionMenu(style)) {
               addToCategory(ALL_TEST_CATEGORY, style);
            }
         }
      }
   }
}
