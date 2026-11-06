# Pattern — Ürün Davranış Raporu

| Bilgi | Değer |
|---|---|
| İnceleme tarihi | 2026-11-06 |
| Branch | `opt` (`origin/opt` ile aynı) |
| Commit | `491d0b245da079f5c7f0f67dc09e0d9d5459ebeb` — "Fix: Performance Opt. and Bug fixes and structural changes" (2026-07-31) |
| Commit edilmemiş değişiklikler | **Var.** (1) `HomeTopBar.kt`: 6 kullanılmayan import silinmiş, davranışı etkilemiyor. (2) `.idea/deploymentTargetSelector.xml`: Android Studio'nun cihaz seçimi. (3) Takip edilmeyen `Allota/` klasörü. (4) Takip edilmeyen `docs/` klasörü: önceki görevin `PROJECT_STATUS_REPORT.md` dosyası ve bu rapor. |
| Yöntem | Kaynak kod ve git geçmişi okundu. Build ve test çalıştırılmadı. Uygulama veya emülatöre dokunulmadı. |

**Kısaltmalar**
- `P/` = `app/src/main/java/com/example/pattern/`
- `res/` = `app/src/main/res/`
- **[D]** = koddan doğrulanmış gerçek
- **[Ç]** = koddan çıkarım; çalıştırılarak doğrulanmadı
- Satır numaraları `opt` branch'inin HEAD'ine aittir.

**Önceki rapordan düzeltme:** `PROJECT_STATUS_REPORT.md`, ana ekranda geçmiş günlerin işaretlenebildiğini söylüyordu. Bu doğru değil. Ana ekrandaki tamamlama düğmeleri yalnızca "bugün" sayfasında etkin (Bölüm 2 ve 5).

---

## 1. Ürün özeti

### 1.1 Temel amaç ve ana döngü
Pattern çevrimdışı çalışan bir alışkanlık takip uygulaması [D]. Hesap, sunucu veya ağ izni yok (`res/../AndroidManifest.xml:5-7` yalnızca bildirim, açılışta başlatma ve exact alarm izinlerini istiyor). Tüm veri cihazdaki Room veritabanında ve DataStore'da duruyor.

Ana döngü şöyle işliyor [D]:
1. Kullanıcı bir alışkanlık oluşturur. Üç türden birini seçer (Grow, Drop, Task), hangi haftalık günlerde yapılacağını belirler, renk ve ikon seçer, isterse hatırlatıcı ekler.
2. Ana ekran ("Habits" sekmesi) seçili güne planlı alışkanlıkları kart olarak listeler.
3. Kullanıcı **yalnızca bugünün kartlarında** işlem yapabilir: Task'ı işaretler veya sayacını artırır, Drop'u işaretler, Grow'un zamanlayıcısını başlatır.
4. Tamamlanan her gün XP kazandırır ve seriyi uzatır.
5. Kullanıcı ilerlemesini "Insights" (Profil) sekmesinde ve alışkanlık detay ekranında görür.

### 1.2 İlk açılıştan günlük kullanıma
1. **Splash:** Sistem splash ekranı gösterilir (`P/MainActivity.kt:47,56-58`). `MainViewModel`, DataStore'daki `is_first_run` değerini okur (`P/MainViewModel.kt:34-45`). Değer `true` ise (varsayılan) başlangıç ekranı Onboarding olur, değilse Home.
2. **Bildirim izni:** API 33 ve üzeri cihazlarda, uygulama ilk kompoze edildiğinde ve izin verilmemişse sistem izin diyaloğu açılır (`P/MainActivity.kt:129-137`) [D]. Bu, onboarding ekranı açıkken de olur. Sonuç işlenmez. [Ç] İzin verilmediği sürece her aktivite oluşturulduğunda yeniden istenir; Android 2 retten sonra diyaloğu kendisi göstermez.
3. **Onboarding:** 3 sayfa var. "Skip" veya son sayfadaki "Begin Transformation" düğmesi `completeOnboarding()` çağırır, `is_first_run` değerini `false` yapar ve Home'a geçer. Onboarding geri yığından silinir (`P/ui/navigation/NavActions.kt:21-25`).
4. **Günlük kullanım:** Home → alt bardaki "Add" sekmesi ile yeni alışkanlık → Home'da bugünün kartları → karta dokununca detay ekranı → "Insights" sekmesinde istatistikler.

### 1.3 Ürün kavramları sözlüğü

| Kavram | Koddaki adı | Anlamı [D] |
|---|---|---|
| Habit / Pattern | `Habit` (entity ve domain) | Takip edilen alışkanlık. Arayüzde bazen "pattern" deniyor: "NEW HABIT" başlığı, "EDIT PATTERN", "Please enter a name for your pattern", Premium'daki "Unlimited Patterns". |
| Grow | `HabitType.BUILD` | Süre hedefli alışkanlık; zamanlayıcıyla tamamlanır. |
| Drop | `HabitType.QUIT` | Bırakılmak istenen alışkanlık. Kartta "Quit" yazar. |
| Task | `HabitType.TASK` | Günde 1–100 kez yapılacak sayaçlı görev. |
| Tamamlanma | `habit_daily_state.is_completed` | Bir alışkanlığın belirli bir günde tamamlanmış sayılması. Tüm türler için tek bayrak. |
| XP | `ExperienceUtils` | Tamamlanan her gün için verilen puan. Türe ve süreye bağlı (Bölüm 3). |
| Seviye | `LevelInfo` | XP eşiklerine göre 1–12 arası seviye ve unvan ("Novice" … "Grandmaster"). |
| Seri (streak) | `StreakInfo.currentStreak` | Bugünden (veya dünden) geriye doğru, planlı bir gün kaçırılana kadar sayılan tamamlanmış günler. |
| En uzun seri | `StreakInfo.longestStreak` | Oluşturma tarihinden bugüne kadarki en uzun kesintisiz seri. |
| Risk altında | `StreakInfo.isAtRisk` | Bugün planlı ama henüz tamamlanmamış. **Hesaplanıyor ama hiçbir ekranda kullanılmıyor.** |
| Pro / Premium | `PremiumPlanScreen` | `opt` branch'inde yalnızca arayüz var. Pro durumu hiçbir yerde tutulmuyor (Bölüm 12). |
| Sessiz saatler | `SettingsEntity.quietHoursEnabled` | Bu aralıkta alışkanlık hatırlatıcıları gösterilmez. |
| Motivasyon | `Habit.motivation` | Kullanıcının alışkanlığa eklediği isteğe bağlı not. Bildirimde ve detayda görünür. |

### 1.4 Arayüzdeki ad ile koddaki adın farklı olduğu kavramlar [D]

| Kod | Arayüzdeki adı ve kaynağı |
|---|---|
| `BUILD` | Tür seçicide "Grow" (`HabitTypeSelectorModern.kt:26`). Liste ekranında "{n} min session" (`HabitListBody.kt:134`). Profilde "Growth" (`XPDistributionCard.kt:205`). |
| `QUIT` | Tür seçicide "Drop" (`:27`). Home kartında "Quit" (`strings.xml` `habit_type_quit`). Liste ve detayda "Drop habit". Profilde "Quitting". |
| `TASK` | Seçicide ve kartta "Task". Liste ekranında "Daily task". Profilde "Daily Tasks". |
| `Destination.Profile` | Alt barda "Insights" (`P/ui/navigation/NavItem.kt:31-35`). |
| `Destination.Home` | Alt barda "Habits". Üst barda uygulama adı "Pattern". `strings.xml`'deki `home_title` ("My Schedule") kullanılmıyor. |
| `Destination.HabitList` | Ekran başlığı "ALL HABITS". Home'daki ☰ (Menu) ikonuyla açılıyor. |
| Seviye (detay ekranı) | "MASTERY PROGRESS" |

Ayrıca **tür değerleri kodda string olarak taşınıyor**: Add ve Edit ekranlarında "Grow", "Drop", "Task" string'leri `HabitType` enum'una çevriliyor (`P/domain/usecase/CreateHabitUseCase.kt:54-58`, `EditHabitScreen.kt:194-198`) [D].

### Belirsizlikler
- Drop türü için arayüzde iki farklı ad var: seçicide "Drop", kartta "Quit". Hangisinin hedeflenen ürün adı olduğu kodda belirtilmemiş.

---

## 2. Alışkanlık türleri

### 2.0 Tüm türlerde ortak kurallar [D]

**Oluşturma alanları** (`P/ui/screens/addHabitScreen/AddHabitUiState.kt:12-38`):

| Alan | Zorunlu mu | Varsayılan | Sınır ve kaynak |
|---|---|---|---|
| İsim ("Title" placeholder) | Evet, boş olamaz | "" | En fazla 20 karakter, fazlası kesilir (`AddHabitViewModel.kt:51`). Kayıtta baştaki ve sondaki boşluklar silinir (`CreateHabitUseCase.kt:53`). |
| Tür ("Category") | Evet | "Grow" | Grow, Drop veya Task |
| Günler ("Set Your Pattern") | En az 1 gün | 7 günün tamamı | Pazartesi–Pazar düğmeleri. Seçili güne dokununca seçim kalkar, seçili değilse eklenir (`DaySelector.kt:58-59`). |
| Renk ("Color") | Evet | "" (seçilmemiş) | 17 sabit renk (`ColorPickerView.kt:27-31`) |
| İkon ("Icon") | Evet | "🔥" | 11 kategoride 173 emoji veya sistem ikonu (`EmojiRepositoryImpl.kt`). Özel emoji en fazla 8 karakter (`PatternEmojiInputDialog.kt:78`). |
| Motivasyon | Hayır | "" | Uzunluk sınırı yok. Boşsa `null` kaydedilir. |
| Hatırlatıcı | Hayır | Kapalı, "09:00" | 24 saat formatında tek bir saat |

**Kaydetme kontrolleri** (`AddHabitScreen.kt:138-148`): Sırasıyla isim, renk ve gün kontrol edilir; ilk eksik için şu snackbar'lardan biri gösterilir: "Please enter a name for your pattern", "Please select a color", "Please select at least one day". İkonun boş olup olmadığı yalnızca `isValid` içinde kontrol ediliyor. Kayıt sırasında oluşan hatalar sessizce yutuluyor (`AddHabitViewModel.kt:167`).

**Kayıtta veritabanına yazılanlar** (`CreateHabitUseCase.kt:51-71`):
- `selected_days`: Pazartesiden Pazara 7 elemanlı Boolean listesi, JSON olarak
- `days_of_week_bitmask`: seçili günlerin bitmask'i
- `frequency_type`: 7 gün seçiliyse `DAILY`, değilse `WEEKLY`
- `start_date`: bugün
- `created_at`: şu anki zaman
- `is_completed`: `false`

**Kartta görünenler** (`BaseHabitCard.kt`):
- Kart kenarlarında 28dp yuvarlaklık var.
- Solda ikon kutusu, alışkanlık renginin %12'si (koyu temada %20'si) opaklıkta.
- `currentStreak > 0` ise ikonun sağ üstünde 🔥 (`Whatshot`) simgesi görünür. Simge o gün tamamlanmışsa turuncu (`#FF9800`), değilse gri. **Sayı gösterilmez** (`StreakBadge.kt:13-24`).
- Ortada isim (ilk harf büyük) ve türe göre alt satır var.
- Sağda türe özel eylem halkası var (32dp).

**Tarihe göre kart davranışı** [D]:

| Gün | Kart tıklanabilir mi (detaya gider) | Eylem halkası | Seri rozeti |
|---|---|---|---|
| Gelecek (`date > today`) | Hayır. Kart %40 opak (`isReadOnly`). | **Hiç gösterilmez** (`HabitTaskCard.kt:41`, `HabitQuitCard.kt:36`, `HabitBuildCard.kt` action bloğu) | Gösterilmez (seri 0 geçirilir, `HabitProjectionMapper.kt:21-23`) |
| Bugün | Evet | Etkin | Bugünkü mevcut seri |
| Geçmiş | Evet | Görünür ama **devre dışı** ve %40 opak (`enabled = isToday`: `HabitTaskCard.kt:47`, `HabitQuitCard.kt:40`, `HabitBuildCard.kt:126`) | **Bugünkü** mevcut seri. O güne ait seri değil. |

- "Bugün", `HabitCardsPager` içinde `remember { LocalDate.now() }` ile bir kez hesaplanıyor (`HabitCards.kt:50`) [D]. [Ç] Uygulama gece yarısını açık geçirirse önceki gün, kompozisyon yeniden kurulana kadar "bugün" kabul edilir ve işaretlenebilir.
- Geçmiş günler kartta tamamlanma durumunu gösterir: halka dolu veya ✓ işaretli. Bu veri yalnızca son 3 ay için yükleniyor (Bölüm 5).
- Bir günün durumu yalnızca `is_completed` bayrağına bakılarak belirlenir. Ayrı bir "başarısız" durumu yok. **Planlı bir günde bayrağın false kalması o günü "kaçırılmış" yapar** (seriyi bozar ve profilde "Missed" sayılır).

---

### 2.1 Grow (kod: `BUILD`)

**Amaç:** Belirli bir süre yapılacak alışkanlık, örneğin "30 dk kitap okuma".

