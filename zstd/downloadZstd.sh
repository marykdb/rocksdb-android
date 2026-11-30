#!/usr/bin/env bash
set -euo pipefail

ZSTD_VERSION="${1:-}"
EXPECTED_SHA="${2:-}"
if [[ -z "$ZSTD_VERSION" || -z "$EXPECTED_SHA" ]]; then
    echo "Usage: $0 <ZSTD_VERSION> <EXPECTED_SHA>" >&2
    exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
exec bash "$SCRIPT_DIR/../scripts/download-codec.sh" \
    "https://github.com/meta/zstd/releases/download/v${ZSTD_VERSION}/zstd-${ZSTD_VERSION}.tar.gz" \
    "$EXPECTED_SHA" "zstd-${ZSTD_VERSION}" \
    build/cmake/CMakeLists.txt lib/zstd.h lib/common/entropy_common.c lib/compress/zstd_compress.c lib/decompress/zstd_decompress.c
