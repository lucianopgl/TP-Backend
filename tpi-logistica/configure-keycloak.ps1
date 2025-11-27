# Script para configurar Keycloak automáticamente

$KEYCLOAK_URL = "http://localhost:8080"
$ADMIN_USER = "admin"
$ADMIN_PASS = "admin"
$REALM_NAME = "logistica"

$ErrorActionPreference = "Stop"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Configuración de Keycloak - TPI" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# Función para obtener token de admin
function Get-AdminToken {
    Write-Host "`n[1/7] Obteniendo token de administrador..." -ForegroundColor Yellow
    
    $body = @{
        username = $ADMIN_USER
        password = $ADMIN_PASS
        grant_type = "password"
        client_id = "admin-cli"
    }
    
    $response = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
        -Method Post -Body $body -ContentType "application/x-www-form-urlencoded"
    
    Write-Host "✓ Token obtenido" -ForegroundColor Green
    return $response.access_token
}

# Función para crear realm
function Create-Realm {
    param($token)
    
    Write-Host "`n[2/7] Creando realm '$REALM_NAME'..." -ForegroundColor Yellow
    
    $realmConfig = @{
        realm = $REALM_NAME
        enabled = $true
        displayName = "TPI Logística"
        registrationAllowed = $false
        loginWithEmailAllowed = $true
        duplicateEmailsAllowed = $false
        resetPasswordAllowed = $true
        editUsernameAllowed = $false
        accessTokenLifespan = 3600
    } | ConvertTo-Json
    
    try {
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms" `
            -Method Post -Body $realmConfig -ContentType "application/json" `
            -Headers @{Authorization = "Bearer $token"}
        Write-Host "✓ Realm '$REALM_NAME' creado" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 409) {
            Write-Host "⚠ Realm '$REALM_NAME' ya existe" -ForegroundColor Yellow
        } else {
            throw
        }
    }
}

# Función para crear roles
function Create-Roles {
    param($token)
    
    Write-Host "`n[3/7] Creando roles..." -ForegroundColor Yellow
    
    $roles = @("ADMIN", "OPERADOR", "CLIENTE")
    
    foreach ($role in $roles) {
        $roleConfig = @{
            name = $role
            description = "Rol $role del sistema"
        } | ConvertTo-Json
        
        try {
            Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/roles" `
                -Method Post -Body $roleConfig -ContentType "application/json" `
                -Headers @{Authorization = "Bearer $token"}
            Write-Host "  ✓ Rol '$role' creado" -ForegroundColor Green
        } catch {
            if ($_.Exception.Response.StatusCode -eq 409) {
                Write-Host "  ⚠ Rol '$role' ya existe" -ForegroundColor Yellow
            } else {
                throw
            }
        }
    }
}

# Función para crear cliente OAuth2
function Create-Client {
    param($token)
    
    Write-Host "`n[4/7] Creando cliente 'tpi-microservices'..." -ForegroundColor Yellow
    
    $clientConfig = @{
        clientId = "tpi-microservices"
        name = "TPI Microservices Client"
        enabled = $true
        publicClient = $false
        serviceAccountsEnabled = $true
        directAccessGrantsEnabled = $true
        standardFlowEnabled = $true
        implicitFlowEnabled = $false
        redirectUris = @("http://localhost:*/*")
        webOrigins = @("*")
        protocol = "openid-connect"
        attributes = @{
            "access.token.lifespan" = "3600"
        }
    } | ConvertTo-Json -Depth 10
    
    try {
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients" `
            -Method Post -Body $clientConfig -ContentType "application/json" `
            -Headers @{Authorization = "Bearer $token"}
        Write-Host "✓ Cliente 'tpi-microservices' creado" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 409) {
            Write-Host "⚠ Cliente 'tpi-microservices' ya existe" -ForegroundColor Yellow
        } else {
            throw
        }
    }
}

# Función para obtener ID del cliente
function Get-ClientId {
    param($token)
    
    $clients = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients?clientId=tpi-microservices" `
        -Headers @{Authorization = "Bearer $token"}
    
    return $clients[0].id
}

# Función para obtener secret del cliente
function Get-ClientSecret {
    param($token, $clientUuid)
    
    Write-Host "`n[5/7] Obteniendo client secret..." -ForegroundColor Yellow
    
    $secret = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients/$clientUuid/client-secret" `
        -Headers @{Authorization = "Bearer $token"}
    
    Write-Host "✓ Client Secret: $($secret.value)" -ForegroundColor Green
    Write-Host "  (Guarda este valor para configurar los microservicios)" -ForegroundColor Cyan
    
    return $secret.value
}

# Función para crear usuarios de prueba
function Create-TestUsers {
    param($token)
    
    Write-Host "`n[6/7] Creando usuarios de prueba..." -ForegroundColor Yellow
    
    $users = @(
        @{username="admin"; password="admin123"; roles=@("ADMIN", "OPERADOR"); firstName="Admin"; lastName="Sistema"},
        @{username="operador"; password="operador123"; roles=@("OPERADOR"); firstName="Juan"; lastName="Pérez"},
        @{username="cliente"; password="cliente123"; roles=@("CLIENTE"); firstName="María"; lastName="González"}
    )
    
    foreach ($user in $users) {
        $userConfig = @{
            username = $user.username
            enabled = $true
            emailVerified = $true
            firstName = $user.firstName
            lastName = $user.lastName
            email = "$($user.username)@tpi-logistica.com"
            credentials = @(
                @{
                    type = "password"
                    value = $user.password
                    temporary = $false
                }
            )
        } | ConvertTo-Json -Depth 10
        
        try {
            $response = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users" `
                -Method Post -Body $userConfig -ContentType "application/json" `
                -Headers @{Authorization = "Bearer $token"}
            
            # Obtener ID del usuario creado
            $userId = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users?username=$($user.username)" `
                -Headers @{Authorization = "Bearer $token"})[0].id
            
            # Asignar roles
            $rolesData = @()
            foreach ($roleName in $user.roles) {
                $role = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/roles/$roleName" `
                    -Headers @{Authorization = "Bearer $token"}
                $rolesData += @{id=$role.id; name=$role.name}
            }
            
            $rolesJson = $rolesData | ConvertTo-Json -Depth 10 -AsArray
            Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$userId/role-mappings/realm" `
                -Method Post -Body $rolesJson -ContentType "application/json" `
                -Headers @{Authorization = "Bearer $token"}
            
            Write-Host "  ✓ Usuario '$($user.username)' creado con roles: $($user.roles -join ', ')" -ForegroundColor Green
        } catch {
            if ($_.Exception.Response.StatusCode -eq 409) {
                Write-Host "  ⚠ Usuario '$($user.username)' ya existe" -ForegroundColor Yellow
            } else {
                Write-Host "  ✗ Error creando usuario '$($user.username)': $($_.Exception.Message)" -ForegroundColor Red
            }
        }
    }
}

# Función principal
function Main {
    try {
        $token = Get-AdminToken
        Create-Realm -token $token
        Create-Roles -token $token
        Create-Client -token $token
        
        $clientUuid = Get-ClientId -token $token
        $clientSecret = Get-ClientSecret -token $token -clientUuid $clientUuid
        
        Create-TestUsers -token $token
        
        Write-Host "`n[7/7] Generando archivo de configuración..." -ForegroundColor Yellow
        
        $config = @"
========================================
CONFIGURACIÓN DE KEYCLOAK COMPLETADA
========================================

URL Keycloak: $KEYCLOAK_URL
Realm: $REALM_NAME

CLIENTE OAUTH2:
  Client ID: tpi-microservices
  Client Secret: $clientSecret

USUARIOS DE PRUEBA:
  Admin:
    Usuario: admin
    Password: admin123
    Roles: ADMIN, OPERADOR
  
  Operador:
    Usuario: operador
    Password: operador123
    Roles: OPERADOR
  
  Cliente:
    Usuario: cliente
    Password: cliente123
    Roles: CLIENTE

CONFIGURACIÓN PARA MICROSERVICIOS:
  spring.security.oauth2.resourceserver.jwt.issuer-uri=$KEYCLOAK_URL/realms/$REALM_NAME
  spring.security.oauth2.resourceserver.jwt.jwk-set-uri=$KEYCLOAK_URL/realms/$REALM_NAME/protocol/openid-connect/certs

PARA OBTENER UN TOKEN (PowerShell):
`$body = @{
    username = 'admin'
    password = 'admin123'
    grant_type = 'password'
    client_id = 'tpi-microservices'
    client_secret = '$clientSecret'
}
`$token = (Invoke-RestMethod -Uri '$KEYCLOAK_URL/realms/$REALM_NAME/protocol/openid-connect/token' ``
    -Method Post -Body `$body -ContentType 'application/x-www-form-urlencoded').access_token

Write-Host `$token

========================================
"@
        
        $config | Out-File -FilePath "keycloak-config.txt" -Encoding UTF8
        Write-Host $config -ForegroundColor Cyan
        
        Write-Host "`n✓ Configuración guardada en: keycloak-config.txt" -ForegroundColor Green
        Write-Host "`n✓ Keycloak configurado exitosamente!" -ForegroundColor Green
        Write-Host "`nAcceso a Keycloak Admin Console:" -ForegroundColor Yellow
        Write-Host "  URL: $KEYCLOAK_URL" -ForegroundColor White
        Write-Host "  Usuario: $ADMIN_USER" -ForegroundColor White
        Write-Host "  Password: $ADMIN_PASS" -ForegroundColor White
        
    } catch {
        Write-Host "`n✗ Error en la configuración: $($_.Exception.Message)" -ForegroundColor Red
        Write-Host $_.Exception.StackTrace -ForegroundColor Red
        exit 1
    }
}

# Ejecutar
Main
