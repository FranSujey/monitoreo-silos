# Monitoreo de Alimento en Silos
### Aplicación móvil Android

Proyecto desarrollado en el marco de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles**, correspondiente a Duoc UC, sede Melipilla.

---

## 1. Información del Proyecto

**Integrantes:**
- Alam Cueto
- Francesca Valencia

**Docente:** Fernando Sepúlveda  
**Institución:** Duoc UC – Sede Melipilla

---

## 2. Descripción General

**Monitoreo de Alimento en Silos** es una aplicación móvil diseñada para optimizar la gestión y supervisión de inventarios de alimento en empresas del sector agroalimentario.

La plataforma está orientada a **4 roles de usuario** con privilegios diferenciados (`OPERARIO`, `MANTENIMIENTO`, `SUPERVISOR` y `JEFATURA`), proporcionando herramientas para consultar los niveles de inventario de los silos, gestionar movimientos de carga y consumo, reportar incidencias y supervisar las condiciones operacionales de cada granja.

La aplicación incorpora sincronización de datos mediante un microservicio REST, consulta de información meteorológica a través de una API externa, uso de recursos nativos del dispositivo y persistencia local para facilitar su funcionamiento bajo un enfoque **Offline-First**.

---

## 3. Funcionalidades Principales

- **Gestión de usuarios y autenticación (Room):** Inicio de sesión, registro de usuarios, **recuperación de contraseña** (`¿Olvidaste tu contraseña?`) y **modificación de perfil** (`Editar perfil`) persistidos localmente en Room Database.
- **Control por roles:**
  - **Operario:** Registro rápido de carga/descarga de silos y reporte de incidencias.
  - **Mantenimiento:** Revisión de órdenes técnicas, captura de evidencia fotográfica y visualización de directrices de jefatura.
  - **Supervisor / Jefatura:** Panel de control con resumen de estado de granjas, creación de silos y envío de directrices.
- **Recursos nativos integrados:**
  - **Cámara y Galería:** Captura y selección de fotografías como evidencia técnica.
  - **Notificaciones Locales Nativas (`NotificationCompat`):** Alertas críticas de alta prioridad con sonido cuando el nivel de un silo cae bajo el **15%**.
- **Clima en tiempo real:** Visualización de temperatura actual obtenida desde la API externa Open-Meteo sin interferir con el inventario.
- **Validaciones y animaciones:** Retroalimentación visual en formularios y transiciones suaves con Jetpack Compose.

---

## 4. Tecnologías y Herramientas

| Categoría | Tecnología |
|:---|:---|
| Lenguaje de programación | Kotlin |
| Interfaz de usuario | Jetpack Compose |
| Sistema de diseño | Material Design 3 |
| Arquitectura | MVVM + Clean Architecture |
| Base de datos local | Room Database |
| Comunicación HTTP | Retrofit 2 + OkHttp |
| Recursos nativos | Cámara/Galería + Notificaciones Locales |
| Backend | Spring Boot 3.4.3 |
| Base de datos del backend | H2 (en memoria) |
| Documentación API | Swagger UI / OpenAPI |
| API meteorológica | Open-Meteo |
| Pruebas unitarias | JUnit, Kotest y MockK |
| Pruebas asíncronas | Kotlinx Coroutines Test |
| SDK mínimo | Android API 24 (Android 7.0) |

---

## 5. Integración de Servicios Externos

### 5.1. Microservicio REST Propio

Desarrollado mediante **Spring Boot 3.4.3**, utilizando **H2 en memoria** como sistema de almacenamiento.

**Endpoints CRUD (`/api/silos`):**
- `GET /api/silos` – Listar todos los silos.
- `POST /api/silos` – Crear un nuevo silo.
- `PUT /api/silos/{id}` – Actualizar un silo existente.
- `DELETE /api/silos/{id}` – Eliminar un silo.

