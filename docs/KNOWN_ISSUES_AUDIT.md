# Router-Edited / NetShield — Consolidated Known-Issues Register

> **Repository:** `AEMPRO/Router-Edited` (experimental repository; do not modify the original `AEMPRO/Router`)  
> **Application:** NetShield for Android  
> **Audit snapshot referenced in the discussion:** commit `c2a70dc6f99ed879254f7152523824f16a32e11d`  
> **Environment mentioned:** OPPO A96 / Android 13; ZTE ZXHN H188A V6.0, firmware `V6.0.10P3N3_TE`  
> **Compiled:** 2026-12-30

## Purpose and interpretation

This document consolidates the defects and risks that ChatGPT identified or that the user relayed from other AI reviews (Muse, Gemini, Claude, and other model reviews) during the audit discussions.

- Repeated reports of the same underlying defect are consolidated into one entry; the source column records known overlap.
- A finding reported by another model is **not** represented as independently reproduced or confirmed by ChatGPT.
- The available conversation history contains only a summary—not the complete original Gemini and Claude reports. Their detailed, model-specific findings therefore cannot safely be reconstructed. The entries below include every issue that is explicitly recoverable from the available audit notes; this is not a claim that no other findings appeared in the missing original reports.
- Severity labels are provisional triage, not a substitute for validating exploitability, reachability, and affected code on the current branch.
- No issue in this register should be considered fixed merely because it is documented here. Re-test against the current `main` branch before closing an item.

## Consolidated issue register

