# Katman 0 denetimi: yayın kapısı ve güvenlik ağı

- **Tarih:** 2026-12-11
- **Denetlenen commit:** `543b668` (`feature/production-hardening`, `origin` ile aynı)
- **Kapsam:** Yalnızca denetim yapıldı. Kod, Gradle dosyaları ve manifest değiştirilmedi.

**İşaretler**
- **[D] doğrulanmış:** Dosyada okundu ya da komutla görüldü; kanıtı yanında.
- **[Ç] çıkarım:** Kanıta dayanıyor ama doğrudan gözlenmedi.

## Karar

**Pattern yayına hazır değil.**

Release build hatasız derleniyor ve R8 sonrası çalışıyor. Test emülatöründe şunları denedim, hiçbirinde çökme ya da bozuk JSON görülmedi:
- alışkanlık ekleme ve tamamlama,
- Insights kilidi,
- paywall,
- yedek alma ve geri yükleme.

Native kütüphaneler 16 KB uyumlu, release'de debug kodu yok.

Ama dört engel Play'e yüklemeyi ya da güvenli yayını durduruyor:
1. Uygulama kimliği hâlâ `com.example.pattern`. Play bu önekle uygulama kabul etmiyor.
2. Release, debug anahtarıyla imzalanıyor.
3. Room, şema geçişi bulamazsa veritabanını silip baştan kuruyor (`fallbackToDestructiveMigration`). Bu ayar açıkken ilk sürümden sonra her şema hatası kullanıcı verisini sildirebilir.
4. Gizlilik politikası ve koşullar URL'leri boş, bu yüzden release build bilinçli olarak duruyor.

Engellerden sonra en önemli iki iş var:
- Uygulama içi dil seçicinin Play kurulumunda çalışmaması riski: dil paketleri bölünüyor.
- Android otomatik yedeklemesinin şablon halinde kalması: Pro önbelleği dahil her şey yedekleniyor.

İşin büyük kısmı S/M boyutunda. Kimlik değişikliğinde Kotlin paketleri de yeniden adlandırılırsa o iş L olur.

## Bulgular

**Önem dereceleri**
- **Engel:** Yayın yapılamaz.
- **Yüksek:** Yayından önce çözülmeli.
- **Orta:** İlk sürümden önce çözülmesi iyi olur.
- **Düşük:** İyileştirme.

