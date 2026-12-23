package eu.ha3.presencefootsteps.sound.acoustics;

import eu.ha3.presencefootsteps.sound.Options;
import eu.ha3.presencefootsteps.sound.State;
import eu.ha3.presencefootsteps.sound.player.SoundPlayer;
import eu.ha3.presencefootsteps.util.JsonObjectWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.world.entity.LivingEntity;

record EventSelectorAcoustics(Map<State, Acoustic> pairs) implements Acoustic {
   static final Acoustic.Serializer FACTORY = Acoustic.Serializer.ofJsObject(
      (json, context) -> new EventSelectorAcoustics(
         Arrays.stream(State.values())
            .filter(i -> json.has(i.getName()))
            .collect(Collectors.toMap(Function.identity(), i -> Acoustic.read(context, json.get(i.getName()))))
      )
   );

   @Override
   public void playSound(SoundPlayer player, LivingEntity location, State event, Options inputOptions) {
      if (this.pairs.containsKey(event)) {
         this.pairs.get(event).playSound(player, location, event, inputOptions);
      } else if (event.canTransition()) {
         this.playSound(player, location, event.getTransitionDestination(), inputOptions);
      }
   }

   @Override
   public void write(AcousticsFile context, JsonObjectWriter writer) throws IOException {
      writer.object(() -> {
         writer.field("type", "events");
         writer.each(this.pairs.entrySet(), pair -> writer.field(pair.getKey().getName(), () -> ((Acoustic)pair.getValue()).write(context, writer)));
      });
   }
}
