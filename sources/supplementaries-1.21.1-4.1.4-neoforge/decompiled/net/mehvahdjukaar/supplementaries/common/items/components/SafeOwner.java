package net.mehvahdjukaar.supplementaries.common.items.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.utils.ItemsUtil;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipProvider;
import org.jetbrains.annotations.Nullable;

public final class SafeOwner implements TooltipProvider {
   public static final Codec<SafeOwner> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            UUIDUtil.CODEC.lenientOptionalFieldOf("owner").forGetter(s -> Optional.ofNullable(s.owner)),
            Codec.STRING.optionalFieldOf("ownerName").forGetter(s -> Optional.ofNullable(s.ownerName)),
            Codec.STRING.optionalFieldOf("password").forGetter(s -> Optional.ofNullable(s.password))
         )
         .apply(instance, SafeOwner::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, SafeOwner> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC),
      s -> Optional.ofNullable(s.owner),
      ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
      s -> Optional.ofNullable(s.ownerName),
      ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
      s -> Optional.ofNullable(s.password),
      SafeOwner::new
   );
   private static final MutableComponent BOUND = Component.translatable("message.supplementaries.safe.bound").withStyle(ChatFormatting.GRAY);
   private static final MutableComponent UNBOUND = Component.translatable("message.supplementaries.safe.unbound").withStyle(ChatFormatting.GRAY);
   @Nullable
   private final UUID owner;
   @Nullable
   private final String ownerName;
   @Nullable
   private final String password;

   SafeOwner(Optional<UUID> owner, Optional<String> ownerName, Optional<String> password) {
      this.owner = owner.orElse(null);
      this.ownerName = ownerName.orElse(null);
      this.password = password.orElse(null);
   }

   @Nullable
   public static SafeOwner of(@Nullable UUID owner, @Nullable String ownerName, @Nullable String password) {
      return owner == null && password == null
         ? null
         : new SafeOwner(Optional.ofNullable(owner), Optional.ofNullable(ownerName), Optional.ofNullable(password));
   }

   @Nullable
   public String ownerName() {
      return this.ownerName;
   }

   @Nullable
   public UUID owner() {
      return this.owner;
   }

   @Nullable
   public String password() {
      return this.password;
   }

   public void addToTooltip(TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
      if (PlatHelper.getPhysicalSide().isClient()) {
         if (CommonConfigs.Functional.SAFE_SIMPLE.get()) {
            if (this.owner != null && !this.owner.equals(ClientHelper.getLocalPlayer().getUUID())) {
               if (this.ownerName != null) {
                  tooltipAdder.accept(Component.translatable("message.supplementaries.safe.owner", new Object[]{this.ownerName}).withStyle(ChatFormatting.GRAY));
               }
            }
         } else if (this.password != null) {
            tooltipAdder.accept(BOUND);
         } else {
            tooltipAdder.accept(UNBOUND);
         }
      }
   }

   public boolean canPlayerOpen(Player player) {
      if (player == null || player.isCreative()) {
         return true;
      } else {
         return CommonConfigs.Functional.SAFE_SIMPLE.get() ? !this.isNotOwnedBy(player) : ItemsUtil.getPlayerKeyStatus(player, this.password).isCorrect();
      }
   }

   private boolean isNotOwnedBy(Player player) {
      return this.owner != null && !this.owner.equals(player.getUUID());
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return !(o instanceof SafeOwner safeOwner)
            ? false
            : Objects.equals(this.owner, safeOwner.owner)
               && Objects.equals(this.ownerName, safeOwner.ownerName)
               && Objects.equals(this.password, safeOwner.password);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.owner, this.ownerName, this.password);
   }
}