**Acceso y pruebas:**
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Consola H2:** `http://localhost:8080/h2-console`
  - **JDBC URL:** `jdbc:h2:mem:silosdb`
  - **User Name:** `sa`
  - **Password:** *(vacío)*
  - *Nota: Al ser una base de datos en memoria, los datos se reinician cada vez que se apaga el servidor.*
- **Conexión desde emulador Android:** `http://10.0.2.2:8080/`

El código fuente del backend se encuentra disponible en la rama [`backend`](https://github.com/FranSujey/monitoreo-silos/tree/backend) de este repositorio.

### 5.2. API Meteorológica Open-Meteo

Integración con el servicio externo **Open-Meteo** para obtener información meteorológica relevante para las operaciones en terreno.

- **Endpoint utilizado:** `https://api.open-meteo.com/v1/forecast`
- **Información proporcionada:** Temperatura y condiciones meteorológicas actuales mostradas en la barra superior.

La integración se encuentra desacoplada del módulo de inventario, evitando interferencias entre ambos servicios.

---

## 6. Estructura del Proyecto

```text
app/
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/example/monitoreo_silos/
    │   │       ├── data/
    │   │       │   ├── local/
    │   │       │   ├── remote/
    │   │       │   └── repository/
    │   │       ├── model/
    │   │       ├── navigation/
    │   │       ├── ui/
    │   │       │   ├── screens/
    │   │       │   ├── components/
    │   │       │   ├── theme/
    │   │       │   ├── state/
    │   │       │   └── viewmodel/
    │   │       └── util/
    │   └── AndroidManifest.xml
    └── test/
        └── java/
            └── ...
```

### Descripción de los principales módulos:
- `data/`: Gestiona el acceso y almacenamiento de información (entidades Room, DAO, servicios Retrofit, DTO y repositorios).
- `domain/`: Contiene los modelos de dominio y casos de uso asociados a la lógica de negocio.
- `navigation/`: Define las rutas y el flujo de navegación entre pantallas (`AppNavigation.kt`).
- `ui/`: Implementa las interfaces con Jetpack Compose, componentes reutilizables, tema visual y ViewModels.
- `util/`: Agrupa utilidades auxiliares, como el helper de notificaciones nativas (`NotificationHelper.kt`).
- `test/`: Contiene las pruebas unitarias destinadas a verificar la lógica de ViewModels y repositorios.

---

## 7. Distribución de la Aplicación (APK Firmado)

Se incluye una versión firmada de la aplicación en el directorio `apk_firmado/`:
- `app-release.apk` – Paquete instalable de la aplicación Android.
- `monitoreo_silos.jks` – Almacén de claves utilizado para la firma de la aplicación.

---

## 8. Ejecución de Pruebas Unitarias

El proyecto incorpora pruebas unitarias orientadas a verificar el comportamiento de `AuthViewModel`, `SiloViewModel` y `SiloRepository` (**18/18 pruebas aprobadas**).

Para ejecutar la suite de pruebas desde la terminal:

./gradlew testDebugUnitTest

También pueden ejecutarse desde Android Studio haciendo clic derecho en `app/src/test` → **Run 'All Tests'**.

---

## 9. Requisitos y Ejecución

- Android Studio y JDK compatible con Gradle.
- Android SDK con emulador o dispositivo físico.
- Backend Spring Boot ejecutándose localmente (`./mvnw spring-boot:run`).
- Conectividad a Internet para acceder a la API de Open-Meteo.

*Consideración:* La dirección `10.0.2.2` permite al emulador Android acceder al `localhost` del equipo anfitrión.

---

## 10. Gestión y Colaboración

- **Control de versiones:** GitHub (ramas colaborativas con commits distribuidos).
- **Planificación:** *(Agrega aquí el enlace a tu tablero de Trello)*.

---

## 11. Objetivo del Proyecto

Desarrollar una solución móvil que facilite el control de inventario de alimento en silos, mejorando la disponibilidad de información, la supervisión de recursos y la gestión de operaciones en empresas del sector agroalimentario.

---

Duoc UC | DSY1105 – Desarrollo de Aplicaciones Móviles | 2026
