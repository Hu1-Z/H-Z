package bin.cnpcplus.mixin;

import bin.cnpcplus.config.CnpcPlusConfig;
import bin.cnpcplus.perf.client.FontWidthCache;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.client.renderer.RenderNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderNPCInterface.class)
public class RenderNPCInterfaceMixin {
   @Unique
   private static final int MAX_TITLES = 256;
   @Unique
   private static final Map<String, MutableComponent> TITLE_POOL = new HashMap<>(32);

   @Inject(method = "renderLivingLabel", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
   private void cnpcplus$hideWhenBlocked(EntityNPCInterface npc, PoseStack matrixStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
      if ((Boolean)CnpcPlusConfig.NPC_NAMES_OBSCURED.get()) {
         Player player = Minecraft.getInstance().player;
         if (player != null && npc != null) {
            if (!player.hasLineOfSight(npc) || cnpcplus$blockedByLivingEntity(player, npc)) {
               ci.cancel();
            }
         }
      }
   }

   private static boolean cnpcplus$blockedByLivingEntity(Player player, EntityNPCInterface npc) {
      Vec3 start = player.getEyePosition();
      Vec3 end = npc.position().add(0.0, npc.getBbHeight() + 0.5, 0.0);
      AABB search = new AABB(start, end).inflate(0.5);

      for (LivingEntity entity : player.level()
         .getEntitiesOfClass(LivingEntity.class, search, entityx -> entityx != player && entityx != npc && !entityx.isSpectator())) {
         if (entity.getBoundingBox().inflate(0.1).clip(start, end).isPresent()) {
            return true;
         }
      }

      return false;
   }

   @Redirect(
      method = "renderLivingLabel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"
      ),
      remap = false,
      require = 0
   )
   private MutableComponent cnpcplus$titleColor(String key) {
      String cacheKey = key.indexOf(38) >= 0 ? key.replace('&', '§') : key;
      MutableComponent cached = TITLE_POOL.get(cacheKey);
      if (cached != null) {
         return cached;
      }

      MutableComponent built = key == cacheKey ? Component.translatable(key) : Component.literal(cacheKey);
      if (TITLE_POOL.size() < 256) {
         TITLE_POOL.put(cacheKey, built);
      }

      return built;
   }

   @Redirect(
      method = "renderLivingLabel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;width(Lnet/minecraft/network/chat/FormattedText;)I"),
      remap = false,
      require = 0
   )
   private int cnpcplus$cachedFontWidth(Font font, FormattedText text) {
      return FontWidthCache.width(font, text);
   }
}
