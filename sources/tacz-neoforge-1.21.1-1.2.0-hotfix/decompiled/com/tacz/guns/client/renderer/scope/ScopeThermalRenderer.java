package com.tacz.guns.client.renderer.scope;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.tacz.guns.GunMod;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.client.resource.index.ClientAttachmentVariantIndex;
import com.tacz.guns.client.util.ClientRegistryAccess;
import com.tacz.guns.compat.iris.IrisCompat;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.util.ThermalImagingHelper;
import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;
import org.lwjgl.system.MemoryStack;

@EventBusSubscriber(value = Dist.CLIENT, modid = "tacz")
public class ScopeThermalRenderer {
   static final float DEPTH_BIAS_FACTOR = -1.0F;
   static final float DEPTH_BIAS_UNITS = -2.0F;
   private static final Map<RenderType, ByteBufferBuilder> BUILDERS = new LinkedHashMap<>();
   private static final Map<RenderType, BufferBuilder> ACTIVE = new LinkedHashMap<>();
   private static TextureTarget target;
   private static ShaderInstance shader;
   private static Matrix4f projection;
   private static Matrix4f modelView;
   private static boolean collecting;
   private static boolean ready;
   private static Boolean thermalScope;

   private ScopeThermalRenderer() {
   }

   public static void registerShader(RegisterShadersEvent event) {
      shader = null;

      try {
         event.registerShader(
            new ShaderInstance(
               event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("tacz", "scope_thermal_mask"), DefaultVertexFormat.POSITION_TEX_COLOR
            ),
            instance -> shader = instance
         );
      } catch (IOException exception) {
         GunMod.LOGGER.error("Could not load scope thermal mask shader; thermal scopes will use the normal lens", exception);
      }
   }

   public static void beginFrame() {
      discardActive();
      projection = null;
      modelView = null;
      collecting = true;
      ready = false;
      thermalScope = null;
   }

