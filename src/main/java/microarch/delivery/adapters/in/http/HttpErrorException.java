package microarch.delivery.adapters.in.http;

import libs.errs.Error;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public final class HttpErrorException extends RuntimeException {
    private final HttpStatus status;
    private final Error error;

    private HttpErrorException(HttpStatus status, Error error) {
        super(error.toString());
        this.status = status;
        this.error = error;
    }

    public static HttpErrorException badRequest(Error error) {
        return new HttpErrorException(HttpStatus.BAD_REQUEST, error);
    }

    public static HttpErrorException conflict(Error error) {
        return new HttpErrorException(HttpStatus.CONFLICT, error);
    }

    public static HttpErrorException internalServerError(Error error) {
        return new HttpErrorException(HttpStatus.INTERNAL_SERVER_ERROR, error);
    }
}
