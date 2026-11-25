# Repository maintenance

- Maintain `CHANGELOG.md` for every user-visible change and release. Update it alongside the implementation, before committing or publishing.
- Keep releases newest first, using the version from `gradle.properties` and a `YYYY-MM-DD` release date. Put changes that do not yet have a release version under `Unreleased`.
- Use only relevant `Added`, `Changed`, and `Fixed` sections. Describe concrete user-facing changes; omit validation logs, upgrade instructions, compatibility summaries, and internal-only refactors.
- Verify entries against source and Git history. Do not invent historical changes or imply that automated tests are in-game visual confirmation.
- Keep `docs/CURRENT_STATE.md` current and Git-ignored. It records architecture and validation limits, not release history.
- Publish only to repositories under `CappleApple`, and only when the user authorizes publication.
