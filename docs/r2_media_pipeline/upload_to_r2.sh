#!/usr/bin/env bash
# HealthTrack — One-Command Cloudflare R2 Bulk Uploader
# Uploads all pre-optimized WebP visuals from ./r2_assets_ready/ to your Cloudflare R2 bucket.
#
# Usage:
#   ./docs/r2_media_pipeline/upload_to_r2.sh <R2_BUCKET_NAME>
# Example:
#   ./docs/r2_media_pipeline/upload_to_r2.sh healthtrack-meals

set -euo pipefail

BUCKET="${1:-healthtrack-meals}"
SOURCE_DIR="${2:-./r2_assets_ready}"

if [ ! -d "$SOURCE_DIR" ]; then
  echo "ERROR: Folder '$SOURCE_DIR' not found."
  exit 1
fi

WRANGLER_CMD=""
if command -v wrangler >/dev/null 2>&1; then
  WRANGLER_CMD="wrangler"
elif command -v npx >/dev/null 2>&1; then
  WRANGLER_CMD="npx --yes wrangler"
else
  echo "ERROR: Neither wrangler nor npx found. Install Node.js or upload folders directly in Cloudflare R2 Dashboard."
  exit 1
fi

TOTAL=0
for sub in appliances swipe ingredients recipes equipment exercises; do
  dir="$SOURCE_DIR/$sub"
  [ -d "$dir" ] || continue
  for file in "$dir"/*.webp; do
    [ -e "$file" ] || continue
    key="$sub/$(basename "$file")"
    echo "Uploading -> r2://$BUCKET/$key"
    $WRANGLER_CMD r2 object put "$BUCKET/$key" \
      --file "$file" \
      --content-type "image/webp" \
      --cache-control "public, max-age=31536000, immutable" \
      --remote
    TOTAL=$((TOTAL + 1))
  done
done

echo "✅ Uploaded $TOTAL WebP assets to Cloudflare R2 bucket '$BUCKET'!"
echo "🌐 Live CDN URL configured in app: https://pub-74d7aa2055a34f16adfe02e89cd2684a.r2.dev"
