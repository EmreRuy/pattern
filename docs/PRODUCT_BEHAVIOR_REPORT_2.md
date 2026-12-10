# Pattern — Ürün Davranış Raporu 2

| Bilgi | Değer |
|---|---|
| İnceleme tarihi | 2026-12-10 |
| Branch | `feature/production-hardening` |
| Commit | `cd39194` "update: New design" + **commit edilmemiş geniş çalışma** (159 değişiklik; Insights, Haftalık rapor, form birleştirme, şema sıfırlama) |
| Önceki rapor | [`PRODUCT_BEHAVIOR_REPORT.md`](PRODUCT_BEHAVIOR_REPORT.md) (2026-11-06, branch `opt`, `491d0b2`) |
| Yöntem | Bugünkü kaynak kod (commit edilmemiş değişiklikler dahil) okundu. Build, unit testler ve lint çalıştırıldı ([`PROJECT_STATUS_REPORT_2.md`](PROJECT_STATUS_REPORT_2.md)). Uygulama Pixel 8 Pro emülatöründe 3 yıllık örnek veriyle açılıp Insights ekranları gözle kontrol edildi. |

**Kısaltmalar**
- `P/` = `app/src/main/java/com/example/pattern/`
- `res/` = `app/src/main/res/`
- **[D]** = koddan doğrulanmış gerçek
- **[Ç]** = koddan çıkarım; çalıştırılarak doğrulanmadı
- 🆕 = ilk rapordan sonra eklenen davranış · ✏️ = ilk rapordan sonra değişen davranış

**Bu rapor, ilk raporun güncel hâlidir.** İlk rapordaki her bölüm bugünkü koda göre yeniden yazıldı. Değişmeyen davranışlar kısaca tekrar edildi, değişenler işaretlendi.

---

## 0. İlk rapordan bu yana değişenler (özet)

