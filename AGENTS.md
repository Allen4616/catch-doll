# Repository Guidelines

## Project Structure & Module Organization
`catch-doll-admin/` contains the Vue 3 + Element Plus admin UI; main code lives in `src/` with feature pages under `src/views`, API wrappers in `src/api`, and shared utilities in `src/utils`.
`catch-doll-mini/` is the UniApp WeChat mini-program; keep app logic in its `pages/`, `utils/`, and Vite/TypeScript config files.
`catch-doll-server/` is the Spring Boot backend with Java sources in `src/main/java/com/catchdoll/server`, MyBatis mapper XML in `src/main/resources/mapper`, and tests in `src/test/java`.
`catch-doll-db/` stores SQL bootstrap and upgrade scripts. Do not edit generated output under `dist/`, `target/`, or `node_modules/`.

## Build, Test, and Development Commands
Acceptance:
`scripts\start-acceptance.bat` starts the backend, admin UI, and official mini-program dev build in separate Windows command windows.
`scripts\check-acceptance.bat` checks `http://127.0.0.1:8080/api/category/tree`, `http://127.0.0.1:3000`, and the mini-program output directory.

Admin:
`cd catch-doll-admin && "D:\note js\npm.cmd" run dev -- --host 127.0.0.1` starts the Vite dev server for local acceptance.
`cd catch-doll-admin && npm run build` creates the production bundle.

Mini program:
`cd catch-doll-mini && "D:\note js\npm.cmd" run dev:mp-weixin` builds the official `catch-doll-mini` output for WeChat DevTools.
`cd catch-doll-mini && npm run build:mp-weixin` creates a release build.

Backend:
`run-backend.bat` or `scripts\start-server-dev.bat` starts the API on `http://127.0.0.1:8080` from the built JAR and avoids Maven plugin downloads during acceptance.
`cd catch-doll-server && mvn test` runs backend tests.
`cd catch-doll-server && mvn package` builds the JAR.

Mock server:
`cd catch-doll-server-mock && npm start` runs the lightweight Express mock service.

## Coding Style & Naming Conventions
Follow existing style: 2-space indentation in Vue/JS/TS, 4-space indentation in Java. Use `PascalCase` for Vue components, `camelCase` for JS/TS helpers, and keep view folders feature-oriented, for example `src/views/public-transfer/`.
Match current backend packaging: controllers, services, entities, and mappers stay in their existing layer directories. Prefer small API modules such as `src/api/order.js` over large shared clients.

## Testing Guidelines
Backend tests belong in `catch-doll-server/src/test/java` and should use Spring Boot test support with class names ending in `Test`. Add or update tests when controller, service, mapper, or SQL behavior changes.
This workspace does not include established frontend test suites, so at minimum run the relevant build command before opening a PR and document any manual verification for admin and mini-program flows.

## Agent Collaboration Workflow
For multi-role work, follow `docs/project-management/agent-collaboration-workflow.md`. The senior project manager coordinates and distributes tasks first, then product design, UI interaction design, test-case writing, feature development, functional testing, UX improvement, and final PM closure happen in that order.

## Commit & Pull Request Guidelines
Git history is not available in this workspace, so no local commit convention can be inferred. Use short imperative commit messages, preferably scoped, for example `admin: fix order status filter`.
PRs should state the affected module, summarize user-visible behavior, list commands run, mention schema or config changes, and include screenshots for UI work. Link the related issue or requirement document when available.

## Configuration & Data Notes
Copy `catch-doll-server/src/main/resources/application.yml.example` to a local config and set MySQL and Redis credentials before running the backend. Keep secrets and environment-specific values out of versioned files.
