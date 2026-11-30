#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
fixture="$(mktemp -d)"
trap 'rm -rf "$fixture"' EXIT
mkdir "$fixture/bin"
cat > "$fixture/bin/curl" <<'CURL'
#!/usr/bin/env bash
set -e
while (($#)); do
    if [[ "$1" == -o ]]; then
        cp "$CODEC_TEST_PAYLOAD" "$2"
        exit
    fi
    shift
done
exit 2
CURL
chmod +x "$fixture/bin/curl"
export PATH="$fixture/bin:$PATH"
printf 'not a tarball\n' > "$fixture/malformed"

verify_download() (
    local script="$1"
    local target="$2"
    shift 2
    local cache="$fixture/$target/cache"
    local seed="$fixture/$target/seed"
    local version="0.0-test"
    local relative="$target-$version"
    if [[ "$target" == lz4 ]]; then
        relative="lz4/$relative"
    fi
    mkdir -p "$cache/$relative" "$seed"
    cd "$cache"
    printf 'incomplete cache\n' > "$relative/incomplete"
    export CODEC_TEST_PAYLOAD="$fixture/malformed"
    local checksum
    checksum="$(shasum -a 256 "$CODEC_TEST_PAYLOAD" | awk '{print $1}')"
    if bash "$root/$script" "$version" "$checksum"; then
        echo "$script accepted a malformed archive" >&2
        exit 1
    fi
    test -s "$relative/incomplete"

    local source
    local archive_root="$seed/$(basename "$relative")"
    for source in "$@"; do
        mkdir -p "$archive_root/$(dirname "$source")"
        printf 'fixture\n' > "$archive_root/$source"
    done
    export CODEC_TEST_PAYLOAD="$fixture/$target/valid.tar.gz"
    tar -czf "$CODEC_TEST_PAYLOAD" -C "$seed" "$(basename "$relative")"
    checksum="$(shasum -a 256 "$CODEC_TEST_PAYLOAD" | awk '{print $1}')"
    bash "$root/$script" "$version" "$checksum"
    for source in "$@"; do
        test -s "$relative/$source"
    done
    export CODEC_TEST_PAYLOAD="$fixture/unused"
    bash "$root/$script" "$version" "$checksum"
)

verify_download bz2/downloadBz2.sh bzip2 \
    blocksort.c huffman.c crctable.c randtable.c compress.c decompress.c bzlib.c bzlib.h bzlib_private.h
verify_download lz4/downloadLz4.sh lz4 \
    lib/lz4.c lib/lz4.h lib/lz4hc.c lib/lz4hc.h lib/lz4frame.c lib/lz4frame.h lib/xxhash.c lib/xxhash.h
verify_download snappy/downloadSnappy.sh snappy \
    CMakeLists.txt snappy.cc snappy.h snappy-c.cc snappy-sinksource.cc snappy-stubs-internal.cc
verify_download zstd/downloadZstd.sh zstd \
    build/cmake/CMakeLists.txt lib/zstd.h lib/common/entropy_common.c lib/compress/zstd_compress.c lib/decompress/zstd_decompress.c
echo 'All four codec download tests passed.'
