# Pattern — Proje Durum Raporu

> İnceleme tarihi: 2026-11-06 · Branch: `opt` (HEAD `491d0b2`) · Bu rapor yalnızca inceleme çıktısıdır, kodda değişiklik yapılmamıştır.
>
> Gösterim: **[D]** = kod veya komut çıktısıyla doğrulanmış gerçek · **[Ç]** = koddan yapılan çıkarım (çalıştırılarak doğrulanmadı) · **[Ö]** = öneri

---

## 1. Yönetici özeti

- Uygulama **debug olarak derleniyor** (`assembleDebug` başarılı). Temel döngü (alışkanlık oluşturma → ana ekranda görme → tamamlama/zamanlayıcı → detay → silme) kodda uçtan uca bağlı. Mimari (Hilt + Room + Flow + use case) genel olarak sağlam.
- **Unit testler derlenmiyor** (`HomeViewModelTest.kt`, 33 derleme hatası). Derlense bile JUnit4 testlerinin çoğu, Gradle'ın yalnızca JUnit Platform'u kullanması nedeniyle **çalışmayacak** (vintage engine yok). Şu an etkin otomatik test güvencesi yok.
- **Lint 81 hata** veriyor; hepsi `MissingTranslation` (tr/nb çevirileri eksik).
- En büyük işlevsel risk: **gün planlaması iki ayrı veri modeliyle tutuluyor** (`selectedDays` ve `daysOfWeekBitmask`/`frequencyType`). Düzenleme ekranı yalnızca birini güncelliyor; v6 öncesinden taşınan alışkanlıklar da her gün görünüyor. Ana ekran, seri ve hatırlatıcılar bu yüzden birbiriyle tutarsız sonuç verebilir.
- Veri güvenliği riski: `fallbackToDestructiveMigration(false)` çağrısı, yorumdaki niyetin aksine **yıkıcı migration'ı açıyor**. Eksik bir migration yolu olursa kullanıcı verisi sessizce silinir.
- **Play'e çıkış şu an mümkün değil:** `com.example` uygulama kimliği, debug imzalı release, targetSdk 35 (31 Ağustos 2026'dan beri yeni yüklemeler için API 36 gerekiyor), varsayılan launcher ikonu, gerçek ödeme altyapısı olmayan "Premium" ekranı.
- **İlk yapılacak iş:** Test altyapısını yeniden çalışır hâle getirmek, ardından gün planlaması modelini tek kaynağa indirmek ve destructive migration ayarını kaldırmak.

### Puan tablosu

| Alan | Puan | Gerekçe |
|---|---|---|
| Mimari | 7/10 | Katmanlar, DI ve reaktif akışlar düzgün kurulmuş; ancak tekrar eden XP/zamanlama mantığı ve ölü kod var. |
| Veri güvenilirliği | 4/10 | Şema export'u ve auto-migration'lar iyi; ama yıkıcı fallback açık, gün modeli ikiye bölünmüş ve üç farklı XP kaynağı var. |
| Hatırlatıcılar | 5/10 | AlarmManager, boot ve saat değişikliğinde yeniden planlama mevcut; ancak exact alarm izni hiç istenmiyor, yedekten geri yüklemede hatırlatıcılar yeniden kurulmuyor ve bildirim metinleri sabit İngilizce. |
| UI/UX | 6/10 | Compose kullanımı ve state toplama iyi; ancak çok sayıda sabit metin, eksik çeviri, `rememberSaveable` hiç yok ve ekran dönüşü configChanges ile bastırılıyor. |
| Test kapsamı | 2/10 | Test dosyaları var ama unit testler derlenmiyor, JUnit4 testleri keşfedilmiyor ve DAO testi yok. |
| Yayına hazırlık | 2/10 | Uygulama kimliği, imza, targetSdk, ikon, R8 ve ödeme altyapısı gibi birden fazla engel var. |

---

## 2. Proje kimliği

| Konu | Değer | Kaynak |
|---|---|---|
| Modüller | Tek modül: `:app` | `settings.gradle.kts:26` |
| Paket / applicationId | `com.example.pattern` | `app/build.gradle.kts:13,17` |
| compileSdk / targetSdk / minSdk | 36 / 35 / 26 | `app/build.gradle.kts:14,18,19` |
| versionCode / versionName | 1 / "1.0" | `app/build.gradle.kts:20-21` |
| AGP | 9.3.1 | `gradle/libs.versions.toml:2` |
| Kotlin / KSP | 2.3.21 / 2.3.2 | `libs.versions.toml:3,22` |
| Gradle wrapper | 9.5.0 | `gradle/wrapper/gradle-wrapper.properties` |
| Compose BOM | 2026.04.01 | `libs.versions.toml:16` |
| Room | 2.8.4 (DB sürümü 7, `exportSchema = true`) | `libs.versions.toml:21`, `AppDataBase.kt:20-21` |
| Hilt / hilt-work | 2.59.2 / 1.3.0 | `libs.versions.toml:18,26` |
| Navigation Compose | 2.8.5 (type-safe, `@Serializable` rotalar) | `libs.versions.toml:14` |
| WorkManager / DataStore | 2.11.2 / 1.2.1 | `libs.versions.toml:25,27` |
| Diğer | Gson 2.14.0, Play Review 2.0.2, kotlinx-collections-immutable 0.3.8, appcompat 1.7.0, splashscreen 1.0.1 | `libs.versions.toml` |
| Java hedefi | 11 | `app/build.gradle.kts:42-48` |

**Git durumu (inceleme başında ve sonunda) [D]:**
- Aktif branch `opt`. Ayrıca `main` ve `detached` branch'leri var. Son commit `491d0b2 Fix: Performance Opt. and Bug fixes and structural changes`.
- Commit edilmemiş değişiklik: `HomeTopBar.kt` içinde 6 kullanılmayan import silinmiş. Bu değişiklik incelemeden önce vardı ve dokunulmadı.
- Takip edilmeyen klasör: `Allota/` iç içe bir git deposu ve içinde commit yok. Pattern projesiyle ilgisi belirsiz.
- İnceleme sırasında `.idea/deploymentTargetSelector.xml` dosyası değişti (cihaz seçimi zaman damgası). Bu değişikliği açık olan **Android Studio** yaptı. Gradle veya adb komutlarının bir etkisi yok. Dosya geri alınmadı.
- Repoda takip edilmemesi gereken dosyalar da var: `.kotlin/errors/*.log` ve `.idea/*` altındaki bazı dosyalar takip ediliyor. Yapay zekâ ajanı çıktıları olan `.artifacts/` ve `app/.artifacts/` da repoda.
- `README.md` var. `CLAUDE.md`, `AGENTS.md`, `TODO`, `CHANGELOG` ve `docs/` yok (`docs/` bu rapor için oluşturuldu). README'de `LICENSE` dosyasına bağlantı var ama dosya mevcut değil. Ayrıca README'deki `habitManager.addHabit(...)` örneği kodda karşılığı olmayan bir API'yi gösteriyor.
- `local.properties` yalnızca `sdk.dir` içeriyor ve `.gitignore`'da. Keystore, `google-services.json` veya API anahtarı bulunmadı.

---

## 3. Build ve test sonuçları

| Komut | Sonuç | Süre | Hata özeti |
|---|---|---|---|
| `./gradlew assembleDebug` | ✅ BAŞARILI | ~8 sn (daemon sıcak, çoğu görev up-to-date) | — |
| `./gradlew testDebugUnitTest` | ❌ BAŞARISIZ (`compileDebugUnitTestKotlin`) | ~7 sn | `HomeViewModelTest.kt` dosyasında 33 derleme hatası var. Test, `HomeViewModel`'in eski constructor imzasını ve artık bulunmayan `habits`/`currentStreak` alanlarını kullanıyor. Diğer test dosyaları bu yüzden hiç çalıştırılamadı. |
| `./gradlew lintDebug` | ❌ BAŞARISIZ (81 hata, 125 uyarı) | ~88 sn | Hataların tamamı `MissingTranslation`: `values-tr` 30, `values-nb` 27 string içeriyor, varsayılan dosyada 108 string var. Uyarılar: 49 `UnusedResources`, 21 `GradleDependency`, 15 `NewerVersionAvailable`, 1 `OldTargetApi`, 1 `ObsoleteSdkInt` ve diğerleri. Rapor: `app/build/reports/lint-results-debug.html` |
| `./gradlew connectedDebugAndroidTest` | ⏭️ ÇALIŞTIRILMADI | — | Bu bir **ortam/güvenlik kararıdır**, projenin hatası değildir. Bağlı `emulator-5554` (API 36) cihazında `com.example.pattern` zaten kurulu. AGP'nin connected testleri bitince uygulamayı kaldırması bu emülatördeki uygulama verisini silebilirdi. Görev kuralı ("kullanıcı verilerini değiştirme") gereği atlandı. |

