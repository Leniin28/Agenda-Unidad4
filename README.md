# Unidad 4 — Agenda de contactos

[Reporte de la Unidad 4 con evidencias (PDF)](docs/Reporte-Unidad4.pdf)

[Leer la guía para exponer y ver cómo se conectó Firebase](GUIA.md)

Proyecto Android con Kotlin, Jetpack Compose y Firebase. Abre esta carpeta en Android Studio y elige el módulo app. Usa JDK 21 y Android SDK 35. El equipo original incluye app/google-services.json. Para otro equipo, descarga la configuración Android de mx.edu.agenda.unidad4 desde Agenda-Unidad4 y ponla en app/. El archivo está excluido de Git.

La interfaz y el acceso a datos están en app/src/main/java/mx/edu/agenda/unidad4/MainActivity.kt.
El proveedor es correo y contraseña. Usa una cuenta exclusiva de práctica. Los documentos de tasks incluyen userId y tipo = agendaU4 por compatibilidad con las reglas existentes. Una app anterior que lea todas las tareas del usuario puede mostrar esos documentos.

Para ver el certificado local usa gradlew.bat signingReport. La huella de este equipo ya se registró en Firebase. Falta validar App Check. La prueba de Crashlytics cierra la app intencionadamente y requiere volver a abrirla.
