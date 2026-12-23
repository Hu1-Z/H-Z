package com.moulberry.axiom.datagen;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_1767;
import net.minecraft.class_2248;
import net.minecraft.class_2261;
import net.minecraft.class_2356;
import net.minecraft.class_2362;
import net.minecraft.class_2381;
import net.minecraft.class_2420;
import net.minecraft.class_2960;
import net.minecraft.class_6862;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_7225.class_7874;

public class ColourBlockTagGenerator {
   private static class_2248 get(class_2960 resourceLocation) {
      return (class_2248)class_7923.field_41175.method_10223(resourceLocation);
   }

   public static void addTags(class_7874 arg, AxiomTagCreator<class_2248> builderFunction) {
      Map<class_1767, LinkedHashSet<class_2248>> map = new LinkedHashMap<>();

      for (class_1767 dyeColor : class_1767.values()) {
         LinkedHashSet<class_2248> set = map.computeIfAbsent(dyeColor, k -> new LinkedHashSet<>());
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_banner")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_concrete_powder")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_concrete")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_bed")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_stained_glass")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_stained_glass_pane")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_wool")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_carpet")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_terracotta")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_banner")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_wall_banner")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_shulker_box")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_glazed_terracotta")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_candle")));
         set.add(get(class_2960.method_60655("minecraft", dyeColor + "_candle_cake")));
      }

      label153:
      for (class_2248 block : class_7923.field_41175) {
         for (LinkedHashSet<class_2248> value : map.values()) {
            if (value.contains(block)) {
               continue label153;
            }
         }

         String path = block.method_40142().method_40237().method_29177().method_12832();
         if (!path.contains("red_sand")
            && !path.contains("red_nether")
            && !path.equals("blue_ice")
            && !path.equals("pink_petals")
            && !path.equals("red_shrub")
            && !(block instanceof class_2356)
            && !(block instanceof class_2362)
            && !(block instanceof class_2420)
            && !(block instanceof class_2381)
            && !(block instanceof class_2261)) {
            for (class_1767 dyeColor : class_1767.values()) {
               String color = dyeColor.method_7792();
               if ((!color.equals("red") || !path.contains("powered"))
                  && (!color.equals("red") || !path.contains("redstone"))
                  && (!color.equals("lime") || !path.contains("slime"))
                  && (!color.equals("black") || !path.contains("blackstone"))
                  && (!color.equals("red") || !path.contains("weathered"))
                  && !path.contains("poplar_leaves")
                  && path.contains(color)) {
                  throw new RuntimeException(block + " contains '" + dyeColor + "' are you sure it's not part of the color:" + dyeColor + " tag?");
               }
            }
         }
      }

      AxiomTagAppender<class_2248> coloredBlocksBuilder = builderFunction.create(
         class_6862.method_40092(class_7924.field_41254, class_2960.method_60655("axiom", "colored_blocks"))
      );

      for (Entry<class_1767, LinkedHashSet<class_2248>> entry : map.entrySet()) {
         class_6862<class_2248> key = class_6862.method_40092(class_7924.field_41254, class_2960.method_60655("color", entry.getKey().method_7792()));
         AxiomTagAppender<class_2248> builder = builderFunction.create(key);

         for (class_2248 block : entry.getValue()) {
            builder.add(block);
         }

         coloredBlocksBuilder.addTag(key);
      }
   }
}
