package org.admany.quantified.core.common.network.transport;

import java.io.Closeable;
import java.util.function.Consumer;

public interface DataTransport extends Closeable {
   void send(byte[] var1) throws Exception;

   void setReceiveHandler(Consumer<byte[]> var1);

   boolean isOpen();

   @Override
   void close();
}
