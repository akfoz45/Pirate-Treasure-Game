# 🏴‍☠️ Korsan Hazinesi Oyunu

**İzmir Kâtip Çelebi Üniversitesi — Algoritma Analizi ve Tasarımı (2026) | Üçüncü Ödev**

Bilgisayara karşı oynanan **200 bölümlük** Android (Kotlin + Jetpack Compose) mobil strateji oyunu. Projenin temel amacı, aynı oyun konumunda **Rastgele**, **Açgözlü (Greedy)** ve **Dinamik Programlama (DP)** yaklaşımlarının nasıl karar verdiğini etkileşimli ve görünür biçimde göstermektir.

---

## Oyun Nasıl Oynanır?

- İçlerindeki altın miktarları açıkça görünen hazine sandıkları tek sıra hâlinde dizilir.
- Oyuncu ve bilgisayar sırayla hamle yapar.
- Sırası gelen taraf yalnızca **en soldaki** veya **en sağdaki** sandığı alabilir.
- Alınan sandık sıradan çıkar ve içindeki altın o tarafın puanına eklenir.
- Son sandık alındığında puanı yüksek olan kazanır; puanlar eşitse oyun berabere biter.

---

## Bölümler ve Sandık Değerleri

İlk iki bölümde 4 sandık bulunur. Her iki bölümden sonra sandık sayısı 2 artar; 97. bölümden 200. bölüme kadar 100 sandıkta sabit kalır:

| Bölüm | Sandık Sayısı ($n$) | Altın Değeri Aralığı ($1..2n$) |
| :---: | :---: | :---: |
| 1–2 | 4 | 1–8 |
| 3–4 | 6 | 1–12 |
| 5–6 | 8 | 1–16 |
| 7–8 | 10 | 1–20 |
| ... | ... | ... |
| 95–96 | 98 | 1–196 |
| 97–200 | 100 | 1–200 |

- Her bölümde $[1, 2n]$ aralığından **$n$ farklı tam sayı** seçilip rastgele sırada yerleştirilir.
- Bölüm üretimi deterministik bir tohum (`seed = level * 1009 + 7`) kullanır; böylece aynı bölüm başka bir rakip modunda oynandığında **hem sandık dizilimi hem de ilk hamleyi yapan taraf korunur**.

---

## Rakip Modları ve Algoritmik Analiz

| Mod | Yöntem | Hamle Karmaşıklığı | Açıklama |
| --- | --- | --- | --- |
| **Kolay** | Rastgele (`RandomOpponent`) | $O(1)$ | Sol veya sağ ucu eşit olasılıkla seçer. |
| **Orta** | Açgözlü (`GreedyOpponent`) | $O(1)$ | İki uçtaki sandıkları karşılaştırır ve daha büyük olanı alır. |
| **Zor** | Dinamik Programlama (`DynamicProgrammingOpponent`) | Hazırlık: $O(n^2)$ / Hamle: $O(1)$ | İki tarafın da en iyi hamleyi oynayacağını varsayarak her bitişik $[l, r]$ aralığı için en iyi puan farkını bottom-up tablo ile hesaplar. |

### Dinamik Programlama Bağıntısı

Her bitişik $[l, r]$ aralığı için sırası gelen tarafın elde edebileceği en iyi puan farkı `dp[l][r]` olarak saklanır:

- **Taban durum ($l = r$):** `dp[l][l] = chests[l]`
- **Geçiş ($l < r$):** `dp[l][r] = max(chests[l] - dp[l + 1][r], chests[r] - dp[l][r - 1])`

DP tablosu bölüm başına bir kez arka plan thread'inde (`Dispatchers.Default`) hesaplanıp önbelleğe alınır; böylece 100 sandıklı bölümlerde dahi hamleler anlık olarak karar verir.

### Kontrol Örneği: `[4, 8, 1, 3]`

Bilgisayar ilk oynayan taraf olduğunda:
- **Orta (Açgözlü)** soldaki `4`'ü alır ve `8`'i oyuncuya açar.
- **Zor (DP)** sol seçimin beklenen farkını `4 - dp[1][3] = 4 - 6 = -2`, sağ seçimin beklenen farkını `3 - dp[0][2] = 3 - (-3) = +6` olarak hesaplar ve sağdaki `3`'ü seçerek oyunu **11–5** kazanır.

