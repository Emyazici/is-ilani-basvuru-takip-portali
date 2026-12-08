# İş İlanı ve Başvuru Takip Portalı

İşverenlerin ilan yayınladığı, adayların özgeçmiş oluşturup ilanlara başvurduğu ve başvuru durumunu takip ettiği bir kariyer portalı. İşverenler başvuruları değerlendirip aşamalarını günceller. Uzaktan çalışma ilanları Remotive API'sinden çekilerek portalda listelenir.

Web Tasarımı ve Programlama (BLM22441) dönem projesi, 2026-2027 Güz.

**Canlı uygulama:** https://emre-jobportal.duckdns.org

**GitHub:** https://github.com/Emyazici/is-ilani-basvuru-takip-portali

## Özellikler

| Rol | Yapabildikleri |
|---|---|
| Ziyaretçi | Açık ilanları arar ve filtreler, ilan detayını ve uzaktan ilanları görür, kayıt olur |
| Aday | Özgeçmiş, deneyim ve eğitim kayıtlarını yönetir; ilanlara başvurur; başvurularının aşamasını ve geçmişini takip eder |
| İşveren | Şirket profilini ve ilanlarını yönetir; başvuruları adayın özgeçmişiyle inceler, aşamasını günceller |
| Yönetici | İstatistikleri görür, kullanıcıları engeller, uygunsuz ilanları kapatır |

Başvuru aşamaları: Başvuruldu → İnceleniyor → Mülakat → Teklif, ya da son aşamaya gelmemiş her başvuru için Reddedildi. Aşamalar yalnız ileri gider, her değişiklik geçmiş olarak saklanır.

## Teknolojiler