**Oluşturmada ek alan:** "Set Duration Goal" ("Daily Goal") için saat ve dakika çarkı açılır. Saat 0–23, dakika 0–59 arasında seçilebilir (`WheelDurationPicker.kt:78-79`). Varsayılan 0 sa 30 dk.
- Oluşturmada **0 sa 0 dk engellenmiyor** ve `duration_in_minutes = 0` olarak kaydediliyor (`CreateHabitUseCase.kt:35-39`) [D].
- Düzenlemede süre en az 1 dakikaya yükseltiliyor (`EditHabitScreen.kt:204-207`). Türü Grow'a çevirirken süre 0 ise 1 dakika yapılıyor (`EditHabitScreen.kt:125-135`) [D].
- Maksimum süre 23 sa 59 dk (1439 dk).

**Kart** (`HabitBuildCard.kt`):
- Alt satırda "geçen / hedef" süresi gösterilir, örneğin "12:05 / 30:00". Geçen süre hedefte durdurulur. Tamamlandığında "Goal Reached!" yazar (`:99-103`). Bir saati aşan sürelerde biçim `s:dd:ss`.
- Halka ilerlemesi `1 − kalan/hedef` formülüyle hesaplanır. İkon durumu: çalışırken ⏸, durmuşken ▶, tamamlanınca ✓ (`TimerRing.kt:122-124`).

**Dokunma davranışı** (`HabitBuildCard.kt:127-137`, `TimerRing.kt:83-84`):

| Mevcut durum | Dokununca olan |
|---|---|
| Tamamlanmış | **Hiçbir şey olmaz.** `TimerRing` tamamlanmış durumda tıklamayı yok sayıyor (`TimerRing.kt:84`). Bu yüzden `onUnfinishTimer` dalı (`HabitBuildCard.kt:128-130`) **hiç çalışmaz**. Grow tamamlaması arayüzden geri alınamaz. [D] |
| Çalışıyor | `pauseTimer` |
| Durmuş ve `accumulatedTimeMs > 0` | `resumeTimer` |
| Hiç başlamamış | `startTimer` |

**Tamamlanma:** Kartın hesapladığı kalan süre ≤ 0 olduğunda ve oturum aktifken, kart `onTimerFinished` çağırır. Bu da `finishTimer` ile `is_completed = 1` yazar ve XP ekler (`HabitBuildCard.kt:80-91`). Kısmi ilerleme veritabanında `accumulated_time_ms` olarak tutulur, ancak gün hedefe ulaşana kadar "tamamlanmamış" sayılır. Kısmi ilerleme ne XP kazandırır ne de seriye katkı yapar.

**Veritabanı:** `habit_daily_state` tablosunda `(habit_id, date)` başına bir satır tutulur: `accumulated_time_ms`, `active_session_start_ms`, `is_completed`. Ayrıntılar Bölüm 6'da.

**Geçmiş ve gelecek:** Geçmiş günde halka devre dışı, gelecekte gizli.

**XP:** Tamamlanan her gün için `10 + floor(süre_dk / 15) × 5`.

**Örnek senaryo:** "Okuma", 0 sa 30 dk, Pzt–Cum. Bugün (Cuma) ▶'a dokunulur → oturum başlar. 10 dk sonra ⏸ → `accumulated = 600 000 ms`. Daha sonra ▶ → oturum devam eder. Toplam 30 dk dolunca kart ekrandaysa otomatik tamamlanır: ✓, "Goal Reached!" ve +20 XP (10 + 2×5).

---

### 2.2 Drop (kod: `QUIT`)

**Amaç:** Bırakılmak istenen bir davranış, örneğin "Sigara".

**Oluşturmada ek alan yok.** Yalnızca "Set Your Pattern" gün seçimi var (`DropTypeOfHabits.kt:15-22`). `duration_in_minutes` ve `task_count` alanları `null` kaydedilir.

**Kart** (`HabitQuitCard.kt`): Alt satırda "Quit" yazar. Sağda tek adımlı `TaskRing` var: boş halka veya ✓.

**Kullanıcı neyi işaretliyor?**
- [D] Halkaya dokunulduğunda `toggleTask(id, date, !isTaskChecked)` çağrılır (`HabitQuitCard.kt:41-43`). Task türüyle **aynı** mekanizma kullanılır. İşaretlenirse `is_completed = 1` ve `completed_count = 1` yazılır (`UpdateHabitProgressUseCase.kt:120-140`). Tekrar dokunulursa `is_completed = 0` ve `completed_count = 0` olur.
- [Ç] Kodda "bugün bu davranıştan uzak durdum" anlamında bir **olumlu teyit** modeli uygulanıyor. Açık bir etiket yok; kartta yalnızca "Quit" yazıyor.

**Hiçbir şey yapılmayan gün:** Planlı bir günde işaretleme yapılmazsa gün tamamlanmamış sayılır. Bu, seriyi bozar ve profilde "Missed" olarak sayılır. Hiçbir şey yapmamak başarı **sayılmaz** [D]. Pasif başarı modeli, "kayma" veya "relapse" kaydı yok.

**Başarı ve başarısızlık:** Başarı yalnızca `is_completed = 1` demek. Başarısızlık ayrı bir durum değil; planlı bir günde bayrak false kaldığında ortaya çıkar.

**XP:** Tamamlanan gün için sabit 20.

**Örnek senaryo:** "Sigara yok", her gün. Kullanıcı Pazartesi ve Salı akşamı ✓'e basar, Çarşamba basmayı unutur. Perşembe günü seri 0'dan başlar: dün kaçırılmış ve planlıydı. Kullanıcı Çarşamba sigara içmemiş olsa bile uygulama bunu kaçırılmış gün sayar. Geçmiş gün halkası devre dışı olduğu için sonradan düzeltemez.

---

### 2.3 Task (kod: `TASK`)

**Amaç:** Bir veya birden çok kez yapılacak günlük görev, örneğin "8 bardak su".

**Oluşturmada ek alan:** "Set Times Goal" ("Daily Goal"). 1–100 arasında seçilir (`TaskTypeOfHabits.kt:105`), varsayılan 1. Kartta "{n} time(s)" yazar.

**Kart** (`HabitTaskCard.kt`):
- Alt satırda, hedef 1'den büyükse "{n} times goal" (sabit İngilizce, `:31`), değilse "Task" yazar.
- Halka ilerlemesi: tamamlanmışsa dolu, değilse `completedCount / taskCount`. Ortada sayaç gösterilir (`TaskRing.kt:22-27,112-120`).

**Dokunma davranışı** (`HabitTaskCard.kt:48-54`):

| Hedef | Durum | Dokununca olan |
|---|---|---|
| 1 | İşaretsiz | `toggleTask(true)` → `completed_count = 1`, `is_completed = 1`, +15 XP |
| 1 | İşaretli | `toggleTask(false)` → `completed_count = 0`, `is_completed = 0` |
| >1 | İşaretsiz | `incrementTask` → sayaç +1. Sayaç hedefe ulaşınca `is_completed = 1` ve +15 XP (`UpdateHabitProgressUseCase.kt:142-164`) |
| >1 | Tamamlanmış | `toggleTask(false)` → **sayaç tamamen 0'a döner**. Tek tek azaltma yok. |

**Kısmen tamamlanma:** `0 < completed_count < task_count` ise halka kısmen dolar, ama gün tamamlanmamış sayılır. Kısmi ilerleme XP kazandırmaz ve seriye katkı yapmaz [D].

**Örnek senaryo:** "Su iç", hedef 3. Bugün 2 kez dokunulur → halkada "2" ve %66 dolu. 3. dokunuşta ✓ ve +15 XP. Bir kez daha dokunulursa sayaç 0'a ve ✓ kalkar. XP'ye ne olduğu Bölüm 3'te.

---

### 2.4 Kodda başka tür
Yok. `HabitType` enum'u yalnızca `BUILD`, `QUIT` ve `TASK` içeriyor (`P/data/local/entity/Habit.kt:66-70`, `P/domain/model/HabitType.kt`). Veritabanında bilinmeyen bir tür string'i varsa sessizce `BUILD` kabul ediliyor (`Converters.kt:37-43`) [D].

### 2.5 Düzenlemede tür değişimi [D]
`EditHabitScreen.kt:223-248`: Tür değişirse **yalnızca bugünün** durum satırı sıfırlanır: süre 0, oturum yok, tamamlanma false, sayaç 0. Bugün tamamlanmışsa eski türün XP'si `settings.total_xp` değerinden düşülür. Geçmiş günler eski türün değerleriyle kalır. Profil ve detay XP'si ise geçmişi **yeni türün** formülüyle yeniden hesaplar (Bölüm 3).

### Belirsizlikler
- Drop'ta ✓'in "bugün uzak durdum" anlamına geldiği bir çıkarım; arayüzde açıklayıcı bir metin yok.
- Grow tamamlamasının geri alınamaması kasıtlı mı, yoksa hata mı? Kod iki dalı da içeriyor ama UI'daki koruma birini erişilmez yapıyor.

---

## 3. XP ve seviye sistemi

### 3.1 XP formülleri [D]
`P/utils/ExperienceUtils.kt:10-13,34-46`:
```
TASK  → 15
QUIT  → 20
BUILD → 10 + floor(durationInMinutes / 15) × 5     (durationInMinutes null ise 0)
Tamamlanmamış gün → 0
```
- **Değişkenler:** Yalnızca tür ve (Grow için) hedef süre. Task için hedef sayısı, seri uzunluğu ve zorluk XP'yi etkilemez. Çarpan, bonus veya üst sınır yok.
- **Yuvarlama:** Tam sayı bölmesiyle aşağı yuvarlanır.
- **Kısmi ilerleme:** XP vermez. Bir alışkanlık günde en fazla bir kez XP kazandırır (`calculateMaxXP` aynı formül, `:51-60`).
- Formül üç ayrı yerde birebir tekrarlanıyor: `GetProfileStatsUseCase.kt:138-144` ve `HabitDao.kt:108-121`. DAO'daki sorgu hiçbir yerde kullanılmıyor.

### 3.2 XP'nin üç ayrı kaynağı [D]

| Kaynak | Nasıl hesaplanıyor | Nerede kullanılıyor |
|---|---|---|
| **A. `settings_table.total_xp`** (kalıcı sayaç) | Olaylara göre `addXP(±n)` ile artırılıp azaltılıyor (`DailyLogRepositoryImpl.kt:142-149`) | Yalnızca `HomeViewModel.levelInfoFlow` (`HomeViewModel.kt:46-49`). Sonuç `HomeUiState.levelInfo` alanına yazılıyor ama **hiçbir composable bu alanı okumuyor**. Kullanıcı bu değeri hiç görmüyor. |
| **B. Profil hesabı** | Her alışkanlık için `tamamlanan gün sayısı × alışkanlığın şu anki XP değeri` (`GetProfileStatsUseCase.kt:51-58`) | Profildeki "Total XP", XP dağılımı ve XP grafiği |
| **C. Detay hesabı** | Alışkanlığın tüm günlük durumları üzerinde `calculateHabitXP(şu anki alışkanlık, gün)` toplamı (`DetailScreenViewModel.kt:80`) | Detaydaki "TOTAL XP" ve alışkanlığa özel seviye |
| (D. Günlük) | Bugünkü durumlardan `currentXP` toplamı | Tüm alışkanlıklar ekranındaki "XP Today" |

B ve C her zaman güncel geçmişten ve alışkanlığın **şu anki** ayarlarından yeniden hesaplanır. A ise olay tabanlı.

### 3.3 A sayacını (`total_xp`) değiştiren olaylar [D]

| Olay | Kod | Etki |
|---|---|---|
| Grow bitirme | `UpdateHabitProgressUseCase.kt:103` | +formül |
| Grow geri alma (`unfinishTimer`) | `:116` | −formül. Ancak arayüzden tetiklenemiyor (Bölüm 2.1). |
| Task/Drop işaretleme | `:137-138` | +15 veya +20 |
| **Task/Drop işareti kaldırma** | `:137-138` | `calculateHabitXP(habit, updatedState)` yeni durumla, yani `isCompleted=false` ile çağrılıyor ve **0 döndürüyor**. Sonuçta −0. Puan geri alınmıyor. |
| Çok adımlı Task'ın hedefe ulaşması | `:160-162` | +15 |
| Düzenlemede tür değişimi (bugün tamamlanmışsa) | `EditHabitScreen.kt:236-245` | −eski formül |
| Alışkanlık silme | — | Değişmez |
| Süre değiştirme | — | Değişmez (geçmiş XP güncellenmez) |
| Yedekten geri yükleme | `HabitRepositoryImpl.kt:103` | Yedekteki `totalXP` değeri aynen yazılır |

**Sonuç [D]:** Task veya Drop'u işaretleyip kaldırmayı tekrarlayan kullanıcı A sayacını sınırsızca artırabilir. A görünmediği için bu şu an kullanıcıya yansımıyor. B ve C her zaman doğru günlük duruma dayanıyor.

### 3.4 Diğer durumlar [D]
- **Tekrar tamamlama:** Aynı gün işaret kaldırılıp yeniden konursa B ve C'de gün hâlâ 1 tamamlanma sayılır. A'ya yeniden +15/+20 eklenir.
- **Süre değiştirme:** Grow'u 30 dk'dan 60 dk'ya çıkarmak, geçmiş tamamlanmaların B ve C'deki değerini 20'den 30'a yükseltir (geriye dönük). A değişmez.
- **Geçmiş gün işaretleme:** Arayüzden mümkün değil. Yedekten veya otomatik zamanlayıcı bitişinden gelen geçmiş tamamlanmalar B ve C'ye normal şekilde katılır.
- **Alışkanlık silme:** CASCADE nedeniyle günlük durumlar da silinir, bu yüzden B ve C'den düşer. A'da kalır.
- **Yedekten geri yükleme:** A yedekteki değerle değiştirilir, B ve C geri yüklenen geçmişten hesaplanır.