   public static boolean enabled() {
      Minecraft mc = Minecraft.getInstance();
      if (shader != null
         && (Boolean)RenderConfig.EXPERIMENTAL_SCOPE_LENS.get()
         && (Boolean)RenderConfig.SCOPE_THERMAL_ENABLE.get()
         && mc.level != null
         && mc.player != null
         && mc.getCameraEntity() == mc.player
         && mc.options.getCameraType().isFirstPerson()
         && !mc.options.hideGui
         && !(IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(true)) <= 0.001F)
         && !IrisCompat.isRenderShadow()) {
         if (thermalScope == null) {
            thermalScope = hasThermalScope(mc.player.getMainHandItem());
         }

         return thermalScope;
      } else {
         return false;
      }
   }

   private static boolean hasThermalScope(ItemStack gunItem) {
      IGun gun = IGun.getIGunOrNull(gunItem);
      if (gun == null) {
         return false;
      }

      ItemStack scope = gun.getAttachment(ClientRegistryAccess.registries(), gunItem, AttachmentType.SCOPE);
      if (scope.isEmpty()) {
         scope = gun.getBuiltinAttachment(gunItem, AttachmentType.SCOPE);
      }

      IAttachment attachment = IAttachment.getIAttachmentOrNull(scope);
      if (attachment == null) {
         return false;
      }

      ClientAttachmentIndex index = TimelessAPI.getClientAttachmentIndex(attachment.getAttachmentId(scope)).orElse(null);
      if (index == null) {
         return false;
      }

      ClientAttachmentVariantIndex variant = TimelessAPI.getClientAttachmentVariantIndex(scope).orElse(null);
      if (variant != null && variant.getAttachmentModel() != null && variant.getModelTexture() != null) {
         boolean variantThermal = variant.isScope() && variant.getScopeLens().getVisionMode().isThermal();
         if (variant.isReplaceMode()) {
            return variantThermal;
         }

         if (variantThermal) {
            return true;
         }
      }

      return index.isScope() && index.getScopeLens().getVisionMode().isThermal();
   }

   public static MultiBufferSource wrap(MultiBufferSource source, Entity entity) {
      while (source instanceof ScopeThermalRenderer.ThermalBuffers) {
         ScopeThermalRenderer.ThermalBuffers thermal = (ScopeThermalRenderer.ThermalBuffers)source;
         source = thermal.source();
      }

      return collecting
            && enabled()
            && entity.isAlive()
            && !entity.isInvisible()
            && !entity.isSpectator()
            && entity != Minecraft.getInstance().getCameraEntity()
            && ThermalImagingHelper.isHeatSource(entity)
         ? new ScopeThermalRenderer.ThermalBuffers(source)
         : source;
   }

   @SubscribeEvent
   public static void onWorldStage(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_PARTICLES && !IrisCompat.isRenderShadow()) {
         collecting = false;
         if (enabled()) {
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            MemoryStack stack = MemoryStack.stackPush();

            label365: {
               label366: {
                  label367: {
                     try (ScopeLensRenderer.RenderState state = new ScopeLensRenderer.RenderState(stack)) {
                        if (state.drawFbo != 0
                           && state.viewport.get(0) == 0
                           && state.viewport.get(1) == 0
                           && state.viewport.get(2) == main.width
                           && state.viewport.get(3) == main.height) {
                           int depthType = GL30.glGetFramebufferAttachmentParameteri(36009, 36096, 36048);
                           if (depthType != 5890 && depthType != 36161) {
                              break label365;
                           }

                           int depthObject = GL30.glGetFramebufferAttachmentParameteri(36009, 36096, 36049);
                           int depthLevel = depthType == 5890 ? GL30.glGetFramebufferAttachmentParameteri(36009, 36096, 36050) : 0;
                           RenderSystem.disableScissor();
                           GL11.glDisable(2960);
                           RenderSystem.colorMask(true, true, true, true);
                           RenderSystem.depthMask(false);
                           if (target == null) {
                              target = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
                              target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                              target.setFilterMode(9729);
                           } else if (target.width != main.width || target.height != main.height) {
                              target.resize(main.width, main.height, Minecraft.ON_OSX);
                              target.setFilterMode(9729);
                           }

                           target.clear(Minecraft.ON_OSX);
                           Matrix4fStack view = RenderSystem.getModelViewStack();
                           view.pushMatrix();
                           target.bindWrite(true);

                           try {
                              attachSceneDepth(depthType, depthObject, depthLevel);
                              if (GL30.glCheckFramebufferStatus(36009) != 36053) {
                                 break label366;
                              }

                              if (projection != null) {
                                 RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
                                 view.identity();
                                 view.mul(modelView);
                                 RenderSystem.applyModelViewMatrix();
                              }

                              Iterator<Entry<RenderType, BufferBuilder>> batches = ACTIVE.entrySet().iterator();

                              while (batches.hasNext()) {
                                 Entry<RenderType, BufferBuilder> entry = batches.next();
                                 RenderType type = entry.getKey();
                                 MeshData vertices = entry.getValue().build();
                                 batches.remove();
                                 if (vertices != null) {
                                    try {
                                       type.setupRenderState();
                                       target.bindWrite(true);
                                       RenderSystem.setShader(() -> shader);
                                       RenderSystem.enableDepthTest();
                                       RenderSystem.depthFunc(515);
                                       RenderSystem.depthMask(false);
                                       RenderSystem.enablePolygonOffset();
                                       RenderSystem.polygonOffset(-1.0F, -2.0F);
                                       RenderSystem.disableBlend();
                                       RenderSystem.colorMask(true, true, true, true);
                                       MeshData submitted = vertices;
                                       vertices = null;
                                       BufferUploader.drawWithShader(submitted);
                                    } finally {
                                       if (vertices != null) {
                                          vertices.close();
                                       }

                                       type.clearRenderState();
                                    }
                                 }
                              }

                              ready = true;
                              break label367;
                           } finally {
                              target.bindWrite(false);
                              attachSceneDepth(depthType, 0, 0);
                              discardActive();
                              view.popMatrix();
                              RenderSystem.applyModelViewMatrix();
                           }
                        }
                     } catch (Throwable var32) {
                        if (stack != null) {
                           try {
                              stack.close();
                           } catch (Throwable var27) {
                              var32.addSuppressed(var27);
                           }
                        }

                        throw var32;
                     }

                     if (stack != null) {
                        stack.close();
                     }

                     return;
                  }

                  if (stack != null) {
                     stack.close();
                  }

                  return;
               }

               if (stack != null) {
                  stack.close();
               }

               return;
            }

            if (stack != null) {
               stack.close();
            }
         }
      }
   }

   public static void attachSceneDepth(int type, int object, int level) {
      if (type == 5890) {
         GL32.glFramebufferTexture(36009, 36096, object, level);
      } else {
         GL30.glFramebufferRenderbuffer(36009, 36096, 36161, object);
      }
   }

   public static boolean isReady(int width, int height) {
      return ready && target != null && target.width == width && target.height == height;
   }

   public static int textureOr(int fallback, int width, int height) {
      return isReady(width, height) ? target.getColorTextureId() : fallback;
   }

   public static void close() {
      beginFrame();
      if (target != null) {
         target.destroyBuffers();
         target = null;
      }

      BUILDERS.values().forEach(ByteBufferBuilder::close);
      BUILDERS.clear();
   }

   private static void discardActive() {
      for (BufferBuilder builder : ACTIVE.values()) {
         MeshData vertices = builder.build();
         if (vertices != null) {
            vertices.close();
         }
      }

      ACTIVE.clear();
   }

   public static final class MaskVertices implements VertexConsumer {
      private final VertexConsumer output;

      MaskVertices(VertexConsumer output) {
         this.output = output;
      }

      public VertexConsumer addVertex(float x, float y, float z) {
         this.output.addVertex(x, y, z).setColor(255, 255, 255, 255);
         return this;
      }

      public VertexConsumer setUv(float u, float v) {
         this.output.setUv(u, v);
         return this;
      }

      public VertexConsumer setColor(int r, int g, int b, int a) {
         return this;
      }

      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }
   }

   public record ThermalBuffers(MultiBufferSource source) implements MultiBufferSource {
      public VertexConsumer getBuffer(RenderType type) {
         VertexConsumer original = this.source.getBuffer(type);
         if ((type.isOutline() || !type.outline().isEmpty()) && ScopeThermalRenderer.collecting) {
            if (ScopeThermalRenderer.projection == null) {
               ScopeThermalRenderer.projection = new Matrix4f(RenderSystem.getProjectionMatrix());
               ScopeThermalRenderer.modelView = new Matrix4f(RenderSystem.getModelViewMatrix());
            }

            BufferBuilder builder = ScopeThermalRenderer.ACTIVE
               .computeIfAbsent(
                  type,
                  key -> new BufferBuilder(
                     ScopeThermalRenderer.BUILDERS.computeIfAbsent(key, unused -> new ByteBufferBuilder(4096)),
                     key.mode(),
                     DefaultVertexFormat.POSITION_TEX_COLOR
                  )
               );
            return VertexMultiConsumer.create(original, new ScopeThermalRenderer.MaskVertices(builder));
         } else {
            return original;
         }
      }
   }
}
