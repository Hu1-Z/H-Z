package org.admany.taczt.platform.fabric.v21.client.gpu;

import java.nio.IntBuffer;
import java.util.BitSet;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryStack;

final class IrisTextureUnits {
   private IrisTextureUnits() {
   }

   static IrisTextureUnits.Pair forProgram(int program) {
      int vertexUnits = GL11.glGetInteger(35660);
      if (vertexUnits < 2) {
         return null;
      }

      BitSet occupied = new BitSet(vertexUnits);
      int count = GL20.glGetProgrami(program, 35718);
      MemoryStack stack = MemoryStack.stackPush();

      try {
         IntBuffer size = stack.mallocInt(1);
         IntBuffer type = stack.mallocInt(1);

         for (int i = 0; i < count; i++) {
            String name = GL20.glGetActiveUniform(program, i, size, type);
            if (!name.startsWith("taczt_") && isSampler(type.get(0))) {
               for (int element = 0; element < size.get(0); element++) {
                  String indexed = size.get(0) > 1 ? name.replace("[0]", "[" + element + "]") : name;
                  int location = GL20.glGetUniformLocation(program, indexed);
                  if (location >= 0) {
                     int unit = GL20.glGetUniformi(program, location);
                     if (unit >= 0 && unit < vertexUnits) {
                        occupied.set(unit);
                     }
                  }
               }
            }
         }
      } catch (Throwable var14) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var13) {
               var14.addSuppressed(var13);
            }
         }

         throw var14;
      }

      if (stack != null) {
         stack.close();
      }

      return select(vertexUnits, occupied);
   }

   static IrisTextureUnits.Pair select(int vertexUnits, BitSet occupied) {
      for (int source = vertexUnits - 1; source >= 0; source--) {
         if (!occupied.get(source)) {
            for (int palette = source - 1; palette >= 0; palette--) {
               if (!occupied.get(palette)) {
                  return new IrisTextureUnits.Pair(source, palette);
               }
            }
         }
      }

      return null;
   }

   private static boolean isSampler(int type) {
      return switch (type) {
         case 35677, 35678, 35679, 35680, 35681, 35682, 35683, 35684, 36288, 36289, 36290, 36291, 36292, 36297, 36298, 36299, 36300, 36301, 36302, 36303, 36304, 36305, 36306, 36307, 36308, 36309, 36310, 36311, 36312, 36876, 36877 -> true;
         default -> false;
      };
   }

   record Pair(int source, int palette) {
   }
}
