# Запускає .NET Auth Service (ASP.NET Identity + JWT) для демо застосунку.
# База — SQL Server LocalDB (без Docker). Сервіс слухає http://localhost:5080.
# Логін для демо: admin / Admin12345

$ErrorActionPreference = "Stop"

$dll = "D:\study\CarpathiansApp\CarpathiansApp\Services\Auth\Carpathians.Auth.Api\bin\Debug\net8.0\Carpathians.Auth.Api.dll"

& "C:\Program Files\Microsoft SQL Server\150\Tools\Binn\SqlLocalDB.exe" start MSSQLLocalDB | Out-Null

$env:DOTNET_ROLL_FORWARD = "LatestMajor"
$env:ASPNETCORE_ENVIRONMENT = "Development"
$env:ASPNETCORE_URLS = "http://localhost:5080"
$env:ConnectionStrings__IdentityDb = "Server=(localdb)\MSSQLLocalDB;Database=CarpathiansIdentityDb;Trusted_Connection=True;TrustServerCertificate=True;MultipleActiveResultSets=true"
$env:Jwt__SecretKey = "carpathians-dev-local-jwt-secret-key-please-change-0123456789abc"
$env:Auth__Admin__Password = "Admin12345"

Write-Host "Auth Service -> http://localhost:5080  (admin / Admin12345)" -ForegroundColor Green
dotnet $dll
