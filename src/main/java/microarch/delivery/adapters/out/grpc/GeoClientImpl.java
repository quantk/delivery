package microarch.delivery.adapters.out.grpc;

import clients.geo.GeoGrpc;
import clients.geo.GeoProto.GetGeolocationRequest;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import jakarta.annotation.PreDestroy;
import libs.errs.Error;
import libs.errs.Guard;
import libs.errs.Result;
import microarch.delivery.ApplicationProperties;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.ports.GeoClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class GeoClientImpl implements GeoClient {
    private static final long DEADLINE_SECONDS = 5;

    private final ManagedChannel channel;
    private final GeoGrpc.GeoBlockingStub stub;

    public GeoClientImpl(ApplicationProperties properties) {
        var geoService = properties.getGrpc().getGeoService();
        this.channel = ManagedChannelBuilder.forAddress(geoService.getHost(), geoService.getPort()).usePlaintext()
                .build();
        this.stub = GeoGrpc.newBlockingStub(channel);
    }

    @PreDestroy
    public void shutdown() {
        if (!channel.isShutdown()) {
            channel.shutdown();
        }
    }

    @Override
    public Result<Location, Error> getLocation(String street) {
        var err = Guard.againstNullOrEmpty(street, "street");
        if (err != null) {
            return Result.failure(err);
        }

        var request = GetGeolocationRequest.newBuilder().setStreet(street).build();
        try {
            var response = stub.withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS).getGeolocation(request);
            var location = response.getLocation();
            return Location.create(location.getX(), location.getY());
        } catch (StatusRuntimeException e) {
            return Result.failure(Error.of("geo.request.failed", "Geo service failed to resolve street '" + street
                    + "': " + e.getStatus().getCode() + " " + e.getStatus().getDescription()));
        }
    }
}
