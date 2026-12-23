package com.auth0.jwt;

import com.auth0.jwt.exceptions.JWTDecodeException;

abstract class TokenUtils {
   static String[] splitToken(String token) throws JWTDecodeException {
      if (token == null) {
         throw new JWTDecodeException("The token is null.");
      } else {
         char delimiter = '.';
         int firstPeriodIndex = token.indexOf(delimiter);
         if (firstPeriodIndex == -1) {
            throw wrongNumberOfParts(0);
         } else {
            int secondPeriodIndex = token.indexOf(delimiter, firstPeriodIndex + 1);
            if (secondPeriodIndex == -1) {
               throw wrongNumberOfParts(2);
            } else if (token.indexOf(delimiter, secondPeriodIndex + 1) != -1) {
               throw wrongNumberOfParts("> 3");
            } else {
               return new String[]{
                  token.substring(0, firstPeriodIndex), token.substring(firstPeriodIndex + 1, secondPeriodIndex), token.substring(secondPeriodIndex + 1)
               };
            }
         }
      }
   }

   private static JWTDecodeException wrongNumberOfParts(Object partCount) {
      return new JWTDecodeException(String.format("The token was expected to have 3 parts, but got %s.", partCount));
   }
}
