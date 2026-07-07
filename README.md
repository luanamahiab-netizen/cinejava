# CineApp - Sistema de Reservas de Cine (Java Swing)

Aplicacion de escritorio desarrollada en Java con interfaz grafica Swing que
implementa la Especificacion de Requerimientos de Software de CineApp:
simula y administra el proceso de reserva de entradas para funciones de
cine, con persistencia de datos en archivos CSV.

Proyecto academico de la Universidad Paraguayo Alemana - Informatica III.

## Descripcion

CineApp permite:

- Consultar la cartelera de peliculas y las funciones disponibles.
- Buscar o registrar un cliente por su DNI/CI.
- Visualizar la matriz de asientos de una funcion (libres/ocupados) y
  reservar uno o varios asientos, con calculo automatico del total a pagar.
- Administrar peliculas, salas y funciones desde un menu avanzado.
- Consultar estadisticas: ranking de peliculas, top 3, ocupacion total,
  recaudacion estimada y la fila/columna mas ocupada.
- Guardar y cargar todos los datos desde archivos CSV.

## Arquitectura

El codigo esta organizado en paquetes por responsabilidad, tal como exige
la especificacion (requerimiento de soportabilidad):

```
com.cineapp.model    Entidades: Cliente, Pelicula, Sala, Funcion, Asiento, Reserva
com.cineapp.service  Logica de negocio y persistencia CSV: ClienteService,
                     PeliculaService, SalaService, FuncionService,
                     ReservaService, Estadisticas
com.cineapp.util     Utilidades: CSVUtil, InputUtil, OutputUtil
com.cineapp.app      Interfaz grafica Swing: CineApp (main), AppContext,
                     MainFrame y los paneles de cada modulo
```

La version actual usa Swing como interfaz de usuario (en lugar de consola),
manteniendo el resto de las reglas de negocio de la especificacion original:
persistencia en CSV sin base de datos, aplicacion monousuario, matriz
booleana de ocupacion de asientos y separacion por capas model/service/
util/app.

## Requisitos

- Java JDK 21 o superior.
- Maven 3.9 o superior (para compilar con el asistente de build incluido).
- No requiere conexion a internet ni servidor externo para ejecutarse.

## Instalacion y ejecucion

### Desde un IDE (Eclipse, NetBeans, IntelliJ, VS Code)

1. Importar la carpeta del proyecto como proyecto Maven.
2. Ejecutar la clase `com.cineapp.app.CineApp` (metodo `main`).
3. Por defecto, la aplicacion busca los archivos CSV en la carpeta `data/`
   ubicada en el directorio de ejecucion.

### Desde la terminal (archivo JAR)

```bash
mvn package
java -jar target/cineapp.jar
```

Opcionalmente se puede indicar otra carpeta de datos como argumento:

```bash
java -jar target/cineapp.jar ruta/a/otra/carpeta
```

### Archivos de datos

Los siguientes archivos deben existir en la carpeta de datos (`data/` por
defecto). El proyecto incluye datos iniciales de ejemplo:

| Archivo          | Contenido                                              |
|------------------|---------------------------------------------------------|
| `clientes.csv`   | DNI/CI, nombre                                          |
| `peliculas.csv`  | id, titulo, duracion (min), clasificacion/genero        |
| `salas.csv`      | nombre, filas, columnas                                 |
| `funciones.csv`  | id, fecha/hora, id de pelicula, precio base, sala       |
| `reservas.csv`   | codigo, DNI del cliente, id de funcion, asientos (separados por `;`), total |

Datos iniciales incluidos: 6 peliculas (Beetlejuice 2, Gladiator 2, Wicked:
Primera Parte, Venom: El Ultimo Baile, Wolfs, Smile 2), 3 salas (Sala_A
8x10, Sala_B 10x12, Sala_C 15x10), 6 funciones y 3 reservas de ejemplo
(codigos R1, R2, R3).

Al usar la opcion "Guardar y Salir" o "Guardar Datos" del menu avanzado, la
aplicacion persiste el estado actual en estos mismos archivos.

## Uso de la interfaz

El menu principal (panel izquierdo) permite navegar entre los modulos:

- **Hacer Reserva**: seleccionar pelicula y funcion, ver la matriz de
  asientos (verde = libre, rojo = ocupado, azul = seleccionado), buscar un
  cliente por DNI/CI (o registrar uno nuevo) y confirmar la reserva.
- **Listar Peliculas / Funciones / Salas**: listados de consulta.
- **Estadisticas**: ranking de peliculas, top 3, ocupacion total,
  recaudacion estimada, fila y columna mas ocupada.
- **Menu Avanzado**: alta de peliculas, salas y funciones (con selector de
  fecha/hora y un boton para generar automaticamente una funcion por cada
  pelicula que aun no tenga ninguna); listado de clientes y reservas;
  guardado manual de los datos.
- **Guardar y Salir**: guarda todos los datos en CSV y cierra la aplicacion.

## Casos de prueba

| Caso  | Descripcion                    | Resultado esperado |
|-------|---------------------------------|---------------------|
| CP-1  | Reservar asiento valido         | Cliente nuevo o existente, pelicula, funcion y asiento libre. Reserva realizada con codigo y total. |
| CP-2  | Reservar asiento ocupado        | Se muestra un mensaje indicando que el asiento ya esta ocupado. |
| CP-3  | Datos invalidos en el formulario| Se valida el DNI (7 digitos) y los campos numericos, mostrando un mensaje de error. |
| CP-4  | Listar peliculas                | La cartelera muestra las 6 peliculas iniciales. |
| CP-5  | Listar funciones                | Al filtrar por pelicula se muestran solo sus funciones, ordenadas por fecha. |
| CP-6  | Listar salas                    | Se muestran Sala_A, Sala_B y Sala_C con sus capacidades. |
| CP-7  | Estadisticas                    | Se calculan ranking, ocupacion, recaudacion y fila/columna mas ocupada. |
| CP-8  | Menu avanzado                   | Se agrega pelicula, sala o funcion y se verifica su persistencia en CSV al guardar. |

## Limitaciones (fuera de alcance)

Segun la especificacion, el sistema no contempla pagos electronicos,
facturacion legal, integracion con pasarelas bancarias, historial de
cambios de reservas ni auditoria detallada de operaciones. La aplicacion es
monousuario y no implementa control de concurrencia.
