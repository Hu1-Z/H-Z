package eu.ha3.presencefootsteps.sound.acoustics;

import com.google.common.base.Preconditions;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import eu.ha3.presencefootsteps.sound.Options;
import eu.ha3.presencefootsteps.sound.State;
import eu.ha3.presencefootsteps.sound.player.SoundPlayer;
import eu.ha3.presencefootsteps.util.JsonObjectWriter;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;

record WeightedAcoustic(WeightedAcoustic.Entry[] entries) implements Acoustic {
   static final Acoustic.Serializer FACTORY = Acoustic.Serializer.ofJsObject((json, context) -> {
      List<WeightedAcoustic.Entry> entries = new ObjectArrayList();
      Iterator<JsonElement> iter = json.getAsJsonArray(json.has("array") ? "array" : "entries").iterator();

      while (iter.hasNext()) {
         int weight = iter.next().getAsInt();
         if (!iter.hasNext()) {
            throw new JsonParseException("Probability has odd number of children!");
         }

         entries.add(new WeightedAcoustic.Entry(weight, Acoustic.read(context, iter.next())));
      }

      return new WeightedAcoustic(entries.toArray(WeightedAcoustic.Entry[]::new));
   });

   WeightedAcoustic {
      float total = 0.0F;

      for (WeightedAcoustic.Entry entry : entries) {
         Preconditions.checkArgument(entry.weight >= 0, "A probability weight can't be negative");
         total += entry.weight;
      }

      if (total < 0.0F) {
         Preconditions.checkArgument(total >= 0.0F, "A probability weight can't be negative");
      }

      for (WeightedAcoustic.Entry entry : entries) {
         ;
      }
   }

   @Override
   public void playSound(SoundPlayer player, LivingEntity location, State event, Options inputOptions) {
      float rand = player.getRNG().nextFloat();
      int marker = -1;

      while (++marker < this.entries.length) {
         if (this.entries[marker].threshold >= rand) {
            this.entries[marker].acoustic.playSound(player, location, event, inputOptions);
            return;
         }
      }
   }

   @Override
   public void write(AcousticsFile context, JsonObjectWriter writer) throws IOException {
      writer.object(() -> {
         writer.field("type", "probability");
         writer.array("entries", () -> {
            for (WeightedAcoustic.Entry entry : this.entries) {
               writer.writer().value(entry.weight);
               entry.acoustic.write(context, writer);
            }
         });
      });
   }

   private static class Entry {
      private final Acoustic acoustic;
      private final int weight;
      private float threshold;

      Entry(int weight, Acoustic acoustic) {
         this.weight = weight;
         this.acoustic = acoustic;
      }
   }
}
