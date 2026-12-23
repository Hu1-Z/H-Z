package com.moulberry.axiom.block_maps;

import com.moulberry.axiom.capabilities.ReplaceMode;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.utils.BlockShapeUpdater;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1743;
import net.minecraft.class_1767;
import net.minecraft.class_1922;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2478;
import net.minecraft.class_2504;
import net.minecraft.class_2506;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_4719;
import net.minecraft.class_4778;
import net.minecraft.class_5793;
import net.minecraft.class_5794;
import net.minecraft.class_5815;
import net.minecraft.class_7713;
import net.minecraft.class_7715;
import net.minecraft.class_7923;
import net.minecraft.class_5794.class_5796;
import org.jetbrains.annotations.Nullable;

public class FamilyMap {
   private static Map<class_2248, class_2248> AXE_STRIPPABLES = class_1743.field_7898;
   private static final Map<class_2248, FamilyMap.AxiomBlockFamily> ANY_BLOCK_TO_FAMILY_MAP = new HashMap<>();
   private static final Map<class_2248, FamilyMap.AxiomBlockFamily> BASE_BLOCK_TO_FAMILY_MAP = new HashMap<>();
   private static final Map<class_2248, FamilyMap.AxiomBlockVariant> BLOCK_TO_VARIANT_MAP = new HashMap<>();
   private static final Map<class_5796, FamilyMap.AxiomBlockVariant> AXIOM_VARIANTS = new HashMap<>();
   private static final Map<FamilyMap.AxiomBlockVariant, Map<FamilyMap.AxiomBlockVariant, FamilyMap.VariantConverter>> variantConverters;

   public static FamilyMap.AxiomBlockFamily getFamilyFor(class_2248 block) {
      return ANY_BLOCK_TO_FAMILY_MAP.get(block);
   }

   public static FamilyMap.AxiomBlockFamily getFamilyForBase(class_2248 block) {
      return BASE_BLOCK_TO_FAMILY_MAP.get(block);
   }

   public static FamilyMap.AxiomBlockVariant getVariantFor(class_2248 block) {
      return BLOCK_TO_VARIANT_MAP.get(block);
   }

   public static class_2680 typeReplace(class_2680 from, FamilyMap.AxiomBlockFamily to, class_2338 pos, class_1922 level) {
      FamilyMap.AxiomBlockVariant variant = getVariantFor(from.method_26204());
      if (!BASE_BLOCK_TO_FAMILY_MAP.containsKey(from.method_26204()) && variant != null) {
         class_2680 toState = null;
         class_2248 toBlock = to.getVariant(variant);
         if (toBlock == null) {
            Map<FamilyMap.AxiomBlockVariant, FamilyMap.VariantConverter> converters = getVariantConverters(variant);
            if (converters != null) {
               for (Entry<FamilyMap.AxiomBlockVariant, FamilyMap.VariantConverter> entry : converters.entrySet()) {
                  toBlock = to.getVariant(entry.getKey());
                  if (toBlock != null) {
                     toState = toBlock.method_9564();

                     for (class_2769<?> property : from.method_28501()) {
                        if (toState.method_28498(property)) {
                           toState = ReplaceMode.copyProperty((CustomBlockState)from, toState, property);
                        }
                     }

                     toState = entry.getValue().convert(from, toState, pos, level);
                     break;
                  }
               }
            }
         } else {
            toState = toBlock.method_9564();

            for (class_2769<?> property : from.method_28501()) {
               if (toState.method_28498(property)) {
                  toState = ReplaceMode.copyProperty((CustomBlockState)from, toState, property);
               }
            }
         }

         return toState;
      } else {
         class_2680 toState = to.getBaseBlock().method_9564();

         for (class_2769<?> property : from.method_28501()) {
            if (toState.method_28498(property)) {
               toState = ReplaceMode.copyProperty((CustomBlockState)from, toState, property);
            }
         }

         return toState;
      }
   }

   public static Map<FamilyMap.AxiomBlockVariant, FamilyMap.VariantConverter> getVariantConverters(FamilyMap.AxiomBlockVariant variant) {
      return variantConverters.get(variant);
   }