| ID | Önem | Başlık | Kanıt | Çözüm | İş |
|---|---|---|---|---|---|
| L0-01 | Engel | Uygulama kimliği `com.example.pattern` | [D] `app/build.gradle.kts:19` `applicationId = "com.example.pattern"`. Etkilenen yerlerin tam listesi §1'de. | Kimliği kendi alan adınla değiştir. Namespace'i ve isteğe bağlı olarak paketleri de değiştir. | M (paketlerle L) |
| L0-02 | Engel | Release debug anahtarıyla imzalanıyor | [D] `app/build.gradle.kts:38` `signingConfig = signingConfigs.getByName("debug")`. [D] `local.properties` içinde yalnızca `sdk.dir` var; keystore ayarı yok. | Bir `release` signingConfig ekle. Keystore yolu ve şifreleri ortam değişkenlerinden ya da `~/.gradle/gradle.properties`'ten okunsun, repoya girmesin. Play App Signing ve upload key kullan. | M |
| L0-03 | Engel | Veritabanını silen geçiş açık | [D] `di/DatabaseModule.kt:29-32` `.fallbackToDestructiveMigration(false)`. Koddaki yorum da "yalnızca ilk sürüme kadar kabul edilebilir" diyor. | İlk sürümden önce kaldır. Bundan sonra her şema değişikliği bir `Migration` ve testiyle gelsin; `exportSchema = true` ve `app/schemas/.../1.json` hazır. | S |
| L0-04 | Engel | Hukuki URL'ler boş | [D] `gradle.properties:16-17` boş. [D] Release build `checkLegalLinks` ile duruyor (önceki oturumda doğrulandı, bu denetimde URL'ler yalnızca `-P` ile verildi). | Sayfalar hazır olunca değerleri `gradle.properties`'e yazıp commit et (senin kararın). | S |
| L0-05 | Yüksek | Dil paketleri bölünüyor, uygulama içi dil seçici var | [D] `app/build.gradle.kts` içinde `bundle { language { enableSplit … } }` yok. [D] AAB'deki `BundleConfig.pb` içinde `splits_config` boş, yani bundletool varsayılanı geçerli: dil, yoğunluk ve ABI'ye göre bölüyor. [D] `res/xml/locales_config.xml` en/tr/nb. [Ç] Play'den kurulumda cihaz dili İngilizce olan biri Türkçe'yi seçerse `values-tr` cihazda olmayabilir ve metinler İngilizce kalır. | `android { bundle { language { enableSplit = false } } }`. Üç dil için boyut etkisi küçük (§3). | S |
| L0-06 | Yüksek | Otomatik yedekleme şablon halinde, her şey yedekleniyor | [D] `AndroidManifest.xml:11-13` `allowBackup="true"`. [D] `res/xml/backup_rules.xml` ve `data_extraction_rules.xml` yalnızca yorum içeriyor. [D] Release'de `pkgFlags=[… ALLOW_BACKUP]`. | Neyin yedekleneceğine karar ver (§5), sonra iki dosyayı aynı kurallarla doldur. En azından `pro_access` DataStore'unu dışarıda bırak. | S |
| L0-07 | Orta | `targetSdk` derleme SDK'sının gerisinde | [D] `app/build.gradle.kts:16,21` `compileSdk = 37`, `targetSdk = 36`. [D] Lint `OldTargetApi`. [Ç] Play'in yeni uygulamalar için hedef API alt sınırı her yıl yükseliyor; yükleme tarihindeki sınırı kontrol et. | 37'ye geç ve davranış değişikliklerini test et, ya da yayın tarihindeki Play sınırına göre 36'da kal. | M |
| L0-08 | Orta | Sürümleme sabit | [D] `app/build.gradle.kts:22-23` `versionCode = 1`, `versionName = "1.0"`. | §1'deki stratejiyi uygula. | S |
| L0-09 | Orta | CI yok | [D] Repoda `.github/` yok. | §6'daki workflow'u ekle. | S |
| L0-10 | Orta | Bağımlılıklar biraz eski | [D] Sürüm tablosu §4'te. Lint'te 16 güncelleme uyarısı var. | §4'teki sırayla, ayrı commit'lerde güncelle. | S–M |
| L0-11 | Orta | Hatırlatıcı intent action'ı iki yerde elle yazılmış | [D] `data/scheduler/AndroidReminderScheduler.kt:52` ve `data/receiver/AlarmReceiver.kt:39` `"com.example.pattern.ACTION_REMINDER"`. Receiver dışa açık değil (`AndroidManifest.xml:22-24`), yani güvenlik açığı yok. | Tek bir sabite taşı; kimlik değişince ikisi birlikte değişsin. Hatırlatıcılar (madde 5) ertelendi, o işle birlikte yapılabilir. | S |
| L0-12 | Düşük | Yedek biçimi Kotlin alan adlarına bağlı | [D] `proguard-rules.pro:7-8` `BackupDto`'yu ve `data.local.entity.**`'yi tamamen tutuyor. [D] `BackupDto` `@SerializedName` kullanıyor ama entity'ler kullanmıyor. Yedek JSON'u `accentColorHex`, `scheduledDays` gibi düz alan adlarıyla yazılıyor. [D] R8 sonrası yedek alıp geri yükleme çalıştı (§3). | Bugün sorun yok. Bir entity alanının adı değişirse eski yedekler okunamaz. Entity yerine `@SerializedName`'li ayrı yedek DTO'ları kullanmak sonraki iş. | M |
| L0-13 | Düşük | Play Billing olmayan cihazda ödeme mesajı çağrısı 15 sn bekliyor | [D] Emülator logcat: `W ProRepository: Payment messages unavailable … Timed out waiting for 15000 ms`. Aynı açılışta restore hemen `Billing response 3` ile döndü. [Ç] İlk bağlantı başarısız olunca ikinci `startConnection` cevap vermiyor olabilir. | Kullanıcıya görünen bir etkisi yok; arka planda düşüyor. Billing kurulum sonucu `BILLING_UNAVAILABLE` ise bunu hatırlayıp hemen dönmek değerlendirilebilir. | S |
| L0-14 | Düşük | `.gitignore` imza dosyalarını kapsamıyor | [D] `.gitignore` içinde `*.jks`, `*.keystore`, `keystore.properties` yok. [D] `git check-ignore` bu adların hiçbirini eşleştirmedi. | L0-02'den önce bu desenleri ekle. | S |
| L0-15 | Düşük | Kesin alarm izni | [D] `AndroidManifest.xml:7` `SCHEDULE_EXACT_ALARM`. [D] `AndroidReminderScheduler.kt:31,63-64` izin yoksa geri çekiliyor. [Ç] Play beyanı `USE_EXACT_ALARM` için zorunlu, `SCHEDULE_EXACT_ALARM` için değil, ama Data safety ve izin formlarında açıklanmalı. | Hatırlatıcı işinde (madde 5) yeniden değerlendir. | S |

Release'de debug kodu yok [D]:
- Release dex'inde `Pretend Pro`, `OverridingProRepository` ve `ProOverrideStore` için 0 eşleşme var.
- `mapping.txt` içinde `com.example.pattern.debug` için 0 eşleşme var.
- Emülatörde `pkgFlags` içinde `DEBUGGABLE` yok.

