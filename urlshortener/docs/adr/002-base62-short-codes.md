# ADR 002: Base62 Short Codes

## Status

Accepted.

## Decision

Generate fixed-length seven-character Base62 short codes by default.

## Consequences

Codes are compact, URL-friendly, and easy to validate. Collision handling remains necessary and is bounded by retry limits.
