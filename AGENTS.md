# AGENTS.md

For contributor-specific workflow and communication preferences, see `AGENTS.local.md` when it exists. This local guide is intentionally not tracked.

Use `HANDOFF.md` for dated implementation and verification context, and `README.md` / `README.zh-CN.md` for user-facing behavior. Confirm current behavior against source and tests; historical client versions and test counts are not current guarantees. `package.json`, the lockfile, and release workflows define current dependencies, commands, and packaging.

## Project Scope

Vibe Halo is a Windows, macOS, and Linux dynamic-island interface for AI coding clients. It provides fail-open approvals, exact protocol-backed interactive answers where supported, native-flow reminders, and completion notifications.

The project defines 20 integrations through a shared adapter registry, with different capabilities and verification levels, while preserving one global approval FIFO. Its desktop UI consists of one live top-center island and one tray-opened settings window whose sidebar hosts General, recent-event history, the phone companion and the clients the user chose to show. Only Codex, Claude Code and DeepSeek Harness are enabled by default; other clients are opt-in, and each has per-client approval, question, reminder and completion switches. Official Windows stable builds use a fail-open updater backed by GitHub Releases, with manual installation and default-enabled installation of previously downloaded updates at Windows sign-in. Local and preview builds disable updates. SignPath is an optional, default-disabled enhancement. An optional Android companion adds paired, encrypted LAN/cloud notifications, approvals and read-only history. The desktop automatically connects to the default companion relay; phone pairing and remote control still require explicit local authorization; setup and dated acceptance gates are documented in `docs/REMOTE_SETUP.md` and `HANDOFF.md`. Keep the original Hook listener loopback-only and PC-local grants authoritative. Existing system light/dark appearance is supported. Do not reintroduce the Clawd on Desk pet, user-configurable themes or old multi-agent state machine unless explicitly requested.

## Repository Entry Points

- `src/main.js`: Electron lifecycle, tray menu, stores, and service wiring.
- `src/platform-adapter.js`: platform paths, stable Hook launchers, login startup, notifications, and window-backend diagnostics.
- `src/update-manager.js`: main-process-only update state, scheduled checks, download progress, and manual or Windows sign-in installation.
- `src/shutdown-coordinator.js`: ordered, idempotent fail-open shutdown used by normal quit and updates.
- `src/agent-registry.js`: client capabilities, event normalization, bounded forms, and exact decision codecs.
- `src/integration-manager.js`: detection, incremental installation, backups, health, repair, and safe removal.
- `src/dsh-integration.js`: independently managed DSH profile rows and stable plugin assets.
- `hooks/vibe-halo-hook.js`: self-contained generic command hook and sanitized client stdout decisions.
- `hooks/integrations/`: managed OpenCode, Hermes, Pi, OpenClaw, and DSH plugin assets.
- `src/server.js`: loopback-only authenticated hook server.
- `src/approval-store.js`: global approval FIFO, deduplication, timeout, disconnect, and idempotent decisions.
- `src/remote/remote-service.js`, `lan-service.js`, credential/journal stores and `companion-actions.js`: optional PC companion, local trust, pinned LAN, encrypted cloud transport and explicit local controls.
- `services/relay/`: isolated Worker/D1/SQLite Durable Object service, enrollment, sessions, bindings and bounded FCM outbox.
- `apps/android/`: native Kotlin/Compose companion, per-origin Keystore identity, verified details, pinned LAN and notification-only FCM.
- `src/decision-service.js`: shared current-request validation and default-disabled internal remote decision boundary; network authentication is a separate prerequisite.
- `packages/protocol/` and `src/remote/event-projector.js`: bounded versioned schemas, standalone validators, synthetic fixtures, and explicit network DTO projection.
- `src/codex-input-monitor.js`: read-only incremental monitor for Codex session JSONL files.
- `src/session-origin-store.js`: bounded, expiring in-memory client/Session source information for display placement; never persisted or exposed to renderers.
- `src/completion-event.js`: completion and plan-ready event classification.
- `src/i18n.js`: English/Chinese catalogs, locale resolution, and renderer text.
- `src/input-request-store.js` and `src/completion-store.js`: reminder and completion-notification lifecycles.
- `src/island-controller.js`: the live-island `BrowserWindow`, event priority, positioning, IPC, sizing, and animation.
- `src/renderer/`: native HTML, CSS, and JavaScript UI.
- `src/history-store.js` and `src/history-events.js`: bounded, redacted recent-event persistence and semantic event mapping; encryption uses safeStorage when available, with an explicitly indicated plaintext fallback. Ordinary completion notifications are excluded.
- `src/settings-service.js`, `src/settings-window-controller.js`, `src/settings-preload.js`, and `src/settings-renderer/`: settings state, validated actions, sandboxed window and sidebar UI for general, history, phone-companion and per-client pages; bundled client icons are LobeHub Icons (MIT) under `src/settings-renderer/icons/`.
- `src/history-presenter.js`: localized, bounded history list/detail view models and copy regions.
- `src/hook-manager.js`: Codex-specific trust-aware hook installation and migration.
- `electron-builder.config.cjs` and `.github/workflows/`: three-platform preview packaging plus default-unsigned GitHub stable releases with an optional SignPath path.
- `test/`: protocol, store, server, hook, IPC, positioning, and window-layout tests.
