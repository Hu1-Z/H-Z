package org.enginehub.linbus.format.snbt.impl.reader;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import org.enginehub.linbus.stream.LinStream;
import org.enginehub.linbus.stream.exception.NbtParseException;
import org.enginehub.linbus.stream.token.LinToken;
import org.jspecify.annotations.Nullable;

public class LinSnbtReader implements LinStream {
   private static final int BUFFER_SIZE = 4096;
   private final Iterator<? extends SnbtTokenWithMetadata> input;
   private final Deque<LinSnbtReader.State> stateStack;
   private final Deque<LinToken> tokenQueue;
   private final Deque<SnbtTokenWithMetadata> readAgainStack;
   private int charIndex;

   public LinSnbtReader(Iterator<? extends SnbtTokenWithMetadata> input) {
      this.input = input;
      this.stateStack = new ArrayDeque<>(List.of(new LinSnbtReader.State.ReadValue(true)));
      this.tokenQueue = new ArrayDeque<>();
      this.readAgainStack = new ArrayDeque<>();
   }

   private SnbtTokenWithMetadata read() {
      SnbtTokenWithMetadata token = this.readAgainStack.pollFirst();
      if (token != null) {
         return token;
      }

      if (!this.input.hasNext()) {
         throw new NbtParseException(this.errorPrefix() + "Unexpected end of input");
      }

      SnbtTokenWithMetadata next = this.input.next();
      this.charIndex = next.charIndex();
      return next;
   }

   private String errorPrefix() {
      return "At character index " + this.charIndex + ": ";
   }

   private NbtParseException unexpectedTokenError(SnbtToken token) {
      return new NbtParseException(this.errorPrefix() + "Unexpected token: " + token);
   }

   private NbtParseException unexpectedTokenSpecificError(SnbtToken token, String expected) {
      return new NbtParseException(this.errorPrefix() + "Unexpected token: " + token + ", expected " + expected);
   }

   @Override
   public @Nullable LinToken nextOrNull() {
      LinToken token;
      for (token = this.tokenQueue.pollFirst(); token == null; token = this.tokenQueue.pollFirst()) {
         LinSnbtReader.State state = this.stateStack.peekLast();
         if (state == null) {
            return null;
         }

         this.fillTokenStack(state);
      }

      return token;
   }

   private void fillTokenStack(LinSnbtReader.State state) {
      switch (state) {
         case LinSnbtReader.State.ReadValue(boolean mustBeCompound):
            this.readValue(mustBeCompound);
            break;
         case LinSnbtReader.State.InCompound inCompound:
            this.advanceCompound();
            break;
         case LinSnbtReader.State.CompoundEntryName compoundEntryName:
            this.readName();
            break;
         case LinSnbtReader.State.InList inList:
            this.advanceList();
            break;
         case LinSnbtReader.State.InByteArray inByteArray:
            this.advanceArray(
               LinToken.Byte.class,
               ByteBuffer::allocate,
               (buffer, t) -> buffer.put(t.value()),
               buffer -> new LinToken.ByteArrayContent(buffer.flip().asReadOnlyBuffer()),
               LinToken.ByteArrayEnd::new
            );
            break;
         case LinSnbtReader.State.InIntArray inIntArray:
            this.advanceArray(
               LinToken.Int.class,
               IntBuffer::allocate,
               (buffer, t) -> buffer.put(t.value()),
               buffer -> new LinToken.IntArrayContent(buffer.flip().asReadOnlyBuffer()),
               LinToken.IntArrayEnd::new
            );
            break;
         case LinSnbtReader.State.InLongArray inLongArray:
            this.advanceArray(
               LinToken.Long.class,
               LongBuffer::allocate,
               (buffer, t) -> buffer.put(t.value()),
               buffer -> new LinToken.LongArrayContent(buffer.flip().asReadOnlyBuffer()),
               LinToken.LongArrayEnd::new
            );
            break;
         default:
            throw new IllegalStateException(this.errorPrefix() + "Unknown state: " + state);
      }
   }

