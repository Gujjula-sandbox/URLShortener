# Security

## URL Shortener Controls

- Only `http` and `https` URLs are accepted.
- Invalid syntax, missing hosts, and unsupported schemes are rejected.
- Redirect resolution checks short-code existence, status, and expiration before returning a destination.
- Expired and disabled short URLs do not redirect.
- Error responses use stable machine-readable codes.

## Orchestrator Guardrails

The orchestrator separates agent reasoning from state mutation. Agents return results; the orchestrator decides whether to persist artifacts, pause for approval, replan, complete, or safe-stop.

`PolicyEngine` blocks or gates sensitive activities:

- production deploy: denied
- public API breaking change: requires approval
- destructive file deletion: requires approval
- outside-workspace writes: requires approval
- dependency additions: requires approval
- security-critical changes: requires approval
- secret access: denied

## Custom Alias Risk

The security scenario intentionally detects reserved-route collisions for custom aliases. Aliases such as `api`, `actuator`, `swagger-ui`, or `v3` could conflict with framework or API routes.

The security agent does not silently accept the risk. It requests replanning, and the revised plan introduces `ReservedAliasPolicy`.

## Prototype Limitations

- No authentication or authorization.
- No tenant isolation.
- No production secret management.
- No external security scanner integration.
- No real production deployment path.
- No browser-based approval console.
