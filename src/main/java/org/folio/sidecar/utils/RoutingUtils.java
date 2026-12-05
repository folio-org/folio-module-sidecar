package org.folio.sidecar.utils;

import static java.lang.String.format;
import static java.util.Optional.ofNullable;
import static org.apache.commons.lang3.StringUtils.endsWithIgnoreCase;
import static org.apache.commons.lang3.StringUtils.truncate;
import static org.folio.sidecar.integration.okapi.OkapiHeaders.REQUEST_ID;
import static org.folio.sidecar.integration.okapi.OkapiHeaders.SYSTEM_TOKEN;
import static org.folio.sidecar.integration.okapi.OkapiHeaders.TENANT;
import static org.folio.sidecar.integration.okapi.OkapiHeaders.USER_ID;
import static org.folio.sidecar.utils.CollectionUtils.isEmpty;
import static org.folio.sidecar.utils.CollectionUtils.isNotEmpty;
import static org.folio.sidecar.utils.TokenUtils.tokenHash;

import io.vertx.ext.web.RoutingContext;
import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Supplier;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.folio.sidecar.integration.okapi.OkapiHeaders;
import org.folio.sidecar.model.ScRoutingEntry;

@Log4j2
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RoutingUtils {

  public static final String TENANT_INTERFACE = "_tenant";
  public static final String SYS_INTERFACE_TYPE = "system";
  public static final String MULTIPLE_INTERFACE_TYPE = "multiple";
  public static final String TIMER_INTERFACE_ID = "_timer";

  /**
   * Key of the {@link ScRoutingEntry routing entry} in the context.
   */
  public static final String SC_ROUTING_ENTRY_KEY = "scRoutingEntry";
  public static final String SELF_REQUEST_KEY = "selfRequest";
  public static final String EGRESS_REQUEST_KEY = "egressRequest";
  public static final String ORIGIN_TENANT = "originTenant";
  public static final String PARSED_TOKEN = "parsedToken";

  /**
   * Wildcard permission convention: a valid token is required but no named permission is.
   */
  public static final String WILDCARD_PERMISSION = "*";

  /**
   * Key of the request processing stage in the context, used to report where a failed request was.
   */
  public static final String REQUEST_STAGE_KEY = "requestStage";
  public static final String FORWARDING_STAGE = "RequestForwarding";

  /**
   * Header indicating that an egress request should be routed through the gateway.
   */
  public static final String EGRESS_USE_GATEWAY_HEADER = "x-okapi-egress-use-gateway";

  /**
   * Key of the request start time in the context, written by {@code ScRequestHandler} and reported by the transaction
   * log as {@code rt}.
   */
  private static final String REQUEST_TIME_KEY = "rt";
  private static final int URI_MAX_LENGTH = 512;

  /**
   * Generates request id for ingress request.
   *
   * @param rc - routing context as {@link RoutingContext} object
   * @return generated X-Okapi-Request-Id header.
   */
  public static String getRequestId(RoutingContext rc) {
    var request = rc.request();
    var path = request.path();
    path = path.replaceFirst("^(/_)?(/[^/?]+).*$", "$2");
    var random = ThreadLocalRandom.current(); //NOSONAR - random is used for requestId generation
    var newId = format("%06d%s", random.nextInt(1000000), path);
    var currentId = request.getHeader(REQUEST_ID);

    var requestId = StringUtils.isEmpty(currentId) ? newId : currentId + ";" + newId;
    log.debug("Generated requestId: {} [method: {}, path: {}]", requestId, request.method(), request.path());
    return requestId;
  }

  /**
   * Puts {@link ScRoutingEntry routing entry} to the context.
   *
   * @param rc routing context
   * @param scRoutingEntry routing entry
   */
  public static void putScRoutingEntry(RoutingContext rc, ScRoutingEntry scRoutingEntry) {
    rc.put(SC_ROUTING_ENTRY_KEY, scRoutingEntry);
  }

  /**
   * Gets {@link ScRoutingEntry routing entry} from the context.
   *
   * @param rc routing context
   * @return routing entry
   */
  public static ScRoutingEntry getScRoutingEntry(RoutingContext rc) {
    return rc.get(SC_ROUTING_ENTRY_KEY);
  }

  /**
   * Puts the request processing stage to the context.
   *
   * @param rc routing context
   * @param stage stage the request is entering
   */
  public static void putRequestStage(RoutingContext rc, String stage) {
    rc.put(REQUEST_STAGE_KEY, stage);
  }

  /**
   * Gets the request processing stage from the context.
   *
   * @param rc routing context
   * @return stage the request last entered, or {@code null} if none was recorded
   */
  public static String getRequestStage(RoutingContext rc) {
    return rc.get(REQUEST_STAGE_KEY);
  }

  /**
   * Calculates how long the request has been processed by the sidecar.
   *
   * @param rc routing context
   * @return elapsed time in milliseconds, or {@code null} if the start time was not recorded
   */
  public static Long getRequestElapsedTime(RoutingContext rc) {
    Long startTime = rc.get(REQUEST_TIME_KEY);
    return startTime != null ? System.currentTimeMillis() - startTime : null;
  }

  /**
   * Builds path with {@code "/$moduleName"} prefix if it is not present.
   *
   * @param context - routing context for path extraction
   * @param modulePrefixEnabled - configuration that defines if module prefix is enabled or not
   * @param moduleName - module name from configuration
   * @return updated path as {@link String} value with module name prefix
   */
  public static String buildPathWithPrefix(RoutingContext context, boolean modulePrefixEnabled, String moduleName) {
    var path = context.request().path();
    if (modulePrefixEnabled) {
      var modulePathPrefix = '/' + moduleName;
      return !path.startsWith(modulePathPrefix) ? modulePathPrefix + path : path;
    }

    return path;
  }

  /**
   * Retrieves tenant name from {@link OkapiHeaders#TENANT} header.
   *
   * @param rc routing context
   * @return tenant name
   */
  public static String getTenant(RoutingContext rc) {
    return rc.request().getHeader(TENANT);
  }

  public static Optional<JsonWebToken> getParsedToken(RoutingContext rc) {
    return ofNullable(rc.get(PARSED_TOKEN));
  }

  public static void putParsedToken(RoutingContext rc, JsonWebToken token) {
    rc.put(PARSED_TOKEN, token);
  }

  public static RoutingContext putParsedSystemToken(RoutingContext routingContext, JsonWebToken systemToken) {
    routingContext.put(SYSTEM_TOKEN, systemToken);
    return routingContext;
  }

  public static Optional<JsonWebToken> getParsedSystemToken(RoutingContext rc) {
    return ofNullable(rc.get(SYSTEM_TOKEN));
  }

  public static String getHeader(RoutingContext rc, String header) {
    return rc.request().headers().get(header);
  }

  public static void setHeader(RoutingContext rc, String header, String value) {
    rc.request().headers().set(header, value);
  }

  public static void removeHeader(RoutingContext rc, String header) {
    rc.request().headers().remove(header);
  }

  public static boolean isSystemRequest(RoutingContext rc) {
    var scRoutingEntry = getScRoutingEntry(rc);
    return SYS_INTERFACE_TYPE.equals(scRoutingEntry.getInterfaceType());
  }

  public static boolean isTimerRequest(RoutingContext rc) {
    var scRoutingEntry = getScRoutingEntry(rc);
    return TIMER_INTERFACE_ID.equals(scRoutingEntry.getInterfaceId());
  }

  public static boolean isSelfRequest(RoutingContext rc) {
    return Boolean.TRUE.equals(rc.get(SELF_REQUEST_KEY));
  }

  /**
   * Returns {@code true} if the request has been marked as an egress (module-to-module) request.
   *
   * @param rc routing context
   * @return {@code true} if this is an egress request, {@code false} otherwise
   */
  public static boolean isEgressRequest(RoutingContext rc) {
    return Boolean.TRUE.equals(rc.get(EGRESS_REQUEST_KEY));
  }

  /**
   * Marks the request as an egress (module-to-module) request in the routing context.
   *
   * @param rc routing context
   */
  public static void markAsEgressRequest(RoutingContext rc) {
    rc.put(EGRESS_REQUEST_KEY, true);
  }

  /**
   * Truly public endpoint: no token required (e.g. forgotten-password). {@code permissionsRequired} is null/empty.
   */
  public static boolean isTrulyPublic(RoutingContext rc) {
    var endpoint = getScRoutingEntry(rc).getRoutingEntry();
    return isEmpty(endpoint.getPermissionsRequired());
  }

  /**
   * Wildcard-authenticated endpoint: a valid token is required but no named permission. The convention is the exact
   * singleton {@code ["*"]}; a mixed list such as {@code ["*", "perm"]} is NOT wildcard.
   */
  public static boolean isWildcardPermissionRequired(RoutingContext rc) {
    var permissionsRequired = getScRoutingEntry(rc).getRoutingEntry().getPermissionsRequired();
    return permissionsRequired != null && permissionsRequired.size() == 1
      && WILDCARD_PERMISSION.equals(permissionsRequired.get(0));
  }

  /**
   * No specific named permission to evaluate: either truly public or wildcard-authenticated.
   */
  public static boolean requiresNoNamedPermission(RoutingContext rc) {
    return isTrulyPublic(rc) || isWildcardPermissionRequired(rc);
  }

  public static boolean isTenantInstallRequest(RoutingContext rc) {
    var scRoutingEntry = getScRoutingEntry(rc);
    return TENANT_INTERFACE.equals(scRoutingEntry.getInterfaceId());
  }

  public static boolean hasSystemAccessToken(RoutingContext rc) {
    var systemToken = rc.request().headers().get(SYSTEM_TOKEN);
    return systemToken != null;
  }

  public static boolean hasUserIdHeader(RoutingContext rc) {
    return rc.request().headers().contains(USER_ID);
  }

  public static boolean hasHeader(RoutingContext rc, String header) {
    return rc.request().headers().contains(header);
  }

  public static boolean hasHeaderWithValue(RoutingContext rc, String header, boolean ensureNonNullValue) {
    if (!hasHeader(rc, header)) {
      return false;
    }
    var headerValue = rc.request().getHeader(header);
    return !StringUtils.isBlank(headerValue) && (!ensureNonNullValue || !headerValue.trim().equalsIgnoreCase("null"));
  }

  public static boolean hasHeaderWithExactValue(
    RoutingContext rc, String header, String expectedValue) {
    return expectedValue.equalsIgnoreCase(rc.request().getHeader(header));
  }

  public static void setUserIdHeader(RoutingContext rc, String userId) {
    rc.request().headers().set(USER_ID, userId);
  }

  public static Optional<String> getUserIdHeader(RoutingContext rc) {
    return ofNullable(rc.request().headers().get(USER_ID));
  }

  public static boolean hasPermissionsDesired(RoutingContext rc) {
    return isNotEmpty(getPermissionsDesired(rc));
  }

  public static List<String> getPermissionsDesired(RoutingContext rc) {
    var scRoutingEntry = getScRoutingEntry(rc);
    var endpoint = scRoutingEntry.getRoutingEntry();
    return endpoint.getPermissionsDesired();
  }

  public static void putOriginTenant(RoutingContext rc, JsonWebToken token) {
    rc.put(ORIGIN_TENANT, JwtUtils.getOriginTenant(token));
  }

  public static String getOriginTenant(RoutingContext rc) {
    return rc.get(ORIGIN_TENANT);
  }

  public static Supplier<String> dumpContextData(RoutingContext rc) {
    return () -> dumpStream(rc.data().entrySet().stream());
  }

  public static Supplier<String> dumpHeaders(RoutingContext rc) {
    return () -> dumpStream(rc.request().headers().entries().stream());
  }

  public static Supplier<String> dumpUri(RoutingContext rc) {
    return () -> truncate(rc.request().uri(), URI_MAX_LENGTH);
  }

  private static <K, V> String dumpStream(Stream<Entry<K, V>> stream) {
    return stream
      .map(entryToString())
      .reduce((a, b) -> a + "\n" + b)
      .orElse("");
  }

  private static <K, V> Function<Entry<K, V>, String> entryToString() {
    return entry -> {
      var key = entry.getKey();
      var value = entry.getValue();

      if (key instanceof String && endsWithIgnoreCase(key.toString(), "token")) {
        var tokenHashed = tokenHash(value.toString());
        return format("%s = %s", key, tokenHashed);
      }

      return format("%s = %s", key, value);
    };
  }
}
