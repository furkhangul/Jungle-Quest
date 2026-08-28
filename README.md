# 🌿 Jungle Quest — Orman Keşif Macerası

> **Checkpoint tabanlı eğitici macera.** Kaşif ormanda yürür, her durakta öğrenci bir soruyu çözer ve doğru cevabı taşıyan geçide dokunarak ilerler. **Orman sadece tema** — motor ders-agnostik.

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_sky_day.webp" width="180" alt="Gündüz"/>
  <img src="src/main/res/drawable-nodpi/img_jq_sky_morning.webp" width="180" alt="Sabah"/>
  <img src="src/main/res/drawable-nodpi/img_jq_sky_night.webp" width="180" alt="Gece"/>
  <img src="src/main/res/drawable-nodpi/img_jq_sky_alien.webp" width="180" alt="Alien"/>
  <img src="src/main/res/drawable-nodpi/img_jq_sky_space.webp" width="180" alt="Uzay"/>
</p>
<p align="center"><em>5 farklı gökyüzü — gündüzden uzaya, her checkpoint kendi atmosferinde</em></p>

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square&logo=kotlin)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-4285F4?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20Smart%20Board-34A853?style=flat-square&logo=android)](https://developer.android.com)
[![Languages](https://img.shields.io/badge/Diller-TR%20%7C%20EN%20%7C%20SW%20%7C%20AR-FF6D00?style=flat-square)](#-diller--konular)
[![Grades](https://img.shields.io/badge/Sınıf-Okul%20Öncesi%20--%202.Sınıf-009688?style=flat-square)](#-nasıl-oynanır)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

**Game ID:** `jungle_quest` · **Package:** `com.fmsstech.fmssgames.games.junglequest`  
**Yayın adları:** 🇹🇷 Orman Keşif Macerası · 🇬🇧 Jungle Quest · 🇹🇿 Safari ya Msituni · 🇸🇦 رحلة استكشاف الغابة

> ⚠️ `Jungle Dash` sadece iç çalışma adıydı — yayın adı değil. Acele/refleks oyunu çağrışımı yaptığı için bilinçli olarak kullanılmadı: Bu oyunda cevap asla zaman baskısı altında verilmez.

---

## 📸 İlk Bakış — Oyun Neye Benziyor?

### Sahne: 3 Çatal, 1 Orman Yolu

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_scene_fork_2.webp" width="250" alt="2 Yollu Çatal"/>
  <img src="src/main/res/drawable-nodpi/img_jq_scene_fork_3.webp" width="250" alt="3 Yollu Çatal"/>
  <img src="src/main/res/drawable-nodpi/img_jq_scene_fork_4.webp" width="250" alt="4 Yollu Çatal"/>
</p>
<p align="center"><em>2 / 3 / 4 geçitli çatallar — öğretmen ayarı: "Number of Paths" (2, 3, 4, Mixed)</em></p>

Her checkpoint bir **modüler sahne segmenti**. Açık dünya yok, fizik motoru yok — `FOREST_PATH`, `RIVER_CROSSING`, `STONE_GATE`, `TREE_BRIDGE`, `WATERFALL_PATH`, `RUINS_GATE`, `FLOWER_FIELD`, `CANOPY_TRAIL`, `CAVE_ENTRANCE`, `FINISH_CLEARING` gibi 10 segment tipi dönüşümlü olarak kullanılır, max 2 segment aynı anda ekranda.

### Jetpack Finali

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_jetpack.webp" width="220" alt="Jetpack"/>
</p>
<p align="center"><em>Tüm checkpoint'ler bitince kaşif jetpack ile havalanır — zigzag + dönüş efekti (Effects ayarı ile kapatılabilir)</em></p>

---

## 🎮 Oyun Nedir? Ne Yaptırır?

**Orman Keşif Macerası, ilkokul öncesi–2. sınıf için tasarlanmış bir öğrenme oyunu.** Hikaye: Bir kaşif orman patikasında ilerler. Her durakta ekranda bir görev belirir. Öğrenci doğru cevabı taşıyan **kapıyı / yolu / kartı** seçer.

- ✅ **Doğru cevap →** kapı yeşile döner, kısa bir "doğru" sesi, kaşif bir sonraki durağa yürür (400–650ms), puan +15 (ilk deneme)
- ❌ **Yanlış cevap →** kapı kırmızıya döner, kaşif **zarar görmez, geri gitmez, düşmez** — sadece "tekrar dene" ve ipucu, öğrenci aynı durakta tekrar dener (puan düşmez)
- 🕹️ **Asla endless runner değil:** Kaşif sadece doğru cevaptan sonra hareket eder. Zorluk hızı değiştirmez.

Bu tasarım özellikle **kaygısız öğrenme** için: Çocuk ceza almaz, hızla yargılanmaz, aynı soruda kalıp düşünmeye devam eder.

---

## 🕹️ Nasıl Oynanır? (5 Adım)

| Adım | Ne olur | Görsel ipucu |
|------|---------|--------------|
| **1** | Ekrandaki görevi oku | Üstteki `JungleQuestionBox` |
| **2** | Kaşif checkpoint'e varınca kapılara bak | 2–4 kapı, her biri bir cevap |
| **3** | Doğru cevabı taşıyan kapıya dokun | Tap = tek etkileşim, drag gerekmez |
| **4** | Yanlışsa ipucunu oku, tekrar dene | `Hint` bir yanlış şıkkı eler |
| **5** | Tüm durakları bitir, ormanı tamamla | Jetpack finali + sonuç ekranı |

> **Tek etkileşim = Tap.** Klavye (Tab/Enter), TalkBack, fare ve stylus da desteklenir. Tam oyun sadece dokunarak bitirilebilir.

---

## 🧠 Öğrenme Modları — 4 Motor Şekli, 9 Sunum Etiketi

Motor sadece 4 şekli bilir — `JungleGameMode` sadece etikettir:

| Motor Şekli | Ekranda Görünen Mod | Ne Yaptırır? | Örnek |
|-------------|---------------------|--------------|-------|
| **ChooseOne** | `CHOOSE_PATH`, `CHOOSE_IMAGE`, `CHOOSE_CATEGORY`, `FIND_MISSING_ITEM`, `MATCH_RESULT` | Tek doğru seç | "12 + 5 = ?" → 17 / 18 / 15 |
| **ChooseMany** | `COLLECT_MATCHING_ITEMS`, `BUILD_BRIDGE` | Birden fazla doğruyu topla | "Çift sayıları topla" → 2,4,7,8 |
| **Sequence** | `FOLLOW_SEQUENCE` | Sırayı takip et | 2 → 4 → 6 → 8 |
| **FindMismatch** | `FIND_MISMATCH` | Uymayanı bul | 🍎 🍎 🍌 🍎 → 🍌 |

V1'de hepsi canlı: `CHOOSE_PATH`/`CHOOSE_IMAGE`/`MATCH_RESULT`, `COLLECT_MATCHING_ITEMS`, `FOLLOW_SEQUENCE`, `FIND_MISMATCH` gerçek içeriklerle oynanır.

<p align="center">
  <img src="src/main/res/drawable/ic_jungle_quest_shape_circle.xml" width="80" alt="Circle"/>
  <img src="src/main/res/drawable/ic_jungle_quest_shape_square.xml" width="80" alt="Square"/>
  <img src="src/main/res/drawable/ic_jungle_quest_shape_triangle.xml" width="80" alt="Triangle"/>
  <em>Okul öncesi şekil görevlerinden: daire / kare / üçgen — flat renk, fotoğraf değil</em>
</p>

---

## 🌍 Diller & Konular

### 4 Dil — Gerçek Lokalizasyon, Makine Çevirisi Değil

| Dil | Yayın Adı | Kod | RTL? | İçerik |
|-----|-----------|-----|------|--------|
| 🇹🇷 Türkçe | Orman Keşif Macerası | `tr` | LTR | Math + Language — doğal TR kelimeler |
| 🇬🇧 English | Jungle Quest | `en` | LTR | Math + Language — doğal EN kelimeler |
| 🇹🇿 Kiswahili | Safari ya Msituni | `sw` | LTR | Math + Language — yerelleştirilmiş SW |
| 🇸🇦 العربية | رحلة استكشاف الغابة | `ar` | **RTL** | Math + Language — MSA Arapça, BiDi uyumlu |

> **Önemli:** Dil dersindeki "A ile başlayan kelimeyi seç" görevi her dilde farklı harfle sorulur (TR: A, EN: B, SW: M, AR: ب) — otomatik çeviri değil, her locale kendi pedagojisine göre yazar. Kelimeler `values-*/strings.xml` içinde `LocalizedText.Resource` ile tutulur, Android sistem dili otomatik seçer.

### Konular (Subjects)

- ✅ **Math** — sayılar, toplama/çıkarma, kesirler, sayı dizileri, tek/çift, karşılaştırma (8 challenge)
- ✅ **Language** — harf, kelime, kategori, görsel eşleştirme (3 challenge, 4 dile uyarlı)
- 🔜 **Science / Logic / General Knowledge** — mimaride hazır (`SubjectType` enum), ama V1'de içerik paketi yok = ayarlarda gösterilmez (olmayan şeyi vaat etmez)

### Sınıflar

`PRESCHOOL` · `GRADE_1` · `GRADE_2` — mimari `GRADE_5`’e kadar genişler, içerik yazıldıkça açılır.

---

## 👥 Solo & 1v1 — İki Kaşif, Aynı Orman

- **Solo:** Tek kaşif, kendi hızında.
- **1v1:** İki kaşif **bağımsız** ilerler — aynı karıştırılmış liste ama herkes kendi checkpoint'inde. Biri 3. duraktayken diğeri 5. durakta olabilir.
- **Kazanan:** çok doğru → az yanlış → çok checkpoint → beraberlik. **Hız tek başına kazandırmaz** — yavaş ama doğru öğrenci, hızlı ama yanlış öğrenciyi yener.

<p align="center">
  <img src="src/main/res/drawable/ic_jungle_quest_explorer.xml" width="100" alt="Kaşif Robotu"/>
</p>
<p align="center"><em>FMSS Keşif Robotu — geometrik, cinsiyetsiz, kültürsüz, IP taklidi değil — tüm oyunlarda kullanılabilir</em></p>

---

## 🦊 Maskotlar — 5 Karakter, 5 Duygu, 219 Kare Animasyon

Her hayvanın 4–5 animasyonu var: **Idle, Walk, Yes (doğru), No (yanlış), Dance (final)**. Her animasyon 6–10 kare.

#### Idle — Beklerken

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_bunny_idle_00.png" width="120" alt="Bunny Idle"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_cat_idle_00.png" width="120" alt="Cat Idle"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_fox_idle_00.png" width="120" alt="Fox Idle"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_lion_idle_00.png" width="120" alt="Lion Idle"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_panda_idle_00.png" width="120" alt="Panda Idle"/>
</p>
<p align="center"><em>Tavşan · Kedi · Tilki · Aslan · Panda — Idle</em></p>

#### Walk — Yürürken (checkpoint arası)

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_bunny_walk_00.png" width="120" alt="Bunny Walk"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_cat_walk_00.png" width="120" alt="Cat Walk"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_fox_walk_00.png" width="120" alt="Fox Walk"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_lion_walk_00.png" width="120" alt="Lion Walk"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_panda_walk_00.png" width="120" alt="Panda Walk"/>
</p>

#### Yes — Doğru Cevapta

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_bunny_yes_00.png" width="120" alt="Bunny Yes"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_cat_yes_00.png" width="120" alt="Cat Yes"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_fox_yes_00.png" width="120" alt="Fox Yes"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_lion_yes_00.png" width="120" alt="Lion Yes"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_panda_yes_00.png" width="120" alt="Panda Yes"/>
</p>

#### No — Yanlış Cevapta (ceza yok, sadece mimik)

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_bunny_no_00.png" width="120" alt="Bunny No"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_cat_no_00.png" width="120" alt="Cat No"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_fox_no_00.png" width="120" alt="Fox No"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_lion_no_00.png" width="120" alt="Lion No"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_panda_no_00.png" width="120" alt="Panda No"/>
</p>

#### Dance — Final Kutlaması

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_bunny_dance_00.png" width="120" alt="Bunny Dance"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_cat_dance_00.png" width="120" alt="Cat Dance"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_fox_dance_00.png" width="120" alt="Fox Dance"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_lion_dance_00.png" width="120" alt="Lion Dance"/>
  <img src="src/main/res/drawable-nodpi/img_jq_mascot_panda_dance_00.png" width="120" alt="Panda Dance"/>
</p>
<p align="center"><em>Her kare ayrı PNG — toplam 200+ kare, `JungleMascotFrames` ile otomatik oynatılır</em></p>

---

## 🌳 Orman Props — Sahneyi Dolduran Detaylar

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_prop_tree.png" width="120" alt="Tree"/>
  <img src="src/main/res/drawable-nodpi/img_jq_prop_tree_high.png" width="120" alt="High Tree"/>
  <img src="src/main/res/drawable-nodpi/img_jq_prop_plant.png" width="120" alt="Plant"/>
  <img src="src/main/res/drawable-nodpi/img_jq_prop_tent.png" width="140" alt="Tent"/>
  <img src="src/main/res/drawable-nodpi/img_jq_prop_bridge.png" width="140" alt="Bridge"/>
</p>
<p align="center"><em>Ağaç · Yüksek Ağaç · Bitki · Çadır · Köprü</em></p>

<p align="center">
  <img src="src/main/res/drawable-nodpi/img_jq_prop_stones.png" width="120" alt="Stones"/>
  <img src="src/main/res/drawable-nodpi/img_jq_prop_rocks_low.png" width="120" alt="Rocks"/>
  <img src="src/main/res/drawable-nodpi/img_jq_prop_patch_grass.png" width="120" alt="Grass"/>
  <img src="src/main/res/drawable-nodpi/img_jq_prop_patch_dirt.png" width="120" alt="Dirt"/>
  <img src="src/main/res/drawable-nodpi/img_jq_prop_flag.png" width="80" alt="Flag"/>
</p>
<p align="center"><em>Taşlar · Kayalar · Çim Yama · Toprak Yama · Bayrak — `JungleForestProp` ile normalize koordinat `0f..1f` üzerine yerleştirilir</em></p>

---

## 🎨 Gökyüzü & Işık

| Gündüz | Sabah | Gece | Alien | Uzay |
|--------|-------|------|-------|------|
| <img src="src/main/res/drawable-nodpi/img_jq_sky_day.webp" width="140"/> | <img src="src/main/res/drawable-nodpi/img_jq_sky_morning.webp" width="140"/> | <img src="src/main/res/drawable-nodpi/img_jq_sky_night.webp" width="140"/> | <img src="src/main/res/drawable-nodpi/img_jq_sky_alien.webp" width="140"/> | <img src="src/main/res/drawable-nodpi/img_jq_sky_space.webp" width="140"/> |

`JungleSkybox` ve `JungleSunGrade` ile segment başına dinamik gökyüzü.

---

## ⚙️ Öğretmen Ayarları

| Ayar | Seçenekler | Varsayılan |
|------|------------|------------|
| **Subject** | Math, Language, Mixed | Math |
| **Players** | Solo, 1v1 | Solo |
| **Difficulty** | Easy, Medium, Hard | Easy |
| **Number of Paths** | 2, 3, 4, Mixed | 3 |
| **Checkpoints** | 5, 10, 15 | 5 |
| **Time Limit** | No limit, 60/90/120/180s | No limit |
| **Effects** | on/off | on |
| **Allow Hints** | on/off | on |

- **Zorluk = içerik zorlaşır, hız değil.** Kolay = 2 seçenek, basit distractor; Zor = 3–4 seçenek, semantik yakın distractor.
- **Static Checkpoints** erişilebilirlik modu: Animasyon tamamen kapanır, doğru cevapta direkt sonraki checkpoint — hareketli sahne olmadan tüm oyun bitirilebilir.

---

## ♿ Erişilebilirlik — Her Çocuk İçin

- **Static Checkpoints:** Parallax, yürüyüş, yaprak animasyonu kapalı → tüm oyun kart seçerek biter
- **TalkBack:** Her kapı içeriğini söyler ("15", "Üçgen") — asla "soldaki kapı" demez; doğru/yanlış ekiyle okur
- **Touch target:** min 120dp (proje minimumu 48/96dp’nin üstünde)
- **Reduced motion:** 150ms geçiş, `snap()` ile easing yok
- **Renk tek başına anlam taşımaz:** ikon + metin birlikte
- **Ses kapalıyken tam oynanır**

### Arapça RTL — En Kritik Kural

Dış UI (başlık, ayarlar, tutorial, sonuç) aynalanır — ama **orman alanı asla aynalanmaz**. `JungleLaneId`, `JungleWorldPoint`, route, kapı sırası, 1v1 saha sahipliği hep `LayoutDirection.Ltr`’de sabit. Doğruluk hep `correctOptionId` ile, konumla değil.

---

## 🛡️ Çocuk Güvenliği

- Ölüm, düşme, tuzak, diken, ateş, kan, şiddet **yok**
- Yanlış cevap = kısa uyarı rengi + "tekrar dene", kaşif aynı yerde kalır
- Hayvanlar sadece dekor (kuş/kelebek/kurbağa) — saldırmaz, kovalanmaz
- FMSS robot kaşif: geometrik, cinsiyetsiz, kültürel işaret yok, IP taklidi değil

---

## 🔧 Teknik Bakış (Geliştiriciler için)

<details>
<summary><b>Mimariyi aç — Engine, World, Content, Domain/Render ayrımı</b></summary>

- **Engine (`engine/`):** Saf Kotlin, Android/Compose bağımlılığı yok. `JungleQuestEngine.evaluate()` sadece ID üzerinden doğru/yanlış verir — Composable içinde karar verilmez.
- **World (`world/`):** `JungleWorldPoint(x,y: 0f..1f)` normalize; `JungleLaneId` sadece görsel yerleşim; `JungleSegmentLibrary` modüler sahne; pathfinding yok, predefined `JungleRoutePath`.
- **Content (`content/`):** Kotlin’de yazılır (`JungleContentLibrary` + 8 provider, Hilt multibound), JSON değil — compile-time tip güvenli. `JungleContentValidator` bozuk paketi crash etmeden eler.
- **Domain vs Render:** `JungleQuestViewModel.StateFlow` sadece domain (phase, checkpoint, skor, evaluation); yürüme/parallax/yaprak `animateFloatAsState` ile sadece `JungleGameField.kt`’de, ViewModel’e emit edilmez — 60 FPS için kritik.
- **Storage:** `DataStore<Preferences>` `jungle_quest.*` key’leri — sadece son öğretmen ayarı, öğrenci verisi yok, Room yok.

```
model/          // JungleChallenge (ChooseOne/ChooseMany/Sequence/FindMismatch), JungleOption, Explorer, Fraction
world/          // JungleWorldPoint, JungleSegmentDefinition, JungleRoutePath
content/        // JungleContentLibrary, 4 dil × 2 konu provider, Validator
engine/         // DefaultJungleQuestEngine, ChallengeEvaluator, ScoreCalculator
configuration/  // JungleQuestConfiguration, SettingsMapper, DataStore
presentation/   // JungleQuestViewModel (MVI), JungleQuestPhase/State/Action/Effect
ui/             // JungleQuestScreen/Route, CharacterSelect, Tutorial, Result
ui/components/  // JungleGameField (Ltr sabit), JungleAnswerCard, FeedbackOverlay, ProgressHeader...
```

</details>

### Skorlama

| Olay | Puan |
|------|------|
| İlk denemede doğru | +15 |
| İkinci denemede doğru | +10 |
| Sonraki doğru | +5 |
| Checkpoint tamamlama | +20 |
| Yanlış | 0 (eksi yok) |

Detay: `engine/ScoreCalculator.kt`

---

## 📦 Kurulum — Standalone Mirror

Bu repo `edd-mobile-games` monoreposundaki `:games:jungle-quest` modülünün **standalone mirror’ıdır** — GitHub’da tanıtım/portföy için. Ana kaynak monorepo’da `games/jungle-quest/README.md` teknik README olarak kalır; burası vitrin.

### Monorepo içinde çalıştırma (önerilen)

```bash
git clone https://bitbucket.org/fmsstech/edd-mobile-games.git
cd edd-mobile-games
./gradlew :games:jungle-quest:assembleDebug
./gradlew :games:jungle-quest:lint
```

`settings.gradle.kts` zaten `include(":games:jungle-quest")` içerir, `app` modülü `implementation(project(":games:jungle-quest"))` ile bağlıdır.

### Bu standalone repo’yu inceleme

```bash
git clone https://github.com/furkhangul/Jungle-Quest.git
# Bu repo sadece jungle-quest modülünü içerir — tek başına APK üretmez,
# monorepo bağlamında bir Android modülüdür.
# İçeriği inceleyin: src/main/java/.../junglequest/
```

Proje yapısı:

```
.
├── src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/fmsstech/fmssgames/games/junglequest/
│   │   ├── JungleQuestGamePlugin.kt
│   │   ├── audio/ configuration/ content/ di/ engine/ model/
│   │   ├── presentation/ preview/ ui/ world/
│   └── res/
│       ├── drawable/              # 5 vektör (explorer, shapes)
│       ├── drawable-nodpi/        # 219 görsel (mascot 200+ kare + props + sky + scene + jetpack)
│       ├── raw/                   # 6 ses (correct, wrong, win, click, flight, music)
│       └── values*/strings.xml    # 4 dil (en, tr, sw, ar)
├── build.gradle.kts
├── jungle_quest_steps.md          # Geliştirme planı (859 satır, PDF’e dayalı)
└── MANUAL_TEST_CHECKLIST.md
```

---

## 📄 Lisans & Varlıklar

- Kod: [MIT](LICENSE) © 2026 Furkan
- Varlıklar (asset) `games/jungle-quest` bölümü ana repoda `docs/licenses/ASSET_LICENSES.md`’de listelidir — tüm görseller FMSS’e özgü / ticari lisanslı / açık kaynak kayıtlı.
- Sesler: `jungle_quest_correct.wav`, `jungle_quest_wrong.mp3`, `jungle_quest_win.wav`, `jungle_quest_click.wav`, `jungle_quest_flight.mp3`, `jungle_quest_music.mp3` — Effects ayarıyla kapatılabilir.

---

## 🔗 Bağlantılar

- **Ana Monorepo:** `edd-mobile-games` (Bitbucket, private) — tüm oyunlar, `core:*`, `feature:*`, `app`
- **Teknik README (ana dosya):** `games/jungle-quest/README.md` — kapsamlı mimari dokümantasyon (bu vitrin README’si değil, teknik referans)
- **Geliştirme Planı:** `jungle_quest_steps.md` — 30 adımlık PDF’e dayalı plan
- **Manuel Test:** `MANUAL_TEST_CHECKLIST.md` — 40+ edge-case

---

<p align="center"><b>🌿 Ormanı keşfet, soruyu çöz, bir sonraki patikaya geç — öğrenme hiç bu kadar maceralı olmamıştı.</b></p>
<p align="center"><em>Made for smart boards · 1920×1080 & 4K uyumlu · TalkBack & klavye destekli · 4 dilde</em></p>
