package com.moulberry.axiom.tools.script_brush;

import com.moulberry.axiom.DefaultBlocks;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.widgets.SelectBlockWidget;
import com.moulberry.axiom.mask.LuaHelper;
import imgui.moulberry92.ImGui;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_5321;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_6880.class_6883;

public class ScriptArgument {
   public String name;
   public ScriptArgument.Type type;
   public Object value;
   public String category = null;
   private float floatMin = 0.0F;
   private float floatMax = 1.0F;
   private int intMin = 0;
   private int intMax = 64;

   public ScriptArgument(String name, ScriptArgument.Type type, Object value) {
      this.name = name;
      this.type = type;
      this.value = value;
   }

   public static ScriptArgument parse(String id, String args) {
      if (id == null) {
         return null;
      }

      switch (id.toLowerCase(Locale.ROOT)) {
         case "blockstate":
            String name = "Block";
            class_2680 defaultBlock = class_2246.field_10340.method_9564();
            if (args != null) {
               String[] split = args.split(",");
               if (split.length >= 1) {
                  name = split[0].trim();
               }

               if (split.length >= 2) {
                  class_2960 location = class_2960.method_12829(split[1].trim());
                  if (location != null) {
                     Optional<class_6883<class_2248>> holder = class_7923.field_41175.method_40264(class_5321.method_29179(class_7924.field_41254, location));
                     if (holder.isPresent()) {
                        defaultBlock = DefaultBlocks.forBlock((class_2248)holder.get().comp_349());
                     }
                  }
               }
            }

            return new ScriptArgument(name, ScriptArgument.Type.BLOCK_STATE, defaultBlock);
         case "boolean":
            String name = "Boolean";
            boolean defaultValue = false;
            if (args != null) {
               String[] split = args.split(",");
               if (split.length >= 1) {
                  name = split[0].trim();
               }

               if (split.length >= 2) {
                  defaultValue = split[1].trim().equalsIgnoreCase("true");
               }
            }

            return new ScriptArgument(name, ScriptArgument.Type.BOOLEAN, defaultValue);
         case "float":
            String name = "Float";
            float defaultValue = 0.5F;
            float floatMin = 0.0F;
            float floatMax = 1.0F;
            if (args != null) {
               String[] split = args.split(",");
               if (split.length >= 1) {
                  name = split[0].trim();
               }

               if (split.length >= 2) {
                  try {
                     defaultValue = Float.parseFloat(split[1].trim());
                  } catch (NumberFormatException var15) {
                  }

                  floatMin = Math.min(floatMin, defaultValue);
                  floatMax = Math.max(floatMax, defaultValue);
               }

               if (split.length >= 3) {
                  try {
                     floatMin = Float.parseFloat(split[2].trim());
                  } catch (NumberFormatException var14) {
                  }
               }

               if (split.length >= 4) {
                  try {
                     floatMax = Float.parseFloat(split[3].trim());
                  } catch (NumberFormatException var13) {
                  }
               }
            }

            ScriptArgument scriptArgument = new ScriptArgument(name, ScriptArgument.Type.FLOAT, defaultValue);
            scriptArgument.floatMin = floatMin;
            scriptArgument.floatMax = floatMax;
            return scriptArgument;
         case "int":
            String name = "Integer";
            int defaultValue = 0;
            int intMin = 0;
            int intMax = 64;
            if (args != null) {
               String[] split = args.split(",");
               if (split.length >= 1) {
                  name = split[0].trim();
               }

               if (split.length >= 2) {
                  try {
                     defaultValue = Integer.parseInt(split[1].trim());
                  } catch (NumberFormatException var12) {
                  }

                  intMin = Math.min(intMin, defaultValue);
                  intMax = Math.max(intMax, defaultValue);
               }

               if (split.length >= 3) {
                  try {
                     intMin = Integer.parseInt(split[2].trim());
                  } catch (NumberFormatException var11) {
                  }
               }

               if (split.length >= 4) {
                  try {
                     intMax = Integer.parseInt(split[3].trim());
                  } catch (NumberFormatException var10) {
                  }
               }
            }

            ScriptArgument scriptArgument = new ScriptArgument(name, ScriptArgument.Type.INT, defaultValue);
            scriptArgument.intMin = intMin;
            scriptArgument.intMax = intMax;
            return scriptArgument;
         default:
            return null;
      }
   }

   public void displayImgui(SelectBlockWidget selectBlockWidget, int id) {
      switch (this.type) {
         case BLOCK_STATE:
            CustomBlockState blockState = (CustomBlockState)this.value;
            this.value = ImGuiHelper.blockStateWidget(selectBlockWidget, blockState, this.name, id);
            break;
         case BOOLEAN:
            boolean boolValue = (Boolean)this.value;
            ImGui.pushID(id);
            if (ImGui.checkbox(this.name, boolValue)) {
               this.value = !boolValue;
            }

            ImGui.popID();
            break;
         case FLOAT:
            float[] floatValue = new float[]{(Float)this.value};
            ImGui.pushID(id);
            if (ImGui.sliderFloat(this.name, floatValue, this.floatMin, this.floatMax)) {
               this.value = floatValue[0];
            }

            ImGui.popID();
            break;
         case INT:
            int[] intValue = new int[]{(Integer)this.value};
            ImGui.pushID(id);
            if (ImGui.sliderInt(this.name, intValue, this.intMin, this.intMax)) {
               this.value = intValue[0];
            }

            ImGui.popID();
      }
   }

   public String toLuaString() {
      switch (this.type) {
         case BLOCK_STATE:
            return String.valueOf(LuaHelper.stateToInternalId(((CustomBlockState)this.value).getVanillaState()));
         case BOOLEAN:
         case FLOAT:
         case INT:
            return String.valueOf(this.value);
         default:
            return "";
      }
   }

   public enum Type {
      BLOCK_STATE,
      BOOLEAN,
      FLOAT,
      INT;
   }
}
