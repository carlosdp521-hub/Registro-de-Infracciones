# Registro de Infracciones Comerciales

Aplicación Android desarrollada en Kotlin y Jetpack Compose para registrar infracciones comerciales de la Municipalidad de Pelotillehue. Los registros se almacenan localmente en SQLite.

## Requisitos
- Android Studio compatible con Android Gradle Plugin 9.4.0.
- JDK 17.
- Android SDK 37.
- Android 7.0 (API 24) o superior.

## Funcionalidades
- Crear, consultar, editar y eliminar registros.
- Asignación automática de folio.
- Persistencia local SQLite.
- ContentProvider no exportado para mantener los datos aislados de otras aplicaciones.

## Estructura
- `app/src/main/java/.../MainActivity.kt`: interfaz Jetpack Compose.
- `data/DatabaseHelper.kt`: persistencia SQLite y CRUD.
- `provider/InfraccionContentProvider.kt`: proveedor de contenido.
- `model/Infraccion.kt`: modelo de datos.

## Compilar
Abre el repositorio en Android Studio, permite sincronizar Gradle y ejecuta la configuración `app`. También puedes compilar con una instalación local de Gradle mediante `gradle :app:assembleDebug`.

## Seguridad y privacidad
- Las copias de seguridad automáticas de Android están deshabilitadas.
- El ContentProvider usa `exported=false`.
- No almacenes datos reales de inspectores o comercios en capturas, datos de demostración o repositorios públicos.
- SQLite no cifra por sí misma los datos. Para información personal real, evalúa cifrado en reposo, control de acceso y políticas de retención.
- El RUT del inspector se valida mediante el dígito verificador chileno módulo 11.
- El formulario limita la longitud de los campos para ajustarse al modelo de datos.

## Estado de validación
Los cambios se publican en una rama de revisión. La compilación Gradle y las pruebas en dispositivo deben ejecutarse antes de considerar esta versión lista para producción.


## Pruebas automatizadas

La clase `RutValidatorTest` cubre RUT válidos con y sin formato, dígitos verificadores incorrectos y entradas malformadas. El workflow de GitHub Actions ejecuta las pruebas unitarias y compila el APK de depuración.

