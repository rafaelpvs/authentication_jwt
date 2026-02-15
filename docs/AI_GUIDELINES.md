# AI Guidelines

This file contains coding conventions for AI-assisted changes in this repository.

## Mapper Usage (MapStruct)

- Prefer MapStruct for object conversion between request/response/entity models.
- Avoid manual conversion in controllers and services when a mapper can be used.
- Keep business logic in services and conversion logic in mappers.
- Place mappers under `src/main/java/.../infrastructure/mapper`.

## Type Inference (`var`)

- Prefer `var` for local variables when inferred type is clear from the right-hand side.
- Use explicit types when `var` hurts readability.
- Keep explicit types for public APIs (method signatures, fields, return types).

## Service Layer Responsibilities

- Services should orchestrate use cases and validation.
- Repositories should be accessed through domain/application services when shared logic exists.
- Keep controllers thin: validate request, delegate to services, map response.

## Error Handling

- Use clear exception messages for invalid business states.
- Prefer deterministic messages for common validation failures (e.g., duplicate email, invalid token).

## Documentation Updates

- When adding a new endpoint or flow, update:
  - `README.md` (high-level overview)
  - `docs/RUN_PROJECT.md` (if startup or execution steps change)
  - this file (if coding conventions evolve)
