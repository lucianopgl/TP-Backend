# Configuración Simple de Keycloak para TPI Logística

$KEYCLOAK_URL = "http://localhost:8080"
$REALM_NAME = "logistica"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "   Configuración de Keycloak - TPI" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# 1. Obtener token de admin
Write-Host "[1/6] Obteniendo token de administrador..." -ForegroundColor Yellow
$tokenBody = "username=admin&password=admin&grant_type=password&client_id=admin-cli"
$tokenUrl = "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token"
$tokenResponse = Invoke-RestMethod -Uri $tokenUrl -Method Post -Body $tokenBody -ContentType "application/x-www-form-urlencoded"
$token = $tokenResponse.access_token
$headers = @{Authorization = "Bearer $token"}
Write-Host "✓ Token obtenido`n" -ForegroundColor Green

# 2. Crear realm
Write-Host "[2/6] Creando realm '$REALM_NAME'..." -ForegroundColor Yellow
$realmJson = '{"realm":"logistica","enabled":true,"displayName":"TPI Logística","accessTokenLifespan":3600}'
try {
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms" -Method Post -Body $realmJson -ContentType "application/json" -Headers $headers
    Write-Host "✓ Realm creado`n" -ForegroundColor Green
} catch {
    Write-Host "⚠ Realm ya existe`n" -ForegroundColor Yellow
}

# 3. Crear roles
Write-Host "[3/6] Creando roles..." -ForegroundColor Yellow
$roles = @("ADMIN", "OPERADOR", "CLIENTE")
foreach ($role in $roles) {
    $roleJson = "{`"name`":`"$role`",`"description`":`"Rol $role`"}"
    try {
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/roles" -Method Post -Body $roleJson -ContentType "application/json" -Headers $headers
        Write-Host "  ✓ Rol '$role' creado" -ForegroundColor Green
    } catch {
        Write-Host "  ⚠ Rol '$role' ya existe" -ForegroundColor Yellow
    }
}
Write-Host ""

# 4. Crear cliente
Write-Host "[4/6] Creando cliente 'tpi-microservices'..." -ForegroundColor Yellow
$clientJson = @"
{
  "clientId": "tpi-microservices",
  "name": "TPI Microservices",
  "enabled": true,
  "publicClient": false,
  "serviceAccountsEnabled": true,
  "directAccessGrantsEnabled": true,
  "standardFlowEnabled": true,
  "redirectUris": ["http://localhost:*/*"],
  "webOrigins": ["*"],
  "protocol": "openid-connect"
}
"@
try {
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients" -Method Post -Body $clientJson -ContentType "application/json" -Headers $headers
    Write-Host "✓ Cliente creado`n" -ForegroundColor Green
} catch {
    Write-Host "⚠ Cliente ya existe`n" -ForegroundColor Yellow
}

# 5. Obtener client secret
Write-Host "[5/6] Obteniendo client secret..." -ForegroundColor Yellow
$clients = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients?clientId=tpi-microservices" -Headers $headers
$clientUuid = $clients[0].id
$secret = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients/$clientUuid/client-secret" -Headers $headers
$clientSecret = $secret.value
Write-Host "✓ Client Secret: $clientSecret`n" -ForegroundColor Green

# 6. Crear usuarios
Write-Host "[6/6] Creando usuarios de prueba..." -ForegroundColor Yellow

$users = @(
    @{user="admin"; pass="admin123"; roles=@("ADMIN","OPERADOR"); first="Admin"; last="Sistema"},
    @{user="operador"; pass="operador123"; roles=@("OPERADOR"); first="Juan"; last="Pérez"},
    @{user="cliente"; pass="cliente123"; roles=@("CLIENTE"); first="María"; last="González"}
)

foreach ($u in $users) {
    $userJson = @"
{
  "username": "$($u.user)",
  "enabled": true,
  "emailVerified": true,
  "firstName": "$($u.first)",
  "lastName": "$($u.last)",
  "email": "$($u.user)@tpi-logistica.com",
  "credentials": [{"type":"password","value":"$($u.pass)","temporary":false}]
}
"@
    try {
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users" -Method Post -Body $userJson -ContentType "application/json" -Headers $headers
        
        # Obtener ID y asignar roles
        $userList = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users?username=$($u.user)" -Headers $headers
        $userId = $userList[0].id
        
        $rolesData = @()
        foreach ($roleName in $u.roles) {
            $role = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/roles/$roleName" -Headers $headers
            $rolesData += @{id=$role.id; name=$role.name}
        }
        
        $rolesJson = $rolesData | ConvertTo-Json -AsArray
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$userId/role-mappings/realm" -Method Post -Body $rolesJson -ContentType "application/json" -Headers $headers
        
        Write-Host "  ✓ Usuario '$($u.user)' creado con roles: $($u.roles -join ', ')" -ForegroundColor Green
    } catch {
        Write-Host "  ⚠ Usuario '$($u.user)' ya existe" -ForegroundColor Yellow
    }
}

# Guardar configuración
$config = @"

========================================
CONFIGURACIÓN DE KEYCLOAK COMPLETADA
========================================

URL Keycloak: $KEYCLOAK_URL
Realm: $REALM_NAME

CLIENT OAUTH2:
  Client ID: tpi-microservices
  Client Secret: $clientSecret

USUARIOS DE PRUEBA:
  admin/admin123 (roles: ADMIN, OPERADOR)
  operador/operador123 (roles: OPERADOR)
  cliente/cliente123 (roles: CLIENTE)

CONFIGURACIÓN PARA MICROSERVICIOS (application.properties):
  spring.security.oauth2.resourceserver.jwt.issuer-uri=$KEYCLOAK_URL/realms/$REALM_NAME
  spring.security.oauth2.client.registration.keycloak.client-id=tpi-microservices
  spring.security.oauth2.client.registration.keycloak.client-secret=$clientSecret

OBTENER TOKEN (PowerShell):
  `$body = "username=admin&password=admin123&grant_type=password&client_id=tpi-microservices&client_secret=$clientSecret"
  `$token = (Invoke-RestMethod -Uri '$KEYCLOAK_URL/realms/$REALM_NAME/protocol/openid-connect/token' -Method Post -Body `$body -ContentType 'application/x-www-form-urlencoded').access_token

OBTENER TOKEN (curl):
  curl -X POST '$KEYCLOAK_URL/realms/$REALM_NAME/protocol/openid-connect/token' -H 'Content-Type: application/x-www-form-urlencoded' -d 'username=admin&password=admin123&grant_type=password&client_id=tpi-microservices&client_secret=$clientSecret'

========================================
"@

$config | Out-File -FilePath "keycloak-config.txt" -Encoding UTF8
Write-Host $config -ForegroundColor Cyan

Write-Host "✓ Configuración guardada en: keycloak-config.txt" -ForegroundColor Green
Write-Host "`nAcceso a Keycloak Admin Console: $KEYCLOAK_URL (admin/admin)`n" -ForegroundColor Yellow