   static {
      boolean throwErrors = FabricLoader.getInstance().isDevelopmentEnvironment();

      for (class_5796 variant : class_5796.values()) {
         AXIOM_VARIANTS.put(variant, new FamilyMap.VanillaBlockVariant(variant));
      }

      Map<class_4719, FamilyMap.VanillaBlockFamily> familiesForSignType = new HashMap<>();
      TreeMap<class_2248, FamilyMap.AxiomBlockFamily> familiesToRegister = new TreeMap<>(Comparator.comparingInt(class_7923.field_41175::method_10206));
      class_5793.method_33467().forEach(blockFamily -> {
         FamilyMap.VanillaBlockFamily vanillaBlockFamily = new FamilyMap.VanillaBlockFamily(blockFamily, new HashMap<>());
         if (blockFamily.method_33470(class_5796.field_28538) instanceof class_2478 signBlock) {
            familiesForSignType.put(signBlock.method_24025(), vanillaBlockFamily);
         }

         familiesToRegister.put(blockFamily.method_33469(), vanillaBlockFamily);
      });
      EnumMap<class_1767, class_2248> fullGlassBlocks = new EnumMap<>(class_1767.class);
      EnumMap<class_1767, class_2248> glassPaneBlocks = new EnumMap<>(class_1767.class);
      EnumMap<class_1767, class_2248> woolBlocks = new EnumMap<>(class_1767.class);
      woolBlocks.put(class_1767.field_7952, class_2246.field_10446);
      woolBlocks.put(class_1767.field_7946, class_2246.field_10095);
      woolBlocks.put(class_1767.field_7958, class_2246.field_10215);
      woolBlocks.put(class_1767.field_7951, class_2246.field_10294);
      woolBlocks.put(class_1767.field_7947, class_2246.field_10490);
      woolBlocks.put(class_1767.field_7961, class_2246.field_10028);
      woolBlocks.put(class_1767.field_7954, class_2246.field_10459);
      woolBlocks.put(class_1767.field_7944, class_2246.field_10423);
      woolBlocks.put(class_1767.field_7967, class_2246.field_10222);
      woolBlocks.put(class_1767.field_7955, class_2246.field_10619);
      woolBlocks.put(class_1767.field_7945, class_2246.field_10259);
      woolBlocks.put(class_1767.field_7966, class_2246.field_10514);
      woolBlocks.put(class_1767.field_7957, class_2246.field_10113);
      woolBlocks.put(class_1767.field_7942, class_2246.field_10170);
      woolBlocks.put(class_1767.field_7964, class_2246.field_10314);
      woolBlocks.put(class_1767.field_7963, class_2246.field_10146);
      EnumMap<class_1767, class_2248> woolCarpetBlocks = new EnumMap<>(class_1767.class);
      EnumMap<class_1767, class_2248> bedBlocks = new EnumMap<>(class_1767.class);

      for (class_2248 block : class_7923.field_41175) {
         try {
            if (block instanceof class_2506 stainedGlassBlock) {
               if (stainedGlassBlock.method_10622() != null) {
                  fullGlassBlocks.put(stainedGlassBlock.method_10622(), block);
               }
            } else if (block instanceof class_2504 stainedGlassPaneBlock) {
               if (stainedGlassPaneBlock.method_10622() != null) {
                  glassPaneBlocks.put(stainedGlassPaneBlock.method_10622(), block);
               }
            } else if (block instanceof class_7713 ceilingHangingSignBlock) {
               FamilyMap.VanillaBlockFamily family = familiesForSignType.get(ceilingHangingSignBlock.method_24025());
               if (family != null) {
                  family.additionalVariants.put(FamilyMap.CustomVariants.CEILING_HANGING_SIGN, block);
               }
            } else if (block instanceof class_7715 wallHangingSignBlock) {
               FamilyMap.VanillaBlockFamily family = familiesForSignType.get(wallHangingSignBlock.method_24025());
               if (family != null) {
                  family.additionalVariants.put(FamilyMap.CustomVariants.WALL_HANGING_SIGN, block);
               }
            } else if (block instanceof class_5815 woolCarpetBlock) {
               if (woolCarpetBlock.method_33635() != null) {
                  woolCarpetBlocks.put(woolCarpetBlock.method_33635(), block);
               }
            } else if (block instanceof class_2244 bedBlock && bedBlock.method_9487() != null) {
               bedBlocks.put(bedBlock.method_9487(), block);
            }
         } catch (Exception var17) {
         }
      }

      for (class_1767 dyeColor : class_1767.values()) {
         class_2248 base = fullGlassBlocks.get(dyeColor);
         class_2248 pane = glassPaneBlocks.get(dyeColor);
         if (base != null && pane != null && !familiesToRegister.containsKey(base)) {
            FamilyMap.CustomBlockFamily family = new FamilyMap.CustomBlockFamily(base, Map.of(FamilyMap.CustomVariants.PANE, pane));
            familiesToRegister.put(base, family);
         }
      }

      for (class_1767 dyeColor : class_1767.values()) {
         class_2248 base = woolBlocks.get(dyeColor);
         class_2248 carpet = woolCarpetBlocks.get(dyeColor);
         class_2248 bed = bedBlocks.get(dyeColor);
         if (base != null && carpet != null && bed != null && !familiesToRegister.containsKey(base)) {
            FamilyMap.CustomBlockFamily family = new FamilyMap.CustomBlockFamily(
               base, Map.of(FamilyMap.CustomVariants.CARPET, carpet, FamilyMap.CustomVariants.BED, bed)
            );
            familiesToRegister.put(base, family);
         }
      }

      if (!familiesToRegister.containsKey(class_2246.field_10360)) {
         familiesToRegister.put(
            class_2246.field_10360,
            new FamilyMap.CustomBlockFamily(class_2246.field_10360, Map.of(AXIOM_VARIANTS.get(class_5796.field_28539), class_2246.field_10136))
         );
      }

      if (!familiesToRegister.containsKey(class_2246.field_10033)) {
         familiesToRegister.put(
            class_2246.field_10033, new FamilyMap.CustomBlockFamily(class_2246.field_10033, Map.of(FamilyMap.CustomVariants.PANE, class_2246.field_10285))
         );
      }

      List<FamilyMap$1BaseWoodSet> woods = new ArrayList<>();
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_10126, class_2246.field_10431, class_2246.field_10161));
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_10178, class_2246.field_10010, class_2246.field_10075));
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_9999, class_2246.field_10533, class_2246.field_10218));
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_42733, class_2246.field_42729, class_2246.field_42751));
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_10307, class_2246.field_10511, class_2246.field_10148));
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_10303, class_2246.field_10306, class_2246.field_10334));
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_10155, class_2246.field_10037, class_2246.field_9975));
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_22503, class_2246.field_22111, class_2246.field_22127));
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_22505, class_2246.field_22118, class_2246.field_22126));
      woods.add(new FamilyMap$1BaseWoodSet(class_2246.field_37549, class_2246.field_37545, class_2246.field_37577));

      for (FamilyMap$1BaseWoodSet woodSet : woods) {
         HashMap<FamilyMap.AxiomBlockVariant, class_2248> variants = new HashMap<>();
         variants.put(FamilyMap.CustomVariants.LOG, woodSet.log);
         class_2248 strippedLog = AXE_STRIPPABLES.get(woodSet.log);
         if (strippedLog != null) {
            variants.put(FamilyMap.CustomVariants.STRIPPED_LOG, strippedLog);
         }

         class_2248 strippedWood = AXE_STRIPPABLES.get(woodSet.wood);
         if (strippedWood != null) {
            variants.put(FamilyMap.CustomVariants.STRIPPED_WOOD, strippedWood);
         }

         if (familiesToRegister.get(woodSet.plank) instanceof FamilyMap.VanillaBlockFamily vanillaBlockFamily) {
            for (Entry<class_5796, class_2248> entry : vanillaBlockFamily.family.method_33474().entrySet()) {
               variants.put(AXIOM_VARIANTS.get(entry.getKey()), entry.getValue());
            }

            variants.putAll(vanillaBlockFamily.additionalVariants);
         }

         FamilyMap.CustomBlockFamily family = new FamilyMap.CustomBlockFamily(woodSet.wood, variants);
         familiesToRegister.put(woodSet.wood, family);
      }

      if (throwErrors) {
         for (Entry<class_2248, class_2248> entry : AXE_STRIPPABLES.entrySet()) {
            if (entry.getKey() != class_2246.field_41072 && entry.getKey().method_40142().method_40237().method_29177().method_12836().equals("minecraft")) {
               boolean present = false;

               for (FamilyMap$1BaseWoodSet wood : woods) {
                  if (wood.wood == entry.getKey() || wood.log == entry.getKey()) {
                     present = true;
                     break;
                  }
               }

               if (!present) {
                  throw new RuntimeException("Missing base wood set for " + entry.getKey());
               }
            }
         }
      }

      for (FamilyMap.AxiomBlockFamily family : familiesToRegister.values()) {
         if (family instanceof FamilyMap.VanillaBlockFamily vanillaBlockFamily) {
            if (!BASE_BLOCK_TO_FAMILY_MAP.containsKey(family.getBaseBlock())) {
               ANY_BLOCK_TO_FAMILY_MAP.put(family.getBaseBlock(), family);
               BASE_BLOCK_TO_FAMILY_MAP.put(family.getBaseBlock(), family);
               BLOCK_TO_VARIANT_MAP.remove(family.getBaseBlock());
            }

            for (Entry<class_5796, class_2248> entry : vanillaBlockFamily.family.method_33474().entrySet()) {
               if (!ANY_BLOCK_TO_FAMILY_MAP.containsKey(entry.getValue())) {
                  ANY_BLOCK_TO_FAMILY_MAP.put(entry.getValue(), family);
                  BLOCK_TO_VARIANT_MAP.put(entry.getValue(), AXIOM_VARIANTS.get(entry.getKey()));
               }
            }

            for (Entry<FamilyMap.AxiomBlockVariant, class_2248> entry : vanillaBlockFamily.additionalVariants.entrySet()) {
               if (!ANY_BLOCK_TO_FAMILY_MAP.containsKey(entry.getValue())) {
                  ANY_BLOCK_TO_FAMILY_MAP.put(entry.getValue(), family);
                  BLOCK_TO_VARIANT_MAP.put(entry.getValue(), entry.getKey());
               }
            }
         }
      }

      for (FamilyMap.AxiomBlockFamily family : familiesToRegister.values()) {
         if (family instanceof FamilyMap.CustomBlockFamily custom) {
            if (!BASE_BLOCK_TO_FAMILY_MAP.containsKey(family.getBaseBlock())) {
               ANY_BLOCK_TO_FAMILY_MAP.put(family.getBaseBlock(), family);
               BASE_BLOCK_TO_FAMILY_MAP.put(family.getBaseBlock(), family);
               BLOCK_TO_VARIANT_MAP.remove(family.getBaseBlock());
            }

            for (Entry<FamilyMap.AxiomBlockVariant, class_2248> entry : custom.variants.entrySet()) {
               if (!ANY_BLOCK_TO_FAMILY_MAP.containsKey(entry.getValue())) {
                  ANY_BLOCK_TO_FAMILY_MAP.put(entry.getValue(), family);
                  BLOCK_TO_VARIANT_MAP.put(entry.getValue(), entry.getKey());
               }
            }
         }
      }

      variantConverters = new HashMap<>();
      FamilyMap.VariantConverter identity = (from, to, pos, blockGetter) -> to;
      FamilyMap.VariantConverter fenceToWall = (from, to, pos, blockGetter) -> {
         boolean north = (Boolean)from.method_11654(class_2741.field_12489);
         boolean east = (Boolean)from.method_11654(class_2741.field_12487);
         boolean south = (Boolean)from.method_11654(class_2741.field_12540);
         boolean west = (Boolean)from.method_11654(class_2741.field_12527);
         class_2338 abovePos = pos.method_10084();
         class_2680 above = blockGetter.method_8320(abovePos);
         class_265 aboveVoxelShape = above.method_26220(blockGetter, abovePos).method_20538(class_2350.field_11033);
         to = BlockShapeUpdater.updateWallSides(to, aboveVoxelShape, north, east, south, west);
         return BlockShapeUpdater.updateWallUp(to, above, aboveVoxelShape);
      };
      FamilyMap.VariantConverter wallToFence = (from, to, pos, blockGetter) -> {
         boolean north = from.method_11654(class_2741.field_22175) != class_4778.field_22178;
         boolean east = from.method_11654(class_2741.field_22174) != class_4778.field_22178;
         boolean south = from.method_11654(class_2741.field_22176) != class_4778.field_22178;
         boolean west = from.method_11654(class_2741.field_22177) != class_4778.field_22178;
         to = (class_2680)to.method_11657(class_2741.field_12489, north);
         to = (class_2680)to.method_11657(class_2741.field_12487, east);
         to = (class_2680)to.method_11657(class_2741.field_12540, south);
         return (class_2680)to.method_11657(class_2741.field_12527, west);
      };
      variantConverters.put(
         AXIOM_VARIANTS.get(class_5796.field_28536),
         Map.of(AXIOM_VARIANTS.get(class_5796.field_40592), identity, AXIOM_VARIANTS.get(class_5796.field_28544), fenceToWall)
      );
      variantConverters.put(
         AXIOM_VARIANTS.get(class_5796.field_28544),
         Map.of(AXIOM_VARIANTS.get(class_5796.field_28536), wallToFence, AXIOM_VARIANTS.get(class_5796.field_40592), wallToFence)
      );
      variantConverters.put(AXIOM_VARIANTS.get(class_5796.field_40592), Map.of(AXIOM_VARIANTS.get(class_5796.field_28536), identity));
      variantConverters.put(AXIOM_VARIANTS.get(class_5796.field_40593), Map.of(AXIOM_VARIANTS.get(class_5796.field_28537), identity));
      variantConverters.put(AXIOM_VARIANTS.get(class_5796.field_28537), Map.of(AXIOM_VARIANTS.get(class_5796.field_40593), identity));
   }

   public interface AxiomBlockFamily {
      class_2248 getBaseBlock();

      @Nullable
      class_2248 getVariant(FamilyMap.AxiomBlockVariant var1);
   }

   public interface AxiomBlockVariant {
   }

   private record CustomBlockFamily(class_2248 base, Map<FamilyMap.AxiomBlockVariant, class_2248> variants) implements FamilyMap.AxiomBlockFamily {
      @Override
      public class_2248 getBaseBlock() {
         return this.base;
      }

      @Nullable
      @Override
      public class_2248 getVariant(FamilyMap.AxiomBlockVariant variant) {
         return this.variants.get(variant);
      }
   }

   private enum CustomVariants implements FamilyMap.AxiomBlockVariant {
      PANE,
      CEILING_HANGING_SIGN,
      WALL_HANGING_SIGN,
      CARPET,
      BED,
      LOG,
      WOOD,
      STRIPPED_LOG,
      STRIPPED_WOOD;
   }

   private record VanillaBlockFamily(class_5794 family, Map<FamilyMap.AxiomBlockVariant, class_2248> additionalVariants) implements FamilyMap.AxiomBlockFamily {
      @Override
      public class_2248 getBaseBlock() {
         return this.family.method_33469();
      }

      @Nullable
      @Override
      public class_2248 getVariant(FamilyMap.AxiomBlockVariant variant) {
         if (variant instanceof FamilyMap.VanillaBlockVariant vanilla) {
            class_2248 block = this.family.method_33470(vanilla.variant);
            if (block != null) {
               return block;
            }
         }

         return this.additionalVariants.get(variant);
      }
   }

   private record VanillaBlockVariant(class_5796 variant) implements FamilyMap.AxiomBlockVariant {
   }

   @FunctionalInterface
   public interface VariantConverter {
      class_2680 convert(class_2680 var1, class_2680 var2, class_2338 var3, class_1922 var4);
   }
}
