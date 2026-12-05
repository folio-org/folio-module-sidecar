package org.folio.sidecar.service.routing.lookup;

import static io.vertx.core.Future.succeededFuture;
import static org.folio.sidecar.utils.RoutingUtils.EGRESS_USE_GATEWAY_HEADER;
import static org.folio.sidecar.utils.RoutingUtils.hasHeaderWithExactValue;

import io.vertx.core.Future;
import io.vertx.ext.web.RoutingContext;
import java.util.Optional;
import lombok.extern.log4j.Log4j2;
import org.folio.sidecar.configuration.properties.SidecarProperties;
import org.folio.sidecar.model.ScRoutingEntry;

@Log4j2
public class GatewayHeaderRoutingLookup extends GatewayRoutingLookup {

  public GatewayHeaderRoutingLookup(String gatewayDestination,
                                    SidecarProperties sidecarProperties) {
    super(gatewayDestination, sidecarProperties);
  }

  @Override
  public Future<Optional<ScRoutingEntry>> lookupRoute(String path, RoutingContext rc) {
    if (!hasHeaderWithExactValue(rc, EGRESS_USE_GATEWAY_HEADER, "true")) {
      return succeededFuture(Optional.empty());
    }
    log.info("Routing request through gateway because {} header is set to true",
      EGRESS_USE_GATEWAY_HEADER);
    return super.lookupRoute(path, rc);
  }
}
