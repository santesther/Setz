package br.com.voleiareia.shared;

import org.springframework.http.HttpStatus;

public class DomainException extends RuntimeException {
    private final HttpStatus status;

    private DomainException(HttpStatus status, String msg) { super(msg); this.status = status; }
    public HttpStatus status() { return status; }

    public static DomainException notFound(String m) { return new DomainException(HttpStatus.NOT_FOUND, m); }
    public static DomainException forbidden(String m) { return new DomainException(HttpStatus.FORBIDDEN, m); }
    public static DomainException conflict(String m) { return new DomainException(HttpStatus.CONFLICT, m); }
    public static DomainException invalid(String m) { return new DomainException(HttpStatus.UNPROCESSABLE_ENTITY, m); }
    public static DomainException unauthorized(String m) { return new DomainException(HttpStatus.UNAUTHORIZED, m); }
}