Ek gözlem [D]: `app/build.gradle.kts:60-64` içinde `useJUnitPlatform()` var. Ancak `ExampleUnitTest`, `StreakCalculatorTest`, `HabitRecurrenceTest` ve `HabitDailyStateTest` JUnit4 (`org.junit.Test`) kullanıyor ve `junit-vintage-engine` bağımlılığı yok. [Ç] Derleme hatası giderilse bile bu 4 dosyadaki testler keşfedilmez ve "0 test" sessizce başarılı görünür. Yalnızca `ReminderUtilsTest`, `CalendarMathProviderTest` ve `HomeViewModelTest` JUnit5 kullanıyor.

---

## 4. Mimari özet

**Katmanlar [D]:**
```
UI (Compose ekranları) ─► ViewModel (Hilt, StateFlow + stateIn) ─► UseCase (domain/usecase)
                                                            └────► Repository arayüzü (domain/repository)
Repository Impl (data/repository) ─► Room DAO (HabitDao, SettingsDao) ─► SQLite "habit_database"
                                └──► DataStore (UserPreferences: ilk açılış, tema, dil)
Yan etkiler: ReminderManager ─► AndroidReminderScheduler (AlarmManager) ─► AlarmReceiver ─► NotificationHelper
             BootReceiver (boot/saat/saat dilimi) ─► yeniden planlama
             PatternApplication ─► WorkManager periyodik DailyEngagementWorker (günlük ipucu bildirimi)
```
- Domain modelleri (`domain/model`) Room entity'lerinden ayrı tutuluyor ve `DomainMappers.kt` ile dönüştürülüyor.
- Ancak domain katmanı Android'e bağımlı. `CreateHabitUseCase`, `notifications.ReminderManager` sınıfını import ediyor. `Export/ImportBackupUseCase`, `Context` ve `Uri` kullanıyor. `UpdateHabitProgressUseCase` `SystemClock` kullanıyor. Domain modellerinde Compose `@Immutable` anotasyonu var.
- Giriş noktası `MainActivity`'dir (`AppCompatActivity`, splash screen). `MainViewModel`, DataStore'daki `is_first_run` değerine göre başlangıç ekranını seçiyor: Onboarding veya Home.
- Navigasyon `ui/navigation/NavHost.kt` içinde. Ekranlar: Onboarding, Home, HabitList (tüm alışkanlıklar), Add, Profile, HabitDetail(habitId), EditHabit(habitId), Settings, ThemeSelection, LanguageSelection ve Premium. `Destination.Add` ve `Profile` alt bar üzerinden açılıyor.
- Ana ekranın veri akışı şöyle: `HomeViewModel.uiState` = `combine(selectedDate/today, GetHabitProjectionDataUseCase(), levelInfo(settings.totalXP), timePeriod ticker, hasHabits)`. Kartlar, pager sayfası başına `project(date)` → `HabitProjectionMapper.map()` → `Habit.isScheduledOn(date)` zinciriyle oluşturuluyor.

---

## 5. Özellik durumu tablosu

| Özellik | Durum | Kanıt | Eksikler |
|---|---|---|---|
| Alışkanlık oluşturma (Grow/Drop/Task) | **Tamamlandı** | `AddHabitScreen.kt`, `AddHabitViewModel.saveNewHabit` (147-171), `CreateHabitUseCase.execute` (22-79) | Kayıt hatası sessizce yutuluyor (`AddHabitViewModel.kt:167`) |
| Alışkanlık düzenleme | **Kısmen tamamlandı** | `EditHabitScreen.kt:189-260` | Gün değişikliği `daysOfWeekBitmask`/`frequencyType` alanlarına yazılmıyor ve ana ekrana yansımıyor (PAT-001). Alışkanlık bulunamazsa ekran sonsuza kadar yükleniyor (`loadHabit`, 69-97). |
| Alışkanlık silme | **Tamamlandı** | `DetailScreenViewModel.kt:66-74`, onay diyaloğu `DeleteHabitConfirmation.kt`, FK `CASCADE` (`HabitDailyState.kt:20-28`) | Silinen alışkanlığın XP'si `settings.totalXP` içinde kalıyor (PAT-008). Silme işlemi `onBack()` ile yarışıyor (PAT-016). |
| İsim doğrulama | **Kısmen tamamlandı** | `AddHabitUiState.kt:33` (boş olmamalı), `AddHabitViewModel.kt:51` (en fazla 20 karakter) | Benzersizlik veya sadece emoji kontrolü yok. Snackbar metinleri sabit İngilizce. |
| Renk seçimi | **Tamamlandı** | `ColorPickerView.kt`, `isColorValid`, kayıt `accentColorHex` | Geçersiz hex değeri `toColorInt()` ile crash'e yol açar (yalnızca yedekten içe aktarmada olası) |
| Emoji/ikon seçimi ve arama | **Tamamlandı** | `EmojiRepositoryImpl.kt` (sabit liste), `EmojiPickerView.kt`, özel emoji diyaloğu | — |
| Hatırlatıcı açma/kapama ve saat seçimi | **Kısmen tamamlandı** | `HabitReminder.kt`, `PatternTimePickerDialog.kt`, `ReminderManager.kt` | Exact alarm izni istenmiyor. Düzenleme ekranında bildirim izni kontrolü yok. |
| Bildirim gönderimi | **Kısmen tamamlandı** | `AlarmReceiver.kt`, `NotificationHelper.kt:65-89` | Metinler sabit İngilizce, ikon sistem ikonu. Sessiz saatlerde bildirim tamamen atlanıyor ve ertelenmiyor. |
| Tamamlama / geri alma (Task, Drop) | **Tamamlandı** | `UpdateHabitProgressUseCase.toggleTask/incrementTask` (120-164) | Task sayacı azaltılamıyor (yalnızca artırma veya tamamen geri alma var) [Ç] |
| Zamanlayıcı (Grow) | **Kısmen tamamlandı** | `UpdateHabitProgressUseCase` start/pause/resume/finish, `HabitBuildCard.kt:36-91` | Hedef süre dolduğunda tamamlama yalnızca kart ekrandayken tetikleniyor. Arka planda bildirim veya tamamlama yok (PAT-012). |
| Takvim / geçmiş günleri işaretleme | **Kısmen tamamlandı** | `HomeCalendarSelector.kt`, pager; geçmiş günler düzenlenebilir, gelecek günler salt okunur (`HabitProjectionMapper.kt:17-29`) | Veri penceresi 3 ay geri ile 1 ay ileri arasında sabit. Daha eski tarihlerde tamamlanmış günler boş görünür (PAT-010). |
| Seri (streak) | **Kısmen tamamlandı** | `StreakCalculatorImpl.kt` + test dosyası (çalışmıyor) | `selectedDays` ve `createdAt` kullanıyor. Ana ekranın kullandığı `isScheduledOn` ile tutarsız (PAT-001). Gece yarısından sonra bayat kalıyor (PAT-009). |
| İstatistikler / profil (XP, seviye, grafikler) | **Kısmen tamamlandı** | `GetProfileStatsUseCase.kt`, `ProfileScreen.kt`, `ui/screens/profileScreen/components/*` | XP üç farklı yerde hesaplanıyor. Ana ekran ile profil farklı seviye gösterebilir (PAT-008). |
| Tüm alışkanlıklar listesi + arama | **Tamamlandı** | `HabitListViewModel.kt`, `HabitListScreen.kt` (hata durumu da var) | — |
| Ayarlar: sessiz saatler | **Tamamlandı** | `SettingsScreen.kt:211-260`, `HabitRepositoryImpl.updateQuietHours`, `AlarmReceiver.kt:53` | — |
| Tema (sistem/açık/koyu, dinamik renk) | **Tamamlandı** | `ThemeSelectionScreen.kt`, `UserPreferences.themeConfig`, `MainActivity.kt:60-91` | Splash arka planı koyu temada da beyaz (`res/values/themes.xml`). `values-night` klasörü boş. |
| Dil (en/tr/nb) | **Kısmen tamamlandı** | `LanguageSelectionScreen.kt`, `AppCompatDelegate.setApplicationLocales`, `locales_config.xml` | Çevirilerin yaklaşık %70'i eksik (lint 81 hata). 30 dosyada sabit metin var. |
| Onboarding | **Tamamlandı** | `OnboardingScreen.kt`, `MainViewModel.completeOnboarding` | — |
| Yedekleme: dışa/içe aktarma (JSON) | **Kısmen tamamlandı** | `Export/ImportBackupUseCase.kt`, `HabitRepositoryImpl.restoreBackupData` (transaction içinde), onay diyaloğu | İçe aktarma sonrasında hatırlatıcılar iptal edilmiyor ve yeniden planlanmıyor (PAT-007). Şema sürümü veya doğrulama yok. Gson, Kotlin null güvenliğini atlıyor. |
| Paylaş / puanla / destek e-postası | **Tamamlandı** | `ShareUtils.kt`, `ReviewUtils.kt`, `SupportUtils.kt` | Metinler sabit İngilizce |
| Günlük ipucu bildirimi | **Tamamlandı** | `PatternApplication.kt:37-50`, `DailyEngagementWorker.kt` | Sessiz saatlere uymuyor, kapatma ayarı yok, metinler sabit İngilizce |
| Ücretli özellikler (Pro) | **Yalnızca arayüz** | `utils/PremiumPlanScreen.kt` (sabit fiyatlar `$99.99/$29.99/$4.99`, satın alma butonu `:145` yalnızca `popBackStack`), `LockedProWrapper` hiçbir yerde kullanılmıyor, `NavHost` `isPro` parametresi kullanılmıyor | Play Billing bağımlılığı yok |
| Widget | **Yok** | Manifest'te `appwidget` yok, kodda yok | — |
| "Interval" (her X günde bir) sıklığı | **Başlanmış** | `FrequencyType.INTERVAL` ve `isScheduledOn` destekliyor (`domain/model/Habit.kt:75-78`) | UI'da seçilemiyor, hiçbir yerde atanmıyor |
| Bitiş tarihi (`endDate`) | **Başlanmış** | Entity ve domain'de alan var | UI veya iş akışı yok |

