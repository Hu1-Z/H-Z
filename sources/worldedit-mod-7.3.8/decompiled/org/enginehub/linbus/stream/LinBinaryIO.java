package org.enginehub.linbus.stream;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.Optional;
import java.util.OptionalInt;
import org.enginehub.linbus.common.IOFunction;
import org.enginehub.linbus.common.LinTagId;
import org.enginehub.linbus.stream.exception.NbtWriteException;
import org.enginehub.linbus.stream.impl.LinNbtReader;
import org.enginehub.linbus.stream.token.LinToken;
import org.jspecify.annotations.Nullable;

public class LinBinaryIO {
   public static LinStream read(DataInput input) {
      return read(input, LinReadOptions.builder().build());
   }

   public static LinStream read(DataInput input, LinReadOptions options) {
      return new LinNbtReader(input, options);
   }

   public static <R> R readUsing(DataInput input, IOFunction<? super LinStream, ? extends R> transform) throws IOException {
      return (R)transform.apply(read(input));
   }

   public static <R> R readUsing(DataInput input, LinReadOptions options, IOFunction<? super LinStream, ? extends R> transform) throws IOException {
      return (R)transform.apply(read(input, options));
   }

   public static void write(DataOutput output, LinStreamable tokens) throws IOException {
      LinStream tokenStream = tokens.linStream().calculateOptionalInfo();
      boolean seenFirstName = false;
      String nextName = null;

      LinToken token;
      while ((token = tokenStream.nextOrNull()) != null) {
         if (!seenFirstName) {
            if (!(token instanceof LinToken.Name)) {
               throw new NbtWriteException("Expected first token to be a name");
            }

            seenFirstName = true;
         }

         switch (token) {
            case LinToken.Name var8:
               LinToken.Name var111 = var8;

               try {
                  var112 = var111.name();
               } catch (Throwable var65) {
                  throw new MatchException(var65.toString(), var65);
               }

               String var66 = var112;
               String name = var66;
               var111 = var8;

               try {
                  var111.id();
               } catch (Throwable var64) {
                  throw new MatchException(var64.toString(), var64);
               }

               nextName = name;
               break;
            case LinToken.ByteArrayStart(OptionalInt size):
               writeIdAndNameIfNeeded(output, LinTagId.BYTE_ARRAY, nextName);
               nextName = null;
               output.writeInt(size.orElseThrow());
               break;
            case LinToken.ByteArrayContent(ByteBuffer buffer):
               byte[] copy = new byte[buffer.remaining()];
               buffer.get(copy);
               output.write(copy);
               break;
            case LinToken.ByteArrayEnd byteArrayEnd:
               break;
            case LinToken.Byte(byte value):
               writeIdAndNameIfNeeded(output, LinTagId.BYTE, nextName);
               nextName = null;
               output.writeByte(value);
               break;
            case LinToken.CompoundStart compoundStart:
               writeIdAndNameIfNeeded(output, LinTagId.COMPOUND, nextName);
               nextName = null;
               break;
            case LinToken.CompoundEnd compoundEnd:
               output.writeByte(LinTagId.END.id());
               break;
            case LinToken.Double(double value):
               writeIdAndNameIfNeeded(output, LinTagId.DOUBLE, nextName);
               nextName = null;
               output.writeDouble(value);
               break;
            case LinToken.Float(float value):
               writeIdAndNameIfNeeded(output, LinTagId.FLOAT, nextName);
               nextName = null;
               output.writeFloat(value);
               break;
            case LinToken.IntArrayStart(OptionalInt size):
               writeIdAndNameIfNeeded(output, LinTagId.INT_ARRAY, nextName);
               nextName = null;
               output.writeInt(size.orElseThrow());
               break;
            case LinToken.IntArrayContent(IntBuffer buffer):
               while (buffer.hasRemaining()) {
                  output.writeInt(buffer.get());
               }
               break;
            case LinToken.IntArrayEnd intArrayEnd:
               break;
            case LinToken.Int(int value):
               writeIdAndNameIfNeeded(output, LinTagId.INT, nextName);
               nextName = null;
               output.writeInt(value);
               break;
            case LinToken.ListStart(OptionalInt size, Optional<LinTagId> elementId):
               writeIdAndNameIfNeeded(output, LinTagId.LIST, nextName);
               nextName = null;
               output.writeByte(elementId.orElseThrow().id());
               output.writeInt(size.orElseThrow());
               break;
            case LinToken.ListEnd listEnd:
               break;
            case LinToken.LongArrayStart(OptionalInt size):
               writeIdAndNameIfNeeded(output, LinTagId.LONG_ARRAY, nextName);
               nextName = null;
               output.writeInt(size.orElseThrow());
               break;
            case LinToken.LongArrayContent(LongBuffer buffer):
               while (buffer.hasRemaining()) {
                  output.writeLong(buffer.get());
               }
               break;
            case LinToken.LongArrayEnd longArrayEnd:
               break;
            case LinToken.Long(long value):
               writeIdAndNameIfNeeded(output, LinTagId.LONG, nextName);
               nextName = null;
               output.writeLong(value);
               break;
            case LinToken.Short(short value):
               writeIdAndNameIfNeeded(output, LinTagId.SHORT, nextName);
               nextName = null;
               output.writeShort(value);
               break;
            case LinToken.String(String value):
               writeIdAndNameIfNeeded(output, LinTagId.STRING, nextName);
               nextName = null;
               output.writeUTF(value);
               break;
            default:
               throw new NbtWriteException("Unknown token: " + token);
         }
      }
   }

   private static void writeIdAndNameIfNeeded(DataOutput output, LinTagId id, @Nullable String name) throws IOException {
      if (name != null) {
         output.writeByte(id.id());
         output.writeUTF(name);
      }
   }

   private LinBinaryIO() {
   }
}
