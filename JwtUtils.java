package qfind.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;
import java.util.Date;


@Component
public class JwtUtils {
    private static final long EXPIRE_TIME = 60*60*1000L*24*14;  //过期时间
    private static final String SECRET_KEY = "woyoudianxiangchuquwan11"; //密钥
    //生成Token
    public String creatToken(Long userId ,String username,String role ){
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        return Jwts.builder()
                .setSubject(username)
                .claim("userId",userId)
                .claim("role",role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE_TIME))
                .signWith(signatureAlgorithm.HS256,SECRET_KEY)
                .compact();
    }

    //解析Token（校验）
    public Claims parseToken(String token){
        return Jwts.parser()
                   .setSigningKey(SECRET_KEY)
                   .parseClaimsJws(token)
                   .getBody();
    }


}
