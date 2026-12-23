package com.auth0.jwt.interfaces;

import com.auth0.jwt.exceptions.JWTDecodeException;

public interface JWTPartsParser {
   Payload parsePayload(String var1) throws JWTDecodeException;

   Header parseHeader(String var1) throws JWTDecodeException;
}
