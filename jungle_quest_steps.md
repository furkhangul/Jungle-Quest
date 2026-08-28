# Orman Keşif Macerası / Jungle Quest — Geliştirme Planı (steps-JungleQuest.md)

> Kaynak: `EDD-Jungle Quest_ Educational Adventure Game Design and Analysis-100826-133715.pdf`
> Referans: `PROJECT_BASE_GUIDE.md`, `guideline.md`, `docs/architecture/*`
> Emsal modül (mimari örnek olarak incelenmeli): `games/category-flow`, `games/body-builder`
> Branch: `games/Jungle-Dash`

Bu doküman, PDF'teki ürün/UX/eğitim/teknik analizin FMSS Games mimarisine uygun
şekilde uygulanması için sıralı bir geliştirme planıdır. AI assistant veya
developer bu adımları **sırayla ve tamamlayarak** ilerletmelidir. Her adımın
sonunda "Kabul kriteri" karşılanmadan bir sonraki adıma geçilmemelidir.

**Kesin kural (bu görev için):** Geliştirme yalnızca `games/jungle-quest`
modülü altında yapılacaktır. `app`, `core/*`, `feature/*` dosyalarına
dokunulmayacaktır. Böyle bir ihtiyaç doğarsa `guideline.md`'deki **Ortak Modül
Değişiklik Protokolü** çıktısı önce verilmeli, koda geçilmemelidir.

---

## 0. Kimlik Bilgileri (sabit — değiştirilemez)

