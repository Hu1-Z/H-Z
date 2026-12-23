package net.mehvahdjukaar.supplementaries.integration.create;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.mehvahdjukaar.supplementaries.common.items.components.PresentAddress;
import net.mehvahdjukaar.supplementaries.integration.CreateCompat;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class PresentRecipientAttribute implements ItemAttribute {
   public static final MapCodec<PresentRecipientAttribute> CODEC = Codec.STRING.xmap(PresentRecipientAttribute::new, att -> att.recipient).fieldOf("recipient");
   public static final StreamCodec<ByteBuf, PresentRecipientAttribute> STREAM_CODEC = ByteBufCodecs.STRING_UTF8
      .map(PresentRecipientAttribute::new, att -> att.recipient);
   private final String recipient;

   public PresentRecipientAttribute(String recipient) {
      this.recipient = recipient;
   }

   private static String readRecipient(ItemStack itemStack) {
      PresentAddress address = (PresentAddress)itemStack.get(ModComponents.ADDRESS.get());
      return address != null && address.isPublic() ? address.recipient() : "@e";
   }

   public boolean appliesTo(ItemStack itemStack, Level level) {
      return readRecipient(itemStack).equals(this.recipient);
   }

   public ItemAttributeType getType() {
      return CreateCompat.PRESENT_ATTRIBUTE.get();
   }

   public String getTranslationKey() {
      return "present_recipient";
   }

   public Object[] getTranslationParameters() {
      return new Object[]{this.recipient};
   }

   public static class Type implements ItemAttributeType {
      @NotNull
      public ItemAttribute createAttribute() {
         return new PresentRecipientAttribute("@e");
      }

      public List<ItemAttribute> getAllAttributes(ItemStack itemStack, Level level) {
         String name = PresentRecipientAttribute.readRecipient(itemStack);
         List<ItemAttribute> atts = new ArrayList<>();
         if (!name.isEmpty()) {
            atts.add(new PresentRecipientAttribute(name));
         }

         return atts;
      }

      public MapCodec<? extends ItemAttribute> codec() {
         return PresentRecipientAttribute.CODEC;
      }

      public StreamCodec<? super RegistryFriendlyByteBuf, ? extends ItemAttribute> streamCodec() {
         return PresentRecipientAttribute.STREAM_CODEC;
      }
   }
}
