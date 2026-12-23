package top.cnpcplus.drop.fx;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.drop.DropRecipeData;

public final class DropFxCaps {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final int MAX_CONFIGS_PER_RECIPE = 16;
   public static final int MAX_SHAPES_PER_CONFIG = 32;
   public static final int MAX_DURATION_TICKS = 1200;
   public static final int MAX_POINTS_PER_SHAPE = 256;
   public static final int MAX_INSTANCES_PER_LEVEL = 32;
   public static final int POINT_BUDGET_PER_INSTANCE_TICK = 256;
   public static final int POINT_BUDGET_PER_LEVEL_TICK = 1024;
   public static final int POINT_CACHE_MAX = 512;

   private DropFxCaps() {
   }

   public static int pointsFor(double density) {
      int n = (int)Math.round(density * 16.0);
      return Math.max(1, Math.min(256, n));
   }

   public static void sanitize(DropRecipeData recipe) {
      sanitize(recipe.fxs, "配方 id=" + recipe.id);
   }

   public static void sanitize(List<DropFxConfig> fxs, String source) {
      for (int i = fxs.size() - 1; i > 0; i--) {
         DropFxConfig c = fxs.get(i);
         if (c == null) {
            fxs.remove(i);
         } else {
            for (int j = 0; j < i; j++) {
               DropFxConfig first = fxs.get(j);
               if (first != null && first.particleId.equals(c.particleId)) {
                  LOGGER.debug("[drop-fx] {} 合并重复粒子配置 {}（{} 个形状并入首份，236 拍板防影子执行）", new Object[]{source, c.particleId, c.shapes.size()});
                  first.shapes.addAll(c.shapes);
                  fxs.remove(i);
                  break;
               }
            }
         }
      }

      if (fxs.size() > 16) {
         LOGGER.debug("[drop-fx] {} 粒子配置数 {} 超上限，截断至 {}", new Object[]{source, fxs.size(), 16});

         while (fxs.size() > 16) {
            fxs.remove(fxs.size() - 1);
         }
      }

      for (DropFxConfig c : fxs) {
         for (ShapePreset p : c.shapes) {
            p.withDefaults();
            if (p.durationTicks > 1200) {
               LOGGER.debug("[drop-fx] {} 形状时长 {} 超上限，截断至 {}", new Object[]{source, p.durationTicks, 1200});
               p.durationTicks = 1200;
            }
         }

         for (int i = c.shapes.size() - 1; i > 0; i--) {
            ShapeType t = c.shapes.get(i).type;
            boolean dup = false;

            for (int j = 0; j < i; j++) {
               if (c.shapes.get(j).type == t) {
                  dup = true;
                  break;
               }
            }

            if (dup) {
               LOGGER.debug("[drop-fx] {} 粒子 {} 去除同类型重复形状 {} (236 拍板，type 级)", new Object[]{source, c.particleId, t.name()});
               c.shapes.remove(i);
            }
         }

         if (c.shapes.size() > 32) {
            LOGGER.debug("[drop-fx] {} 粒子 {} 形状数 {} 超上限，截断至 {}", new Object[]{source, c.particleId, c.shapes.size(), 32});

            while (c.shapes.size() > 32) {
               c.shapes.remove(c.shapes.size() - 1);
            }
         }
      }

      for (int i = fxs.size() - 1; i >= 0; i--) {
         if (fxs.get(i).shapes.isEmpty()) {
            fxs.remove(i);
         }
      }
   }

   public static List<DropFxConfig> newList() {
      return new ArrayList<>();
   }
}