   private void readValue(boolean mustBeCompound) {
      this.stateStack.removeLast();
      SnbtToken token = this.read().token();
      if (token instanceof SnbtToken.CompoundStart) {
         this.stateStack.addLast(new LinSnbtReader.State.InCompound());
         this.stateStack.addLast(new LinSnbtReader.State.CompoundEntryName());
         this.tokenQueue.addLast(new LinToken.CompoundStart());
      } else {
         if (mustBeCompound) {
            throw this.unexpectedTokenSpecificError(token, SnbtToken.CompoundStart.INSTANCE.toString());
         }

         switch (token) {
            case SnbtToken.ListLikeStart listLikeStart:
               this.prepareListLike();
               break;
            case SnbtToken.Text(boolean quoted, String content):
               LinToken linToken = quoted ? new LinToken.String(content) : this.getTokenFor(content);
               this.tokenQueue.addLast(linToken);
               break;
            default:
               throw this.unexpectedTokenError(token);
         }
      }
   }

   private void advanceCompound() {
      SnbtToken token = this.read().token();
      switch (token) {
         case SnbtToken.CompoundEnd compoundEnd:
            this.stateStack.removeLast();
            this.tokenQueue.addLast(new LinToken.CompoundEnd());
            break;
         case SnbtToken.Separator separator:
            this.stateStack.addLast(new LinSnbtReader.State.CompoundEntryName());
            break;
         default:
            throw this.unexpectedTokenError(token);
      }
   }

   private void readName() {
      this.stateStack.removeLast();
      SnbtToken token = this.read().token();
      if (token instanceof SnbtToken.Text text) {
         token = this.read().token();
         if (!(token instanceof SnbtToken.EntrySeparator)) {
            throw this.unexpectedTokenSpecificError(token, SnbtToken.EntrySeparator.INSTANCE.toString());
         }

         this.stateStack.addLast(new LinSnbtReader.State.ReadValue(false));
         this.tokenQueue.addLast(new LinToken.Name(text.content()));
      } else {
         throw this.unexpectedTokenSpecificError(token, "Text");
      }
   }

   private void advanceList() {
      SnbtToken token = this.read().token();
      switch (token) {
         case SnbtToken.ListLikeEnd listLikeEnd:
            this.stateStack.removeLast();
            this.tokenQueue.addLast(new LinToken.ListEnd());
            break;
         case SnbtToken.Separator separator:
            this.stateStack.addLast(new LinSnbtReader.State.ReadValue(false));
            break;
         default:
            throw this.unexpectedTokenError(token);
      }
   }

   private <T extends Buffer, L extends LinToken> void advanceArray(
      Class<L> tagType, IntFunction<T> allocator, BiConsumer<T, L> putter, Function<T, LinToken> contentProducer, Supplier<LinToken> endProducer
   ) {
      boolean isEnd = false;
      T buffer = (T)allocator.apply(4096);

      while (buffer.hasRemaining()) {
         SnbtToken token = this.read().token();
         if (!(token instanceof SnbtToken.Text text)) {
            throw this.unexpectedTokenSpecificError(token, "Text");
         }

         LinToken nextValue = this.getTokenFor(text.content());
         if (!tagType.isInstance(nextValue)) {
            throw new NbtParseException(this.errorPrefix() + "Expected " + tagType.getSimpleName() + " token, got " + nextValue);
         }

         putter.accept(buffer, tagType.cast(nextValue));
         token = this.read().token();
         if (token instanceof SnbtToken.ListLikeEnd) {
            isEnd = true;
            break;
         }

         if (!(token instanceof SnbtToken.Separator)) {
            throw this.unexpectedTokenError(token);
         }
      }

      this.tokenQueue.addLast(contentProducer.apply(buffer));
      if (isEnd) {
         this.stateStack.removeLast();
         this.tokenQueue.addLast(endProducer.get());
      }
   }

   private void prepareListLike() {
      int initialCharIndex = this.charIndex;
      SnbtTokenWithMetadata typing = this.read();
      if (typing.token() instanceof SnbtToken.Text text && !text.quoted() && text.content().length() == 1) {
         SnbtTokenWithMetadata separatorCheck = this.read();
         if (separatorCheck.token() instanceof SnbtToken.ListTypeSeparator) {
            switch (text.content().charAt(0)) {
               case 'B':
                  this.stateStack.addLast(new LinSnbtReader.State.InByteArray());
                  this.tokenQueue.addLast(new LinToken.ByteArrayStart());
                  break;
               case 'I':
                  this.stateStack.addLast(new LinSnbtReader.State.InIntArray());
                  this.tokenQueue.addLast(new LinToken.IntArrayStart());
                  break;
               case 'L':
                  this.stateStack.addLast(new LinSnbtReader.State.InLongArray());
                  this.tokenQueue.addLast(new LinToken.LongArrayStart());
                  break;
               default:
                  throw new NbtParseException(this.errorPrefix() + "Invalid array type: " + text.content());
            }

            return;
         }

         this.readAgainStack.addFirst(separatorCheck);
      }

      this.readAgainStack.addFirst(typing);
      this.charIndex = initialCharIndex;
      this.stateStack.addLast(new LinSnbtReader.State.InList());
      this.stateStack.addLast(new LinSnbtReader.State.ReadValue(false));
      this.tokenQueue.addLast(new LinToken.ListStart());
   }

