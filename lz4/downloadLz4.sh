#!/usr/bin/env bash
set -euo pipefail

LZ4_VERSION="${1:-}"
EXPECTED_SHA="${2:-}"
if [[ -z "$LZ4_VERSION" || -z "$EXPECTED_SHA" ]]; then
    echo "Usage: $0 <LZ4_VERSION> <EXPECTED_SHA>" >&2
    exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
exec bash "$SCRIPT_DIR/../scripts/download-codec.sh" \
    "https://github.com/lz4/lz4/archive/refs/tags/v${LZ4_VERSION}.tar.gz" \
    "$EXPECTED_SHA" "lz4/lz4-${LZ4_VERSION}" \
    lib/lz4.c lib/lz4.h lib/lz4hc.c lib/lz4hc.h lib/lz4frame.c lib/lz4frame.h lib/xxhash.c lib/xxhash.h
