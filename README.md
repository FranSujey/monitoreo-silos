```bash
cat << 'EOF' > README.md
# Monitoreo de Alimento en Silos - App Android

Proyecto correspondiente a la asignatura **DSY1105 · Desarrollo de Aplicaciones Móviles** (Duoc UC - Sede Melipilla).

## 👥 Integrantes
- **Alam Cueto**
- **Francesca Valencia**
- **Docente:** Fernando Sepúlveda

---

## 📱 Descripción del Proyecto
Aplicación móvil desarrollada para operarios, supervisores y jefaturas de empresas del sector agroalimentario. Permite monitorear el nivel de inventario en silos por granja, registrar cargas y consumos en tiempo real sincronizados con un microservicio REST, consultar condiciones meteorológicas en terreno y operar en zonas con conectividad limitada (Offline-First) mediante persistencia local.

---

## 🛠️ Stack Tecnológico
- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose / Material Design 3
- **Arquitectura:** MVVM (Model-View-ViewModel) + Clean Architecture (por capas)
- **Persistencia Local:** Room Database
- **Consumo de APIs:** Retrofit 2 + OkHttp (Microservicio propio + API externa Open-Meteo)
- **Pruebas Unitarias:** JUnit 5, Kotest, MockK y Kotlinx Coroutines Test (>80% de cobertura en lógica de negocio)
- **Mínimo SDK Soportado:** API 24 (Android 7.0)

---

## 🌐 Integración de Servicios (APIs)
1. **Microservicio Propio (Spring Boot 3.4.3 + H2):**
   - Operaciones CRUD completas (`GET`, `POST`, `PUT`, `DELETE`) sobre el recurso `/api/silos`.
   - Conectado desde el emulador Android mediante `http://10.0.2.2:8080/`.
   - Código fuente disponible en la rama [`backend`](https://github.com/FranSujey/monitoreo-silos/tree/backend) de este repositorio.
2. **API Externa de Clima (Open-Meteo):**
   - Consulta meteorológica desacoplada (`https://api.open-meteo.com/v1/forecast`) para visualizar temperatura y estado climático por granja sin interferir con el flujo de inventario.

---

## 🏗️ Estructura del Proyecto
- `app/src/main/`:
  - `data/`: Entidades de Room, DAOs, instancias Retrofit (`BackendRetrofitInstance`, `ClimaRetrofitInstance`), DTOs y Repositorios (`SiloRepository`).
  - `domain/`: Casos de uso y modelos de dominio.
  - `ui/`: ViewModels (`SiloViewModel`, `AuthViewModel`), Pantallas (Compose Screens) y Componentes reutilizables.
  - `util/`: Clases auxiliares, validaciones y gestores de red.
- `app/src/test/`: Suite de pruebas unitarias para ViewModels y Repositorios.
- `apk_firmado/`: Entregable de producción (`app-release.apk`) junto con su keystore de firma (`monitoreo_silos.jks`).

---

## 📦 APK Firmado
El archivo instalable firmado para distribución se encuentra dentro del repositorio en:
- **APK Release:** `apk_firmado/app-release.apk`
- **Llave de firma:** `apk_firmado/monitoreo_silos.jks` (configurada en `signingConfigs` de `app/build.gradle.kts`).

---

## 🧪 Ejecución de Pruebas Unitarias
Para verificar la cobertura de pruebas unitarias sobre ViewModels y Repositorios:
```bash
./gradlew testDebugUnitTest

```

---

## 🚀 Cómo ejecutar el proyecto

1. Clonar el repositorio y ubicarse en la rama principal del frontend:
```bash
git clone -b gamma [https://github.com/FranSujey/monitoreo-silos.git](https://github.com/FranSujey/monitoreo-silos.git)

```


2. Levantar el backend Spring Boot en puerto `8080` (disponible en la rama `backend` mediante `./mvnw spring-boot:run`).
3. Abrir el proyecto frontend en **Android Studio**, sincronizar Gradle y ejecutar en un emulador o dispositivo físico con API 24+.
EOF

echo "=== 1. Subiendo Frontend (rama gamma) ==="
git checkout -- .kotlin/ 2>/dev/null || true
git add README.md apk_firmado/ app/build.gradle.kts app/src/ gradle/libs.versions.toml
git commit -m "Feat: pruebas unitarias >80%, CRUD Spring Boot, API clima, APK firmado y README" || true
git push origin gamma

echo "=== 2. Subiendo Backend (rama backend) ==="
if [ -d "../monitoreo-silos-back" ]; then
(
cd ../monitoreo-silos-back
git add pom.xml src/
git commit -m "Feat: Spring Boot 3.4.3 con H2, CRUD REST y Swagger UI" || true
git push origin backend
)
elif [ -d "$HOME/Desktop/monitoreo-silos-back" ]; then
(
cd "$HOME/Desktop/monitoreo-silos-back"
git add pom.xml src/
git commit -m "Feat: Spring Boot 3.4.3 con H2, CRUD REST y Swagger UI" || true
git push origin backend
)
else
echo "No se encontró monitoreo-silos-back automáticamente; verifica su ruta."
fi

echo "=== Proceso finalizado ==="

```

Al terminar, revisa en GitHub (`[https://github.com/FranSujey/monitoreo-silos](https://github.com/FranSujey/monitoreo-silos)`) que tanto la rama `gamma` como la rama `backend` muestren el último commit recién subido.

```
