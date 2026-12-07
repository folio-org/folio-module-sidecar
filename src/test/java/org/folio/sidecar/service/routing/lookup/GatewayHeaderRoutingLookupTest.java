package org.folio.sidecar.service.routing.lookup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.folio.sidecar.integration.okapi.OkapiHeaders.EGRESS_USE_GATEWAY;
import static org.folio.sidecar.model.ScRoutingEntry.gatewayRoutingEntry;
import static org.folio.sidecar.support.TestConstants.MODULE_ID;
import static org.mockito.Mockito.when;

import io.vertx.core.http.HttpServerRequest;
import io.vertx.ext.web.RoutingContext;
import java.util.Optional;
import org.folio.sidecar.configuration.properties.SidecarProperties;
import org.folio.sidecar.integration.okapi.OkapiHeaders;
import org.folio.support.types.UnitTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@UnitTest
@ExtendWith(MockitoExtension.class)
class GatewayHeaderRoutingLookupTest {

  private static final String GATEWAY_DESTINATION = "http://gateway:8080";

  @Mock private SidecarProperties sidecarProperties;
  @Mock private RoutingContext rc;
  @Mock private HttpServerRequest request;

  private GatewayHeaderRoutingLookup gatewayHeaderLookup;

  @BeforeEach
  void setUp() {
    gatewayHeaderLookup = new GatewayHeaderRoutingLookup(GATEWAY_DESTINATION, sidecarProperties);
  }

  @ParameterizedTest
  @ValueSource(strings = {"true", "TRUE", "True"})
  void lookupRoute_positive_headerTrue(String headerValue) {
    givenHeaders(headerValue, null);

    var actual = gatewayHeaderLookup.lookupRoute("/foo/entities", rc);

    assertThat(actual.succeeded()).isTrue();
    assertThat(actual.result()).isEqualTo(Optional.of(gatewayRoutingEntry(GATEWAY_DESTINATION)));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"false", "FALSE", "yes", "1"})
  void lookupRoute_negative_headerNotTrue(String headerValue) {
    when(rc.request()).thenReturn(request);
    when(request.getHeader(EGRESS_USE_GATEWAY)).thenReturn(headerValue);

    var actual = gatewayHeaderLookup.lookupRoute("/foo/entities", rc);

    assertThat(actual.succeeded()).isTrue();
    assertThat(actual.result()).isEmpty();
  }

  @Test
  void lookupRoute_positive_headerTrueAndModuleIdPresent() {
    givenHeaders("true", MODULE_ID);

    var actual = gatewayHeaderLookup.lookupRoute("/foo/entities", rc);

    assertThat(actual.succeeded()).isTrue();
    assertThat(actual.result()).isEqualTo(Optional.of(gatewayRoutingEntry(GATEWAY_DESTINATION, MODULE_ID)));
  }

  private void givenHeaders(String useGatewayHeader, String moduleIdHeader) {
    when(rc.request()).thenReturn(request);
    when(request.getHeader(EGRESS_USE_GATEWAY)).thenReturn(useGatewayHeader);
    when(request.getHeader(OkapiHeaders.MODULE_ID)).thenReturn(moduleIdHeader);
  }
}
