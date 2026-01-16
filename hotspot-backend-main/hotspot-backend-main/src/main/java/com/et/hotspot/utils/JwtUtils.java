package com.et.hotspot.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;

public class JwtUtils {
    private static final String SECRET_KEY = "ETNet";

    public static String genToken(String username, Integer expireTime) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expireTime))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }

//    public static Boolean validateToken(String token, String userName){
//        String userNameInToken = getUserName(token);
//        return (userNameInToken.equals(userName) && !isTokenExpired(token));
//    }

//    public static String getUserName(String token){
//        return parseToken(token).getSubject();
//    }

    public static Boolean isTokenExpired(String token){
        return parseToken(token).getExpiration().before(new Date());
    }

    public static Boolean isTokenExpired(Claims claims){
        return claims.getExpiration().before(new Date());
    }

}
