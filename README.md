# Simulador de Administracion de Memoria

Proyecto para el curso de Sistemas Operativos. Implementa, en Java con
paradigma orientado a objetos, dos simuladores:

1. **Traduccion de direcciones virtuales a fisicas** mediante paginacion de
   un solo nivel (memoria virtual, memoria fisica, tamano de pagina, tabla
   de paginas y marcos disponibles).
2. **Reemplazo de paginas**, comparando las estrategias **FIFO**, **LRU** y
   **OPT (optimo)** cuando la memoria fisica no tiene marcos suficientes
   para todas las paginas solicitadas.

Ambos simuladores comparten una interfaz grafica simple (Swing) organizada
en dos pestañas, y se pueden desplegar con Docker.

## Estructura del proyecto

```
AdministracionMemoria/
├── src/
│   ├── modelo/
│   │   ├── Pagina.java           # Entrada logica de una pagina (presente, marco, tiempos)
│   │   ├── Marco.java            # Marco de memoria fisica
│   │   ├── TablaPaginas.java     # Tabla de paginas de un nivel
│   │   ├── MemoriaFisica.java    # Conjunto de marcos disponibles
│   │   ├── MemoriaVirtual.java   # Calculo de (pagina, offset) a partir de una direccion
│   │   └── Resultado.java        # DTOs de resultados (traduccion y reemplazo)
│   ├── algoritmos/
│   │   ├── AlgoritmoReemplazo.java  # Interfaz comun (Strategy)
│   │   ├── FIFO.java
│   │   ├── LRU.java
│   │   └── OPT.java
│   ├── controlador/
│   │   └── Controlador.java      # Orquesta modelo + algoritmos (MVC)
│   ├── util/
│   │   └── LectorArchivo.java    # Lectura de archivos de entrada/configuracion
│   ├── vista/
│   │   └── VentanaPrincipal.java # Interfaz grafica Swing (2 pestañas)
│   └── Main.java
├── ejemplos/
│   ├── referencias.txt           # Cadena de referencias de ejemplo (reemplazo)
│   └── direcciones.txt           # Direcciones virtuales de ejemplo (traduccion)
├── Dockerfile
├── docker-compose.yml
├── entrypoint.sh
└── README.md
```

## Diseño (patron aplicado)

El proyecto sigue una variante de **MVC**:

- **Modelo** (`modelo/`): estructuras de datos puras (`Pagina`, `Marco`,
  `TablaPaginas`, `MemoriaFisica`, `MemoriaVirtual`) sin logica de negocio.
- **Algoritmos** (`algoritmos/`): patron **Strategy**. `AlgoritmoReemplazo`
  define el contrato `ejecutar(referencias, numMarcos)`; `FIFO`, `LRU` y
  `OPT` son implementaciones intercambiables en tiempo de ejecucion segun lo
  que el usuario elija en la interfaz.
- **Controlador** (`controlador/Controlador.java`): unico punto de entrada
  para la vista; inicializa la memoria, traduce direcciones y delega en el
  algoritmo de reemplazo seleccionado.
- **Vista** (`vista/VentanaPrincipal.java`): Swing puro, sin logica de
  simulacion; solo lee entradas del usuario, llama al controlador y
  refresca las tablas.

### Estructuras de datos clave por algoritmo

| Algoritmo | Estructura principal | Idea |
|---|---|---|
| FIFO | `Deque<Integer>` (cola) | Se reemplaza la pagina que llego primero a memoria, sin importar su uso. |
| LRU | `Map<pagina, ultimoUso>` | Se reemplaza la pagina cuyo ultimo uso registrado es el mas antiguo. |
| OPT | Busqueda hacia adelante en la lista de referencias | Se reemplaza la pagina cuyo proximo uso esta mas lejos en el futuro (o que nunca se vuelve a usar). Sirve como cota inferior teorica, ya que requiere conocer el futuro. |

## Formato de los archivos de entrada

**Cadena de referencias** (`ejemplos/referencias.txt`), para el simulador
de reemplazo — numeros de pagina separados por comas o espacios (las lineas
que inician con `#` se ignoran):

```
7,0,1,2,0,3,0,4,2,3,0,3,2,1,2,0,1,7,0,1
```

**Direcciones virtuales** (`ejemplos/direcciones.txt`), para el traductor de
direcciones — mismo formato, una lista de enteros:

```
10,70,200,1000,10,300,900
```

Ambos archivos se cargan desde la interfaz con el boton **"Cargar desde
archivo..."** de cada pestaña.

## Ejecutar localmente (sin Docker)

Requiere JDK 17 o superior.

```bash
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out Main
```

## Ejecutar con Docker

La aplicacion Swing corre dentro del contenedor sobre un servidor X virtual
(Xvfb) y se expone al navegador mediante **noVNC**, por lo que no se
necesita instalar nada adicional ni configurar X11 en el host.

```bash
docker compose up --build
```

Luego abra en el navegador:

```
http://localhost:6080/vnc.html?autoconnect=true
```

Y vera la ventana del simulador tal como si corriera en el escritorio local.

Para detener:

```bash
docker compose down
```

## Uso de la interfaz

### Pestaña 1 - Traduccion de Direcciones
1. Defina el tamano de la memoria virtual, el tamano de pagina (potencia de
   2) y el numero de marcos fisicos disponibles, y presione **"Inicializar /
   Reiniciar"**.
2. Ingrese una direccion virtual y presione **"Traducir"**, o cargue un
   archivo con varias direcciones.
3. La tabla de paginas y el estado de la memoria fisica se actualizan en
   cada traduccion, mostrando aciertos, fallos de pagina y el marco
   asignado.

### Pestaña 2 - Reemplazo de Paginas
1. Escriba (o cargue desde archivo) la cadena de referencias de paginas.
2. Defina el numero de marcos disponibles.
3. Elija el algoritmo (FIFO, LRU, OPT o "Comparar los tres") y presione
   **"Ejecutar simulacion"**.
4. La tabla muestra, paso a paso, si hubo acierto o fallo, que pagina fue
   reemplazada y el estado de los marcos tras cada referencia; al final se
   muestra el total de fallos, aciertos y la tasa de fallos.

## Autoria y entrega

Este repositorio corresponde a la actividad de "Administracion de Memoria"
del curso Sistemas Operativos. Recuerde complementar la entrega con:

- El video explicativo (maximo 5 minutos) mostrando el codigo fuente y una
  ejecucion con un archivo de entrada real.
- El informe en PDF ampliando el diseño y el funcionamiento de los
  algoritmos implementados.
