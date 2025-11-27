import requests
import json
import time
import random
import sys

# ============================================
# CONFIGURACIÓN DEL ENTORNO (TPI G87)
# ============================================
KEYCLOAK_URL = "http://localhost:8081"
GATEWAY_URL = "http://localhost:8088"
REALM = "tpi-backend"
CLIENT_ID = "tpi-backend-client"

# ⚠️ IMPORTANTE: Usa las credenciales que funcionan en tu Postman
# Si 'admin01' falló, probá 'usuario_admin' o 'admin'
ADMIN_USER = "usuario_admin" 
ADMIN_PASS = "123" # O "admin123" o "123456" (Revisa tu configuración)

# ============================================
# DATOS MOCK
# ============================================
CIUDADES_MOCK = [
    {"nombre": "Córdoba Capital", "cp": "5000"},
    {"nombre": "Rosario", "cp": "2000"},
    {"nombre": "Buenos Aires", "cp": "1000"}
]

# ============================================
# UTILIDADES
# ============================================
def get_token():
    print(f"🔐 Autenticando como {ADMIN_USER} en Keycloak...")
    try:
        resp = requests.post(f"{KEYCLOAK_URL}/realms/{REALM}/protocol/openid-connect/token", data={
            "grant_type": "password",
            "client_id": CLIENT_ID,
            "username": ADMIN_USER,
            "password": ADMIN_PASS
        })
        if resp.status_code == 200:
            return resp.json()["access_token"]
        print(f"❌ Error Auth: {resp.text}")
        sys.exit(1)
    except Exception as e:
        print(f"❌ Error Conexión Keycloak: {e}")
        sys.exit(1)

def api_call(method, endpoint, token, data=None):
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    url = f"{GATEWAY_URL}{endpoint}"
    try:
        if method == "POST": r = requests.post(url, json=data, headers=headers)
        elif method == "GET": r = requests.get(url, headers=headers)
        elif method == "PUT": r = requests.put(url, json=data, headers=headers)
        
        if r.status_code in [200, 201]:
            return r.json()
        print(f"⚠️ Error en {endpoint}: {r.status_code}")
        return None
    except Exception as e:
        print(f"❌ Excepción: {e}")
        return None

# ============================================
# MAIN
# ============================================
def main():
    print("\n🚛 --- INICIANDO SIMULACIÓN TPI LOGÍSTICA ---")
    token = get_token()
    
    # 1. INFRAESTRUCTURA
    print("\n1️⃣  Configurando Infraestructura...")
    for c in CIUDADES_MOCK:
        res = api_call("POST", "/api/v1/ciudades", token, {"nombre": c["nombre"], "codigoPostal": c["cp"]})
        if res: print(f"   ✅ Ciudad: {res.get('nombre')} (ID: {res.get('idCiudad')})")

    # 2. CLIENTE
    print("\n2️⃣  Registrando Cliente...")
    dni = "99887766"
    api_call("POST", "/api/clientes/crear", token, {
        "dni": dni, "nombre": "Cliente Mock", "telefono": "123", "email": "mock@test.com"
    })

    # 3. CONTENEDOR
    print("\n3️⃣  Creando Contenedor...")
    res_cont = api_call("POST", f"/api/contenedores?dni={dni}", token, {
        "tipo": "Dry", "peso": 2000, "volumen": 20, "idEstado": 1, "dni": dni
    })
    id_cont = res_cont.get("idContenedor") if res_cont else None

    if id_cont:
        # 4. SOLICITUD
        print(f"\n4️⃣  Generando Solicitud para Contenedor {id_cont}...")
        sol = api_call("POST", "/api/clientes/solicitud/nueva", token, {
            "clienteId": dni, "contenedorId": id_cont, 
            "descripcion": "Demo Final", "origen": "CBA", "destino": "BSA"
        })
        
        if sol:
            # BUSCAR EL ID CORRECTAMENTE (Puede venir como 'id' o 'idSolicitud')
            id_sol = sol.get("id") if sol.get("id") else sol.get("idSolicitud")
            
            if id_sol:
                print(f"   🚀 Solicitud #{id_sol} creada exitosamente. Estado: {sol.get('estado')}")
                
                # 5. TRACKING
                print(f"   🔍 Consultando estado de Solicitud #{id_sol}...")
                estado = api_call("GET", f"/api/v1/solicitudes/{id_sol}/estado", token)
                print(f"   📋 Estado actual: {estado}")
            else:
                print("   ❌ CRÍTICO: La solicitud se creó pero el ID vino NULO. Revisar SolicitudServiceImpl.")
        else:
            print("   ❌ Falló creación de solicitud.")

    print("\n✨ SIMULACIÓN FINALIZADA ✨")

if __name__ == "__main__":
    main()