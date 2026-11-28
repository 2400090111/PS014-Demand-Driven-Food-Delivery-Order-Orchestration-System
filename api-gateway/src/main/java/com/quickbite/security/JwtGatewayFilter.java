package com.quickbite.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
public class JwtGatewayFilter implements GlobalFilter {
    private final SecretKey key;

    public JwtGatewayFilter(@Value("${app.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        HttpMethod method = exchange.getRequest().getMethod();

        boolean publicRequest =
                (path.equals("/api/users/register") || path.equals("/api/users/login")) ||
                (method == HttpMethod.GET && (path.startsWith("/api/restaurants") || path.startsWith("/api/foods")));

        if (publicRequest) {
            return chain.filter(exchange);
        }

        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            return unauthorized(exchange, "Bearer token is required");
        }

        try {
            Claims claims = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(auth.substring(7)).getPayload();

            Long userId = ((Number) claims.get("userId")).longValue();
            String role = String.valueOf(claims.get("role"));

            if (isOwnerPath(path, method) && !"RESTAURANT_OWNER".equals(role)) {
                return forbidden(exchange, "Restaurant owner role required");
            }

            if (isCustomerPath(path, method) && !"CUSTOMER".equals(role)) {
                return forbidden(exchange, "Customer role required");
            }

            ServerWebExchange mutated = exchange.mutate()
                    .request(r -> r.headers(h -> {
                        h.remove("X-User-Id");
                        h.remove("X-Role");
                        h.add("X-User-Id", String.valueOf(userId));
                        h.add("X-Role", role);
                    }))
                    .build();

            return chain.filter(mutated);
        } catch (JwtException | IllegalArgumentException ex) {
            return unauthorized(exchange, "Invalid or expired JWT");
        }
    }

    private boolean isOwnerPath(String path, HttpMethod method) {
        return path.matches("/api/restaurants(/.*)?") &&
               method != HttpMethod.GET ||
               path.matches("/api/restaurants/\\d+/menu(/.*)?") && method != HttpMethod.GET ||
               path.matches("/api/orders/\\d+/status");
    }

    private boolean isCustomerPath(String path, HttpMethod method) {
        return method == HttpMethod.POST && path.equals("/api/orders")
                || path.matches("/api/orders/\\d+/pay")
                || path.equals("/api/orders/my");
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return write(exchange, message);
    }

    private Mono<Void> forbidden(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return write(exchange, message);
    }

    private Mono<Void> write(ServerWebExchange exchange, String message) {
        byte[] bytes = ("{\"error\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}