### 3.5 Seviye sistemi [D]
`ExperienceUtils.kt:15-29,64-95`:
```
Eşikler  : [0, 100, 300, 700, 1500, 3100, 6300, 12700, 25500, 51100, 102300, 204700]
Unvanlar : Novice, Beginner, Apprentice, Learner, Practitioner, Consistent,
           Skilled, Advanced, Expert, Elite, Master, Grandmaster
level    = 1 + (XP ≥ eşik[i] koşulunu sağlayan i ≥ 1 sayısı)  → 1..12
title    = Unvanlar[level-1]
progress = (XP − eşik[level-1]) / (eşik[level] − eşik[level-1]),  0..1 aralığına sınırlanır;
           level 12'de 1.0
nextLevelXP = eşik[level]   (level 12'de 204700)
```
Eşikler kabaca her seviyede 2 katına çıkıyor: `eşik[i] ≈ 100 × (2^i − 1)`.

### 3.6 XP ve seviyenin gösterildiği yerler [D]
- **Detay ekranı, "MASTERY PROGRESS" kartı** (`P/ui/components/HabitProgressCard.kt`): C kaynağı kullanılıyor ve seviye **bu alışkanlığın kendi XP'sinden** hesaplanıyor. Kartta unvan, yüzde (`progress × 100`, tam sayıya kesilir), "{XP} TOTAL XP", "Level n" ve "{nextLevelXP} XP FOR LEVEL n+1" gösteriliyor.
- **Profil:** "Total XP" (k/M kısaltmalı), XP dağılımı ve kümülatif XP grafiği B kaynağından. **Profilde seviye veya unvan gösterilmiyor.** `ProfileUiState.levelInfo` doluyor ama kullanılmıyor.
- **Tüm alışkanlıklar ekranı:** Satırlarda tamamlandıysa "+{currentXP} XP", değilse "{maxXP} XP" ve özet satırında "XP Today +n".
- **Home:** XP veya seviye gösterilmiyor.
- **Onboarding:** Örnek kart sabit verilerle gösteriliyor: "Meditation", 1250 XP, 12 günlük seri (`OnboardingScreen.kt:268-283`).

### 3.7 Sayısal örnekler

| # | Girdi | Hesaplama | Sonuç |
|---|---|---|---|
| 1 | Grow, 30 dk, bir gün tamamlandı | 10 + floor(30/15)×5 = 10 + 10 | **20 XP** |
| 2 | Grow, 1 sa 20 dk (80 dk) | 10 + floor(80/15)×5 = 10 + 5×5 | **35 XP** |
| 3 | Grow, 0 sa 10 dk | 10 + floor(10/15)×5 = 10 + 0 | **10 XP** |
| 4 | Grow, 23 sa 59 dk (1439) | 10 + floor(1439/15)×5 = 10 + 95×5 | **485 XP** |
| 5 | Task hedef 5, sayaç 4 | Tamamlanmadı | **0 XP**. 5. dokunuşta 15. |
| 6 | Drop 10 gün + Task 10 gün tamamlandı | 10×20 + 10×15 | Profilde **350 XP**. Seviye: 350 ≥ 300 ve < 700 → **3 "Apprentice"**, ilerleme (350−300)/400 = 0,125 → "12%" |
| 7 | 99 XP | Hiçbir eşik[i≥1] sağlanmıyor | Seviye 1 "Novice", ilerleme 0,99 |
| 8 | 100 XP | eşik[1] = 100 ≤ 100 | Seviye 2 "Beginner", ilerleme 0, sonraki eşik 300 |
| 9 | 204 700 XP | Tüm eşikler sağlanıyor | Seviye 12 "Grandmaster", ilerleme 1,0 |
| 10 | Grow 30 dk, 4 gün tamamlandı, sonra süre 60 dk yapıldı | B/C: 4 × (10+20). A: 4 × 20. | Detay ve profil **120**, A **80** |
| 11 | Task (hedef 1) ✓ → ✗ → ✓ → ✗ | A: +15, −0, +15, −0 | A = 30. B/C = 0 (bugün tamamlanmamış). |

### Belirsizlikler
- A kaynağının (`total_xp`) neden hesaplandığı ve gösterilmediği belirsiz: Home'dan kaldırılmış bir özelliğin kalıntısı olabilir [Ç].
- Detay ekranındaki seviyenin global değil alışkanlık başına olması kasıtlı görünüyor ("MASTERY PROGRESS"), ama kodda bunu açıklayan bir şey yok.

---

## 4. Seri ve günlük durum mantığı

### 4.1 Algoritma [D]
`P/domain/streak/StreakCalculatorImpl.kt`:
```
completed  = is_completed=1 olan tarihlerin epoch-day kümesi
creation   = createdAt'in cihaz saat dilimine göre yerel tarihi      (startDate DEĞİL)
scheduled(d) = selectedDays[d.haftaGünü-1]                          (bitmask DEĞİL)

Geçmiş boşsa → (current 0, longest 0, total 0, atRisk false)         // :18

CURRENT (:66-87):
  d = completed(today) ise today, değilse today-1
  while d >= creation:
      completed(d)        → streak++
      değilse scheduled(d) → BREAK
      değilse             → atla (seri bozulmaz, artmaz)
      d--

LONGEST (:89-110):  d = creation..today
      completed(d) → cur++, longest = max
      değilse scheduled(d) → cur = 0      (bugün de dahil)

atRisk = !completed(today) && scheduled(today)                       // :55
totalCompletions = |completed|
```

Önemli noktalar [D]:
- **Bugün:** Bugün tamamlanmadıysa seri bozulmaz; sayım dünden başlar. Buna "grace" deniyor.
- **Planlı olmayan günler:** Seriyi bozmaz. O gün tamamlama yapıldıysa seriye +1 ekler, çünkü tamamlanmış her gün sayılıyor.
- **Başlangıç:** `createdAt` tarihinden önceki tamamlanmalar mevcut seriye girmez.
- **`longest` ile `current` farkı:** `longest` bugün tamamlanmamış planlı bir günü sayaç sıfırlama sebebi sayar, `current` saymaz. Bu yüzden `current > longest` olabilir: örneğin dün dahil 5 gün tamamlandı, bugün henüz değil → current 5. Longest de 5 olur, çünkü 5'e ulaşıldıktan sonra sıfırlanır. Dolayısıyla tutarsızlık değil, eşit kalır.
- Tür fark etmez. Her tür için seriyi yalnızca `is_completed` bayrağı belirler.

### 4.2 Türlere göre seriyi artıran ve bozan koşullar [D]

| Tür | Seriyi artıran | Seriyi bozan |
|---|---|---|
| Grow | Zamanlayıcı hedefe ulaşıp gün tamamlanırsa | Planlı bir günün tamamlanmadan geçmesi. Kısmi süre yetmez. |
| Drop | ✓ işaretlenirse | Planlı bir günde ✓ olmaması |
| Task | Sayaç hedefe ulaşırsa | Planlı bir günde hedefin tamamlanmaması |

### 4.3 "Risk altında" [D]
`isAtRisk` hesaplanıyor ama **hiçbir UI bileşeni bunu okumuyor**. Kullanıcıya en yakın görsel ipucu, Home kartındaki 🔥 simgesinin rengi: o gün tamamlanmadıysa gri, tamamlandıysa turuncu (`BaseHabitCard.kt:114-123`).

### 4.4 Geçmişe dönük işaretleme [D]
Arayüzden yapılamıyor: geçmiş günlerde halka devre dışı. Veritabanında geçmiş tamamlanma ancak şu yollarla oluşabilir:
- yedekten geri yükleme,
- zamanlayıcı başka bir güne taşarken kartın otomatik bitişi (Bölüm 6),
- [Ç] gece yarısından sonra "bugün" değerinin bayat kalması (Bölüm 2.0).

Böyle bir tamamlanma oluşursa algoritmaya normal şekilde girer.

### 4.5 Ekranların veri kaynakları [D]

| Ekran | Kaynak | Not |
|---|---|---|
| Home kartı (🔥) | `GetHabitProjectionDataUseCase` → tüm tamamlanma tarihleri (`getAllCompletedDates`) + `StreakCalculator`. `today` değeri use case çağrıldığında sabitleniyor (`:26`). | Yalnızca var/yok gösteriliyor, sayı yok |
| Detay "DAY STREAK" | `getHabitWithHistory` → `StreakCalculator` (`DetailScreenViewModel.kt:79`) | Sayı + motivasyon metni + 4 günlük zaman çizelgesi |
| Profil "STREAK PERFORMANCE" | `GetProfileStatsUseCase` → `longestStreak`'e göre ilk 3 | En uzun seri, mevcut seri değil |

**Detay ekranının seri motivasyon metinleri** (`StreakCard.kt:326-335`, `strings.xml:48-57`):

| Seri | Metin |
|---|---|
| ≤0 | BEGIN YOUR TRANSFORMATION |
| 1 | THE JOURNEY HAS BEGUN |
| 2–3 | STRENGTHENING THE FOUNDATION |
| 4–6 | MOMENTUM IS BUILDING |
| 7–13 | ONE WEEK OF DEDICATION |
| 14–20 | CONSISTENCY IS YOUR STRENGTH |
| 21–29 | ELITE HABIT IN THE MAKING |
| 30–49 | MASTERY OF THE CRAFT |
| 50–99 | THE POWER OF DISCIPLINE |
| 100+ | ARCHITECT OF EXCELLENCE |

Zaman çizelgesi `max(seri−1, 1)` gününden başlayan 4 günü "D{n}" biçiminde gösteriyor. Kilometre taşı günleri {2, 7, 14, 30, 50, 100, 365} ve 50'nin katları; bu günlerde 🏆 ikonu var (`StreakCard.kt:211-232,318-321`).

### 4.6 Tarihli örnekler
Bugün **Cuma 2026-11-06**. Tarihler: Pzt 26 Ekim, Cmt 31 Ekim, Pzt 2 Kasım, Cmt 7 Kasım.

1. **Her gün planlı, bugün tamamlanmamış.** Oluşturma 2 Kasım. 2, 3, 4, 5 Kasım tamamlandı. Sayım 5'ten başlar: 5, 4, 3, 2 tamamlanmış → **current 4**. 1 Kasım oluşturma tarihinden önce olduğu için durur. `atRisk = true`. 🔥 gri.
2. **Aynısı, bugün de tamamlandı.** Sayım 6'dan başlar → **current 5**. 🔥 turuncu. `longest = 5`.
3. **Pzt–Cum planlı, Çarşamba kaçırıldı.** Oluşturma 26 Ekim. 26–30 Ekim ile 2, 3 ve 5 Kasım tamamlandı; 4 Kasım (Çarşamba) kaçırıldı. Bugün tamamlanmamış. Sayım 5'ten: tamamlanmış (1). 4 Kasım tamamlanmamış ve planlı → BREAK. **current 1**. Longest: 26–30 Ekim → 5. 31 Ekim ve 1 Kasım planlı değil, sayaç 5'te kalır. 2 ve 3 Kasım → 7. 4 Kasım → 0. 5 Kasım → 1. 6 Kasım planlı ve tamamlanmamış → 0. **longest 7**.
4. **Bugün planlı değil.** Pzt–Cum habit, bugün Cumartesi 2026-11-07, tamamlanmamış. `atRisk = false`. Sayım 6 Kasım'dan başlar. 5 ve 6 Kasım tamamlanmış, 4 Kasım kaçırılmışsa **current 2**.
5. **Planlı olmayan günde tamamlama.** Pzt–Cum habit (`selectedDays`), ancak v6 öncesinden taşındığı için bitmask=127 ve kart Cumartesi de görünüyor (Bölüm 5). 31 Ekim (Cmt) tamamlandı, 1 Kasım (Paz) tamamlanmadı, 2 Kasım (Pzt) tamamlandı. Bugün 2 Kasım kabul edilirse: 2 Kasım +1, 1 Kasım planlı değil → atla, 31 Ekim +1, 30 Ekim (Cum) tamamlanmamışsa BREAK → **current 2**.
6. **Bugün oluşturulmuş alışkanlık.** Geçmiş boş → current 0, longest 0, `atRisk` false (erken çıkış). Rozet görünmez.
7. **Oluşturmadan önceki tamamlama** (yedekten). Oluşturma 4 Kasım, yedekte 1–5 Kasım tamamlanmış, bugün tamamlanmamış. Sayım 5 → 4 → (3 < 4, durur) → **current 2**. Buna karşılık `totalCompletions = 5`.

### Belirsizlikler
- Seri `createdAt` ve `selectedDays` kullanıyor, ana ekran ise `startDate` ve bitmask kullanıyor. Hangisinin doğru kaynak olduğu ürün kararı gerektiriyor.
- Home'daki `today` ve detay ekranındaki `LocalDate.now()` gece yarısından sonra farklı değerler verebilir [Ç].

---

## 5. Planlama ve takvim

### 5.1 Gün seçimi [D]
Add ve Edit ekranlarında Pazartesiden Pazara 7 harfli bir satır var (`DaySelector.kt`). Varsayılan olarak 7 günün tamamı seçili. Başka sıklık seçeneği yok: "her X günde bir" veya bitiş tarihi seçilemiyor.

### 5.2 Alanlar [D]