---

## Öne Çıkan Özellikler

- **Neden Bu Sandık? (DP Açıklama Ekranı):** Zor modda bilgisayar hamlesinden sonra karar anındaki diziyi, sol/sağ beklenen puan farklarını, seçilen ucu ve alternatif hamle ipucunu gösterir.
- **Etkileşimli DP Tablosu (`dp[l][r]`):** 12 ve daha az sandık kalan durumlarda açılır/kapanır DP matrisini (`dp[0][n-1]` ve iki alt problem vurgusuyla) görüntüler.
- **100 Sandığa Uygun Mobil Arayüz:** Yatay kaydırılabilir sandık şeridi, sabit **Solu al / Sağı al** butonları ve akıcı **← Sol uca git / Sağ uca git →** kısayolları.
- **Geri Al (Undo) & Hamle Geçmişi:** Her oyuncu hamlesi öncesinde durum anlık görüntüsü saklanır; yanlış dokunuşlar geri alınabilir ve tüm tur geçmişi incelenebilir.
- **Kalıcı İlerleme:** Jetpack DataStore ile her mod için kazanılan bölümler cihazda saklanır ve 200 bölümlük seçicide işaretlenir.
- **Özel Korsan Hazinesi Teması & Adaptive App Icon:** Parşömen/deniz laciverti/antik altın renk paleti (açık & koyu mod) ve vektörel hazine sandığı uygulama ikonu.

---

## Proje Yapısı

```text
app/src/main/java/com/korsanhazinesi/
├── MainActivity.kt                  # Uygulama giriş noktası
├── data/
│   └── ProgressRepository.kt        # DataStore ile bölüm/mod ilerleme kaydı
├── domain/
│   ├── LevelGenerator.kt            # 200 bölüm için deterministik sandık üretimi
│   ├── OpponentStrategy.kt          # Random, Greedy ve DynamicProgramming stratejileri
│   └── model/
│       └── GameModels.kt            # Player, Side, OpponentMode, MoveDecision, LevelConfig
└── ui/
    ├── GameScreen.kt                # Ana oyun ekranı, skor kartları, bölüm/mod seçiciler
    ├── GameViewModel.kt             # Oyun akışı, Undo yığını ve arka plan DP yönetimi
    ├── GameUiState.kt               # Değişmez (immutable) UI durumu
    ├── ExplanationSheet.kt          # "Neden bu sandık?" ve DP tablosu alt sayfası
    ├── MoveHistorySheet.kt          # Tur bazlı hamle geçmişi alt sayfası
    ├── components/
    │   └── TreasureChestIcon.kt     # Canvas tabanlı özel sandık ikonu
    └── theme/
        ├── Color.kt                 # Korsan Hazinesi açık/koyu renk paleti
        ├── Theme.kt                 # Material 3 tema yapılandırması
        └── Type.kt                  # Tipografi tanımları

app/src/test/java/com/korsanhazinesi/
└── CoreAlgorithmsTest.kt            # DP kontrol örneği, 200 bölüm ve performans testleri
```

---

## Kullanılan Teknolojiler

- **Dil:** Kotlin `2.2.10`
- **UI:** Jetpack Compose (BOM `2026.02.01`) & Material 3
- **Mimari:** MVVM (`ViewModel` + `StateFlow`)
- **Asenkron İşlemler:** Kotlin Coroutines (`Dispatchers.Default`)
- **Yerel Depolama:** Jetpack DataStore (`datastore-preferences 1.1.1`)
- **Minimum / Hedef SDK:** `minSdk = 26` / `targetSdk = 36`
- **Test:** JUnit 4

---

## Kurulum ve Çalıştırma

### Android Studio ile
1. Projeyi Android Studio'da açın.
2. Gradle senkronizasyonunun tamamlanmasını bekleyin.
3. Bir emülatör veya fiziksel Android cihaz (API 26+) seçip **Run** butonuna basın.

### Komut Satırı ile

```bash
# Birim testlerini çalıştır (DP kontrol örneği, 200 bölüm doğrulaması, 100 sandık hız testi)
./gradlew testDebugUnitTest

# Debug APK oluştur
./gradlew assembleDebug
```

Windows PowerShell'de `./gradlew` yerine `.\gradlew.bat` kullanabilirsiniz.
