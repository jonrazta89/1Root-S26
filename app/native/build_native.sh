#!/bin/sh
# Build the app native library and its launcher.
#
#   ANDROID_NDK_HOME=/opt/android-ndk-r29 sh app/native/build_native.sh
#
# Outputs:
#   app/prebuilt/arm64-v8a/libmagicroot.so
#   app/prebuilt/arm64-v8a/magicroot        (also copied to app/assets/magicroot)
set -eu

HERE=$(cd "$(dirname "$0")" && pwd)
APP=$(cd "$HERE/.." && pwd)
ROOT=$(cd "$APP/.." && pwd)
NDK=${ANDROID_NDK_HOME:-/opt/android-ndk-r29}
API=${API:-30}
HOST_TAG=${HOST_TAG:-linux-x86_64}
CC=$NDK/toolchains/llvm/prebuilt/$HOST_TAG/bin/aarch64-linux-android${API}-clang
OUT=$APP/prebuilt/arm64-v8a
OBJ=$OUT/obj

[ -x "$CC" ] || { echo "clang not found: $CC" >&2; exit 1; }
mkdir -p "$OBJ"

CFLAGS="-O2 -g0 -fPIC -pthread -Wall -Wextra -Wno-unused-parameter -I$ROOT/src"

echo "CC cve98260.c"
"$CC" $CFLAGS -c "$HERE/cve98260.c" -o "$OBJ/cve98260.o"
echo "CC ko_patch.c"
"$CC" $CFLAGS -Dmain=ko_patch_cli -c "$HERE/ko_patch.c" -o "$OBJ/ko_patch.o"

echo "LD libmagicroot.so"
"$CC" -shared -pthread -Wl,-soname,libmagicroot.so -Wl,-z,max-page-size=16384 \
    -o "$OUT/libmagicroot.so" "$OBJ/cve98260.o" "$OBJ/ko_patch.o"

echo "CC magicroot"
"$CC" -O2 -g0 -fPIE -pie -pthread -Wall -Wextra \
    -Wl,-z,max-page-size=16384 \
    -o "$OUT/magicroot" "$HERE/launcher.c" -ldl

cp "$OUT/magicroot" "$APP/assets/magicroot"
chmod 755 "$OUT/magicroot" "$APP/assets/magicroot"

echo "CC uid0 (A55 payload)"
"$CC" -O2 -g0 -fPIE -pie -pthread -Wall -Wextra -Wno-unused-parameter \
    -Wl,-z,max-page-size=16384 \
    -o "$APP/assets/uid0" "$ROOT/src/uid0.c"

chmod 755 "$APP/assets/uid0"

# Build the CVE-2026-99491 (Wacom HID UAF) payload from poc/99491 sources.
SRC99491="$ROOT/poc/99491/src"
if [ -f "$SRC99491/endgame_s26u.c" ]; then
    echo "CC 99491 payload"
    OBJ99491="$OBJ/99491"
    mkdir -p "$OBJ99491"
    CFLAGS99491="-O2 -Wall -Wextra -Wno-unused-parameter -Wno-unused-function -I$SRC99491"
    "$CC" $CFLAGS99491 -c "$SRC99491/exp.c" -o "$OBJ99491/exp.o"
    "$CC" $CFLAGS99491 -c "$SRC99491/hold.c" -o "$OBJ99491/hold.o"
    "$CC" $CFLAGS99491 -c "$SRC99491/endgame_s26u.c" -o "$OBJ99491/endgame_s26u.o"
    "$CC" -O2 -static -s -o "$APP/assets/s26u_99491" \
        "$OBJ99491/exp.o" "$OBJ99491/hold.o" "$OBJ99491/endgame_s26u.o" "$OBJ/ko_patch.o"
    chmod 755 "$APP/assets/s26u_99491"
    echo "built $APP/assets/s26u_99491"
fi

echo "built $OUT/libmagicroot.so, $OUT/magicroot, $APP/assets/uid0 and $APP/assets/s26u_99491"
