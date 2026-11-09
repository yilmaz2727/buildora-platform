# Buildora Backend

## Yerel çalıştırma

Aynı PowerShell oturumunda PostgreSQL parolasını ve JWT imzalama anahtarını tanımla. Gizli değerleri dosyaya veya loglara yazma:

~~~powershell
$env:DB_PASSWORD = "postgres-parolan"
$jwtBytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($jwtBytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
~~~

Uygulamayı backend klasöründe başlat:

~~~powershell
$env:MAVEN_USER_HOME = (Join-Path (Get-Location) ".m2-local")
.\mvnw.cmd spring-boot:run
~~~

JWT süresi varsayılan olarak 900 saniyedir (15 dakika). JWT_SECRET en az 32 karakter olmalıdır.

## API örnekleri

### Kayıt

~~~http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "name": "Ada Lovelace",
  "email": "ada@example.com",
  "password": "password123"
}
~~~

Başarılı yanıt: 201 Created. Yanıtta parola veya passwordHash bulunmaz.

### Giriş

~~~http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "ada@example.com",
  "password": "password123"
}
~~~

Yanıttaki accessToken değerini sonraki istekte kullan:

~~~http
GET http://localhost:8080/api/users/me
Authorization: Bearer <accessToken>
~~~

### Sağlık kontrolü

~~~http
GET http://localhost:8080/api/health
~~~

## Testler

H2 tabanlı auth testleri test profiliyle çalışır ve Flyway migration’ını uygular:

~~~powershell
$env:MAVEN_USER_HOME = (Join-Path (Get-Location) ".m2-local")
.\mvnw.cmd "-Dtest=BackendApplicationTests,AuthControllerTests" test
~~~

Gerçek PostgreSQL bağlantı testi normal profili kullanır:

~~~powershell
.\mvnw.cmd "-Dtest=DatabaseConnectivityTests" test
~~~

Bu test için DB_PASSWORD aynı PowerShell oturumunda tanımlı olmalıdır.
