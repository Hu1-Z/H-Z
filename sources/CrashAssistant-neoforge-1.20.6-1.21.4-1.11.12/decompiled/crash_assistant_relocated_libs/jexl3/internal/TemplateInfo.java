package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlInfo;
import java.util.Set;

public class TemplateInfo extends JexlInfo {
   private final Set<String> ignoredTokens;

   public TemplateInfo(JexlInfo info, Set<String> ignoredTokens) {
      super(info);
      this.ignoredTokens = ignoredTokens;
   }

   public Set<String> getIgnoredTokens() {
      return this.ignoredTokens;
   }
}
