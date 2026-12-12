package com.restapi.ecommerce.auth.jwt;

import java.security.Key;
import java.util.Date;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import com.restapi.ecommerce.auth.service.UserDetailsImpl;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

/** JWT utility class */
@Component
public class JwtUtils {
	private static final Logger logger = (Logger) LoggerFactory.getLogger(JwtUtils.class);

	@Value("${spring.app.jwtSecret}")
	private String jwtSecret;

	@Value("${spring.app.jwtExpirationMs}")
	private int jwtExpirationMs;

	@Value("${spring.app.jwtCookieName}")
	private String jwtCookie;

	@Value("${spring.app.jwtRefreshCookieName}")
	private String jwtRefreshCookie;

	@Value("${jwt.utils.msg001}")
	private String msg001;

	@Value("${jwt.utils.msg002}")
	private String msg002;

	@Value("${jwt.utils.msg003}")
	private String msg003;

	/**
	 * Retrieve the first cookie with the given name.
	 * 
	 * @param request
	 * @param name
	 * @return cookie  value
	 */
	public String getCookieValueByName(HttpServletRequest request, String name) {
		Cookie cookie = WebUtils.getCookie(request, name);
		if (cookie != null) {
			return cookie.getValue();
		} else {
			return null;
		}
	}

	public String getJwtFromCookies(HttpServletRequest request) {
		return getCookieValueByName(request, jwtCookie);
	}

	public String getJwtRefreshFromCookies(HttpServletRequest request) {
		return getCookieValueByName(request, jwtRefreshCookie);
	}

	private ResponseCookie generateCookie(String name, String value, String path) {
		ResponseCookie cookie = ResponseCookie.from(name, value)
				.path(path)
				.maxAge(24 * 60 * 60)
				.httpOnly(true)
				.sameSite("None")
				.secure(true)
				.build();
		return cookie;
    }

	/**
	 * Generate JWT from username, set it to cookie and return cookie.
	 */
	public ResponseCookie generateJwtCookie(UserDetailsImpl userPrincipal) {
		String jwt = generateTokenFromUsername(userPrincipal.getUsername());
		return generateCookie(jwtCookie, jwt, "/api");
	}

	public ResponseCookie generateJwtRefreshCookie(String refreshToken) {
		return generateCookie(jwtRefreshCookie, refreshToken, "/api/auth/refreshtoken");
	}

	/**
	 * Generate cookie with token value 'null' and return it
	 * 
	 * @param name
	 * @parama path
	 */
	public ResponseCookie getCleanCookie(String name, String path) {
		ResponseCookie cookie = ResponseCookie.from(name, null)
				.path(path)
				.build();
		return cookie;
	}

	public ResponseCookie getCleanJwtCookie() {
		return getCleanCookie(jwtCookie, "/api");
	}

	public ResponseCookie getCleanJwtRefreshCookie() {
		return getCleanCookie(jwtRefreshCookie, "/api/auth/refreshtoken");
	}

	public String generateTokenFromUsername(String username) {
		System.out.println(new Date((new Date()).getTime() + jwtExpirationMs));
		return Jwts.builder()
				.subject(username)
				.issuedAt(new Date())
				.expiration(new Date((new Date()).getTime() + jwtExpirationMs))
				.signWith(key())
				.compact();
	}

	/**
	 * Get username from JWT
	 */
	public String getUsernameFromJwtToken(String token) {
		return Jwts.parser()
				.verifyWith((SecretKey) key())
				.build()
				.parseSignedClaims(token)
				.getPayload()
				.getSubject();
	}

	/**
	 * Generate key using jwtSecret
	 */
	private Key key() {
		return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
	}

	/**
	 * Validate JWT token
	 * 
	 * @param authToken
	 * @return
	 */
	public boolean validateJwtToken(String authToken) throws Exception {
		try {
			Jwts.parser().verifyWith((SecretKey) key()).build().parseSignedClaims(authToken);
			return true;
		} catch (MalformedJwtException e) {
	        logger.error(msg001, e.getMessage());
	        throw e;
        } catch (UnsupportedJwtException e) {
            logger.error(msg002, e.getMessage());
            throw e;
        } catch (IllegalArgumentException e) {
            logger.error(msg003, e.getMessage());
            throw e;
        }
	}
}
