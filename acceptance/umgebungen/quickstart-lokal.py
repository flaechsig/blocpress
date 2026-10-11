# Quickstart-Container lokal (docker run --name bp-acc -p 127.0.0.1:18080:8080 -p 127.0.0.1:18081:8081 …)
UMGEBUNG = "quickstart-lokal"
STUDIO_URL = "http://127.0.0.1:18080"
RENDER_URL = "http://127.0.0.1:18081"

# capability -> (bring it about, end it); a test case names it as tag braucht:<name>
FAEHIGKEITEN = {
    "ausfall-render": (
        "docker exec bp-acc pkill -STOP -f /app/render/application",
        "docker exec bp-acc pkill -CONT -f /app/render/application",
    ),
}
