package org.folio.sidecar.service.routing.lookup;

import static io.vertx.core.Future.succeededFuture;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.folio.sidecar.model.ScRoutingEntry.gatewayRoutingEntry;

import io.vertx.core.Future;
import io.vertx.ext.web.RoutingContext;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.folio.sidecar.configuration.properties.SidecarProperties;
import org.folio.sidecar.integration.okapi.OkapiHeaders;
import org.folio.sidecar.model.ScRoutingEntry;

@Log4j2
@RequiredArgsConstructor
public class GatewayRoutingLookup implements RoutingLookup {

  private final String gatewayDestination;
  private final SidecarProperties sidecarProperties;

  @Override
  public Future<Optional<ScRoutingEntry>> lookupRoute(String path, RoutingContext rc) {
    var moduleIdHeader = rc.request().getHeader(OkapiHeaders.MODULE_ID);

    log.warn("Egress routing entry was not found for the request's path. Forwarding request to the Gateway: "
        + "moduleId = {}, path = {}, destination = {}, x-okapi-module-id = {}",
      sidecarProperties.getName(), path, gatewayDestination, moduleIdHeader);

    return succeededFuture(Optional.of(buildGatewayEntry(moduleIdHeader)));
  }

  /**
   * Creates a routing entry that forwards a request to the Gateway, without logging.
   *
   * @param moduleIdHeader - value of the {@code x-okapi-module-id} header, may be blank
   */
  protected ScRoutingEntry buildGatewayEntry(String moduleIdHeader) {
    return isBlank(moduleIdHeader)
      ? gatewayRoutingEntry(gatewayDestination)
      : gatewayRoutingEntry(gatewayDestination, moduleIdHeader);
  }
}
