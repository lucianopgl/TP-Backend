#!/usr/bin/env python3
import urllib.request
import urllib.parse
import json
import getpass
import sys
import subprocess
import platform

# --- CONFIGURACIÓN ---
KEYCLOAK_URL = "http://localhost:8081"
REALM = "tpi-backend"
CLIENT_ID = "tpi-backend-client"
TOKEN_URL = f"{KEYCLOAK_URL}/realms/{REALM}/protocol/openid-connect/token"

def copy_to_clipboard(text):
    """Intenta copiar al portapapeles según el sistema operativo"""
    os_name = platform.system()
    try:
        if os_name == "Windows":
            subprocess.run("clip", input=text.strip().encode(), check=True)
            return True
        elif os_name == "Linux":
            # Intentar Wayland primero, luego X11
            if subprocess.run(["which", "wl-copy"], stdout=subprocess.DEVNULL).returncode == 0:
                subprocess.run(["wl-copy"], input=text.strip().encode(), check=True)
                return True
            elif subprocess.run(["which", "xclip"], stdout=subprocess.DEVNULL).returncode == 0:
                subprocess.run(["xclip", "-selection", "clipboard"], input=text.strip().encode(), check=True)
                return True
        elif os_name == "Darwin": # Mac
            subprocess.run("pbcopy", input=text.strip().encode(), check=True)
            return True
    except Exception:
        return False
    return False

def main():
    print("="*40)
    print("🔐  GENERADOR DE TOKEN KEYCLOAK (Python)")
    print("="*40)

    # 1. Pedir credenciales
    try:
        username = input("👤 Usuario: ").strip()
        if not username:
            print("❌ El usuario no puede estar vacío.")
            return
        password = getpass.getpass("🔑 Contraseña: ")
    except KeyboardInterrupt:
        print("\n❌ Operación cancelada.")
        return

    print("-" * 40)
    print(f"🔄 Conectando a {KEYCLOAK_URL}...")

    # 2. Preparar la petición
    data = urllib.parse.urlencode({
        "client_id": CLIENT_ID,
        "username": username,
        "password": password,
        "grant_type": "password"
    }).encode('utf-8')

    req = urllib.request.Request(TOKEN_URL, data=data, method="POST")
    req.add_header("Content-Type", "application/x-www-form-urlencoded")

    # 3. Ejecutar y manejar respuesta
    try:
        with urllib.request.urlopen(req) as response:
            if response.status == 200:
                body = json.loads(response.read().decode('utf-8'))
                token = body.get("access_token")
                
                print("\n✅ ¡TOKEN OBTENIDO CON ÉXITO!")
                print("-" * 40)
                print(token)
                print("-" * 40)
                
                if copy_to_clipboard(token):
                    print("📋 (Copiado al portapapeles automáticamente)")
                else:
                    print("⚠️ No se pudo copiar al portapapeles (hazlo manual).")

    except urllib.error.HTTPError as e:
        print(f"\n❌ ERROR ({e.code}): Credenciales inválidas o error en Keycloak.")
        try:
            error_body = json.loads(e.read().decode())
            print(f"Detalle: {error_body.get('error_description', 'Sin detalle')}")
        except:
            pass
    except urllib.error.URLError:
        print("\n❌ ERROR: No se pudo conectar. ¿Docker está levantado?")
    except Exception as e:
        print(f"\n❌ ERROR INESPERADO: {e}")

if __name__ == "__main__":
    main()