---

## 6. Kullanıcı akışı analizi

### Akış 1: Yeni alışkanlık oluşturma
`AddHabitScreen.onSaveAttempt` → `AddHabitViewModel.saveNewHabit` → `CreateHabitUseCase.execute` → `HabitRepository.upsertHabit` → `HabitDao.upsertHabit` → `ReminderManager.scheduleReminder` → `onSuccess` → `popBackStack`. **[D] Bağlı.**
- `selectedDays`, `daysOfWeekBitmask` ve `frequencyType` oluşturma anında tutarlı yazılıyor (`CreateHabitUseCase.kt:47-70`).
- Hata durumu: `catch (_: Exception) {}` (`AddHabitViewModel.kt:167`). Kullanıcı hiçbir geri bildirim almıyor ve ekranda kalıyor.
- Hatırlatıcı açılırken bildirim izni kontrol ediliyor ve gerekirse ayarlara yönlendiriliyor (`AddHabitScreen.kt:57-127`). Exact alarm izni hiç kontrol edilmiyor.
- Yükleniyor durumu yok. Çift dokunmaya karşı koruma yok [Ç]: `saveNewHabit` her çağrıda yeni bir coroutine başlatır, bu yüzden hızlı iki dokunuş iki kayıt oluşturabilir. **Manuel test gerekli.**

### Akış 2: Düzenleme ve ana ekrana yansıma
`EditHabitScreen` → `EditHabitViewModel.saveHabit` → `updateHabit` (transaction) → hatırlatıcı planlama veya iptal. **[D] Bağlı, ancak gün düzenlemesi kopuk:**
- `EditHabitScreen.kt:211-221`: `copy(...)` yalnızca `selectedDays` alanını güncelliyor. `daysOfWeekBitmask` ve `frequencyType` eski değerlerinde kalıyor.
- Ana ekran kartları `Habit.isScheduledOn()` ile seçiliyor ve bu fonksiyon bitmask kullanıyor (`HabitProjectionMapper.kt:20`, `domain/model/Habit.kt:60-80`). **Sonuç:** Kullanıcı günleri değiştirdiğinde ana ekran eski günleri göstermeye devam eder. Seri ve hatırlatıcı ise yeni günlere (`selectedDays`) göre çalışır.
- İsim, renk, emoji, süre ve hedef sayısı değişiklikleri yansıyor. `getAllHabitsStream` içindeki `distinctUntilChanged` bu alanları karşılaştırıyor (`HabitRepositoryImpl.kt:27-42`). Buna karşılık `startDate`, `endDate`, `frequencyType` ve `daysOfWeekBitmask` alanları karşılaştırmaya dahil değil. Bu alanlar ileride düzenlenebilir olursa değişiklikler akışa hiç yansımaz.
- Tür değiştirildiğinde yalnızca bugünün ilerlemesi sıfırlanıyor. Geçmiş kayıtlar eski türün semantiğiyle kalıyor [Ç].

### Akış 3: Tamamlama ve seri/istatistik güncellemesi
Kart → `HomeUiEvent.OnTaskToggle/OnTaskIncrement/OnTimer*` → `UpdateHabitProgressUseCase` (mutex + transaction) → `upsertDailyState` + `addXP` → Room Flow'ları → `GetHabitProjectionDataUseCase` (seri hesabı) → UI. **[D] Bağlı.**
- Seri hesabı, `isCompleted = 1` olan tüm tarihler üzerinden her emisyonda yeniden yapılıyor (`GetHabitProjectionDataUseCase.kt:36-42`).
- `today` değeri use case çağrıldığında bir kez yakalanıyor (`:26`). `HomeViewModel` gün değişince yalnızca `_todayFlow` değerini güncelliyor; projeksiyon akışı yeniden kurulmuyor. Bu yüzden gece yarısından sonra seri ve "risk altında" durumu ViewModel yeniden oluşana kadar bayat kalıyor [Ç].
- Hata durumu: `DailyLogRepositoryImpl` içindeki hatalar yalnızca `Log` ile kaydedilip yutuluyor (`:93-101`, `:116-122`, `:134-136`). UI'ya hata iletilmiyor.

### Akış 4: Hatırlatıcı açma → planlama → bildirim → kapama
`ReminderManager.scheduleReminder` → `AndroidReminderScheduler.schedule` (`ReminderUtils.calculateNextTrigger` → `setExactAndAllowWhileIdle`, izin yoksa `setAndAllowWhileIdle`) → `AlarmReceiver` (`goAsync`) → sessiz saat kontrolü → `NotificationHelper.showHabitReminder` → bir sonraki tetikleme yeniden planlanıyor. Kapatmada `cancelReminder` aynı `requestCode = habit.id` ve aynı action ile PendingIntent'i iptal ediyor. **[D] Bağlı.**
- Bildirime dokunulunca `HABIT_ID` ile detay ekranı açılıyor (`MainActivity.kt:117-123`). `onNewIntent` sadece `setIntent` yapıyor ve `LaunchedEffect(navController)` yeniden tetiklenmiyor. Ancak bildirimin `FLAG_ACTIVITY_CLEAR_TASK` bayrağı aktiviteyi yeniden oluşturduğu için pratikte çalışması muhtemel [Ç]. **Manuel test gerekli.**
- `targetSdk 35` ile Android 13+ cihazlarda `SCHEDULE_EXACT_ALARM` varsayılan olarak verilmez. Kullanıcıdan istenmediği için `ACTION_REQUEST_SCHEDULE_EXACT_ALARM` akışı yok ve hatırlatıcılar fiilen **inexact** çalışır; Doze modunda dakikalarca gecikebilir [Ç].

### Akış 5: Silme ve ilişkili kayıtların temizlenmesi
`HabitDetailsRoute` → `HabitDetailsViewModel.deleteHabit` → `HabitDao.deleteHabit` → FK `CASCADE` ile `habit_daily_state` kayıtları siliniyor → `cancelReminder`. **[D] Bağlı.**
- `onDelete` içinde `viewModel.deleteHabit()` ve hemen ardından `onBack()` çağrılıyor (`HabitDetailsRoute.kt:75-78`). İşlem `viewModelScope` üzerinde çalışıyor. Geri gidiş animasyonu bitip ViewModel temizlendiğinde iş tamamlanmamışsa iptal olabilir [Ç]. Bu yarış penceresi küçük ama var.
- Ekranda görünen bildirim kaldırılmıyor. `settings.totalXP` değerinden ilgili XP düşülmüyor.
- Alarm iptal edilemese bile `AlarmReceiver` habit `null` ise çıkıyor (`AlarmReceiver.kt:46`), yani güvenli.

### Akış 6: Yeniden başlatma, cihaz yeniden başlatma ve ekran döndürme
- **Uygulama yeniden başlatma [D]:** Tüm veri Room ve DataStore'da. Çalışan zamanlayıcı `active_session_start_ms` olarak saklanıyor ve duvar saatiyle devam ediyor (`UpdateHabitProgressUseCase.kt:172-185`).
- **Cihaz yeniden başlatma / saat ve saat dilimi değişikliği [D]:** `BootReceiver` `BOOT_COMPLETED`, `QUICKBOOT_POWERON`, `TIMEZONE_CHANGED` ve `TIME_SET` olaylarında tüm hatırlatıcıları yeniden planlıyor. Exact alarm izni sonradan verildiğinde (`ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`) ve uygulama güncellendiğinde (`MY_PACKAGE_REPLACED`) dinleyici yok.
- **Ekran döndürme [D]:** Manifest'teki `android:configChanges="...orientation|screenSize|..."` (`AndroidManifest.xml:41`) aktivitenin yeniden oluşmasını engelliyor. Bu yüzden döndürmede state korunur. Ancak process death senaryosu hiç ele alınmamış: kodda hiç `rememberSaveable` yok. Seçili tarih `SavedStateHandle` ile korunuyor (`HomeViewModel.kt:43`). Add/Edit form durumu ise yalnızca ViewModel'de tutulduğu için process death sonrasında kaybolur [Ç].

---

## 7. Teknik değerlendirme

