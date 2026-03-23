# Releasing & Signed Tags

This project signs release tags to ensure authenticity.

## 1) Generate a GPG key (one-time)
- Create key:
  - `gpg --full-generate-key`
  - Type: RSA and RSA (or ed25519 via `gpg --quick-generate-key`), 4096 bits recommended
  - Expiration: 1y (renew as needed)
  - Name/Email: use your GitHub email
- List keys:
  - `gpg --list-secret-keys --keyid-format=long`
  - Note the key ID after `sec rsa4096/<KEYID>`
- Export public key for GitHub:
  - `gpg --armor --export <KEYID>` → copy output
- Add to GitHub → Settings → SSH and GPG keys → New GPG key → paste

## 2) Configure git to sign
- `git config --global user.signingkey <KEYID>`
- `git config --global commit.gpgsign true`   # optional for signed commits
- `git config --global tag.gpgsign true`      # sign tags by default
- If using gpg-agent, ensure pinentry is installed (e.g., `pinentry-mac` on macOS)

## 3) Create a signed release tag
- Use the helper script:
  - `./scripts/releasing/sign-release-tag.sh vX.Y.Z "Release vX.Y.Z"`
- Or manual:
  - `git tag -s -a vX.Y.Z -m "Release vX.Y.Z"`
  - `git push origin refs/tags/vX.Y.Z`

## 4) Verify signature
- Locally: `git tag -v vX.Y.Z`
- On GitHub: tag should display "Verified"

## 5) Draft/publish GitHub Release
- `gh release create vX.Y.Z --title "vX.Y.Z" --notes-file .github/RELEASE_NOTES_<date>.md --target main`
- Or publish an existing draft: `gh release edit <tag> --draft=false`

## Notes
- Never force-update a release tag. Create a new tag for fixes (e.g., vX.Y.Z+fix1 or vX.Y.Z.1).
- If a tag must be moved in emergencies, communicate in the release notes and keep a record in CHANGELOG.