| ID | Provisional severity | Area | Finding | Report/source |
|---|---|---|---|---|
| RS-001 | Critical | Network security / SSDP | **SSRF through SSDP `LOCATION`**: an SSDP-discovered `LOCATION` value may be used to make a server-side/device-side request without sufficiently restricting the destination. Validate scheme, host, resolved IPs, redirects and ports; reject loopback, link-local, private and otherwise disallowed destinations as appropriate, and defend against DNS rebinding. | Muse; also included in the cross-review/common findings summary |
| RS-002 | High | Input validation / NextDNS | **NextDNS `profileId` is not adequately validated/encoded** before being incorporated into a request/path. Enforce the provider's exact identifier format and encode path components; do not rely on string concatenation. | Muse |
| RS-003 | High | Network validation | **Weak IPv4/private-LAN host validation (`isPrivateLanHost`)**: validation does not reliably cover IPv4 edge cases and port handling. Parse addresses structurally, validate allowed ranges and ports explicitly, and avoid permissive string checks. | Muse |
| RS-004 | High | Database migration | **SQLite primary-key collision during LAN migration**: migrating a legacy `LAN:<ip>` record can collide with an existing primary key and crash/fail the migration. Make migration idempotent, define deterministic conflict handling, and test databases containing both legacy and target rows. | Muse |
| RS-005 | High | Network safety / blocking | **Risk of blocking the router or the device running the app itself**: self/router addresses may not be excluded from block actions. Add explicit protected-address/device checks and require safe handling before applying a rule that could cut off management connectivity. | Muse |
| RS-006 | High | Credential storage / recovery | **Keystore recovery failure**: encrypted credentials/settings may become unrecoverable after a Keystore key invalidation or loss. Handle invalidated keys and recovery states explicitly; avoid silently treating undecryptable data as valid or permanently losing configuration. | Muse |
| RS-007 | High | Endpoint discovery / parsing | **Only the first endpoint is retained (truncation)**: endpoint discovery/parsing appears to discard additional endpoints. Preserve the complete collection and test multiple endpoints, ordering, empty results and malformed entries. | Muse |
| RS-008 | Medium | API/result handling | **Empty list reported as success**: an empty result can be treated as a successful operation even when no target was processed. Distinguish “success with zero items”, “not found”, and actual failure; show an accurate outcome to the user. | Muse |
| RS-009 | High | Internationalization / persistence | **Arabic names are lost**: Arabic names/labels are not reliably preserved through a relevant save/load or transformation path. Check Unicode handling, serialization, normalization, database columns and UI rendering end-to-end. | Muse |
| RS-010 | Medium | AdGuard integration | **AdGuard case-sensitivity bug**: comparison/handling of AdGuard-related values is case-sensitive where it should follow the provider's canonicalization rules. Normalize safely at the boundary and test mixed-case inputs. | Muse |
| RS-011 | Medium | Analytics | **Domain analytics are discarded**: domain-level analytics/data are dropped rather than retained or surfaced. Trace parsing, mapping, persistence and UI consumption so valid domain records are not silently lost. | Muse |
| RS-012 | Medium | Quotas / scheduling | **Quota rollover is missing**: quota accounting does not correctly roll over/reset for the next quota period. Define the period/time-zone boundary and persist rollover state; test month/day boundaries and restart behavior. | Muse |
| RS-013 | Medium | Settings UI / state | **Settings draft changes are lost**: unsaved or in-progress Settings edits can be discarded unexpectedly. Separate draft from persisted state, handle navigation/recreation, and make save/cancel behavior explicit. | Muse |
| RS-014 | Medium | UI / Breeze | **Breeze displays a misleading 65% progress ring**: the ring can show a fixed or inaccurate progress value instead of actual progress. Connect it to a real measured value or remove/label it as illustrative. | Muse |
| RS-015 | Medium | Browsing / operation feedback | **Browsing can report silent success**: a browsing-related operation may appear successful without a meaningful result or visible error. Surface the actual outcome and distinguish success, partial success, timeout and failure. | Muse |
| RS-016 | High | DNS policy scope | **App-blocking rules are profile-wide, not per-device**: `NetworkRepository.toggleAppBlock(mac, app, blocked)` applies NextDNS/AdGuard profile-level rules, so the `mac` argument does not make the resulting DNS policy device-specific. Do not present this as per-device enforcement. Implement client-specific policy only where the DNS provider/router supports it, or clearly disclose the limitation. | ChatGPT independent audit; architecture review |
| RS-017 | High | App attribution / analytics | **Domain statistics provide only approximate app attribution**: domain-level DNS statistics cannot reliably prove which Android app generated a request. Avoid presenting inferred app identity as authoritative; label it approximate or obtain attribution from an on-device packet/VPN layer. | ChatGPT independent audit |
| RS-018 | High | Android VPN architecture | **No actual Android `VpnService` packet-processing implementation is registered**: the reviewed `AndroidManifest.xml` lacked the VPN service declaration and `BIND_VPN_SERVICE` permission/service registration. Genuine on-device per-app traffic filtering requires a correctly declared and consented `VpnService` plus packet handling; a UI toggle or DNS-provider profile change is not equivalent. | ChatGPT independent audit |
| RS-019 | High | Router enforcement | **ZTE MAC filtering blocks whole devices, not individual apps**: the reviewed router control is device-level MAC filtering. It cannot implement per-app blocking for other devices by itself. Per-app control on other devices requires router capabilities such as suitable firewall/DPI support or an agent on those devices. | ChatGPT independent audit |
| RS-020 | High | Network protocol coverage | **A real VPN filtering engine must correctly handle IPv4/IPv6 and DNS/UDP/TCP traffic**: adding a `VpnService` declaration alone is insufficient. The packet engine, routing, DNS interception/forwarding, connection handling and failure behavior must be implemented and tested. Android generally permits only one active VPN per user/profile, which is also a product constraint. | ChatGPT architecture assessment |
| RS-021 | High | HTTP request handling | **HTTP response/request size handling issue** was included in the cross-review common-findings summary. The exact endpoint, limit and failure mode are not preserved in the available notes. Inspect all network response reads and enforce bounded streaming/size limits with clear errors. | Cross-review summary; exact original report unavailable |
| RS-022 | High | IP/CIDR validation | **CIDR validation issue** was included in the cross-review common-findings summary. The exact malformed-input case and affected function are not preserved. Use a real IP/CIDR parser, validate prefix lengths and address families, and test boundary cases. | Cross-review summary; exact original report unavailable |
| RS-023 | Medium | DNS matching | **DNS `contains` matching issue** was included in the cross-review common-findings summary. The exact code path is not preserved. Avoid substring-based domain matching; compare normalized DNS names using label boundaries so a rule for one domain does not accidentally match an unrelated domain containing the same text. | Cross-review summary; exact original report unavailable |
| RS-024 | Medium | Analytics | **Analytics correctness issue** was included in the cross-review common-findings summary, in addition to the specific discarded-domain-analytics finding above. The exact separate symptom is not preserved; verify aggregation, attribution, time windows and persisted totals before treating this as a distinct defect. | Cross-review summary; exact original report unavailable |
| RS-025 | Medium | Scheduling / midnight boundary | **Schedule behavior at midnight** was included in the cross-review common-findings summary. The exact reproduction and affected schedule type are not preserved. Test intervals crossing midnight, day changes, time zones, daylight-saving changes where applicable, app restarts and alarms/work scheduling. | Cross-review summary; exact original report unavailable |

