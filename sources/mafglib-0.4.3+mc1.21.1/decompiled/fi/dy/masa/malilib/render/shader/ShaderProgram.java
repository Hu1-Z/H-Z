package fi.dy.masa.malilib.render.shader;

import fi.dy.masa.malilib.MaLiLib;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.lwjgl.opengl.GL20;

public class ShaderProgram {
   private final Minecraft mc = Minecraft.getInstance();
   private int program;

   public ShaderProgram(String domain, String vertShaderFilename, String fragShaderFilename) {
      try {
         this.init(domain, vertShaderFilename, fragShaderFilename);
      } catch (Exception e) {
         MaLiLib.LOGGER.error("Could not initialize shader program!", e);
         this.program = 0;
      }
   }

   private void init(String domain, String vertShaderFilename, String fragShaderFilename) {
      this.program = GL20.glCreateProgram();
      int vertShader = this.loadAndCompileShader(domain, vertShaderFilename, 35633);
      int fragShader = this.loadAndCompileShader(domain, fragShaderFilename, 35632);
      if (vertShader != 0) {
         GL20.glAttachShader(this.program, vertShader);
      }

      if (fragShader != 0) {
         GL20.glAttachShader(this.program, fragShader);
      }

      GL20.glLinkProgram(this.program);
      if (GL20.glGetProgrami(this.program, 35714) == 0) {
         MaLiLib.LOGGER.error("Could not link shader: {}", GL20.glGetProgramInfoLog(this.program, 1024));
         GL20.glDeleteProgram(this.program);
         this.program = 0;
      } else {
         GL20.glValidateProgram(this.program);
         if (GL20.glGetProgrami(this.program, 35715) == 0) {
            MaLiLib.LOGGER.error("Could not validate shader: {}", GL20.glGetProgramInfoLog(this.program, 1024));
            GL20.glDeleteProgram(this.program);
            this.program = 0;
         }
      }
   }

   private int loadAndCompileShader(String domain, String filename, int shaderType) {
      if (filename == null) {
         return 0;
      } else {
         int handle = GL20.glCreateShader(shaderType);
         if (handle == 0) {
            MaLiLib.LOGGER.error("Could not create shader of type {} for {}: {}", shaderType, filename, GL20.glGetProgramInfoLog(this.program, 1024));
            return 0;
         } else {
            String code = this.loadFile(ResourceLocation.fromNamespaceAndPath(domain, filename));
            if (code == null) {
               GL20.glDeleteShader(handle);
               return 0;
            } else {
               GL20.glShaderSource(handle, code);
               GL20.glCompileShader(handle);
               if (GL20.glGetShaderi(handle, 35713) == 0) {
                  MaLiLib.LOGGER.error("Could not compile shader {}: {}", filename, GL20.glGetShaderInfoLog(this.program, 1024));
                  GL20.glDeleteShader(handle);
                  return 0;
               } else {
                  return handle;
               }
            }
         }
      }
   }

   private String loadFile(ResourceLocation resourceLocation) {
      try {
         Optional<Resource> optional = this.mc.getResourceManager().getResource(resourceLocation);
         if (!optional.isPresent()) {
            return null;
         }

         StringBuilder code = new StringBuilder();
         InputStream inputStream = optional.get().open();
         BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

         String line;
         while ((line = reader.readLine()) != null) {
            code.append(line);
            code.append('\n');
         }

         reader.close();
         return code.toString();
      } catch (Exception e) {
         MaLiLib.LOGGER.error("Could not load shader file!", e);
         return null;
      }
   }

   public int getProgram() {
      return this.program;
   }
}
