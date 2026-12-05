
package org.folio.sidecar.service.routing.lookup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.folio.sidecar.model.ScRoutingEntry.gatewayRoutingEntry;
import static org.folio.sidecar.support.TestConstants.MODULE_ID;
import static org.folio.sidecar.support.TestConstants.MODULE_NAME;
import static org.folio.sidecar.utils.RoutingUtils.EGRESS_USE_GATEWAY_HEADER;
import static org.mockito.Mockito.mock;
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

  @Mock
  private SidecarProperties sidecarProperties;

  private GatewayHeaderRoutingLookup gatewayHeaderLookup;

  @BeforeEach
  void setUp() {
    gatewayHeaderLookup = new GatewayHeaderRoutingLookup(
      GATEWAY_DESTINATION, sidecarProperties);
  }

  @ParameterizedTest
  @ValueSource(strings = {"true", "TRUE", "True"})
  void lookupRoute_positive_headerTrue(String headerValue) {
    var rc = mock(RoutingContext.class);
    var request = mock(HttpServerRequest.class);

    when(rc.request()).thenReturn(request);
    when(request.getHeader(EGRESS_USE_GATEWAY_HEADER)).thenReturn(headerValue);
    when(request.getHeader(OkapiHeaders.MODULE_ID)).thenReturn(null);
    when(sidecarProperties.getName()).thenReturn(MODULE_NAME);

    var actual = gatewayHeaderLookup.lookupRoute("/foo/entities", rc);

    assertThat(actual.succeeded()).isTrue();
    assertThat(actual.result()).isEqualTo(
      Optional.of(gatewayRoutingEntry(GATEWAY_DESTINATION)));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"false", "FALSE", "yes", "1"})
  void lookupRoute_negative_headerNotTrue(String headerValue) {
    var rc = mock(RoutingContext.class);
    var request = mock(HttpServerRequest.class);

    when(rc.request()).thenReturn(request);
    when(request.getHeader(EGRESS_USE_GATEWAY_HEADER)).thenReturn(headerValue);

    var actual = gatewayHeaderLookup.lookupRoute("/foo/entities", rc);

    assertThat(actual.succeeded()).isTrue();
    assertThat(actual.result()).isEmpty();
  }

  @Test
  void lookupRoute_positive_headerTrueAndModuleIdPresent() {
    var rc = mock(RoutingContext.class);
    var request = mock(HttpServerRequest.class);

    when(rc.request()).thenReturn(request);
    when(request.getHeader(EGRESS_USE_GATEWAY_HEADER)).thenReturn("true");
    when(request.getHeader(OkapiHeaders.MODULE_ID)).thenReturn(MODULE_ID);
    when(sidecarProperties.getName()).thenReturn(MODULE_NAME);

    var actual = gatewayHeaderLookup.lookupRoute("/foo/entities", rc);

    assertThat(actual.succeeded()).isTrue();
    assertThat(actual.result()).isEqualTo(
      Optional.of(gatewayRoutingEntry(GATEWAY_DESTINATION, MODULE_ID)));
  }
}
