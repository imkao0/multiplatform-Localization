# Release

## Versioning

SemVer. Pre-1.0, RCs may add scope; the API freezes at `1.0.0`.
Version is supplied by `-Pcore.version`; local default is `local-SNAPSHOT`.

## Cut a release

```bash
git checkout -b chore/release-X.Y.Z
# CHANGELOG.md entry; plan status; gate rows if scope changed
./buildRelease X.Y.Z          # freshness → check → publishToMavenLocal → XCFrameworks → checksums
git checkout main
git merge --no-ff chore/release-X.Y.Z -m "chore: Release X.Y.Z (#N)"
git tag -a X.Y.Z -m "Release X.Y.Z" && git push origin X.Y.Z
# then, once the GitHub release exists:
bash buildTools/updatePackageSwift.sh X.Y.Z
git commit -am "chore: Update Package.swift for release X.Y.Z"
```

That last commit is the bot's shape in the reference repo. Reproduce it manually until a
bot token exists — the *history shape* is what matters.

## Channels

- Maven: `com.infomaniak.multiplatform_localization:<Module>`
- Apple: per-module XCFramework zips on the GitHub release + `Package.swift` binary
  targets with checksums (iOS 14 / macOS 11 floors)
- Snapshots: Reposilite; a guard prevents publishing a snapshot as a release

## Rules

- Never tag before `./buildRelease` passes end to end.
- Never publish a release whose `apiCheck` diff was not reviewed.
- Never hand-edit `Package.swift` checksums; use the script.
- Prerelease versions match `X.Y.Z-(rc|beta|alpha)N`.