- **Arka uç:** Java 21, Spring Boot 3.5 (Spring MVC, Spring Data JPA / Hibernate, Spring Security, Bean Validation), Maven
- **Ön uç:** Thymeleaf (sunucu tarafı sayfalar), React 19, React Router, Axios, Bootstrap 5, Vite
- **Veritabanı:** MySQL 8
- **Kimlik doğrulama:** JWT (erişim token'ı) + HttpOnly çerezde yenileme token'ı, BCrypt
- **Harici API:** [Remotive](https://remotive.com) uzaktan iş ilanları
- **Yayın:** AWS EC2 (Ubuntu), nginx, Let's Encrypt, systemd

## Mimari

Tek bir Spring Boot uygulaması (monolit). React derleme çıktısı paketleme sırasında JAR'ın içine kopyalanır; Thymeleaf sayfaları, React uygulaması ve REST API aynı adresten sunulur.

```mermaid
flowchart LR
    B["Tarayıcı<br/>React + Thymeleaf"] -->|HTTPS| N["nginx<br/>TLS, ters vekil"]
    subgraph EC2["AWS EC2"]
        N --> S
        subgraph S["Spring Boot (tek JAR)"]
            direction TB
            F["Security filtreleri<br/>JWT, roller"] --> C["Controller<br/>REST + Thymeleaf"]
            C --> SV["Service<br/>iş kuralları"]
            SV --> R["Repository<br/>Spring Data JPA"]
        end
        R --> DB[("MySQL 8")]
    end
    SV -->|"RestClient, 6 saat önbellek"| RM["Remotive API"]
```

- **Controller:** İsteği karşılar, `@Valid` ile doğrular. REST controller'lar JSON, sayfa controller'ları Thymeleaf şablonu döner.
- **Service:** İş kuralları, kayıt sahipliği kontrolü, `@Transactional` işlemler.
- **Repository:** Spring Data JPA arayüzleri.
- **DTO:** Entity'ler API'den dönülmez; istek/yanıtlar için `record` sınıfları.
- **Hata yönetimi:** `@RestControllerAdvice` tüm hataları ortak biçime çevirir: `{ success, message, data, errors, timestamp }`.

### Sayfalar

- **Thymeleaf** (girişsiz): ana sayfa `/`, ilan listesi `/jobs` (arama, çalışma tipi filtresi), ilan detayı `/jobs/{id}`, hata sayfaları
- **React:** giriş/kayıt, uzaktan ilanlar, aday paneli, işveren paneli, yönetici paneli, başvuru ekranları

### API

| Ön ek | Erişim | İçerik |
|---|---|---|
| `/api/auth` | herkes | kayıt, giriş, oturum yenileme, çıkış |
| `/api/public` | herkes | Remotive uzaktan ilanları |
| `/api/candidate` | aday | özgeçmiş, deneyim/eğitim, başvurular |
| `/api/employer` | işveren | şirket, ilanlar, başvuru değerlendirme |
| `/api/admin` | yönetici | istatistik, kullanıcılar, ilanlar |

Rol kontrolü URL bazında (`SecurityConfig`), kayıt sahipliği (ör. işveren yalnız kendi ilanı) servis katmanında yapılır. Yetkisiz istek 401, yetersiz yetki 403 döner.

## Veritabanı

8 tablo; Hibernate ile koddan oluşturulur (Code First).

```mermaid
erDiagram
    users ||--o| companies : "işveren"
    users ||--o| resumes : "aday"
    users ||--o| refresh_tokens : ""
    companies ||--o{ jobs : ""
    resumes ||--o{ resume_experiences : ""
    users ||--o{ applications : "başvurur"
    jobs ||--o{ applications : ""
    applications ||--o{ application_status_history : ""
    users ||--o{ application_status_history : "değiştiren"
```

| Tablo | Açıklama |
|---|---|
| `users` | Kullanıcılar; rol, BCrypt şifre özeti, engel durumu |
| `companies` | İşverenin şirket profili (kullanıcıyla 1-1) |
| `jobs` | İlanlar; çalışma tipi, açık/kapalı durumu |
| `resumes` | Adayın özgeçmişi (kullanıcıyla 1-1) |
| `resume_experiences` | Deneyim ve eğitim kayıtları |
| `applications` | Başvurular; aday ↔ ilan çoka-çok, `(user_id, job_id)` tekil |
| `application_status_history` | Aşama değişikliklerinin geçmişi |
| `refresh_tokens` | Oturum yenileme token'larının SHA-256 özeti |

## Klasör yapısı

```
backend/                 Spring Boot
  src/main/java/com/emyazici/jobportal/
    config/              güvenlik, JWT, ilk yönetici ve demo verisi
    controller/          REST ve Thymeleaf controller'ları
    service/             iş kuralları
    repository/          Spring Data JPA
    entity/              JPA entity'leri ve enum'lar
    dto/                 istek ve yanıt sınıfları
    security/            JWT servisi, giriş deneme sınırı
    exception/           özel hatalar, global hata yöneticisi
    client/              Remotive istemcisi
  src/main/resources/
    templates/           Thymeleaf şablonları
    application.properties
frontend/                React (Vite)
  src/
    api/                 Axios istemcisi ve API çağrıları
    context/             oturum yönetimi (AuthContext)
    components/          ortak bileşenler
    pages/               sayfalar
```

## Kurulum

### Gereksinimler

- Java 21 (JDK 19+)
- Node.js 20+ ve npm
- MySQL 8 (localhost:3306)

### Ayarlar

Gizli bilgiler depoda yoktur. `backend/application-local.properties` dosyası oluşturun:

```properties
spring.datasource.username=root
spring.datasource.password=<MySQL şifresi>
app.jwt.secret=<en az 32 karakterlik rastgele metin>
# yerelde HTTP kullanıldığı için
app.cookie.secure=false
# ilk yönetici (admin@jobportal.local), en az 8 karakter
app.admin.password=<yönetici şifresi>
# isteğe bağlı örnek veri: 2 işveren, 6 ilan, 3 aday, başvurular
app.demo.enabled=true
app.demo.password=<demo hesapların ortak şifresi>
```

`job_portal` veritabanı ve tablolar ilk çalıştırmada otomatik oluşturulur.

### Geliştirme modunda çalıştırma

```bash
cd backend
./mvnw spring-boot:run
```

```bash
cd frontend
npm install
npm run dev
```

Thymeleaf sayfaları http://localhost:8080, React uygulaması http://localhost:5173 adresinde açılır.

### Tek JAR olarak derleme

```bash
cd frontend && npm run build
cd ../backend && ./mvnw clean package
java -jar target/job-portal-0.0.1-SNAPSHOT.jar
```

React derlemesi (`frontend/dist`) JAR'ın içine kopyalanır; uygulamanın tamamı http://localhost:8080 adresinden sunulur.

### Testler

```bash
cd backend && ./mvnw test
```

## Canlı ortam (AWS)

- AWS EC2 (Ubuntu 24.04) üzerinde tek JAR, systemd servisi olarak çalışır; çökerse ve sunucu yeniden başlarsa otomatik açılır.
- nginx HTTPS'i karşılar (Let's Encrypt sertifikası) ve istekleri yalnız sunucu içinden erişilebilen uygulamaya iletir.
- MySQL aynı sunucuda; uygulama ve veritabanı portları dışarıya kapalıdır.
- Ayarlar ortam değişkenleriyle verilir: `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `SERVER_ADDRESS=127.0.0.1`, `FRONTEND_URL=` (boş), `CORS_ALLOWED_ORIGIN`, isteğe bağlı `DEMO_DATA`, `DEMO_PASSWORD`.
