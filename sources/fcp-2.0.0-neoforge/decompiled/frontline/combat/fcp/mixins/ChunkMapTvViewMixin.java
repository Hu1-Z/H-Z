package frontline.combat.fcp.mixins;

import frontline.combat.fcp.entity.vehicle.Himars.HimarsTvView;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.entity.EntityAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ChunkMap.class, priority = 1100)
public abstract class ChunkMapTvViewMixin {
   @Redirect(
      method = "updateChunkTracking",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;chunkPosition()Lnet/minecraft/world/level/ChunkPos;")
   )
   private ChunkPos fcp$viewChunk(ServerPlayer player) {
      return SectionPos.of(HimarsTvView.viewOf(player)).chunk();
   }

   @Redirect(
      method = {"move", "updatePlayerPos"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;of(Lnet/minecraft/world/level/entity/EntityAccess;)Lnet/minecraft/core/SectionPos;")
   )
   private SectionPos fcp$viewSection(EntityAccess entity) {
      return entity instanceof ServerPlayer player ? SectionPos.of(HimarsTvView.viewOf(player)) : SectionPos.of(entity);
   }
}