| Alan | Anlam | Yazan | Okuyan |
|---|---|---|---|
| `selectedDays` (`selected_days`, JSON Boolean[7], Pzt=0) | Haftalık planlı günler | Create (`CreateHabitUseCase.kt:62`), **Edit** (`EditHabitScreen.kt:216`) | Seri (`StreakCalculatorImpl`), hatırlatıcı (`ReminderUtils`), profil "Missed" ve günlük analiz, detaydaki "Frequency" etiketi, Edit formunun yüklenmesi |
| `daysOfWeekBitmask` (`days_of_week_bitmask`, varsayılan 127) | Haftalık günlerin bitmask'i (Pzt = bit0) | Yalnızca Create (`:47-49,70`) | Yalnızca `Habit.isScheduledOn`, yani Home'da kartın görünmesi |
| `frequencyType` (`DAILY`, `WEEKLY` veya `INTERVAL`, varsayılan `DAILY`) | Sıklık modu | Yalnızca Create: 7 gün → `DAILY`, değilse `WEEKLY` (`:69`) | `isScheduledOn` |
| `frequencyInterval` (varsayılan 1) | `INTERVAL` modunda "her X günde bir" | Hiçbir yer | `isScheduledOn` |
| `startDate` (varsayılan "2024-01-01") | Planlamanın başladığı gün | Create: oluşturma günü | `isScheduledOn` |
| `endDate` (null) | Planlamanın bittiği gün | Hiçbir yer | `isScheduledOn` |
| `createdAt` (epoch ms) | Oluşturma anı | Create | Seri başlangıcı, profil, detay "Created on" ve ısı haritası |

**Edit ekranı yalnızca `selectedDays` alanını günceller.** Bitmask ve `frequencyType` eski değerinde kalır [D]. v5'ten v6'ya geçişte mevcut alışkanlıklara `DAILY` / 127 / `2024-01-01` değerleri atandı; `selected_days` alanından veri taşınmadı (şema 6.json).

### 5.3 Ana ekranda görünme kuralı [D]
`P/domain/model/Habit.kt:60-80` ile `HabitProjectionMapper.kt:19-34`:
```
date < startDate            → görünmez
endDate != null && date > endDate → görünmez
DAILY    → görünür
WEEKLY   → bitmask'te (date.haftaGünü-1) biti açıksa görünür
INTERVAL → (date − startDate) gün sayısı frequencyInterval'a tam bölünüyorsa görünür
```

| Gün | Davranış |
|---|---|
| `startDate` öncesi | Görünmez. Yeni alışkanlıklarda bu, oluşturma gününden önceki günler demek. |
| Geçmiş | Görünür, düzenlenemez, o güne ait durum gösterilir (son 3 ay) |
| Bugün | Görünür ve düzenlenebilir |
| Gelecek | Görünür, kart soluk ve tıklanamaz, durum gösterilmez |

### 5.4 Takvim yapısı [D]
- **Gün pager'ı** (kartlar): 350 000 sayfa. Sayfa 0 = **2024-01-01** (`CalendarMathProvider.kt:21`, `HomeScreen.kt:107-110`). 2024-01-01'den önceki günlere gidilemez. Kullanıcı yatay kaydırarak gün değiştirir. Her sayfa geçişinde haptik geri bildirim var (`HabitCards.kt:32-36`).
- **Hafta şeridi:** 50 000 hafta, Pazartesi başlangıçlı. **Kullanıcı kaydıramaz** (`userScrollEnabled = false`, `HomeCalendarSelector.kt:69`). Gün pager'ını takip eder. **Gün hücreleri tıklanamaz.** Yalnızca harf ve gün numarası görünür. Seçili gün dolu daire, bugün vurgulu.
- **Başlık:** Solda "MMMM yyyy" (görünen haftanın Pazartesisine göre). Ortada göreli tarih: "Today", "Yesterday", "Tomorrow" veya gün adı (sabit İngilizce, `TimeUtils.kt`). Bugün dışında bir gün seçiliyse bu etikete dokunmak bugüne kaydırır. Sağda günün dilimi rozeti: Morning 05–11, Afternoon 12–16, Evening 17–20, Night 21–04. Rozet dakikada bir güncellenir.
- **Seçili tarih**, `SavedStateHandle` içinde `selected_date` anahtarıyla korunuyor (`HomeViewModel.kt:43`). `ON_RESUME` sırasında gün değiştiyse ve kullanıcı "bugün"e bakıyorsa yeni güne geçiliyor (`:122-135`).
- **Veri penceresi:** Günlük durumlar yalnızca `[bugün−3 ay, bugün+1 ay]` aralığında yükleniyor (`GetHabitProjectionDataUseCase.kt:27-33`). Daha eski günlerin kartları tamamlanmış olsalar bile boş görünür.

### 5.5 Tamamlanmış günlerin gösterimi [D]
- **Home:** Kart halkasında ✓ veya dolu yay. Hafta şeridinde gösterim yok.
- **Detay "ACTIVITY PULSE":** 53 haftalık GitHub benzeri ısı haritası (`HabitHeatMap.kt:29-56`). Hücre renkleri: gelecek → çok açık gri, oluşturma öncesi → gri, tamamlanmış → alışkanlık rengi, tamamlanmamış → gri.

### 5.6 INTERVAL ve `endDate` [D]
`isScheduledOn` içinde mantıkları var, ama hiçbir UI veya use case bu değerleri atamıyor. Bu yüzden şu an etkileri yok. Yalnızca yedek JSON'u elle düzenlenerek oluşturulabilirler.

### Belirsizlikler
- Kullanıcıların v5 veya önceki bir sürümle kayıt oluşturup oluşturmadığı bilinmiyor, bu yüzden `DAILY`/127 tutarsızlığının gerçek kullanıcıyı etkileyip etkilemediği belirsiz.

---

## 6. Zamanlayıcı davranışı (Grow)

