package org.folio.sidecar.it;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.folio.sidecar.support.TestConstants.USER_TOKEN;
import static org.hamcrest.Matchers.is;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.quarkus.test.junit.TestProfile;
import io.restassured.filter.log.LogDetail;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@IntegrationTest
@TestProfile(GatewayHeaderRoutingIT.GatewayHeaderTestProfile.class)
@EnableWireMock(verbose = true)
class GatewayHeaderRoutingIT {

  private static final String GATEWAY_HEADER = "x-okapi-egress-use-gateway";

  @ConfigProperty(name = "keycloak.url")
  String keycloakUrl;

  @InjectWireMock
  WireMockServer wireMockServer;

  private String authToken;

  @BeforeEach
  void init() {
    authToken = TestJwtGenerator.generateJwtString(
      keycloakUrl, TestConstants.TENANT_NAME);

    // Keep request verification isolated between tests.
    wireMockServer.resetRequests();
  }

  @Test
  void handleEgressRequest_positive_gatewayHeaderTrue() {
    TestUtils.givenJson()
      .header(OkapiHeaders.TENANT, TestConstants.TENANT_NAME)
      .header(TestConstants.SIDECAR_SIGNATURE_HEADER, "test-signature")
      .header(OkapiHeaders.AUTHORIZATION, "Bearer " + authToken)
      .header(OkapiHeaders.TOKEN, USER_TOKEN)
      .header(GATEWAY_HEADER, "true")
      .body("{\"name\":\"entity\",\"description\":\"An entity description\"}")
      .post("/bar/entities")
      .then()
      .log().ifValidationFails(LogDetail.ALL)
      .assertThat()
      .statusCode(is(SC_CREATED))
      .contentType(is(APPLICATION_JSON))
      .body(
        "id", is("d747fc05-736e-494f-9b25-205c90d9d79a"),
        "name", is("entity"),
        "description", is("An entity description")
      );

    // Verify that the request was forwarded without the routing header.
    wireMockServer.verify(
      1,
      postRequestedFor(urlPathEqualTo("/bar/entities"))
        .withoutHeader(GATEWAY_HEADER)
    );
  }

  @Test
  void handleEgressRequest_positive_gatewayHeaderFalse() {
    TestUtils.givenJson()
      .header(OkapiHeaders.TENANT, TestConstants.TENANT_NAME)
      .header(TestConstants.SIDECAR_SIGNATURE_HEADER, "test-signature")
      .header(OkapiHeaders.AUTHORIZATION, "Bearer " + authToken)
      .header(OkapiHeaders.TOKEN, USER_TOKEN)
      .header(GATEWAY_HEADER, "false")
      .body("{\"name\":\"entity\",\"description\":\"An entity description\"}")
      .post("/bar/entities")
      .then()
      .log().ifValidationFails(LogDetail.ALL)
      .assertThat()
      .statusCode(is(SC_CREATED))
      .contentType(is(APPLICATION_JSON))
      .body(
        "id", is("d747fc05-736e-494f-9b25-205c90d9d79a"),
        "name", is("entity"),
        "description", is("An entity description")
      );

    // A non-true value must preserve normal egress routing.
    // The header must not be stripped on the normal egress path.
    wireMockServer.verify(
      1,
      postRequestedFor(urlPathEqualTo("/bar/entities"))
        .withHeader(GATEWAY_HEADER, equalTo("false"))
    );
  }

  @Test
  void handleEgressRequest_positive_gatewayHeaderAbsent() {
    TestUtils.givenJson()
      .header(OkapiHeaders.TENANT, TestConstants.TENANT_NAME)
      .header(TestConstants.SIDECAR_SIGNATURE_HEADER, "test-signature")
      .header(OkapiHeaders.AUTHORIZATION, "Bearer " + authToken)
      .header(OkapiHeaders.TOKEN, USER_TOKEN)
      .body("{\"name\":\"entity\",\"description\":\"An entity description\"}")
      .post("/bar/entities")
      .then()
      .log().ifValidationFails(LogDetail.ALL)
      .assertThat()
      .statusCode(is(SC_CREATED))
      .contentType(is(APPLICATION_JSON))
      .body(
        "id", is("d747fc05-736e-494f-9b25-205c90d9d79a"),
        "name", is("entity"),
        "description", is("An entity description")
      );

    // The request follows the normal egress route.
    wireMockServer.verify(
      1,
      postRequestedFor(urlPathEqualTo("/bar/entities"))
        .withoutHeader(GATEWAY_HEADER)
    );
  }

  @Test
  void handleEgressRequest_negative_gatewayAuthorizationDenied() {
    var denialBody = "{\"error\":\"Forbidden\",\"message\":\"Tenant access denied\"}";

    var denialStub = wireMockServer.stubFor(
      com.github.tomakehurst.wiremock.client.WireMock.post(
          urlPathEqualTo("/bar/entities"))
        .willReturn(
          com.github.tomakehurst.wiremock.client.WireMock.aResponse()
            .withStatus(403)
            .withHeader("Content-Type", APPLICATION_JSON)
            .withBody(denialBody)
        )
    );

    try {
      TestUtils.givenJson()
        .header(OkapiHeaders.TENANT, TestConstants.TENANT_NAME)
        .header(OkapiHeaders.AUTHORIZATION, "Bearer " + authToken)
        .header(OkapiHeaders.TOKEN, USER_TOKEN)
        .header(GATEWAY_HEADER, "true")
        .body("{\"name\":\"entity\",\"description\":\"An entity description\"}")
        .post("/bar/entities")
        .then()
        .log().ifValidationFails(LogDetail.ALL)
        .assertThat()
        .statusCode(403)
        .contentType(is(APPLICATION_JSON))
        .body("error", is("Forbidden"))
        .body("message", is("Tenant access denied"));
    } finally {
      wireMockServer.removeStub(denialStub);
    }
  }

  public static final class GatewayHeaderTestProfile
    extends CommonIntegrationTestProfile {

    @Override
    public Map<String, String> getConfigOverrides() {
      var result = new HashMap<>(super.getConfigOverrides());

      result.put("routing.forward-to-gateway.enabled", "true");
      result.put("web-client.keycloak.tls.enabled", "false");
      result.put("web-client.gateway.tls.enabled", "false");
      result.put("web-client.egress.tls.enabled", "false");

      return result;
    }
  }
}
