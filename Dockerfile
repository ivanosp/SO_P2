# =========================================================
# Etapa 1: compilacion del proyecto Java (solo JDK, sin GUI)
# =========================================================
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app
COPY src ./src

RUN find src -name "*.java" > sources.txt \
    && mkdir -p out \
    && javac -d out @sources.txt

# =========================================================
# Etapa 2: imagen de ejecucion con entorno grafico (Xvfb + noVNC)
# La app Swing se ejecuta dentro del contenedor y se visualiza
# desde el navegador del host mediante noVNC (sin necesidad de
# instalar nada adicional ni configurar X11 forwarding).
# =========================================================
FROM eclipse-temurin:21-jre

RUN apt-get update && apt-get install -y --no-install-recommends \
        xvfb x11vnc fluxbox novnc websockify \
        && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=build /app/out ./out
COPY ejemplos ./ejemplos
COPY entrypoint.sh ./entrypoint.sh
RUN chmod +x ./entrypoint.sh

# 6080: interfaz web noVNC  |  5900: VNC nativo (opcional)
EXPOSE 6080 5900

ENTRYPOINT ["./entrypoint.sh"]
