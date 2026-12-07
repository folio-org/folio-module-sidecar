package org.folio.sidecar.it;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.folio.sidecar.integration.okapi.OkapiHeaders.EGRESS_USE_GATEWAY;
import static org.folio.sidecar.support.TestConstants.USER_TOKEN;
import static org.hamcrest.Matchers.is;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.MappingBuilder;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.stubbing.StubMapping;
import io.quarkus.test.junit.TestProfile;
import io.restassured.filter.log.LogDetail;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.folio.sidecar.integration.okapi.OkapiHeaders;
import org.folio.sidecar.support.TestConstants;
import org.folio.sidecar.support.TestJwtGenerator;
import org.folio.sidecar.support.TestUtils;
import org.folio.sidecar.support.extensions.EnableWireMock;
import org.folio.sidecar.support.extensions.InjectWireMock;
import org.folio.sidecar.support.profile.CommonIntegrationTestProfile;
import org.folio.support.types.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The module and the gateway share one WireMock server. The gateway is told apart from the module by its path prefix
 * {@link #GATEWAY_PREFIX}, which the test profile adds to the gateway destination.
 */
@IntegrationTest
@TestProfile(GatewayHeaderRoutingIT.GatewayHeaderTestProfile.class)
@EnableWireMock(verbose = true)
class GatewayHeaderRoutingIT {

  private static final String GATEWAY_PREFIX = "/kong";
  private static final String MODULE_PATH = "/bar/entities";
  private static final String GATEWAY_PATH = GATEWAY_PREFIX + MODULE_PATH;
  private static final String ENTITY_BODY = "{\"name\":\"entity\",\"description\":\"An entity description\"}";
  private static final String CREATED_ENTITY_BODY = """
    {"id":"d747fc05-736e-494f-9b25-205c90d9d79a","name":"entity","description":"An entity description"}""";

  @ConfigProperty(name = "keycloak.url")
  String keycloakUrl;

  @InjectWireMock
  WireMockServer wireMockServer;

  private String authToken;
  private StubMapping gatewayStub;

  @BeforeEach
  void init() {
    authToken = TestJwtGenerator.generateJwtString(keycloakUrl, TestConstants.TENANT_NAME);

    // Keep request verification isolated between tests.
    wireMockServer.resetRequests();
  }

  @AfterEach
  void removeGatewayStub() {
    if (gatewayStub != null) {
      wireMockServer.removeStub(gatewayStub);
      gatewayStub = null;
    }
  }

  @Test
  void handleEgressRequest_positive_gatewayHeaderTrue() {
    givenGatewayResponds(aResponse().withStatus(SC_CREATED).withBody(CREATED_ENTITY_BODY));

    postEntity("true")
      .statusCode(is(SC_CREATED))
      .contentType(is(APPLICATION_JSON))
      .body(
        "id", is("d747fc05-736e-494f-9b25-205c90d9d79a"),
        "name", is("entity"),
        "description", is("An entity description")
      );

    // Sent to the gateway (not to the module), and the routing header is removed.
    wireMockServer.verify(1, postRequestedFor(urlPathEqualTo(GATEWAY_PATH)).withoutHeader(EGRESS_USE_GATEWAY));
    wireMockServer.verify(0, postRequestedFor(urlPathEqualTo(MODULE_PATH)));
  }

  @Test
  void handleEgressRequest_positive_gatewayHeaderFalse() {
    givenGatewayResponds(aResponse().withStatus(SC_CREATED).withBody(CREATED_ENTITY_BODY));

    postEntity("false")
      .statusCode(is(SC_CREATED))
      .contentType(is(APPLICATION_JSON))
      .body("id", is("d747fc05-736e-494f-9b25-205c90d9d79a"));

    // A non-true value keeps normal egress routing, and the header is not removed on that path.
    wireMockServer.verify(1,
      postRequestedFor(urlPathEqualTo(MODULE_PATH)).withHeader(EGRESS_USE_GATEWAY, equalTo("false")));
    wireMockServer.verify(0, postRequestedFor(urlPathEqualTo(GATEWAY_PATH)));
  }

  @Test
  void handleEgressRequest_positive_gatewayHeaderAbsent() {
    givenGatewayResponds(aResponse().withStatus(SC_CREATED).withBody(CREATED_ENTITY_BODY));

    postEntity(null)
      .statusCode(is(SC_CREATED))
      .contentType(is(APPLICATION_JSON))
      .body("id", is("d747fc05-736e-494f-9b25-205c90d9d79a"));

    wireMockServer.verify(1, postRequestedFor(urlPathEqualTo(MODULE_PATH)).withoutHeader(EGRESS_USE_GATEWAY));
    wireMockServer.verify(0, postRequestedFor(urlPathEqualTo(GATEWAY_PATH)));
  }

  @Test
  void handleEgressRequest_negative_gatewayDeniesRequest() {
    var denialBody = "{\"error\":\"Forbidden\",\"message\":\"Tenant access denied\"}";
    givenGatewayResponds(aResponse().withStatus(SC_FORBIDDEN).withHeader("Content-Type", APPLICATION_JSON)
      .withBody(denialBody));

    // The denial comes from the gateway, so it is returned only when the header routes the request there.
    postEntity("true")
      .statusCode(is(SC_FORBIDDEN))
      .contentType(is(APPLICATION_JSON))
      .body("error", is("Forbidden"), "message", is("Tenant access denied"));

    wireMockServer.verify(1, postRequestedFor(urlPathEqualTo(GATEWAY_PATH)));
    wireMockServer.verify(0, postRequestedFor(urlPathEqualTo(MODULE_PATH)));
  }

  private void givenGatewayResponds(ResponseDefinitionBuilder response) {
    MappingBuilder mapping = post(urlPathEqualTo(GATEWAY_PATH))
      .willReturn(response.withHeader("Content-Type", APPLICATION_JSON));
    gatewayStub = wireMockServer.stubFor(mapping);
  }

  private ValidatableResponse postEntity(String gatewayHeader) {
    RequestSpecification request = TestUtils.givenJson()
      .header(OkapiHeaders.TENANT, TestConstants.TENANT_NAME)
      .header(TestConstants.SIDECAR_SIGNATURE_HEADER, "test-signature")
      .header(OkapiHeaders.AUTHORIZATION, "Bearer " + authToken)
      .header(OkapiHeaders.TOKEN, USER_TOKEN)
      .body(ENTITY_BODY);

    if (gatewayHeader != null) {
      request.header(EGRESS_USE_GATEWAY, gatewayHeader);
    }

    return request.post(MODULE_PATH).then().log().ifValidationFails(LogDetail.ALL).assertThat();
  }

  public static final class GatewayHeaderTestProfile extends CommonIntegrationTestProfile {

    @Override
    public Map<String, String> getConfigOverrides() {
      var result = new HashMap<>(super.getConfigOverrides());

      result.put("routing.forward-to-gateway.enabled", "true");
      result.put("routing.forward-to-gateway.destination",
        "${SIDECAR_FORWARD_UNKNOWN_REQUESTS_DESTINATION}" + GATEWAY_PREFIX);
      result.put("web-client.keycloak.tls.enabled", "false");
      result.put("web-client.gateway.tls.enabled", "false");
      result.put("web-client.egress.tls.enabled", "false");

      return result;
    }
  }
}
