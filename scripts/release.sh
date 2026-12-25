#!/usr/bin/env bash
# XiangU release pipeline: bump Android versions, build a signed APK,
# verify the signature, and place the installable artifact in DSH-Go.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

MODE="patch"
BUMP=1
for arg in "$@"; do
  case "$arg" in
    --no-bump) BUMP=0 ;;
    --minor) MODE="minor" ;;
    --major) MODE="major" ;;
    patch|minor|major) MODE="$arg" ;;
    -h|--help)
      echo "用法: bash scripts/release.sh [patch|minor|major] [--no-bump]"
      exit 0
      ;;
    *)
      echo "未知参数: $arg" >&2
      exit 2
      ;;
  esac
done

VERSION_FILE="$ROOT/version.properties"
read_version() {
  VERSION_CODE="$(sed -n 's/^VERSION_CODE=//p' "$VERSION_FILE")"
  VERSION_NAME="$(sed -n 's/^VERSION_NAME=//p' "$VERSION_FILE")"
  : "${VERSION_CODE:?VERSION_CODE missing in version.properties}"
  : "${VERSION_NAME:?VERSION_NAME missing in version.properties}"
}

bump_version() {
  read_version
  local next_code=$((VERSION_CODE + 1))
  IFS='.' read -r major minor patch <<< "$VERSION_NAME"
  major=${major:-1}; minor=${minor:-0}; patch=${patch:-0}
  case "$MODE" in
    major) major=$((major + 1)); minor=0; patch=0 ;;
    minor) minor=$((minor + 1)); patch=0 ;;
    patch) patch=$((patch + 1)) ;;
  esac
  VERSION_CODE=$next_code
  VERSION_NAME="$major.$minor.$patch"
  printf 'VERSION_CODE=%s\nVERSION_NAME=%s\n' "$VERSION_CODE" "$VERSION_NAME" > "$VERSION_FILE"
  echo "版本更新: -> $VERSION_NAME (code $VERSION_CODE)"
}

VERSION_BACKUP="$(mktemp)"
cp "$VERSION_FILE" "$VERSION_BACKUP"
BUILD_SUCCEEDED=0
cleanup_version() {
  if [ "$BUILD_SUCCEEDED" -eq 0 ]; then
    cp "$VERSION_BACKUP" "$VERSION_FILE"
  fi
  rm -f "$VERSION_BACKUP"
}
trap cleanup_version EXIT

if [ "$BUMP" -eq 1 ]; then
  bump_version
else
  read_version
  echo "使用当前版本: $VERSION_NAME (code $VERSION_CODE)"
fi

# Binary design assets live in res/; regenerate them so a release never depends
# on files that an external gallery/storage cleaner may have removed.
if command -v python3 >/dev/null 2>&1; then
  python3 "$ROOT/scripts/make_icons.py"
  python3 "$ROOT/scripts/make_texture.py"
fi

SDK_DIR="$(sed -n 's/^sdk.dir=//p' local.properties 2>/dev/null || true)"
SDK_DIR="${SDK_DIR:-${ANDROID_HOME:-/root/android-sdk}}"
APKSIGNER="${APKSIGNER:-$SDK_DIR/build-tools/37.0.0/apksigner}"
AAPT2="${AAPT2:-/usr/bin/aapt2}"

echo "构建发行版..."
LOG="$ROOT/build/release-$(date +%Y%m%d-%H%M%S).log"
mkdir -p "$ROOT/build"
if ! bash "$ROOT/gradlew" --no-daemon :app:assembleRelease 2>&1 | tee "$LOG"; then
  echo "构建失败，版本号已回退。" >&2
  exit 1
fi
BUILD_SUCCEEDED=1

APK="$ROOT/app/build/outputs/apk/release/app-release.apk"
[ -f "$APK" ] || { echo "未找到 APK: $APK" >&2; exit 1; }

echo
echo "校验签名..."
VERIFY="$("$APKSIGNER" verify --verbose --print-certs "$APK")"
echo "$VERIFY"
grep -q '^Verifies$' <<< "$VERIFY" || { echo "签名校验失败" >&2; exit 1; }
grep -q 'Verified using v2 scheme (APK Signature Scheme v2): true' <<< "$VERIFY" || { echo "v2 签名缺失" >&2; exit 1; }
grep -q 'Verified using v3 scheme (APK Signature Scheme v3): true' <<< "$VERIFY" || { echo "v3 签名缺失" >&2; exit 1; }

BADGING="$("$AAPT2" dump badging "$APK")"
PACKAGE="$(sed -n "s/^package: name='\([^']*\)'.*/\1/p" <<< "$BADGING" | head -1)"
BADGE_CODE="$(sed -n "s/^package:.*versionCode='\([^']*\)'.*/\1/p" <<< "$BADGING" | head -1)"
BADGE_NAME="$(sed -n "s/^package:.*versionName='\([^']*\)'.*/\1/p" <<< "$BADGING" | head -1)"
[ "$PACKAGE" = "com.tourisain.xiangu" ] || { echo "包名异常: $PACKAGE" >&2; exit 1; }
[ "$BADGE_CODE" = "$VERSION_CODE" ] || { echo "versionCode 异常: $BADGE_CODE" >&2; exit 1; }
[ "$BADGE_NAME" = "$VERSION_NAME" ] || { echo "versionName 异常: $BADGE_NAME" >&2; exit 1; }

OUT_DIR="${XIANGU_OUT_DIR:-/sdcard/Download/DSH-Go/XiangU}"
mkdir -p "$OUT_DIR"
OUT_APK="$OUT_DIR/XiangU-v${VERSION_NAME}-${VERSION_CODE}.apk"
cp "$APK" "$OUT_APK"
sha256sum "$OUT_APK" > "$OUT_APK.sha256"
printf 'XiangU\nversionName=%s\nversionCode=%s\npackage=%s\napk=%s\n' \
  "$VERSION_NAME" "$VERSION_CODE" "$PACKAGE" "$OUT_APK" > "$OUT_DIR/latest.txt"

CERT_SHA="$(sed -n 's/^V3.0 Signer: certificate SHA-256 digest: //p' <<< "$VERIFY" | head -1)"
echo
echo "完成。"
echo "包名: $PACKAGE"
echo "版本: $VERSION_NAME (code $VERSION_CODE)"
echo "签名证书 SHA-256: $CERT_SHA"
echo "APK: $OUT_APK"
echo "SHA-256: $(cut -d' ' -f1 "$OUT_APK.sha256")"
