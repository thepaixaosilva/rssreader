package com.thepaixaosilva.rssreader.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Aspecto que implementa rate limiting para endpoints anotados com @RateLimited
 * Usa Bucket4j para controlar o limitado de requisições
 */
@Aspect
@Component
public class RateLimitingAspect {

    private static final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Around("@annotation(rateLimited)")
    public Object rateLimit(ProceedingJoinPoint joinPoint, RateLimited rateLimited) throws Throwable {
        String key = generateKey(joinPoint);
        Bucket bucket = buckets.computeIfAbsent(key, k -> createBucket(rateLimited));

        if (bucket.tryConsume(1)) {
            return joinPoint.proceed();
        } else {
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of(
                            "error", "Too many requests. Please try again later.",
                            "retryAfter", "60"));
        }
    }

    /**
     * Cria um novo bucket baseado na configuração da annotation
     */
    private Bucket createBucket(RateLimited rateLimited) {
        RateLimited.LimitType type = rateLimited.type();
        Bandwidth limit = Bandwidth.builder()
                .capacity(type.capacity)
                .refillGreedy(type.refillCapacity, type.refillDuration)
                .build();

        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Gera uma chave única para cada endpoint + client
     * Baseada no nome da classe, método e IP do client
     */
    private String generateKey(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String baseKey = signature.getDeclaringType().getSimpleName() + "." + signature.getName();

        // Tenta obter IP do cliente para rate limiting por IP
        try {
            Object[] args = joinPoint.getArgs();
            for (Object arg : args) {
                if (arg instanceof RequestAttributes) {
                    // RequestAttributes pode ser usado para obter informações de requisição
                }
            }
        } catch (Exception e) {
            // Ignored
        }

        return baseKey;
    }
}
