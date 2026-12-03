## Version `v4.0.10` (04.12.2026)
### Changes:
* Bump quarkus platform version to 3.40.1.2 [MODSIDECAR-245](https://folio-org.atlassian.net/browse/MODSIDECAR-245)
* Bump quarkus from 3.40.1.2 to 3.40.2 fix vulns ([MODSIDECAR-247](https://folio-org.atlassian.net/browse/MODSIDECAR-247))

## Version `v4.0.9` (20.11.2026)
### Changes:
* Bump quarkus platform version to 3.40.1.1 [MODSIDECAR-239](https://folio-org.atlassian.net/browse/MODSIDECAR-239)

## Version `v4.0.8` (30.10.2026)
### Changes:
* Key authorization cache by token principal (issuing realm and `azp`) instead of token expiration, and raise the default `TOKEN_CACHE_MAX_CAPACITY` to `500` to stop cache thrashing in clusters with many tenants ([MODSIDECAR-185](https://folio-org.atlassian.net/browse/MODSIDECAR-185)) / MODSIDECAR-232

## Version `v4.0.7` (28.10.2026)
### Changes:
* Self-heal after failed startup entitlement load instead of requiring a sidecar restart ([MODSIDECAR-218](https://folio-org.atlassian.net/browse/MODSIDECAR-218)) / MODSIDECAR-233

## Version `v4.0.6` (15.10.2026)
### Changes:
* Add DeployConfig.json to folio-module-sidecar (ADR-0013 Configuration Management) ([MODSIDECAR-216](https://folio-org.atlassian.net/browse/MODSIDECAR-216))

## Version `v4.0.5` (24.09.2026)
### Changes:
* Preserve 401 Unauthorized for expired/invalid tokens during Keycloak UMA authorization after Keycloak 26.6 upgrade ([MODSIDECAR-225](https://folio-org.atlassian.net/browse/MODSIDECAR-225))
* Resolve possible issues with singular ENVs pointing to other module urls in sidecars ([MODSIDECAR-211](https://folio-org.atlassian.net/browse/MODSIDECAR-211))

## Version `v4.0.4` (11.09.2026)
### Changes:
* Tenant-scoped egress routing for application-scoped sidecars bootstrap, behind `SIDECAR_TENANT_SCOPED_ROUTING_ENABLED` (POC) ([EUREKA-899](https://folio-org.atlassian.net/browse/EUREKA-899))
  - New: `SIDECAR_TENANT_SCOPED_ROUTING_ENABLED` (`false`); behavior is unchanged when off
  - `SIDECAR_FORWARD_UNKNOWN_REQUESTS` now defaults to the tenant-scoped flag value; set it explicitly to override
  - Requires `mgr-applications` with `POST /modules/{moduleId}/bootstrap`; enable only where it is deployed

## Version `v4.0.3` (14.07.2026)
### Changes:
* Default Quarkus worker thread pool size to 8 via `QUARKUS_THREAD_POOL_MAX_THREADS` to prevent thread exhaustion under heavy concurrent load ([MODSIDECAR-208](https://folio-org.atlassian.net/browse/MODSIDECAR-208))

## Version `v4.0.2` (14.07.2026)
### Changes:
* Enable other artifacts in Docker workflow configuration (MODSIDECAR-204)

## Version `v4.0.1` (05.06.2026)
### Changes:
* Adjust Keycloak error handling ([MODSIDECAR-192](https://folio-org.atlassian.net/browse/MODSIDECAR-192))

## Version `v4.0.0` (16.04.2026)
### Changes:
* Fixed port isn't in range issue (MODSIDECAR-108)
* Restrict the Vertex WebClient to use only TLSv1.2 to enable TLS session resumption, as the BouncyCastle library currently does not support this feature for TLSv1.3. (MODSIDECAR-105)
* Support flexible request schema (MODSIDECAR-108)
* Fixed problems routing requests to interfaces of type multiple (MODSIDECAR-117)
* Improve request tracing by adding response time header and Apache-like logging (BF-1070)
* Register classes for reflection (MODSIDECAR-128)
* Support FSSP type of Secure Store (APPPOCTOOL-59)
* Refresh entitlement info upon failed entitlement check (MODSIDECAR-126)
* GET Requests With Bodies Are Not Forwarded Properly (MODSIDECAR-125)
* Consume "System User required" attribute from module bootstrap and request system user token only if the attribute value is true (MODSIDECAR-87)
* Native sidecar build issue (MODSIDECAR-137)
* Remove HTTP priority header to work around DoS CVE-2025-31650 ([MODSIDECAR-130](https://folio-org.atlassian.net/browse/MODSIDECAR-130))
* Add limit query parameter to tenant entitlement request (MODSIDECAR-135)
* Server unreachable | Application not enabled ([MODSIDECAR-141](https://folio-org.atlassian.net/browse/MODSIDECAR-141))
* Use SECURE\_STORE\_ENV, not ENV, for secure store key ([MODSIDECAR-140]https://folio-org.atlassian.net/browse/MODSIDECAR-140))
* Fix secure store env variable processing in native sidecar (MODSIDECAR-145)
* Add key store configuration properties for secure store (APPPOCTOOL-62)
* Add support for custom Keycloak base URL for JWKS endpoint, `KC_JWKS_BASE_URL` environment variable (MODSIDECAR-148)
* Review and clean up logs in folio-module-sidecar (MODSIDECAR-164)
* Some transaction log fields are (always?) empty (MODSIDECAR-165)
* Add error logs for request forwarding (EUREKASUP-113)
* Fix intermittent 401 Unauthorized errors under load by correcting token cache key generation and TTL calculations to properly handle Refresh Token Rotation (RTR) (MODSIDECAR-171)
* 404 during timer call (MODSIDECAR-173)
* Fix event loop blocking during JWT token parsing by offloading to worker threads (MODSIDECAR-168)
* Sidecar:The request has already been read, but the HTTP client still needs to be closed (MODSIDECAR-169)
* Migrate CI from Jenkins to GitHub Actions Maven central workflow (MODSIDECAR-179)
* Implement API for returning entitlement information (MODSIDECAR-180)
