package com.chefbrain.security.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;


import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT (JSON Web Token) 工具类
 * 负责 Token 的生成、解析和校验
 * @author Anyang
 */
@Slf4j
@Component
public class JwtUtil {

    // 从 application.yaml 中读取 JWT 密钥 (jwt.secret)
    @Value("${jwt.secret}")
    private String secret;

    // 从 application.yaml 中读取 JWT 过期时间 (jwt.expiration-ms)
    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    private SecretKey secretKey;
    private JwtParser jwtParser;

    /**
     * 在 @Value 注入后，初始化 SecretKey 和 JwtParser
     */
    @jakarta.annotation.PostConstruct
    protected void init() {
        // 1. 基于 Base64 密钥字符串生成 SecretKey
        // 必须确保 application.yaml 中的密钥足够长 (例如，HS512 至少需要 64 字节)
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());

        // 2. 创建一个可重用的 JwtParser
        this.jwtParser = Jwts.parser()
                .verifyWith(this.secretKey)
                .build();
    }

    /**
     * 核心：生成 Token
     *
     * @param username 用户名
     * @return JWT
     */
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        log.info("开始为用户 [{}] 生成 JWT, 过期时间: {}", username, expiryDate);

        return Jwts.builder()
                .claims(claims)       // 设置自定义声明（如果需要）
                .subject(username)   // 设置主题（用户名）
                .issuedAt(now)          // 设置签发时间
                .expiration(expiryDate)  // 设置过期时间
                .signWith(secretKey)    // 使用 HS512 签名
                .compact();
    }

    /**
     * 核心：从 Token 中解析用户名
     *
     * @param token JWT
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    /**
     * 核心：校验 Token 是否有效
     * (是否过期 + 签名是否正确)
     *
     * @param token       JWT
     * @param userDetails Spring Security 的 UserDetails
     * @return 是否有效
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = getUsernameFromToken(token);
            // 校验用户名是否匹配 且 Token 未过期
            // (我们这里是无状态的，只要签名正确且未过期即认为有效)
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (Exception e) {
            // 如果解析失败（包括已过期），validateToken 即为 false
            return false;
        }
    }

    // -------------------- 辅助方法 --------------------

    /**
     * 检查 Token 是否已过期
     * @param token JWT
     * @return 是否过期
     */
    private boolean isTokenExpired(String token) {
        try {
            Date expiration = getClaimFromToken(token, Claims::getExpiration);
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            // 明确捕获 ExpiredJwtException，即使 getClaimFromToken 也会抛
            return true;
        }
    }

    /**
     * 从 Token 中获取指定的 Claim (声明)
     * @param token JWT
     * @param claimsResolver Function<Claims, T>
     * @return T
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * (私有) 使用 JwtParser 解析 Token 获取所有 Claims
     * @param token JWT
     * @return Claims
     */
    private Claims getAllClaimsFromToken(String token) {
        try {
            return jwtParser.parseSignedClaims(token).getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("JWT 解析失败: Token 已过期 (token={})", token, e);
            throw e;
        } catch (UnsupportedJwtException e) {
            log.warn("JWT 解析失败: 不支持的 Token (token={})", token, e);
            throw new RuntimeException("不支持的 JWT", e);
        } catch (MalformedJwtException e) {
            log.warn("JWT 解析失败: Token 格式错误 (token={})", token, e);
            throw new RuntimeException("JWT 格式错误", e);
        } catch (SignatureException e) {
            log.warn("JWT 解析失败: 签名校验失败 (token={})", token, e);
            throw new RuntimeException("JWT 签名无效", e);
        } catch (IllegalArgumentException e) {
            log.warn("JWT 解析失败: Token 为空或非法参数 (token={})", token, e);
            throw new RuntimeException("JWT 参数非法", e);
        }
    }
}
