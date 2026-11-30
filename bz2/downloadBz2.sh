#!/usr/bin/env bash
set -euo pipefail

BZIP2_VERSION="${1:-}"
EXPECTED_SHA="${2:-}"
if [[ -z "$BZIP2_VERSION" || -z "$EXPECTED_SHA" ]]; then
    echo "Usage: $0 <BZIP2_VERSION> <EXPECTED_SHA>" >&2
    exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
exec bash "$SCRIPT_DIR/../scripts/download-codec.sh" \
    "https://sourceware.org/pub/bzip2/bzip2-${BZIP2_VERSION}.tar.gz" \
    "$EXPECTED_SHA" "bzip2-${BZIP2_VERSION}" \
    blocksort.c huffman.c crctable.c randtable.c compress.c decompress.c bzlib.c bzlib.h bzlib_private.h
