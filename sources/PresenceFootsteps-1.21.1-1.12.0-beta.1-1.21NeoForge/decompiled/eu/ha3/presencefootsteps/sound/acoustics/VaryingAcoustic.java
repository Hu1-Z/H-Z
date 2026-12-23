package eu.ha3.presencefootsteps.sound.acoustics;

import com.google.gson.JsonObject;
import eu.ha3.presencefootsteps.sound.Options;
import eu.ha3.presencefootsteps.sound.State;
import eu.ha3.presencefootsteps.sound.player.SoundPlayer;
import eu.ha3.presencefootsteps.util.JsonObjectWriter;
import eu.ha3.presencefootsteps.util.Range;
import java.io.IOException;
import net.minecraft.world.entity.LivingEntity;

record VaryingAcoustic(String soundName, Range volume, Range pitch) implements Acoustic {
   static final Acoustic.Serializer FACTORY = (json, context) -> {
      if (json.isJsonPrimitive()) {
         return new VaryingAcoustic(context.getSoundName(json.getAsString()), context.defaultVolume(), context.defaultPitch());
      }

      JsonObject jso = json.getAsJsonObject();
      if (!jso.has("name")) {
         return EmptyAcoustic.INSTANCE;
      }

      String name = jso.get("name").getAsString();
      return name.isEmpty()
         ? EmptyAcoustic.INSTANCE
         : new VaryingAcoustic(context.getSoundName(name), context.defaultVolume().read("volume", jso), context.defaultPitch().read("pitch", jso));
   };

   @Override
   public void playSound(SoundPlayer player, LivingEntity location, State event, Options inputOptions) {
      if (!this.soundName.isEmpty()) {
         float finalVolume = inputOptions.containsKey("gliding_volume")
            ? this.volume.on(inputOptions.get("gliding_volume"))
            : this.volume.random(player.getRNG());
         float finalPitch = inputOptions.containsKey("gliding_pitch") ? this.pitch.on(inputOptions.get("gliding_pitch")) : this.pitch.random(player.getRNG());
         player.playSound(location, this.soundName, finalVolume, finalPitch, inputOptions);
      }
   }

   @Override
   public void write(AcousticsFile context, JsonObjectWriter writer) throws IOException {
      boolean hasVolume = !this.volume.equals(context.defaultVolume());
      boolean hasPitch = !this.pitch.equals(context.defaultPitch());
      if (!hasVolume && !hasPitch) {
         writer.writer()
            .value(
               !context.soundRoot().isEmpty() && this.soundName.startsWith(context.soundRoot())
                  ? this.soundName.replace(context.soundRoot(), "")
                  : "@" + this.soundName
            );
      } else {
         writer.object(
            () -> {
               if (this.soundName != null && !this.soundName.isEmpty()) {
                  writer.field("type", "basic");
                  writer.field(
                     "name",
                     !context.soundRoot().isEmpty() && this.soundName.startsWith(context.soundRoot())
                        ? this.soundName.replace(context.soundRoot(), "")
                        : "@" + this.soundName
                  );
                  if (hasVolume) {
                     writer.field("volume", () -> this.volume.write(writer));
                  }

                  if (hasPitch) {
                     writer.field("pitch", () -> this.pitch.write(writer));
                  }
               }
            }
         );
      }
   }
}
