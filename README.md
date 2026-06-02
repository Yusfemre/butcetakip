# Aile Bütçe ve Gider Takip Sistemi

Bu proje, bireysel bütçe yönetimini "Aile Bütçesi" senaryosu altında toplayan ve üniversite/akademi standartlarındaki **8 zorunlu kurala** uygun olarak sıfırdan geliştirilmiş bir Spring Boot uygulamasıdır. 

## Proje Hakkında (8 Zorunlu Kural Entegrasyonu)
Profesörün belirlediği kurallar projeye şu şekilde entegre edilmiştir:

1. **JPA Entity Sınıfları**: `User`, `ExpenseRecord` ve `IncomeRecord` entity'leri kullanıldı (İçlerinde hiçbir yorum satırı bulunmamaktadır).
2. **Repository Katmanı**: Veritabanı işlemleri için `UserRepository`, `ExpenseRecordRepository` ve `IncomeRecordRepository` interface'leri oluşturuldu. Spring Data JPA kullanıldı.
3. **Service Katmanı**: Uygulamanın iş mantığı (Örn: Sadece Admin'in kullanıcı ekleyebilmesi) `UserService`, `ExpenseService` ve `IncomeService` sınıflarına taşındı.
4. **RESTful Controller Katmanı**: Ön yüz (Frontend) ile haberleşmeyi sağlamak için `/api/admin`, `/api/expenses`, `/api/incomes` ve `/api/auth` endpoint'leri eklendi.
5. **DTO (Data Transfer Object) ve Validation**: Dışarıdan gelen istekleri karşılamak için Request/Response DTO'ları oluşturuldu ve `@NotBlank`, `@Positive` gibi doğrulama anotasyonları uygulandı.
6. **Global Exception Handler**: Hataları ortak bir JSON formatında yakalamak için `@RestControllerAdvice` kullanılarak `GlobalExceptionHandler` eklendi.
7. **Derived Query Methods**: Repository'lerde `findByUserId`, `findByUserIdAndCategory` gibi Spring Data metodları kullanıldı.
8. **Spring Security (RBAC)**: `ROLE_USER` ve `ROLE_ADMIN` tabanlı rol yönetimi yapılandırıldı. Admin sadece aile üyelerini ekleme ve herkesin özetini görme yetkisine sahipken, User sadece kendi harçlık/harcamalarını yönetebilir.

## Kullanılan Teknolojiler
- **Backend:** Java 17+, Spring Boot 3.x (Web, Data JPA, Security, Validation)
- **Veritabanı:** H2 In-Memory Database (Geliştirme amaçlı)
- **Frontend:** Vanilla HTML, CSS (Glassmorphism Tasarım) ve JavaScript (Fetch API - SPA Mimarisi)
- **Derleme Aracı:** Maven

## Nasıl Çalıştırılır?

1. Projeyi bilgisayarınıza indirin/klonlayın.
2. Terminali (veya Command Prompt/PowerShell) açıp proje ana dizinine gidin.
3. Uygulamayı ayağa kaldırmak için şu komutu çalıştırın:
   ```bash
   .\mvnw spring-boot:run
   ```
4. Tarayıcınızı açın ve **http://localhost:8080** adresine gidin.

## Kullanım Senaryosu
- Başlangıçta sistemde otomatik olarak bir yönetici hesabı bulunur.
  - **Kullanıcı Adı:** `admin`
  - **Şifre:** `admin123`
- Admin hesabıyla giriş yapıp sisteme yeni aile bireyleri (Çocuk/Eş vb.) ekleyin.
- Hesaptan çıkış yapıp, yeni eklediğiniz hesabın bilgileriyle giriş yapın. 
- Gelir (Harçlık/Maaş) ve Giderlerinizi (Fatura/Eğlence) sisteme girin.
- Son olarak tekrar `admin` hesabıyla giriş yaptığınızda, "Tüm Aile Bireylerinin İşlem Özeti" tablosunda evdeki herkesin harcamalarını ve gelirlerini tek bir noktadan detaylıca görebilirsiniz.

> Not: Uygulama H2 In-Memory DB kullandığı için her yeniden başlatıldığında veriler sıfırlanır. Kalıcı veritabanına geçmek isterseniz `application.properties` üzerinden PostgreSQL veya MySQL ayarlarını yapabilirsiniz.