| Alan | Önce (2026-11-06) | Şimdi |
|---|---|---|
| Tasarım | Yeşil Material 3 paleti, API 31+ cihazlarda dinamik renk, Poppins + Lato (Google Fonts'tan indirilen) | ✏️ **Monokrom** tasarım (açık gri üstünde siyah, koyu temada tersi), dinamik renk bilerek kapalı, uygulamaya gömülü **Manrope** fontu, yumuşak pastel alışkanlık renkleri |
| Ekleme / düzenleme | İki ayrı ekran (Add, Edit), farklı doğrulama ve izin akışları | ✏️ **Tek form** (`HabitFormScreen`), ikisi aynı kurallarla çalışıyor |
| Gün planlaması | Edit yalnızca `selectedDays` yazıyordu, ana ekran farklı gün gösterebiliyordu | ✏️ Her kayıtta üç alan (`selectedDays`, bitmask, `frequencyType`) birlikte yazılıyor; ana ekran ile seri ve hatırlatıcı aynı günleri kullanıyor |
| Insights | Başarı kartı (3 sayfa), seri performansı, aktif günler, XP dağılımı, XP grafiği | ✏️ **Yeniden tasarlandı:** Başarı puanı + Haftalık rapor bağlantısı, Consistency, En uzun seriler, Ritim, Ayrılan zaman, Kategoriye göre XP. XP grafiği kaldırıldı. |
| Yeni sayfalar | — | 🆕 Consistency detayı, Ritim detayı, **Haftalık rapor** (Odak + Keystone alışkanlık), Açık kaynak lisansları |
| Tamamlanma zamanı | Yalnızca tarih saklanıyordu | 🆕 Aynı gün yapılan tamamlamalarda saat de saklanıyor (`completed_at_ms`), "en iyi zaman" bundan hesaplanıyor |
| Takvim şeridi | Günlerde tamamlanma göstergesi yoktu | 🆕 Geçmiş günlerde ve bugünde tamamlanma halkası; başlıkta "x / y tamamlandı" sayacı |
| Seri zaman çizelgesi | 4 gün "D{n}", 🏆 kilometre taşları {2, 7, 14, 30, 50, 100, 365} | ✏️ Kilometre taşları 1, 3, 7, 14, 21, 30, 50, 100 … 365, sonra her 100 gün; "sonraki kilometre taşına n gün" metni |
| Dil | tr ve nb çevirilerinin büyük kısmı eksik, çok sayıda sabit İngilizce metin | ✏️ Üç dilde tam çeviri; bildirimler de uygulama dilinde |
| Silme | Silme sayfası, onay | ✏️ Yeni alt sayfa (`DeleteHabitSheet`), silme alarmı da iptal ediyor |
| Hata görünürlüğü | Kayıt ve yedek hataları yutuluyordu | ✏️ Form kaydı ve yedekleme hataları kullanıcıya mesajla gösteriliyor |
| Veritabanı | Sürüm 7 | ✏️ **Sürüm 1'e sıfırlandı** (uygulama henüz yayında değil). Yeni kolon: `completed_at_ms` |

---

## 1. Ürün özeti

### 1.1 Temel amaç ve ana döngü
Pattern çevrimdışı çalışan bir alışkanlık takip uygulaması [D]. Hesap, sunucu veya ağ izni yok. Manifest yalnızca bildirim, açılışta başlatma ve exact alarm izinlerini istiyor. Tüm veri cihazdaki Room veritabanında ve DataStore'da duruyor.

Ana döngü [D]:
1. Kullanıcı bir alışkanlık oluşturur: tür (Grow, Drop, Task), haftanın günleri, renk, ikon, isteğe bağlı hatırlatıcı ve motivasyon notu.
2. Ana ekran ("Habits") seçili güne planlı alışkanlıkları kart olarak listeler.
3. Kullanıcı **yalnızca bugünün kartlarında** işlem yapabilir: Task'ı işaretler veya sayacını artırır, Drop'u işaretler, Grow'un zamanlayıcısını başlatır.
4. Tamamlanan her gün XP kazandırır ve seriyi uzatır.
5. Kullanıcı ilerlemesini alışkanlık detayında ve 🆕 yeniden tasarlanan "Insights" sekmesinde görür. Insights'tan Haftalık rapora, Consistency ve Ritim detaylarına geçilir.

### 1.2 İlk açılıştan günlük kullanıma
1. **Splash** ✏️: Sistem splash ekranı, tercihler (ilk açılış ve tema) okunana kadar ekranda kalır; böylece uygulama yanlış temada veya yanlış ekranda açılmaz (`P/MainActivity.kt`, `P/MainViewModel.kt`). İlk açılışta başlangıç ekranı Onboarding, sonrasında Home olur. Home verisi hazır olunca splash kapanır.
2. **Bildirim izni** [D]: API 33+ cihazlarda, izin verilmemişse uygulama ilk kompoze edildiğinde sistem diyaloğu açılır. Bu, onboarding açıkken de olur. Sonuç işlenmez.
3. **Onboarding:** 3 sayfa (Bölüm 8.1). "Skip" veya son sayfadaki "Begin transformation" `is_first_run` değerini `false` yapar ve Home'a geçer. Onboarding geri yığından silinir.
4. **Günlük kullanım:** Home → alt bardaki "Add" → Home'da bugünün kartları → karta dokununca detay → "Insights" sekmesi.

### 1.3 Ürün kavramları sözlüğü

| Kavram | Koddaki adı | Anlamı [D] |
|---|---|---|
| Habit / Pattern | `Habit` | Takip edilen alışkanlık. Arayüzde bazen "pattern": düzenleme başlığı "Edit pattern", gün seçici "Set your pattern", Premium'da "Unlimited patterns". |
| Grow | `HabitType.BUILD` | Süre hedefli alışkanlık; zamanlayıcıyla tamamlanır. |
| Drop | `HabitType.QUIT` | Bırakılmak istenen alışkanlık. Kartta "Quit" yazar. |
| Task | `HabitType.TASK` | Günde 1–100 kez yapılacak sayaçlı görev. |
| Tamamlanma | `habit_daily_state.is_completed` | Bir alışkanlığın bir günde tamamlanmış sayılması. Tüm türler için tek bayrak. |
| Tamamlanma anı 🆕 | `completed_at_ms` | Alışkanlık kendi gününde tamamlandıysa saati. Sonradan tamamlanan günlerde boş. |
| XP | `ExperienceUtils` | Tamamlanan her gün için verilen puan (Bölüm 3). |
| Seviye | `LevelInfo` | XP eşiklerine göre 1–12 arası seviye ve unvan. Yalnızca alışkanlık detayında, o alışkanlığın kendi XP'siyle gösteriliyor. |
| Seri | `StreakInfo.currentStreak` | Bugünden (veya dünden) geriye doğru, planlı bir gün kaçırılana kadar sayılan tamamlanmış günler. |
| En uzun seri | `StreakInfo.longestStreak` | Oluşturma tarihinden bugüne en uzun kesintisiz seri. Insights'ta "Longest streaks". |
| Başarı puanı 🆕 | `SuccessTrend` | Son 30 günde planlı günlerin tamamlanma oranı ve önceki 30 güne göre değişimi. |
| Consistency 🆕 | `HabitConsistency` | Bir alışkanlığın bir dönemde planlı günlerinin kaçında yapıldığı. |
| Ritim 🆕 | `Rhythm` | Haftanın hangi gününde ve günün hangi diliminde alışkanlıkların yapıldığı. |
| Odak 🆕 | `Focus` | Dikkat isteyen alışkanlık için o haftaya özel öneri. |
| Keystone alışkanlık 🆕 | `KeystoneAnalysis` | Yapıldığı günlerde diğer alışkanlıkların belirgin şekilde daha çok yapıldığı alışkanlık. |
| Risk altında | `StreakInfo.isAtRisk` | Bugün planlı ama henüz tamamlanmamış. **Hesaplanıyor ama hâlâ hiçbir ekranda kullanılmıyor.** |
| Pro / Premium | `PremiumPlanScreen` | Yalnızca arayüz; Pro durumu hiçbir yerde tutulmuyor (Bölüm 12). |
| Sessiz saatler | `SettingsEntity.quietHoursEnabled` | Bu aralıkta alışkanlık hatırlatıcıları gösterilmez. |
| Motivasyon | `Habit.motivation` | İsteğe bağlı not. Bildirimde ve detayda görünür. |

### 1.4 Arayüzdeki ad ile koddaki adın farklı olduğu kavramlar [D]

| Kod | Arayüzdeki adı |
|---|---|
| `BUILD` | Tür seçicide "Grow" ("Build a habit by spending time on it"). Liste ekranında "{n} min session". Insights XP kartında "Growth". |
| `QUIT` | Tür seçicide "Drop" ("Leave a habit behind, day by day"). Home kartında "Quit". Detayda "Drop habit". Insights'ta "Quitting". |
| `TASK` | Seçicide ve kartta "Task" ("Check it off once or several times a day"). Liste ekranında "Daily task". Insights'ta "Daily tasks". |
| `Destination.Profile` | Alt barda "Insights". |
| `Destination.Home` | Alt barda "Habits". Üst barda uygulama adı "Pattern". |
| `Destination.HabitList` | "All habits". Home ve Insights'taki ☰ ikonuyla açılıyor. |
| `Destination.WeeklyReport` 🆕 | "Weekly report" |
| `Destination.ConsistencyDetail` 🆕 | "Consistency" |
| `Destination.RhythmDetail` 🆕 | "Rhythm" |

✏️ Tür artık string olarak değil, doğrudan `HabitType` enum'u olarak taşınıyor (`HabitFormUiState.habitType`).

### Belirsizlikler
- Drop türü için iki ad hâlâ kullanılıyor: seçicide "Drop", kartta "Quit".

---

## 2. Alışkanlık türleri

### 2.0 Tüm türlerde ortak kurallar [D]

✏️ **Oluşturma ve düzenleme tek formda** (`P/ui/screens/addHabitScreen/HabitFormScreen.kt`, `HabitFormViewModel.kt`, `HabitFormUiState.kt`). Düzenlemede form mevcut alışkanlıkla doldurulur.

| Alan | Zorunlu mu | Varsayılan | Sınır ve kaynak |
|---|---|---|---|
| İsim ("Title") | Evet, boş veya yalnızca boşluk olamaz | "" | En fazla 20 karakter, fazlası kesilir (`HabitFormViewModel.kt:31`). Kayıtta baştaki ve sondaki boşluklar silinir (`HabitDraft.toHabit`). |
| Tür ("Category") | Evet | Grow | Grow, Drop veya Task |
| Günler ("Set your pattern") | En az 1 gün | 7 günün tamamı | Pazartesi–Pazar. Dokunulan gün eklenir veya çıkarılır, sıra hep haftanın sırasıdır. Altında özet: "Every day", "Weekdays", "Weekends" veya gün listesi. |
| Renk ✏️ | Her zaman dolu | Mavi `#A6BFE8` | **28 renk:** 1 gri + 11 yumuşak pastel + 8 açık pastel + 8 koyu pastel (`P/ui/theme/HabitPalette.kt`). Eski veya bilinmeyen bir renk paletteki en yakın renge çevrilerek gösterilir. |
| İkon | Evet | "🔥" | Kategorili emoji listesi, arama ve özel emoji ("Custom icon"). |
| Motivasyon | Hayır | "" | Kayıtta kırpılır; boşsa `null`. |
| Hatırlatıcı | Hayır | Kapalı, "09:00" | 24 saat formatında tek saat |

**Kaydetme kontrolleri** ✏️ (`HabitFormUiState.inputErrorRes`): Önce isim, sonra gün kontrol edilir; ilk eksik için snackbar: "Please enter a habit name" veya "Please select at least one day". Renk seçimi artık zorunlu bir adım değil, çünkü her zaman bir değeri var.
- **Çift dokunma koruması** 🆕: Kayıt sürerken ve başarıdan sonra ikinci dokunuş yok sayılır (`isSaving`).
- **Kayıt hatası** ✏️: Kullanıcıya "Something went wrong. Please try again." gösterilir ve tekrar denenebilir.
- **Düzenlenen alışkanlık bulunamazsa** ✏️: Form kapanır (önceden sonsuz spinner'da kalıyordu).

**Kayıtta veritabanına yazılanlar** ✏️ (`P/domain/model/HabitDraft.kt`):
- `selected_days`: Pazartesiden Pazara 7 elemanlı Boolean listesi
- `days_of_week_bitmask`: aynı günlerin bitmask'i
- `frequency_type`: 7 gün seçiliyse `DAILY`, değilse `WEEKLY`
- Üçü **hem oluşturmada hem düzenlemede** birlikte yazılıyor.
- Oluşturmada `start_date` = bugün, `created_at` = şu an (ikisi de `AppClock`'tan). Düzenlemede `created_at`, `start_date` ve `end_date` korunur.
- Türün kullanmadığı alanlar `null` yazılır: Grow dışında süre, Task dışında hedef sayısı.

**Kartta görünenler** ✏️ (`BaseHabitCard.kt`):
- Kart, temanın kart rengi üzerinde düz bir yüzey. Solda alışkanlığın pastel rengiyle ikon.
- `currentStreak > 0` ise ikonun sağ üstünde 🔥 (`Whatshot`) rozeti var. O gün tamamlandıysa turuncu (`#CA7D44`, koyu temada `#EDB886`), değilse gri. **Sayı gösterilmez.**
- Ortada isim ve türe göre alt satır.
- Sağda 32dp eylem halkası. Tamamlanınca uygulamanın vurgu renginde dolu ✓ olur.
- 🆕 Tamamlanan kartın ikonu ve metni %50 soluklaşır, böylece kalan alışkanlıklar öne çıkar.

**Tarihe göre kart davranışı** [D]:

| Gün | Kart tıklanabilir mi | Eylem halkası | Seri rozeti |
|---|---|---|---|
| Gelecek | Hayır, kart %40 opak | **Gösterilmez** | Gösterilmez |
| Bugün | Evet | Etkin | Bugünkü mevcut seri |
| Geçmiş | Evet | Görünür ama **devre dışı** (%40 opak) | **Bugünkü** mevcut seri, o güne ait değil |

- ✏️ "Bugün" artık `HomeViewModel`'in `AppClock`'tan aldığı tarih. Uygulama ön plana her döndüğünde yenilenir. [Ç] Uygulama ekranda açıkken gece yarısı geçerse, bir sonraki ön plana dönüşe kadar önceki gün "bugün" sayılır.
- Bir günün durumu yalnızca `is_completed` bayrağıyla belirlenir. **Planlı bir günde bayrak false kalırsa gün "kaçırılmış" olur** (seriyi bozar, Insights'ta "Missed" sayılır).

---

### 2.1 Grow (kod: `BUILD`)

**Amaç:** Belirli bir süre yapılacak alışkanlık, örneğin "30 dk kitap okuma".

**Oluşturmada ek alan** ✏️: "Daily goal" altında "Duration" satırı; dokununca saat (0–23) ve dakika (0–59) çarkı açılır. Varsayılan 0 sa 30 dk. **0 sa 0 dk'da "Confirm" devre dışı**; kayıtta süre ayrıca en az 1 dakikaya yükseltilir. Maksimum 23 sa 59 dk.

**Kart** (`HabitBuildCard.kt`) ✏️:
- Alt satırda hedef süre ("30 m", "1 h 20 m"). Zamanlayıcı çalışırken veya kısmi ilerleme varken "geçen / hedef" (ör. "12:05 / 30 m"); geçen süre kalın yazılır ve hedefte durdurulur. Bir saati aşan sürelerde biçim `s:dd:ss`.
- "Goal Reached!" metni artık yok; tamamlanınca halka ✓ olur ve alt satırda hedef kalır.
- Halka ilerlemesi `1 − kalan/hedef`. İkon: çalışırken ⏸, durmuşken ▶, tamamlanınca ✓.

**Dokunma davranışı** [D]:

| Mevcut durum | Dokununca olan |
|---|---|
| Tamamlanmış | **Hiçbir şey olmaz.** Halka tamamlanınca tıklanamaz (`TimerRing.kt`: `enabled && !isCompleted`), bu yüzden kartın geri alma dalı hâlâ erişilemez. Grow tamamlaması arayüzden geri alınamaz. |
| Çalışıyor | `pauseTimer` |
| Durmuş ve süre birikmiş | `resumeTimer` |
| Hiç başlamamış | `startTimer` |

**Tamamlanma:** Kartın hesapladığı kalan süre 0'a indiğinde ve oturum aktifken kart `finishTimer` çağırır: `is_completed = 1`, 🆕 `completed_at_ms` = şu an (yalnızca bugünün kartıysa), XP eklenir. Kısmi ilerleme XP vermez ve seriye katkı yapmaz.

**XP:** Tamamlanan her gün için `10 + floor(süre_dk / 15) × 5`.

**Örnek:** "Okuma", 30 dk, Pzt–Cum. Bugün ▶ → oturum başlar. 10 dk sonra ⏸ → 600 000 ms birikir. ▶ ile devam. Toplam 30 dk dolunca kart ekrandaysa otomatik tamamlanır: ✓ ve +20 XP.

---

### 2.2 Drop (kod: `QUIT`)

**Amaç:** Bırakılmak istenen davranış, örneğin "Sigara".

**Oluşturmada ek alan yok** [D]. "Daily goal" bölümü Drop için gösterilmez.

**Kart:** Alt satırda "Quit". Sağda tek adımlı halka: boş veya ✓.

**Kullanıcı neyi işaretliyor?** [D] Halkaya dokunulunca `toggleTask` çağrılır. İşaretlenirse `is_completed = 1`, `completed_count = 1`, 🆕 `completed_at_ms` = şu an. Tekrar dokunulursa ikisi de sıfırlanır. [Ç] Kodda "bugün bu davranıştan uzak durdum" anlamında bir **olumlu teyit** modeli var; kartta açıklayıcı bir metin yok.

**Hiçbir şey yapılmayan gün:** Planlı günde işaretleme yapılmazsa gün kaçırılmış sayılır. Hiçbir şey yapmamak başarı **sayılmaz** [D].

**XP:** Tamamlanan gün için 20.

**Örnek:** "Sigara yok", her gün. Pazartesi ve Salı ✓, Çarşamba unutuldu. Perşembe seri 0'dan başlar. Geçmiş gün halkası devre dışı olduğu için sonradan düzeltilemez.

---

### 2.3 Task (kod: `TASK`)

**Amaç:** Günde bir veya birkaç kez yapılacak görev, örneğin "8 bardak su".

**Oluşturmada ek alan:** "Daily goal" altında "Repetitions"; 1–100 arası çark, varsayılan 1.

**Kart** ✏️: Alt satırda hedef 1'den büyükse "{n} times" (artık çevrili), değilse "Task". Çok adımlı görevde halkanın ortasında sayaç ve kısmi dolu halka.

**Dokunma davranışı** [D]:

| Hedef | Durum | Dokununca olan |
|---|---|---|
| 1 | İşaretsiz | `toggleTask(true)` → `completed_count = 1`, `is_completed = 1`, +15 XP |
| 1 | İşaretli | `toggleTask(false)` → ikisi de 0 |
| >1 | Tamamlanmamış | `incrementTask` → sayaç +1. Hedefe ulaşınca `is_completed = 1`, +15 XP |
| >1 | Tamamlanmış | `toggleTask(false)` → **sayaç tamamen 0'a döner**. Tek tek azaltma yok. |

**Kısmi tamamlanma:** XP kazandırmaz, seriye katkı yapmaz.

---

### 2.4 Kodda başka tür
Yok. `HabitType` yalnızca `BUILD`, `QUIT`, `TASK` içeriyor. Veritabanında bilinmeyen bir tür değeri varsa sessizce `BUILD` kabul ediliyor (`Converters.toHabitType`) [D].

### 2.5 Düzenlemede tür değişimi [D] ✏️
`P/domain/usecase/UpdateHabitUseCase.kt`: Tür değişirse güncelleme ile aynı transaction içinde **yalnızca bugünün** durum satırı sıfırlanır. Bugün tamamlanmışsa **eski türün** XP'si `total_xp` sayacından düşülür. Geçmiş günler eski türün değerleriyle kalır; Insights ve detay ise geçmişi yeni türün formülüyle yeniden hesaplar (Bölüm 3).

### Belirsizlikler
- Drop'ta ✓'in "bugün uzak durdum" anlamı hâlâ arayüzde açıklanmıyor.
- Grow tamamlamasının geri alınamaması kasıtlı mı? Geri alma kodu var, arayüz ona izin vermiyor.

---

## 3. XP ve seviye sistemi

### 3.1 XP formülleri [D] (değişmedi)
`P/domain/experience/ExperienceUtils.kt`:
```
TASK  → 15
QUIT  → 20
BUILD → 10 + floor(durationInMinutes / 15) × 5
Tamamlanmamış gün → 0
```
- Yalnızca tür ve (Grow için) hedef süre etkiliyor. Çarpan, bonus veya üst sınır yok. Kısmi ilerleme XP vermez. Bir alışkanlık günde en fazla bir kez XP kazandırır.
- `calculateHabitXP` ile `calculateMaxXP` aynı formülü iki kez yazıyor. `HabitDao.getTotalXP` SQL sorgusu hâlâ tanımlı ama kullanılmıyor.

### 3.2 XP'nin üç ayrı kaynağı [D]

| Kaynak | Nasıl hesaplanıyor | Nerede kullanılıyor |
|---|---|---|
| **A. `settings_table.total_xp`** | Olaylara göre `addXP(±n)` | `HomeViewModel` seviye hesaplıyor ama **hiçbir ekranda gösterilmiyor**. Yedeğe yazılıyor. |
| **B. Insights hesabı** ✏️ | Her alışkanlık için `tamamlanan gün sayısı × alışkanlığın şu anki XP değeri` | 🆕 "XP by category" kartı (ortadaki toplam ve tür payları), 🆕 Haftalık rapordaki "XP earned" (yalnızca o haftanın günleri) |
| **C. Detay hesabı** | Alışkanlığın tüm günleri üzerinde `calculateHabitXP` toplamı | Detaydaki "Mastery progress" kartı ve alışkanlığa özel seviye |
| (D. Günlük) | Bugünkü durumlardan XP | "All habits" ekranındaki "XP today" ve satırlardaki "+n XP" |

B ve C her zaman güncel geçmişten ve alışkanlığın **şu anki** ayarlarından yeniden hesaplanır; A olay tabanlıdır.

### 3.3 A sayacını değiştiren olaylar [D]

| Olay | Etki |
|---|---|
| Grow bitirme | +formül |
| Grow geri alma (`unfinishTimer`) | −formül (doğru durumla hesaplanıyor), ancak arayüzden tetiklenemiyor |
| Task/Drop işaretleme | +15 / +20 |
| **Task/Drop işaretini kaldırma** | **Hâlâ −0.** XP yeni durumla (`isCompleted = false`) hesaplandığı için 0 çıkıyor (`UpdateHabitProgressUseCase.toggleTask`). Puan geri alınmıyor. |
| Çok adımlı Task'ın hedefe ulaşması | +15 |
| Düzenlemede tür değişimi (bugün tamamlanmışsa) | −eski formül |
| Alışkanlık silme, süre değiştirme | Değişmez |
| Yedekten geri yükleme | Yedekteki değer aynen yazılır |

**Sonuç [D]:** Task/Drop işaretleyip kaldırmayı tekrarlayan kullanıcı A'yı sınırsızca artırabilir. A görünmediği için kullanıcıya yansımıyor.

### 3.4 Diğer durumlar [D]
- **Süre değiştirme:** Grow'u 30 dk'dan 60 dk'ya çıkarmak geçmiş tamamlanmaların B ve C değerini 20'den 30'a yükseltir.
- **Alışkanlık silme:** CASCADE ile günlük durumlar silinir; B, C ve tüm Insights hesaplarından düşer. A'da kalır.

### 3.5 Seviye sistemi [D] (değişmedi)
```
Eşikler  : [0, 100, 300, 700, 1500, 3100, 6300, 12700, 25500, 51100, 102300, 204700]
Unvanlar : Novice, Beginner, Apprentice, Learner, Practitioner, Consistent,
           Skilled, Advanced, Expert, Elite, Master, Grandmaster
level    = XP'nin geçtiği son eşiğin sırası + 1   → 1..12
progress = (XP − mevcut eşik) / (sonraki eşik − mevcut eşik), 0..1; son seviyede 1
```

### 3.6 XP ve seviyenin gösterildiği yerler [D] ✏️
- **Detay, "Mastery progress":** C kaynağı; seviye **alışkanlığın kendi XP'sinden**. Unvan, "{n} XP to {sonraki unvan}" veya son seviyede "Highest level reached", toplam XP ve seviye çubuğu.
- **Insights:** "XP by category" halkasının ortasında toplam XP (B), tür payları ve "%{n} of your XP comes from the “{kategori}” category." notu. **Seviye gösterilmiyor** (hesaplanıyor ama UI state'e taşınmıyor). "Total XP gained" grafiği **kaldırıldı**.
- **Haftalık rapor** 🆕: "XP earned" (o haftanın B değeri).
- **All habits:** satırlarda tamamlandıysa "+{xp}", değilse soluk "{maxXP}"; özet satırında "XP today +n".
- **Home:** XP veya seviye gösterilmiyor.
- **Onboarding:** sabit örnek kart, 1250 XP.

### 3.7 Sayısal örnekler

| # | Girdi | Sonuç |
|---|---|---|
| 1 | Grow 30 dk, bir gün | 10 + 2×5 = **20 XP** |
| 2 | Grow 80 dk | 10 + 5×5 = **35 XP** |
| 3 | Grow 10 dk | **10 XP** |
| 4 | Grow 1439 dk | 10 + 95×5 = **485 XP** |
| 5 | Task hedef 5, sayaç 4 | **0 XP**; 5. dokunuşta 15 |
| 6 | Drop 10 gün + Task 10 gün | Insights'ta **350 XP** (Quitting %57, Daily tasks %43) |
| 7 | Detayda 350 XP | Seviye 3 "Apprentice", ilerleme %12,5, "350 XP to Learner" |
| 8 | Grow 30 dk, 4 gün, sonra 60 dk yapıldı | Detay ve Insights **120**, A **80** |
| 9 | Task (hedef 1) ✓ → ✗ → ✓ → ✗ | A = 30, B/C = 0 |

### Belirsizlikler
- A kaynağının (`total_xp`) gösterilmeden tutulmasının amacı belirsiz.

---

## 4. Seri ve günlük durum mantığı

### 4.1 Algoritma [D] (değişmedi)
`P/domain/streak/StreakCalculatorImpl.kt` ilk rapordan beri değişmedi:
```
completed    = is_completed=1 olan tarihler
creation     = createdAt'in yerel tarihi        (startDate DEĞİL)
scheduled(d) = selectedDays[d.haftaGünü-1]

CURRENT: d = completed(today) ? today : today-1
         d ≥ creation iken: completed → +1 · değilse planlı → BREAK · değilse atla
LONGEST: creation..today: completed → cur++ · değilse planlı → cur = 0
atRisk = !completed(today) && scheduled(today)
```
- Bugün tamamlanmadıysa seri bozulmaz ("grace").
- Planlı olmayan günler seriyi bozmaz; o gün tamamlama yapıldıysa +1 ekler.
- `createdAt`'ten önceki tamamlanmalar sayılmaz.
- ✏️ Ana ekran bitmask'i, seri `selectedDays`'i kullanıyor; ama artık ikisi her kayıtta aynı yazıldığı için normal kullanımda aynı günleri gösteriyorlar.

### 4.2 Türlere göre seriyi artıran ve bozan koşullar [D] (değişmedi)

| Tür | Artıran | Bozan |
|---|---|---|
| Grow | Zamanlayıcı hedefe ulaşırsa | Planlı günün tamamlanmadan geçmesi |
| Drop | ✓ | Planlı günde ✓ olmaması |
| Task | Sayaç hedefe ulaşırsa | Planlı günde hedefin tamamlanmaması |

### 4.3 "Risk altında" [D]
Hâlâ hiçbir ekranda kullanılmıyor. En yakın ipucu Home kartındaki 🔥 rozetinin rengi (tamamlandıysa turuncu, değilse gri).

### 4.4 Geçmişe dönük işaretleme [D]
Arayüzden yapılamıyor. Geçmiş tamamlanma yalnızca yedekten geri yüklemeyle, zamanlayıcının ertesi güne taşmasıyla veya [Ç] uygulama açıkken gece yarısının geçmesiyle oluşabilir. Böyle bir tamamlanmanın 🆕 `completed_at_ms` değeri boş kalır, bu yüzden "en iyi zaman" hesabına girmez.

### 4.5 Ekranların veri kaynakları [D]

| Ekran | Kaynak | Ne gösteriliyor |
|---|---|---|
| Home kartı | `GetHabitProjectionDataUseCase(today)` ✏️ gün değişince yeniden kuruluyor | 🔥 var/yok |
| Detay | `getHabitWithHistoryStream` + `StreakCalculator` | Mevcut seri, motivasyon metni, zaman çizelgesi |
| Insights "Longest streaks" ✏️ | `calculateBestStreaks` | En uzun serisi olan 3 alışkanlık ve aşama notu |

**Detayın seri motivasyon metinleri** (`StreakCard.kt`) ✏️ — artık büyük harf değil, cümle düzeninde:

| Seri | Metin |
|---|---|
| ≤0 | Begin your transformation |
| 1 | The journey has begun |
| 2–3 | Strengthening the foundation |
| 4–6 | Momentum is building |
| 7–13 | ✏️ Finding your rhythm |
| 14–20 | Consistency is your strength |
| 21–29 | Elite habit in the making |
| 30–49 | Mastery of the craft |
| 50–99 | The power of discipline |
| 100+ | Architect of excellence |

**Zaman çizelgesi** ✏️ (`StreakTimeline.kt`, `P/domain/streak/StreakMilestones.kt`):
- Kilometre taşları: **1, 3, 7, 14, 21, 30, 50, 100, 150, 200, 250, 300, 365**, sonra 400, 500, 600 … (sonsuz).
- Çizelge 4 taş gösterir: ulaşılan en fazla 2 taş, sıradaki taş ve sonrakiler. Sıradaki taşa olan ilerleme bir çubukla gösterilir.
- Altında "{n} days to your next milestone".
- Örnek: seri 10 → gösterilen taşlar 3 ✓, 7 ✓, 14 (sıradaki, %43), 21; "4 days to your next milestone".

### 4.6 Tarihli örnekler
Bugün **Perşembe 2026-12-10**.
1. **Her gün planlı, bugün tamamlanmamış.** Oluşturma 6 Aralık. 6–9 Aralık tamamlandı → **current 4**, `atRisk = true`, 🔥 gri.
2. **Aynısı, bugün de tamamlandı** → **current 5**, 🔥 turuncu, longest 5.
3. **Pzt–Cum, Çarşamba kaçırıldı.** Oluşturma 30 Kasım (Pzt). 30 Kasım–4 Aralık ve 7, 8 Aralık tamamlandı; 9 Aralık (Çar) kaçırıldı; bugün henüz değil. Current: 9 Aralık planlı ve yapılmamış → **current 0**. Longest: 30 Kasım–4 Aralık = 5, hafta sonu atlanır, 7–8 Aralık ile **7**.
4. **Bugün oluşturulan alışkanlık:** geçmiş boş → current 0, longest 0, rozet yok.

### Belirsizlikler
- Seri `createdAt`, ana ekran `startDate` kullanıyor. Yeni alışkanlıklarda ikisi aynı gün; farkı ancak yedekten gelen veri ortaya çıkarır.

---

## 5. Planlama ve takvim

### 5.1 Gün seçimi [D]
Formda Pazartesiden Pazara 7 gün; varsayılan hepsi. "Her X günde bir" veya bitiş tarihi seçilemiyor.

### 5.2 Alanlar [D] ✏️

| Alan | Anlam | Yazan | Okuyan |
|---|---|---|---|
| `selectedDays` | Haftalık planlı günler | Oluşturma **ve** düzenleme | Seri, hatırlatıcı, tüm Insights hesapları, detaydaki "Frequency", formun doldurulması |
| `daysOfWeekBitmask` | Aynı günlerin bitmask'i | ✏️ Oluşturma **ve** düzenleme | `Habit.isScheduledOn` (Home kartları ve takvim halkaları) |
| `frequencyType` | `DAILY` / `WEEKLY` / `INTERVAL` | ✏️ Oluşturma **ve** düzenleme | `isScheduledOn` |
| `frequencyInterval` | INTERVAL için | Hiçbir yer | `isScheduledOn` |
| `startDate` | Planlamanın başladığı gün | Oluşturma (bugün); düzenlemede korunur | `isScheduledOn` |
| `endDate` | Planlamanın bittiği gün | Hiçbir yer | `isScheduledOn` |
| `createdAt` | Oluşturma anı | Oluşturma | Seri, Insights, detay "Created on", aktivite ızgarası |

### 5.3 Ana ekranda görünme kuralı [D] (değişmedi)
```
date < startDate                    → görünmez
endDate != null && date > endDate   → görünmez
DAILY → görünür · WEEKLY → bitmask'te günün biti açıksa · INTERVAL → (date − startDate) % interval == 0
```

| Gün | Davranış |
|---|---|
| `startDate` öncesi | Görünmez |
| Geçmiş | Görünür, düzenlenemez, o günün durumu gösterilir (son 3 ay) |
| Bugün | Görünür ve düzenlenebilir |
| Gelecek | Görünür, soluk, tıklanamaz |

### 5.4 Takvim yapısı [D] ✏️
- **Gün pager'ı:** Sayfa 0 = **2024-01-01**; daha önceye gidilemez. Yatay kaydırma, her sayfa geçişinde haptik.
- **Hafta şeridi:** Pazartesi başlangıçlı, gün pager'ını takip eder. **Kullanıcı kaydıramaz, günlere dokunulamaz.** 🆕 Bugün ve geçmiş günlerde, o gün planlı alışkanlık varsa, günün sayısının çevresinde tamamlanma halkası (tamamlanan / planlı). Seçili gün ve bugün vurgulu. Ekran okuyucu tarihi ve tamamlanma oranını okur.
- **Başlık** ✏️: Büyük başlıkta "Today", "Yesterday", "Tomorrow" veya gün adı (yerel dilde); altında yerel biçimde tarih, bugünse yanında günün dilimi (Morning 05–11, Afternoon 12–16, Evening 17–20, Night 21–04). Sağda 🆕 "{tamamlanan} / {planlı} completed" sayacı.
- ✏️ İlk rapordaki "etikete dokununca bugüne dön" davranışı artık yok: başlıkta tıklanabilir öğe bulunmuyor [D]. Bugüne dönmenin yolu kaydırmak.
- **Seçili tarih** `SavedStateHandle`'da korunuyor. Ön plana dönüşte gün değiştiyse ve kullanıcı "bugün"e bakıyorsa yeni güne geçiliyor.
- **Veri penceresi** (değişmedi): Günlük durumlar ve şerit halkaları yalnızca `[bugün − 3 ay, bugün + 1 ay]` için yükleniyor. Daha eski günlerin kartları tamamlanmış olsa bile boş görünür.

### 5.5 Tamamlanmış günlerin gösterimi [D]
- **Home:** Kart halkasında ✓ veya dolu yay; 🆕 hafta şeridinde günlük tamamlanma halkası.
- **Detay "Activity pulse"** ✏️: Son 53 haftanın Pazartesi–Pazar ızgarası. Hücreler: tamamlanmış, boş, gelecek. Oluşturmadan önceki tamamlanmalar sayılmaz. Ay etiketleri ayın ilk tam haftasında. Başlık altında "{n} completed days in the past year".
- 🆕 **Haftalık rapor "Day by day"**: o haftanın her günü için tamamlanma oranı.

### 5.6 INTERVAL ve `endDate` [D]
`isScheduledOn` destekliyor ama hiçbir UI bu değerleri atamıyor; Insights hesapları da yalnızca `selectedDays`'e bakıyor.

---

## 6. Zamanlayıcı davranışı (Grow)

### 6.1 Veritabanı alanları [D]
`habit_daily_state` satırında: `accumulated_time_ms` (kapanmış oturumlar), `active_session_start_ms` (çalışıyorsa başlangıç anı), `is_completed`, `completed_count` (Grow'da kullanılmıyor), 🆕 `completed_at_ms`. Bellekte ayrıca `habitId → elapsedRealtime` başlangıçları.

### 6.2 Akışlar [D]
`UpdateHabitProgressUseCase.kt`, hepsi `Mutex` + transaction. Saat değerleri artık `AppClock`'tan:

| İşlem | Koşul | Etki |
|---|---|---|
| `startTimer` | Tamamlanmamış ve çalışmıyor | `active = now` |
| `pauseTimer` | Çalışıyor | `accumulated += oturum`, `active = null` |
| `resumeTimer` | Duruyor | `active = now` |
| `finishTimer` | Tamamlanmamış | `accumulated += oturum`, `active = null`, `is_completed = 1`, 🆕 `completed_at_ms`, +XP |
| `unfinishTimer` | Tamamlanmış | `is_completed = 0`, `completed_at_ms = null`, −XP. **UI'dan çağrılamıyor.** |

**Oturum süresi:** Bellekte başlangıç varsa `elapsedRealtime` farkı, yoksa (uygulama yeniden başladıysa) duvar saati farkı.

### 6.3 Diğer davranışlar [D] (değişmedi)
- Birden fazla zamanlayıcı aynı anda çalışabilir.
- Tamamlama **yalnızca kart ekranda kompoze edilmişken** gerçekleşir; komşu gün sayfaları da kompoze edilir.
- Arka planda servis, bildirim veya alarm yok; oturum veritabanında "çalışıyor" kalır.
- Ertesi gün dünün oturumu dünün satırında sürer; [Ç] dünün sayfası açılınca hedef aşılmışsa dün tamamlanmış sayılır ve `completed_at_ms` boş kalır.
- Sıfırlama veya elle süre düzeltme yok.

### 6.4 Insights'a etkisi 🆕
- **Time invested:** Zamanlayıcıyla geçirilen süre, alışkanlık bitirilmemiş olsa da harcandığı günde sayılır. Hâlâ çalışan oturum sayılmaz.
- **Haftalık rapor "Time":** Aynı kural, haftanın günleri için.

---

## 7. Hatırlatıcılar ve bildirimler

### 7.1 Hatırlatıcı kurma [D] ✏️
- Alışkanlık başına **tek** saat ve aç/kapa anahtarı, 24 saat formatında.
- ✏️ **Add ve Edit aynı izin akışını kullanıyor:** Bildirimler kapalıyken anahtar açılırsa veya saate dokunulursa "Enable reminders" diyaloğu açılır ("Maybe later" veya ayarlara git). Kullanıcı izni verip dönerse hatırlatıcı otomatik açılır.
- Tekrar: alışkanlığın planlı günleri (`selectedDays`).

### 7.2 Bir sonraki zamanın hesaplanması [D] (değişmedi)
```
selectedDays'te hiç gün yoksa → planlanmaz
Bugün planlı ve saat henüz geçmediyse → bugün
değilse 1..7 gün içinde ilk planlı gün
```
- `AlarmManager`: exact alarm izni varsa `setExactAndAllowWhileIdle`, yoksa inexact `setAndAllowWhileIdle`; `RTC_WAKEUP`; request code = `habitId`.
- ✏️ Oluşturma ve düzenleme aynı `ReminderScheduler.schedule` çağrısını kullanıyor; saat yoksa alarm iptal ediliyor.
- Yeniden planlama: her tetiklemeden sonra; `BOOT_COMPLETED`, `QUICKBOOT_POWERON`, `TIMEZONE_CHANGED`, `TIME_SET`.
- Silmede iptal ediliyor (`DeleteHabitUseCase`). Yedekten geri yüklemede **hâlâ değişmiyor**.

### 7.3 Tetiklenme ve bildirim [D]
1. Alışkanlık yoksa veya hatırlatıcı kapalıysa hiçbir şey yapılmaz.
2. Sessiz saat değilse bildirim gösterilir; sessiz saatte **atlanır**, ertelenmez.
3. Her durumda sonraki alarm kurulur.
4. **Alışkanlığın o gün tamamlanıp tamamlanmadığı hâlâ kontrol edilmiyor.**

| Bildirim | Kanal | Başlık | Metin |
|---|---|---|---|
| Hatırlatıcı | "Habit Reminders", yüksek önem | "Time for your habit!" | Motivasyon, yoksa "Stay consistent with: {isim}" |
| Günlük ipucu | "General Updates", varsayılan önem | 4 ipucundan biri | İpucunun gövdesi |

- ✏️ Kanal adları ve metinler artık **uygulamanın seçili dilinde**.
- İkonlar hâlâ sistem ikonları (`ic_lock_idle_alarm`, `ic_dialog_info`). Eylem düğmesi yok.
- Hatırlatıcıya dokununca uygulama açılır ve o alışkanlığın detayına gidilir.

### 7.4 Sessiz saatler [D] (değişmedi)
Varsayılan 22:00–08:00, kapalı. Başlangıç < bitiş ise aralık içi; değilse gece yarısını aşan aralık. Başlangıç ile bitiş eşitse gün boyu sessiz. Yalnızca hatırlatıcılara uygulanıyor.

### 7.5 Günlük ipucu [D]
24 saatte bir, ilk çalışma yaklaşık 12 saat sonra. Kullanıcı verisine bakmıyor, **sessiz saatlere uymuyor, kapatma ayarı yok.** İpuçları: "Consistency is key. Even 5 minutes counts!", "Track your progress", "Small wins lead to big changes", "Habit Tip".

### 7.6 İzinler [D]
- `POST_NOTIFICATIONS`: açılışta ve formda isteniyor. Reddedilirse alarmlar kurulur ama bildirim görünmez; Ayarlar'da izin durumu gösterilmiyor.
- `SCHEDULE_EXACT_ALARM`: manifest'te var, kullanıcıdan istenmiyor.

---

## 8. Ekran ekran uygulama haritası

Navigasyon `P/ui/navigation/NavHost.kt`. **Alt bar** Home ve Insights'ta: "Habits", "Add", "Insights". ✏️ Her sayfa bir kez açılır; hızlı çift dokunuş aynı sayfayı iki kez açmaz veya alttaki sayfayı kapatmaz (`NavActions.open`, `close`). Ortak üst bar (Home ve Insights): ☰ → All habits, ortada **"Pattern" yazısı → Premium** (görünür ipucu yok), ayar ikonu → Settings.

### 8.1 Onboarding
- 3 sayfa: "Design your better self", "Mastery in every step", "Discipline without noise" (metinler ilk raporla aynı, cümle düzeninde ve çevrili).
- "Level up" sonraki sayfa, son sayfada "Begin transformation"; "Skip" her zaman bitirir. Mastery sayfasında sabit örnek kart (1250 XP).
- Çıkış: Home; onboarding geri yığından silinir.

### 8.2 Home
- **Veri:** `HomeViewModel` → alışkanlıklar, tamamlanma tarihleri, 4 aylık durumlar, seriler ve 🆕 günlük tamamlanma oranları.
- **Bileşenler:** üst bar, tarih başlığı ve tamamlanma sayacı, hafta şeridi, gün pager'ı içinde kartlar, alt bar.
- **Durumlar:** Hiç alışkanlık yoksa "Start by adding your first habit!", o gün planlı yoksa "No habits scheduled for this day!". Hata: "Something went wrong. Please try again."

### 8.3 All habits
- ☰ ile açılır. **Tüm alışkanlıklar** alfabetik (dile duyarlı sıralama). Özet: "Total", "Done today", "XP today +n". Arama 300 ms gecikmeli. Satırda ikon, isim, tür etiketi ve XP.
- Durumlar: "No habits yet" / "Your habits will appear here when you create one.", aramada sonuç yoksa "No matching habits".

### 8.4 Habit form (Add ve Edit) ✏️
- **Açılış:** alt bardaki "Add" (yeni) veya detaydaki ✎ (düzenleme, alttan açılır).
- **Adımlar** (aynı ekranda):

| Adım | Başlık | İçerik |
|---|---|---|
| Main | "New habit" / "Edit pattern" | İsim, ikon ve renk; "Structure" bölümünde Category ve Reminder; "Mindset" bölümünde Motivation |
| Category | "Category" | Grow/Drop/Task seçici ve açıklamaları, "Set your pattern" gün seçici, "Daily goal" |
| Color | "Select color" | 28 renk; seçince Main'e döner |
| Emoji | "Choose icon" | Arama, kategori çipleri, ızgara, "Custom icon" diyaloğu |
| Motivation | "Motivation" | "Add a reason or quote…" |

- **Sonuç:** başarıda form kapanır. Hata mesajı snackbar ile.

### 8.5 HabitDetail ✏️
- **Açılış:** Home kartı, All habits satırı veya hatırlatıcı bildirimi.
- **Üst bar:** alışkanlığın adı, geri, ✎, 🗑.
- **Bölümler:** seri kartı (sayı, "day streak", motivasyon metni, zaman çizelgesi), "Mastery progress", "Motivation" (varsa), "Activity pulse", "Management" (Goal, Frequency, Reminder, Created on).
- **Silme** ✏️: Alt sayfa: "Delete habit?", "This will remove your streak, progress, and history permanently. This action cannot be undone.", "Delete". Onaydan sonra sayfa hemen kapanır; silinen alışkanlık kapanış animasyonu sırasında görünmeye devam eder.
- **Durumlar:** yüklenirken boş sayfa, hata: "Error loading habit".

### 8.6 Insights 🆕 (Bölüm 9)
- Hiç alışkanlık yoksa tek mesaj: "Add a habit to see your insights here."
- Veri gelene kadar kartlar çizilmiyor (sıfırlarla açılıp boyut değiştirmesin diye).

### 8.7 Consistency detayı 🆕
- Üstte dönem seçici: **7 days / 30 days / 90 days**.
- "Most consistent" ve "Needs attention" kartları (Bölüm 9.4).

### 8.8 Ritim detayı 🆕
- "Time of day" kartı ve "Active days" kartı (Bölüm 9.6).

### 8.9 Haftalık rapor 🆕
- **Açılış:** Insights'ın ilk kartındaki "Weekly report" satırı. **Geçen hafta ile açılır.**
- Üstte hafta gezgini: "This week", "Last week" veya "{n} weeks ago" ve tarih aralığı; önceki/sonraki ok. Bu haftadan ileri gidilemez; ilk alışkanlıktan önceki haftaya geri gidilemez.
- Kartlar: özet, "Day by day", "Most consistent", "Needs attention", 🆕 "This week's focus", 🆕 "Keystone habit" (son ikisi yalnızca bu hafta ve geçen hafta). Ayrıntı Bölüm 9.8.

### 8.10 Settings ✏️
- **Preferences:** Theme, Language.
- **Notifications:** "Quiet hours" ("No habit reminders during this time"); açıkken "Starts at" ve "Ends at".
- **Backup & restore:** "Export data", "Import data" (onay diyaloğuyla).
- **About:** "Share with your friends", "Support our journey (Rate Us)", "Contact support", 🆕 "Open source licenses".

### 8.11 ThemeSelection
System default, Light, Dark; anında uygulanır. ✏️ Bir sonraki splash ekranı da seçilen temada çizilir.

### 8.12 LanguageSelection ✏️
English, Türkçe, Norsk. Seçim `AppCompatDelegate.setApplicationLocales` ile uygulanıyor ve 🆕 manifest'teki `autoStoreLocales` servisiyle saklanıyor; artık DataStore'da ayrı bir dil anahtarı yok.

### 8.13 Licenses 🆕
AboutLibraries ile oluşturulan açık kaynak lisans listesi (Manrope fontunun lisansı dahil).

### 8.14 Premium
Bölüm 12. Ekranda geri düğmesi yok; [Ç] yalnızca sistem geri hareketiyle veya satın al düğmesiyle kapanıyor.

### 8.15 Diğer diyalog ve sayfalar [D]
`DeleteHabitSheet`, bildirim izni diyaloğu, saat seçici (hatırlatıcı ve sessiz saatler), özel emoji diyaloğu, süre ve tekrar çarkları, içe aktarma onayı. `PatternProBanner` ve `LockedProWrapper` tanımlı ama kullanılmıyor.

---

## 9. Insights (Profil) 🆕

Insights tamamen yeniden yazıldı. Her kart kendi saf hesabını kullanıyor (`P/domain/usecase/`) ve veriler her değişiklikte güncelleniyor. Bugünün tarihi ve saat dilimi `AppClock`'tan geliyor.

### 9.1 Ortak kurallar [D]
- **Planlı gün:** alışkanlığın `selectedDays`'inde olan ve oluşturma tarihinden sonraki gün.
- **Bugün:** henüz bitmediği için **yalnızca tamamlandıysa** planlı sayılır; tamamlanmadıysa "kaçırılmış" sayılmaz.
- Planlı olmayan bir günde veya oluşturmadan önce yapılan tamamlama oranlara girmez.
- Silinmiş alışkanlıkların verisi hiçbir hesaba girmez.

### 9.2 Kart sırası
1. Başarı puanı (+ Haftalık rapor satırı)
2. Consistency
3. Longest streaks
4. Rhythm
5. Time invested
6. XP by category

Odak, "Needs attention" listesi ve Keystone alışkanlık ana sayfada değil, ait oldukları sayfalarda.

### 9.3 Başarı puanı [D]
```
oran      = son 30 günde tamamlanan planlı gün / planlı gün
değişim   = (oran − önceki 30 günün oranı) × 100, tam puana yuvarlanır
```
- Büyük yüzde, seviye etiketi, değişim ("+5 pts" / "−3 pts", "vs previous 30 days"), "of scheduled habits done in the last 30 days", "Done" ve "Missed" sayıları.
- Seviye yalnızca son 30 günde **en az 7 planlı gün** varsa gösterilir:

| Oran | Etiket |
|---|---|
| ≥ %90 | Elite |
| ≥ %75 | Optimal |
| ≥ %50 | Stable |
| ≥ %25 | Gaining |
| diğer | Starting |

- Hiç planlı gün yoksa: "Complete your scheduled habits to see your completion rate."
- Altında "Weekly report" satırı: geçen haftanın oranı; geçen hafta planlı gün yoksa "After your first full week".

### 9.4 Consistency [D]
- **Kart:** Son 30 günün en tutarlı **3** alışkanlığı, her satırda yüzde. Sıralama: oran, eşitse daha çok yapılan önce. Hiç yapılmamış alışkanlık listeye girmez. Boşsa "Complete your habits to see which ones you keep up best." Altında "See details".
- **Detay sayfası:** 7 / 30 / 90 gün seçici.
  - "Most consistent": en tutarlı 3 (en az bir kez yapılmış).
  - "Needs attention": geri kalanlardan **en az bir kez kaçırılmış** olanlar, en düşük oran önce (eşitse daha çok kaçırılan), en fazla 3. Bir alışkanlık iki listede birden olmaz. Boşsa "Nothing missed in this period."

### 9.5 Longest streaks [D]
- **Tüm zamanların** en uzun serisi olan 3 alışkanlık; her satırda alışkanlık ve "{n} days". (Alt metinler 2026-12-10'da kaldırıldı.)
- Altında en uzun serinin aşamasına göre bir not (`StreakMilestone`, 7 / 21 / 66 gün):

| En uzun seri | Not |
|---|---|
| < 7 | After 7 days in a row, “{X}” starts to become a routine. |
| 7–20 | After 21 days in a row, “{X}” starts to feel easier. |
| 21–65 | After 66 days in a row, “{X}” starts to feel automatic. |
| ≥ 66 | You passed 66 days in a row with “{X}”, the point where a habit feels automatic. |

- Seri yoksa: "Complete a habit to start your first streak."

### 9.6 Rhythm [D]
**En iyi zaman (golden hour):**
- Yalnızca kendi gününde tamamlanan ve saati bilinen tamamlamalar sayılır, kullanıcının saat dilimine göre: Morning 05–11, Afternoon 12–16, Evening 17–20, Night 21–04.
- En az **10** tamamlama birikene kadar değer "—" ve "{n} of 10 completions" gösterilir. Sonra en çok tamamlanan dilim ve "{%} of completions".

**En iyi ve en zayıf gün:**
- Haftanın her günü için, oluşturmadan bugüne: o gündeki tamamlanma / o günün planlı geçme sayısı.
- En iyi gün: en yüksek oran ("{%} done"). Tüm günler eşitse veya hiçbir şey yapılmadıysa yok.
- En zayıf gün yalnızca haftalık ortalamanın **en az 10 puan** altındaysa not olarak gösterilir: "{Gün} is your weakest day, {n} points below your average." Ortalama, günlerin planlı olma sıklığıyla ağırlıklı.
- Kartın boş metni: "Your rhythm appears after a few days of completed habits."

**Ritim detayı:** "Time of day" kartında dört dilimin dağılımı ve "Based on {n} completions on their own day." (yeterli veri yoksa toplama metni), "Active days" kartında günlerin oranları ve not ("No day stands out yet…" / "No day falls behind…" / en zayıf gün).

### 9.7 Time invested [D]
- Son 30 günde zamanlayıcıyla geçirilen toplam süre ("31 h 20 m"), önceki 30 güne göre yüzde değişim ("−6%", "vs previous 30 days"), "spent with the timer in the last 30 days".
- En çok süre ayrılan 3 alışkanlık ve süreleri (1 dakikanın altındakiler listelenmez).
- Süre yoksa: "Spend a minute or more with a habit’s timer to see where your time goes."

### 9.8 Haftalık rapor [D]
Hafta Pazartesi–Pazar. Bu hafta, bugüne kadar olan kısmıyla raporlanır.
- **Özet:** haftanın tamamlanma oranı, "{n} of {m} scheduled habits done", önceki haftaya göre puan değişimi ("vs previous week"), "Time" ve "XP earned".
- **Day by day:** her gün için oran.
- **Most consistent:** haftanın en iyileri; eşitlikte hepsi (en fazla 3).
- **Needs attention:** en iyilerden **daha kötü** yapılmış ve en az bir kez kaçırılmış alışkanlıklardan en zayıfı. Hepsi eşit yapıldıysa yok.
- Planlı gün yoksa: "No habits were scheduled this week." İlk tam haftadan önce: "Your first report is ready after your first full week."
- **This week's focus** (yalnızca bu hafta ve geçen hafta): Son 30 günde "Needs attention" listesinin ilk alışkanlığı için:
  - **Zayıf gün:** son 56 günde o gün en az 3 kez planlı olmuş ve alışkanlığın kendi ortalamasının **en az 20 puan** altında → "You miss it most on {Gün}s, so plan those days ahead."
  - **Deneme zamanı:** kullanıcının genel en iyi zamanı, bu alışkanlık zaten çoğunlukla o dilimde yapılmıyorsa → "{Dilim} is when you get the most done, so try it then."
  - İkisi de yoksa kart gösterilmez.
- **Keystone habit** (yalnızca bu hafta ve geçen hafta), son 56 gün (bugün hariç):
  - Her alışkanlık için, yapıldığı günlerde diğer alışkanlıkların tamamlanma oranı ile yapılmadığı günlerdeki oran karşılaştırılır. Bunun için alışkanlığın en az **5 gün yapılmış ve 5 gün kaçırılmış** olması gerekir.
  - Fark en az **15 puan** olan en yüksek farklı alışkanlık → kart: alışkanlık, "On days you do it" %, "On other days" %, "of other habits done", "+{n} pts" ve "On busy days, start with this one."
  - Durumlar:

| Durum | Ne zaman | Metin |
|---|---|---|
| Henüz erken | 2'den az alışkanlık, ya da karşılaştırmaya yetecek veri yok | "Keep two or more habits for a few weeks to see which one goes with your best days." |
| Neredeyse hiç kaçırmıyor | En az 2 alışkanlık en az 20 gün yapılmış ve hiçbiri 5 kez kaçırılmamış | "You rarely miss a habit, so none of them stands out from the others. Keep it up." |
| Öne çıkan yok | Karşılaştırma var ama hiçbir fark 15 puana ulaşmıyor | "None of your habits lifts the others clearly yet. Check back next week." |
| Bulundu | Yukarıdaki kart |

### 9.9 XP by category [D]
- Grow, Drop ve Task için XP payları halka grafikte, ortada toplam XP; "Growth", "Quitting", "Daily tasks" açıklamaları ve en büyük payın notu: "{%} of your XP comes from the “{kategori}” category."
- XP yoksa: "Complete a habit to see where your XP comes from."

### 9.10 Gerçek ve sabit veriler [D]
- Insights'taki tüm sayılar gerçek veriden hesaplanıyor.
- Sabit olanlar: eşikler (7 planlı gün, 10 tamamlama, 10/15/20 puan, 56/30 gün) ve not metinleri.
- Görünen bütün yüzdeler tam sayıya yuvarlanmış değerlerle karşılaştırılıyor; örneğin Keystone'da ekranda "+15 pts" görünen fark eşik sayılıyor.

### Belirsizlikler
- Insights'ın ücretli bölüm olması planlanıyor; hangi kartların ücretsiz kalacağı henüz kararlaştırılmadı (Bölüm 12).
- Tüm hesaplar `selectedDays`'e dayanıyor; INTERVAL veya `endDate` kullanılırsa bu kartlar bunları dikkate almayacak.

---

## 10. Ayarlar ve kişiselleştirme ✏️

| Ayar | Varsayılan | Seçenekler | Kayıt yeri | Etki [D] |
|---|---|---|---|---|
| Tema | Sistem | System default, Light, Dark | DataStore `theme_config` | Anında uygulanır; sistem çubukları ve sonraki splash da temaya uyar. |
| Dinamik renk | ✏️ **Kapalı** | Kullanıcı değiştiremez | — | Uygulama her cihazda aynı monokrom görünür; duvar kağıdı renkleri bilerek kullanılmaz. |
| Dil | Sistem dili | English, Türkçe, Norsk | ✏️ AppCompat (`autoStoreLocales`) | Üç dilde tam çeviri. |
| Sessiz saatler | Kapalı, 22:00–08:00 | Aç/kapa, saatler | Room `settings_table` | Hatırlatıcıları bastırır |
| Onboarding | Gösterilir | — | DataStore `is_first_run` | Bir kez gösterilir |

- Verileri sıfırlama veya hesap özelliği yok.
- ✏️ İlk rapordaki "API 26–32'de dil seçimi kaybolabilir" riski, `autoStoreLocales` servisiyle giderildi [Ç, emülatörde ayrıca denenmedi].

---

## 11. Yedekleme ve geri yükleme

### 11.1 Dışa aktarma [D]
- "Export data" → sistemin "Belge oluştur" ekranı, önerilen ad `pattern_backup_{epochMillis}.json`.
- Gson ile yazılıyor. JSON şeması ilk raporla aynı; günlük durumlara 🆕 `completedAtMs` alanı eklendi:
```json
{
  "habits": [{ "id": 1, "name": "...", "type": "BUILD", "durationInMinutes": 30,
               "selectedDays": [true,true,true,true,true,false,false], "iconCode": "📚",
               "createdAt": 1730000000000, "accentColorHex": "#A6BFE8", "reminderTime": "09:00",
               "startDate": "2026-12-01", "frequencyType": "WEEKLY", "frequencyInterval": 1,
               "daysOfWeekBitmask": 31, "isCompleted": false }],
  "daily_states": [{ "habitId": 1, "date": "2026-12-01", "accumulatedTimeMs": 1800000,
                     "isCompleted": true, "completedCount": 0, "completedAtMs": 1764600000000 }],
  "settings": { "id": 0, "quietHoursEnabled": false, "startTime": "22:00", "endTime": "08:00", "totalXP": 20 }
}
```
- Aktarılmayanlar: tema, onboarding durumu, dil. Şema veya uygulama sürümü yazılmıyor.

### 11.2 İçe aktarma [D]
- "Import data" → dosya seçimi → "Confirm import" / "This will PERMANENTLY REPLACE all current app data. Are you sure you want to continue?" → "Restore" / "Cancel".
- Tek transaction içinde tüm veri silinip yedektekiler yazılıyor; birleştirme yok, id'ler korunuyor.
- ✏️ Mesajlar çevrili: "Backup exported successfully", "The backup could not be exported", "Data restored successfully", "The backup could not be restored". "Uygulamayı yeniden başlatın" uyarısı kaldırıldı; ekranlar Room akışlarıyla kendiliğinden güncelleniyor.
- **Hatırlatıcılara hâlâ dokunulmuyor:** eski alarmlar kalır, yeniler kurulmaz.
- Doğrulama yok. [Ç] Eksik alanlar NOT NULL kolonlarda hataya yol açar, transaction geri alınır ve hata mesajı gösterilir.

---

## 12. Premium ve ürün yönü

### 12.1 Bugünkü durum [D]
- Premium ekranı: "Pattern Pro", "Master your discipline with total control."; üç plan: Lifetime **$99.99**, Annual **$29.99** ("$2.49 / month", "Best value", varsayılan), Monthly **$4.99**. Özellik tablosu: "Unlimited patterns", "AI pattern analysis", "Local-first backup", "Custom themes" — hepsi yalnızca Pro'da. Düğme "Unlock" / "Unlock everything forever", altında "Cancel anytime."
- Düğme yalnızca ekranı kapatıyor; **satın alma yok**, Billing bağımlılığı yok, Pro durumu hiçbir yerde tutulmuyor.
- Giriş: yalnızca üst bardaki "Pattern" yazısına dokunmak.
- Vaat ile gerçek çelişiyor: yedekleme herkese açık, alışkanlık sınırı yok, "AI pattern analysis" ve "Custom themes" yok.

### 12.2 Ürün yönü (geliştiricinin kararları, 2026-12-09/10)
- Insights uygulamanın **ücretli bölümü** olacak. Bugünkü sayfa yapısı onaylandı (Bölüm 9).
- Önerilen ama kararlaştırılmamış ayrım: ücretsiz = tamamlanma oranı, haftalık özet, en uzun seriler; ücretli = odak, keystone, ritim, detay sayfaları, ayrılan zaman. Kilitli kartların kullanıcının kendi verisiyle bulanık gösterilmesi önerildi.
- Açık öneriler: toparlanma hızı, en iyi zamana tek dokunuşla hatırlatıcı, alışkanlık başına içgörü.
- Uygulama **henüz yayında değil**.

### 12.3 Yarım veya kullanılmayan özellikler

| Özellik | Durum |
|---|---|
| Satın alma / Pro | Yalnızca arayüz |
| INTERVAL sıklığı, `endDate` | Yalnızca domain mantığı |
| Risk altında uyarısı | Hesaplanıyor, gösterilmiyor |
| Global seviye | Home ve Insights'ta hesaplanıyor, gösterilmiyor |
| Grow tamamlamasını geri alma | Kodda var, arayüzden erişilemiyor |
| `HabitDao.getTotalXP`, `DailyLogRepository.getTotalXPStream` | Kullanılmıyor |
| `LockedProWrapper`, `PatternProBanner`, `NavHost(isPro)` | Kullanılmıyor |

---

## 13. Veri modeli sözlüğü

**Veritabanı** ✏️: `habit_database`, Room **sürüm 1** (`AppDataBase.kt`). İlk yayına kadar sürüm 1'de kalacak; şema `app/schemas/.../1.json`.

### 13.1 `habits` [D]

| Kolon | Tip | Varsayılan | Anlam |
|---|---|---|---|
| `id` | INTEGER PK | — | Kimlik; bildirim ve alarm id'si |
| `name` | TEXT | — | En fazla 20 karakter |
| `type` | TEXT | — | `BUILD`, `QUIT`, `TASK` |
| `duration_in_minutes` | INTEGER? | — | Yalnızca Grow, en az 1 |
| `selected_days` | TEXT (JSON) | — | Seri, hatırlatıcı, Insights |
| `icon_code` | TEXT | — | Emoji veya `system:{ad}` |
| `is_completed` | INTEGER | false | Eski alan; hep false, okunmuyor |
| `created_at` | INTEGER (ms) | now | Seri ve Insights başlangıcı |
| `accent_color_hex` | TEXT | "#77DD77" | ✏️ Paletteki en yakın renk olarak gösteriliyor; formun varsayılanı `#A6BFE8` |
| `reminder_time` | TEXT? | null | "HH:mm" |
| `motivation` | TEXT? | null | Not |
| `task_count` | INTEGER? | null | Yalnızca Task (1–100) |
| `start_date` | TEXT | "2024-01-01" | Oluşturma günü; düzenlemede korunur |
| `end_date` | TEXT? | null | Yazan yok |
| `frequency_type` | TEXT | "DAILY" | ✏️ Oluşturma ve düzenleme yazar |
| `frequency_interval` | INTEGER | 1 | Yazan yok |
| `days_of_week_bitmask` | INTEGER | 127 | ✏️ Oluşturma ve düzenleme yazar |

### 13.2 `habit_daily_state` [D]
PK `(habit_id, date)`, FK CASCADE, index `habit_id`.

| Kolon | Tip | Anlam |
|---|---|---|
| `habit_id` | INTEGER | Alışkanlık |
| `date` | TEXT `yyyy-MM-dd` | Yerel tarih |
| `accumulated_time_ms` | INTEGER | Grow: kapanmış oturumlar |
| `active_session_start_ms` | INTEGER? | Grow: aktif oturum |
| `is_completed` | INTEGER | Tüm türler için tamamlanma |
| `completed_count` | INTEGER | Task sayacı; Drop 0/1 |
| `completed_at_ms` 🆕 | INTEGER? | Kendi gününde tamamlandıysa an; değilse null |

### 13.3 `settings_table` [D] (değişmedi)
Tek satır: `quiet_hours_enabled`, `start_time`, `end_time`, `total_xp`.

### 13.4 DataStore [D] ✏️

| Anahtar | Varsayılan | Kullanım |
|---|---|---|
| `is_first_run` | true | Onboarding |
| `theme_config` | FOLLOW_SYSTEM | Tema |

Dil artık DataStore'da değil, AppCompat tarafından saklanıyor.

---

## 14. Tasarım dili ve kullanıcı deneyimi ✏️

### 14.1 Renk, tipografi ve şekil [D]
- **Renk:** Monokrom. Açık temada `#F9F9F9` zemin üstünde `#1B1B1B` metin; ikincil metin `#474747`; koyu temada tersi (`P/ui/theme/Color.kt`). Renk yalnızca kullanıcının seçtiği pastel alışkanlık renklerinde, uygulamanın vurgu tonlarında (ilerleme ve tamamlanma) ve hata gibi birkaç anlamda kullanılıyor.
- **Seri rengi:** turuncu `#CA7D44` (koyu temada `#EDB886`).
- **Tipografi:** Uygulamaya gömülü **Manrope** değişken fontu (çevrimdışı ve ilk karede doğru). Eski Android sürümlerinde harf aralıklı metinlerde ligatür kapalı.
- **Metin dili:** başlıklar artık BÜYÜK HARF değil, cümle düzeninde.
- **Sayılar:** Insights'ta alışkanlık satırlarındaki sayılar isimden daha soluk griyle yazılıyor; zamanlayıcıda rakamlar sabit genişlikte.

### 14.2 Ortak bileşenler [D]
`CardGroup` / `CardGroupItem` (gruplu kart listesi), `PageTopBar`, `CardEmptyMessage`, `HabitInsightItem` (ikon + isim + değer satırı), `InsightLink` ("See details"), `InsightTrend` (yukarı/aşağı değişim), `ColumnChart`, `HabitProgressCard`, `PatternIcon`, saat seçici ve emoji diyaloğu. Home kartları: `BaseHabitCard`, `HabitRing`, `TaskRing`, `TimerRing`, `StreakBadge`, `CalendarDay`.

### 14.3 Animasyon ve geri bildirim [D]
- Haptik: gün pager'ı sayfa geçişi.
- Halkalar: yaylı ilerleme, basınca %88 küçülme, ✓ geçişi; tamamlanan kart soluklaşır.
- Tarih başlığında yumuşak geçiş (crossfade).
- Sayfa geçişleri: sekmeler kendi animasyonuyla, düzenleme formu alttan, diğer sayfalar ortak açılış/kapanış animasyonuyla.

### 14.4 Genel görsel tarz [Ç]
Sakin, minimal, monokrom; içerik kartlar ve gruplar hâlinde. Oyunlaştırma dili (seviyeler, "Level up", "Begin transformation", "Elite") sürüyor ama görsel olarak geri planda.

### 14.5 Tutarlılıklar ve farklılıklar [D]
- ✏️ Tüm ekranlar string kaynaklarını kullanıyor; sabit metin yalnızca kullanılmayan Pro bileşenlerinde ve Premium fiyatlarında kaldı.
- ✏️ Add ve Edit artık aynı ekran.
- Drop için iki ad ("Drop" / "Quit") sürüyor.

---

## 15. Kritik işlem akışları

### 15.1 Alışkanlık oluşturma ✏️
```
HabitFormScreen "Save" → HabitFormViewModel.save
 → kayıt sürüyorsa veya yükleniyorsa çık; geçersizse hata mesajı
 → CreateHabitUseCase(draft)
     → draft.toHabit(createdAt = now, startDate = today)   [selectedDays + bitmask + frequencyType]
     → HabitRepository.upsertHabit → yeni id
     → ReminderScheduler.schedule (saat yoksa cancel)
 → isFinished → form kapanır → Home (Room akışıyla yeni kart)
Hata: "Something went wrong. Please try again." · tekrar denenebilir
```

### 15.2 Alışkanlık düzenleme ✏️
```
HabitDetail ✎ → HabitFormScreen(habitId)
 → loadHabit (bulunamazsa form kapanır)
Save → UpdateHabitUseCase(habitId, draft)
 → withTransaction {
      mevcut alışkanlık yoksa çık
      draft.toHabit(createdAt, startDate, endDate korunur) → updateHabit
      tür değiştiyse: bugünkü satır sıfırlanır, tamamlanmışsa −eski XP
   }
 → ReminderScheduler.schedule
 → form kapanır
```

### 15.3 Task tamamlama ve geri alma
```
TaskRing (yalnızca bugün) → HabitTaskCard
 hedef > 1 ve tamamlanmamış: incrementTask → sayaç +1; hedefe ulaşınca is_completed, completed_at_ms, +15
 diğer: toggleTask(!checked) → is_completed, completed_count = hedef/0, completed_at_ms = now/null
        → addXP(+15 veya −0)
 → Room akışı → seri, takvim halkası, Insights yeniden hesaplanır
```

### 15.4 Drop işaretleme ve geri alma
```
TaskRing → HabitQuitCard → toggleTask → addXP(+20 veya −0)
```

### 15.5 Grow zamanlayıcısı
```
TimerRing (bugün, tamamlanmamış) → startTimer (active = now)
Kart her saniye ilerler (yalnızca ekrandayken)
Kalan 0 → finishTimer: accumulated += oturum, is_completed, completed_at_ms, +XP
```

### 15.6 Alışkanlık silme ✏️
```
HabitDetail 🗑 → DeleteHabitSheet → "Delete"
 → HabitDetailsViewModel.onDelete → viewModelScope: DeleteHabitUseCase
      → deleteHabit (CASCADE günlük durumlar) → ReminderScheduler.cancel
 → hemen onBack(); silinen alışkanlık kapanış sırasında görünmeye devam eder
Değişmeyen: total_xp, ekranda duran bildirim
```

### 15.7 Hatırlatıcının tetiklenmesi
```
AlarmManager → AlarmReceiver (action + HABIT_ID)
 → alışkanlık ve ayarlar okunur → sessiz değilse bildirim (uygulama dilinde)
 → ReminderScheduler.schedule (sonraki planlı gün)
Dokunma → MainActivity(HABIT_ID) → detay
```

### 15.8 Yedekten geri yükleme ✏️
```
Settings "Import data" → dosya → onay "Restore"
 → BackupViewModel → BackupRepository.importFrom (IO)
     → Gson.fromJson(BackupDto) → withTransaction { tümünü sil, yedeği yaz }
 → Result → "Data restored successfully" / "The backup could not be restored"
Yan etki yok: alarmlar değişmez, tema ve dil değişmez
```

### Belirsizlikler
- Silmede `onBack()` hemen çağrılıyor; işin `viewModelScope` iptalinden önce bittiği çalıştırılarak doğrulanmadı.

---

## 16. Kod incelemesiyle yanıtlanan açık konular

### 16.1 Veritabanı sürüm geçmişi ✏️
- İlk rapordaki v6/v7 migration ve `is_task_completed` soruları artık geçersiz: şema **sürüm 1'e sıfırlandı**, 2–7 şema dosyaları ve migration kodu silindi.
- Geliştiricinin teyidiyle uygulama **yayında değil**, bu yüzden sıfırlama kullanıcı verisini etkilemiyor. Yıkıcı migration ayarı (`fallbackToDestructiveMigration`) şimdilik bırakıldı, yayından önce kaldırılacak.

### 16.2 Yayınlanmış sürüm izi
Git etiketi yok, `applicationId` hâlâ `com.example.pattern`, `versionCode = 1`. Geliştirici yayınlanmış bir sürüm olmadığını doğruladı.

### 16.3 `Allota/` ✏️
Klasör artık yok.

### 16.4 `.artifacts/` [D]
Hâlâ repoda (16 dosya, yapay zekâ asistanı notları). Uygulama ve build kullanmıyor.

### 16.5 Branch'ler ✏️
`main`, `opt`, `detached` ve aktif `feature/production-hardening`. İlk rapordan sonra `opt` üzerinde ilerlenip bu branch açıldı: AppClock, JUnit 5, AGP 9.5.1 ve yeni tasarım commit'leri. Insights çalışmasının büyük kısmı henüz commit edilmedi. `main`'deki freemium altyapısı (Play Billing, 5 alışkanlık sınırı) bu branch'e taşınmadı.

---

## 17. Ürün sahibine sorulması gereken sorular

İlk rapordaki sorulardan yanıtlananlar çıkarıldı (dinamik renk kapatıldı, çeviriler tamamlandı, yayın durumu netleşti). Kalanlar:

1. **Haftalık plan için tek doğru kaynak hangisi olmalı (`selectedDays` mi, bitmask + `frequencyType` mi)?**
   - *Mevcut:* İkisi artık tutarlı yazılıyor ama iki ayrı alan olarak duruyor; Home biri, seri, hatırlatıcı ve Insights diğerini okuyor.
   - *Neden şimdi:* Şema sürüm 1'deyken alan kaldırmak migration gerektirmiyor.
2. **Kullanıcı geçmiş günleri işaretleyebilmeli mi? Evet ise kaç gün geriye kadar?**
   - *Mevcut:* Geçmiş günlerde halka devre dışı; unutulan gün seriyi bozuyor ve Insights'ta "Missed" sayılıyor. Geriye dönük tamamlanmanın saati bilinmediği için "en iyi zaman" hesabına girmeyecek (altyapı hazır).
3. **Drop türünde ✓ ne anlama gelmeli? Resmi adı "Drop" mu, "Quit" mi?**
4. **Grow tamamlaması geri alınabilmeli mi? Süre düzeltilebilmeli mi?**
5. **Grow hedefi dolduğunda uygulama kapalıysa bildirim ve otomatik tamamlama olmalı mı?**
6. **Kullanıcıya global bir seviye gösterilmeli mi? XP hangi kaynaktan gelmeli?** (A sayacı görünmüyor ve Task/Drop işaret kaldırmada düşmüyor.)
7. **Süre veya tür değişince geçmiş XP yeniden mi hesaplanmalı, korunmalı mı? Silinen alışkanlığın XP'si ve istatistikleri korunmalı mı?**
8. **"Risk altında" durumu gösterilmeli mi? Tamamlanmış alışkanlık için hatırlatıcı atlanmalı mı?**
9. **Premium:** Hangi Insights kartları ücretli olacak? Kilitli kartlar nasıl gösterilecek? `main`'deki Play Billing kodu taşınacak mı? Premium ekranındaki "AI pattern analysis" ve "Custom themes" vaatleri kalacak mı?
10. **Premium ekranına giriş noktası ne olmalı?** (Şu an yalnızca "Pattern" yazısı; ekranda geri düğmesi yok.)
11. **Günlük ipucu bildirimi kapatılabilmeli ve sessiz saatlere uymalı mı?**
12. **Takvimde günlere dokunarak tarih seçmek ve "bugüne dön" kısayolu isteniyor mu?**
13. **Yedek dosyası tema ve onboarding durumunu da içermeli mi? Geri yükleme hatırlatıcıları yeniden kurmalı mı?**