Loglar yalnızca `Log.w` ve `Log.e`: 9 dosyada 15 çağrı var, `Log.d`, `Log.v` ya da `println` yok [D].

## 1. Uygulama kimliği ve sürümleme

### Kimlik değişirse etkilenen yerler

**Kimliğin kendisi; mutlaka değişmeli** [D]:
- `app/build.gradle.kts:19` `applicationId = "com.example.pattern"`.

**Değişmesi önerilir; değişirse birlikte değişmeli** [D]:
- `app/build.gradle.kts:15` `namespace = "com.example.pattern"`. `R` ve `BuildConfig` paketi bu.
- `app/build.gradle.kts:24` `testInstrumentationRunner = "com.example.pattern.runner.HiltTestRunner"`.
- `app/proguard-rules.pro:7` `com.example.pattern.data.model.BackupDto`.
- `app/proguard-rules.pro:8` `com.example.pattern.data.local.entity.**`. Paket değişip bu kural kalırsa R8 entity alanlarını yeniden adlandırır ve yedekler bozulur. **En riskli satır bu.**
- `data/scheduler/AndroidReminderScheduler.kt:52` ve `data/receiver/AlarmReceiver.kt:39`: `"com.example.pattern.ACTION_REMINDER"`.
- `app/src/androidTest/java/com/example/pattern/ExampleInstrumentedTest.kt:22` paket adını `"com.example.pattern"` diye bekliyor. Bu şablon test ya silinmeli ya güncellenmeli.

**Kaynak paketleri** [D]: `com/example/pattern` dizini altı kaynak kümesinde var:

| Kaynak kümesi | Kotlin dosyası |
|---|---|
| `main` | 263 |
| `test` | 61 |
| `debug` | 6 |
| `androidTest` | 6 |
| `release` | 2 |
| `testDebug` | 1 |

Bunlara `package` ve `import` satırları da dahil. `ArchitectureTest` paket adlarına bakıyorsa onun da güncellenmesi gerekir [Ç].

**Kendiliğinden doğru kalanlar** [D]:
- `AndroidManifest.xml:61` `${applicationId}.androidx-startup`.
- Manifest'teki göreli adlar (`.PatternApplication`, `.MainActivity`, `.data.receiver.*`). Bunlar namespace'e göre çözülüyor.

**Veride iz bırakanlar** [Ç]:
- DataStore dosyaları (`user_prefs`, `pro_access`) ve `habit_database` uygulamaya özel dizinde duruyor. Kimlik değişince yeni bir uygulama sayılır ve veri taşınmaz.
- Kullanıcı olmadığı için sorun değil (bkz. "App not released").

### Sürümleme önerisi
- **`versionName`:** SemVer, `MAJOR.MINOR.PATCH`. İlk Play sürümü `1.0.0`.
- **`versionCode`:** `MAJOR * 10000 + MINOR * 100 + PATCH`, ör. `1.0.0 → 10000`, `1.2.3 → 10203`.
  - Okunabilir, her zaman artar ve sürüm adından türetilir.
  - Aynı sürümün ikinci yüklemesi gerekirse (iç test) PATCH artırılır.
- Değerler `gradle.properties` içinde `pattern.versionName` olarak tutulabilir; `versionCode` build script'te hesaplanır.
- CI ileride `-P` ile ezebilir. Play'e giden her AAB için git'te `v1.0.0` gibi bir etiket olsun.
- **Alternatif:** CI çalışma numarası (`GITHUB_RUN_NUMBER`). Bu yöntem otomatik ama yerel build ile CI build'inin kodlarını ayırmak zorlaşır; bu yüzden ilk öneri daha uygun.

## 2. Release yapılandırması ve imza

### İmza
- **[D]** `signingConfig` debug anahtarına bağlı: `app/build.gradle.kts:38`.
- **[D]** Repoda ya da `local.properties`'te keystore yolu veya şifresi okuyan bir yapı yok.
- **Önerilen yapı:** Değerler şu sırayla okunsun:
  1. Ortam değişkeni (`PATTERN_UPLOAD_STORE_FILE`, `..._STORE_PASSWORD`, `..._KEY_ALIAS`, `..._KEY_PASSWORD`),
  2. yoksa `~/.gradle/gradle.properties`.
- Değerler eksikse:
  - `bundleRelease` net bir hatayla dursun (`checkLegalLinks` gibi),
  - `assembleDebug` etkilenmesin.
- CI'da keystore base64 secret olarak saklanır ve çalışma sırasında geçici dosyaya açılır.

### Küçültme ve hata ayıklama
- **[D]** `isMinifyEnabled = true`, `isShrinkResources = true` (`app/build.gradle.kts:32-33`).
- **[D]** `isDebuggable` ayarlanmamış; release varsayılanı `false`. Emülatörde `DEBUGGABLE` bayrağı yok.

### Keep kuralları (`proguard-rules.pro`)

