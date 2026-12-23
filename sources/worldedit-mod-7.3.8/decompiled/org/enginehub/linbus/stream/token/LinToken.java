package org.enginehub.linbus.stream.token;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.Optional;
import java.util.OptionalInt;
import org.enginehub.linbus.common.LinTagId;

public sealed interface LinToken
   permits LinToken.Name,
   LinToken.ByteArrayStart,
   LinToken.ByteArrayContent,
   LinToken.ByteArrayEnd,
   LinToken.Byte,
   LinToken.CompoundStart,
   LinToken.CompoundEnd,
   LinToken.Double,
   LinToken.Float,
   LinToken.IntArrayStart,
   LinToken.IntArrayContent,
   LinToken.IntArrayEnd,
   LinToken.Int,
   LinToken.ListStart,
   LinToken.ListEnd,
   LinToken.LongArrayStart,
   LinToken.LongArrayContent,
   LinToken.LongArrayEnd,
   LinToken.Long,
   LinToken.Short,
   LinToken.String {
   boolean isSimpleValue();

   default Optional<LinTagId> tagId() {
      return Optional.empty();
   }

   record Byte(byte value) implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return true;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.BYTE);
      }
   }

   record ByteArrayContent(ByteBuffer buffer) implements LinToken {
      public ByteArrayContent {
         if (!buffer.isReadOnly()) {
            throw new IllegalArgumentException("buffer must be read-only");
         }
      }

      @Override
      public boolean isSimpleValue() {
         return false;
      }
   }

   record ByteArrayEnd() implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return false;
      }
   }

   record ByteArrayStart(OptionalInt size) implements LinToken {
      public ByteArrayStart() {
         this(OptionalInt.empty());
      }

      public ByteArrayStart(int size) {
         this(OptionalInt.of(size));
      }

      @Override
      public boolean isSimpleValue() {
         return false;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.BYTE_ARRAY);
      }
   }

   record CompoundEnd() implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return false;
      }
   }

   record CompoundStart() implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return false;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.COMPOUND);
      }
   }

   record Double(double value) implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return true;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.DOUBLE);
      }
   }

   record Float(float value) implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return true;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.FLOAT);
      }
   }

   record Int(int value) implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return true;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.INT);
      }
   }

   record IntArrayContent(IntBuffer buffer) implements LinToken {
      public IntArrayContent {
         if (!buffer.isReadOnly()) {
            throw new IllegalArgumentException("buffer must be read-only");
         }
      }

      @Override
      public boolean isSimpleValue() {
         return false;
      }
   }

   record IntArrayEnd() implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return false;
      }
   }

   record IntArrayStart(OptionalInt size) implements LinToken {
      public IntArrayStart() {
         this(OptionalInt.empty());
      }

      public IntArrayStart(int size) {
         this(OptionalInt.of(size));
      }

      @Override
      public boolean isSimpleValue() {
         return false;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.INT_ARRAY);
      }
   }

   record ListEnd() implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return false;
      }
   }

   record ListStart(OptionalInt size, Optional<LinTagId> elementId) implements LinToken {
      public ListStart() {
         this(OptionalInt.empty(), Optional.empty());
      }

      public ListStart(int size, LinTagId elementId) {
         this(OptionalInt.of(size), Optional.of(elementId));
      }

      @Override
      public boolean isSimpleValue() {
         return false;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.LIST);
      }
   }

   record Long(long value) implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return true;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.LONG);
      }
   }

   record LongArrayContent(LongBuffer buffer) implements LinToken {
      public LongArrayContent {
         if (!buffer.isReadOnly()) {
            throw new IllegalArgumentException("buffer must be read-only");
         }
      }

      @Override
      public boolean isSimpleValue() {
         return false;
      }
   }

   record LongArrayEnd() implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return false;
      }
   }

   record LongArrayStart(OptionalInt size) implements LinToken {
      public LongArrayStart() {
         this(OptionalInt.empty());
      }

      public LongArrayStart(int size) {
         this(OptionalInt.of(size));
      }

      @Override
      public boolean isSimpleValue() {
         return false;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.LONG_ARRAY);
      }
   }

   record Name(java.lang.String name, Optional<LinTagId> id) implements LinToken {
      public Name(java.lang.String name) {
         this(name, Optional.empty());
      }

      public Name(java.lang.String name, LinTagId id) {
         this(name, Optional.of(id));
      }

      @Override
      public boolean isSimpleValue() {
         return false;
      }
   }

   record Short(short value) implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return true;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.SHORT);
      }
   }

   record String(java.lang.String value) implements LinToken {
      @Override
      public boolean isSimpleValue() {
         return true;
      }

      @Override
      public Optional<LinTagId> tagId() {
         return Optional.of(LinTagId.STRING);
      }
   }
}
