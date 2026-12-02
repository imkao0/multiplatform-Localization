# Security

## Untrusted input

Translation files and XLIFF returns come from vendors. Both parsers use the single
hardened factory (`SecureXml`): DOCTYPE disallowed, external DTD/schema access empty,
entity expansion off. **Never** construct a `DocumentBuilderFactory` inline.

## Reporting

Open a private advisory. Do not file public issues for vulnerabilities.

## Secrets

Signing keys and bot tokens live in CI secrets only. `PublishConventionPlugin` must never
require credentials for `publishToMavenLocal`.

## Deferred: OTA (ADR-009)

When `LocRemote` lands, these are non-negotiable: Ed25519 signature verification, ETag
caching, min-app-version pinning, kill switch, atomic apply, and
**bundled-catalog-wins on any corruption**. Core keeps zero network dependency.

## Privacy

`MissingKeyListener` receives key id and locale only — never argument values, which may
contain user content. Do not add arg values to telemetry.
