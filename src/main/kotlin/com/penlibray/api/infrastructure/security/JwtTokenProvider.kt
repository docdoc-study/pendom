package com.penlibray.api.infrastructure.security

import com.penlibray.api.domain.auth.TokenType
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.*
import java.util.concurrent.TimeUnit
import javax.crypto.SecretKey

@Component
class JwtTokenProvider {

    @Value("\${jwt.secret}")
    private lateinit var secret: String

    private fun getSigningKey(): SecretKey {
        return Keys.hmacShaKeyFor(secret.toByteArray())
    }

    fun generateToken(accountId: String, tokenType: TokenType): String {
        val now = Date()
        val expiryDate = when (tokenType.expirationDays) {
            null -> null // 만료 없음
            else -> Date(now.time + TimeUnit.DAYS.toMillis(tokenType.expirationDays))
        }

        val builder = Jwts.builder()
            .subject(accountId)
            .claim("type", tokenType.name)
            .issuedAt(now)
            .signWith(getSigningKey())

        if (expiryDate != null) {
            builder.expiration(expiryDate)
        }

        return builder.compact()
    }

    fun getAccountIdFromToken(token: String): String {
        val claims = Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .payload

        return claims.subject
    }

    fun getTokenTypeFromToken(token: String): TokenType {
        val claims = Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .payload

        val typeString = claims.get("type", String::class.java)
        return TokenType.valueOf(typeString)
    }

    fun validateToken(token: String): Boolean {
        return try {
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
            true
        } catch (e: Exception) {
            false
        }
    }
}