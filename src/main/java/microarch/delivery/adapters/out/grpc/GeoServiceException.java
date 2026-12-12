package microarch.delivery.adapters.out.grpc;

public class GeoServiceException extends RuntimeException {
    public GeoServiceException(String message) {
        super(message);
    }

    public GeoServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