### 7.1 Mimari ve kod kalitesi
- **[D] İyi:** Repository arayüzleri ve Hilt `@Binds` kullanımı var. Dispatcher'lar qualifier ile enjekte ediliyor (`DispatcherModule.kt`), ancak her yerde kullanılmıyor: `HabitListViewModel` ve `DailyLogRepositoryImpl` doğrudan `Dispatchers.Default` kullanıyor. Use case'ler tek sorumluluk etrafında toplanmış.
- **[D] Ölü kod:**
  - `di/DatabaseMigrations.kt`: `MIGRATION_1_2..4_5` tanımlı ama hiçbir yerde kullanılmıyor ve gerçek şemayla da uyumsuz (`accentColorHex` ↔ `accent_color_hex`).
  - `HabitDao.getTotalXP` / `DailyLogRepository.getTotalXPStream`: çağıran yok.
  - `HabitDao.deleteHabitById`, `getCompletedDatesForHabit`, `getDailyStatesFromDate`
  - `LockedProWrapper`, `NavHost(isPro)`
  - Lint'e göre 49 kullanılmayan resource
- **[D] Tekrar eden mantık:** XP formülü üç yerde tekrarlanıyor: `ExperienceUtils.calculateHabitXP`, `GetProfileStatsUseCase.getXPForHabit` (`:138-144`) ve SQL içinde `HabitDao.getTotalXP` (`:108-121`). Gün planlaması da iki modelde tutuluyor (PAT-001).
- **[D] Büyük dosyalar:** `EditHabitScreen.kt` (521 satır, ViewModel ve ekran aynı dosyada), `AddHabitScreen.kt` (491), `XPProgressChartCard.kt` (430), `HomeCalendarSelector.kt` (420).
- **[D] Yerleşim:** `utils/PremiumPlanScreen.kt` bir ekran olduğu hâlde `utils` paketinde duruyor.
- TODO/FIXME bulunmadı. Kodda "Staff Engineer", "Lead Expert", "Top 1%" gibi yorumlar çok fazla. Bazıları gerçek davranışla çelişiyor; örneğin `DatabaseModule.kt:29` ve `UpdateHabitProgressUseCase.kt:19`, ayrıntılar aşağıda.
- **[Ç]** `UpdateHabitProgressUseCase` scope'suz. Her enjeksiyonda yeni örnek oluşur, dolayısıyla `Mutex` ve `activeSessionElapsedStarts` yalnızca tek ViewModel içinde etkili. Şu an tek kullanıcı `HomeViewModel` olduğu için pratik etkisi düşük.

### 7.2 Compose ve UI
- **[D] İyi:** Tüm toplama işlemleri `collectAsStateWithLifecycle` ile yapılıyor; düz `collectAsState()` kullanımı yok. State hoisting uygulanmış (`AddHabitScreenContent`). UI modelleri `@Immutable` ve `ImmutableList` kullanıyor. Ana ve tüm alışkanlıklar listelerinde `LazyColumn` `key` ve `contentType` tanımlı (`HabitCards.kt:125-128`, `HabitListBody.kt:61-64`). Zamanlayıcı `produceState` ile yalnızca ilgili kartı güncelliyor.
- **[D] Sorun:** `HomeScreen.kt:52-59` içinde lifecycle observer `LaunchedEffect` ile ekleniyor ve **hiç kaldırılmıyor**. Ekran kompozisyondan her çıkıp girdiğinde yeni bir observer birikir ve eski observer'lar eski ViewModel referanslarını tutar. Doğru kalıp `AddHabitScreen.kt:58-70`'de zaten var (`DisposableEffect` + `removeObserver`).
- **[D] Liste anahtarları:** Anahtar `id_type_duration_taskCount` şeklinde. Tür veya süre değişince öğe "yeni" sayılıyor ve yerel state sıfırlanıyor. Bu kasıtlı görünüyor ama animasyon kesintisine yol açabilir [Ç].
- **[D] Sabit metinler:** 30 dosyada `Text("...")`, `text = "..."`, `contentDescription = "..."` veya `showSnackbar("...")` ile yazılmış sabit metin var. Örnekler: `AddHabitUiState.kt:42-46`, `AddHabitScreen.kt:133-138`, `DetailScreenViewModel.kt:101-142` (gün adları ve hedef etiketleri), `HabitDetailsRoute.kt:67`, `NotificationHelper.kt:28,31,80-81`, `DailyEngagementWorker.kt:23-28`, `PremiumPlanScreen.kt` ve `BackupViewModel.kt:28-38`.
- **[D] Ekran boyutları:** `WindowSizeClass` kullanımı yok. Tablet ve yatay düzen ele alınmamış.
- **[D] Erişilebilirlik:** 36 adet `semantics` / `contentDescription = null` kullanımı var. Kapsamlı bir erişilebilirlik incelemesi için TalkBack ile manuel test gerekli (**doğrulanamadı**).
- **[D] Ana thread:** Room sorguları suspend veya Flow; ağır hesaplamalar `flowOn(Default)` üzerinde. Ana thread'de DB erişimi görülmedi (`allowMainThreadQueries` yalnızca test modülünde var).

### 7.3 Room ve veri bütünlüğü
- **[D]** Entity'ler: `habits`, `habit_daily_state` (PK `habit_id+date`, FK CASCADE, `habit_id` index'li) ve `settings_table`. Sürüm 7, `exportSchema = true`. 1'den 7'ye kadar tüm şema JSON'ları repoda. Her adım için `AutoMigration` tanımlı. Şema dökümleri karşılaştırıldı ve kolon değişiklikleri spec'lerle tutarlı.
- **[D] Kritik ayar:** `DatabaseModule.kt:29` → `.fallbackToDestructiveMigration(false)` ve yanında "Safety: Never lose user data in prod" yorumu var. Room 2.8.4 kaynağına göre bu metot "Allows Room to destructively recreate database tables if Migrations ... are not found". Parametre yalnızca `dropAllTables` anlamına geliyor. Yani **yıkıcı fallback açık** ve yorum yanlış (PAT-002).
- **[D]** v6 → v7 sırasında `is_task_completed` kolonu `@DeleteColumn` ile siliniyor. Bu kolondaki değerlerin `is_completed` kolonuna taşındığına dair bir spec veya SQL yok (`AppDataBase.kt:55-59`). [Ç] v6 döneminde Task tamamlamaları yalnızca `is_task_completed` kolonuna yazıldıysa bu geçmiş kaybolmuştur. Bunu doğrulamak için v6 dönemindeki kodun git geçmişinden incelenmesi gerekir (**doğrulanamadı**).
- **[D]** v5 → v6 sırasında `start_date` varsayılanı `2024-01-01`, `frequency_type` varsayılanı `DAILY` ve `days_of_week_bitmask` varsayılanı `127` oldu. Mevcut `selected_days` değerinden veri taşıma yapılmamış. Bu yüzden eski alışkanlıklar her gün planlanmış sayılıyor (PAT-001).
- **[D] Transaction'lar:** İlerleme güncellemeleri, sessiz saatler, `addXP` ve geri yükleme `withTransaction` içinde çalışıyor. İyi.
- **[D] Migration testi:** Yalnızca `DatabaseMigrationTest.migrate1To2` var (instrumented, çalıştırılmadı). 2'den 7'ye kadar olan adımlar için test yok.
- **[D] Kırılgan dönüşümler:** `Converters.toHabitType` hata durumunda sessizce `BUILD` döndürüyor. `toBooleanList` hata durumunda boş liste döndürüyor. Bu boş liste, `StreakCalculatorImpl.kt:30,81,104` içindeki `selectedDays[i]` erişiminde `IndexOutOfBoundsException` hatasına yol açar (PAT-014). `DomainMappers.kt:48-50` içindeki `LocalDate.parse` ve `FrequencyType.valueOf` geçersiz veride crash verir.

