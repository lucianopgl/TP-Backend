#!/usr/bin/env python3
import urllib.request
import urllib.error
import json
import sys

# ==========================================
# 🧪 PRUEBA FINAL: TODO POR EL GATEWAY (8088)
# ==========================================

HOST = "http://localhost"
PORT_GATEWAY = 8088

# Forzamos a que todos usen el puerto del Gateway
PORT_CLIENTES = PORT_GATEWAY
PORT_SOLICITUDES = PORT_GATEWAY
PORT_FLOTA = PORT_GATEWAY
PORT_OPERACIONES = PORT_GATEWAY

# IDs de prueba (Se asume que la DB está limpia o reseteada)
DNI_PRUEBA = "12345678"
ID_CONTENEDOR_PRUEBA = 1
ID_TARIFA_PRUEBA = 1
ID_CAMION_PRUEBA = 1
ID_CIUDAD_PRUEBA = 1
ID_DEPOSITO_PRUEBA = 1
ID_SOLICITUD_PRUEBA = 1
ID_RUTA_PRUEBA = 1
ID_TRAMO_PRUEBA = 1

class Colors:
    HEADER = '\033[95m'
    BLUE = '\033[94m'
    CYAN = '\033[96m'
    GREEN = '\033[92m'
    WARNING = '\033[93m'
    FAIL = '\033[91m'
    ENDC = '\033[0m'
    BOLD = '\033[1m'

def print_header(method, endpoint, description, port):
    print(f"\n{Colors.WARNING}{'-'*60}{Colors.ENDC}")
    print(f"{Colors.CYAN}[{method}]{Colors.ENDC} {Colors.BOLD}{description}{Colors.ENDC}")
    print(f"{Colors.BLUE}URL:{Colors.ENDC} {HOST}:{port}{endpoint}")

def call_endpoint(method, endpoint, token, port, data=None):
    url = f"{HOST}:{port}{endpoint}"
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json"
    }
    encoded_data = json.dumps(data).encode('utf-8') if data else None
    req = urllib.request.Request(url, data=encoded_data, headers=headers, method=method)

    try:
        with urllib.request.urlopen(req) as response:
            status_code = response.getcode()
            response_body = response.read().decode('utf-8')
            print(f"Status: {Colors.GREEN}{status_code} OK{Colors.ENDC}")
            if response_body:
                try:
                    # Intentar formatear JSON bonito
                    print(json.dumps(json.loads(response_body), indent=2))
                except:
                    print(response_body)
    except urllib.error.HTTPError as e:
        print(f"Status: {Colors.FAIL}{e.code} {e.reason}{Colors.ENDC}")
        try:
            print(json.dumps(json.loads(e.read().decode('utf-8')), indent=2))
        except:
            print(e.read().decode('utf-8'))
    except Exception as e:
        print(f"{Colors.FAIL}❌ Error: {e}{Colors.ENDC}")