### 6.1 Veritabanı alanları [D]
`habit_daily_state` satırında (`HabitDailyState.kt:30-54`):
- `accumulated_time_ms`: kapanmış oturumların toplamı
- `active_session_start_ms`: aktif oturumun duvar saati başlangıcı; `null` = durmuş
- `is_completed`
- `completed_count` (Grow'da kullanılmıyor)

Ayrıca bellekte `activeSessionElapsedStarts` tutuluyor: `habitId → elapsedRealtime` (`UpdateHabitProgressUseCase.kt:33`).

### 6.2 Akışlar [D]
`UpdateHabitProgressUseCase.kt`. Hepsi `Mutex` ile sıralanıyor ve transaction içinde çalışıyor:

| İşlem | Koşul | Etki |
|---|---|---|
| `startTimer` (:35-51) | Tamamlanmamış ve çalışmıyor | `active_session_start_ms = now`, satır yoksa oluşturur |
| `pauseTimer` (:53-69) | Çalışıyor ve tamamlanmamış | `accumulated += oturum`, `active = null` |
| `resumeTimer` (:71-84) | Duruyor ve tamamlanmamış | `active = now` |
| `finishTimer` (:86-106) | Tamamlanmamış | `accumulated += oturum`, `active = null`, `is_completed = 1`, +XP |
| `unfinishTimer` (:108-118) | Tamamlanmış | `is_completed = 0`, XP düşülür, `accumulated` korunur. **UI'dan çağrılamıyor.** |

**Oturum süresi:** Bellekte `elapsedRealtime` başlangıcı varsa `elapsedRealtime` farkı kullanılıyor, yoksa (uygulama yeniden başlatıldıysa) `currentTimeMillis − active_session_start_ms` (`:172-185`).

**Sıfırlama veya elle süre düzenleme yok.** Süreyi sıfırlamanın tek yolu düzenlemede türü değiştirmek (yalnızca bugün için).

### 6.3 Diğer davranışlar
- **Birden fazla zamanlayıcı [D]:** Kısıtlama yok. Her alışkanlığın zamanlayıcısı bağımsız çalışıyor.
- **Hedef dolduğunda [D]:** Kart her saniye `elapsedRealtime` ile ilerliyor (`HabitBuildCard.kt:34-48`). Kalan süre ≤ 0 ve oturum aktifse `onTimerFinished` çağrılıyor. Ardından 1,2 sn "success" animasyonu oynuyor (`:80-91`). Tamamlama **yalnızca kart kompoze edilmişken** gerçekleşir. Pager `beyondViewportPageCount = 1` kullandığı için komşu günlerin sayfaları da kompoze edilir [Ç].
- **Hedef aşıldığında [D]:** Arka planda veya uygulama kapalıyken süre aşılırsa, kart bir sonraki gösterilişinde hemen tamamlanır ve `accumulated` gerçek toplam süreyi kaydeder (hedefi aşabilir). Ekranda süre hedefle sınırlı gösterilir.
- **Arka plan veya kapatma [D]:** Servis, bildirim veya alarm yok. Oturum veritabanında "çalışıyor" olarak kalır ve duvar saatiyle büyümeye devam eder.
- **Ertesi güne geçiş [D]:** Durum tarihe bağlı, bu yüzden dünkü oturum dünün satırında çalışmaya devam eder. Bugünün kartı yeni ve boş bir durumla başlar. [Ç] Dünkü sayfa kompoze edildiğinde (komşu sayfa olarak veya kaydırınca) hedef aşılmışsa dün tamamlanmış sayılır ve XP eklenir.
- **Saat değişikliği [D]:** Uygulama açıkken `elapsedRealtime` sayesinde etkilenmez. Yeniden başlatmadan sonra duvar saati farkı kullanılır, sonuç 0'ın altına düşerse 0'a sabitlenir.
- **Süre düzenleme [Ç]:** Hedef, geçen sürenin altına çekilirse, kart bir sonraki görüntülenişinde hemen tamamlanır.

### Belirsizlikler
- Arka planda tamamlama ve bildirim olmaması bilinçli bir sınır mı, yoksa eksik mi? Kod bir şey söylemiyor.

---

## 7. Hatırlatıcılar ve bildirimler

### 7.1 Hatırlatıcı kurma [D]
- Alışkanlık başına **tek** saat ve açık/kapalı anahtarı var ("Reminder" kartı, `HabitReminder.kt`). Saat seçici 24 saat formatında (`PatternTimePickerDialog.kt:45-48`). Kayıt `"HH:mm"` biçiminde, kapalıysa `reminder_time = null`.
- **Add ekranı:** Anahtar açılırken veya saat seçici açılırken bildirimler kapalıysa `NotificationPermissionDialog` gösterilir. Diyalogda "ENABLE REMINDERS", açıklama metni, "SETTINGS" (uygulama ayarlarını açar) ve "Maybe Later" seçenekleri var. Kullanıcı ayarlardan izni açıp dönerse anahtar otomatik açılır (`AddHabitScreen.kt:57-70,109-127`).
- **Edit ekranı:** İzin kontrolü yok. Anahtar ve saat doğrudan değişir (`EditHabitScreen.kt:421-426`).
- **Tekrar:** Alışkanlığın planlı günleri (`selectedDays`). Ayrı bir hatırlatıcı tekrar ayarı yok.

### 7.2 Bir sonraki zamanın hesaplanması [D]
`P/utils/ReminderUtils.kt:16-44`:
```
selectedDays boş veya hiç true yoksa → planlanmaz
Bugün planlı ve bugün HH:mm > şimdi ise → bugün HH:mm
değilse 1..7 gün ilerisinde ilk planlı gün → o gün HH:mm (cihaz saat dilimi)
```
Planlama `AlarmManager` ile yapılıyor (`AndroidReminderScheduler.kt`):
- exact alarm izni varsa `setExactAndAllowWhileIdle`, yoksa `setAndAllowWhileIdle` (inexact)
- `RTC_WAKEUP`
- PendingIntent request code = `habitId`, action `com.example.pattern.ACTION_REMINDER`

Alarm şu durumlarda kuruluyor veya değiştiriliyor:
- oluşturma,
- düzenleme (kapatılırsa iptal),
- her tetiklemeden sonra (bir sonraki zaman),
- `BOOT_COMPLETED`, `QUICKBOOT_POWERON`, `TIMEZONE_CHANGED` ve `TIME_SET` yayınları (`BootReceiver.kt`).

Silmede iptal ediliyor. Yedekten geri yüklemede **değişmiyor**.

### 7.3 Tetiklenme ve bildirim [D]
`AlarmReceiver.kt:36-71`:
1. Alışkanlık okunur. Yoksa veya `reminder_time` null ise hiçbir şey yapılmaz.
2. Sessiz saat değilse bildirim gösterilir.
3. Her durumda bir sonraki alarm planlanır. Sessiz saatlerde bildirim **atlanır**, ertelenmez.
4. **Alışkanlığın o gün tamamlanıp tamamlanmadığı kontrol edilmez.** Tamamlanmış alışkanlık için de bildirim gelir.

| Bildirim | Kanal | Başlık | Metin | Diğer |
|---|---|---|---|---|
| Alışkanlık hatırlatıcısı | `habit_reminder_channel` "Habit Reminders", IMPORTANCE_HIGH, ışık ve titreşim | "Time for your habit!" | Motivasyon varsa o, yoksa "Stay consistent with: {isim}" | Bildirim id'si habitId. İkon sistemin `ic_lock_idle_alarm` ikonu. Dokunulunca kapanır. Kategori REMINDER. (`NotificationHelper.kt:41-49,65-89`) |
| Günlük ipucu | `general_channel` "General Updates", DEFAULT | Rastgele seçilen bir ipucunun başlığı | Aynı ipucunun gövdesi | Bildirim id'si 9999 (öncekinin yerine geçer). İkon `ic_dialog_info`. (`:51-57,94-116`) |

Tüm metinler sabit İngilizce. Bildirimlerde eylem düğmesi yok.

**Bildirime dokununca:** Hatırlatıcı bildirimi `MainActivity`'yi `HABIT_ID` ekstrasıyla ve `NEW_TASK | CLEAR_TASK` bayraklarıyla açar. `MainContent` ekstrayı okur, siler ve detay ekranına gider (`MainActivity.kt:117-123`). Günlük ipucu yalnızca uygulamayı açar.

### 7.4 Sessiz saatler [D]
`P/domain/model/Settings.kt:11-29`: Varsayılan aralık 22:00–08:00, kapalı.
```
start < end → start ≤ now < end
değilse     → now ≥ start  veya  now < end      (gece yarısını aşan aralık)
```
- Örnek: 22:00–08:00 aralığında 23:30 → sessiz, 07:59 → sessiz, 08:00 → değil.
- **Başlangıç ile bitiş eşitse** (`start == end`) ikinci dal çalışır ve **gün boyu sessiz** sayılır.
- Yalnızca alışkanlık hatırlatıcılarına uygulanır. Günlük ipucu bildirimi sessiz saatlere uymaz.

### 7.5 Günlük ipucu [D]
- `PatternApplication.kt:37-50`: Her uygulama başlatıldığında `enqueueUniquePeriodicWork("daily_engagement_work", KEEP)` çağrılıyor. Periyot 24 saat, ilk gecikme 12 saat. Yani ilk kayıttan yaklaşık 12 saat sonra ve sonra günde bir kez çalışıyor; saat WorkManager'a bağlı.
- İçerik 4 ipucundan biri `random()` ile seçiliyor (`DailyEngagementWorker.kt:23-30`):
  1. "Consistency is key. Even 5 minutes counts!" / "Check in on your habits today."
  2. "Track your progress" / "Seeing your streak grow is the best motivation."
  3. "Small wins lead to big changes" / "Keep going, you're doing great!"
  4. "Habit Tip" / "Try 'Habit Stacking' by linking a new habit to an old one."
- Kullanıcı verisine bakılmıyor. Kapatma ayarı yok.

### 7.6 İzinler [D]
- `POST_NOTIFICATIONS`: Açılışta isteniyor (Bölüm 1.2). Add ekranında da yönlendirme var. Reddedilirse alarmlar kurulmaya devam eder ama bildirimler görünmez; kullanıcıya uyarı verilmez.
- `SCHEDULE_EXACT_ALARM`: Manifest'te var ama kullanıcıdan istenmiyor. İzin yoksa alarm inexact kurulur.

### Belirsizlikler
- Android 13+ cihazlarda exact alarm izni varsayılan olarak kapalı. Gerçek cihazda gecikmenin ne kadar olduğu ölçülmedi.
- Bildirime dokunma akışı çalıştırılarak test edilmedi.

---

## 8. Ekran ekran uygulama haritası

Navigasyon `P/ui/navigation/NavHost.kt` içinde, type-safe `@Serializable` rotalarla. **Alt bar** yalnızca Home ve Profile'da var. Üç öğesi var: "Habits" → Home, "Add" → Add, "Insights" → Profile (`NavItem.kt`). Home ve Profile, state saklamalı `popUpTo(start)` ile açılıyor; Add düz `navigate` ile (`NavActions.kt:6-19`). Ortak üst bar (`HomeTopBar`) Home ve Profile'da kullanılıyor: ☰ "Menu" → HabitList, ortada **"Pattern" yazısı → Premium** (görünür bir ipucu yok), ⚙ → Settings.

### 8.1 Onboarding — `P/ui/screens/onboarding/OnboardingScreen.kt`
- **Açılış:** `is_first_run = true` ise başlangıç ekranı.
- **İçerik:** 3 sayfalık pager. Metinler `strings.xml:118-123` içinde:
  1. "Design Your Better Self" / "Break the cycle of inconsistency. Build the patterns that define who you truly want to become."
  2. "Mastery in Every Step" / "Every action earns XP. Watch your habits evolve from Novice to Grandmaster as you gain momentum."
  3. "Discipline Without Noise" / "Smart reminders and a calm interface. No clutter, just the focus you need to stay on track."
- Her sayfada bir görsel var (Identity, Mastery, Discipline). Mastery görseli sabit "Meditation" örnek kartını gösteriyor.
- **Aksiyonlar:** "LEVEL UP" sonraki sayfaya geçer. Son sayfada düğme "BEGIN TRANSFORMATION" olur ve bitirir. "Skip" her zaman bitirir.
- **Durumlar:** Yükleniyor, hata veya boş durumu yok.
- **Çıkış:** Home. Onboarding geri yığından silinir.

### 8.2 Home — `P/ui/screens/homeScreen/HomeScreen.kt`
- **VM ve veri:** `HomeViewModel` → `GetHabitProjectionDataUseCase` (alışkanlıklar, tamamlanma tarihleri, 4 aylık durumlar, seriler) + `UpdateHabitProgressUseCase`.
- **Bileşenler:** üst bar, takvim başlığı ve hafta şeridi (Bölüm 5.4), gün pager'ı içinde kart listesi, alt bar.
- **Aksiyonlar:** kartı kaydırarak gün değiştirme, "Today" etiketi, kart halkaları (Bölüm 2), karta dokunma → HabitDetail.
- **Durumlar:**
  - Yükleniyor: `isLoading = true` iken liste boşsa hiçbir şey çizilmez.
  - Boş: Hiç alışkanlık yoksa "Start by adding your first habit!", o gün planlı alışkanlık yoksa "No habits scheduled for this day!" (sabit İngilizce, `HabitCards.kt:113-116`).
  - Hata: ortada kırmızı metinle hata mesajı (`HomeScreen.kt:203-208`).
- Home verisi hazır olunca splash kapanır (`onHomeReady`).

### 8.3 HabitList ("ALL HABITS") — `P/ui/screens/homeScreen/components/HabitListScreen.kt`
- **Açılış:** Home veya Profile'daki ☰ ikonu.
- **VM ve veri:** `HabitListViewModel` → `GetHabitListWithStatusUseCase(bugün)`. Bugün dakikada bir kontrol ediliyor. **Tüm alışkanlıklar** listeleniyor, bugün planlı olsun olmasın.
- **Bileşenler:**
  - Özet satırı: "TOTAL" (tüm alışkanlıklar), "DONE TODAY" (bugün tamamlananlar), "XP TODAY +n".
  - "Search habits..." arama kutusu: isimde büyük/küçük harf duyarsız arama, 300 ms debounce.
  - Liste alfabetik sıralı. Her satırda ikon, isim, tür etiketi ("{n} min session", "Daily task", "Drop habit") ve XP.
- **Aksiyonlar:** satıra dokunma → HabitDetail, geri.
- **Durumlar:** Boş ise "No habits yet" / "Your habits will appear here when you create one." (`EmptyHabitMessage.kt:39-50`). Hata ise kırmızı metin.

### 8.4 Add — `P/ui/screens/addHabitScreen/AddHabitScreen.kt`
- **Açılış:** alt bardaki "Add".
- **VM ve veri:** `AddHabitViewModel` + `CreateHabitUseCase` + `EmojiRepository`.
- **Adımlar** (aynı ekranda, `AddHabitStep`):

| Adım | Başlık | İçerik |
|---|---|---|
| Main | NEW HABIT | Title (isim), Icon ve Color seçicileri, Category kartı, Reminder kartı, Motivation kartı |
| Category | CATEGORY | Grow/Drop/Task seçici ve türe özel alanlar |
| Color | SELECT COLOR | 17 renk. Seçince Main'e döner. |
| Emoji | CHOOSE ICON | Arama, kategori çipleri, ızgara, "özel emoji" diyaloğu. Seçince Main'e döner. |
| Motivation | MOTIVATION | "Add a reason or quote..." |

- **Aksiyonlar:** Geri: Main'deyse ekrandan çıkar, değilse Main'e döner. Main'de ✓ "Save" (eksik alan varsa gri). Category ve Motivation adımlarında "Done".
- **Sonuç:** Başarıda geri yığından çıkılır, Home'a dönülür.
- **Durumlar:** Yükleniyor ve hata durumu yok; hata yutuluyor.
- **Diyaloglar:** NotificationPermissionDialog, PatternTimePickerDialog, PatternEmojiInputDialog, süre çarkı ve hedef sayısı çarkı (her ikisinde "Cancel" / "Confirm").

### 8.5 EditHabit — `P/ui/screens/addHabitScreen/EditHabitScreen.kt`
- **Açılış:** detay ekranındaki ✎. Argüman `habitId`.
- **VM ve veri:** `EditHabitViewModel` (aynı dosyada), `HabitRepository`, `DailyLogRepository`, `ReminderManager`.
- **Add ile farkları:**
  - Ana başlık "EDIT PATTERN".
  - İzin diyaloğu yok.
  - Kaydetmede ayrı snackbar'lar: "Please enter a habit name", "Please select at least one day". Renk kontrolü yok, çünkü renk yükleniyor.
  - Grow süresi en az 1 dakika.
  - Tür değişince bugünkü ilerleme sıfırlanır.
  - Bitmask ve sıklık güncellenmez.
  - "Mindset" bölüm başlığı var.
  - Motivasyon için "Add a reason or reminder..." placeholder'ı.
- **Durumlar:** Yükleniyor: ortada spinner. Alışkanlık bulunamazsa **spinner'da kalır**. Kaydetme hatasında snackbar'da hata mesajı.
- **Çıkış:** başarıda geri (detaya).

### 8.6 HabitDetail — `P/ui/screens/homeScreen/habitCardDetailScreen/`
- **Açılış:** Home kartı, HabitList satırı veya bildirim. Argüman `habitId`.
- **VM ve veri:** `HabitDetailsViewModel` → `getHabitWithHistory` + `StreakCalculator` + XP (C kaynağı).
- **Bileşenler (yukarıdan aşağı):**
  1. Üst bar: geri, ✎ (Edit), 🗑 (silme sayfası).
  2. **StreakCard:** "{n} day streak", motivasyon metni, 4 günlük zaman çizelgesi.
  3. **HabitProgressCard ("MASTERY PROGRESS"):** alışkanlığa özel seviye, yüzde, TOTAL XP.
  4. **MOTIVATION:** yalnızca motivasyon varsa, tırnak içinde.
  5. **ACTIVITY PULSE:** 53 haftalık ısı haritası.
  6. **MANAGEMENT:** Goal ("{h} h {m} m", "{n} times a day", "Complete task", "Drop habit"), Frequency ("Everyday", "Weekdays", "Weekends", gün kısaltmaları veya "No schedule"), Reminder ("HH:mm" veya "No reminder set"), Created on ("MMM d, yyyy").
- `detail_label_total` ("Total Completions") string'i tanımlı ve `totalCompletions` hesaplanıyor, ama **gösterilmiyor**.
- **Silme:** ModalBottomSheet açılır: "DELETE HABIT?", "This will remove your streak, progress, and history permanently. This action cannot be undone.", "Delete Permanently" ve "Keep Habit" (`strings.xml:40-43`). Silmeyi onaylayınca alışkanlık silinir, hemen geri gidilir.
- **Durumlar:** Yükleniyor: boş kutu. Hata: son başarılı veri varsa o gösterilir (silme animasyonu sırasında), yoksa "Error loading habit".

### 8.7 Profile ("Insights") — `P/ui/screens/profileScreen/ProfileScreen.kt`
- **VM ve veri:** `ProfileViewModel` → `GetProfileStatsUseCase` → `ProfileStateMapper`.
- **Kartlar sırasıyla:** üst bar, Success kartı (3 sayfalı pager), STREAK PERFORMANCE, ACTIVE DAYS ANALYSIS, XP DISTRIBUTION, "TOTAL XP GAINED" grafiği. Ayrıntılar Bölüm 9'da.
- **Durumlar:** `isLoading` başlangıçta true, ama ekran bu alanı kullanmıyor; kartlar varsayılan boş değerlerle çiziliyor. Kartlara özel boş metinler Bölüm 9'da.

### 8.8 Settings — `P/ui/screens/settings/SettingsScreen.kt`
- **Açılış:** ⚙.
- **VM:** `SettingsViewModel` + `BackupViewModel`.
- **Bölümler:**
  - **App Preferences:** Theme → ThemeSelection, Language → LanguageSelection.
  - **Notifications:** "Quiet hours" anahtarı. Açıkken "Starts at" ve "Ends at" satırları tıklanabilir; bu satırlardan saat seçmek sessiz saatleri otomatik açar (`:325,336`). "Smart reminders" satırı yorum satırına alınmış.
  - **Backup & Restore:** Export Data, Import Data (onay diyaloğuyla). Ayrıntılar Bölüm 11'de.
  - **About:** "Share with your friends " (paylaşım metni ve Play bağlantısı), "Support our journey (Rate Us)" (uygulama içi değerlendirme), "Contact support" (geliştiricinin destek adresine, cihaz modeli ve Android sürümüyle önceden doldurulmuş e-posta).
- **Durumlar:** Yedekleme sırasında `LinearProgressIndicator`. Sonuç snackbar ile gösteriliyor.

### 8.9 ThemeSelection — `P/ui/screens/settings/ThemeSelectionScreen.kt`
- Seçenekler: System default, Light, Dark (`strings.xml:63-65`). Seçim anında uygulanır ve DataStore'a yazılır. Geri ile çıkılır.

### 8.10 LanguageSelection — `P/ui/screens/settings/LanguageSelectionScreen.kt`
- Seçenekler: 🇺🇸 English, 🇹🇷 Türkçe, 🇳🇴 Norsk (`Language.kt`). Seçince `AppCompatDelegate.setApplicationLocales` çağrılır ve değer DataStore'a yazılır.

### 8.11 Premium — `P/utils/PremiumPlanScreen.kt`
- **Açılış:** Üst bardaki "Pattern" yazısına dokunma.
- **İçerik:**
  - Başlık "Pattern Pro", alt başlık "Master your discipline with total control."
  - 3 plan:
    - "Lifetime Access", "Pay once, use forever", **$99.99**
    - "Annual Membership", "$2.49 / month", **$29.99**, "Best Value" etiketi (varsayılan seçili)
    - "Monthly Access", "Full access, billed monthly", **$4.99**
  - FEATURES / FREE / PRO tablosu
  - Düğme: Lifetime seçiliyse "Unlock Everything Forever", değilse "Unlock". Altında "Cancel anytime."
- **Aksiyon:** Düğme yalnızca geri gider (`NavHost.kt:140-142`). Satın alma yok.

### 8.12 Diğer diyalog ve sayfalar [D]
- `DeleteHabitConfirmation` (bottom sheet)
- `NotificationPermissionDialog`
- `PatternTimePickerDialog` (hatırlatıcı ve sessiz saatler)
- `PatternEmojiInputDialog`
- Grow süre çarkı ve Task hedef sayısı çarkı (AlertDialog)
- Settings içindeki import onay diyaloğu
- `PatternProBanner` ve `LockedProWrapper` bileşenleri tanımlı ama hiçbir yerde kullanılmıyor.

### Belirsizlikler
- Premium ekranına yalnızca başlık yazısı üzerinden gidilmesi kasıtlı mı (gizli giriş), yoksa eksik bir ikon mu? Yazının yanında bir taç ikonu (`ic_crown.xml`) var ama kullanılmıyor.

---

## 9. Profil ve istatistikler

Tüm hesaplar `P/domain/usecase/GetProfileStatsUseCase.kt` içinde. Her emisyonda `today = LocalDate.now()` alınıyor.

### 9.1 Temel metrikler [D]
```
done(h)    = h'nin tamamlanmış gün sayısı (tüm zamanlar, bugün dahil)
scheduled(h) = createdAt..dün arasında selectedDays'e göre planlı gün sayısı   (:72, :146-158)
missed(h)  = max(0, scheduled(h) − (bugünden önceki tamamlanma sayısı))       (:73-74)
doneCount  = Σ done,  missedCount = Σ missed
successRate = doneCount / (doneCount + missedCount)   (ikisi de 0 ise 0)
totalXP    = Σ done(h) × xp(h)        (xp(h) alışkanlığın şu anki formül değeri)
```
Bugün "missed" hesabına girmez; bugünkü tamamlanma ise "done" içine girer.

### 9.2 Kartlar

**1. Success kartı (`ProfileExtraCard`, 3 sayfa)**
- Sayfa 1 "Success Score": `successRate` yüzdesi, durum etiketi, "Done", "Missed" ve "Total XP". Durum etiketi `ProfileStateMapper.kt:36-40` kuralıyla belirleniyor:

| Başarı oranı | Etiket |
|---|---|
| ≥ 0,9 | ELITE |
| ≥ 0,75 | OPTIMAL |
| ≥ 0,5 | STABLE |
| ≥ 0,25 | GAINING |
| diğer | STARTING |

- Sayfa 2 "TOP 3 DONE": `done` değerine göre ilk 3. Boşsa "Keep going! No habits done yet."
- Sayfa 3 "TOP 3 MISSED": `missed` değerine göre ilk 3. Boşsa "Perfect! No missed habits."

**2. STREAK PERFORMANCE**
- En uzun seriye göre ilk 3 alışkanlık. En üstteki "PERSONAL BEST … DAYS" olarak gösteriliyor.
- İçgörü metni en iyi seriye göre seçiliyor (`ProfileStateMapper.kt:56-85`):

| En iyi seri | Başlık | Emoji |
|---|---|---|
| ≥ 66 | AUTOMATICITY REACHED | 🧬 |
| ≥ 21 | HABIT FORMATION | 🏗️ |
| ≥ 7 | MOMENTUM GAINED | 🔥 |
| > 0 | SPARK IGNITED | 🌱 |

- Seri yoksa "Consistency creates the rhythm of life.\nStart your first streak today."

**3. ACTIVE DAYS ANALYSIS**
- Her haftanın günü için oran = o gündeki tamamlanma sayısı / o günün planlı geçme sayısı. Planlı sayı `createdAt..bugün` aralığında hesaplanıyor (`:182-209`).
- En düşük oranlı gün < 0,9 ise ve ortalamanın 10 puandan fazla altındaysa şu metin gösteriliyor: "You are {fark}% more likely to miss habits on {Gün}s." Gün adı İngilizce biçimleniyor.
- Not: Paydada bugün dahil, ama "missed" hesabında bugün hariç; iki hesap tutarlı değil.

**4. XP DISTRIBUTION**
- BUILD, QUIT ve TASK için XP payı ve yüzdesi. Legend etiketleri "Growth", "Quitting", "Daily Tasks". En büyük pay vurgulanıyor.

**5. TOTAL XP GAINED**
- "Weekly" (son 7 gün), "Monthly" (son 30 gün) ve "Yearly" (son 12 ay, ay başından) sekmeleri var. **Kümülatif** çizgi: pencere başlangıcından önceki XP başlangıç değeri olarak ekleniyor (`:218-264`).
- Tooltip "{tarih}: {xp} XP", ayrıca "Peak: {max} XP" gösteriliyor. Veri yoksa "No data available yet".

### 9.3 Gerçek ve sabit veriler [D]
- Profilde gösterilen tüm sayılar gerçek veriden hesaplanıyor.
- Sabit olanlar: içgörü metinleri, etiket eşikleri ve Onboarding'deki örnek kart. Örnek kart profilde değil.
- Profil seviyesi (`levelInfo`) hesaplanıyor ama gösterilmiyor.

### Belirsizlikler
- "Missed" hesabı planlama için `selectedDays` kullanıyor; Home'daki görünürlükle çelişebilir (Bölüm 5).

---

## 10. Ayarlar ve kişiselleştirme

| Ayar | Varsayılan | Seçenekler | Kayıt yeri | Etki [D] |
|---|---|---|---|---|
| Tema | FOLLOW_SYSTEM | System default, Light, Dark | DataStore `theme_config` | `MainActivity.kt:60-91`: koyu/açık tema ve sistem çubuğu stili. Değişiklik anında uygulanır (bellekteki override). |
| Dinamik renk | Her zaman açık | Kullanıcı değiştiremez | — | API 31+ cihazlarda duvar kağıdı renkleri kullanılır. Uygulamanın yeşil paleti yalnızca API 26–30'da görünür (`Theme.kt:273-275`). |
| Dil | "en" | en, tr, nb | DataStore `preferred_language` + AppCompat yerel ayarı | Uygulama dili değişir. Çeviriler eksik: tr 30, nb 27, en 108 string. |
| Sessiz saatler | Kapalı, 22:00–08:00 | Aç/kapa, başlangıç ve bitiş saati | Room `settings_table` | Hatırlatıcıları bastırır (Bölüm 7.4) |
| Onboarding | Gösterilir | — | DataStore `is_first_run` | Tamamlanınca bir daha gösterilmez. Yeniden gösterme seçeneği yok. |

- **Verileri sıfırlama veya hesap özelliği yok** [D]. Sıfırlamaya en yakın işlem, içe aktarmanın tüm veriyi değiştirmesi.
- Dil seçimi yalnızca `SettingsViewModel.changeLanguage` içinde uygulanıyor. Manifest'te `autoStoreLocales` servis tanımı yok.

### Belirsizlikler
- [Ç] API 26–32 cihazlarda dil seçimi uygulama yeniden başlayınca kaybolabilir: AppCompat bu sürümlerde seçimi otomatik saklamaz ve uygulama DataStore'daki değeri açılışta yeniden uygulamıyor. Çalıştırarak doğrulanmadı.

---

## 11. Yedekleme ve geri yükleme

### 11.1 Dışa aktarma [D]
- Settings → "Export Data" sistem "Belge oluştur" ekranını açar. Önerilen dosya adı `pattern_backup_{epochMillis}.json`, MIME `application/json` (`SettingsScreen.kt:271`).
- Gson pretty-print ile yazılır (`P/di/JsonModule.kt:10-13`).
- **JSON şeması:** Üst seviye anahtarlar `BackupDto` içindeki `@SerializedName` değerleri. İç alanlar **Kotlin özellik adları**, yani camelCase; Room kolon adları değil.
```json
{
  "habits": [{
    "id": 1, "name": "...", "type": "BUILD|QUIT|TASK", "durationInMinutes": 30,
    "selectedDays": [true,true,true,true,true,false,false], "iconCode": "🔥",
    "isCompleted": false, "createdAt": 1730000000000, "accentColorHex": "#264653",
    "reminderTime": "09:00", "motivation": null, "taskCount": null,
    "startDate": "2026-11-02", "endDate": null, "frequencyType": "WEEKLY",
    "frequencyInterval": 1, "daysOfWeekBitmask": 31
  }],
  "daily_states": [{
    "habitId": 1, "date": "2026-11-02", "accumulatedTimeMs": 1800000,
    "activeSessionStartMs": null, "isCompleted": true, "completedCount": 0
  }],
  "settings": { "id": 0, "quietHoursEnabled": false, "startTime": "22:00",
                "endTime": "08:00", "totalXP": 20 }
}
```
- Gson varsayılan olarak `null` alanları yazmaz; örnekteki `null` değerleri dosyada görünmez [Ç].
- **Dışa aktarılan veriler:** tüm alışkanlıklar, tüm günlük durumlar, ayarlar (XP sayacı dahil).
- **Aktarılmayan veriler:** DataStore'daki tema, dil ve onboarding durumu. Ayrıca şema sürümü veya uygulama sürümü yazılmıyor.

### 11.2 İçe aktarma [D]
- "Import Data" → `OpenDocument` (`application/json`, `application/octet-stream`) → onay diyaloğu:
  - Başlık "Confirm Import"
  - Metin "This will PERMANENTLY REPLACE all current app data. Are you sure you want to continue?"
  - Düğmeler: kırmızı "Restore" ve "Cancel" (`strings.xml:86-88`)
- **Değiştirme modu:** Tek transaction içinde tüm günlük durumlar, alışkanlıklar ve ayarlar silinir, ardından yedektekiler yazılır (`HabitRepositoryImpl.kt:95-105`). Birleştirme yapılmıyor. Alışkanlık id'leri korunuyor.
- **Mesajlar** (sabit İngilizce, `BackupViewModel.kt:28-38`):
  - "Backup exported successfully"
  - "Backup imported successfully. Please restart the app if changes are not visible."
  - Hata: istisna mesajı veya "Failed to export backup" / "Failed to import backup". Geçersiz dosyada "Invalid backup file".
- `strings.xml` içindeki `settings_backup_success`, `settings_restore_success` ve `settings_backup_error` kullanılmıyor.
- **Geri yükleme sonrası:**
  - XP sayacı (A) yedekteki değer olur; B ve C geri yüklenen geçmişten hesaplanır.
  - Seri geri yüklenen tamamlanmalardan hesaplanır.
  - Ayarlar (sessiz saatler) yedektekiyle değişir; yedekte `settings` yoksa varsayılanlara döner, çünkü satır silindi.
  - **Hatırlatıcılara dokunulmaz:** eski alarmlar kalır, yenileri kurulmaz. Alarm tetiklendiğinde aynı id'li yeni alışkanlık okunur.
- Doğrulama yok. Gson Kotlin null güvenliğini atladığı için eksik alanlar null olarak yazılmaya çalışılır; NOT NULL kolonlarda transaction geri alınır ve hata mesajı gösterilir [Ç].

### Belirsizlikler
- Farklı uygulama sürümlerinden alınmış yedeklerin uyumluluğu test edilmedi.

---

## 12. Premium ve ürün yönü

### 12.1 `opt` branch'i (incelenen) [D]
- Premium ekranındaki özellik tablosu (`PremiumPlanScreen.kt:133-136`): "Unlimited Patterns", "AI Pattern Analysis", "Local-First Backup" ve "Custom Themes". **Hepsi FREE sütununda ✗, yani yalnızca Pro'da.**
- Fiyatlar sabit: $99.99 / $29.99 / $4.99.
- **Pro durumu hiçbir yerde tutulmuyor.** Veritabanında alan yok, DataStore'da anahtar yok, Billing bağımlılığı yok. `NavHost(isPro = false)` parametresi kullanılmıyor, `LockedProWrapper` ve `PatternProBanner` hiçbir yerde çağrılmıyor.
- **Vaat ile gerçek durum çelişiyor:** "Local-First Backup" (dışa/içe aktarma) şu an herkese açık. "Unlimited Patterns" için bir sınır yok. "AI Pattern Analysis" ve "Custom Themes" mevcut değil.

### 12.2 `main` branch'indeki ipuçları [D] (git geçmişinden)
`main` (son commit 2026-07-17) `opt`'ta olmayan bir freemium altyapısı içeriyor:
- `data/billing/BillingManager.kt`: Play Billing 7.1.1. Ürün kimlikleri `premium_monthly`, `premium_annual`, `premium_lifetime`.
- `PremiumRepository.kt`, `IsPremiumUserUseCase.kt`, `PremiumGuard.kt`, `PremiumViewModel.kt`
- `CheckHabitLimitUseCase.kt`: **ücretsiz kullanıcıya 5 alışkanlık** sınırı (`FREE_HABIT_LIMIT = 5`)
- `settings_table.is_premium` kolonu
- Commit mesajları: "ADD: Freemium Logic and Export/Import Data implementation", "ADD: mocking between premium and free", "Add: Settings Habit backup premium & premium plan screen"

`opt` branch'i bu dosyaları içermiyor; Billing kodu `opt`'a hiç taşınmamış ya da sonradan kaldırılmış.

### 12.3 Yarım veya kullanılmayan özellikler

| Özellik | Tamamlanma | Kanıt |
|---|---|---|
| Satın alma / Pro | Yalnızca arayüz | Bölüm 12.1 |
| INTERVAL sıklığı, `endDate` | Yalnızca domain mantığı | Bölüm 5.6 |
| "Smart reminders" ayarı | Yorum satırı; yalnızca string tanımlı | `SettingsScreen.kt` (yorum içinde), `strings.xml:71` |
| Risk altında uyarısı | Hesaplanıyor, gösterilmiyor | Bölüm 4.3 |
| Global seviye | Hesaplanıyor, gösterilmiyor | Bölüm 3.6 |
| "My Schedule" başlığı, "Total Completions" | Yalnızca string var | `strings.xml:14,38` |
| `HabitDao.getTotalXP`, `deleteHabitById`, `getCompletedDatesForHabit`, `getDailyStatesFromDate`, `DailyLogRepository.setTaskCompleted/incrementTaskCount` | Kullanılmayan veri katmanı kodu | grep ile çağıran bulunamadı |

### Belirsizlikler
- `main` ile `opt` arasındaki freemium kararının hangisinin güncel ürün yönü olduğu belirsiz (Bölüm 17).

---

## 13. Veri modeli sözlüğü

**Veritabanı:** `habit_database`, Room **sürüm 7** (`AppDataBase.kt:18-30`). 1'den 7'ye her adım için AutoMigration tanımlı. Şema dosyaları `app/schemas/.../AppDataBase/1..7.json` altında.

### 13.1 `habits` (`P/data/local/entity/Habit.kt`)

| Kolon | Tip | Varsayılan | Anlam ve kullanım [D] |
|---|---|---|---|
| `id` | INTEGER PK autoincrement | — | Kimlik. Bildirim ve alarm id'si olarak da kullanılıyor. |
| `name` | TEXT | — | İsim, en fazla 20 karakter |
| `type` | TEXT | — | `BUILD`, `QUIT` veya `TASK` |
| `duration_in_minutes` | INTEGER? | — | Yalnızca Grow. Diğer türlerde null. |
| `selected_days` | TEXT (JSON `[Boolean×7]`) | — | Seri, hatırlatıcı ve profil planlaması. Create ve Edit yazar. |
| `icon_code` | TEXT | — | Emoji veya `system:{ad}` (`PatternIcon.kt`) |
| `is_completed` | INTEGER (bool) | false | **Eski alan.** Her zaman false yazılıyor, okunmuyor. |
| `created_at` | INTEGER (ms) | now | Seri başlangıcı, profil, "Created on" |
| `accent_color_hex` | TEXT | "#77DD77" | Kart ve grafik rengi |
| `reminder_time` | TEXT? | null | "HH:mm"; null = hatırlatıcı yok |
| `motivation` | TEXT? | null | Not, bildirim metni |
| `task_count` | INTEGER? | null | Yalnızca Task (1–100) |
| `start_date` | TEXT (ISO) | "2024-01-01" | `isScheduledOn` alt sınırı. Create yazar. |
| `end_date` | TEXT? | null | Kullanılmıyor (yalnızca `isScheduledOn` okur) |
| `frequency_type` | TEXT | "DAILY" | `isScheduledOn`. Yalnızca Create yazar. |
| `frequency_interval` | INTEGER | 1 | Yazan yok |
| `days_of_week_bitmask` | INTEGER | 127 | `isScheduledOn`. Yalnızca Create yazar. |

### 13.2 `habit_daily_state` (`HabitDailyState.kt`)
PK `(habit_id, date)`, FK `habit_id → habits.id ON DELETE CASCADE`, index `habit_id`.

| Kolon | Tip | Varsayılan | Anlam |
|---|---|---|---|
| `habit_id` | INTEGER | — | Alışkanlık |
| `date` | TEXT `yyyy-MM-dd` | — | Cihazın yerel tarihi |
| `accumulated_time_ms` | INTEGER | 0 | Grow: kapanmış oturumların toplamı |
| `active_session_start_ms` | INTEGER? | null | Grow: aktif oturumun başlangıcı |
| `is_completed` | INTEGER (bool) | false | **Tüm türler için** tamamlanma bayrağı |
| `completed_count` | INTEGER | 0 | Task: sayaç. Drop: 0 veya 1. Grow: kullanılmıyor. |

Satır, ilk etkileşimde (başlatma veya işaretleme) oluşturuluyor. Hiç etkileşim olmayan günler için satır yok.

### 13.3 `settings_table` (`SettingsEntity.kt`)
Tek satır, `id = 0`.

| Kolon | Varsayılan | Anlam |
|---|---|---|
| `quiet_hours_enabled` | false | Sessiz saatler açık mı |
| `start_time` | "22:00" | Sessiz saat başlangıcı |
| `end_time` | "08:00" | Sessiz saat bitişi |
| `total_xp` | 0 | XP sayacı A (görünmüyor, Bölüm 3) |

### 13.4 DataStore `user_prefs` (`UserPreferences.kt:28-32`)

| Anahtar | Tip | Varsayılan | Yazan → okuyan |
|---|---|---|---|
| `is_first_run` | Boolean | true | Onboarding bitişi → `MainViewModel` |
| `theme_config` | String (`ThemeConfig`) | FOLLOW_SYSTEM | ThemeSelection → `MainViewModel`, Settings |
| `preferred_language` | String | "en" | LanguageSelection → Settings'teki etiket |

### 13.5 İlişkiler
- `habits 1—N habit_daily_state`: alışkanlık silinince günlük durumları da silinir.
- `settings_table` bağımsız.
- Alarm `PendingIntent` request code ve bildirim id'si = `habits.id`.

### Belirsizlikler
- Yok.

---

## 14. Tasarım dili ve kullanıcı deneyimi

### 14.1 Renk, tipografi ve şekil [D]
- **Renk:** Material 3. Uygulamanın kendi paleti yeşil tonlarında: light primary `#246A4B`, secondary `#3A693D`, background `#F5FBF4` (`P/ui/theme/Color.kt:4-24`). Orta ve yüksek kontrast varyantları tanımlı ama `contrastLevel` hep "normal". API 31+ cihazlarda dinamik renk bu paleti geçersiz kılıyor.
- **Tür renkleri:** Grow `#22C55E`, Drop `#FB7185`, Task `#6366F1` (seçicide). Alışkanlık kartında kullanıcının seçtiği renk kullanılıyor; koyu temada %30 yüzey rengiyle karıştırılıyor (`BaseHabitCard.kt:56-66`).
- **Tipografi:** Google Fonts üzerinden indirilen fontlar. Display, headline ve title stillerinde **Poppins**, gövde metinlerinde **Lato** (`Type.kt:17-47`).
- **Şekiller:** Kartlarda 28dp yuvarlaklık, halkalar ve hap biçimli başlık rozetleri. Başlıklar BÜYÜK HARF ve geniş harf aralıklı ("SETTINGS", "STREAK PERFORMANCE", "Set Duration" uppercase ve letterSpacing 2sp).
- **Splash:** Beyaz arka plan ve launcher ikonu; koyu tema varyantı yok (`res/values/themes.xml`).

### 14.2 Ortak bileşenler [D]
`P/ui/components/`:
- `DebouncedIconButton` (1000 ms)
- `HabitHeatMap`
- `HabitLevelIcon`
- `HabitProgressCard`
- `PatternEmojiInputDialog`
- `PatternIcon` (emoji veya `system:` ikonu)
- `PatternTimePickerDialog`
- `SectionHeader`

Home kartları için: `BaseHabitCard`, `TaskRing`, `TimerRing`, `StreakBadge`.

### 14.3 Animasyon ve geri bildirim [D]
- **Haptik:** gün pager'ında sayfa değişimi (TextHandleMove), takvimde "Today" (LongPress), detay ekranı, XP grafiği, saat seçici.
- **Animasyon:** Halkalarda yaylı ilerleme, basınca %88 küçülme, ✓ geçişi. Grow tamamlanınca 1,2 sn başarı ölçeklemesi. Ekran geçişleri: scale (çoğu ekran), slideUp/Down (Edit), fade (Premium). Takvim başlığında AnimatedContent.
- **Snackbar:** Add/Edit doğrulama, yedekleme sonucu.
- **Diyalog ve sheet:** Bölüm 8.12.

### 14.4 Genel görsel tarz [Ç]
Sakin, minimal ve "premium" hissi veren kartlar. Oyunlaştırma dili güçlü: "Level Up", "Begin Transformation", unvanlar, "ELITE" etiketi. Yuvarlak halkalar ve bol boşluk kullanılıyor.

### 14.5 Tutarlılıklar ve farklılıklar [D]
- Bazı ekranlar `strings.xml` kullanıyor: Settings, detay, onboarding, izin diyaloğu. Bazıları sabit İngilizce: Add/Edit adımları, HabitList, Profil kartları, Premium, Home boş durumları, bildirimler. Tanımlı string'ler bile kullanılmadan sabit metin yazılmış (ör. `home_empty_*`).
- Aynı tür için farklı adlar kullanılıyor (Bölüm 1.4).
- Add ve Edit ekranları büyük ölçüde kopya; doğrulama mesajları ve izin akışı farklı.
- `HabitCardModel.icon` (Build/CheckCircle/AddCircle ikonları) hesaplanıyor, ama kartta emoji kullanılıyor.

### Belirsizlikler
- Dinamik rengin her zaman açık olması, markanın yeşil paletini çoğu cihazda gizliyor. Bunun kasıtlı olup olmadığı bilinmiyor.

---

## 15. Kritik işlem akışları

### 15.1 Alışkanlık oluşturma
```
AddHabitScreen.onSaveAttempt (AddHabitScreen.kt:138-148)
 → AddHabitViewModel.saveNewHabit (AddHabitViewModel.kt:147-171)   [isValid değilse çık]
 → CreateHabitUseCase.execute (CreateHabitUseCase.kt:22-79)
     → Habit(domain) oluştur: bitmask, frequencyType, startDate=today
     → HabitRepository.upsertHabit → HabitDao.upsertHabit  (INSERT, yeni id)
     → ReminderManager.scheduleReminder(habit.copy(id))
         → reminderTime null ise cancel, değilse AndroidReminderScheduler.schedule → AlarmManager
 → onSuccess → popBackStack → Home (Room Flow ile yeni kart görünür)
Hata: catch {} → kullanıcıya bir şey gösterilmez
```

### 15.2 Alışkanlık düzenleme
```
HabitDetail ✎ → EditHabit(habitId)
EditHabitViewModel.init → loadHabit (getHabitOnce) + observeEmojis
Save (EditHabitScreen.kt:334-341) → saveHabit (:189-260)
 → getHabitOnce → copy(name,type,duration,taskCount,selectedDays,icon,color,reminder,motivation)
 → withTransaction {
      updateHabit → HabitDao.updateHabit
      tür değiştiyse: bugünkü HabitDailyState sıfırla (upsert) + tamamlandıysa addXP(−eski)
   }
 → reminderTime ? scheduleReminder : cancelReminder
 → EditHabitEvent.SaveSuccess → popBackStack
Yan etki: bitmask/frequencyType güncellenmez → Home'daki gün görünürlüğü değişmez
```

### 15.3 Task tamamlama ve geri alma
```
TaskRing (yalnızca bugün etkin) → HabitTaskCard (:48-54)
 hedef>1 ve tamamlanmamış: HomeUiEvent.OnTaskIncrement → HomeViewModel.onEvent
     → UpdateHabitProgressUseCase.incrementTask (Mutex + withTransaction)
         → getHabitOnce, getDailyStateOnce (yoksa yeni)
         → count+1; count ≥ hedef ise isCompleted=true
         → DailyLogRepository.upsertDailyState → HabitDao.upsertDailyState
         → yeni tamamlandıysa addXP(+15) → settings_table
 diğer: HomeUiEvent.OnTaskToggle(completed=!checked) → toggleTask
         → isCompleted=completed, completedCount = completed ? hedef : 0 → upsert
         → addXP(completed ? +15 : −0)
 → Room Flow → GetHabitProjectionDataUseCase → seri yeniden hesaplanır → kart güncellenir
```

### 15.4 Drop işaretleme ve geri alma
```
TaskRing → HabitQuitCard (:41-43) → OnTaskToggle → toggleTask
 → isCompleted=!önceki, completedCount=1/0 → upsert → addXP(+20 veya −0)
```

### 15.5 Grow zamanlayıcısını başlatma ve bitirme
```
TimerRing (bugün, tamamlanmamış) → HabitBuildCard (:127-137) → OnTimerStart
 → startTimer: active_session_start_ms=now → upsert; bellekte elapsedRealtime
Kart: produceState her 1 sn ilerler (UI)
Kalan ≤ 0 → LaunchedEffect(isTimerFinished) → onTimerFinished → OnTimerFinish
 → finishTimer: accumulated += oturum, active=null, isCompleted=true → upsert
               → addXP(+formül)
Pause/Resume: pauseTimer / resumeTimer (Bölüm 6.2)
```

### 15.6 Alışkanlık silme
```
HabitDetail 🗑 → ModalBottomSheet → "Delete Permanently"
 → HabitDetailsRoute.onDelete: viewModel.deleteHabit(id); onBack()    (HabitDetailsRoute.kt:75-78)
 → HabitDetailsViewModel.deleteHabit (viewModelScope)
     → getHabitOnce → HabitRepository.deleteHabit → HabitDao.deleteHabit
         → FK CASCADE: habit_daily_state satırları silinir
     → ReminderManager.cancelReminder(id) → AlarmManager.cancel
Değişmeyen: settings.total_xp, görünen bildirim
```

### 15.7 Hatırlatıcının tetiklenmesi
```
AlarmManager → AlarmReceiver.onReceive (action kontrolü, HABIT_ID)
 → goAsync + IO coroutine
 → getHabitOnce (yoksa çık), getSettingsOnce
 → reminderTime != null:
      !isQuietTime → NotificationHelper.showHabitReminder (kanal: Habit Reminders)
      AndroidReminderScheduler.schedule(habit) → sonraki planlı gün
 → pendingResult.finish
Dokunma → MainActivity(HABIT_ID) → MainContent LaunchedEffect → navigateToDetail
```

### 15.8 Yedekten geri yükleme
```
Settings "Import Data" → OpenDocument → onay diyaloğu "Restore"
 → BackupViewModel.importBackup → Loading
 → ImportBackupUseCase (IO): contentResolver.openInputStream → Gson.fromJson(BackupDto)
     → HabitRepository.restoreBackupData → withTransaction {
          deleteAllDailyStates, deleteAllHabits, deleteAllSettings
          upsert her habit, her dailyState, settings
       }
 → Success/Error → snackbar
Yan etki yok: alarmlar değişmez, DataStore değişmez
UI: Room Flow'ları yeni veriyi yayar (mesaj yine de "restart" önerir)
```

### Belirsizlikler
- Silmede `onBack()` hemen çağrılıyor; `viewModelScope` iptal edilmeden önce silmenin tamamlanıp tamamlanmadığı çalıştırılarak doğrulanmadı.

---

## 16. Kod incelemesiyle yanıtlanabilecek açık konular

### 16.1 v6 döneminde Task tamamlamaları hangi kolona yazılıyordu? [D]
- `opt` branch'inde **ayrıca commit edilmiş bir v6 hiç olmamış.** Veritabanı sürüm geçmişi (`git log` ile `AppDataBase.kt` üzerinden): 5 (2025-11) → 6 → 7 → 10 → 11 → 12 → 14 → 15 (2026-05-14) → **1'e sıfırlanmış** (`d2ff144`, 2026-05-15) → 2 → 5 (`01caeeb`, 2026-05-22) → **7** (`491d0b2`, 2026-07-31). Şema dosyaları 6.json ve 7.json aynı commit'te (`491d0b2`) eklenmiş.
- Hemen önceki commit'te (`8470781`) veritabanı sürümü 5. `UpdateHabitProgressUseCase.toggleTask` ve `incrementTask` **hem `isTaskCompleted` hem `isCompleted`** alanına aynı değeri yazıyordu (`8470781:.../UpdateHabitProgressUseCase.kt:111-112,136-137`). Okuma tarafında Task ve Quit için `isTaskCompleted`, Build için `isCompleted` kullanılıyordu (`:103-104`). Tamamlanma sorguları `is_completed = 1 OR is_task_completed = 1` biçimindeydi.
- **Sonuç:** O kodla oluşmuş verilerde iki kolon eşit. v6→v7 geçişinde `is_task_completed` kolonunun silinmesi, use case üzerinden yazılmış verilerde kayıp yaratmaz. İstisna: DAO'daki `setTaskCompleted` / `incrementTaskCount` sorguları yalnızca `is_task_completed` kolonunu güncelliyordu. Bu sorgular repository'de duruyordu ama use case'ler kullanmıyordu [Ç]. Daha eski commit'lerdeki yazma yolları ayrıca incelenmedi.
- **Ek risk [D]:** `main` branch'inde de bir "v6" şeması var ve farklı: `settings_table.is_premium` kolonu içeriyor, `habits` tablosunda `start_date` ve sonrası yok. `main` sürümünü kurmuş bir cihaz `opt` sürümüne geçerse Room, cihazdaki sürümü 6 olarak görür ve `opt`'un 6→7 auto-migration'ını uygular. [Ç] Şemalar uyuşmadığı için migration doğrulaması başarısız olur. Ayrıca 15→1 sıfırlaması nedeniyle eski geliştirme kurulumları "downgrade" durumuna düşer; `fallbackToDestructiveMigration` açık olduğundan bu durumda veri silinebilir.

### 16.2 Yayınlanmış sürüm izi var mı? [D]
- Git etiketi (tag) yok.
- Release branch'i yok. Branch'ler: `main`, `opt`, `detached` ve bunların `origin` kopyaları.
- `versionCode = 1`, `versionName = "1.0"`, `applicationId = com.example.pattern`. Bu kimlikle Play'e yükleme yapılamaz.
- Commit mesajlarında yayın izi yok.
- Sonuç: Yayınlanmış bir sürüm olduğuna dair iz bulunamadı.

### 16.3 `Allota/` [D]
- İçinde yalnızca `.git/` dizini var. Remote: `https://github.com/EmreRuy/Allota.git`, HEAD `main`, yerel commit yok ("does not have any commits yet").
- Pattern kaynaklarında, Gradle dosyalarında, `settings.gradle.kts` dosyasında ve README'de "allota" geçmiyor.
- **Pattern ile kod bağlantısı yok.**

### 16.4 `.artifacts/` [D]
- `.artifacts/` altında 19 UUID klasörü var (çoğu boş). `app/.artifacts/` altında 2 klasör var. Dosyaların tamamı Markdown: 5 `implementation_plan.artifact.md`, 5 `task.artifact.md`, 6 `walkthrough.artifact.md`.
- İçerik, bir yapay zekâ kodlama asistanının plan ve özet notları: takvim state koruma, tamamlama halkalarının standartlaştırılması, seri mantığı refaktörü, düzenleme sırasında zamanlayıcı durumu, dil geçişinde ekranın yanıp sönmesi, premium başlık animasyonu.
- Gradle dosyalarında ve `.gitignore`'da referans yok. **Uygulama ve build bu dosyaları kullanmıyor.** Repoda takip ediliyorlar.

### 16.5 Branch farkları [D]
- **İncelenen branch: `opt`**, HEAD `491d0b2` (2026-07-31). `origin/opt` ile aynı.
- **`detached`** = `opt`'tan bir commit geride (`8470781`). `opt`'a göre fazladan commit'i yok. Fark yalnızca `491d0b2` commit'i: veritabanı v5→v7, recurrence alanları, testler (49 dosya).
- **`main`** (`4a80bf1`, 2026-07-17): `opt` ile 2026-05-26'daki `bed934f` commit'inde ayrışmış. `main`'de `opt`'ta olmayan 18 commit var, `opt`'ta `main`'de olmayan 20 commit var.
  - `main`'e özgü olanlar: Play Billing / freemium (5 alışkanlık sınırı), `is_premium`, `DataResult` sarmalayıcı, `PremiumGuard`, navigasyon güncellemeleri. Veritabanı v6.
  - `opt`'a özgü olanlar: performans iyileştirmeleri, tema ve dil ekranları, yedekleme güncellemeleri, recurrence alanları, ikon araması. Veritabanı v7.
  - `git diff --stat main opt`: 171 dosya, +6058/−5338.

### Belirsizlikler
- 15→1 sürüm sıfırlamasından önceki commit'lerde Task yazma yolları ayrıntılı incelenmedi.

---

## 17. Ürün sahibine sorulması gereken sorular

1. **Haftalık plan için tek doğru kaynak hangisi olmalı (`selectedDays` mi, bitmask + `frequencyType` mi)?**
   - *Neden önemli:* Ana ekran bir kaynağı, seri, hatırlatıcı ve profil diğerini kullanıyor.
   - *Mevcut davranış:* Edit yalnızca `selectedDays` alanını güncelliyor; eski kayıtlar ana ekranda her gün görünüyor.
   - *Bağlı kararlar:* veri migration'ı, Edit düzeltmesi, INTERVAL özelliğinin geleceği.
2. **Kullanıcı geçmiş günleri işaretleyebilmeli mi? Evet ise kaç gün geriye kadar?**
   - *Neden:* Unutulan günler seriyi bozuyor.
   - *Mevcut:* Geçmiş günlerde halka devre dışı.
   - *Bağlı kararlar:* UI kilidi, seri ve XP kuralları, hile önleme.
3. **Drop türünde ✓ ne anlama gelmeli?** "Bugün uzak durdum" teyidi mi, yoksa hiçbir şey yapmamak başarı mı sayılmalı ve kullanıcı yalnızca "kaydım" mı demeli?
   - *Neden:* Bu, ürünün temel davranışı.
   - *Mevcut:* Olumlu teyit; işaretlenmeyen gün kaçırılmış sayılıyor.
   - *Bağlı kararlar:* veri modeli (relapse kaydı), seri ve XP mantığı, kart metni.
4. **Drop türünün resmi adı "Drop" mu, "Quit" mi?**
   - *Mevcut:* Seçicide "Drop", kartta "Quit".
   - *Bağlı kararlar:* metinler ve çeviriler.
5. **Grow tamamlaması geri alınabilmeli mi? Süre elle düzeltilebilmeli veya sıfırlanabilmeli mi?**
   - *Mevcut:* Geri alma kodu var ama UI erişilemez kılıyor; sıfırlama yok.
   - *Bağlı kararlar:* `TimerRing` davranışı, XP geri alma.
6. **Grow hedef süresi dolduğunda uygulama kapalıysa bildirim ve otomatik tamamlama olmalı mı?**
   - *Mevcut:* Yalnızca kart ekrandayken tamamlanıyor.
   - *Bağlı kararlar:* foreground service veya alarm ihtiyacı ve ek izinler.
7. **Kullanıcıya global bir seviye ve unvan gösterilmeli mi? Gösterilecekse XP hangi kaynaktan gelmeli?**
   - *Mevcut:* Global seviye hiçbir yerde görünmüyor; detayda alışkanlık başına seviye var; üç XP kaynağı birbirinden farklı.
   - *Bağlı kararlar:* `total_xp` alanının kaldırılması veya düzeltilmesi, Home ve Profil tasarımı.
8. **Alışkanlık süresi veya türü değiştiğinde geçmiş XP yeniden hesaplanmalı mı, korunmalı mı?**
   - *Mevcut:* Profil ve detay geçmişi yeni ayarlarla yeniden hesaplıyor.
   - *Bağlı kararlar:* XP'nin saklanma biçimi (gün başına kazanılan XP'nin kaydedilmesi).