### 7.4 Tarih ve seri mantığı
- **[D] Saklama:** Günlük durumlar yerel tarihe göre ISO `yyyy-MM-dd` string olarak tutuluyor. `createdAt` epoch milisaniye cinsinden ve `ZoneId.systemDefault()` ile tarihe çevriliyor. Hatırlatma saati `"HH:mm"`.
- **Saat dilimi değişikliği [Ç]:** Kayıtlar yerel tarih olduğu için genel davranış makul. Ancak `createdAtLocalDate` yeni saat dilimine göre bir gün kayabilir. Bu durumda serinin başlangıcı ve "kaçırılan gün" sayısı ±1 değişebilir.
- **Yaz saati [Ç]:** Seri, epoch-day aritmetiğiyle hesaplanıyor ve DST'den etkilenmiyor. Hatırlatıcı `ZonedDateTime.of(...)` kullanıyor: ileri saat geçişindeki boşlukta Java saati otomatik kaydırır, geri geçişte ilk denk gelen anı seçer. Kabul edilebilir.
- **Gece yarısı [D]/[Ç]:** `HomeViewModel` yalnızca `ON_RESUME` sırasında tarihi yeniliyor. `GetHabitProjectionDataUseCase` içindeki `today` ve 3 aylık/1 aylık pencere ise ViewModel ömrü boyunca sabit kalıyor (PAT-009).
- **Geçmişe dönük işaretleme [D]:** `startDate` ile bugün arasındaki geçmiş günler işaretlenebiliyor. Seri hesabı başlangıç olarak `startDate` değil `createdAt` kullanıyor. Migrate edilen alışkanlıklarda `startDate = 2024-01-01` olduğu için kartlar oluşturma tarihinden önce de görünüyor, ama bu günlerdeki işaretlemeler seriye sayılmıyor [Ç].
- **Kaçırılan gün [D]:** Planlı ama tamamlanmamış bir gün seriyi bozuyor, planlı olmayan günler atlanıyor. Bugün henüz tamamlanmadıysa seri dünden itibaren hesaplanıyor (bugün "grace" sayılıyor). Mantık doğru, ancak `selectedDays` kullanıyor.
- **Cihaz saatinin değiştirilmesi [Ç]:** Gelecek günlerin salt okunur olması `LocalDate.now()` değerine bağlı. Saat ileri alınarak gelecek günler işaretlenebilir. Zamanlayıcı canlıyken `elapsedRealtime` ile korunuyor, ancak uygulama yeniden başlatılınca duvar saatine düşüyor (`UpdateHabitProgressUseCase.kt:179-184`).

### 7.5 Hatırlatıcılar ve bildirimler
- **[D] Yöntem:** Habit hatırlatıcıları için `AlarmManager` (`setExactAndAllowWhileIdle` veya izin yoksa `setAndAllowWhileIdle`, `RTC_WAKEUP`) kullanılıyor. Günlük ipucu için WorkManager `PeriodicWorkRequest` (24 saat, `KEEP`) kullanılıyor.
- **[D] İzinler:** `POST_NOTIFICATIONS` ilk açılışta, onboarding'den hemen sonra isteniyor (`MainActivity.kt:129-137`) ve reddedilirse sonuç işlenmiyor. Ekleme ekranında ayarlara yönlendiren bir diyalog var. `SCHEDULE_EXACT_ALARM` beyan edilmiş ama kullanıcıdan hiç istenmiyor. `USE_EXACT_ALARM` yok. `RECEIVE_BOOT_COMPLETED` beyan edilmiş.
- **[D] Kanallar:** Uygulama açılışında iki kanal oluşturuluyor (`NotificationHelper.kt:40-60`). Kanal adları sabit İngilizce.
- **İzin reddedildiğinde [Ç]:** Alarm planlanıyor ve tetikleniyor, ancak `notify` sessizce hiçbir şey göstermiyor. Kullanıcıya "hatırlatıcılar kapalı" uyarısı verilmiyor (Settings ekranında bildirim izni durumu gösterilmiyor).
- **Habit silindiğinde [D]:** Alarm iptal ediliyor.
- **Yedekten içe aktarmada [D]:** Hatırlatıcılar ne iptal ediliyor ne de yeniden planlanıyor (`HabitRepositoryImpl.kt:95-105`, `ImportBackupUseCase.kt`). Eski id'lere ait alarmlar yeni verideki farklı alışkanlıklar için tetiklenebilir. Yeni alışkanlıkların alarmı ise uygulama yeniden başlatılana kadar kurulmaz; boot olmadan hiç kurulmaz (PAT-007).
- **Tekrarlama [D]:** Her tetiklemeden sonra `AlarmReceiver` bir sonraki planlı günü hesaplayıp yeniden planlıyor (`AlarmReceiver.kt:64`). `ReminderUtils.calculateNextTrigger` mantığı doğru ve JUnit5 ile testi var (derleme engeli nedeniyle çalıştırılamadı).
- **[Ç]** `goAsync()` ile `CoroutineScope(SupervisorJob()+IO)` her receiver örneğinde yeniden oluşturuluyor. Kabul edilebilir, ancak tüm exception'lar sessizce yutuluyor (`AlarmReceiver.kt:66-67`, `BootReceiver.kt:52-53`).
- **[D]** Hatırlatıcı planlaması `selectedDays` kullanıyor, ana ekran ise bitmask kullanıyor (PAT-001).

### 7.6 Test ve güvenilirlik
- **Unit (`app/src/test`) [D]:** `ExampleUnitTest`, `HabitDailyStateTest`, `HabitRecurrenceTest`, `StreakCalculatorTest` (JUnit4) ile `ReminderUtilsTest`, `CalendarMathProviderTest`, `HomeViewModelTest` (JUnit5). Derleme hatası nedeniyle **hiçbiri çalışmıyor**.
- **Instrumented (`app/src/androidTest`) [D]:** `ExampleInstrumentedTest`, `DatabaseMigrationTest` (yalnızca 1→2), `HabitE2ETest` (Hilt + Compose; ekle → ana ekran → tüm alışkanlıklar), `TestDatabaseModule` (in-memory) ve `HiltTestRunner`. **Çalıştırılmadı.** [Ç] `HabitE2ETest` onboarding'i atlamıyor. Temiz bir kurulumda `MainActivity` Onboarding ekranıyla açılacağı için "Add" düğmesi bulunamayabilir.
- **Test edilmeyen kritik alanlar:** DAO sorguları (`setTaskCompleted`, `incrementTaskCount`, CASCADE), 2→7 migration'ları, `UpdateHabitProgressUseCase` (XP ve zamanlayıcı durum makinesi), `EditHabitViewModel.saveHabit`, yedek dışa/içe aktarma, `AndroidReminderScheduler` / `BootReceiver`.
- **Crash riskleri [D]:** Kodda yalnızca 2 adet `!!` var ve ikisi de korunmuş durumda. Gerçek riskler başka yerde: `selectedDays[...]` indeksleme (PAT-014), `toColorInt()` (`DetailScreenViewModel.kt:86`), `LocalDate.parse` / `valueOf` (mapper'lar).
- **Sessizce yutulan hatalar [D]:** `AddHabitViewModel.kt:167`, `AlarmReceiver.kt:66`, `BootReceiver.kt:52`, `DailyLogRepositoryImpl` (3 yer), `Converters` (2 yer), `ReviewUtils.kt:38,57`.

### 7.7 Güvenlik, gizlilik ve yayına hazırlık
- **[D] Dışa açık bileşenler:** `MainActivity` (launcher, gerekli) ve `BootReceiver` (`exported=true`, sistem yayınları için gerekli). [Ç] `BootReceiver` herhangi bir uygulamanın göndereceği sahte `BOOT_COMPLETED` yayınıyla tetiklenebilir; tek etkisi alarmların yeniden planlanması olduğundan risk düşük. `AlarmReceiver` dışa kapalı.
- **[D] Yedekleme:** `allowBackup=true` ve kural dosyaları şablon hâlinde, yani her şey yedekleniyor. Alışkanlık verisi hassas sayılabilir (ör. bırakılmak istenen alışkanlıklar). Bilinçli bir karar verilmeli.
- **[D] Loglama:** `EditHabitScreen.kt:209` release'de de alışkanlık adını `Log.d` ile yazıyor.
- **[D] Release yapılandırması:** `isMinifyEnabled = false`, `signingConfig = debug` (`build.gradle.kts:32,37`). ProGuard kuralları boş. R8 açılırsa Gson ile serileştirilen `BackupDto` ve entity sınıfları için keep kuralı gerekecek [Ç].
- **[D] Uygulama kimliği:** `com.example.pattern`. Play Console `com.example` önekini kabul etmez.
- **[D] İkon:** Android Studio'nun varsayılan şablon ikonu kullanılıyor (`ic_launcher_background.xml` içinde `#3DDC84`, varsayılan foreground path'i).
- **[D] targetSdk 35.** Google'ın Play hedef API sayfasına göre 31 Ağustos 2026'dan itibaren yeni uygulamalar ve güncellemeler API 36 hedeflemeli. Bu tarih geçtiği için bu bir **yükleme engeli**.

### 7.8 Bağımlılıklar ve build sağlığı
- **[D]** `gradle.properties` içinde çok sayıda AGP uyumluluk bayrağı var: `android.builtInKotlin=false`, `android.newDsl=false`, `android.r8.strictFullModeForKeepRules=false`, `android.enableAppCompileTimeRClass=false` ve diğerleri. Bunlar AGP 9'un yeni varsayılanlarını kapatıyor; [Ç] AGP'nin gelecek sürümlerinde kaldırılabilirler.
- **[D]** `kotlin-android` eklentisi ile `builtInKotlin=false` birlikte kullanılıyor. AGP 9'da önerilen yol yerleşik Kotlin desteği.
- **[D]** Kodda iki farklı `hiltViewModel` import'u var: `MainActivity` `androidx.hilt.navigation.compose.hiltViewModel`, `HomeScreen` ise `androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel` kullanıyor.
- **[D]** `androidx-compose-ui-text` ve `ui-text-google-fonts` sürümleri BOM dışında sabitlenmiş (1.11.0). `material-icons-extended` 1.7.8 de BOM dışında; bu kütüphane büyük ve artık güncellenmiyor.
- **[D]** `navigationCompose 2.8.5` ve `kotlinxSerialization 1.7.3`, Kotlin 2.3 ve Compose BOM 2026.04 ile karşılaştırıldığında eski. Lint 15 adet "newer version" uyarısı verdi.
- **[D]** Test bağımlılıklarında JUnit4 ile JUnit5 karışık, vintage engine yok. `kspAndroidTest(hilt.compiler)` var ama `hilt-android-testing` için `testImplementation` yok.
- **[D]** Build iyi durumda. Gradle önerisi olarak configuration cache kapalı.

