# Pattern — Proje Durum Raporu 2

> İnceleme tarihi: 2026-12-10 · Branch: `feature/production-hardening` (HEAD `cd39194`, üzerinde commit edilmemiş geniş bir çalışma var) · Önceki rapor: [`PROJECT_STATUS_REPORT.md`](PROJECT_STATUS_REPORT.md) (2026-11-06, branch `opt`, HEAD `491d0b2`)
>
> Bu rapor, ilk raporun güncellemesidir. İlk rapordaki 20 bulgunun (PAT-001…PAT-020) her biri bugünkü kodda yeniden kontrol edildi, yeni bulgular PAT-021'den itibaren numaralandı. Rapor yazılırken kodda değişiklik yapılmadı.
>
> Gösterim: **[D]** = kod veya komut çıktısıyla doğrulanmış gerçek · **[Ç]** = koddan yapılan çıkarım (çalıştırılarak doğrulanmadı) · **[Ö]** = öneri

---

## 1. Yönetici özeti

- **Test altyapısı ayağa kalktı.** Unit testler JUnit 5'e taşındı, "0 test bulundu" durumu artık build'i düşürüyor. `testDebugUnitTest` **44 sınıfta 246 testin tamamı geçiyor (0 hata, 0 atlanan)**. İlk raporda hiçbir test çalışmıyordu.
- **Lint:** **0 hata**, 31 uyarı (9 `NewerVersionAvailable`, 9 `PluralsCandidate`, 4 `GradleDependency`, 3 `UnusedResources` ve diğerleri). İlk raporda 81 hata (`MissingTranslation`) vardı. Varsayılan, `tr` ve `nb` dosyalarında artık 310 / 306 / 306 string var.
- **Build sağlığı iyileşti:** AGP 9.5.1 (yerleşik Kotlin), targetSdk 36, compileSdk 37, Java 17, configuration cache açık. AGP uyumluluk bayraklarının hepsi kaldırıldı. Release build'de R8 ve resource shrinking açık, keep kuralları yazıldı.
- **Insights (Profil) ekranı yeniden tasarlandı.** Başarı puanı, Consistency (+ detay sayfası), En uzun seriler, Ritim (+ detay sayfası), Ayrılan zaman, Kategoriye göre XP ve Haftalık rapor (Odak + Keystone alışkanlık) kartları eklendi. Hesaplar saf, test edilebilir domain fonksiyonlarına ayrıldı.
- **20 bulgudan 5'i kapandı, 7'si kısmen çözüldü, 8'i açık** (ayrıntı: Bölüm 3). Kapananlar: test altyapısı (PAT-003), observer sızıntısı (PAT-011), gün değişiminde bayat veri (PAT-009, büyük ölçüde), release'de log (PAT-019) ve bulgu olarak ortadan kalkan v6 migration riski (PAT-001'in veri kısmı).
- **Hâlâ en büyük riskler:** `fallbackToDestructiveMigration(false)` yıkıcı migration'ı açık tutuyor (PAT-002) ve veritabanı sürümü 7'den **1'e sıfırlandı** (PAT-021). Eski bir sürümü yüklü olan herhangi bir cihazda bu ikisi birlikte verinin sessizce silinmesi anlamına gelir.
- **Play'e çıkış engelleri azaldı ama bitmedi:** targetSdk, R8 ve ikon tamam. `com.example` uygulama kimliği, debug imzalı release ve sahte satın alma sunan Premium ekranı hâlâ engel.
- **Çalışma commit edilmemiş:** 159 dosya değişikliği (77'si takip edilmeyen yeni dosya, Insights'ın büyük kısmı ve testlerin yarısı dahil) yalnızca bu bilgisayarda duruyor (PAT-025).

### Puan tablosu

| Alan | Önceki | Şimdi | Gerekçe |
|---|---|---|---|
| Mimari | 7/10 | **8/10** | Use case'ler ve saf domain fonksiyonları, `AppClock` soyutlaması, tek form ekranı (Add/Edit), UI mapper'ları. Eksi: gün planlaması hâlâ iki modelde, XP üç kaynaktan, birkaç yerde saat ve dispatcher doğrudan kullanılıyor. |
| Veri güvenilirliği | 4/10 | **5/10** | Gün modeli artık her kayıtta tutarlı yazılıyor ve eski migration geçmişi kalktı. Ama yıkıcı fallback açık, şema sıfırlandı, XP üç kaynaktan hesaplanıyor. |
| Hatırlatıcılar | 5/10 | **5/10** | Bildirimler lokalize edildi. Exact alarm izni, yedekten geri yüklemede senkronizasyon ve günlük ipucunun sessiz saatlere uyması hâlâ eksik. |
| UI/UX | 6/10 | **8/10** | Yeni tasarım, Insights ekranları, çevirilerin tamamlanması, `LifecycleResumeEffect`, `rememberSaveable` kullanımı. Eksi: form verisi process death'te kayboluyor, tablet düzeni yok. |
| Test kapsamı | 2/10 | **7/10** | 246 unit test, Insights hesaplarının sınır durumları test ediliyor, Keystone için emülatörde 11 senaryoluk UI testi var. Eksi: DAO, receiver ve hatırlatıcı testleri yok, instrumented testler CI'da değil. |
| Yayına hazırlık | 2/10 | **5/10** | targetSdk 36, R8, ikon tamam. Uygulama kimliği, imza ve Premium kararı bekliyor. |

---

## 2. Proje kimliği ve değişenler

| Konu | Önceki (2026-11-06) | Şimdi | Kaynak |
|---|---|---|---|
| Paket / applicationId | `com.example.pattern` | **Değişmedi** | `app/build.gradle.kts:14,18` |
| compileSdk / targetSdk / minSdk | 36 / 35 / 26 | **37 / 36** / 26 | `app/build.gradle.kts:15,20,19` |
| versionCode / versionName | 1 / "1.0" | Değişmedi | `app/build.gradle.kts:21-22` |
| AGP | 9.3.1 | **9.5.1** (yerleşik Kotlin) | `gradle/libs.versions.toml` |
| Kotlin / KSP | 2.3.21 / 2.3.2 | **2.4.21 / 2.3.13** | `libs.versions.toml` |
| Gradle wrapper | 9.5.0 | **9.8.2** | `gradle-wrapper.properties` |
| Compose BOM | 2026.04.01 | **2026.09.00** | `libs.versions.toml` |
| Room | 2.8.4, DB sürümü 7 | **2.8.5, DB sürümü 1** (şema sıfırlandı, 2–7 JSON'ları silindi) | `AppDataBase.kt:19-23`, `app/schemas/` |
| Hilt | 2.59.2 | **2.60.1** | `libs.versions.toml` |
| Navigation Compose | 2.8.5 | **2.10.2** | `libs.versions.toml` |
| Java hedefi | 11 | **17** | `app/build.gradle.kts` |
| Test | JUnit4 + JUnit5 karışık, vintage engine yok | **JUnit Jupiter 6.1.3**, MockK, Turbine, coroutines-test; `failOnNoDiscoveredTests` | `app/build.gradle.kts` |
| Yeni | — | AboutLibraries 15.3.0 (açık kaynak lisans ekranı) | `app/build.gradle.kts` |
| `gradle.properties` | AGP uyumluluk bayrakları (`builtInKotlin=false`, `newDsl=false` …) | **Hepsi kaldırıldı**; configuration cache ve build cache açık | `gradle.properties` |

**Git durumu [D]:**
- Branch'ler: `main`, `opt`, `detached`, `feature/production-hardening` (aktif). İlk rapordan sonraki commit'ler: `b2c3639` raporlar, `e1cfca0` AppClock, `9e6f76d` JUnit 5, `e06ea2e` AGP 9.5.1 + targetSdk 36, `c3f21bc` hiltViewModel import'u, `cd39194` yeni tasarım.
- Commit edilmemiş: 60 değiştirilmiş, 21 silinmiş, 1 yeniden adlandırılmış ve 77 takip edilmeyen dosya (`git diff --stat`: 81 dosya, +1.568 / −4.103 satır; takip edilmeyenler hariç). Takip edilmeyenler arasında Insights'ın domain hesapları, kartları, detay ekranları ve 21 unit test dosyası var.
- `Allota/` klasörü artık yok. `.artifacts/` (16 dosya), `.kotlin/` (4 dosya) ve 15 `.idea` dosyası hâlâ takipte.
- `README.md` hâlâ olmayan `LICENSE` dosyasına bağlanıyor ve kodda karşılığı olmayan `habitManager.addHabit(...)` örneğini gösteriyor.

**Kaynak kod boyutu [D]:** `app/src/main` altında 241 Kotlin dosyası, 17.368 satır. En büyük dosyalar 322 satırın altında (`WeeklyReportScreen.kt` 322, `OnboardingScreen.kt` 290, `StreakCard.kt` 287). İlk rapordaki 400–500 satırlık dosyalar (`EditHabitScreen.kt`, `AddHabitScreen.kt`, `XPProgressChartCard.kt`) bölündü veya kaldırıldı.

---

## 3. Önceki bulguların durumu

| Bulgu | Başlık | Durum | Bugünkü kanıt |
|---|---|---|---|
| PAT-001 | Gün planlaması iki modelde | 🟡 **Kısmen** | Add ve Edit tek forma (`HabitFormViewModel`) indi; `HabitDraft.toHabit` (`domain/model/HabitDraft.kt:33-36`) `selectedDays`, bitmask ve `frequencyType` alanlarını her kayıtta birlikte yazıyor. Şema sıfırlandığı için v6 öncesinden kalan veri sorunu yok. **Kalan:** iki model hâlâ saklanıyor ve okunuyor: ana ekran bitmask'i (`Habit.isScheduledOn`, `HabitProjectionMapper.kt:18`), seri, hatırlatıcı ve Insights ise `selectedDays`'i kullanıyor (`StreakCalculatorImpl.kt`, `ReminderUtils.kt`, `ScheduledDays.kt`). |
| PAT-002 | Yıkıcı migration açık | 🔴 **Açık** | `di/DatabaseModule.kt:29` aynı çağrı ve aynı yanlış yorum ("Never lose user data"). Bkz. PAT-021. |
| PAT-003 | Unit testler çalışmıyor | 🟢 **Kapandı** | JUnit 5'e geçildi, `failOnNoDiscoveredTests` açık. `testDebugUnitTest`: 44 sınıfta 246 testin tamamı geçiyor (0 hata, 0 atlanan). |
| PAT-004 | Play yükleme engelleri | 🟡 **Kısmen** | ✅ targetSdk 36, ✅ `isMinifyEnabled`/`isShrinkResources` + keep kuralları (`proguard-rules.pro`), ✅ özel launcher ikonu (koyu `#131313` arka plan, monochrome katman). ❌ `applicationId = "com.example.pattern"`, ❌ `signingConfig = debug`. |
| PAT-005 | Sahte satın alma | 🔴 **Açık** | `ui/screens/premium/PremiumPlanScreen.kt:109,116,124` sabit fiyatlar (`$99.99`, `$29.99`, `$4.99`); satın al butonu `NavHost.kt:146` → `actions.close(page)`. Billing bağımlılığı yok. Ekran artık `utils` yerine `ui/screens/premium` paketinde. |
| PAT-006 | Exact alarm izni istenmiyor | 🔴 **Açık** | `AndroidReminderScheduler.kt:31,63-64` yalnızca `canScheduleExactAlarms()` kontrol ediyor. `ACTION_REQUEST_SCHEDULE_EXACT_ALARM` ve izin değişikliği dinleyicisi yok. |
| PAT-007 | Geri yüklemede hatırlatıcılar | 🟡 **Kısmen** | Yedekleme `BackupRepository`'ye taşındı; hatalar artık `Result` ile UI'ya geliyor ve lokalize mesaj gösteriliyor. **Kalan:** `BackupRepositoryImpl.restore` (`:53-61`) alarmları iptal etmiyor ve yeniden kurmuyor; `BackupDto` sürüm alanı ve doğrulama yok; Gson null güvenliğini atlıyor. |
| PAT-008 | XP üç kaynaktan | 🔴 **Açık** | Ana ekran `settings.totalXP` (artımlı, `HomeViewModel.kt:47`), detay ekranı geçmişten `calculateHabitXP` (`HabitDetailsViewModel.kt:78`), Insights `calculateMaxXP × tamamlama sayısı` (`GetProfileStatsUseCase.kt:48-49`). `HabitDao.getTotalXP` / `getTotalXPStream` hâlâ kullanılmıyor. |
| PAT-009 | Gece yarısından sonra bayat veri | 🟢 **Büyük ölçüde kapandı** | `HomeViewModel.kt:60` projeksiyonu `_todayFlow.flatMapLatest` ile yeniden kuruyor; tarih `AppClock`'tan geliyor. **Kalan [Ç]:** gün değişimi yalnızca `ON_RESUME`'da kontrol ediliyor; uygulama ön planda açıkken gece yarısı geçerse ekran bir sonraki resume'a kadar dünü gösterir. |
| PAT-010 | Takvim veri penceresi sabit | 🔴 **Açık** | `GetHabitProjectionDataUseCase.kt:31-32` (−3 ay / +1 ay). |
| PAT-011 | Lifecycle observer sızıntısı | 🟢 **Kapandı** | `HomeScreen.kt:52` ve `HabitFormScreen.kt:74` `LifecycleResumeEffect` kullanıyor; elle `addObserver` kalmadı. |
| PAT-012 | Zamanlayıcı yalnızca UI'da bitiyor | 🔴 **Açık** | `HabitBuildCard.kt:71-75` `LaunchedEffect(isTimerFinished)`. Arka planda alarm veya bildirim yok. |
| PAT-013 | Lokalizasyon eksik | 🟢 **Büyük ölçüde kapandı** | 310 / 306 / 306 string; bildirim metinleri ve kanal adları lokalize (`NotificationHelper.kt:85-86,113-114`). Lint'te `MissingTranslation` hatası kalmadı. Kalan sabit metinler yalnızca kullanılmayan `ui/screens/proLocked/*` dosyalarında ve Premium fiyatlarında. |
| PAT-014 | Bozuk `selectedDays` crash'i | 🔴 **Açık** | `StreakCalculatorImpl.kt:30,81,104` hâlâ `selectedDays[index]` ile erişiyor. `Converters` hata durumunda boş liste döndürüyor. (Yeni kodlar, `ReminderUtils` ve `HabitDetailsViewModel` güvenli `getOrElse` kullanıyor.) |
| PAT-015 | Hatalar sessizce yutuluyor | 🟡 **Kısmen** | ✅ Form kaydı hatası snackbar ile gösteriliyor (`HabitFormViewModel.kt:163-166`), ✅ yedek hataları gösteriliyor. ❌ `AlarmReceiver.kt:66`, `BootReceiver.kt:52`, `DailyLogRepositoryImpl.kt:95`, `Converters.kt:26,40`, `ReviewUtils.kt:38,57`, `SupportUtils.kt:23`. |
| PAT-016 | Silme geri navigasyonla yarışıyor | 🔴 **Açık** | `HabitDetailsRoute.kt:33-35` `viewModel.onDelete()` ardından hemen `onBack()`; silme `viewModelScope` içinde (`HabitDetailsViewModel.kt:70`). Silme artık `DeleteHabitUseCase` ile alarmı da iptal ediyor. |
| PAT-017 | Process death'te form verisi | 🟡 **Kısmen** | `rememberSaveable` artık 16 yerde kullanılıyor. Form durumu ise hâlâ yalnızca `MutableStateFlow`'da; `SavedStateHandle`'dan sadece `habitId` okunuyor (`HabitFormViewModel.kt:43`). `configChanges` (`AndroidManifest.xml:41`) aynı. |
| PAT-018 | Repo hijyeni ve ölü kod | 🟡 **Kısmen** | ✅ `Allota/` ve `DatabaseMigrations.kt` gitti. ❌ `.artifacts/`, `.kotlin/` ve bazı `.idea` dosyaları takipte; README hataları duruyor. Ölü kod: `LockedProWrapper`, `PatternProBanner`, `NavHost(isPro)`, `HabitDao.getTotalXP` / `DailyLogRepository.getTotalXPStream`, boş kök `ui/components/` klasörü. Kodda hâlâ 18 "Staff Engineer" tarzı yorum var. |
| PAT-019 | Alışkanlık adı release'de loglanıyor | 🟢 **Kapandı** | Kodda `Log.d/i/v` kalmadı. |
| PAT-020 | Günlük ipucu sessiz saatlere uymuyor | 🟡 **Kısmen** | ✅ Metinler lokalize. ❌ `DailyEngagementWorker.doWork` sessiz saat kontrolü yapmıyor, ayarlarda kapatma seçeneği yok. |

**Özet:** 🟢 5 kapandı (PAT-003, 009, 011, 013, 019) · 🟡 7 kısmen (PAT-001, 004, 007, 015, 017, 018, 020) · 🔴 8 açık (PAT-002, 005, 006, 008, 010, 012, 014, 016).

---

## 4. Build ve test sonuçları

| Komut | Sonuç | Süre | Not |
|---|---|---|---|
| `./gradlew assembleDebug` | ✅ BAŞARILI | ~3 sn (önbellekten) | — |
| `./gradlew testDebugUnitTest --rerun-tasks` | ✅ BAŞARILI — 246/246 | ~58 sn | 44 test sınıfı; `--rerun-tasks` ile önbellek kullanılmadan çalıştırıldı. |
| `./gradlew lintDebug` | ✅ BAŞARILI — 0 hata, 31 uyarı | ~4 sn (önbellekten) | Uyarılar: 9 `NewerVersionAvailable`, 9 `PluralsCandidate`, 4 `GradleDependency`, 3 `UnusedResources`, 2 `AndroidGradlePluginVersion`, birer `OldTargetApi`, `UnusedAttribute`, `Typos`, `ObsoleteSdkInt`. Önceki: 81 hata, 125 uyarı. |
| `./gradlew assembleRelease` | ✅ BAŞARILI | ~3 dk 47 sn | R8 ve resource shrinking ile APK 2,98 MB (debug APK 23,4 MB). Hâlâ debug anahtarıyla imzalanıyor (PAT-004). İlk raporda çalıştırılmamıştı. |
| `connectedDebugAndroidTest` (`KeystoneHabitCardTest`) | ✅ 11/11 (bu çalışma sırasında, API 26 ve API 36 emülatörlerinde) | — | Diğer instrumented testler (`HabitE2ETest`, `DatabaseMigrationTest`) bu raporda çalıştırılmadı. |

**Testlerin dağılımı [D]:** `app/src/test` altında 44 test dosyası. Ağırlık Insights hesaplarında (Consistency, Focus, Keystone, Rhythm, haftalık rapor, en uzun seriler, ayrılan zaman, planlanmış günler) ve UI mapper/ViewModel'lerde. Instrumented tarafta `HabitE2ETest`, `DatabaseMigrationTest` (artık yalnızca "dışa aktarılan şema veritabanıyla eşleşiyor" testi), `KeystoneHabitCardTest` ve Hilt test altyapısı var.

**Ortam notu [D]:** `connectedDebugAndroidTest` test bitince uygulamayı cihazdan kaldırıyor ve uygulama verisi siliniyor. Bu çalışma sırasında Pixel 8 Pro emülatöründeki veri bu yüzden bir kez silindi. Instrumented testler veri kaybının sorun olmadığı ayrı bir emülatörde çalıştırılmalı.

---

## 5. Mimari özet (güncel)

```
UI (Compose) ─► ViewModel (Hilt, StateFlow + stateIn(WhileSubscribed)) ─► UiState mapper (saf object'ler)
                         └─► UseCase ─► saf domain fonksiyonları (internal, AppClock'tan "bugün")
                                   └─► Repository arayüzü ─► Room DAO / DataStore
Yan etkiler: ReminderScheduler (domain arayüzü) ─► AndroidReminderScheduler ─► AlarmReceiver ─► NotificationHelper
             BootReceiver ─► yeniden planlama · WorkManager ─► DailyEngagementWorker
```

- **[D] İyileşen:** `AppClock` soyutlaması (`SystemAppClock`, `TimeModule`) testlerde sabit zaman sağlıyor. Hatırlatıcı planlaması domain'de `ReminderScheduler` arayüzünün arkasında. Yedekleme `BackupRepository` arkasında, domain artık `Context`/`Uri` görmüyor. Domain'in Android'e tek bağımlılığı Compose `@Immutable` anotasyonu (10 dosya).
- **[D] Insights mimarisi:** Her kart için bir use case (`GetConsistencyRankingUseCase`, `GetFocusUseCase`, `GetKeystoneHabitUseCase`, `GetRhythmUseCase`, `GetWeeklyReportUseCase`, `GetProfileStatsUseCase`), hesaplar dosya başına saf fonksiyonlarda (`Consistency.kt`, `Focus.kt`, `KeystoneHabit.kt`, `Rhythm.kt`, `BestStreaks.kt`, `TimeInvestment.kt`, `ScheduledDays.kt`, `WeeklyReportCalculator.kt`), sonuçlar sealed domain modelleri, UI'ya `*StateMapper` nesneleriyle çevriliyor.
- **[D] Ekranlar:** Onboarding, Home, HabitList, Add/Edit (tek `HabitFormScreen`), HabitDetail, Profile (Insights), ConsistencyDetail, RhythmDetail, WeeklyReport, Settings, ThemeSelection, LanguageSelection, Licenses, Premium.
- **[D] Kalan sızıntılar:** Saat bazı yerlerde hâlâ doğrudan okunuyor: `HabitBuildCard.kt:41` ve `HabitCardModel.kt:32` (`System.currentTimeMillis()`), `AndroidReminderScheduler.kt:46` (`ZonedDateTime.now()`), `SettingsEntity.isQuietTime` (`LocalTime.now()`). Dispatcher `DailyLogRepositoryImpl.kt:86,108` içinde doğrudan `Dispatchers.Default`.

---

## 6. Özellik durumu (değişenler)

| Özellik | Önceki | Şimdi | Not |
|---|---|---|---|
| Alışkanlık oluşturma / düzenleme | Tamamlandı / Kısmen | **Tamamlandı** | Tek form, adım adım akış, çift dokunma koruması (`isSaving`), hata mesajı. Gün değişikliği tüm alanlara yazılıyor. |
| Silme | Tamamlandı | Tamamlandı | Yeni alt sayfa (`DeleteHabitSheet`), `DeleteHabitUseCase` alarmı iptal ediyor. Yarış durumu sürüyor (PAT-016). |
| Insights (Profil) | Kısmen | **Tamamlandı (yeni tasarım)** | Başarı puanı, Consistency + detay, En uzun seriler + not, Ritim + detay, Ayrılan zaman, XP dağılımı. |
| Haftalık rapor | Yok | **Yeni** | Haftalar arası gezinme, öne çıkanlar, Odak ve Keystone alışkanlık (yalnızca bu hafta ve geçen hafta). |
| Keystone alışkanlık | Yok | **Yeni** | Son 56 gün; dört durum: Henüz erken, Neredeyse hiç kaçırmıyor, Öne çıkan yok, Bulundu (en az 15 puan fark). |
| Açık kaynak lisansları | Yok | **Yeni** | AboutLibraries ile. |
| Dil (en/tr/nb) | Kısmen | **Tamamlandı** | Çeviriler tam, bildirimler dahil. |
| Yedekleme | Kısmen | Kısmen | Hatalar artık görünüyor; alarm senkronizasyonu ve doğrulama eksik (PAT-007). |
| Ücretli özellikler (Pro) | Yalnızca arayüz | Yalnızca arayüz | PAT-005. |
| Zamanlayıcı (Grow) | Kısmen | Kısmen | PAT-012. |
| Takvim geçmişi | Kısmen | Kısmen | PAT-010. |
| Widget, INTERVAL sıklığı, `endDate` UI'ı | Yok / Başlanmış | Değişmedi | — |

---

## 7. Yeni bulgular

### PAT-021: Veritabanı şeması 1'e sıfırlandı, yıkıcı fallback ile birlikte veri silme riski
- **Önem:** Yüksek (eğer önceki bir sürüm herhangi bir kullanıcıya veya test cihazına dağıtıldıysa) · **Alan:** Veri · **Tahmini iş:** S
- **Kanıt [D]:** `AppDataBase.kt:19-23` `version = 1`; `app/schemas/` altında yalnızca `1.json`; 2–7 şema dosyaları ve `DatabaseMigrations.kt` silindi. `DatabaseModule.kt:29` `fallbackToDestructiveMigration(false)`.
- **Sorun [Ç]:** Sürüm 7 veritabanı olan bir cihaza bu build kurulursa Room bir sürüm düşürmesi (7 → 1) görür. Yıkıcı fallback açık olduğu için tablolar sessizce yeniden oluşturulur ve tüm alışkanlık geçmişi kaybolur. `AppDataBase` KDoc'u "ilk yayına kadar sürüm 1" kararını doğru anlatıyor; bu karar yalnızca uygulama hiç dağıtılmadıysa güvenli.
- **Önerilen çözüm [Ö]:** Uygulama hiç dağıtılmadıysa bu bilinçli bir sıfırlama olarak kalabilir, ama PAT-002 ile birlikte yıkıcı fallback kaldırılmalı ki ileride unutulan bir migration crash ile hemen fark edilsin. Dağıtılmış bir sürüm varsa sürüm 8'den devam edilmeli ve 7 → 8 migration'ı yazılmalı.

### PAT-022: `AppClock` her yerde kullanılmıyor
- **Önem:** Düşük · **Alan:** Test edilebilirlik · **Tahmini iş:** S
- **Kanıt [D]:** `HabitBuildCard.kt:41`, `HabitCardModel.kt:32`, `entity/HabitDailyState.kt:74`, `AndroidReminderScheduler.kt:46`, `SettingsEntity.kt:34`.
- **Sorun:** Zamanlayıcı gösterimi, hatırlatıcı tetiklenme zamanı ve sessiz saat kontrolü testlerde sabit zamana bağlanamıyor; saat değişince davranış testle doğrulanamıyor.
- **Önerilen çözüm [Ö]:** Bu noktalar da `AppClock` ile beslenmeli; entity'lerdeki varsayılan `now` parametreleri kaldırılmalı.

### PAT-023: Dispatcher'lar her yerde enjekte edilmiyor
- **Önem:** Düşük · **Alan:** Mimari / Test · **Tahmini iş:** S
- **Kanıt [D]:** `DailyLogRepositoryImpl.kt:86,108` `flowOn(Dispatchers.Default)`; `AlarmReceiver.kt:34` ve `BootReceiver.kt:30` kendi `CoroutineScope(… + Dispatchers.IO)`'larını kuruyor. `DispatcherModule` qualifier'ları mevcut.
- **Önerilen çözüm [Ö]:** Repository'de `@DefaultDispatcher` enjekte edilmeli; receiver'lar için uygulama kapsamlı bir scope sağlanmalı.

### PAT-024: Ölü Pro bileşenleri ve kullanılmayan XP sorgusu
- **Önem:** Düşük · **Alan:** Bakım · **Tahmini iş:** S
- **Kanıt [D]:** `ui/screens/proLocked/LockedProWrapper.kt` ve `PatternProBanner.kt` hiçbir yerden çağrılmıyor ve sabit İngilizce metin içeriyor; `NavHost(isPro)` parametresi kullanılmıyor; `HabitDao.getTotalXP` → `DailyLogRepository.getTotalXPStream` çağrılmıyor.
- **Önerilen çözüm [Ö]:** Premium kararıyla (PAT-005) birlikte ya kullanılmalı ya da silinmeli. XP tek kaynağa indirilirken (PAT-008) SQL sorgusu ya kanonik kaynak olmalı ya da kaldırılmalı.

### PAT-025: Büyük miktarda iş commit edilmemiş
- **Önem:** Orta · **Alan:** Süreç · **Tahmini iş:** S
- **Kanıt [D]:** `git status`: 159 değişiklik; Insights'ın domain hesapları, kartları, detay ekranları, haftalık rapor, Keystone UI testi ve 21 unit test dosyası takip edilmeyen dosyalar arasında.
- **Sorun:** Disk arızası veya yanlış bir `git checkout`/`clean` ile iş geri getirilemez şekilde kaybolabilir; değişiklikler gözden geçirilemiyor ve CI'da test edilemiyor.
- **Önerilen çözüm [Ö]:** İş konu başlıklarına göre (şema sıfırlama, form birleştirme, Insights, Haftalık rapor, testler) mantıklı commit'lere bölünüp `feature/production-hardening` branch'ine push edilmeli.

---

## 8. Güçlü yönler (korunmalı)

- **Saf, test edilmiş domain hesapları:** Insights'ın tüm kuralları (ör. Keystone için en az 5 gün her iki yönde, en az 20 gün sürdürülme, 15 puan eşiği; yuvarlama ile sınırda kayan nokta hatasının önlenmesi) sınır testleriyle sabitlenmiş.
- **Test altyapısı:** JUnit 5, MockK, Turbine; boş test görevinin build'i düşürmesi; Hilt ile in-memory veritabanı ve sabit saatli UI testleri.
- **`AppClock` soyutlaması** ve Hilt modülüyle değiştirilebilirliği (`@UninstallModules(TimeModule::class)`).
- **Tek form ekranı:** Add ve Edit aynı ViewModel ve `HabitDraft` modelini kullanıyor; gün planlaması üç alana tutarlı yazılıyor.
- **Reaktif SSOT ve Compose performansı:** `stateIn(WhileSubscribed(5000))`, `collectAsStateWithLifecycle`, `@Immutable` modeller, `ImmutableList`, LazyColumn key'leri.
- **Lokalizasyon:** Üç dilde tam çeviri, bildirimler dahil.
- **Build sağlığı:** Güncel AGP/Kotlin/Compose, uyumluluk bayrağı yok, configuration cache açık, R8 açık ve keep kuralları yazılmış.
- **Transaction kullanımı:** İlerleme, XP ve geri yükleme işlemleri `withTransaction` içinde.

---

## 9. Yayına hazırlık

### Google Play'e çıkış engelleri (zorunlu)
1. ❌ `applicationId` `com.example.*` olamaz (PAT-004).
2. ❌ Release imzası debug keystore ile yapılıyor; upload key ve Play App Signing gerekli (PAT-004).
3. ✅ ~~`targetSdk` en az 36~~ — tamamlandı.
4. ❌ Sahte satın alma ekranı kaldırılmalı ya da gerçek Billing entegre edilmeli (PAT-005).
5. ✅ ~~Varsayılan launcher ikonu~~ — özel ikon ve monochrome katman eklendi.

### Kontrol listesi
- [ ] Kalıcı uygulama kimliği ve namespace
- [ ] Release keystore, `signingConfigs.release` (gizli bilgiler repoya girmemeli)
- [x] `targetSdk 36`
- [ ] Android 16 davranış değişikliklerinin gerçek cihazda testi
- [x] `isMinifyEnabled = true`, `isShrinkResources = true`, Gson/Room keep kuralları
- [ ] Release build'in elle uçtan uca testi (özellikle yedek dışa/içe aktarma, R8 sonrası Gson)
- [ ] `versionCode`/`versionName` stratejisi
- [x] Uygulama ikonu (adaptive + monochrome)
- [ ] Gizlilik politikası ve Data Safety formu
- [ ] `allowBackup` ve `data_extraction_rules` kararı
- [ ] Exact alarm izin akışı ve reddedilme durumunda bilgi (PAT-006)
- [x] Çeviriler tamam
- [ ] Lint hatasız (✅ 0 hata), unit testler yeşil ✅, instrumented testler CI'da
- [x] Release'de debug log yok
- [ ] Yıkıcı migration fallback'inin kaldırılması (PAT-002, PAT-021)
- [ ] Mağaza materyalleri ve içerik derecelendirmesi

---

## 10. Yol haritası (güncel)

### Hemen
1. **Çalışmayı commit et ve push et (PAT-025).** Diğer her şeyin güvencesi.
2. **Yıkıcı fallback'i kaldır (PAT-002) ve şema sıfırlama kararını netleştir (PAT-021).** S işi, en büyük veri kaybı riskini kapatır.
3. **Gün planlamasını tek modele indir (PAT-001) ve `selectedDays[...]` erişimlerini güvenli yap (PAT-014).** Şema zaten sürüm 1'de olduğu için ilk yayından önce bu, migration gerektirmeden yapılabilecek son fırsat.
4. **XP'yi tek kaynağa indir (PAT-008).** Ana ekran, detay ve Insights aynı sayıyı göstermeli; şema sürüm 1'deyken `totalXP` alanını kaldırmak da migration gerektirmez.

### Yayından önce
5. Silme yarışı (PAT-016) ve hata görünürlüğü (PAT-015).
6. Hatırlatıcılar: exact alarm izin akışı (PAT-006), geri yüklemede alarm senkronizasyonu ve yedek doğrulama (PAT-007), günlük ipucunda sessiz saatler ve kapatma ayarı (PAT-020).
7. Premium kararı: kaldır veya Billing ekle (PAT-005); ölü Pro bileşenlerini temizle (PAT-024).
8. Release yapılandırması: uygulama kimliği, imza, release build'in elle testi, gizlilik politikası (PAT-004, Bölüm 9).
9. Form verisinin process death'te korunması (PAT-017).
10. Arka planda zamanlayıcı tamamlama (PAT-012) ve takvim veri penceresi (PAT-010).
11. DAO, receiver ve hatırlatıcı testleri; `HabitE2ETest`'in onboarding'i atlayacak şekilde güncellenmesi; instrumented testlerin CI'a alınması.

### Yayından sonra
12. Repo hijyeni ve README (PAT-018), `AppClock` ve dispatcher tutarlılığı (PAT-022, PAT-023).
13. INTERVAL sıklığı ve `endDate` için UI.
14. Tablet/yatay düzen (`WindowSizeClass`) ve erişilebilirlik incelemesi.
15. Widget, bulut yedekleme gibi yeni özellikler.

---

## 11. Doğrulanamayanlar ve açık sorular

**Doğrulanamayanlar:**
- **Instrumented testlerin tamamı:** Bu raporda yalnızca `KeystoneHabitCardTest` çalıştırıldı (11/11). `HabitE2ETest` ve `DatabaseMigrationTest` çalıştırılmadı. [Ç] `HabitE2ETest` onboarding'i atlamıyor olabilir; kodda onboarding'e dair bir adım bulunamadı.
- **Release build'in davranışı:** `assembleRelease` başarılı, ancak release APK cihaza kurulup denenmedi. R8 sonrası Gson ile yedek dışa/içe aktarmanın çalıştığı cihazda denenmedi.
- **Gece yarısı ön planda kalma:** Uygulama açıkken gün değiştiğinde Home'un ne zaman güncellendiği manuel test gerektiriyor (PAT-009).
- **Exact alarm izni olmadan gecikme**, **bildirime dokunarak detay ekranına geçiş**, **TalkBack ve büyük font**, **koyu tema**: manuel test gerekli.
- **Büyük veriyle performans:** 3 yıllık örnek veriyle (8 alışkanlık, 4.235 günlük kayıt) Insights, Haftalık rapor ve Consistency ekranları emülatörde sorunsuz açıldı [D, gözle]. Ölçüm (Macrobenchmark) yapılmadı.

**Geliştiriciye açık sorular:**
1. Sürüm 7 veritabanıyla herhangi bir cihaza (test kullanıcıları dahil) dağıtılmış bir build var mı? PAT-021'in önemini bu belirler.
2. Gün planlaması için kanonik model hangisi olacak: `selectedDays` mı, bitmask + `frequencyType` mı? INTERVAL ve `endDate` ürün planında var mı?
3. XP için kanonik kaynak ne olmalı: geçmişten hesaplanan değer mi, artımlı `totalXP` mi?
4. Premium ilk sürümde olacak mı? Olacaksa hangi Insights kartları ücretli olacak?
5. Kalıcı uygulama kimliği (`applicationId`) ne olacak?
6. Hatırlatıcıların dakikası dakikasına çalışması bir ürün gereksinimi mi? (Exact alarm stratejisi.)
7. `.artifacts/` klasörlerinin repoda tutulması bilinçli mi?