| Alan | Değer |
|---|---|
| Gradle modülü | `:games:jungle-quest` |
| Namespace | `com.fmsstech.fmssgames.games.junglequest` |
| Game ID | `jungle_quest` |
| Yayın adı (TR) | Orman Keşif Macerası |
| Yayın adı (EN) | Jungle Quest |
| Yayın adı (SW) | Safari ya Msituni |
| Yayın adı (AR) | رحلة استكشاف الغابة |
| Çalışma adı (yalnızca branch/iç iletişim — production'da KULLANILMAZ) | Jungle Dash |
| Oyuncu modu | Solo ve 1v1 |
| Grade (V1) | PRESCHOOL – GRADE_5 (GRADE_6-8 altyapısı genişletilebilir, gerçek içerik yoksa metadata'da desteklenmiş gösterilmez) |
| Süre | 4–8 dakika |

`Jungle Dash` hiçbir yerde production string/UI/metadata olarak kullanılmayacak
(arcade/refleks oyunu çağrışımı — PDF §1, ürünün eğitim kimliğiyle çelişir).

---

## 1. Ön Okuma (kod yazmadan önce zorunlu)

- [ ] `PROJECT_BASE_GUIDE.md`
- [ ] `guideline.md`
- [ ] `docs/architecture/game-plugin-contract.md`
- [ ] `docs/architecture/new-game-checklist.md`
- [ ] `docs/architecture/game-module-guideline.md`
- [ ] `docs/architecture/localization-guideline.md`
- [ ] `docs/architecture/accessibility-guideline.md`
- [ ] `docs/architecture/large-screen-guideline.md`
- [ ] `docs/architecture/design-system-mapping.md`
- [ ] `games/category-flow/` — content pack + engine + RTL deseni (emsal)
- [ ] `games/body-builder/` — normalize koordinat + accessibility static mode + çok dilli content pack deseni (emsal, en yakın mimari benzer)
- [ ] Bu görevle verilen Jungle Quest analiz dokümanının tamamı (92 madde)

**Kabul kriteri:** Module dependency kuralları, GamePlugin sözleşmesi, string
resource zorunluluğu ve bu dokümanın §12'sindeki kritik mimari kararlar net
anlaşılmış olmalı.

---

## 2. Kapsam Sınırlaması (Definition of Scope)

### V1 Dahil
- `:games:jungle-quest` bağımsız modülü
- Diller: Türkçe, İngilizce, Kiswahili, Arapça (tam RTL + BiDi)
- Grade: `PRESCHOOL, GRADE_1, GRADE_2, GRADE_3, GRADE_4, GRADE_5`
- Subject (domain): Math, Language, Science, Logic, General Knowledge — **jungle
  yalnızca görsel temadır**, engine subject-agnostic olmalıdır
- Oyuncu modu: `SOLO`, `ONE_VS_ONE`
- Oyun modları (challenge tipleri):
  `CHOOSE_PATH, CHOOSE_IMAGE, CHOOSE_CATEGORY, FOLLOW_SEQUENCE,
  FIND_MISSING_ITEM, MATCH_RESULT, FIND_MISMATCH, COLLECT_MATCHING_ITEMS,
  BUILD_BRIDGE`
- Tap birincil etkileşim; keyboard + TalkBack + mouse + stylus desteği
- Offline içerik paketleri: `assets/jungle-quest/{en,tr,sw,ar}/{math,language,science,logic}`
- Modüler jungle sahne segmentleri (open-world değil)
- `JungleAccessibilityMode`: `ANIMATED_TRAIL, REDUCED_MOTION_TRAIL, STATIC_CHECKPOINTS`
- DataStore tercihleri (`jungle_quest.` prefix)
- Asset lisans kaydı (`docs/licenses/ASSET_LICENSES.md`)
- Modern FMSS Games görsel kimliği ("Keşif Laboratuvarı + Orman" teması)

### V1 Dahil Değil (kesin yasak)
- Open-world harita, gerçek zamanlı fizik, pathfinding algoritması, collision engine
- 2D platform fiziği, endless runner / refleks mekaniği
- Karakter ölümü, "Game Over — öldün" dili, düşme/uçurum, ateş tuzağı, sivri diken
- Hayvan saldırısı, kovalamaca, kafes, yaralanma — hayvanlar yalnızca dekoratif
- Şiddet, kan, silah, korku atmosferi, karanlık/tehditkâr orman
- Kamera, mikrofon, GPS
- Online multiplayer, backend, öğrenci hesabı, leaderboard, network
- Room (yalnızca DataStore)
- Runtime AI içerik üretimi
- Unit test veya unit test dependency (proje baseline kuralı)
- `games:*` başka herhangi bir oyun modülüne bağımlılık
- V2 modları: `TEAM_COOP, ONE_VS_ONE_RELAY, MEMORY_TRAIL, TRUE_FALSE_TRAIL, CUSTOM_TEACHER_PACK, OPEN_EXPLORATION`

**Kabul kriteri:** Kapsam dışı hiçbir öğe koda, içerik paketine veya asset'e
girmemiş olmalı.

---

## 3. Modül İskeleti Oluşturma

- [ ] `./scripts/create_game_module.sh --name JungleQuest --id jungle_quest --package com.fmsstech.fmssgames.games.junglequest` çalıştır
- [ ] `settings.gradle.kts` içinde `include(":games:jungle-quest")` doğrula
- [ ] `app/build.gradle.kts` içinde `implementation(project(":games:jungle-quest"))` doğrula
- [ ] Gradle sync / `./gradlew :games:jungle-quest:assembleDebug` hatasız

**Kabul kriteri:** Boş modül derleniyor, `GamePluginModule` setine henüz
eklenmemiş ama yapı hazır.

---

## 4. Domain Model Katmanı (`model/`)

- [ ] `JungleLaneId.kt` — `@JvmInline value class JungleLaneId(val value: String)` — **asla `enum LEFT/RIGHT` değil** (PDF §31, §62 — RTL için kritik)
- [ ] `JungleAnswerContent.kt` — sealed interface: `Text(LocalizedText), Number(Long), Expression(EducationalExpression), FractionValue(Fraction), Image(conceptId, ImageAsset), IconAndText(ImageAsset, LocalizedText)`
- [ ] `JungleChallenge.kt` — sealed interface, tüm alt tipler `id: String`, `supportedGrades: Set<GradeLevel>` taşır:
  - `ChooseOne(prompt, options: List<JungleOption>, correctOptionId: String)`
  - `ChooseMany(prompt, options, correctOptionIds: Set<String>)`
  - `Sequence(prompt, options, expectedOrder: List<String>)`
  - `FindMismatch(prompt, options, mismatchOptionId: String)`
- [ ] `JungleOption.kt` — id + `JungleAnswerContent` + accessibility label
- [ ] `JungleCheckpoint.kt` — `id, segment: JungleSegmentDefinition, challenge: JungleChallenge, answerTargets: List<JungleAnswerTarget>, completionState: JungleCheckpointState`
- [ ] `JungleCheckpointState.kt` — `LOCKED, PREPARING, ACTIVE, ANSWERED_CORRECTLY, SHOWING_FEEDBACK, COMPLETED`
- [ ] `JungleAnswerTarget.kt` — `id, content: JungleAnswerContent, laneId: JungleLaneId, state: JungleAnswerTargetState, accessibilityLabel: LocalizedText`
- [ ] `JungleAnswerTargetState.kt` — `IDLE, HOVERED, FOCUSED, SELECTED, CORRECT, INCORRECT, DISABLED`
- [ ] `JungleChallengeProgress.kt` — o anki challenge için seçilen target id seti
- [ ] `JungleSequenceProgress.kt` — sıralı görev ilerleme durumu
- [ ] `JunglePlayerState.kt` — 1v1 oyuncu skor/checkpoint durumu
- [ ] `JungleEvaluation.kt` — engine değerlendirme sonucu (doğru/yanlış + sebep)
- [ ] `JungleQuestResult.kt` — maç/oturum sonucu
- [ ] `ExplorerDefinition.kt` — `data class ExplorerDefinition(val id: String, val displayName: LocalizedText?, val artwork: ExplorerArtwork, val accessibilityLabel: LocalizedText)`
- [ ] `ArithmeticExpression.kt` — `data class ArithmeticExpression(val first: Long, val operator: ArithmeticOperator, val second: Long)`
- [ ] `Fraction.kt` — `data class Fraction(val numerator: Int, val denominator: Int)` — **Float/Double kullanılmaz**, `denominator > 0` kuralı zorunlu
- [ ] `JungleAccessibilityMode.kt` — `ANIMATED_TRAIL, REDUCED_MOTION_TRAIL, STATIC_CHECKPOINTS`
- [ ] `JungleInputLock.kt` — `data class JungleInputLock(val isLocked: Boolean, val reason: JungleInputLockReason)`
- [ ] `JungleInputLockReason.kt` — `NONE, CHECKING, FEEDBACK, ROUTE_ANIMATION, PAUSED, COMPLETED`
- [ ] `JunglePointerOwner.kt` — `data class JunglePointerOwner(val pointerId: Long, val playerId: PlayerId, val startBounds: NormalizedRect)`

**Kritik kural:** Hiçbir modelde `correctLane`, `leftCorrect`, `rightCorrect`,
`leftAnswer`, `rightAnswer` gibi konum tabanlı doğruluk alanı bulunmaz.
Doğruluk her zaman `correctOptionId` / `correctTargetId` / `Set<String>
correctTargetIds` üzerinden ID bazlıdır (PDF §62, §92 "KULLANMA/KULLAN" listesi).

**Kabul kriteri:** `grep -rn "correctLane\|leftCorrect\|rightCorrect\|leftAnswer\|rightAnswer" games/jungle-quest/src` boş sonuç döner.

---

## 5. World Katmanı (`world/`) — Compose'dan bağımsız

- [ ] `JungleWorldPoint.kt` — `data class JungleWorldPoint(val x: Float, val y: Float)` — **0f..1f normalize**, piksel değeri hiçbir yerde saklanmaz
- [ ] `JungleSegmentType.kt` — enum: `FOREST_PATH, RIVER_CROSSING, STONE_GATE, TREE_BRIDGE, WATERFALL_PATH, RUINS_GATE, FLOWER_FIELD, CANOPY_TRAIL, CAVE_ENTRANCE, FINISH_CLEARING`
- [ ] `JungleSegmentDefinition.kt` — segment'in visual background, route anchors, answer target anchors, explorer start/finish bilgisini taşır
- [ ] `JungleRoutePath.kt` — `data class JungleRoutePath(val id: String, val points: List<JungleWorldPoint>, val targetLaneId: JungleLaneId)` — **predefined path**, pathfinding algoritması YOK
- [ ] `JungleSceneController.kt` — hangi segment(ler) aktif, en fazla 2 segment aynı anda görünür (performans limiti)
- [ ] `JungleRenderState.kt` — yalnızca UI katmanında tutulan **render state** (karakter path progress `0f..1f`, parallax offset, hover, leaf animasyon fazı) — bu state **ViewModel'e asla gönderilmez** (bkz. §12)

**Kabul kriteri:** V1'de open-world harita, collision engine, 2D platform
fiziği veya gerçek pathfinding **yok**; karakter yalnızca `JungleRoutePath`
üzerinde `0f..1f` progress ile animasyonla ilerliyor.

---

## 6. Content Katmanı (`content/`)

- [ ] `JungleContentPack.kt` — `data class JungleContentPack(val id: String, val version: Int, val language: LanguageCode, val subject: SubjectType, val supportedGrades: Set<GradeLevel>, val supportedModes: Set<JungleGameMode>, val challenges: List<JungleChallengeDefinition>)`
- [ ] `JungleContentProvider.kt` — arayüz
- [ ] `JungleContentRegistry.kt`
- [ ] `JungleContentLoader.kt` — `assets/jungle-quest/{en,tr,sw,ar}/{math,language,science,logic}/*.json` okur
- [ ] `JungleContentValidator.kt` — aşağıdaki tüm kontrolleri yapar, geçersiz
      kaydı **atlayıp** log üretir, tek bozuk kayıt uygulamayı çökertmez:
  - Duplicate pack/challenge/option/target/checkpoint ID
  - Boş challenge / boş option listesi
  - Correct option yok veya görünür değil
  - Mode desteklemiyorsa birden fazla correct option
  - Çoklu seçimde boş doğru set; sequence boş veya duplicate item
  - Mismatch option bulunamaması
  - Grade / subject uyumsuz challenge
  - Option sayısı 2–4 aralığı dışında
  - Çok uzun cevap metni; çok küçük touch target
  - **Matematik sonucu yanlış** (challenge JSON'da `answer` yanlış tanımlıysa yakalanmalı)
  - Fraction denominator sıfır
  - Yanlış locale içeriği (dil challenge'ı başka dile ait terim taşıyorsa)
  - Eksik EN/TR/SW/AR string, eksik accessibility label, eksik/lisanssız artwork
  - Korkutucu hayvan asset'i, şiddet içeren animasyon
  - **RTL nedeniyle route coordinate değişmesi** (position-dependent correctness anti-pattern)
  - Arapça BiDi hatası
  - 1v1 taraflarının dengesizliği (option count, correct count farkı)
  - Route point `0f..1f` dışında; boş lane ID

**Kabul kriteri:** Kasıtlı olarak bozuk bir test content pack'i ile validator
çalıştırıldığında uygulama çökmeden hatayı loglayıp geçersiz kaydı dışlıyor.

---

## 7. Engine Katmanı (`engine/`) — Android/Compose'dan tamamen bağımsız

- [ ] `JungleQuestEngine.kt` — arayüz:
  ```kotlin
  interface JungleQuestEngine {
      fun createSession(configuration: JungleQuestConfiguration): JungleQuestSession
      fun evaluate(challenge: JungleChallenge, progress: JungleChallengeProgress): JungleEvaluation
      fun isCheckpointComplete(challenge: JungleChallenge, progress: JungleChallengeProgress): Boolean
      fun calculateScore(evaluation: JungleEvaluation, attempts: Int, responseTimeMillis: Long): ScoreResult
  }
  ```
- [ ] `DefaultJungleQuestEngine.kt`
- [ ] `JungleChallengeEvaluator.kt` — merkezi genel matching engine; ders bazlı
      dağınık `if (subject == MATH) { ... }` mantığı **yazılmaz** (PDF §3)
- [ ] `JungleSequenceEvaluator.kt` — `FOLLOW_SEQUENCE` için sıra doğrulama
- [ ] `JungleSessionBuilder.kt`
- [ ] `JungleSpawnPolicy.kt` — checkpoint/segment seçim politikası, tekrar önleme
- [ ] `ScoreCalculator.kt` — puanlama tablosu (PDF §76):

| Olay | Puan |
|---|---|
| İlk denemede doğru | +15 |
| İkinci denemede doğru | +10 |
| Sonraki doğru | +5 |
| 3 doğru seri | +5 |
| 5 doğru seri | +10 |
| Sıralı görev hatasız | +15 |
| Çoklu hedef tamamlama | +15 |
| Köprüyü doğru kurma | +20 |
| Tur/checkpoint tamamlama | +20 |
| Yanlış cevap | 0 (puan düşürülmez) |
| Hız bonusu | maksimum +3 |

Yeni kavram öğretiminde (`hintLevel` yüksek / ilk kez görülen içerik):
`speedBonus = disabled`.

**Kural:** Engine; Compose sınıflarına, Android `Context`'e, jungle artwork'e,
ekran koordinatına, RTL'e bağlı olmamalı; lokalize string üretmemeli.
Doğru/yanlış kararını yalnızca engine verir — Composable içinde bu karar
verilmez (PDF §34, §52, §92 "ENGINE" ve "MATEMATİK" bölümleri).

**Kabul kriteri:** `engine/` paketi saf Kotlin; `grep -rn "android\.\|androidx\." games/jungle-quest/src/main/java/.../engine` boş sonuç döner.

---

## 8. Configuration Katmanı (`configuration/`)

- [ ] `JungleQuestConfiguration.kt` — mod, subject, content pack, oyuncu modu
      (SOLO/1v1), zorluk, seçenek sayısı (2/3/4), checkpoint sayısı (5/10/15),
      süre (süresiz/60/90/120/180 sn), checkpoint hareketi (statik/yavaş
      geçiş/normal geçiş — **varsayılan: yavaş geçiş**), reduced motion
      override, açıklama modu (her sorudan sonra/yalnızca yanlışta/kapalı),
      sesli görev, ses efekti, ortam sesi, ipucu
- [ ] `JungleQuestSettingsMapper.kt` — `GameLaunchConfiguration` ↔ domain config dönüşümü; geçersiz değerde default'a düş, hata fırlatma

Zorluk presetleri (PDF §46, §1010-1037):

| | Kolay | Orta | Zor |
|---|---|---|---|
| Seçenek | 2 | 3 | 3–4 |
| Distractor | Basit | Yakın | Semantik olarak yakın |
| Prompt | Kısa | Daha uzun | Grade'e uygun çok adımlı |
| Görev | Tek doğru | Çoklu doğru başlangıcı | Sıralı / çoklu doğru |
| Süre | Yok | Normal | Normal |
| Checkpoint hareketi | Tam durur | Yavaş geçiş | Normal hareket |
| İpucu | Açık/güçlü | Sınırlı | Az |

**Kural:** Zorluk asla "karakteri daha hızlı koşturmak" olarak tanımlanmaz
(PDF §46 kapanışı, §1038).

**Kabul kriteri:** `GameMetadata.settings` yalnızca gerçekten kullanılan
ayarları içerir; her ayarın makul bir default değeri var.

---

## 9. Presentation Katmanı — MVI (`presentation/`)

- [ ] `JungleQuestPhase.kt` — sealed interface:
  `Initializing, Tutorial, Countdown, PreparingCheckpoint, MovingToCheckpoint,
  PresentingPrompt, AwaitingInput, CheckingAnswer, ShowingFeedback,
  TraversingSelectedRoute, TransitioningSegment, Paused, Completed,
  Error(reason: JungleQuestError)`
- [ ] `JungleQuestGameState.kt` — immutable data class: `phase, configuration,
      session, currentCheckpoint, checkpointIndex, selectedTargetIds,
      sequenceProgress, playerOne, playerTwo, attempts, score, correctCount,
      wrongCount, streak, bestStreak, remainingMillis, feedback, result`
- [ ] `JungleQuestAction.kt` — sealed interface: `Initialize,
      TutorialCompleted, CountdownCompleted, ArrivedAtCheckpoint,
      PromptPresentationCompleted, TargetSelected(targetId, playerId?),
      TargetToggled(targetId, playerId?), SequenceTargetSelected(targetId,
      playerId?), SubmitSelection, FeedbackCompleted,
      RouteTraversalCompleted, NextCheckpoint, PauseRequested, Resume,
      RestartRequested, ExitRequested, ConfirmExit`
- [ ] `JungleQuestEffect.kt` — sealed interface: `PlaySound(sound),
      PlayPromptAudio(audio), Announce(text), StartRouteAnimation(routeId),
      RequestExitConfirmation, ExitGame`
- [ ] `JungleQuestViewModel.kt`
  - Business logic ViewModel içinde, Composable içinde değil
  - Yalnızca **domain state** ViewModel'e girer (bkz. §12) — frame bazlı
    render state asla `StateFlow` ile emit edilmez
  - `collectAsStateWithLifecycle()` ile tüketilecek `StateFlow`
  - `onCleared()`'da `engine.cancel()` + `audioPlayer.release()`
  - Activity/Context/NavController/Composable referansı tutulmaz
  - `GlobalScope` kullanılmaz, global mutable state kullanılmaz

**Kabul kriteri:** UI state tamamen immutable, navigation yalnızca lambda
callback'lerle yapılıyor, ViewModel Android framework sınıflarına bağımlı
değil (Context hariç yalnızca gerekiyorsa Hilt `@ApplicationContext`).

---

## 10. UI Katmanı (`ui/` + `ui/components/`)

- [ ] `JungleQuestRoute.kt`, `JungleQuestScreen.kt`
- [ ] `JungleQuestSoloScreen.kt`, `JungleQuestVersusScreen.kt` (1v1 — bkz. §24)
- [ ] `JungleQuestTutorialScreen.kt`
- [ ] `JungleQuestResultScreen.kt`
- [ ] `components/JungleGameField.kt` — oyun alanı kökü; gerektiğinde `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)` ile sabitlenir (bkz. §12)
- [ ] `components/JungleScene.kt` — 3–4 katmanlı parallax (sky/far trees/middle vegetation/near plants/path/foreground leaves — max 3-4 aktif hareket katmanı)
- [ ] `components/JungleExplorer.kt` — FMSS Keşif Robotu (bkz. §13)
- [ ] `components/JunglePathGate.kt` — geçit/answer target composable'ı
- [ ] `components/JungleAnswerCard.kt` — CHOOSE_IMAGE/CHOOSE_CATEGORY/BUILD_BRIDGE kartları
- [ ] `components/JungleTaskHeader.kt` — prompt gösterimi (`ArithmeticExpressionView`/`FractionLabel`/`LocalizedNumberLabel` kullanır — bkz. §12 BiDi kuralı)
- [ ] `components/JungleBridge.kt` — `BUILD_BRIDGE` modu için köprü kartları
- [ ] `components/PlayerScorePanel.kt` — 1v1 skor paneli
- [ ] `components/FeedbackOverlay.kt` — doğru/yanlış/ipucu overlay
- [ ] `components/PausePanel.kt`
- [ ] `preview/JungleQuestPreviewData.kt` (yalnızca `@Preview` amaçlı, **Hilt production graph'a eklenmez**)

### Layout
- Adaptive: `BoxWithConstraints` / `WindowSizeClass`
- 1920×1080: 2–4 büyük geçit, 500–700dp game field yüksekliği
- Max content width 1320dp, 4K'da içerik double-size yerine max width'te kalır
- `GridCells.Adaptive` kullanılır, `GridCells.Fixed` kullanılmaz
- Ana oyun alanında scroll kullanılmaz; horizontal scroll yasak

**Kabul kriteri:** Tasarım tokenleri yalnızca `FMSSGamesTheme` üzerinden
kullanılıyor; raw `Color(0xFF...)`, raw dp magic number yok.

---

## 11. Etkileşim Modeli

### Tap (birincil — V1 zorunlu ana etkileşim, PDF §37, §92 "TOUCH")
- Öğrenci doğrudan geçide/hedefe dokunur.
- `CHOOSE_ONE`: ilk geçerli seçim challenge'ı kilitler; double tap ikinci bir
  evaluation üretmez.
- `CHOOSE_MANY`: farklı target'lar multi-touch ile seçilebilir; aynı target
  aynı anda iki kez toggle edilmez.
- Feedback ve route animasyonu sırasında input kilitli (`JungleInputLock`).

### Drag (opsiyonel — bazı modlarda cevap kartı sürüklenebilir)
Ana zorunlu etkileşim **olamaz** — yalnızca ek seçenek.

### Keyboard
`Tab` → seçenekler · Ok tuşları → focus hareketi · `Enter`/`Space` → seç ·
`Escape` → pause.

### TalkBack
Her geçit ayrı accessibility node'dur. Semantics **içerik bazlı** kurulur
("İkinci seçenek, 24"), **konum bazlı değil** ("soldaki kapı" YASAK — bkz. §12).

### Mouse / Stylus
Hover, click, büyük target desteklenir. Stylus pressure'a bağlı gameplay yok.

### Multi-touch (PDF §70)
Solo modda iki öğrenci yanlışlıkla aynı anda dokunabilir — `CHOOSE_ONE`'da ilk
geçerli seçim kazanır, ikinci eşzamanlı event yok sayılır.

**Kabul kriteri:** Drag hiç kullanılmadan yalnızca tap ile oyun tamamen
oynanabiliyor.

---

## 12. En Kritik İki Mimari Karar (bu modülün kalbi)

> PDF §92 kapanışı ve §49 sonu: bu oyunun mimarisinde iki karar diğer her
> şeyden önce gelir.

### 12.1 — Lane / RTL Ayrımı

Domain içinde **asla** ekran konumuna dayalı doğruluk kullanılmaz:

- ❌ `correctLane = LEFT`
- ❌ `leftCorrect`, `rightCorrect`, `leftAnswer`, `rightAnswer`
- ✅ `correctOptionId`, `correctTargetId`, `Set<String> correctTargetIds`

`JungleLaneId` yalnızca **presentation/placement** amaçlıdır
(`JungleLaneId("lane_0")`, `"lane_1")`, `"lane_2")` gibi stabil string ID'ler) —
domain doğruluk mantığının bir parçası değildir.

**Arapça RTL kuralı:** Dış UI RTL olur (header, prompt, hint, feedback,
settings, pause, result, dialog, tutorial — `start`/`end` kullan, `left`/
`right` padding kullanma). Ancak jungle world fiziksel bir koordinat
alanıdır ve RTL nedeniyle **aynalanmaz**:
world X/Y, lane ID, target ID, route path, checkpoint coordinate, character
path, background parallax yönü, hit-test alanı, bridge slot koordinatı, 1v1
player ownership, answer correctness.

Gerekirse oyun alanı sabitlenir:
```kotlin
CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    JungleGameField(...)
}
```

**BiDi matematik:** Arapça prompt içinde ham string birleştirme yasak
(`"6×4"` gibi). `ArithmeticExpressionView(...)`, `FractionLabel(...)`,
`LocalizedNumberLabel(...)` kullanılır.

### 12.2 — Frame Bazlı State Ayrımı (performans)

**Yanlış:** her frame → ViewModel update → StateFlow emit → tüm ekran recomposition.

**Doğru:**

| ViewModel / Domain state | UI / Render state (composable-local) |
|---|---|
| Challenge, checkpoint, doğru cevap | Karakter animasyon progress |
| Skor, tur, oyuncu, completion | Background parallax |
| Phase, session, result | Leaf animasyonu, hover, pointer |
| | Route animasyonu, success transition |

Frame bazlı görsel state **ViewModel'e asla gönderilmez**.

**Kabul kriteri (§12.1):** `grep -rn "correctLane\|leftCorrect\|rightCorrect" games/jungle-quest/src` boş; Arapça RTL modda dış panel aynalanır ama jungle world/route/target ID/1v1 ownership sabit kalır — manuel test ile doğrulanmalı.
**Kabul kriteri (§12.2):** Karakter X/Y, parallax, leaf/water/hover state'leri `JungleQuestViewModel`'in `StateFlow`'unda **yer almaz** — yalnızca UI katmanında (`remember`/render state) tutulur.

---

## 13. Çocuk Güvenliği (Content Safety Gate)

PDF §26, §92 "ÇOCUK GÜVENLİĞİ" — ayrı bir kod inceleme gate'i olarak ele alınmalı.

### Kesinlikle kullanılmaz
Karakter ölümü, "Game Over — öldün" dili, yılan/kaplan/timsah saldırısı,
hayvan kovalamacası, uçurumdan düşme, ateş tuzağı, sivri diken, şiddet, kan,
yaralanma, silah, fiziksel ceza, korku atmosferi.

### Yanlış cevapta doğru davranış
Karakter **zarar görmez**, yanlış yola gitmez. Seçilen geçit kısa bir
"warning state" alır → karakter checkpoint'te kalır → ipucu gösterilir →
öğrenci tekrar seçer. Fiziksel ceza yoktur, puan düşürülmez.

### Doğru cevapta davranış
Hedef success state alır → kısa olumlu ses → yol açılır → karakter ilerler
(400–650ms normal geçiş, 800–1200ms finish) → kısa açıklama → checkpoint
tamamlanır. Soru→animasyon→soru ritmini yavaşlatan uzun cutscene yok.

### Hayvan kullanımı
Yalnızca dekoratif (kuş, kelebek, kurbağa, maymun, papağan) — saldırmaz,
kovalamaz, kafese alınmaz, yaralanmaz. Hayvan sesleri varsa düşük seviyeli,
lisanslı, ilgili hayvanla uyumlu.

**Kabul kriteri:** Tüm artwork ve animasyon bu listeye göre manuel gözden
geçirilmiş ve `docs/licenses/ASSET_LICENSES.md` içine kaydedilmiş olmalı.

---

## 14. Asset ve Lisans Yönetimi

- [ ] Tüm görseller FMSS'e özgü (sözleşmeli tasarımcı, ticari lisanslı,
      kaydı tutulan açık kaynak veya marka taklidi yapmayan AI görseli)
- [ ] `docs/licenses/ASSET_LICENSES.md` — karakter, jungle background, hayvan,
      geçit, köprü, ses, ikon, animasyon için: Asset ID, Dosya, İçerik,
      Üreten, Kaynak, Lisans, Ticari kullanım, Değişiklik izni, Atıf, Kanıt,
      Eklenme tarihi, Sorumlu
- [ ] Yasaklar: belirsiz görsel arama sonucu, watermark'lı stok preview,
      başka IP/karakter benzerliği, telifli font, lisanssız ses

**Kabul kriteri:** Her yeni asset dosyası eklenirken aynı commit içinde
`ASSET_LICENSES.md` güncellenmiş olmalı.

---

## 15. Çoklu Dil İçerik Paketleri

```
games/jungle-quest/src/main/assets/jungle-quest/
├── en/{math,language,science,logic}/
├── tr/{math,language,science,logic}/
├── sw/{math,language,science,logic}/
└── ar/{math,language,science,logic}/
```

- [ ] `values/strings.xml` (EN default, eksiksiz fallback)
- [ ] `values-en/strings.xml`, `values-tr/strings.xml`, `values-sw/strings.xml`, `values-ar/strings.xml`
- [ ] String prefix: `jungle_quest_*`
- [ ] `locale_config.xml` içinde `tr, en, sw, ar` bulunur

### Dil içeriği yalnızca çeviri değildir (PDF §55, §65)
Örn. TR: *"A ile başlayan kelimeyi seç"* → EN karşılığı otomatik çeviri değil,
İngilizce fonolojiye uygun ayrı içerik (*"Choose the word that starts with B"*
gibi). Her locale için **ayrı language content pack** oluşturulur. Matematik
domain'i ortak olabilir; dil içerikleri locale'e özeldir.

### Kiswahili
Talimat metinleri, matematik/fen terminolojisi, dilbilgisi kavramları
native-speaker eğitim uzmanı tarafından doğrulanmalı — README'de bu ihtiyaç
açıkça belirtilir. Uzun Kiswahili metinleri için: prompt 2–3 satır destekler,
answer card genişleyebilir, sabit küçük kart kullanılmaz.

### Arapça
Modern Standart Arapça kullanılır, bölgesel lehçe karıştırılmaz; yayın
öncesi eğitim uzmanı doğrulaması gerekir (bkz. §12.1 RTL/BiDi kuralları).

**Kabul kriteri:** 4 dilin hiçbirinde eksik string yok;
`rg 'text\s*=\s*"[^"$]' --type kt` modül içinde hardcoded string bulmuyor.

---

## 16. Accessibility

- [ ] `JungleAccessibilityMode.STATIC_CHECKPOINTS` ile **oyunun tamamı**
      hareketli karakter/animasyon olmadan oynanabilir (görev gösterilir →
      2–4 büyük seçenek kartı → seçim → sonraki checkpoint)
- [ ] Her hedefe lokalize `contentDescription`/`semantics {}`
- [ ] TalkBack: prompt, option content, target state, result, hint okunur —
      **konum bazlı semantics kullanılmaz** ("soldaki yol" YASAK)
- [ ] Klavye: Tab/ok tuşları/Enter/Space/Escape ile tüm oyun tamamlanabilir
- [ ] Focus ring görünür; mouse/stylus hover desteklenir
- [ ] Renk tek başına durum belirtmez — ikon + metin birlikte
- [ ] Reduced motion: parallax kapalı, bounce/particle yok, minimal karakter geçişi (100–200ms)
- [ ] Ses kapalıyken oyun tam çalışır
- [ ] Minimum touch target 96dp; ana geçitler 160–280dp+; okul öncesi 200dp+

**Kabul kriteri:** TalkBack açıkken ve `STATIC_CHECKPOINTS` modunda, hareketli
karakter/drag hiç kullanılmadan yalnızca klavye/tap ile tüm oyun tamamlanabiliyor.

---

## 17. Modern Görsel Kimlik ("Keşif Laboratuvarı + Orman")

- [ ] Ana shell FMSS Games ile aynı görünür: pale/soğuk arka plan, beyaz
      kartlar, mavi ana aksiyon, proje tipografisi, 16–24dp radius,
      border-led yüzeyler — jungle yalnızca **game field içeriğinin** teması
- [ ] Renk yaklaşımı: jungle = muted natural yeşiller; answer gate'ler =
      beyaz/yüksek kontrast paneller; primary action = FMSS blue; feedback =
      design system success/warning; metin = yüksek kontrast (her şey yeşil
      olmaz — hedefler kaybolur, renk körlüğü sorun yaratır)
- [ ] Karakter: FMSS Keşif Robotu — kültürden bağımsız, cinsiyetsiz, çocuk
      güvenli, telif açısından özgün, diğer oyunlarda tekrar kullanılabilir;
      başka bir IP/karakter taklit edilmez
- [ ] Component state'leri: Default, Hover, Focus, Pressed, Valid/Invalid
      Target, Correct, Incorrect, Disabled, Loading

### Kullanılmaması gereken stiller
Yoğun neon, siberpunk, glow-heavy UI, glassmorphism, gerçekçi karanlık orman,
korku atmosferi, aşırı 3D, first-person kamera, kamera sallanması, motion
blur, screen shake, flashing effects, yoğun particle, görsele gömülü metin.

**Kabul kriteri:** Tasarım `core:designsystem` tokenleriyle tutarlı,
`category-flow`/`body-builder` ile aile benzerliği taşıyor ama kendi teması var.

---

## 18. Adaptive / Akıllı Tahta Uyumu

| Ekran | Kural |
|---|---|
| 1920×1080 | 2–4 büyük geçit, 500–700dp game field yüksekliği, 1v1 destekli |
| 3840×2160 | Her şey 2x — content/character/gate/typography max width'te kalır, double-size yerine daha fazla whitespace |
| Büyük tablet landscape | 2–3 seçenek, daha küçük sahne, ambient animasyon azaltılır, 1v1 yalnızca yeterli genişlik varsa |
| Küçük tablet landscape | Maksimum 2–3 seçenek, `STATIC_CHECKPOINTS` tercih edilebilir, parallax kapatılabilir, 1v1 gizlenebilir, horizontal scroll YOK |

**Kabul kriteri:** Aynı content pack, 1080p ve 4K'da hedef koordinatları
bozulmadan ölçekleniyor (normalize koordinat sayesinde).

---

## 19. Edge-to-Edge / Insets

- [ ] `MainActivity` zaten `AppCompatActivity` (proje genelinde sabit)
- [ ] Scaffold `innerPadding`; custom header'da `statusBarsPadding()`; tam
      ekran tutorial/countdown ekranında `safeDrawingPadding()`

---

## 20. Performans

Limitler (PDF §81, §92 "PERFORMANCE"):

| Metrik | Limit |
|---|---|
| Görünür answer target | max 4 |
| Aktif ambient animasyon | max 3 |
| Görünür scene segment | max 2 |
| Aktif karakter animasyonu | 1 |
| Particle | minimum |
| Hedef FPS | 60 (düşük donanımda stabil 30) |

Kullan: `VectorDrawable`, optimize WebP, Compose `Canvas`, gerekiyorsa küçük
Lottie. Kaçın: 4K full-screen PNG setleri, frame-by-frame sprite sheet, büyük
GIF, decode sırasında UI thread bloklama, her checkpoint'te asset yeniden
decode, full fizik/pathfinding/blur/ağır particle.

Frame bazlı karakter X/Y, parallax, leaf, water, hover state'i
**ViewModel'e gönderilmez** (bkz. §12.2).

---

## 21. Ses (Audio)

Ses türleri: jungle ambience, kuş, su, correct, incorrect, checkpoint,
finish, prompt audio.

Kurallar: ambient audio düşük seviyede; speech başladığında ambience duck
edilebilir; sesler üst üste binmez; pause'da durur; app background'da durur;
çıkışta `AudioPlayer.release()` çağrılır; ses kapalıyken oyun tam çalışır;
eksik locale audio için başka dile fallback yapılmaz (o dil için sesli görev
gösterilmez).

---

## 22. Puanlama ve Sonuç Ekranı

Puanlama tablosu §7'de verildi. Sonuç ekranı gösterir: checkpoint sayısı,
doğru cevap, yanlış deneme, doğruluk oranı, en iyi seri, ortalama cevap
süresi, en başarılı konu, tekrar pratik gerektiren konu (**nötr ifadeyle** —
örn. *"Fen görevlerinde biraz daha pratik yapabilirsin"*, ASLA *"Fen
konusunda kötüsün"* gibi olumsuz etiket kullanılmaz), toplam skor.

Butonlar: Tekrar Oyna, Ayarları Değiştir, Oyunlara Dön.

---

## 23. Pause ve Lifecycle

**Pause açıldığında:** timer durur, karakter/ambient animasyon durur, input
kilitlenir, audio durur, checkpoint state korunur, 1v1'de iki oyuncu da durur.

**Pause seçenekleri:** Devam Et, Görevi Tekrar Göster, Görevi Dinle, İpucu
Göster, Hareketi Azalt, Statik Moda Geç, Oyunu Yeniden Başlat, Oyunu Bitir,
Oyunlara Dön.

**Lifecycle:** App background'a geçerse timer/audio/motion/animation pause
olur, pointer state temizlenir, challenge korunur. Foreground'a dönüşte timer
kullanıcı hazır olmadan otomatik devam etmez — gerekirse pause overlay
gösterilir.

---

## 24. 1v1 Kuralları

- İki öğrenci aynı tahtada iki bağımsız keşif rotasında ilerler; bir
  oyuncunun fiziksel olarak diğerinin alanına müdahalesi avantaj sağlamaz.
- Her oyuncu için bağımsız game field/bounds; `JunglePointerOwner` — pointer
  başladığı bounds'taki `playerId`'ye aittir, karşı alana hareket etse
  ownership değişmez; bir oyuncunun target'i diğer oyuncu tarafından
  çözülemez; orta çizgi deterministik ele alınır.
- **Adalet kuralları:** her iki oyuncuya aynı seçenek sayısı, aynı doğru
  cevap sayısı, benzer metin uzunluğu, benzer görsel karmaşıklık, aynı
  yürüme mesafesi, aynı checkpoint süreleri, aynı touch target boyutu, benzer
  distractor zorluğu.
- **Kazanan kriteri (sırayla):** 1) doğru cevap sayısı → 2) daha az yanlış →
  3) tamamlanan checkpoint → 4) eşitlikte süre. **Yalnızca en hızlı öğrenci
  kazanmaz.**

**Kabul kriteri:** Oyuncu 1'in Oyuncu 2'nin target'ini seçemediği, pointer
ownership'in taraf değiştirmediği manuel test ile doğrulanmalı.

---

## 25. Hata ve Edge-Case Kontrol Listesi

PDF §88'deki 40 maddelik liste `MANUAL_TEST_CHECKLIST.md` içine aynen
taşınmalı. Öne çıkan kritik olanlar:

- Aynı answer target'a double tap / iki pointer aynı target → çift evaluation üretmemeli
- İki farklı target'a aynı anda tap; feedback/route animasyonu sırasında tap → input lock ile engellenmeli
- Timer ile doğru cevabın aynı frame'de gelmesi
- Son checkpoint'in / result ekranının iki kez açılması
- Sequence target'in iki kez seçilmesi; multi-select doğru setin yarım kalması
- Uzun Kiswahili text overflow; Arapça harf shaping / BiDi math bozulması
- RTL'de jungle path aynalanması, correct answer lane değişmesi, player ownership değişmesi (bkz. §12.1)
- Tablet'te gate sıkışması; 4K'da karakter aşırı büyümesi
- Ambient audio'nun iki kez başlaması; pause sonrası iki timer
- Process recreation; app background/foreground; locale oyun sırasında değişmesi
- Mouse hover takılması; stylus hover + tap çakışması; TalkBack focus'un scene animasyonuyla kaybolması
- Reduced motion açıkken parallax'ın hâlâ çalışması
- Static mode'da bir challenge'ın oynanamaması
- 1v1 middle-line ambiguity; Oyuncu 1'in Oyuncu 2 target'ini seçmesi
- Yanlış cevapta karakterin yanlış yola gitmesi (asla olmamalı — bkz. §13)

---

## 26. Storage

DataStore key'leri (`jungle_quest.` prefix, PDF §83):

```
jungle_quest.player_mode
jungle_quest.subject
jungle_quest.content_pack
jungle_quest.last_mode
jungle_quest.difficulty
jungle_quest.option_count
jungle_quest.checkpoint_count
jungle_quest.time_limit
jungle_quest.motion_mode
jungle_quest.accessibility_mode
jungle_quest.explanations_enabled
jungle_quest.prompt_audio_enabled
jungle_quest.ambient_audio_enabled
jungle_quest.hints_enabled
jungle_quest.sound_enabled
```

Room kullanılmaz. Öğrenciye ait kalıcı performans V1'de saklanmaz.

---

## 27. GamePlugin Kaydı ve Metadata

- [ ] `JungleQuestPlugin.kt` — `GamePlugin` implementasyonu, `@Inject constructor()`
- [ ] `di/JungleQuestBindingModule.kt` — `@Binds @IntoSet`, `@InstallIn(SingletonComponent::class)`
- [ ] `metadata/JungleQuestMetadata.kt` — tüm alanlar `LocalizedText`,
      `supportedGrades = {PRESCHOOL..GRADE_5}`, `howToPlaySteps` 5 adım (PDF §86),
      `sortOrder`, `enabled = true`
- [ ] `id` alanı `jungle_quest` — proje genelinde benzersizliği doğrulanır
- [ ] Metadata'daki `title` **"Jungle Dash" değil**, "Orman Keşif Macerası / Jungle Quest / Safari ya Msituni / رحلة استكشاف الغابة" kullanır

**Örnek EN strings (PDF §57 temel seti — genişletilecek):**
```xml
<string name="jungle_quest_title">Jungle Quest</string>
<string name="jungle_quest_description">Choose the correct path and complete learning challenges along the jungle trail.</string>
<string name="jungle_quest_start">Start Game</string>
<string name="jungle_quest_choose_path">Choose a Path</string>
<string name="jungle_quest_check">Check</string>
<string name="jungle_quest_hint">Show Hint</string>
<string name="jungle_quest_try_again">Try Again</string>
<string name="jungle_quest_correct">Correct!</string>
<string name="jungle_quest_continue">Continue</string>
```
(TR/SW/AR karşılıkları PDF §58–§60'ta verilmiştir; tüm ekran/ayar/tutorial/
feedback/dialog/accessibility string'leri bu setin çok üzerinde genişletilmelidir.)

**Kabul kriteri:** Katalog ekranında oyun doğru grade filtresiyle görünüyor,
detay ekranı dört dilde eksiksiz çalışıyor.

---

## 28. Compose Preview Seti

Yalnızca preview amaçlı, **production Hilt graph'a eklenmez**
(`preview/JungleQuestPreviewData.kt`, `LocalizedText.Direct` ile):

Preschool colors/shapes, Grade 1 addition/language, Grade 2 odd-even/science,
Grade 3 multiplication/sequence, Grade 4 fraction, Grade 5 decimal, her V1
game modu için bir preview (choose path/image/category, follow sequence,
missing item, match result, mismatch, collect targets, build bridge), solo
easy/medium/hard, 1v1, correct/incorrect/checkpoint/route transition/finish,
pause, result, reduced motion, static checkpoint mode, large font, English/
Turkish/Kiswahili (uzun metin), Arabic RTL, Arabic RTL + stabil world
coordinate, Arabic BiDi math, 1920×1080, 3840×2160, büyük tablet, keyboard
focus, TalkBack state.

---

## 29. Dokümantasyon

- [ ] `games/jungle-quest/README.md` — oyun amacı, production adlandırma
      (Jungle Dash'in neden kullanılmadığı), jungle'ın tema olduğu/domain
      olmadığı, subject-agnostic engine, grade desteği, oyun modları,
      checkpoint modeli, content pack mimarisi, locale-özel dil içeriği,
      world coordinate + lane ID standardı, konum bağımlı doğruluk olmadığı,
      Arapça RTL + BiDi kuralı, Kiswahili doğrulama notu, karakter path,
      domain/render state ayrımı, 1v1 pointer ownership, accessibility
      static mode, reduced motion, çocuk güvenliği, şiddet yokluğu, asset
      lisansları, lifecycle, bilinen sınırlamalar
- [ ] `games/jungle-quest/MANUAL_TEST_CHECKLIST.md` — §25'teki edge-case
      listesi + §30'daki manuel kabul kriterleri (PDF §90)

---

## 30. Build Doğrulama ve Definition of Done

Sırayla çalıştırılır, hepsi geçmeden görev tamamlanmış sayılmaz:

- [ ] `settings.gradle.kts` kaydı doğrulandı
- [ ] `app` dependency kaydı doğrulandı
- [ ] `locale_config.xml` içinde tr/en/sw/ar var
- [ ] `./gradlew :games:jungle-quest:assembleDebug` başarılı
- [ ] `./gradlew :games:jungle-quest:lint` hatasız
- [ ] `rg 'text\s*=\s*"[^"$]' --type kt` modül taraması → hardcoded string yok
- [ ] Eksik locale resource taraması yapıldı
- [ ] `left`/`right` padding kullanımı arandı → yok (start/end kullanılmış)
- [ ] `grep -rn "correctLane\|leftCorrect\|rightCorrect\|leftAnswer\|rightAnswer"` → yok
- [ ] `games:*` veya `feature:*`/`app` dependency'si yok (yalnızca izin verilen `core:*` bağımlılıkları)
- [ ] Network ve Room dependency'si yok; unit test altyapısı eklenmedi
- [ ] Frame-bazlı karakter/parallax state'in ViewModel'e emit edilmediği doğrulandı (bkz. §12.2)
- [ ] Arapça RTL'de world coordinate/route/target ID/1v1 ownership'in değişmediği manuel doğrulandı
- [ ] Arapça BiDi matematik doğrulandı
- [ ] Kiswahili metin taşmaları kontrol edildi
- [ ] Karakter ölüm/saldırı/tuzak içeriği olmadığı doğrulandı
- [ ] Asset lisans kayıtları (`ASSET_LICENSES.md`) tam
- [ ] Değiştirilen/oluşturulan dosyalar raporlandı
- [ ] Gerçek akıllı tahtada doğrulanması gereken maddeler ayrıca raporlandı

### Definition of Done (PDF §91 tam liste)
Modül `:games:jungle-quest`, namespace doğru, Game ID `jungle_quest`, başka
game modülüne dependency yok, Hilt GamePlugin kaydı var, ortak game detail
ekranı metadata ile besleniyor, grade + subject filtrelemesi çalışıyor, 4 dil
eksiksiz ve RTL/BiDi uyumlu, dil içerik paketleri locale-özel, jungle teması
engine'den ayrılmış, doğruluk UI'da değil target ID üzerinden hesaplanıyor,
domain'de LEFT/RIGHT doğruluk yok, game field RTL'de bozulmuyor, karakter
render state ViewModel'den ayrılmış, parallax ViewModel state değil, static
accessibility mode var, tap ile full gameplay var, 1v1 pointer ownership
güvenli, şiddet/hayvan saldırısı/ölüm-ceza yok, modern FMSS tasarımı,
reduced motion + accessibility uygulanmış, asset lisansları kayıtlı, network/
Room/unit test yok, README + manuel test checklist oluşturulmuş, debug build
ve lint başarılı, gerçek akıllı tahtada doğrulanmış.

---

## Uygulama Sırası Özeti

```
1.  Ön okuma
2.  Kapsam onayı
3.  Modül iskeleti (script)
4.  Domain model (model/)
5.  World katmanı (world/) — segment/route/point/lane
6.  Content + validator (content/)
7.  Engine (saf Kotlin) (engine/)
8.  Configuration (configuration/)
9.  Presentation (MVI) (presentation/)
10. UI + components (ui/)
11. Etkileşim modeli (tap/drag/keyboard/TalkBack)
12. Lane-RTL ayrımı + frame-bazlı state ayrımı (KRİTİK doğrulama noktası)
13. Çocuk güvenliği gate
14. Asset/lisans
15. 4 dil içerik paketleri
16. Accessibility
17. Görsel kimlik
18. Adaptive layout
19. Insets
20. Performans
21. Ses
22. Puanlama/sonuç ekranı
23. Pause/lifecycle
24. 1v1 kuralları
25. Edge-case testleri
26. Storage
27. GamePlugin kaydı
28. Compose preview seti
29. Dokümantasyon
30. Build doğrulama + DoD
```

## En Kritik Beş Karar (PDF §92 kapanışı)

1. **Jungle yalnızca tema olmalı, eğitim domain'i olmamalı** — böylece aynı
   oyun Matematik, Dil, Fen ve Mantık paketleriyle kullanılabilir.
2. **Oyun endless runner/refleks oyununa dönüşmemeli** — öğrenci checkpoint'te
   soruyu düşünmek için yeterli zamana sahip olmalı.
3. **Doğru cevap asla "sol yol/sağ yol" üzerinden modellenmemeli** —
   `correctTargetId` / `correctOptionId` kullanılmalı.
4. **Karakter, parallax ve route animasyonlarının frame state'i ViewModel'den
   ayrılmalı** — akıllı tahtada performans açısından bu kritik.
5. **Arapça RTL yalnızca dış UI'yi etkiler** — jungle world koordinatları,
   route'lar, target ID'leri ve 1v1 pointer ownership aynalanmamalı.
