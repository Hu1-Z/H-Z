package net.mehvahdjukaar.supplementaries.common.items.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipProvider;
import org.jetbrains.annotations.Nullable;

public final class PresentAddress implements TooltipProvider {
   public static final Codec<PresentAddress> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.STRING.fieldOf("recipient").forGetter(PresentAddress::recipient),
            Codec.STRING.fieldOf("sender").forGetter(PresentAddress::sender),
            Codec.STRING.fieldOf("description").forGetter(PresentAddress::description)
         )
         .apply(instance, PresentAddress::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, PresentAddress> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.STRING_UTF8,
      PresentAddress::recipient,
      ByteBufCodecs.STRING_UTF8,
      PresentAddress::sender,
      ByteBufCodecs.STRING_UTF8,
      PresentAddress::description,
      PresentAddress::new
   );
   private static final Component PUBLIC = Component.translatable("message.supplementaries.present.public").withStyle(ChatFormatting.GRAY);
   private final String recipient;
   private final String sender;
   private final String description;
   @Nullable
   private final Component recipientComp;
   @Nullable
   private final Component senderComp;

   private PresentAddress(String recipient, String sender, String description) {
      this.recipient = recipient;
      this.sender = sender;
      this.description = description;
      this.recipientComp = getRecipientMessage(recipient);
      this.senderComp = getSenderMessage(sender);
   }

   @Nullable
   public static PresentAddress of(String recipient, String sender, String description) {
      return recipient.isEmpty() && sender.isEmpty() ? null : new PresentAddress(recipient, sender, description);
   }

   @Nullable
   private static MutableComponent getSenderMessage(String sender) {
      return sender.isEmpty() ? null : Component.translatable("message.supplementaries.present.from", new Object[]{sender}).withStyle(ChatFormatting.GRAY);
   }

   @Nullable
   private static MutableComponent getRecipientMessage(String recipient) {
      if (recipient.isEmpty()) {
         return null;
      } else {
         return recipient.equalsIgnoreCase("@e")
            ? Component.translatable("message.supplementaries.present.public").withStyle(ChatFormatting.GRAY)
            : Component.translatable("message.supplementaries.present.to", new Object[]{recipient}).withStyle(ChatFormatting.GRAY);
      }
   }

   public void addToTooltip(TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
      boolean isPacked = false;
      if (this.senderComp != null) {
         tooltipAdder.accept(this.senderComp);
         isPacked = true;
      }

      if (this.recipientComp != null) {
         tooltipAdder.accept(this.recipientComp);
         isPacked = true;
      }

      if (!isPacked) {
         tooltipAdder.accept(PUBLIC);
      }
   }

   @Nullable
   public String recipient() {
      return this.recipient;
   }

   @Nullable
   public String sender() {
      return this.sender;
   }

   @Nullable
   public String description() {
      return this.description;
   }

   public boolean isPublic() {
      return this.recipient.equalsIgnoreCase("@e");
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return !(o instanceof PresentAddress that)
            ? false
            : Objects.equals(this.recipient, that.recipient)
               && Objects.equals(this.sender, that.sender)
               && Objects.equals(this.description, that.description)
               && Objects.equals(this.recipientComp, that.recipientComp)
               && Objects.equals(this.senderComp, that.senderComp);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.recipient, this.sender, this.description, this.recipientComp, this.senderComp);
   }
}
