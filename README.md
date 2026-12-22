# Kata 7 — Fibonacci Service & Client

## Objetivo de la práctica

Desarrollar un proyecto **Maven multimódulo** en **Java 25** familiarizándose con Github Actions compuesto por:

- Un **servicio HTTP** (`fibonacci-service`) que expone el cálculo de la sucesión de Fibonacci (kata5).
- Un **cliente HTTP periódico** (`fibonacci-client`) que consume el servicio y muestra el nodo que respondió y el resultado obtenido (kata5).
- Una configuración de compilación, empaquetado sombreado (*uber jar*) y **verificación automática de cobertura de líneas con JaCoCo (mínimo 80 % por módulo)**.

---

## Versión de JDK y requisitos

- **JDK:** Java 25 (`<maven.compiler.release>25</maven.compiler.release>`)
- **Codificación:** UTF-8
- **Build tool:** Apache Maven 3.x

---

## Dependencias y plugins principales

### Plugins del proyecto (`pom.xml` raíz y módulos)
- **`maven-compiler-plugin` `3.14.1`** — compilación con `--release 25`.
- **`maven-surefire-plugin` `3.5.4`** — ejecución de pruebas unitarias con JUnit Platform.
- **`jacoco-maven-plugin` `0.8.14`** — instrumentación (`prepare-agent`), informe y comprobación de cobertura (`check` en fase `verify`, `LINE COVEREDRATIO >= 0.80` por módulo).
- **`maven-shade-plugin` `3.5.0`** (en `fibonacci-service`) — generación del JAR sombreado (`fibonacci-service-1.0.jar` reemplazado por el artefacto sombreado).

### Dependencias destacadas en `fibonacci-service`
- **Javalin `7.2.4`** (junto con Jetty `12.1.14`, Jakarta Servlet `6.0.0`, SLF4J API `2.0.20`).
- **Gson `2.14.0`** (serialización JSON).
- **Kotlin stdlib `2.2.20`**, **JetBrains Annotations `13.0`**, **Error Prone Annotations `2.48.0`** (transitivas incluidas en el shaded jar).

### Pruebas
- **JUnit 5 (JUnit Jupiter)** con tests parametrizados (`@ParameterizedTest`, `@ValueSource`) y **`com.sun.net.httpserver.HttpServer`** local para simular respuestas HTTP en el cliente.

---

## Estructura del código y clases principales

```text
kata7/
├── pom.xml                                                 # POM padre (Java 25, Surefire, JaCoCo >= 80 %)
└── .github
    └── workflows
        └── tests-and-release.yaml
└── applications/
    ├── fibonacci-service/                                  # Módulo del servicio web
    │   └── src/
    │       ├── main/java/software/ulpgc/kata7/
            ├   ├── Fibonacci.java  
            ├   ├── Main.java              
    │       ├   └── Webservice.java
    │       └── test/java/software/ulpgc/kata7/
    │           ├── FibonacciTest.java                      # Pruebas unitarias de Fibonacci (2 tests)
    │           └── WebserviceTest.java                     # Pruebas del servicio web (15 tests)
    └── fibonacci-client/                                   # Módulo del cliente HTTP
        └── src/
            ├── main/java/software/ulpgc/kata7/
            │   ├── Main.java                               # Punto de entrada, runLoop y runOnce
            │   └── FibonacciClient.java                    # Construcción de peticiones y formato de salida
            └── test/java/software/ulpgc/kata7/
                └── FibonacciClientTest.java                # Pruebas unitarias del cliente (11 tests)
    └── automation
        └── locustfile.py
        
```

### Clases principales en `fibonacci-client`
- **`software.ulpgc.kata7.FibonacciClient`**
    - Constructor privado vacío (`private FibonacciClient() {}`) al actuar como clase de utilidades estáticas.
    - `request(int terms)`: construye un `HttpRequest` `GET` hacia `http://localhost:8080/api/v1/fibonacci/?n=<terms>` con timeout de 5 segundos.
    - `showResponse(HttpResponse<String> response)`:
        - Para códigos `2xx`, imprime `Node: <X-Node|unknown> | Body: <body>`.
        - Para el resto de códigos HTTP, imprime `NGINX response <status>`.
