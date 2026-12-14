# Kantan Print — Sistema de Gestión de Impresión 3D

Aplicación de escritorio en Java (Java Swing) que calcula el costo de pedidos de impresión 3D (energía, filamento, desgaste de máquina, mano de obra y recargo por volumen), lleva el resumen del día, gestiona el catálogo de materiales y tarifas, organiza la agenda semanal de la impresora y guarda toda la información entre sesiones mediante archivos CSV.

Proyecto Final de Programación Orientada a Objetos 2026-2, Universidad Nacional de Colombia.

## Integrantes
- Samuel Felipe Yara Lopez
- Maria Lucia Moncaleano Mutis
- Samuel Alejandro Tellez Luna
- Miguel Angel Garzon Bohorquez
- Yohan Esteban Sanchez Camacho

## Cómo correr el programa

### Paso 1. Verificar que Java esté instalado
Abrir una terminal (en Windows: tecla Windows, escribir `cmd` o `PowerShell` y Enter) y escribir:

    javac -version

Si muestra una versión 17 o superior, pasar al paso 2. Si dice que el comando no se reconoce, instalar el JDK 17 o superior (por ejemplo Temurin, desde https://adoptium.net) y reiniciar la terminal.

### Paso 2. Descargar el código
1. En la página del repositorio, pulsar el botón verde **Code** y luego **Download ZIP** (o clonar con `git clone`).
2. Descomprimir el ZIP en una carpeta cuyo nombre no tenga espacios (por ejemplo `C:\ProyectoFinalPOO262`).

### Paso 3. Abrir una terminal en la raíz del proyecto
1. Entrar a la carpeta descomprimida (donde se encuentran las carpetas `src` y `docs`).
2. Hacer clic en la barra de direcciones del Explorador de archivos, escribir `cmd` (o `powershell`) y pulsar Enter. Se abre una terminal ubicada en la raíz del proyecto.

### Paso 4. Compilar y ejecutar
En **CMD (Símbolo del sistema)** o **Linux / Mac**, escribir estos comandos uno por uno:

    mkdir bin
    javac -encoding UTF-8 -d bin src/app/*.java src/modelo/*.java src/servicio/*.java src/excepciones/*.java src/persistencia/*.java src/interfaz/*.java
    java -cp bin app.Main

O en **PowerShell (Windows)**:

    mkdir bin -Force
    javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse -Filter *.java src).FullName
    java -cp bin app.Main

El primer comando compila todos los paquetes con codificación UTF-8 y el segundo inicia la ventana gráfica **Kantan Print**.

### Alternativa: ejecutar desde un IDE
Abrir la carpeta del proyecto en VS Code (con la extensión *Extension Pack for Java*), IntelliJ IDEA o NetBeans y ejecutar la clase `app.Main`.

### Problemas frecuentes
- «javac no se reconoce»: el JDK 17+ no está instalado o hay que reiniciar la terminal.
- «Could not find or load main class app.Main»: la terminal no está en la raíz del proyecto o no se ejecutó `javac` antes.
- Caracteres extraños en tildes o `ñ`: asegurarse de incluir `-encoding UTF-8` al compilar.

## Funcionalidades (Entrega Final — AppLab)
- **Interfaz gráfica completa (Java Swing):** navegación por pestañas entre *Pedidos*, *Resumen del día*, *Catálogo* y *Agenda*, con alertas visuales para errores y validaciones.
- **Pedidos y cotizaciones multi-placa:** permite configurar de forma independiente cada placa del pedido (tiempo de impresión en minutos, material específico, peso en gramos y si se cobra o no filamento), calcular el desglose detallado y registrar el pedido.
- **Resumen del día:** tabla dinámica con los pedidos registrados, número de placas, tiempo total, materiales utilizados, costo final y tarjetas acumuladoras de *Pedidos atendidos hoy* y *Total vendido hoy*.
- **Catálogo con búsqueda en tiempo real:** listado de materiales con precio por gramo y tarifas del servicio, filtrable letra por letra mientras se escribe.
- **Agenda semanal de la impresora (matriz 3 x 5):** cuadrícula visual de jornadas (*Mañana*, *Tarde*, *Noche*) por días (*Lunes* a *Viernes*) para reservar turnos asignando un pedido y una placa específica, poner turnos en mantenimiento o liberarlos.
- **Persistencia automática y limpieza de historial:** guarda y carga automáticamente los pedidos y el estado de la agenda en `datos/pedidos.csv` y `datos/agenda.csv`, e incluye opciones para guardado manual y limpieza total del historial con confirmación.

## Reglas de cobro
- **Energía:** $2.000 por kWh, con un consumo de 0,3 kW por hora de impresión (calculado sobre el tiempo total acumulado de todas las placas).
- **Filamento (activable por placa):** PLA $100 por gramo, PETG $150 por gramo y TPU $200 por gramo.
- **Desgaste de máquina:** $6.000 por cada placa del pedido.
- **Mano de obra:** $3.000 por hora de impresión.
- **Recargo por volumen:** $5.000 por cada 10 placas completas del pedido.
- **Redondeo:** el total a pagar se redondea hacia arriba a la centena más cercana.

## Reglas de la agenda
- Solo se puede reservar un turno que esté **Libre**, asociándolo a un pedido registrado y a una placa válida de ese pedido.
- Una misma placa de un pedido no puede agendarse dos veces simultáneamente.
- Solo se puede poner en **Mantenimiento** un turno **Libre**.
- Cualquier turno **Reservado** o en **Mantenimiento** puede volver a estado **Libre**.

## Validaciones de entrada
- **Cantidad de placas:** número entero entre 1 y 100.
- **Tiempo de impresión por placa:** número entero entre 1 y 10.000 minutos.
- **Peso por placa:** número decimal mayor que 0 y máximo 750 g (acepta punto o coma).
- **Material:** obligatorio si está marcada la opción de cobrar filamento en esa placa.
- Cualquier dato inválido o intento de operación no permitida lanza excepciones propias y muestra un cuadro de diálogo explicativo sin interrumpir la aplicación.

## Estructura del proyecto
- `src/app/`: `Main` (punto de entrada que inicializa servicios, carga persistencia y lanza la GUI).
- `src/modelo/`: `Cotizable` (interfaz), `Material` (abstracta), `MaterialPLA`, `MaterialPETG`, `MaterialTPU`, `Energia`, `Placa`, `Pedido`, `Turno`.
- `src/servicio/`: `CrearPedido`, `ResumenDia`, `Catalogo`, `Agenda`.
- `src/excepciones/`: `OperacionInvalidaException`, `TurnoNoDisponibleException`.
- `src/persistencia/`: `GestorArchivos` (lectura y escritura de archivos CSV).
- `src/interfaz/`: `VentanaPrincipal`, `PanelPedidos`, `PanelCatalogoResumen`, `PanelAgenda`.
- `datos/`: `pedidos.csv` y `agenda.csv` (se generan automáticamente al usar o guardar en la aplicación).
- `docs/`: diagramas UML y documentación del proyecto.