   private LinToken getTokenFor(String valueString) {
      char last = valueString.charAt(valueString.length() - 1);

      return switch (last) {
         case 'B', 'b' -> {
            LinToken.Byte var24;
            try {
               var24 = new LinToken.Byte(Byte.parseByte(valueString.substring(0, valueString.length() - 1)));
            } catch (NumberFormatException e) {
               LinToken.String var23 = new LinToken.String(valueString);
               yield var23;
            }

            yield var24;
         }
         case 'D', 'd' -> {
            LinToken.Double var22;
            try {
               var22 = new LinToken.Double(Double.parseDouble(valueString.substring(0, valueString.length() - 1)));
            } catch (NumberFormatException e) {
               LinToken.String var21 = new LinToken.String(valueString);
               yield var21;
            }

            yield var22;
         }
         case 'F', 'f' -> {
            LinToken.Float var20;
            try {
               var20 = new LinToken.Float(Float.parseFloat(valueString.substring(0, valueString.length() - 1)));
            } catch (NumberFormatException e) {
               LinToken.String var19 = new LinToken.String(valueString);
               yield var19;
            }

            yield var20;
         }
         case 'L', 'l' -> {
            LinToken.Long var18;
            try {
               var18 = new LinToken.Long(Long.parseLong(valueString.substring(0, valueString.length() - 1)));
            } catch (NumberFormatException e) {
               LinToken.String var17 = new LinToken.String(valueString);
               yield var17;
            }

            yield var18;
         }
         case 'S', 's' -> {
            LinToken.Short var16;
            try {
               var16 = new LinToken.Short(Short.parseShort(valueString.substring(0, valueString.length() - 1)));
            } catch (NumberFormatException e) {
               LinToken.String var15 = new LinToken.String(valueString);
               yield var15;
            }

            yield var16;
         }
         default -> {
            label53: {
               Record var14;
               try {
                  var14 = new LinToken.Int(Integer.parseInt(valueString));
               } catch (NumberFormatException var6) {
                  try {
                     var14 = new LinToken.Double(Double.parseDouble(valueString));
                  } catch (NumberFormatException var5) {
                     boolean isTrue = valueString.equalsIgnoreCase("true");
                     if (!isTrue && !valueString.equalsIgnoreCase("false")) {
                        var14 = new LinToken.String(valueString);
                        yield var14;
                     } else {
                        var14 = new LinToken.Byte((byte)(isTrue ? 1 : 0));
                        yield var14;
                     }
                     break label53;
                  }

                  yield var14;
                  break label53;
               }

               yield var14;
            }
         }
      };
   }

   private interface ArrayAdvancer<T extends Buffer, L extends LinToken> {
      Class<L> tagType();

      T allocate();

      void put(T array, L token);

      LinToken produceContent(T array);

      LinToken produceEnd();
   }

   private sealed interface State
      permits LinSnbtReader.State.InCompound,
      LinSnbtReader.State.CompoundEntryName,
      LinSnbtReader.State.InList,
      LinSnbtReader.State.InByteArray,
      LinSnbtReader.State.InIntArray,
      LinSnbtReader.State.InLongArray,
      LinSnbtReader.State.ReadValue {
      record CompoundEntryName() implements LinSnbtReader.State {
      }

      record InByteArray() implements LinSnbtReader.State {
      }

      record InCompound() implements LinSnbtReader.State {
      }

      record InIntArray() implements LinSnbtReader.State {
      }

      record InList() implements LinSnbtReader.State {
      }

      record InLongArray() implements LinSnbtReader.State {
      }

      record ReadValue(boolean mustBeCompound) implements LinSnbtReader.State {
      }
   }
}
