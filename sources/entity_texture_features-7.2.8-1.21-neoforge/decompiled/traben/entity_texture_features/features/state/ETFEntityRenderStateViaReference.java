package traben.entity_texture_features.features.state;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Team;
import traben.entity_texture_features.utils.ETFEntity;

public class ETFEntityRenderStateViaReference implements ETFEntityRenderState {
   private final ETFEntity entity;
   private final boolean isPlayer;
   private final boolean isClientPlayer;
   private final boolean isBlockEntity;
   private UUID uuid = null;
   private CompoundTag currentEntityNBT = null;
   private UUID entityNBT_UUID = null;

   public ETFEntityRenderStateViaReference(ETFEntity entity) {
      this.entity = entity;
      this.isBlockEntity = entity != null && entity.etf$isBlockEntity();
      this.isPlayer = entity instanceof Player;
      this.isClientPlayer = this.isPlayer && entity == Minecraft.getInstance().player;
   }

   @Deprecated
   @Override
   public ETFEntity entity() {
      return this.entity;
   }

   @Override
   public boolean isPlayer() {
      return this.isPlayer;
   }

   @Override
   public boolean isClientPlayer() {
      return this.isClientPlayer;
   }

   @Override
   public UUID uuid() {
      if (this.uuid == null) {
         this.uuid = this.entity.etf$getUuid();
      }

      return this.uuid;
   }

   @Override
   public boolean canRenderBright() {
      return this.entity.etf$canBeBright();
   }

   @Override
   public boolean isBlockEntity() {
      return this.isBlockEntity;
   }

   @Override
   public EntityType<?> entityType() {
      return this.entity.etf$getType();
   }

   @Override
   public Level world() {
      return this.entity.etf$getWorld();
   }

   @Override
   public BlockPos blockPos() {
      return this.entity.etf$getBlockPos();
   }

   @Override
   public int optifineId() {
      return this.entity.etf$getOptifineId();
   }

   @Override
   public int optifineVehicleId() {
      return this.entity.etf$getOptifineVehicleId();
   }

   @Override
   public int blockY() {
      return this.entity.etf$getBlockY();
   }

   @Override
   public CompoundTag nbt() {
      return this.entity.etf$getNbt();
   }

   @Override
   public boolean hasCustomName() {
      return this.entity.etf$hasCustomName();
   }

   @Override
   public Component customName() {
      return this.entity.etf$getCustomName();
   }

   @Override
   public Team scoreboardTeam() {
      return this.entity.etf$getScoreboardTeam();
   }

   @Override
   public Iterable<ItemStack> itemsEquipped() {
      return this.entity.etf$getItemsEquipped();
   }

   @Override
   public Iterable<ItemStack> handItems() {
      return this.entity.etf$getHandItems();
   }

   @Override
   public Iterable<ItemStack> armorItems() {
      return this.entity.etf$getArmorItems();
   }

   @Override
   public Vec3 velocity() {
      return this.entity.etf$getVelocity();
   }

   @Deprecated
   @Override
   public Pose pose() {
      return this.entity.etf$getPose();
   }

   @Override
   public String entityKey() {
      return this.entity.etf$getEntityKey();
   }

   @Override
   public float distanceTo(Entity other) {
      return this.entity.etf$distanceTo(other);
   }

   @Override
   public CompoundTag cacheEntityNBTForState(UUID entityUUID, Supplier<CompoundTag> computeNBT) {
      if (this.currentEntityNBT == null || !entityUUID.equals(this.entityNBT_UUID)) {
         this.currentEntityNBT = computeNBT.get();
         this.entityNBT_UUID = entityUUID;
      }

      return this.currentEntityNBT;
   }
}
