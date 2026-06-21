# PostAnalyzer — Meta Graph API Post Performans Analizi

Bu layihə Meta Graph API vasitəsilə bir Facebook test səhifəsinin son 20 postunun
məlumatlarını (mətn, paylaşım tarixi, like sayı, şərh sayı) çəkir, engagement üzrə
analiz aparır və nəticəni terminalda hesabat şəklində göstərir.

## Texnologiyalar

- **Java 17** (sadə, dependency-i minimal saxlamaq üçün)
- **Maven** — build və dependency idarəetməsi
- **Gson** — JSON parse etmək üçün
- **dotenv-java** — `.env` faylından token oxumaq üçün (token heç vaxt kod daxilində deyil)

## Layihə strukturu

```
PostAnalyzer/
├── src/main/java/org/example/Main.java   # əsas məntiq
├── pom.xml                                # Maven konfiqurasiyası
├── .env.example                           # .env nümunəsi (real token yoxdur)
├── .gitignore
├── nixpacks.toml                          # Railway build konfiqurasiyası
├── Procfile                               # Railway start komandası
└── README.md
```

---

## 1. Meta Access Token necə alınır?

### Addım 1 — Meta for Developers-də tətbiq yaradın
1. https://developers.facebook.com ünvanına daxil olun və Facebook hesabınızla giriş edin.
2. **My Apps → Create App** düyməsini basın.
3. App tipi olaraq **"Other"** seçin, sonra use case kimi **"Business"** seçin.
4. Tətbiqə ad verin (məsələn `PostAnalyzer`) və yaradın.

### Addım 2 — Test üçün Facebook Page hazırlayın
- Əgər artıq idarə etdiyiniz bir Facebook Page varsa, onu istifadə edə bilərsiniz.
- Yoxdursa, Facebook-da pulsuz yeni bir Page yaradın (Meta Business Suite və ya
  facebook.com/pages/create üzərindən) və test üçün bir neçə post paylaşın
  (analiz mənalı olsun deyə fərqli günlərdə paylaşmaq tövsiyə olunur).

### Addım 3 — Graph API Explorer ilə token alın
1. https://developers.facebook.com/tools/explorer ünvanına gedin.
2. Yuxarıda **"Meta App"** olaraq yaratdığınız app-ı seçin.
3. **"User or Page"** dropdown-undan idarə etdiyiniz Page-i seçin.
4. **Permissions** bölməsində bu icazələri əlavə edin:
   - `pages_read_engagement`
   - `pages_show_list`
   - `pages_manage_posts` (yalnız öz testiniz üçün post paylaşmaq istəsəniz)
5. **Generate Access Token** düyməsini basın və Facebook icazə pəncərəsində təsdiqləyin.
6. Yaranan tokeni kopyalayın — bu sizin `META_ACCESS_TOKEN` dəyəriniz olacaq.

> **Qeyd:** Explorer-dan alınan token qısa müddətli olur (adətən 1 saat).
> Test üçün kifayətdir. Daha uzunmüddətli token istəsəniz, "Access Token Debugger"
> alətində (developers.facebook.com/tools/debug/accesstoken) tokeninizi
> **"Extend Access Token"** ilə uzun müddətli (60 günlük) tokenə çevirə bilərsiniz.

### Addım 4 — Page ID-ni tapın
- Page-inizin Facebook ünvanına daxil olun → **About** bölməsində "Page ID" göstərilir,
- və ya Graph API Explorer-da `me?fields=id,name` sorğusu ilə də əldə edə bilərsiniz.

---

## 2. Lokal quraşdırma

### Tələblər
- Java 17+
- Maven 3.8+

### Addımlar

```bash
# 1. Repository-ni klonlayın
git clone https://github.com/<your-username>/PostAnalyzer.git
cd PostAnalyzer

# 2. .env faylını yaradın
cp .env.example .env
```

`.env` faylını açıb öz dəyərlərinizi yazın:

```
META_ACCESS_TOKEN=EAAxxxxxxxxxxxxxxxxxxxxxxxx
META_PAGE_ID=1234567890123456
```

```bash
# 3. Build edin
mvn clean package

# 4. İşə salın
java -jar target/PostAnalyzer.jar
```

---

## 3. Nümunə çıxış (terminal)