| Kütüphane | Durum |
|---|---|
| Gson | [D] Tek yansıma kullanan yer yedek: `BackupRepositoryImpl.kt:34,43`, `BackupDto::class.java`. `BackupDto` ve entity'ler tamamen tutuluyor (`proguard-rules.pro:7-8`). Mapping'de `BackupDto` ve `data.local.entity.*` adları korunmuş. R8'li APK'da yedek alma ve geri yükleme çalıştı. **Yeterli.** `TypeToken` ya da genel tipli bir `fromJson` yok. |
| Room | [D] Entity'ler zaten tutuluyor; `HabitDao_Impl` derleme zamanında üretiliyor. [Ç] Room kendi consumer kurallarını getiriyor. Ekleme ve tamamlama sorunsuz çalıştı. **Yeterli.** |
| kotlinx.serialization | [D] `@Serializable` sınıflar: `Destinations.kt`, `HabitFormInput.kt`, `LibrariesDto.kt`. Mapping'de `Destination$EditHabit$$serializer` ve `Companion` var. Navigasyon (detay, düzenleme, paywall) çalıştı. [Ç] Plugin ve kütüphane kuralları yeterli. **Yeterli.** |
| Hilt | [Ç] Hilt ve Dagger kuralları kütüphaneyle geliyor. [D] Uygulama açıldı, tüm ViewModel'ler oluştu. **Yeterli.** |
| Play Billing | [Ç] `billing-ktx` kendi kurallarını getiriyor. [D] `BillingClient` bağlandı ve `Billing response 3` döndü (emülatörde Play hesabı yok); paywall hata durumuna geçti. Gerçek satın alma test edilmedi. **Yeterli görünüyor.** Gerçek kanıt iç test kanalında alınmalı. |

`-keepattributes SourceFile,LineNumberTable` var, yani crash raporları mapping ile okunabilir. Play'e her AAB ile `mapping.txt` yüklenmeli; AGP bunu AAB içine koyuyor [Ç].

### Dil bölme
Bkz. L0-05.
- [D] `enableSplit` hiçbir yerde ayarlanmamış ve AAB'nin `BundleConfig.pb` dosyasında `splits_config` boş.
- [D] `AppLocalesMetadataHolderService` (`AndroidManifest.xml:50-57`) ve `locales_config` doğru kurulu.
- [Ç] Sorun yalnızca Play'den kurulumda görülür; bu denetimdeki APK testi bunu göstermez.

## 3. Release build'in gerçekten çalışması

Geçici URL'ler yalnızca `-P` ile verildi; hiçbir dosyaya yazılmadı:
```
-Ppattern.privacyPolicyUrl=https://example.com/privacy-audit -Ppattern.termsUrl=https://example.com/terms-audit
```
Denetim sonunda `git status` temizdi.

| Ölçüm | Sonuç |
|---|---|
| `assembleRelease`, tüm görevler yeniden (`--rerun-tasks --no-build-cache`) | [D] BUILD SUCCESSFUL, 3 dk 30 sn, 58 görev |
| `assembleRelease bundleRelease` birlikte, tüm görevler yeniden (iki ölçüm) | [D] 4 dk 4 sn ve 4 dk 7 sn |
| `bundleRelease`, `assembleRelease`'ten sonra | [D] 2 sn (büyük kısmı güncel) |
| `app-release.apk` | [D] 3 367 174 bayt (3,21 MB) |
| `app-release.aab` | [D] 7 248 585 bayt (6,91 MB; tüm ABI ve yoğunluklar dahil, cihaza inen daha küçük) |

Bu denetimdeki ilk iki deneme, `clean` ile aynı anda başlayan bir build yüzünden "BUILD FAILED" ile bitti. Komutları tek başına yeniden çalıştırdığımda hata tekrarlanmadı ve sonraki üç tam build başarılı oldu [D]. Yani bu bir proje hatası değil, ölçüm hatasıydı.

### Emülatör testi

**Ortam:** Yalnızca bu denetim için ayrı bir AVD açıldı: `Pattern_L0_Audit`, Android 15 (API 35), arm64, Google Play imajı, `-wipe-data`, port 5580.
- Senin AVD'lerine (`Allota_*`, `Pixel_8_Pro`) dokunulmadı.
- Emülatör test sonunda kapatıldı. AVD `~/.android/avd/Pattern_L0_Audit.*` altında duruyor; istemezsen silebilirsin.