---

## 8. Önceliklendirilmiş bulgular

### PAT-001: Gün planlaması iki ayrı modelde tutuluyor ve düzenleme bunlardan birini bozuyor
- **Önem:** Yüksek · **Alan:** Veri / İş mantığı · **Tahmini iş:** M
- **Kanıt:** `EditHabitScreen.kt:211-221` yalnızca `selectedDays` alanını güncelliyor. `HabitProjectionMapper.kt:20` → `domain/model/Habit.kt:60-80` bitmask ve `frequencyType` kullanıyor. `StreakCalculatorImpl.kt:30,81,104`, `ReminderUtils.kt:21-41`, `GetProfileStatsUseCase.kt:72` ise `selectedDays` kullanıyor. v5→v6 migration'ı varsayılan değerlerle (`DAILY`, `127`) yapılmış, `selected_days` değerinden veri taşınmamış (`Habit.kt` entity `:56-63`, schema 6.json).
- **Sorun:** Düzenlemede günler değişince ana ekran eski günleri göstermeye devam ediyor. v6 öncesinden kalan alışkanlıklar ana ekranda her gün görünüyor, ama seri ve hatırlatıcı yalnızca seçili günleri dikkate alıyor.
- **Etki:** Kullanıcı planlanmamış günlerde kart görüyor, seri ve "risk altında" uyarıları ekrandaki görüntüyle çelişiyor, hatırlatıcılar farklı günlerde çalıyor.
- **Önerilen çözüm:** Tek bir kanonik model seçilmeli (örneğin bitmask + frequencyType). Diğer alan ondan türetilmeli veya kaldırılmalı. Edit akışı her iki alanı birlikte güncellemeli. Mevcut kayıtlar için `selected_days` → `days_of_week_bitmask`/`frequency_type` dönüşümü yapan bir migration (v8) ve bunun testi eklenmeli. Seri, istatistik ve hatırlatıcı tek bir `isScheduledOn` fonksiyonunu kullanmalı.

### PAT-002: `fallbackToDestructiveMigration(false)` yıkıcı migration'ı etkinleştiriyor
- **Önem:** Yüksek (şu an tetiklenen bir yol yok, ancak gerçekleşirse tüm kullanıcı verisi kaybolur) · **Alan:** Veri · **Tahmini iş:** S
- **Kanıt:** `di/DatabaseModule.kt:29`. Room 2.8.4 kaynak dokümantasyonu: "Allows Room to destructively recreate database tables if Migrations ... are not found"; parametre yalnızca `dropAllTables`.
- **Sorun:** Yorum "asla veri kaybetme" diyor, ama davranış tam tersi. Gelecekte migration'ı unutulmuş bir sürüm yükseltmesi veya sürüm düşürme (downgrade) olursa veritabanı sessizce silinir.
- **Etki:** Kalıcı ve geri alınamaz veri kaybı.
- **Önerilen çözüm:** Çağrı kaldırılmalı, böylece eksik migration crash ile hemen fark edilir. Her şema sürümü için migration testi CI'da zorunlu olmalı. Kullanılmayan `DatabaseMigrations.kt` dosyası da silinmeli.

### PAT-003: Unit testler derlenmiyor, JUnit4 testleri zaten keşfedilmiyor
- **Önem:** Yüksek · **Alan:** Test · **Tahmini iş:** S–M
- **Kanıt:** `testDebugUnitTest` çıktısı: `HomeViewModelTest.kt:72, 97, 105-113, 122, 149, 183...` (33 hata). `app/build.gradle.kts:61` `useJUnitPlatform()` kullanıyor. 4 test dosyası `org.junit.Test` import ediyor, vintage engine yok.
- **Sorun:** Seri ve tekrarlama testleri dahil hiçbir unit test çalışmıyor.
- **Etki:** Regresyonlar (ör. PAT-001) fark edilmeden kalıyor.
- **Önerilen çözüm:** `HomeViewModelTest` yeni constructor'a göre güncellenmeli veya geçici olarak devre dışı bırakılmalı. Ya testler tek framework'e (JUnit5) taşınmalı ya da `junit-vintage-engine` eklenmeli. Test sayısının sıfırdan büyük olduğu CI'da doğrulanmalı.

### PAT-004: Google Play yükleme engelleri
- **Önem:** Yüksek · **Alan:** Yayın · **Tahmini iş:** M
- **Kanıt:** `app/build.gradle.kts:17` (`com.example.pattern`), `:19` (`targetSdk = 35`), `:37` (`signingConfig = debug`), `:32` (`isMinifyEnabled = false`). Varsayılan launcher ikonu (`res/drawable/ic_launcher_*.xml`).
- **Sorun:** Play `com.example` kimliğini ve debug imzalı paketi kabul etmez. API 35 hedefi 31.08.2026 sonrası yeni yüklemeler için yetersiz.
- **Etki:** Uygulama mağazaya yüklenemez.
- **Önerilen çözüm:** Kalıcı bir uygulama kimliği seçilmeli; bu kimlik yayından sonra değiştirilemez. Release keystore ve Play App Signing kurulmalı. targetSdk 36'ya yükseltilip davranış değişiklikleri test edilmeli. Gerçek ikon hazırlanmalı. R8 açılıp Gson keep kuralları eklenmeli.

### PAT-005: Premium ekranı sahte satın alma sunuyor
- **Önem:** Yüksek · **Alan:** Yayın / Monetizasyon · **Tahmini iş:** L (gerçek billing) veya S (kaldırma)
- **Kanıt:** `utils/PremiumPlanScreen.kt:84-99` sabit fiyatlar içeriyor. `:145` `onClick = onPurchase` → `NavHost.kt:140-142` yalnızca `popBackStack` yapıyor. Billing bağımlılığı yok.
- **Sorun:** Kullanıcıya fiyat gösterilip "satın al" butonu sunuluyor ama hiçbir şey olmuyor.
- **Etki:** Play politika ihlali riski (yanıltıcı işlev) ve kullanıcı güveni kaybı.
- **Önerilen çözüm:** Yayından önce ya Play Billing ile uçtan uca entegre edilmeli ya da ekran ve giriş noktaları (`HomeTopBar`, Profile) gizlenmeli.

### PAT-006: Exact alarm izni hiç istenmiyor, hatırlatıcılar fiilen inexact
- **Önem:** Orta · **Alan:** Hatırlatıcı · **Tahmini iş:** S–M
- **Kanıt:** `AndroidReminderScheduler.kt:55-75`. `canScheduleExactAlarms()` false olunca `setAndAllowWhileIdle` kullanılıyor. Kodda `ACTION_REQUEST_SCHEDULE_EXACT_ALARM` geçmiyor (grep sonucu boş).
- **Sorun:** Android 13+ cihazlarda yeni kurulumlarda izin varsayılan olarak kapalı. Kullanıcı bunu bilmiyor.
- **Etki:** Hatırlatıcılar Doze modunda gecikebilir veya toplu gelebilir.
- **Önerilen çözüm:** Ya `USE_EXACT_ALARM` uygunluğu değerlendirilmeli (Play politikası bunu yalnızca alarm ve takvim uygulamalarına izin veriyor, alışkanlık uygulaması muhtemelen uygun değil) ya da hatırlatıcı açılırken kullanıcıya izin ekranı sunulmalı. `ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED` dinlenip yeniden planlama yapılmalı.

### PAT-007: Yedekten içe aktarmada hatırlatıcılar senkronize edilmiyor
- **Önem:** Orta · **Alan:** Hatırlatıcı / Veri · **Tahmini iş:** S
- **Kanıt:** `HabitRepositoryImpl.kt:95-105`, `ImportBackupUseCase.kt:19-35`, `BackupViewModel.kt:37` ("restart the app if changes are not visible").
- **Sorun:** Eski alarmlar iptal edilmiyor, yeni alışkanlıklar için alarm kurulmuyor. Ayrıca içe aktarılan veri doğrulanmıyor; Gson Kotlin null güvenliğini atlıyor.
- **Etki:** Yanlış veya eksik hatırlatıcılar ve bozuk yedekle olası crash'ler.
- **Önerilen çözüm:** Geri yüklemeden önce mevcut tüm alarmlar iptal edilmeli, sonra yeni verinin alarmları planlanmalı. Yedek dosyasına şema sürümü eklenmeli ve alanlar doğrulanmalı. Kullanıcıya yeniden başlatma gereksinimi bırakılmamalı.

