package microarch.delivery.adapters.out.grpc;

import clients.geo.GeoGrpc;
import clients.geo.GeoProto.GetGeolocationRequest;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import jakarta.annotation.PreDestroy;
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
    public Location getLocation(String street) {
        var request = GetGeolocationRequest.newBuilder().setStreet(street).build();
        try {
            var location = stub.withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS).getGeolocation(request)
                    .getLocation();
            var locationResult = Location.create(location.getX(), location.getY());
            if (locationResult.isFailure()) {
                throw new GeoServiceException("Geo service returned invalid location for street '" + street + "': "
                        + locationResult.getError().getMessage());
            }
            return locationResult.getValue();
        } catch (StatusRuntimeException e) {
            throw new GeoServiceException("Geo service failed to resolve street '" + street + "'", e);
        }
    }
}
