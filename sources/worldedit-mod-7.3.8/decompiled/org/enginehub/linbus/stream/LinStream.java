package org.enginehub.linbus.stream;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Iterator;
import java.util.Optional;
import org.enginehub.linbus.common.internal.AbstractIterator;
import org.enginehub.linbus.stream.impl.OptionalInfoCalculator;
import org.enginehub.linbus.stream.token.LinToken;
import org.jspecify.annotations.Nullable;

public interface LinStream extends LinStreamable {
   static LinStream of() {
      return () -> null;
   }

   static LinStream of(LinToken token) {
      return new LinStream() {
         private @Nullable LinToken nextToken = token;

         @Override
         public @Nullable LinToken nextOrNull() {
            LinToken tokenx = this.nextToken;
            this.nextToken = null;
            return tokenx;
         }
      };
   }

   static LinStream of(LinToken... tokens) {
      return new LinStream() {
         private int index = 0;

         @Override
         public @Nullable LinToken nextOrNull() {
            if (this.index >= tokens.length) {
               return null;
            }

            LinToken token = tokens[this.index];
            this.index++;
            return token;
         }
      };
   }

   @Nullable LinToken nextOrNull() throws IOException;

   default Optional<LinToken> next() throws IOException {
      return Optional.ofNullable(this.nextOrNull());
   }

   default LinStream calculateOptionalInfo() {
      return new OptionalInfoCalculator(this);
   }

   @Override
   default LinStream linStream() {
      return this;
   }

   default Iterator<LinToken> asIterator() {
      return new AbstractIterator<LinToken>() {
         protected @Nullable LinToken computeNext() {
            try {
               LinToken linToken = LinStream.this.nextOrNull();
               return linToken == null ? this.end() : linToken;
            } catch (IOException e) {
               throw new UncheckedIOException(e);
            }
         }
      };
   }
}
