
package com.maretti.gamevault.seguridad;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service // Registra el servicio en Spring
@RequiredArgsConstructor // Inyecta JwtEncoder mediante constructor
public class JwtService {

    private final JwtEncoder jwtEncoder; // Genera y firma tokens JWT

    @Value("${gamevault.jwt.expiration-minutes}") // Lee la duración configurada
    private long expirationMinutes;

    // Genera un token para el usuario autenticado
    public String generarToken(Authentication authentication) {

        Instant ahora = Instant.now(); // Obtiene el momento actual

        // Extrae los roles del usuario sin el prefijo ROLE_
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.replace("ROLE_", ""))
                .toList();

        // Construye los datos que contendrá el token
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("gamevault") // Emisor del token
                .issuedAt(ahora) // Fecha de emisión
                .expiresAt(ahora.plusSeconds(expirationMinutes * 60)) // Caducidad
                .subject(authentication.getName()) // Nombre del usuario
                .claim("roles", roles) // Roles del usuario
                .build();

        // Configura el algoritmo de firma HS256
        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();

        // Firma el JWT y devuelve su representación como texto
        return jwtEncoder.encode(
                JwtEncoderParameters.from(jwsHeader, claims)
        ).getTokenValue();
    }

    // Devuelve la duración del token en segundos
    public long getExpiresInSeconds() {
        return expirationMinutes * 60;
    }
}
