package net.geforcemods.securitycraft.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.function.Consumer;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public record Notes(List<Notes.NoteWrapper> notes) implements TooltipProvider {
   public static final Notes EMPTY = new Notes(List.of());
   public static final Codec<Notes> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(Notes.NoteWrapper.CODEC.listOf().fieldOf("notes").forGetter(Notes::notes)).apply(instance, Notes::new)
   );
   public static final StreamCodec<ByteBuf, Notes> STREAM_CODEC = StreamCodec.composite(
      Notes.NoteWrapper.STREAM_CODEC.apply(ByteBufCodecs.list()), Notes::notes, Notes::new
   );

   public void addToTooltip(TooltipContext ctx, Consumer<Component> lineAdder, TooltipFlag flag) {
      lineAdder.accept(Utils.localize("tooltip.securitycraft.component.notes", this.notes.size()).withStyle(Utils.GRAY_STYLE));
   }

   public record NoteWrapper(int id, String instrumentName, String customSound) {
      public static final Codec<Notes.NoteWrapper> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.INT.fieldOf("id").forGetter(Notes.NoteWrapper::id),
               Codec.STRING.fieldOf("instrument").forGetter(Notes.NoteWrapper::instrumentName),
               Codec.STRING.fieldOf("custom_sound").forGetter(Notes.NoteWrapper::customSound)
            )
            .apply(instance, Notes.NoteWrapper::new)
      );
      public static final StreamCodec<ByteBuf, Notes.NoteWrapper> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT,
         Notes.NoteWrapper::id,
         ByteBufCodecs.STRING_UTF8,
         Notes.NoteWrapper::instrumentName,
         ByteBufCodecs.STRING_UTF8,
         Notes.NoteWrapper::customSound,
         Notes.NoteWrapper::new
      );

      public boolean isSameNote(int note, NoteBlockInstrument instrument, String customSoundId) {
         return this.instrumentName.equals(instrument.getSerializedName())
            && (!instrument.isTunable() || this.id == note)
            && (this.customSound.isEmpty() || this.customSound.equals(customSoundId));
      }
   }
}
