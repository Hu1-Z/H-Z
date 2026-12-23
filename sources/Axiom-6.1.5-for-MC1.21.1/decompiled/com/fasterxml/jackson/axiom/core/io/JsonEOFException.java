package com.fasterxml.jackson.axiom.core.io;

import com.fasterxml.jackson.axiom.core.JsonParseException;
import com.fasterxml.jackson.axiom.core.JsonParser;
import com.fasterxml.jackson.axiom.core.JsonToken;

public class JsonEOFException extends JsonParseException {
   private static final long serialVersionUID = 1L;
   protected final JsonToken _token;

   public JsonEOFException(JsonParser p, JsonToken token, String msg) {
      super(p, msg);
      this._token = token;
   }

   public JsonToken getTokenBeingDecoded() {
      return this._token;
   }
}
