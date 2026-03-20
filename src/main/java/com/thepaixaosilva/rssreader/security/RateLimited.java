package com.thepaixaosilva.rssreader.security;

import java.lang.annotation.*;
import java.time.Duration;

/**
 * Annotation para marcar endpoints que devem ser protegidos com rate limiting
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimited {

    /**
     * Capacidade máxima do bucket (número de requisições)
     */
    long capacity() default 100;

    /**
     * Número de requisições a serem adicionadas no refill
     */
    long refillCapacity() default 20;

    /**
     * Tipo de rate limit (flexível para diferentes endpoints)
     */
    LimitType type() default LimitType.STANDARD;

    enum LimitType {
        // Muito restritivo - para auth
        STRICT(100, 30, Duration.ofMinutes(1)),

        // Padrão - para leitura
        STANDARD(1000, 200, Duration.ofMinutes(1)),

        // Mais permissivo - para operações de escrita
        MODERATE(500, 100, Duration.ofMinutes(1)),

        // Permissivo - para buscas
        PERMISSIVE(2000, 500, Duration.ofMinutes(1));

        public final long capacity;
        public final long refillCapacity;
        public final Duration refillDuration;

        LimitType(long capacity, long refillCapacity, Duration refillDuration) {
            this.capacity = capacity;
            this.refillCapacity = refillCapacity;
            this.refillDuration = refillDuration;
        }
    }
}
