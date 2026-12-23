package net.geforcemods.securitycraft.api;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.util.TeamUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class Owner {
   public static final StreamCodec<RegistryFriendlyByteBuf, Owner> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.STRING_UTF8, Owner::getName, ByteBufCodecs.STRING_UTF8, Owner::getUUID, Owner::new
   );
   private String ownerName = "owner";
   private String ownerUUID = "ownerUUID";
   private boolean validated = true;

   public Owner() {
   }

   public Owner(Entity entity) {
      if (entity instanceof Player player) {
         this.ownerName = player.getName().getString();
         this.ownerUUID = player.getGameProfile().getId().toString();
      }
   }

   public Owner(Player player) {
      if (player != null) {
         this.ownerName = player.getName().getString();
         this.ownerUUID = player.getGameProfile().getId().toString();
      }
   }

   public Owner(String playerName, String playerUUID) {
      this.ownerName = playerName;
      this.ownerUUID = playerUUID;
   }

   public Owner(String playerName, String playerUUID, boolean validated) {
      this.ownerName = playerName;
      this.ownerUUID = playerUUID;
      this.validated = validated;
   }

   public static Owner fromCompound(CompoundTag tag) {
      Owner owner = new Owner();
      if (tag != null) {
         owner.load(tag);
      }

      return owner;
   }

   public void load(CompoundTag tag) {
      if (tag.contains("owner")) {
         this.ownerName = tag.getString("owner");
      }

      if (tag.contains("ownerUUID")) {
         this.ownerUUID = tag.getString("ownerUUID");
      }

      if (tag.contains("ownerValidated")) {
         this.validated = tag.getBoolean("ownerValidated");
      }
   }

   public void save(CompoundTag tag, boolean saveValidationStatus) {
      tag.putString("owner", this.ownerName);
      tag.putString("ownerUUID", this.ownerUUID);
      if (saveValidationStatus) {
         tag.putBoolean("ownerValidated", this.validated);
      }
   }

   public boolean owns(IOwnable... ownables) {
      for (IOwnable ownable : ownables) {
         if (ownable != null && !ownable.isOwnedBy(this)) {
            return false;
         }
      }

      return true;
   }

   public boolean isTreatedTheSameAs(Owner otherOwner) {
      if (TeamUtils.areOnSameTeam(this, otherOwner)) {
         return true;
      }

      String selfUUID = this.getUUID();
      String otherUUID = otherOwner.getUUID();
      String otherName = otherOwner.getName();
      return otherUUID != null && otherUUID.equals(selfUUID)
         ? true
         : otherName != null && (selfUUID.equals("ownerUUID") || otherUUID.equals("ownerUUID")) && otherName.equals(this.getName());
   }

   public boolean isDefaultOwner() {
      return this.equals(new Owner());
   }

   public void set(String uuid, String name) {
      this.ownerName = name;
      this.ownerUUID = uuid;
   }

   public void setOwnerName(String name) {
      this.ownerName = name;
   }

   public void setOwnerUUID(String uuid) {
      this.ownerUUID = uuid;
   }

   public void setValidated(boolean validated) {
      this.validated = validated;
   }

   public String getName() {
      return this.ownerName;
   }

   public String getUUID() {
      return this.ownerUUID;
   }

   public boolean isValidated() {
      return this.validated;
   }

   @Override
   public String toString() {
      return "Name: " + this.ownerName + "  UUID: " + this.ownerUUID;
   }

   public Owner copy() {
      return new Owner(this.ownerName, this.ownerUUID);
   }

   @Deprecated
   @Override
   public boolean equals(Object obj) {
      return obj instanceof Owner owner && this.getName().equals(owner.getName()) && this.getUUID().equals(owner.getUUID());
   }

   @Override
   public int hashCode() {
      return new HashCodeBuilder().append(this.ownerName).append(this.ownerUUID).build();
   }

   public static EntityDataSerializer<Owner> getSerializer() {
      return (EntityDataSerializer<Owner>)SCContent.OWNER_SERIALIZER.get();
   }
}
