package bin.cnpcplus.script.client;

import java.lang.reflect.Type;
import java.util.List;

public final class ApiCompletion {
   private ApiCompletion() {
   }

   public static ApiCompletion.Result complete(String text, int cursor, String context, List<String> hooks) {
      bin.cnpcplus.script.ApiCompletion.Result result = bin.cnpcplus.script.ApiCompletion.complete(text, cursor, context, hooks);
      return new ApiCompletion.Result(result.start(), result.entries().stream().map(ApiCompletion::entry).toList());
   }

   public static List<ApiCompletion.Entry> hint(String text, int cursor, String context) {
      return bin.cnpcplus.script.ApiCompletion.hint(text, cursor, context).stream().map(ApiCompletion::entry).toList();
   }

   public static List<ApiCompletion.Entry> members(Class<?> owner) {
      return bin.cnpcplus.script.ApiCompletion.members(owner).stream().map(ApiCompletion::entry).toList();
   }

   public static Class<?> runtimeWrapper(Class<?> owner) {
      return bin.cnpcplus.script.ApiCompletion.runtimeWrapper(owner);
   }

   private static ApiCompletion.Entry entry(bin.cnpcplus.script.ApiCompletion.Entry entry) {
      return new ApiCompletion.Entry(entry.name(), entry.insert(), entry.signature(), entry.type(), entry.method());
   }

   public record Entry(String name, String insert, String signature, Type type, boolean method) {
   }

   public record Result(int start, List<ApiCompletion.Entry> entries) {
   }
}
