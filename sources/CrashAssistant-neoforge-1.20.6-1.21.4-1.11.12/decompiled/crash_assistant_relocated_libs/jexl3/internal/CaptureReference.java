package crash_assistant_relocated_libs.jexl3.internal;

import java.util.concurrent.atomic.AtomicReference;

class CaptureReference extends AtomicReference<Object> {
   CaptureReference(Object o) {
      super(o);
   }
}
