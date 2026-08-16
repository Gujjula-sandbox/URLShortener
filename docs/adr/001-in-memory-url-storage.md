# ADR 001: In-memory URL Storage

## Status

Accepted for prototype.

## Decision

Use repository interfaces with in-memory implementations for URL mappings and analytics.

## Consequences

The application is easy to run and test, but data is lost on restart. The service layer depends on interfaces so database-backed repositories can replace the in-memory versions later.