9. **Silinen alışkanlığın XP'si ve istatistikleri korunmalı mı?**
   - *Mevcut:* Profilden düşüyor (CASCADE).
   - *Bağlı kararlar:* arşivleme veya soft-delete.
10. **"Risk altında" durumu kullanıcıya gösterilmeli mi? Hatırlatıcılar tamamlanmış alışkanlıklar için atlanmalı mı?**
    - *Mevcut:* Risk hesaplanıyor ama gösterilmiyor; tamamlanmış alışkanlıklar için de bildirim gönderiliyor.
    - *Bağlı kararlar:* kart tasarımı, `AlarmReceiver` mantığı.
11. **Freemium modeli: `main`'deki 5 alışkanlık sınırı ve Play Billing `opt`'a taşınacak mı? Pro'ya dahil özellikler neler olacak?**
    - *Mevcut:* `opt`'ta Premium yalnızca arayüz. Vaat edilen "Local-First Backup" herkese açık; "AI Pattern Analysis" ve "Custom Themes" yok.
    - *Bağlı kararlar:* hangi branch'in esas alınacağı, veritabanı şeması (`is_premium`), Premium ekranının metni.
12. **Hangi branch ana geliştirme hattı olacak (`opt` mu, `main` mi)?**
    - *Mevcut:* İki branch'in veritabanı v6 şemaları çakışıyor.
    - *Bağlı kararlar:* birleştirme stratejisi ve migration planı.