| Adım | Sonuç |
|---|---|
| Kurulum ve açılış | [D] `Success`; `am start -W` TotalTime 5193 ms (soğuk açılış, emülatör) |
| Bildirim izni, karşılama | [D] İzin verildi, karşılama atlandı |
| Alışkanlık ekle | [D] "Audit Water" eklendi (varsayılan tür zamanlı, 30 dk) |
| Tamamla | [D] Tür "Task" yapıldı, işaretlendi; `0 of 1 completed` → `1 of 1 completed`, +15 XP |
| Insights | [D] Kilitli ekran: "Insights are part of Pro", "Unlock with Pro" |
| Paywall | [D] Açıldı. Play hesabı olmadığı için "Google Play can't be reached right now." ve "Try again" görüldü. "Unlock" `enabled=false`. Özellik tablosu (5 / 8 / –), yenileme metni, "Privacy policy" ve "Terms of use" linkleri görünüyor, "Close" çalışıyor |
| Yedek al | [D] `Downloads/pattern_backup_1796965941687.json`, 504 bayt, geçerli JSON |
| Geri yükle | [D] Alışkanlık silindi → içe aktarıldı → "Data restored successfully" → ana sayfada `1 of 1 completed`, listede "Audit Water · Daily task · +15 XP" |

**Yedek JSON'u** (R8'li release'den) [D]. Alan adları okunabilir, yani R8 adları bozmamış:
```json
{
  "daily_states": [{ "accumulatedTimeMs": 0, "completedAtMs": 1796965879826, "completedCount": 1,
                     "date": "2026-12-11", "habitId": 1, "isCompleted": true, "xpEarned": 15 }],
  "habits": [{ "accentColorHex": "#A6BFE8", "createdAt": 1796965737097, "iconCode": "🔥", "id": 1,
               "name": "Audit Water", "scheduledDays": 127, "startDate": "2026-12-11",
               "taskCount": 1, "type": "TASK" }]
}
```
`settings` yok, çünkü ayarlar satırı henüz yazılmamıştı ve Gson `null`'ı yazmıyor [Ç].

**Logcat** (uygulama süreci, `*:W`, Billing satırları kısaltıldı) [D]:
```
E example.pattern: Not starting debugger since process cannot load the jdwp agent.   ← release'de beklenen
W BillingClient: In-app billing API version 3 is not supported on this device.       ← Play hesabı yok
W ProRepository: Purchases could not be restored
W ProRepository: zo: Billing response 3: Billing service unavailable on device.
W ProRepository: Payment messages unavailable
W ProRepository: zo: The store did not answer: Timed out waiting for 15000 ms         ← L0-13
```
- `logcat -b crash`: 0 satır.
- `FATAL`, `JsonSyntax`, `JsonParse`, `ClassNotFound`, `NoSuchMethod`, `NoSuchField` ya da `InvalidBackup` yok.
- Sonuç: R8 sonrası çökme ve bozuk JSON görülmedi [D].

Test sırasında küçük bir not: ilk geri yükleme denemesinde otomatik dokunuş "Restore" düğmesini tetiklemedi. İkinci denemede başarı mesajı ve veri görüldü. [Ç] Bu bir uygulama hatası değil, test aracının hatası.

### Native kütüphaneler ve 16 KB
- [D] APK'da `.so` var:
  - `libandroidx.graphics.path.so` (Compose `graphics-path`),
  - `libdatastore_shared_counter.so` (DataStore).
  - Her biri 4 ABI'de.
- [D] Sekiz dosyanın hepsinde ELF `LOAD` segment hizası `2**14` (16384), yani 16 KB uyumlu.
- [D] `zipalign -c -P 16 -v 4 app-release.apk`: "Verification successful".

## 4. Bağımlılıklar

Kontrol yöntemi: Google Maven, Maven Central ve Gradle'ın kendi servisi, kararlı sürümler, 2026-12-11 tarihinde [D]. Lint'in `NewerVersionAvailable` ve `GradleDependency` uyarıları da aynı sonucu veriyor [D].

| Bileşen | Mevcut | En güncel kararlı | Durum |
|---|---|---|---|
| Gradle (wrapper) | 9.8.2 | 9.9.4 | Güncelle |
| AGP | 9.5.1 | 9.5.3 | Güncelle (yama) |
| Kotlin (+ compose, serialization plugin) | 2.4.21 | 2.5.0 | Güncelle (minör) |
| KSP | 2.3.13 | 2.3.15 | Güncelle |
| Hilt / Dagger | 2.60.1 | 2.61 | Güncelle |
| Compose BOM | 2026.09.00 | 2026.12.00 | Güncelle |
| Lifecycle | 2.11.0 | 2.11.1 | Güncelle (yama) |
| kotlinx.serialization | 1.12.0 | 1.13.0 | Güncelle |
| Gson | 2.14.0 | 2.15.0 | Güncelle |
| MockK | 1.14.11 | 1.14.13 | Güncelle (test) |
| Room | 2.8.5 | 2.8.5 | Güncel |
| Play Billing (billing-ktx) | 9.2.1 | 9.2.1 | Güncel |
| Navigation Compose | 2.10.2 | 2.10.2 | Güncel |
| Activity Compose 1.13.0, AppCompat 1.8.0, Core 1.19.1, DataStore 1.3.0, hilt-navigation-compose 1.4.0, WorkManager 2.12.0, Splashscreen 1.2.0, Coroutines 1.11.0, collections-immutable 0.5.2, AboutLibraries 15.3.0, Play Review 2.0.2, JUnit 6.1.3, Turbine 1.2.1, androidx.test | — | — | Güncel |

