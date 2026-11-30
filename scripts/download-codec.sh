#!/usr/bin/env bash
set -euo pipefail

url="$1"
expected_sha="$2"
target="$3"
shift 3

has_sources() {
    local directory="$1"
    local source
    for source in "${@:2}"; do
        [[ -s "$directory/$source" ]] || return 1
    done
}

if has_sources "$target" "$@"; then
    echo "$target sources already available."
    exit 0
fi

target_parent="$(dirname "$target")"
mkdir -p "$target_parent"
staging="$(mktemp -d "$target_parent/.codec-download.XXXXXX")"
trap 'rm -rf "$staging"' EXIT
archive="$staging/source.tar.gz"

echo "Downloading $target..."
curl --fail --location --silent --show-error -o "$archive" "$url"
actual_sha="$(shasum -a 256 "$archive" | awk '{print $1}')"
if [[ "$expected_sha" != "$actual_sha" ]]; then
    printf 'Checksum mismatch for %s. Expected %s, got %s.\n' "$target" "$expected_sha" "$actual_sha" >&2
    exit 1
fi

tar -C "$staging" -xzf "$archive"
extracted="$staging/$(basename "$target")"
if ! has_sources "$extracted" "$@"; then
    echo "Archive for $target is missing required source files." >&2
    exit 1
fi

rm -rf "$target"
mv "$extracted" "$target"
echo "$target downloaded and extracted."
