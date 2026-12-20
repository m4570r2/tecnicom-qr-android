# Tecnicom QR — Android 1.0.0 (base inicial)

Aplicación Android nativa en Kotlin, sin SDK de anuncios, sin cuentas ni permiso INTERNET.

## Funciones implementadas
- Escaneo QR y barras con cámara usando ZXing Android Embedded.
- Lectura de códigos desde una imagen de galería (un código por imagen).
- Generación de QR, Code 128, EAN-13, EAN-8, UPC-A, Code 39, ITF, PDF417, Data Matrix y Aztec (sujeto a restricciones de cada formato).
- Guardar PNG en galería y compartir el texto leído.
- Historial local de hasta 200 registros y borrado total.

## Compilar sin instalar nada en Windows
1. Crear repositorio `m4570r2/tecnicom-qr-android` en GitHub.
2. Subir el **contenido** de este ZIP a la raíz del repositorio, conservando `.github/workflows/android.yml`.
3. Abrir GitHub > Actions > Android APK > Run workflow.
4. Al terminar, descargar el artefacto `Tecnicom-QR-debug-APK`.
5. Para crear release, crear y subir un tag `v1.0.0` (o desde GitHub Manager si permite tags). El workflow publica el APK debug como release de prueba.

## Limitaciones y próximos pasos
Este es el **código fuente inicial**, no un APK ya compilado o probado en dispositivo. Falta verificar el build en GitHub Actions, probar cámara y galería en dispositivos reales, y completar funciones avanzadas como CSV, favoritos, Wi-Fi/contactos guiados, escaneo continuo y firma de APK release. No afirmar paridad funcional con TeaCapps todavía.

## Privacidad
No incluye permisos de Internet ni SDK de publicidad. El historial queda en preferencias locales de la app. Dependencias: Camera/escáner ZXing Android Embedded y ZXing Core.