13. **Günlük ipucu bildirimi istenen bir özellik mi? Kapatılabilmeli ve sessiz saatlere uymalı mı?**
    - *Mevcut:* Her gün, kullanıcı verisinden bağımsız ve kapatılamaz.
14. **Takvimde günlere dokunarak tarih seçmek ve hafta şeridinde tamamlanma göstergeleri isteniyor mu?**
    - *Mevcut:* Günler tıklanamıyor, tarih yalnızca kart pager'ı kaydırılarak değişiyor; tamamlanma işareti yok.
15. **Dinamik renk (Material You) her zaman açık mı kalmalı, yoksa marka paleti mi kullanılmalı veya kullanıcı seçebilmeli mi?**
    - *Mevcut:* API 31+ cihazlarda marka renkleri görünmüyor.
16. **Desteklenecek diller ve ilk sürümde Norveççe gerekli mi?**
    - *Mevcut:* tr ve nb çevirileri yaklaşık %25–28 oranında tamamlanmış; ekranların çoğunda sabit İngilizce metin var.
17. **Premium ekranına giriş noktası ne olmalı?**
    - *Mevcut:* Yalnızca başlıktaki "Pattern" yazısına dokununca açılıyor; taç ikonu tanımlı ama kullanılmıyor.
18. **Yedek dosyası tema, dil ve onboarding durumunu da içermeli mi? Geri yükleme birleştirme seçeneği sunmalı mı?**
    - *Mevcut:* Yalnızca Room verisi aktarılıyor ve her zaman tümüyle değiştiriliyor.