### PAT-008: XP üç farklı kaynaktan hesaplanıyor ve değerler birbirinden sapabiliyor
- **Önem:** Orta · **Alan:** Veri / İstatistik · **Tahmini iş:** M
- **Kanıt:** Ana ekran `settings.totalXP` kullanıyor (`HomeViewModel.kt:46-49`; artımlı `addXP` çağrıları `UpdateHabitProgressUseCase.kt:103,116,138,161`, `EditHabitScreen.kt:244`). Profil geçmişten yeniden hesaplıyor (`GetProfileStatsUseCase.kt:46-58,138-144`). Detay ekranı ayrı topluyor (`DetailScreenViewModel.kt:80`). `HabitDao.getTotalXP` kullanılmıyor.
- **Sorun:** Alışkanlık silme, süre değiştirme veya tür değiştirme `settings.totalXP` değerini geçmişe göre düzeltmiyor.
- **Etki:** Ana ekrandaki seviye ile profildeki seviye farklı görünebilir.
- **Önerilen çözüm:** XP tek bir kaynaktan türetilmeli (tercihen geçmişten hesaplanan değer). Artımlı alan ya kaldırılmalı ya da yalnızca önbellek olarak kullanılmalı. Formül tek yerde tutulmalı.

### PAT-009: Gece yarısından sonra seri ve "bugün" bayat kalıyor
- **Önem:** Orta · **Alan:** İş mantığı · **Tahmini iş:** S
- **Kanıt:** `GetHabitProjectionDataUseCase.kt:26-28` (`today` ve pencere bir kez yakalanıyor). `HomeViewModel.kt:60` use case'i yalnızca bir kez çağırıyor. `refreshDateIfStale` (`:122-135`) yalnızca `_todayFlow` değerini güncelliyor.
- **Sorun:** Uygulama arka plandan dönse bile seri hesabındaki `today` güncellenmiyor.
- **Etki:** Yanlış seri veya "risk altında" durumu gösteriliyor.
- **Önerilen çözüm:** Projeksiyon akışı `todayFlow` ile `flatMapLatest` üzerinden yeniden kurulmalı. Gün değişimi `ACTION_DATE_CHANGED` veya bir zamanlayıcıyla da tetiklenmeli.

### PAT-010: Takvim veri penceresi sabit (−3 ay / +1 ay)
- **Önem:** Orta · **Alan:** UI / Veri · **Tahmini iş:** S–M
- **Kanıt:** `GetHabitProjectionDataUseCase.kt:27-33`. Pager 50.000 hafta boyunca kaydırılabiliyor (`HomeScreen.kt:102-110`).
- **Sorun:** 3 aydan eski günlerde tamamlanmış kayıtlar ekranda boş görünüyor. Kullanıcı bu günlerde işaretleme yaparsa DB'ye yazılıyor ama ekranda görünmüyor.
- **Etki:** Kullanıcı verisinin kaybolduğunu düşünebilir.
- **Önerilen çözüm:** Görünen haftaya göre dinamik aralık sorgusu yapılmalı veya geçmiş düzenleme sınırlandırılmalı.

### PAT-011: Lifecycle observer sızıntısı (HomeScreen)
- **Önem:** Orta · **Alan:** UI · **Tahmini iş:** S
- **Kanıt:** `HomeScreen.kt:52-59` (`LaunchedEffect` + `addObserver`, `removeObserver` yok).
- **Sorun ve etki:** Home'a her dönüşte yeni bir observer birikir. Eski ViewModel ve composable referansları bellekte kalır ve `OnResume` olayı birden fazla kez tetiklenir.
- **Önerilen çözüm:** `AddHabitScreen.kt:58-70`'deki gibi `DisposableEffect` ile kayıt kaldırılmalı.

### PAT-012: Grow zamanlayıcısının tamamlanması yalnızca UI ekrandayken tetikleniyor
- **Önem:** Orta · **Alan:** İş mantığı / Bildirim · **Tahmini iş:** M
- **Kanıt:** `HabitBuildCard.kt:79-91` (`LaunchedEffect(isTimerFinished)` → `onTimerFinished`).
- **Sorun:** Uygulama kapalıyken hedef süre dolarsa ne tamamlama ne de bildirim oluyor. Zamanlayıcı süresiz çalışmaya devam ediyor.
- **Etki:** Kullanıcı tamamlandığını bilmiyor. Hedef aşıldığında tamamlama, günler sonra karta bakıldığında o tarihe yazılıyor.
- **Önerilen çözüm:** Zamanlayıcı başlatıldığında bitiş anı için alarm veya foreground bildirim planlanmalı. Tamamlama domain katmanında yapılmalı.

### PAT-013: Lokalizasyon eksik (81 lint hatası, 30 dosyada sabit metin)
- **Önem:** Orta · **Alan:** UI / i18n · **Tahmini iş:** M
- **Kanıt:** `lintDebug` çıktısı (`MissingTranslation` ×81). Sabit metin örnekleri: `AddHabitUiState.kt:42-46`, `DetailScreenViewModel.kt:101-142`, `NotificationHelper.kt:28-31,80-81`, `DailyEngagementWorker.kt:23-28`.
- **Sorun ve etki:** tr/nb seçen kullanıcı İngilizce ve yerel dilin karışımını görüyor. Lint build'i bozuyor.
- **Önerilen çözüm:** Metinler `strings.xml` dosyasına taşınmalı. ViewModel ve bildirimlerde resource id veya `UiText` kalıbı kullanılmalı. Çeviriler tamamlanmalı.

### PAT-014: Bozuk `selectedDays` verisi crash'e yol açar
- **Önem:** Düşük (yalnızca bozuk veya içe aktarılmış veride) · **Alan:** Güvenilirlik · **Tahmini iş:** S
- **Kanıt:** `Converters.kt:22-29` hata durumunda boş liste döndürüyor. `StreakCalculatorImpl.kt:30,81,104` `selectedDays[index]` kullanıyor.
- **Önerilen çözüm:** Güvenli erişim (`getOrElse`) kullanılmalı ve veri içe aktarılırken doğrulanmalı. PAT-001 çözüldüğünde bu risk büyük ölçüde ortadan kalkar.

### PAT-015: Hatalar sessizce yutuluyor
- **Önem:** Düşük · **Alan:** Güvenilirlik · **Tahmini iş:** S
- **Kanıt:** `AddHabitViewModel.kt:167`, `AlarmReceiver.kt:66`, `BootReceiver.kt:52`, `DailyLogRepositoryImpl.kt:93-136`.
- **Önerilen çözüm:** Kullanıcıya görünen hata durumu (snackbar) gösterilmeli ve en azından log veya crash raporlama yapılmalı.

### PAT-016: Silme işlemi geri navigasyonla yarışıyor
- **Önem:** Düşük · **Alan:** Veri · **Tahmini iş:** S
- **Kanıt:** `HabitDetailsRoute.kt:75-78`, `DetailScreenViewModel.kt:66-74`.
- **Önerilen çözüm:** Silme uygulama kapsamındaki bir scope'ta çalıştırılmalı ya da navigasyon, silme tamamlandıktan sonra (bir olay ile) yapılmalı.

### PAT-017: Process death sırasında form verisi kayboluyor
- **Önem:** Düşük · **Alan:** UI · **Tahmini iş:** S–M
- **Kanıt:** Kodda `rememberSaveable` 0 kez geçiyor. Add/Edit form durumu yalnızca `MutableStateFlow` içinde. `AndroidManifest.xml:41` configChanges ile döndürmede yeniden oluşturmayı bastırıyor.
- **Önerilen çözüm:** Form durumu `SavedStateHandle` ile korunmalı. `configChanges` bayraklarının gerekliliği yeniden değerlendirilmeli.

### PAT-018: Repo hijyeni ve ölü kod
- **Önem:** Düşük · **Alan:** Bakım · **Tahmini iş:** S
- **Kanıt:** `.kotlin/errors/*.log`, `.artifacts/`, `app/.artifacts/` ve bazı `.idea` dosyaları takipte. `Allota/` iç içe bir repo. Kullanılmayan `DatabaseMigrations.kt`, `LockedProWrapper`, DAO metotları ve 49 resource var. README'deki LICENSE bağlantısı kırık, kod örneği gerçek API'yle uyuşmuyor.
- **Önerilen çözüm:** `.gitignore` güncellenmeli, takip edilmemesi gereken dosyalar index'ten çıkarılmalı, ölü kod temizlenmeli ve README düzeltilmeli.

### PAT-019: Alışkanlık adı release'de loglanıyor
- **Önem:** Düşük · **Alan:** Gizlilik · **Tahmini iş:** S
- **Kanıt:** `EditHabitScreen.kt:209`.
- **Önerilen çözüm:** Log kaldırılmalı veya yalnızca debug build'de bırakılmalı.

### PAT-020: Günlük ipucu bildirimi sessiz saatlere uymuyor ve kapatılamıyor
- **Önem:** Düşük · **Alan:** Bildirim / UX · **Tahmini iş:** S
- **Kanıt:** `DailyEngagementWorker.kt:22-38` sessiz saat kontrolü yapmıyor. Ayarlarda bu bildirim için bir seçenek yok.
- **Önerilen çözüm:** Sessiz saat kontrolü ve ayarlarda bir anahtar eklenmeli. Bildirim metinleri lokalize edilmeli.