- **BOM dışında sabitlenenler** [D]: Compose kütüphaneleri BOM'dan geliyor. BOM dışında sabitlenmiş Compose kütüphanesi görülmedi.
- **Kendi sürümüyle sabitlenenler:** AndroidX'in geri kalanı kendi sürüm değişkenleriyle sabitleniyor (`libs.versions.toml`). Bu normal, çünkü bunların ortak bir BOM'u yok.

**Güncelleme önerisi** (uygulanmadı). Her adım ayrı commit olsun; her adımdan sonra test, lint ve `assembleDebug` çalışsın:
1. **Yamalar:** AGP 9.5.3, Lifecycle 2.11.1, KSP 2.3.15, MockK 1.14.13. Risk düşük.
2. **Gradle 9.9.4:** Önce AGP 9.5.3'ün desteklediğini doğrula.
3. **Compose BOM 2026.12.00:** Ekran görüntüsü ya da elle görsel kontrol iyi olur.
4. **Kotlin 2.5.0, Hilt 2.61, kotlinx.serialization 1.13.0 birlikte:** Derleyici, KSP ve Hilt uyumu birbirine bağlı. KSP'nin Kotlin 2.5 ile uyumlu sürümünü kontrol et.
5. **Gson 2.15.0:** Yedek testleri (`BackupRepositoryImplTest`) ve R8'li yedek alma ve geri yükleme yeniden denenmeli.

## 5. Veri güvenliği ayarları

### Room
- [D] Veritabanı sürümü 1, `exportSchema = true` (`AppDataBase.kt:21-22`); şema `app/schemas/.../1.json` olarak export ediliyor.
- [D] `fallbackToDestructiveMigration(false)` açık (`DatabaseModule.kt:32`). Buradaki `false`, `dropAllTables` parametresi; geçiş yoksa yine de tabloları siliyor. Bkz. L0-03.
- [Ç] Kaldırılınca, geçişi unutulmuş bir şema değişikliği uygulamayı açılışta çökertir. Bu iyi bir şey, çünkü sessiz veri kaybı yerine hatayı testte ve iç test kanalında görürsün.

### Otomatik yedekleme: şu an ne yedekleniyor?
Kurallar boş olduğu için Android varsayılanı geçerli [D]: uygulama dizinindeki her şey, ne var ki `no_backup` ve önbellek hariç. Bu da şunlar demek [Ç]:

| Veri | Dosya | Yedeklenmeli mi? |
|---|---|---|
| Alışkanlıklar, geçmiş, ayarlar | `databases/habit_database` (+ `-wal`, `-shm`) | Evet. Asıl kullanıcı verisi bu. |
| Tema, dil, sessiz saatler vb. | `datastore/user_prefs.preferences_pb` | Evet |
| Pro önbelleği | `datastore/pro_access.preferences_pb` | **Hayır** (aşağıda) |
| Debug Pretend Pro | `datastore/pro_override.preferences_pb` | Yalnızca debug'da var; release'de yok [D] |

**Pro önbelleğinin sorunu** [Ç]:
- Yedek, cihaz aktarımıyla başka bir Google hesabının cihazına geçebilir.
- Önbellekteki `LIFETIME` çevrimdışıyken süresiz geçerli. Play'e ulaşılıp kontrol başarılı olunca gerçek durumla eziliyor, ama o ana kadar Pro açık kalıyor.
- Önbellek zaten Play'den yeniden kurulabiliyor, yani yedeklemesine gerek yok.

**Diğer noktalar:**
- **WAL dosyaları** [Ç]: Android yedeklemesi sırasında veritabanının `-wal` ve `-shm` dosyaları tutarsız kopyalanabilir.
- **API 30 ve altı** [D]: `fullBackupContent` (`backup_rules.xml`) da boş; Android 11 ve altı bu dosyayı kullanıyor. İki dosya aynı kuralları taşımalı.
- **Uygulama içi yedek** (JSON dışa aktarma) bundan bağımsız ve çalışıyor [D].

### Manifest izinleri ve dışa açık bileşenler