def main():
    if len(sys.argv) < 2:
        print(f"{Colors.FAIL}Error: Falta el token.{Colors.ENDC}")
        print("Uso: python test_endpoints.py <ACCESS_TOKEN>")
        return
    
    token = sys.argv[1]
    print(f"{Colors.GREEN}🚀 INICIANDO PRUEBAS DE INTEGRACIÓN TOTAL (V8){Colors.ENDC}")

    # ==========================================
    # 1. OPERACIONES (Puerto 8083)
    # ==========================================
    port = PORT_OPERACIONES
    print_header("POST", "/api/v1/ciudades", "Crear Ciudad", port)
    call_endpoint("POST", "/api/v1/ciudades", token, port, {"nombre": "Mendoza", "codigoPostal": "5500"})
    
    print_header("POST", "/api/v1/depositos", "Crear Depósito", port)
    call_endpoint("POST", "/api/v1/depositos", token, port, {
        "nombre": "Depósito Cuyo", "direccion": "Ruta 7 km 1000", "latitud": -32.889, "longitud": -68.845, "idCiudad": 2 
    })

    # ==========================================
    # 2. CLIENTES Y CONTENEDORES (Puerto 9090)
    # ==========================================
    port = PORT_CLIENTES
    print_header("POST", "/api/clientes/crear", "Crear Cliente", port)
    call_endpoint("POST", "/api/clientes/crear", token, port, {
        "dni": DNI_PRUEBA, "nombre": "Cliente Test V8", "telefono": "11223344"
    })

    print_header("POST", f"/api/contenedores?dni={DNI_PRUEBA}", "Crear Contenedor", port)
    call_endpoint("POST", f"/api/contenedores?dni={DNI_PRUEBA}", token, port, {
        "tipo": "Dry Van", "peso": 5000.0, "volumen": 40.0, "idEstado": 1, "dni": DNI_PRUEBA
    })

    # ==========================================
    # 3. FLOTA (Puerto 8082)
    # ==========================================
    port = PORT_FLOTA
    print_header("POST", "/api/camiones", "Crear Camión", port)
    call_endpoint("POST", "/api/camiones", token, port, {
        "patente": "CC333DD", "modelo": "Iveco Stralis", "capacidadPeso": 50000, "capacidadVolumen": 100.0,
        "estado": "DISPONIBLE", "idTarifa": 1, "nombreTransportista": "Logística V8", "costo": 200.0
    })

    # CORRECCIÓN FINAL: Enviamos idEstado Y disponibilidad
    print_header("PATCH", f"/api/camiones/{ID_CAMION_PRUEBA}/disponibilidad", "Pasar Camión a Mantenimiento", port)
    call_endpoint("PATCH", f"/api/camiones/{ID_CAMION_PRUEBA}/disponibilidad", token, port, {
        "idEstado": 3,          # 3 = MANTENIMIENTO
        "disponibilidad": False # No disponible
    })

    # ==========================================
    # 4. SOLICITUDES - FLUJO COMPLETO (Puerto 8087)
    # ==========================================
    port = PORT_SOLICITUDES 

    # --- Rutas ---
    print_header("POST", "/api/v1/rutas", "Crear Ruta", port)
    call_endpoint("POST", "/api/v1/rutas", token, port, {
        "origen": 1, "destino": 2, "distanciaTotalKm": 650.0, "tiempoEstimadoHoras": 10
    })

    # --- Tramos ---
    print_header("POST", "/api/v1/tramos", "Crear Tramo en Ruta", port)
    call_endpoint("POST", "/api/v1/tramos", token, port, {
        "idRuta": ID_RUTA_PRUEBA, "origen": "Córdoba Capital", "destino": "Villa Mercedes", "km": 350.0, "idTipoTramo": 1
    })

    # --- Solicitud ---
    # Creamos la solicitud vía Clientes (Puerto 9090)
    port_cli = PORT_CLIENTES
    print_header("POST", "/api/clientes/solicitud/nueva", "Crear Solicitud (Vía Clientes)", port_cli)
    call_endpoint("POST", "/api/clientes/solicitud/nueva", token, port_cli, {
        "clienteId": DNI_PRUEBA, "contenedorId": 1, "descripcion": "Carga V8 Final", "origen": "Córdoba", "destino": "Mendoza"
    })

    # Volvemos a Solicitudes (Puerto 8087)
    port = PORT_SOLICITUDES

    # --- Asignaciones ---
    # Nota: Si el camión 1 lo pasamos a mantenimiento arriba, esto debería fallar (409 Conflict).
    # Para que de 200 OK, deberíamos asignar OTRO camión disponible (ej: el creado recién con ID dinámico).
    # Pero dejemos que falle para confirmar que la lógica de negocio protege.
    print_header("PUT", f"/api/v1/tramos/{ID_TRAMO_PRUEBA}/asignar-camion/{ID_CAMION_PRUEBA}", "Intentar Asignar Camión (Mantenimiento)", port)
    call_endpoint("PUT", f"/api/v1/tramos/{ID_TRAMO_PRUEBA}/asignar-camion/{ID_CAMION_PRUEBA}", token, port)

    print_header("PUT", f"/api/v1/solicitudes/{ID_SOLICITUD_PRUEBA}/asignar-ruta/{ID_RUTA_PRUEBA}", "Asignar Ruta a Solicitud", port)
    call_endpoint("PUT", f"/api/v1/solicitudes/{ID_SOLICITUD_PRUEBA}/asignar-ruta/{ID_RUTA_PRUEBA}", token, port)

    print(f"\n{Colors.GREEN}✨ PRUEBA V8 FINALIZADA ✨{Colors.ENDC}")

if __name__ == "__main__":
    main()