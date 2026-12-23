package top.cnpcplus.script.tools;

import java.util.List;

public final class ScriptUI {
   public final ScriptUI.Scale Scale = new ScriptUI.Scale();
   public final ScriptUI.Layout Layout = new ScriptUI.Layout();

   public ScriptUI.Size2 size(double width, double height) {
      return new ScriptUI.Size2(width, height);
   }

   public ScriptUI.Point2 point(double x, double y) {
      return new ScriptUI.Point2(x, y);
   }

   public ScriptUI.Rect rect(double x, double y, double width, double height) {
      return new ScriptUI.Rect(x, y, width, height);
   }

   public ScriptUI.Insets insets(double top, double right, double bottom, double left) {
      return new ScriptUI.Insets(top, right, bottom, left);
   }

   public ScriptUI.Constraints constraints(double minWidth, double maxWidth, double minHeight, double maxHeight) {
      if (minWidth >= 0.0 && minWidth <= maxWidth && minHeight >= 0.0 && minHeight <= maxHeight) {
         return new ScriptUI.Constraints(minWidth, maxWidth, minHeight, maxHeight);
      } else {
         throw new IllegalArgumentException("Invalid constraints");
      }
   }

   public record Constraints(double minWidth, double maxWidth, double minHeight, double maxHeight) {
   }

   public record Insets(double top, double right, double bottom, double left) {
   }

   public static final class Layout {
      public ScriptUI.Rect center(ScriptUI.Rect parent, ScriptUI.Size2 size) {
         return this.align(parent, size, "CENTER");
      }

      public ScriptUI.Rect align(ScriptUI.Rect parent, ScriptUI.Size2 size, String alignment) {
         double x = parent.width - size.width;
         double y = parent.height - size.height;

         return switch (alignment) {
            case "TOP_LEFT" -> new ScriptUI.Rect(parent.x, parent.y, size.width, size.height);
            case "TOP" -> new ScriptUI.Rect(parent.x + x / 2.0, parent.y, size.width, size.height);
            case "TOP_RIGHT" -> new ScriptUI.Rect(parent.x + x, parent.y, size.width, size.height);
            case "LEFT" -> new ScriptUI.Rect(parent.x, parent.y + y / 2.0, size.width, size.height);
            case "CENTER" -> new ScriptUI.Rect(parent.x + x / 2.0, parent.y + y / 2.0, size.width, size.height);
            case "RIGHT" -> new ScriptUI.Rect(parent.x + x, parent.y + y / 2.0, size.width, size.height);
            case "BOTTOM_LEFT" -> new ScriptUI.Rect(parent.x, parent.y + y, size.width, size.height);
            case "BOTTOM" -> new ScriptUI.Rect(parent.x + x / 2.0, parent.y + y, size.width, size.height);
            case "BOTTOM_RIGHT" -> new ScriptUI.Rect(parent.x + x, parent.y + y, size.width, size.height);
            default -> throw new IllegalArgumentException("Unknown alignment");
         };
      }

      public ScriptUI.Rect anchor(ScriptUI.Rect parent, ScriptUI.Size2 size, String anchor, ScriptUI.Point2 offset) {
         ScriptUI.Rect rect = this.align(parent, size, anchor);
         return new ScriptUI.Rect(rect.x + offset.x, rect.y + offset.y, rect.width, rect.height);
      }

      public ScriptUI.Rect inset(ScriptUI.Rect rect, ScriptUI.Insets inset) {
         return new ScriptUI.Rect(
            rect.x + inset.left,
            rect.y + inset.top,
            Math.max(0.0, rect.width - inset.left - inset.right),
            Math.max(0.0, rect.height - inset.top - inset.bottom)
         );
      }

      public ScriptUI.Rect expand(ScriptUI.Rect rect, ScriptUI.Insets inset) {
         return this.inset(rect, new ScriptUI.Insets(-inset.top, -inset.right, -inset.bottom, -inset.left));
      }

      public ScriptUI.Rect clamp(ScriptUI.Rect rect, ScriptUI.Rect bounds) {
         double w = Math.min(rect.width, bounds.width);
         double h = Math.min(rect.height, bounds.height);
         return new ScriptUI.Rect(
            Math.max(bounds.x, Math.min(rect.x, bounds.x + bounds.width - w)), Math.max(bounds.y, Math.min(rect.y, bounds.y + bounds.height - h)), w, h
         );
      }

      public ScriptUI.Size2 fit(ScriptUI.Size2 size, ScriptUI.Constraints limits) {
         return new ScriptUI.Size2(
            Math.max(limits.minWidth, Math.min(size.width, limits.maxWidth)), Math.max(limits.minHeight, Math.min(size.height, limits.maxHeight))
         );
      }

      public List<ScriptUI.Rect> split(ScriptUI.Rect rect, String direction, double ratio, double gap) {
         if (ratio >= 0.0 && ratio <= 1.0 && gap >= 0.0 && (direction.equals("HORIZONTAL") || direction.equals("VERTICAL"))) {
            boolean horizontal = direction.equals("HORIZONTAL");
            double space = horizontal ? rect.width : rect.height;
            gap = Math.min(gap, space);
            double first = (space - gap) * ratio;
            double second = space - gap - first;
            return horizontal
               ? List.of(new ScriptUI.Rect(rect.x, rect.y, first, rect.height), new ScriptUI.Rect(rect.x + first + gap, rect.y, second, rect.height))
               : List.of(new ScriptUI.Rect(rect.x, rect.y, rect.width, first), new ScriptUI.Rect(rect.x, rect.y + first + gap, rect.width, second));
         } else {
            throw new IllegalArgumentException("Invalid split");
         }
      }
   }

   public record Point2(double x, double y) {
   }

   public record Rect(double x, double y, double width, double height) {
   }

   public static final class Scale {
      public double toGui(double value, double scale) {
         this.positiveScale(scale);
         return value / scale;
      }

      public double toScreen(double value, double scale) {
         this.positiveScale(scale);
         return value * scale;
      }

      private void positiveScale(double scale) {
         if (!Double.isFinite(scale) || scale <= 0.0) {
            throw new IllegalArgumentException("Scale must be finite and positive");
         }
      }
   }

   public record Size2(double width, double height) {
   }
}
