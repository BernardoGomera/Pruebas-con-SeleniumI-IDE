import http.server
import socketserver
import os

PORT = 8000
DIRECTORIO = os.path.join(os.path.dirname(__file__), "..", "recursos")

os.chdir(DIRECTORIO)
socketserver.TCPServer.allow_reuse_address = True

class Handler(http.server.SimpleHTTPRequestHandler):
    pass

with socketserver.TCPServer(("", PORT), Handler) as httpd:
    print(f"Servidor HTTP corriendo en http://localhost:{PORT}")
    try:
        httpd.serve_forever()
    except KeyboardInterrupt:
        print("\nServidor detenido")
