# Disk Zamanlama Algoritmaları Simülatörü

UYB207 İşletim Sistemleri dersi final projesi.

Bu uygulama, işletim sisteminin bekleyen disk G/Ç isteklerini hangi sırayla karşılayacağını belirleyen **disk zamanlama algoritmalarını** görsel olarak simüle eder.

![Ekran görüntüsü](docs/ekran_goruntusu.png)

## Desteklenen algoritmalar

| Algoritma | Çalışma prensibi |
|-----------|------------------|
| **FCFS**   | İstekler geliş sırasıyla karşılanır. |
| **SSTF**   | Her adımda kafaya en yakın istek seçilir. |
| **SCAN**   | Kafa diskin ucuna kadar gider, sonra yön değiştirir (asansör algoritması). |
| **C-SCAN** | Kafa tek yönde hizmet verir; uca ulaşınca diğer uca atlar. |
| **LOOK**   | SCAN gibidir ama diskin ucuna değil, son isteğe kadar gider. |
| **C-LOOK** | C-SCAN gibidir ama uca gitmeden en uzaktaki isteğe atlar. |

## Özellikler

- İstek kuyruğu, kafa konumu, silindir sayısı ve yön seçimi
- Kafa hareketinin grafikle gösterimi (dairesel algoritmalardaki geri dönüşler kesikli çizgiyle gösterilir)
- Adım adım hizmet sırası tablosu
- "Adım adım oynat" ile animasyonlu simülasyon
- Tüm algoritmaların toplam kafa hareketinin çubuk grafikle karşılaştırılması
- Rastgele istek kuyruğu üretme

## Çalıştırma

Java 17 veya üzeri gerekir.

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out DiskSchedulerApp
```

## Örnek sonuçlar

Kuyruk: `98, 183, 37, 122, 14, 124, 65, 67`, kafa: `53`, silindir sayısı: `200`, yön: yukarı

| FCFS | SSTF | SCAN | C-SCAN | LOOK | C-LOOK |
|------|------|------|--------|------|--------|
| 640  | 236  | 331  | 382    | 299  | 322    |

> C-SCAN ve C-LOOK'ta toplam harekete başa dönüş (atlama) mesafesi de dahildir.

## Dosya yapısı

```
src/
├── DiskSchedulerApp.java          # Ana pencere ve kullanıcı arayüzü
├── DiskSchedulingAlgorithms.java  # Altı algoritmanın uygulaması
├── ScheduleResult.java            # Kafanın izlediği yol ve toplam hareket
├── HeadMovementPanel.java         # Kafa hareketi grafiği
└── ComparisonPanel.java           # Algoritma karşılaştırma grafiği
```
