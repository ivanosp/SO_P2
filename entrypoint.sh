#!/bin/bash
set -e

export DISPLAY=:1

# Servidor X virtual (la app Swing "cree" que tiene una pantalla real)
Xvfb :1 -screen 0 1280x800x24 -ac +extension GLX +render -noreset &
sleep 1

# Gestor de ventanas ligero
fluxbox &
sleep 1

# Servidor VNC sobre el display virtual (sin contraseña, uso local en contenedor)
x11vnc -display :1 -nopw -forever -shared -rfbport 5900 &
sleep 1

# Puente websocket para poder ver el VNC desde el navegador (noVNC)
websockify --web=/usr/share/novnc/ 6080 localhost:5900 &
sleep 1

echo "=================================================================="
echo " Simulador de Administracion de Memoria"
echo " Abra su navegador en: http://localhost:6080/vnc.html?autoconnect=true"
echo "=================================================================="

# Ejecuta la aplicacion Swing dentro del display virtual
java -cp /app/out Main