---

## 9. Güçlü yönler (korunmalı)
- **Room şema disiplini:** `exportSchema = true`, 1'den 7'ye kadar tüm şema JSON'ları repoda ve auto-migration spec'leri var. FK CASCADE ve index tanımlı.
- **Transaction kullanımı:** Durum ve XP güncellemeleri ile geri yükleme `withTransaction` içinde atomik çalışıyor.
- **Reaktif SSOT:** UI doğrudan Room Flow'larından besleniyor. `stateIn(WhileSubscribed(5000))` ve `collectAsStateWithLifecycle` tutarlı biçimde kullanılmış.
- **Compose performans bilinci:** `@Immutable` modeller, `ImmutableList`, `LazyColumn` key/contentType tanımları ve zamanlayıcıyı kart düzeyine izole eden `produceState`.
- **Zamanlayıcı modeli:** `accumulated + activeSessionStart` deseni ve canlıyken `elapsedRealtime` ile saat değişikliğine karşı koruma.
- **Hatırlatıcı altyapısı:** Boot, saat ve saat dilimi değişikliğinde yeniden planlama yapılıyor. `goAsync()` kullanılıyor, `FLAG_IMMUTABLE` ayarlı. `ReminderUtils` saf fonksiyon ve test edilebilir.
- **Hilt + WorkManager entegrasyonu** doğru kurulmuş: varsayılan başlatıcı kaldırılmış ve `Configuration.Provider` uygulanmış.
- **Ayarlar ekranı** tamamen string resource kullanıyor ve içe aktarma için onay diyaloğu var.
- **Gizli bilgi sızıntısı yok:** `local.properties` gitignore'da, keystore veya API anahtarı bulunamadı.

---

## 10. Yayına hazırlık

### Google Play'e çıkış engelleri (zorunlu)
1. `applicationId` `com.example.*` olamaz (PAT-004).
2. Release imzası debug keystore ile yapılıyor; upload key ve Play App Signing gerekli (PAT-004).
3. `targetSdk` en az 36 olmalı (31.08.2026'dan beri yeni uygulama ve güncellemeler için zorunlu) (PAT-004).
4. Sahte satın alma ekranı kaldırılmalı ya da gerçek Billing entegre edilmeli (PAT-005).
5. Varsayılan launcher ikonu değiştirilmeli. Bu teknik bir engel değil, ancak mağaza kalitesi açısından fiilen engel.

### Kontrol listesi
- [ ] Kalıcı uygulama kimliği ve namespace
- [ ] Release keystore, `signingConfigs.release` (gizli bilgiler repoya girmemeli)
- [ ] `targetSdk 36` ve Android 16 davranış değişikliklerinin testi
- [ ] `isMinifyEnabled = true`, `isShrinkResources = true`, Gson/Room için keep kuralları ve release build'in elle test edilmesi
- [ ] `versionCode`/`versionName` stratejisi
- [ ] Uygulama ikonu (adaptive + monochrome), splash'in koyu tema desteği
- [ ] **Gizlilik politikası:** Uygulama veriyi cihazda tutuyor ve ağ izni yok. Yine de Play, Data Safety formu ve gizlilik politikası bağlantısı istiyor. Destek e-postası ve yedek dosyasının dışa aktarımı da politikada açıklanmalı.
- [ ] Data Safety formu: veri toplanmıyor / paylaşılmıyor (doğrulanmalı)
- [ ] `allowBackup` ve `data_extraction_rules` bilinçli olarak yapılandırılmalı
- [ ] Bildirim ve exact alarm izin akışı ile reddedilme durumunda kullanıcıya bilgi verilmesi
- [ ] Çeviriler tamamlanmalı veya desteklenmeyen diller `locales_config`'ten çıkarılmalı
- [ ] Lint hatasız, unit ve instrumented testler yeşil
- [ ] Release'de debug loglar kaldırılmalı
- [ ] Mağaza materyalleri (ekran görüntüleri, açıklama) ve içerik derecelendirmesi

---

## 11. Yol haritası

### Hemen (temel güvenilirlik)
1. **Test altyapısını onar (PAT-003):** `HomeViewModelTest` güncellenmeli, JUnit sürümü tekilleştirilmeli, `testDebugUnitTest` yeşile döndürülmeli. *Sonraki tüm işler için güvenlik ağı olduğundan ilk sırada.*
2. **Destructive fallback'i kaldır (PAT-002)** ve 1→7 tüm migration yolları için migration testleri ekle.
3. **Gün planlaması modelini tekilleştir (PAT-001):** Önce mevcut davranışı testlerle sabitle (madde 1'e bağlı), sonra v8 veri migration'ını, Edit düzeltmesini ve seri/hatırlatıcı/istatistik hizalamasını yap.
4. **HomeScreen observer sızıntısını kapat (PAT-011)** ve **gün değişimini düzelt (PAT-009).**

### Yayından önce
5. XP için tek kaynak (PAT-008). PAT-001'den sonra yapılmalı, çünkü planlama modeline bağlı.
6. Hatırlatıcı izin akışı (PAT-006), yedek geri yüklemede alarm senkronizasyonu ve yedek doğrulama (PAT-007).
7. Lokalizasyon ve lint temizliği (PAT-013, PAT-020).
8. Hata görünürlüğü (PAT-015), silme yarışı (PAT-016), form state'inin korunması (PAT-017), log temizliği (PAT-019).
9. Premium kararı: kaldır veya Billing ekle (PAT-005).
10. Release yapılandırması: uygulama kimliği, imza, targetSdk 36, R8, ikon, gizlilik politikası (PAT-004, Bölüm 10).
11. Takvim veri penceresi (PAT-010) ve arka planda zamanlayıcı tamamlama (PAT-012).
12. DAO, use case ve Compose E2E testleri. `HabitE2ETest` onboarding'i atlayacak şekilde güncellenmeli.

### Yayından sonra
13. Ölü kod ve repo hijyeni (PAT-018). Ayrıca AGP 9 uyumluluk bayraklarının azaltılması, bağımlılık güncellemeleri (Navigation, serialization) ve `material-icons-extended` bağımlılığının küçültülmesi.
14. INTERVAL sıklığı ve `endDate` özelliklerinin UI ile tamamlanması.
15. Tablet/yatay düzen (`WindowSizeClass`) ve erişilebilirlik iyileştirmeleri.
16. Widget, bulut yedekleme gibi yeni özellikler.

---

## 12. Doğrulanamayanlar ve açık sorular

**Doğrulanamayanlar:**
- **Instrumented testler** (`connectedDebugAndroidTest`) çalıştırılmadı. Emülatörde `com.example.pattern` kurulu olduğu için test sonrası kaldırma işlemi verisini silebilirdi. Geliştirici bunu veri kaybını göze alabileceği bir emülatörde çalıştırmalı.
- **Unit test sonuçları:** Derleme hatası nedeniyle hiçbir testin mantıksal sonucu bilinmiyor.
- **v6→v7 `is_task_completed` veri kaybı:** v6 döneminde Task tamamlamalarının hangi kolona yazıldığı git geçmişinden kontrol edilmeli.
- **Bildirime dokunarak detay ekranına geçiş**, uygulama açıkken veya arka plandayken: manuel test gerekli.
- **Exact alarm izni olmadan hatırlatıcı gecikmesi:** Doze modunda gerçek cihazda test gerekli.
- **Çift dokunuşla iki alışkanlık oluşması** (Add ekranında hızlı kaydet): manuel test gerekli.
- **Erişilebilirlik** (TalkBack, font ölçeği) ve **koyu tema görsel kalitesi:** manuel test gerekli.
- **Release build:** `assembleRelease` çalıştırılmadı. R8 kapalı olduğu için minify sorunları şu an ortaya çıkmaz.

**Geliştiriciye açık sorular:**
1. Gün planlaması için hangi model kanonik olacak: `selectedDays` mi, bitmask + `frequencyType` mi? INTERVAL ve `endDate` ürün planında var mı?
2. Yayında bulunan veya test kullanıcılarına dağıtılmış bir sürüm var mı? Varsa hangi DB sürümüyle? Bu, migration önceliğini belirler.
3. Premium/Pro özellikleri ilk sürümde olacak mı? Hangi özellikler kilitlenecek?
4. `Allota/` klasörü bu projeye mi ait? Repoya mı alınmalı, yoksa dışarı mı taşınmalı?
5. `.artifacts/` klasörlerinin repoda tutulması bilinçli mi?
6. Hatırlatıcıların saniyesi saniyesine doğru çalışması bir ürün gereksinimi mi? (`USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM` stratejisini belirler.)
7. Norveççe (nb) desteği ilk sürümde gerekli mi, yoksa yalnızca en/tr ile mi çıkılacak?
8. Geçmiş günlerin işaretlenmesine sınır konulmalı mı (ör. son 7 gün)?