## Architectural limitations identified during the review

These are capability gaps or design constraints, not necessarily isolated crashes:

1. **DNS provider rules are profile-wide** in the reviewed implementation; they do not automatically become per-device policies.
2. **DNS domain statistics are not reliable app identity.** A domain may be contacted by multiple apps or background services.
3. **Router MAC filtering is whole-device control.** It does not provide per-app filtering for other devices.
4. **On-device per-app filtering requires a genuine Android VPN-based traffic path** (or another valid platform-supported enforcement mechanism), with user consent and correct handling of IPv4/IPv6 and relevant transport protocols.
5. **Only one Android VPN can generally be active for a user/profile at a time**, which can conflict with other VPN applications.
6. Router-side enforcement depends on the exact router model, firmware, exposed API and permissions. Do not claim a feature is supported merely because a UI control exists.

## Source coverage and confidence

| Source | What is recoverable from the discussion | Coverage caveat |
|---|---|---|
| ChatGPT | Initial code/architecture review of `NetworkRepository.kt`, `DnsFilterClient.kt`, `ZteRouterClient.kt`, `DomainModels.kt`, `NetShieldViewModel.kt`, and `AndroidManifest.xml`; findings RS-016–RS-020. | These were review findings from the cited audit context; revalidate against current `main`. |
| Muse | Security, migration, storage, parsing, UI, analytics and state findings RS-001–RS-015. | The conversation summary also described Muse as having a 15-point report; overlapping items are consolidated here rather than duplicated. |
| Gemini | Gemini review was discussed and included in the consolidated cross-model audit. | Its original detailed findings are not present in the recoverable conversation context. Only common themes RS-001/RS-021–RS-025 can be attributed at summary level; do not infer additional Gemini-only bugs. |
| Claude | Claude review was discussed and included in the consolidated cross-model audit. | Its original detailed findings are not present in the recoverable conversation context. Only common themes RS-001/RS-021–RS-025 can be attributed at summary level; do not infer additional Claude-only bugs. |
| Cross-review summary | Duplicate/common themes: SSRF, HTTP-size handling, CIDR validation, DNS `contains` matching, analytics and schedule-midnight behavior. | The summary did not preserve exact file names, line numbers, reproduction steps or per-model attribution for each common item. |

## Recommended validation order

1. **Security and connectivity safety:** RS-001 through RS-006, RS-016, RS-018, RS-019, RS-021 and RS-022.
2. **Data integrity and persistence:** RS-004, RS-006, RS-007, RS-009, RS-011, RS-012 and RS-013.
3. **Policy correctness:** RS-002, RS-003, RS-010, RS-016 through RS-020 and RS-023.
4. **UI, reporting and scheduling:** RS-008, RS-014, RS-015, RS-024 and RS-025.

For each issue, record the current-branch file/function, reproducible steps, expected vs actual behavior, a regression test, fix commit and verification result before changing its status to fixed.

## Status

**Initial status for every RS item: UNVERIFIED / OPEN.**  
This file is an issue register, not a claim that the current repository has been freshly re-audited or that any listed defect is still present in the latest commit.
