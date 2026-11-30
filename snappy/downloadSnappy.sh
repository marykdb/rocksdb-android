#!/usr/bin/env bash

set -euo pipefail

DEFAULT_SNAPPY_VER="1.3.1"
DEFAULT_SNAPPY_SHA256="893f708a0bf4b5529d555ffcee390e940e932fcf90261f682604475a76cd0247"
DEFAULT_SNAPPY_DOWNLOAD_BASE="https://github.com/google/snappy/archive"

SNAPPY_VER="${1:-${SNAPPY_VER:-$DEFAULT_SNAPPY_VER}}"
SNAPPY_SHA256="${2:-${SNAPPY_SHA256:-$DEFAULT_SNAPPY_SHA256}}"
SNAPPY_DOWNLOAD_BASE="${SNAPPY_DOWNLOAD_BASE:-$DEFAULT_SNAPPY_DOWNLOAD_BASE}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
exec bash "$SCRIPT_DIR/../scripts/download-codec.sh" \
    "${SNAPPY_DOWNLOAD_BASE}/${SNAPPY_VER}.tar.gz" "$SNAPPY_SHA256" "snappy-${SNAPPY_VER}" \
    CMakeLists.txt snappy.cc snappy.h snappy-c.cc snappy-sinksource.cc snappy-stubs-internal.cc
