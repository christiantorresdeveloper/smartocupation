# SmartOcupation · Consulta de alquileres

![Java 21](https://img.shields.io/badge/Java-21-orange) ![Swing](https://img.shields.io/badge/UI-Swing-lightgrey) ![MySQL](https://img.shields.io/badge/MySQL-8-blue) ![JasperReports](https://img.shields.io/badge/JasperReports-6.21-purple) ![JUnit 5](https://img.shields.io/badge/JUnit-5-green)

Aplicación de escritorio en **Java Swing** para una inmobiliaria ficticia, SmartOcupation: sus empleados consultan el histórico de alquileres, ven el estado de los cobros de cada cliente y generan informes en PDF.

Proyecto desarrollado durante el ciclo de **Desarrollo de Aplicaciones Multiplataforma (DAM)**, módulo de Desarrollo de Interfaces.

## Qué demuestra este proyecto

- Diseño de una interfaz **usable en una sola ventana**: filtros, tabla, detalle y barra de estado, con atajos de teclado y diálogos.
- Creación de un **componente Swing reutilizable** (JavaBean) empaquetado en su propio módulo Maven.
- Programación **orientada a eventos** y uso de `SwingWorker` para no bloquear la interfaz.
- Arquitectura por capas (modelo, datos, informe, interfaz) y patrón **DAO** con JDBC.
- **Informes** con JasperReports a partir de datos de la base de datos, exportables a PDF.
- **Pruebas unitarias** con JUnit 5 sobre una base de datos H2 en memoria.

![Ventana principal](docs/ventana-principal.png)

## Funcionalidades

- **Búsqueda por rango de fechas de entrada** con el componente propio `SelectorRangoFechas`, que usa dos `com.toedter.calendar.JDateChooser` (librería JCalendar).
- **Filtro por estado de cobro**: al corriente, pendiente, impagado o finalizado.
- **Tabla** ordenable con los alquileres y **panel de detalle** con los datos del cliente (personales y de facturación) y de la vivienda.
- **Barra de estado** con el número de alquileres y el total pendiente de cobro.
- **Informe con JasperReports** a partir de los datos de la consulta: se puede ver en pantalla o guardar en PDF ([ejemplo](docs/informe-ejemplo.pdf)).
- **Diálogos** (`JOptionPane`) para avisos, errores, confirmaciones y resultados vacíos.
- **Usabilidad**: una sola ventana, Intro para buscar, atajos (F5 buscar, Ctrl+P informe, Ctrl+Q salir), mnemónicos con Alt, tooltips y colores para el estado de cobro. La consulta se hace en segundo plano con `SwingWorker` para que la ventana no se bloquee.
- **Pruebas unitarias JUnit 5** del proceso de búsqueda de alquileres.

## Requisitos

- JDK 21
- Maven (incluido en IntelliJ IDEA y NetBeans)
- MySQL 8 o MariaDB 10.x arrancado

Las librerías (JCalendar, JasperReports, conector MySQL, JUnit, H2) las descarga Maven.

## Cómo ejecutarlo paso a paso

1. Instala lo necesario si aún no lo tienes: [JDK 21](https://adoptium.net/es/temurin/releases/?version=21), [Maven](https://maven.apache.org/download.cgi) y [MySQL 8](https://dev.mysql.com/downloads/mysql/). Comprueba que funcionan con `java -version` y `mvn -v`, y que el servidor MySQL está arrancado.
2. Descarga el proyecto (botón **Code → Download ZIP** y descomprímelo) o clónalo:

   ```bash
   git clone https://github.com/christiantorresdeveloper/smartocupation.git
   cd smartocupation
   ```

3. En la carpeta raíz del proyecto, copia `config.example.properties` como `config.properties` y cambia `CAMBIAR` por la contraseña de tu usuario de MySQL (y el usuario, si no es `root`). Este fichero no se sube a GitHub.

   ```bash
   copy config.example.properties config.properties     # Windows
   cp config.example.properties config.properties       # Linux / macOS
   ```

4. Compila e instala los dos módulos (la primera vez tarda porque descarga las librerías):

   ```bash
   mvn install
   ```

5. Arranca la aplicación desde la carpeta raíz del proyecto:

   ```bash
   mvn -pl app exec:java "-Dexec.args=config.properties"
   ```

   También puedes ejecutar desde el IDE la clase `es.smartocupation.App` del módulo `app`, con la carpeta raíz del proyecto como directorio de trabajo.

La primera vez, la aplicación crea la base de datos `smartocupation`, sus tablas y 19 alquileres de ejemplo (script [`smartocupation.sql`](app/src/main/resources/bd/smartocupation.sql)).

## Pruebas

```bash
mvn test
```

Las pruebas de `AlquilerDAOTest` usan una base de datos H2 en memoria (modo MySQL) cargada con el mismo script, así que no necesitan MySQL arrancado. Comprueban:

- Solo se devuelven alquileres con fecha de entrada dentro del rango.
- Las fechas de inicio y fin están incluidas.
- Un rango de un solo día funciona.
- Los resultados salen ordenados del más reciente al más antiguo.
- Cada alquiler trae los datos completos del cliente y la vivienda.
- El filtro por estado de cobro.
- Un rango sin alquileres devuelve una lista vacía.
- Rango invertido o fechas vacías lanzan `IllegalArgumentException`.
- Sin conexión con la base de datos se lanza `SQLException`.

## Estructura

```
smartocupation/
├── selector-fechas/            Componente propio empaquetado en su propio .jar
│   └── SelectorRangoFechas     JavaBean con dos JDateChooser, rangos rápidos y validación
└── app/                        Aplicación
    ├── App                     Punto de entrada
    ├── modelo/                 Cliente, Vivienda, Alquiler, EstadoCobro
    ├── datos/                  ConexionBD, InicializadorBD, AlquilerDAO
    ├── informe/                GeneradorInforme (JasperReports) + informes/alquileres.jrxml
    └── ui/                     VentanaPrincipal, AlquilerTableModel, PanelDetalle
```

## Base de datos

| Tabla | Contenido |
|---|---|
| `cliente` | DNI, nombre, apellidos, teléfono, email, dirección, ciudad y CP de facturación, IBAN |
| `vivienda` | Referencia, dirección, ciudad, metros, habitaciones, baños, precio mensual |
| `alquiler` | Nº de expediente, cliente, vivienda, fecha de entrada, meses estimados, estado de cobro, importe pendiente |
