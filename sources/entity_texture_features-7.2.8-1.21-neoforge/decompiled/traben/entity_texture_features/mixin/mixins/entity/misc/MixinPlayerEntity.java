package traben.entity_texture_features.mixin.mixins.entity.misc;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import traben.entity_texture_features.features.player.ETFPlayerEntity;

@Mixin(Player.class)
public abstract class MixinPlayerEntity extends Entity implements ETFPlayerEntity {
   public MixinPlayerEntity(EntityType<?> type, Level world) {
      super(type, world);
   }

   @Override
   public Entity etf$getEntity() {
      return this;
   }

   @Override
   public boolean etf$isTeammate(Player player) {
      return this.isAlliedTo(player);
   }

   @Override
   public Inventory etf$getInventory() {
      return this instanceof Player player ? player.getInventory() : null;
   }

   @Deprecated
   @Override
   public boolean etf$isPartVisible(PlayerModelPart part) {
      return this instanceof Player player ? player.isModelPartShown(part) : false;
   }

   @Override
   public Component etf$getName() {
      return this.getName();
   }

   @Override
   public String etf$getUuidAsString() {
      return this.getStringUUID();
   }
}
