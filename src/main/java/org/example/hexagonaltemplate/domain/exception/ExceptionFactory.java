package org.example.hexagonaltemplate.domain.exception;

import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExceptionFactory {

    public static Supplier<DomainException> defer(ErrorCode errorCode, Object... args) {
        return () -> new DomainException(errorCode, args);
    }

    public static void throwEx(ErrorCode errorCode, Object... args) {
        throw new DomainException(errorCode, args);
    }

    public static DomainException create(ErrorCode errorCode, Object... args) {
        return new DomainException(errorCode, args);
    }
}
