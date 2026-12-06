# Cloudflare R2 Medya Paketi (206 Hazır WebP Görsel)

Tüm görseller sıkıştırılmış **WebP** formatında `/r2_assets_ready/` klasöründe hazır!
Canlı CDN URL'si uygulama koduna (`MealPlannerMediaConfig.r2BaseUrl`) bağlandı:
`https://pub-74d7aa2055a34f16adfe02e89cd2684a.r2.dev`

## Hazır Klasör İçeriği

| Klasör | Boyut | Adet | Kaynak |
| :--- | :---: | :---: | :--- |
| `appliances/` | 384×384 WebP | 12 | AI Luxury Dark-Studio Ürün Fotoğrafları |
| `swipe/` | 512×512 WebP | 12 | AI Editorial Yemek Fotoğrafları |
| `ingredients/` | 128×128 WebP | 67 | AI Stüdyo + Microsoft Fluent 3D (MIT) + Wikimedia Commons |
| `recipes/` | 640×480 WebP | 115 | Wikimedia Commons (CC / Public Domain) Gerçek Yemek Fotoğrafları |

*(Her tarifin lisans/kaynak kaydı `r2_assets_ready/sources_credits.json` içinde saklanır.)*

## Cloudflare R2'ye Yükleme (2 Yöntem)

### Yöntem 1 — Tek Komutla Terminalden (En Hızlı)
```bash
npx wrangler login
./docs/r2_media_pipeline/upload_to_r2.sh <BUCKET_ADIN>
```
*(Örn: `./docs/r2_media_pipeline/upload_to_r2.sh healthtrack-meals`)*

### Yöntem 2 — Cloudflare Dashboard Sürükle-Bırak
1. Cloudflare Dashboard → R2 → Bucket'ını aç.
2. `r2_assets_ready/` içindeki **4 klasörü** (`appliances`, `swipe`, `ingredients`, `recipes`) olduğu gibi sürükleyip bırak.
3. Yükleme bittiği anda HealthTrack uygulamasındaki tüm yemek fotoğrafları, mutfak aletleri, swipe kartları ve küçük malzeme ikonları otomatik olarak canlıdan gelip Coil 3 disk cache'e alınacaktır!