- **`software.ulpgc.kata7.Main`**
    - Constructor privado vacío (`private Main() {}`).
    - `main(String[] args)`: crea un `HttpClient` con timeout de conexión de 3 segundos y delega en `runLoop`.
    - `runLoop(HttpClient client, BooleanSupplier running, long sleepMillis)`: ejecuta peticiones periódicas con un número aleatorio de términos entre `1` y `47` mientras se cumpla la condición `running`.
    - `runOnce(HttpClient client, int terms)`: envía una petición usando `FibonacciClient.request(terms)` y muestra la respuesta con `FibonacciClient.showResponse(response)`.

---

## Cómo compilar y verificar

Desde la raíz del repositorio (`kata7/`):

```bash
mvn clean verify
```

Este comando ejecuta la compilación de los tres módulos (`kata7`, `fibonacci-service`, `fibonacci-client`), todos los tests unitarios, el empaquetado sombreado del servicio y la validación de cobertura de JaCoCo (>= 80 %).

---

## Cómo ejecutar

### Servicio (`fibonacci-service`)
Una vez compilado, el servicio queda empaquetado en:

```text
applications/fibonacci-service/target/fibonacci-service-1.0.jar
```

Expone el endpoint:

```http
GET /api/v1/fibonacci/?n=<terms>
```

### Cliente (`fibonacci-client`)
Con el servicio (o balanceador NGINX) escuchando en `http://localhost:8080`, ejecutar la clase `software.ulpgc.kata7.Main`. El cliente enviará peticiones continuas y mostrará la salida por consola:

- Respuesta `2xx`: `Node: <nodo|unknown> | Body: <respuesta>`
- Otros códigos HTTP: `NGINX response <status>`

---

## Verificación realizada y evidencias reproducibles

### 1. Pruebas automatizadas (`mvn clean verify`)
Última ejecución verificada con resultado **`BUILD SUCCESS`**:

| Módulo | Resultado Maven | Tests ejecutados | Fallos / Errores | Cobertura JaCoCo (mínimo 80 %) |
| :--- | :---: | :---: | :---: | :---: |
| `kata7` (POM padre) | `SUCCESS` | — | — | Omitida (sin datos de ejecución) |
| `fibonacci-service` | `SUCCESS` | **17** (`FibonacciTest`: 2, `WebserviceTest`: 15) | 0 / 0 | **Cumplida** (3 clases analizadas) |
| `fibonacci-client` | `SUCCESS` | **11** (`FibonacciClientTest`: 11) | 0 / 0 | **Cumplida** (2 clases analizadas) |

### 2. Casos cubiertos en `FibonacciClientTest`
- Construcción de petición `GET` con URI esperada (`http://localhost:8080/api/v1/fibonacci/?n=...`), timeout de 5 s y sin cuerpo para distintos valores (`1`, `10`, `47`).
- Formateo de respuesta exitosa `200` con cabecera `X-Node` presente y ausente (`unknown`).
- Aceptación de otros códigos `2xx` (`201`).
- Manejo de códigos de error HTTP (`302`, `404`, `503`) mostrando `NGINX response <status>`.
- Ejecución de `Main.runOnce` y `Main.runLoop` contra un `HttpServer` local en `127.0.0.1:8080` sin depender de servicios externos ni bucles infinitos.

### 3. Informe HTML de cobertura (reproducible)
Para generar el informe visual de `fibonacci-client`:

```bash
mvn test jacoco:report -pl applications/fibonacci-client
```

El informe se genera en:

```text
applications/fibonacci-client/target/site/jacoco/index.html
```

En Windows (PowerShell):

```powershell
start .\applications\fibonacci-client\target\site\jacoco\index.html
```

### Notas conocidas de compilación
- Durante el empaquetado de `fibonacci-service`, `maven-shade-plugin` emite avisos por `module-info.class` y recursos duplicados (`META-INF/MANIFEST.MF`, `LICENSE`, `NOTICE`) provenientes de dependencias externas; no impiden él `BUILD SUCCESS`.
- En `WebserviceTest`, Javalin muestra el aviso de que no hay proveedor de logging SLF4J configurado (`slf4j-simple`), sin afectar a los tests.