| Öğe | Gerekli mi? |
|---|---|
| `POST_NOTIFICATIONS` (`:5`) | Evet, hatırlatıcılar için [D] |
| `RECEIVE_BOOT_COMPLETED` (`:6`) | Evet, açılışta alarmları yeniden kurmak için (`BootReceiver`) [D] |
| `SCHEDULE_EXACT_ALARM` (`:7`) | Hatırlatıcının dakikasında gelmesi isteniyorsa evet; izin yoksa geri çekiliyor [D]. Bkz. L0-15 |
| `MainActivity` `exported="true"` (`:39`) | Evet, launcher [D] |
| `BootReceiver` `exported="true"` (`:28`) | Evet, sistem yayınlarını alması için gerekli. Yalnızca sistem eylemlerini dinliyor (`BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`, `QUICKBOOT_POWERON`) [D]. [Ç] Herhangi bir uygulama bu eylemlerle yayın gönderebilir; en kötü durumda alarmlar yeniden kurulur. Zararsız. |
| `AlarmReceiver` `exported="false"` (`:24`) | Doğru [D] |
| `AppLocalesMetadataHolderService`, `InitializationProvider` | `exported="false"` [D] |

İnternet izni manifest'te yok. Billing ve Review kütüphaneleri birleştirilmiş manifest'e kendi gereksinimlerini ekliyor [Ç].

Release'de debug kodu ve log durumu için "Bulgular" tablosunun altındaki nota bak.

## 6. Güvenlik ağı

