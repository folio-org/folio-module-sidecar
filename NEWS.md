## Version `v3.0.24` (03.12.2026)
### Changes:
* Bump quarkus platform version to 3.40.1.2 ([MODSIDECAR-246](https://folio-org.atlassian.net/browse/MODSIDECAR-246))

## Version `v3.0.23` (23.11.2026)
### Changes:
* Bump quarkus platform version to 3.40.1.1 ([MODSIDECAR-240](https://folio-org.atlassian.net/browse/MODSIDECAR-240))

## Version `v3.0.22` (29.10.2026)
### Changes:
* Self-heal after failed startup entitlement load instead of requiring a sidecar restart ([MODSIDECAR-218](https://folio-org.atlassian.net/browse/MODSIDECAR-218))

## Version `v3.0.21` (25.09.2026)
### Changes:
* Preserve 401 Unauthorized for expired/invalid tokens during Keycloak UMA authorization after Keycloak 26.6 upgrade (MODSIDECAR-225)

## Version `v3.0.20` (18.08.2026)
### Changes:
* Migrate CI from Jenkins to GitHub Actions Maven central workflow (MODSIDECAR-179)
* Enable other artifacts in Docker workflow configuration (MODSIDECAR-204)
* Default Quarkus worker thread pool size to 8 via `QUARKUS_THREAD_POOL_MAX_THREADS` to prevent thread exhaustion under heavy concurrent load ([MODSIDECAR-208](https://folio-org.atlassian.net/browse/MODSIDECAR-208))

## Version `v3.0.19` (24.04.2026)
### Changes:
* Implement API for returning entitlement information (MODSIDECAR-187)

## Version `v3.0.18` (06.01.2026)
### Changes:
* 404 during timer call (MODSIDECAR-173)

## Version `v3.0.17` (26.12.2025)
### Changes:
* Fix intermittent 401 Unauthorized errors under load (MODSIDECAR-171)

## Version `v3.0.16` (02.12.2025)
### Changes:
* Consume "System User required" attribute from module bootstrap and request system user token only if the attribute value is true (MODSIDECAR-87)

## Version `v3.0.15` (12.11.2025)
### Changes:
* Bump quarkus version (MODSIDECAR-154)

## Version `v3.0.14` (11.11.2025)
### Changes:
* Fixing Quarkus micro-image build failures (MODSIDECAR-160)

## Version `v3.0.13` (15.10.2025)
### Changes:
* Add support for custom Keycloak base URL for JWKS endpoint, `KC_JWKS_BASE_URL` environment variable (MODSIDECAR-148)
* bump up applications-poc-tools dependencies to 3.0.8

## Version `v3.0.12` (13.10.2025)
### Changes:
* Support FSSP type of Secure Store (APPPOCTOOL-59)
* Add key store configuration properties for secure store (APPPOCTOOL-62)

## Version `v3.0.11` (13.10.2025)
### Changes:
* Register classes for reflection (MODSIDECAR-128)

## Version `v3.0.10` (25.09.2025)
### Changes:
* Bump quarkus-bom from 3.19.2 to 3.20.3 fixing zip bomb ([MODSIDECAR-147](https://folio-org.atlassian.net/browse/MODSIDECAR-147))

## Version `v3.0.9` (17.09.2025)
### Changes:
* Use SECRET_STORE_ENV, not ENV, for secure store key ([MODSIDECAR-140]https://folio-org.atlassian.net/browse/MODSIDECAR-140))
* Fix secure store env variable processing in native sidecar (MODSIDECAR-145)

## Version `v3.0.8` (22.08.2025)
### Changes:
* Native sidecar ECS: Cannot switch affiliation (MODSIDECAR-139)

## Version `v3.0.7` (12.08.2025)
### Changes:
* Server unreachable | Application not enabled (MODSIDECAR-141)
* Add limit query parameter to tenant entitlement request (MODSIDECAR-135)

## Version `v3.0.6` (27.06.2025)
### Changes:
* Remove HTTP priority header to work around DoS CVE-2025-31650 ([MODSIDECAR-130](https://folio-org.atlassian.net/browse/MODSIDECAR-130))

## Version `v3.0.5` (27.06.2025)
### Changes:
* Refresh entitlement info upon failed entitlement check (MODSIDECAR-126)
* Bump application-poc-tools to 3.0.1 version

## Version `v3.0.4` (29.04.2025)
### Changes:
* The AWS Load Balancer closes connections from Sidecars immediately after sending the HTTP response (MODSIDECAR-120)

## Version `v3.0.3` (24.04.2025)
### Changes:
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