```
Meta Graph API-dan postlar cekilir...

Cemi 20 post tapildi.

==================================================
           POST PERFORMANS ANALIZI HESABATI
==================================================

--- Butun postlar ---

[2026-06-01T10:15:00+0000] "Yeni mehsulumuzu teqdim edirik!" | Like: 142 | Serh: 18 | Engagement: 160
[2026-06-03T14:30:00+0000] "Bu hefte endirimler basladi" | Like: 87 | Serh: 9 | Engagement: 96
...

--- Top 3: En yuksek engagement-li postlar ---

1. [2026-06-01T10:15:00+0000] "Yeni mehsulumuzu teqdim edirik!" | Like: 142 | Serh: 18 | Engagement: 160
2. [2026-06-10T09:00:00+0000] "Musteri rey kampaniyasi" | Like: 120 | Serh: 25 | Engagement: 145
3. [2026-06-03T14:30:00+0000] "Bu hefte endirimler basladi" | Like: 87 | Serh: 9 | Engagement: 96

--- Gunler uzre like statistikasi ---

Cersenbe axsami | post sayi: 3   | cemi like: 210   | orta like: 70.0
Cume            | post sayi: 4   | cemi like: 340   | orta like: 85.0
...

--- Qisa netice ---

- Analiz edilen post sayi: 20
- Postlarin orta like sayi: 64.3
- Postlarin orta serh sayi: 7.1
- En yuksek orta like toplayan gun: Cume (orta 85.0 like)
- En yuksek engagement-li tek post: "Yeni mehsulumuzu teqdim edirik!" (142 like, 18 serh)

==================================================
```

---

## 4. Analizin qısa izahı

Proqram aşağıdakı məntiqlə işləyir:

1. **Məlumat çəkmə** — `/{page-id}/posts` endpoint-inə tək sorğu göndərilir,
   `fields` parametrində `likes.summary(true)` və `comments.summary(true)` istifadə
   olunaraq hər post üçün like/şərh sayı eyni sorğuda alınır (əlavə N sorğuya ehtiyac yoxdur).
2. **Engagement hesablanması** — hər post üçün `engagement = likes + comments` düsturu istifadə olunur.
3. **Top 3 post** — postlar engagement-ə görə azalan sırada düzülür, ilk 3-ü göstərilir.
4. **Gün üzrə analiz** — hər postun `created_time` sahəsindən həftənin günü çıxarılır,
   gün üzrə cəmi və orta like hesablanır, ən yüksək orta like toplayan gün müəyyən edilir.
5. **Qısa nəticə** — ümumi orta like/şərh, ən yaxşı gün və ən yüksək engagement-li tək post
   bir abzasda yekunlaşdırılır.

---

## 5. Railway-ə Deploy

Layihə `nixpacks.toml` və `Procfile` ilə Railway-ə uyğunlaşdırılıb.

1. Railway-də **New Project → Deploy from GitHub repo** seçin və bu repo-nu bağlayın.
2. **Variables** bölməsində aşağıdakıları əlavə edin:
   - `META_ACCESS_TOKEN`
   - `META_PAGE_ID`
3. Railway avtomatik olaraq `mvn clean package` ilə build edib
   `java -jar target/PostAnalyzer.jar` ilə işə salacaq.
4. Nəticələri görmək üçün Railway dashboard-da **Deployments → View Logs** bölməsinə baxın
   (bu konsol tətbiqi olduğu üçün çıxış HTTP səhifəsi deyil, log-larda görünür).

> **Qeyd:** Bu proqram tək dəfə işləyib nəticəni çap edən bir konsol tətbiqidir (server deyil).
> Railway-də "Worker" tipli servis kimi run olunması kifayətdir; daimi HTTP portu açmır.

---

## 6. Texniki qeydlər

- Access token kod daxilində **heç vaxt** hardcode edilməyib — yalnız `.env` (lokal)
  və ya Railway **Environment Variables** (deploy) üzərindən oxunur.
- `.env` faylı `.gitignore`-da olduğu üçün GitHub-a yüklənmir.
- Şəbəkə/icazə xətaları (məsələn, etibarsız token) Graph API-nin qaytardığı
  `error.message` mətni ilə birbaşa terminalda göstərilir.
