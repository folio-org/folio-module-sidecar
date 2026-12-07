package org.folio.sidecar.service.routing.lookup;

import static io.vertx.core.Future.succeededFuture;
import static org.folio.sidecar.integration.okapi.OkapiHeaders.EGRESS_USE_GATEWAY;
import static org.folio.sidecar.utils.RoutingUtils.hasHeaderWithValueIgnoreCase;

import io.vertx.core.Future;
import io.vertx.ext.web.RoutingContext;
import java.util.Optional;
import lombok.extern.log4j.Log4j2;
import org.folio.sidecar.configuration.properties.SidecarProperties;
import org.folio.sidecar.integration.okapi.OkapiHeaders;
import org.folio.sidecar.model.ScRoutingEntry;

@Log4j2
public class GatewayHeaderRoutingLookup extends GatewayRoutingLookup {

  public GatewayHeaderRoutingLookup(String gatewayDestination,
                                    SidecarProperties sidecarProperties) {
    super(gatewayDestination, sidecarProperties);
  }

  @Override
  public Future<Optional<ScRoutingEntry>> lookupRoute(String path, RoutingContext rc) {
    if (!hasHeaderWithValueIgnoreCase(rc, EGRESS_USE_GATEWAY, "true")) {
      return succeededFuture(Optional.empty());
    }

    log.debug("Routing request through the Gateway because {} header is true: path = {}", EGRESS_USE_GATEWAY, path);
    return succeededFuture(Optional.of(buildGatewayEntry(rc.request().getHeader(OkapiHeaders.MODULE_ID))));
  }
}
