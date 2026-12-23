package com.fasterxml.jackson.axiom.core.async;

import java.io.IOException;
import java.nio.ByteBuffer;

public interface ByteBufferFeeder extends NonBlockingInputFeeder {
   void feedInput(ByteBuffer var1) throws IOException;
}
