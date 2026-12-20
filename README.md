# Tecnicom QR

**Lector y generador de códigos QR y barras para Android**

Aplicación Android nativa, gratuita y sin publicidad, desarrollada en Kotlin. Diseñada para escanear, generar y administrar códigos QR y códigos de barras de manera sencilla, rápida y privada.

## Características

### Lectura de códigos
- Escaneo mediante la cámara del dispositivo.
- Lectura de códigos QR y formatos de barras compatibles.
- Detección automática del contenido.
- Copiar y compartir resultados.
- Apertura de enlaces mediante confirmación del usuario.

### Generación de códigos
- QR para enlaces web y texto.
- QR para información de contacto, Wi-Fi y otros contenidos.
- Generación de códigos de barras EAN-13, EAN-8 y Code 128.
- Validación de datos según el formato.
- Guardar y compartir imágenes generadas.

### Historial
- Registro local de códigos escaneados y generados.
- Consulta de registros anteriores.
- Administración y eliminación del historial.

## Privacidad

Tecnicom QR está diseñada para funcionar sin publicidad, sin cuentas y sin servicios externos obligatorios.

La lectura y generación de códigos se realizan localmente. El uso de funciones que abren páginas externas puede requerir conexión a internet.

## Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| Plataforma | Android |
| Interfaz | Jetpack Compose |
| Cámara | CameraX |
| Códigos QR y barras | ZXing |
| Compilación | Gradle |
| Automatización | GitHub Actions |

## Instalación

1. Acceder a la sección Releases.
2. Descargar el APK correspondiente.
3. Abrir el archivo en Android.
4. Autorizar la instalación desde esa fuente cuando Android lo solicite.
5. Instalar y ejecutar Tecnicom QR.

## Compilación

El proyecto utiliza GitHub Actions para generar el APK sin necesidad de instalar Android Studio en un computador local.

1. Abrir la pestaña Actions.
2. Seleccionar el workflow Android APK.
3. Ejecutar Run workflow.
4. Esperar el resultado.
5. Descargar el artefacto APK generado.

## Versiones

**1.0.0 — Versión inicial**

Base del proyecto Android con funciones de lectura y generación. La disponibilidad definitiva de cada función queda sujeta a la compilación y las pruebas de funcionamiento.

## Desarrollo

**Tecnicom**

Repositorio: https://github.com/m4570r2/tecnicom-qr-android

## Aviso

La aplicación es un proyecto independiente y no está afiliada a TeaCapps. Su diseño y código son propios.

La generación de un código de barras técnicamente válido no implica el registro comercial de su identificador ante GS1.
