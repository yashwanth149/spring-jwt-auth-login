package com.authforge.service;

import java.security.SecureRandom;
import java.util.Date;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	/**
	 * Generates a new cryptographically secure 256-bit JWT signing secret in
	 * hexadecimal format for secret key rotation.
	 *
	 * The generated key should replace the existing JWT secret in the environment
	 * configuration.
	 *
	 * Generate a new key whenever the existing signing secret needs rotation.
	 */
	@SuppressWarnings("unused")
	private String jwtSecretKeyGenerator() {
		byte[] secret = new byte[32]; // 256 bits

		new SecureRandom().nextBytes(secret);

		return HexFormat.of().formatHex(secret);
	}

	@Value("${security.jwt.secret}")
	private String JWT_SECRET_KEY;

	@Value("${security.jwt.expiration}")
	private long jwtExpiration;

	public String extractUserName(String jwtToken) {
		return extractClaim(jwtToken, Claims::getSubject);
	}

	private Claims extractAllCalims(String jwtToken) {
		return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(jwtToken).getPayload();
	}

	private SecretKey getSigningKey() {
		byte[] keyBytes = Decoders.BASE64.decode(JWT_SECRET_KEY);
		return Keys.hmacShaKeyFor(keyBytes);
	}

	public <T> T extractClaim(String jwtToken, Function<Claims, T> claimResolver) {
		final Claims claim = extractAllCalims(jwtToken);
		return claimResolver.apply(claim);
	}

	public String generateToken(UserDetails userDetails) {
		return generateToken(new HashMap<>(), userDetails);
	}

	public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
		return buildToken(extraClaims, userDetails, jwtExpiration);
	}

	private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long jwtExpirationTime) {

		return Jwts.builder().claims(extraClaims).subject(userDetails.getUsername())
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + jwtExpirationTime)).signWith(getSigningKey())
				.compact();
	}

	public boolean isTokenValid(String jwtToken, UserDetails userDetails) {
		String userName = extractUserName(jwtToken);

		return (userName.equals(userDetails.getUsername()) && !isTokenExpired(jwtToken));
	}

	private boolean isTokenExpired(String jwtToken) {
		return expirationTime(jwtToken).before(new Date());
	}

	private Date expirationTime(String jwtToken) {

		return extractClaim(jwtToken, Claims::getExpiration);
	}

}
