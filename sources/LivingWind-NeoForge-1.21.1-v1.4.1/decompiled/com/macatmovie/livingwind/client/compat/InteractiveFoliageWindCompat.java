package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector4f;
import org.slf4j.LoggerFactory;

public final class InteractiveFoliageWindCompat {
   private static final String MOD_ID = "mc2_interactivefoliage";
   private static volatile boolean shaderPatchFailed;
   private static boolean warnedPatchFailed;
   private static boolean initialized;
   private static boolean weatherEnabled;
   private static long lastFrameNanos;
   private static float strength;
   private static float direction;

   private InteractiveFoliageWindCompat() {
   }

   public static String patchSway(String original) {
      return patchOrKeep(original, InteractiveFoliageShaderPatch.SWAY);
   }

   public static ResourceProvider wrapLegacyProvider(ResourceProvider original) {
      return location -> {
         Optional<Resource> found = original.getResource(location);
         if (!found.isEmpty() && isLegacyVertex(location)) {
            Resource resource = found.get();
            return Optional.of(new Resource(resource.source(), () -> {
               try (InputStream in = resource.open()) {
                  String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                  String patched = patchOrKeep(text, InteractiveFoliageShaderPatch.LEGACY);
                  return new ByteArrayInputStream(patched.getBytes(StandardCharsets.UTF_8));
               }
            }));
         } else {
            return found;
         }
      };
   }

   private static boolean isLegacyVertex(ResourceLocation id) {
      if (!"mc2_interactivefoliage".equals(id.getNamespace())) {
         return false;
      }

      String path = id.getPath();
      return path.endsWith("foliage_legacy.vsh") || path.endsWith("foliage_legacy_1_20.vsh");
   }

   private static String patchOrKeep(String source, InteractiveFoliageShaderPatch.Names names) {
      String patched = InteractiveFoliageShaderPatch.patch(source, names);
      if (patched != null) {
         return patched;
      }

      shaderPatchFailed = true;
      if (!warnedPatchFailed) {
         warnedPatchFailed = true;
         LoggerFactory.getLogger("Living Wind / Interactive Foliage")
            .warn("Unknown Interactive Foliage shader revision; direction override safely disabled (strength-only fallback).");
      }

      return source;
   }

   private static boolean enabled() {
      return (Boolean)ClientWindConfig.INTERACTIVE_FOLIAGE_WIND_COMPAT.get() && ClientWindState.hasServerState() && Minecraft.getInstance().level != null;
   }

   public static boolean excludeSubmergedFoliage(BlockState state) {
      return state != null && (Boolean)ClientWindConfig.INTERACTIVE_FOLIAGE_WIND_COMPAT.get() && state.getFluidState().is(FluidTags.WATER);
   }

   public static Vector4f adjustWeather(Vector4f original) {
      if (!enabled()) {
         initialized = false;
         weatherEnabled = false;
         return original;
      }

      weatherEnabled = original.z > 0.0F;
      if (!weatherEnabled) {
         return original;
      }

      updateSmoothedWind();
      float lean = Math.min(1.0F, Math.max(0.0F, strength));
      float storm = Math.min(1.0F, Math.max(0.0F, strength - 1.0F));
      float fourth = shaderPatchFailed
         ? original.w
         : InteractiveFoliageShaderPatch.encodeAngle(WindMath.windX(1.0F, direction), WindMath.windZ(1.0F, direction));
      return new Vector4f(lean, storm, original.z, fourth);
   }

   public static float adjustCalmSway(float original) {
      return enabled() && weatherEnabled ? original * Math.min(1.0F, Math.max(0.0F, strength)) : original;
   }

   public static float shelterRainLevel(float original) {
      return enabled() && !shaderPatchFailed ? 0.0F : original;
   }

   private static void updateSmoothedWind() {
      long now = System.nanoTime();
      float targetStrength = Math.max(0.0F, ClientWindState.strength());
      float targetDirection = ClientWindState.directionDegrees();
      if (initialized && Float.isFinite(strength) && Float.isFinite(direction)) {
         float dt = Math.min(0.1F, Math.max(0.0F, (float)(now - lastFrameNanos) * 1.0E-9F));
         lastFrameNanos = now;
         if (!Minecraft.getInstance().isPaused()) {
            float rate = 1.0F - (float)Math.exp(-6.0F * dt);
            strength = strength + (targetStrength - strength) * rate;
            float delta = WindMath.shortestDeltaDegrees(direction, targetDirection) * rate;
            float maxStep = 180.0F * dt;
            direction = WindMath.normalizeDegrees(direction + Math.max(-maxStep, Math.min(maxStep, delta)));
         }
      } else {
         strength = targetStrength;
         direction = targetDirection;
         initialized = true;
         lastFrameNanos = now;
      }
   }
}