### Git
- [D] `git status` temiz. `HEAD = origin/feature/production-hardening = 543b668`; push edilmemiş commit yok. Önceki oturumda bekleyen push'lar yapılmış.
- [D] Yerel dallar: `main`, `opt`, `detached` (son ikisi eski, `origin`'de de var).
- [Ç] `feature/production-hardening` henüz `main`'e birleştirilmedi; `main` `4a80bf1`'de.

`.gitignore` [D]:
- Eksik olanlar: `*.jks`, `*.keystore`, `keystore.properties`, ve isteğe bağlı olarak `*.hprof` ve `/release/` (Android Studio'nun "Generate Signed Bundle" varsayılan çıktısı). Bkz. L0-14.
- Yeterli olanlar: `local.properties`, `.gradle`, `/build`, IDE dosyaları, `.kotlin`.

### Önerilen CI (GitHub Actions; dosya oluşturulmadı)

`.github/workflows/ci.yml`:
```yaml
name: CI

on:
  pull_request:
  push:
    branches: [main]

concurrency:
  group: ci-${{ github.ref }}
  cancel-in-progress: true

jobs:
  verify:
    runs-on: ubuntu-latest
    timeout-minutes: 30
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 21
      - uses: gradle/actions/setup-gradle@v4
      - name: Unit tests
        run: ./gradlew testDebugUnitTest
      - name: Lint
        run: ./gradlew lintDebug
      - name: Debug build
        run: ./gradlew assembleDebug
      - name: Reports
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: reports
          path: |
            app/build/reports/
            app/build/test-results/

  release:
    # Ayrı adım: yalnızca main'e push'ta ve doğrulama geçtiyse.
    needs: verify
    if: github.event_name == 'push' && github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    timeout-minutes: 30
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 21
      - uses: gradle/actions/setup-gradle@v4
      - name: Upload key
        run: echo "${{ secrets.UPLOAD_KEYSTORE_BASE64 }}" | base64 -d > "$RUNNER_TEMP/upload.jks"
      - name: Release bundle
        env:
          PATTERN_UPLOAD_STORE_FILE: ${{ runner.temp }}/upload.jks
          PATTERN_UPLOAD_STORE_PASSWORD: ${{ secrets.UPLOAD_STORE_PASSWORD }}
          PATTERN_UPLOAD_KEY_ALIAS: ${{ secrets.UPLOAD_KEY_ALIAS }}
          PATTERN_UPLOAD_KEY_PASSWORD: ${{ secrets.UPLOAD_KEY_PASSWORD }}
        run: ./gradlew bundleRelease
      - uses: actions/upload-artifact@v4
        with:
          name: release
          path: |
            app/build/outputs/bundle/release/app-release.aab
            app/build/outputs/mapping/release/mapping.txt
```

Workflow notları:
- **Hukuki URL'ler:** `gradle.properties`'te commit edilmiş olacakları için CI'da `-P` gerekmiyor (senin kararın).
- **İmza:** Release adımı, L0-02'deki imza yapısı kurulunca çalışır. O zamana kadar `release` job'u eklenmeyebilir.
- **JDK:** Gradle ve AGP için JDK 21 [Ç]. Yerelde Gradle daemon JBR 21 kullanıyor [D].
- **Gerileme kontrolü:** Lint sayısı arttığında CI'ı kırmak için ileride `lint { baseline = file("lint-baseline.xml") }` eklenebilir.

### Başlangıç değerleri (gerileme ölçümü için)
Ölçüm `543b668` üzerinde yapıldı [D].

| Ölçü | Değer |
|---|---|
| Unit test (`testDebugUnitTest`) | 388 test, 61 sınıf; 0 başarısız, 0 hata, 0 atlanan |
| Lint (`lintDebug`) | 0 hata, 29 uyarı |
| Lint uyarı dağılımı | `NewerVersionAvailable` 9, `PluralsCandidate` 9, `GradleDependency` 5, `AndroidGradlePluginVersion` 2, `OldTargetApi` 1, `UnusedAttribute` 1, `Typos` 1, `ObsoleteSdkInt` 1 |
| Release APK / AAB | 3,21 MB / 6,91 MB |
| Tam release build (assemble + bundle) | yaklaşık 4 dk (bu Mac'te) |

29 uyarının 17'si sürüm uyarısı. §4'teki güncellemelerden sonra beklenen değer yaklaşık 12.

## Senin vermen gereken kararlar

1. **Yeni uygulama kimliği.** Sahip olduğun bir alan adıyla, ör. `com.<alanadın>.pattern`. Play'de kimlik bir kez yayınlanınca değişmez.
   - **Önerim:** `applicationId` ve `namespace` şimdi değişsin. Kotlin paketlerini de aynı anda taşı: kullanıcı yok, diff mekanik ve tek commit'te yapılabilir. Yalnızca `applicationId`'yi değiştirmek daha az iş, ama kod ve uygulama kimliği kalıcı olarak ayrışır.
2. **İmza.**
   - **Önerim:** Play App Signing açık olsun. Sen yalnızca bir upload key üret, repo dışında sakla (parola yöneticisi ve yedek). Yerelde değerler `~/.gradle/gradle.properties`'ten, CI'da secret'tan okunsun.
3. **Dil bölme.**
   - **Önerim:** `enableSplit = false`. Üç dil çok az yer tutuyor, uygulama içi seçicinin her zaman çalışması daha önemli.
4. **Android otomatik yedeklemesi.**
   - **Önerim:** Açık kalsın. Veritabanı ve `user_prefs` yedeklensin, `pro_access` hariç tutulsun. Hem cloud backup hem device transfer için aynı kurallar olsun, API 30 ve altı için `backup_rules.xml` de doldurulsun.
   - Alternatif: tamamen kapatmak (`allowBackup="false"`). En basiti bu, ama telefon değiştiren kullanıcı yalnızca elle aldığı JSON yedeğe güvenmek zorunda kalır.
5. **Sürümleme şeması.**
   - **Önerim:** SemVer ve `MAJOR*10000 + MINOR*100 + PATCH`. İlk sürüm `1.0.0 / 10000`.
6. **`targetSdk`.**
   - **Önerim:** İlk sürüm tarihi belli olunca Play'in o tarihteki alt sınırına bak. Fark yoksa 37'ye geçip bildirim, alarm ve kenardan kenara davranışlarını test et.
7. **Veritabanını silen geçişi kaldırma zamanı.**
   - **Önerim:** Şimdi, Katman 0 içinde. Kullanıcı olmadığı için hiçbir maliyeti yok; erteledikçe unutulma riski artar.
8. **CI.**
   - **Önerim:** Önce yalnızca `verify` job'u. `release` job'u imza kurulunca eklensin.

## Önerilen düzeltme sırası

1. **L0-14:** `.gitignore`'a imza dosyalarını ekle. Bunu imzadan önce yap ki keystore yanlışlıkla commit edilmesin. (S)
2. **L0-01 ve L0-11 birlikte:** Uygulama kimliği, `namespace`, paketler, ProGuard kuralları, test runner, intent action sabiti, şablon instrumented test. Ardından R8'li yedek alma ve geri yükleme yeniden denenmeli, çünkü keep kuralları paket adına bağlı. (M/L)
3. **L0-03:** Veritabanını silen geçişi kaldır. (S)
4. **L0-02:** Release imza yapısı; değerler eksikse `bundleRelease` dursun. (M)
5. **L0-08:** Sürümleme şeması. (S)
6. **L0-05:** Dil bölmeyi kapat; bundletool ile ya da iç test kanalında Türkçe seçimi doğrula. (S)
7. **L0-06:** Yedekleme kuralları. (S)
8. **L0-09:** CI `verify` job'u. Bu noktadan sonra her değişiklik CI'dan geçer. (S)
9. **L0-10:** Bağımlılık güncellemeleri, §4'teki sırayla; CI korumasıyla yapılır. (S–M)
10. **L0-07:** `targetSdk` kararı ve geçişi. (M)
11. **L0-04:** Hukuki sayfalar hazır olunca URL'ler. Bu sıranın herhangi bir yerinde yapılabilir, ama ilk AAB'den önce şart. (S)
12. **L0-13, L0-12, L0-15:** Düşük öncelikli; L0-15 hatırlatıcı işiyle (madde 5) birlikte. (S/M)

İlk Play yüklemesinden önce son kontrol:
- Kimliği değişmiş ve gerçek anahtarla imzalanmış AAB'yi **iç test kanalına** yükle.
- Play'den kur ve şunları test et:
  - gerçek abonelik ve lifetime satın alma,
  - geri yükleme,
  - ödeme sorunu mesajı,
  - uygulama içi dil değişimi.
