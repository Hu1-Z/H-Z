package crash_assistant_relocated_libs.jexl3.parser;

import java.io.Closeable;
import java.io.IOException;

public interface Provider extends Closeable {
   int read(char[] var1, int var2, int var3) throws IOException;
}
