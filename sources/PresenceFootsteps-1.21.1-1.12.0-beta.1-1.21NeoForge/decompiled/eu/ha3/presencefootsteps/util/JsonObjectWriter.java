package eu.ha3.presencefootsteps.util;

import com.google.gson.stream.JsonWriter;
import java.io.IOException;

public interface JsonObjectWriter extends AutoCloseable {
   static JsonObjectWriter of(JsonWriter writer) throws IOException {
      writer.setIndent("    ");
      return () -> writer;
   }

   JsonWriter writer();

   default void field(String name, String data) throws IOException {
      this.writer().name(name);
      this.writer().value(data);
   }

   default void field(String name, int data) throws IOException {
      this.writer().name(name);
      this.writer().value(data);
   }

   default void field(String name, long data) throws IOException {
      this.writer().name(name);
      this.writer().value(data);
   }

   default void field(String name, float data) throws IOException {
      this.writer().name(name);
      this.writer().value(data);
   }

   default void field(String name, JsonObjectWriter.WriteAction action) throws IOException {
      this.writer().name(name);
      action.write();
   }

   default void object(JsonObjectWriter.WriteAction action) throws IOException {
      this.writer().beginObject();
      action.write();
      this.writer().endObject();
   }

   default void object(String name, JsonObjectWriter.WriteAction action) throws IOException {
      this.writer().name(name);
      this.object(action);
   }

   default void array(String name, JsonObjectWriter.WriteAction action) throws IOException {
      this.writer().name(name);
      this.array(action);
   }

   default void array(JsonObjectWriter.WriteAction action) throws IOException {
      this.writer().beginArray();
      action.write();
      this.writer().endArray();
   }

   default <T> void each(Iterable<T> iterable, JsonObjectWriter.WriteConsumer<T> action) throws IOException {
      for (T t : iterable) {
         action.write(t);
      }
   }

   @Override
   default void close() throws IOException {
      this.writer().close();
   }

   interface WriteAction {
      void write() throws IOException;
   }

   interface WriteConsumer<T> {
      void write(T var1) throws IOException;
   }
}
