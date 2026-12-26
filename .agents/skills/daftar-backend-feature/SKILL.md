---
name: daftar-backend-feature
description: Implement or modify features and APIs, debug and fix bugs, or refactor the daftar-back Spring Boot backend (daftar.api). Exclude frontend-only, backoffice-only, Keycloak-only, and infrastructure-only tasks.
---

# Daftar backend features

Read and follow the root `AGENTS.md`. Check the working tree first and preserve unrelated edits. Never expose or modify secrets or production configuration. Require explicit permission before committing, pushing, or deploying.

## Trace the change and agree on scope

- Define expected behavior, constraints, edge cases, and acceptance criteria. For bugs, capture the failing input and actual result.
- Inspect `pom.xml`, relevant tests, and the feature package under `src/main/java/prv/ferchichi/daftar/api`. Trace the entry point through services to persistence or external clients. Verify assumptions against the current code.
- Compare routes, parameters, DTOs, status codes, and error bodies with existing callers in `daftar-front` and `daftar-backoffice`. For access changes, trace Keycloak clients, roles, and configuration in `daftar-auth` and consumers. Preserve compatibility unless explicitly asked to change it.
- For nontrivial work, present a concise plan covering affected repositories, dependencies, contract changes, and tests. Obtain user approval before editing tests or application code.

## Establish coverage first

Discover local commands from repository configuration, Maven wrapper files, documentation, and workflows. Run relevant tests before editing and record baseline failures. Never invent commands unless explicitly asked.

- Add integration tests for each main use case through its normal entry point. For HTTP changes, exercise routing, service behavior, serialization, and error mapping together. Isolate external systems with controlled fixtures.
- For new behavior, write a failing test first where feasible. For bugs, reproduce the failure in a regression test before fixing it. For refactoring, establish passing behavior tests and keep them green.
- For changed expectations, confirm old assertions fail for the intended reason after implementation. Investigate unexpected passes for missed execution or weak assertions. Update only obsolete expectations.
- Use `TmdbMovieSearchServiceTest` for Mockito and Reactor `StepVerifier` examples. Supplement these focused checks with integration coverage. A passing `contextLoads` alone cannot verify a use case.

## Implement and verify

- Follow the existing Java 17 feature boundaries unless an architecture change is requested. Reuse constructor injection, including Lombok `@RequiredArgsConstructor` with final collaborators. Keep WebFlux request handling nonblocking. Compose `Mono` and `Flux` without manual subscriptions. Check empty results and errors against `errors/GlobalExceptionHandler`.
- Follow `article/ArticleRepository` for reactive MongoDB access and `CustomArticleRepositoryImpl` for custom queries with `ReactiveMongoTemplate`. Check compatibility with existing documents. For external calls, inspect how `TmdbMovieSearchService` delegates to `TmdbMovieClientService`.
- Choose the simplest design pattern that fits the problem. Reuse existing abstractions and avoid unnecessary dependencies. Follow applicable SonarQube rules, address duplication and excessive complexity, and fix findings at their source.
- Run applicable discovered build and test commands. The CI command `mvn clean package -DskipTests` skips tests. Verify which tests actually ran. Report missing commands, unavailable checks, and any unverified SonarQube gate.
- Review the final diff and new files for scope, compatibility, and accidental changes. Summarize affected repositories, behavior changes, verification results, and remaining risks.
