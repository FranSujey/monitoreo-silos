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

La plataforma está orientada a operarios, supervisores y jefaturas, proporcionando herramientas para consultar los niveles de inventario de los silos, gestionar movimientos de carga y consumo, y supervisar las condiciones operacionales de cada granja.

La aplicación incorpora sincronización de datos mediante un microservicio REST, consulta de información meteorológica a través de una API externa y persistencia local para facilitar su funcionamiento en entornos con conectividad limitada, bajo un enfoque **Offline-First**.

---

## 3. Tecnologías y Herramientas

| Categoría | Tecnología |
|:---|:---|
| Lenguaje de programación | Kotlin |
| Interfaz de usuario | Jetpack Compose |
| Sistema de diseño | Material Design 3 |
| Arquitectura | MVVM + Clean Architecture |
| Base de datos local | Room Database |
| Comunicación HTTP | Retrofit 2 + OkHttp |
| Backend | Spring Boot 3.4.3 |
| Base de datos del backend | H2 |
| API meteorológica | Open-Meteo |
| Pruebas unitarias | JUnit 5, Kotest y MockK |
| Pruebas asíncronas | Kotlinx Coroutines Test |
| SDK mínimo | Android API 24 (Android 7.0) |

La arquitectura se organiza por capas, favoreciendo la separación de responsabilidades, la mantenibilidad y la escalabilidad del proyecto.

---

## 4. Integración de Servicios Externos

La aplicación contempla la comunicación con servicios externos para complementar la gestión de inventario.

### 4.1. Microservicio REST Propio

Desarrollado mediante **Spring Boot 3.4.3**, utilizando H2 como sistema de almacenamiento.

**Principales características:**

- Operaciones CRUD sobre el recurso `/api/silos`.
- Implementación de métodos HTTP `GET`, `POST`, `PUT` y `DELETE`.
- Comunicación entre la aplicación Android y el servidor mediante Retrofit.
- Conexión desde el emulador Android a través de `http://10.0.2.2:8080/`.

El código fuente del backend se encuentra disponible en la rama [`backend`](https://github.com/FranSujey/monitoreo-silos/tree/backend) de este repositorio.

### 4.2. API Meteorológica Open-Meteo

Integración con el servicio externo **Open-Meteo** para obtener información meteorológica relevante para las operaciones en terreno.

**Endpoint utilizado:**

`https://api.open-meteo.com/v1/forecast`

**Información proporcionada:**

- Temperatura.
- Condiciones meteorológicas.
- Información climática asociada a cada granja.

La integración se encuentra desacoplada del módulo de inventario, evitando interferencias entre ambos servicios.

---

## 5. Estructura del Proyecto

La organización del código fuente sigue una estructura modular basada en la separación de responsabilidades.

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
    │   │       │
    │   │       ├── domain/
    │   │       │   ├── model/
    │   │       │   └── usecase/
    │   │       │
    │   │       ├── ui/
    │   │       │   ├── screens/
    │   │       │   ├── components/
    │   │       │   └── viewmodel/
    │   │       │
    │   │       └── util/
    │   │
    │   └── AndroidManifest.xml
    │
    └── test/
        └── java/
            └── ...
```
### Descripción de los principales módulos:

* data/: Gestiona el acceso y almacenamiento de información, incluyendo entidades Room, DAO, servicios Retrofit, DTO y repositorios.
* domain/: Contiene los modelos de dominio y casos de uso asociados a la lógica de negocio.
* ui/: Implementa las interfaces mediante Jetpack Compose, incluyendo pantallas, componentes reutilizables y ViewModels.
* util/: Agrupa herramientas auxiliares, validaciones y utilidades relacionadas con la aplicación.
* test/: Contiene las pruebas unitarias destinadas a verificar el comportamiento de los componentes de la aplicación.

---

### 6. Distribución de la Aplicación (APK)

Se incluye una versión firmada de la aplicación para facilitar su instalación y evaluación.

Los archivos se encuentran en el directorio apk_firmado/:
app-release.apk

Paquete instalable de la aplicación Android.

monitoreo_silos.jks

Almacén de claves utilizado para la firma de la aplicación.

---

### 7. Ejecución de Pruebas Unitarias

El proyecto incorpora pruebas unitarias orientadas a verificar el comportamiento de los ViewModels y repositorios, utilizando herramientas como JUnit 5, Kotest, MockK y Kotlinx Coroutines Test.

Para ejecutar la suite de pruebas desde la terminal, utilizar:

```text
./gradlew testDebugUnitTest
```
Este comando permite ejecutar las pruebas unitarias correspondientes a la variante de depuración del proyecto.

⸻

### 8. Requisitos de Ejecución

Para trabajar con el proyecto se requiere:

* Android Studio.
* JDK compatible con la configuración de Gradle.
* Android SDK con las herramientas correspondientes.
* Un emulador Android o dispositivo físico.
* Conectividad a Internet para acceder a los servicios externos.

Consideración sobre la conexión:

La dirección 10.0.2.2 corresponde al mecanismo de acceso del emulador Android al servidor local del equipo anfitrión. Para ejecutar el backend desde otro entorno, se deberá ajustar la dirección base de conexión.

⸻

### 9. Objetivo del Proyecto

Desarrollar una solución móvil que facilite el control de inventario de alimento en silos, mejorando la disponibilidad de información, la supervisión de recursos y la gestión de operaciones en empresas del sector agroalimentario.

⸻

Duoc UC | DSY1105 – Desarrollo de Aplicaciones Móviles | 2025
