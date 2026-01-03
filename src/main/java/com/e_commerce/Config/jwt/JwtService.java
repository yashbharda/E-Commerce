package com.e_commerce.Config.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtService {

    public static final long JWT_TOKEN_VALIDITY= 5 * 60 * 60*1000;

    private String secret="kA93jfUq8Z1xLpBn7Vr2WmCd6Y0eXtFsaskdjhkjshdkhashdhaskfhkjdhfkjdhfkjhsdkjhsdkjfhskdjfhsdkjfhksdhfksdhfkhdfsh";


    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY))
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    public String getUsernameFromToken(String token){
        return getClaims(token).getSubject();
    }

    private Claims getClaims(String token) {
        return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
    }

    private Boolean isTokenExpiring(String token){
        return getClaims(token).getExpiration().before(new Date());
    }

    public Boolean validateToken(String token,UserDetails userDetails)
    {
        final String username=getUsernameFromToken(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpiring(token));
    }

}
