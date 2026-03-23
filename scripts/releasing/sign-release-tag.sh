#!/usr/bin/env bash
set -euo pipefail

if [[ ${1-} == "" ]]; then
  echo "Usage: $0 <tag> [message] [commitish]" >&2
  exit 1
fi
TAG="$1"
MSG="${2:-Release $TAG}"
COMMITISH="${3:-HEAD}"

if ! git rev-parse --git-dir >/dev/null 2>&1; then
  echo "Error: not a git repository" >&2
  exit 1
fi

if ! git config user.signingkey >/dev/null; then
  echo "Warning: git user.signingkey is not set. Configure GPG signing before running this script." >&2
  echo "Docs: see docs/RELEASING.md" >&2
  exit 1
fi

if git rev-parse -q --verify "refs/tags/$TAG" >/dev/null; then
  echo "Error: tag '$TAG' already exists" >&2
  exit 1
fi

echo "Creating signed, annotated tag $TAG at $COMMITISH"
git tag -s -a "$TAG" -m "$MSG" "$COMMITISH"

echo "Pushing tag $TAG to origin"
git push origin "refs/tags/$TAG"

echo "Done. Verify on GitHub the tag shows as 'Verified'."