package tocraft.craftedcore.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import org.jetbrains.annotations.ApiStatus.Internal;

public class Event<T> {
   private final Function<List<T>, T> invoker;
   private final List<T> handlers = new CopyOnWriteArrayList<>();

   @Internal
   protected Event(Function<List<T>, T> invoker) {
      this.invoker = invoker;
   }

   public void register(T handler) {
      this.handlers.add(handler);
   }

   public T invoke() {
      return this.invoker.apply(this.handlers);
   }
}
