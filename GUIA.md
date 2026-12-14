# Agenda U4 · Guía para exponer

## Cómo explicarla en un minuto

> Hice una agenda en Kotlin y usé Jetpack Compose para dibujar las pantallas. Cuando inicio sesión con mi correo y contraseña, Firebase me identifica con un código único llamado UID. Al guardar un contacto, la app incluye mi UID en el registro y lo envía a Cloud Firestore. La agenda escucha los cambios de mis contactos y actualiza la pantalla automáticamente. Si corrijo un teléfono, cambia el dato en el mismo registro. También puedo eliminar un contacto o cerrar sesión.

## Cómo mostrarla en clase

Abre la carpeta **AgendaU4** en Android Studio. Selecciona el módulo **app**, el emulador **Medium_Phone** y pulsa **Run**. Si la cuenta de prueba sigue abierta, entrarás directamente a la agenda.

1. **Entra en la agenda.** Si ves la [pantalla de acceso](docs/capturas/inicio.png), inicia sesión o pulsa [Crear cuenta](docs/capturas/registro.png). Usa una cuenta exclusiva para la práctica y una contraseña de al menos seis caracteres.
2. **Crea un contacto.** Pulsa **Nuevo contacto**. El nombre es obligatorio. Completa los demás campos con datos ficticios y pulsa **Guardar**.
3. **Consulta el registro.** Muestra la tarjeta en la agenda. En la consola de Firebase, abre **Agenda-Unidad4 → Firestore → Datos → tasks**. Busca el documento por su contenido. Compara su campo `userId` con el UID de la cuenta en **Authentication → Usuarios**.
4. **Edita un dato.** Selecciona **Editar**, cambia el teléfono y guarda. Muestra que el identificador del documento sigue igual.
5. **Muestra el aviso de borrado.** Pulsa **Eliminar** y luego **Cancelar** para conservar el ejemplo. Si confirmas, se borra el documento de Firestore.
6. **Cierra la sesión al final.** La app vuelve a la pantalla de acceso. Para volver a entrar necesitarás las credenciales de esa cuenta. Si usas la sesión de demostración y no tienes la contraseña, crea una cuenta propia para las siguientes pruebas.

### Ejemplo de la prueba

| Campo | Valor |
| --- | --- |
| Nombre y apellido | Ana López |
| Teléfono | 5550102030, luego 5550102040 |
| Correo electrónico | ana@example.com |
| Empresa | Taller Sol |
| Estado y ciudad | Jalisco, Guadalajara |
| Dirección y código postal | Calle Luna 12, 44100 |

**Interfaz actual sin iconos**

[Nuevo contacto](docs/capturas/formulario-simple.png) · [Mis contactos](docs/capturas/lista-simple.png)

**Capturas de la prueba anterior con iconos**

[Alta](docs/capturas/alta.png) · [Consulta](docs/capturas/lista.png) · [Edición](docs/capturas/editar.png) · [Resultado](docs/capturas/cambio.png) · [Aviso de borrado](docs/capturas/aviso.png)

## Cómo se conectó a Firebase

1. **Registrar la app.** Se reutilizó el proyecto de Firebase **Agenda-Unidad4** (antes **FireBase-Lenin**, ID `fir-lenin-d7958`) y se registró una app Android nueva con el paquete `mx.edu.agenda.unidad4`. Ese valor coincide con `applicationId` en [app/build.gradle](app/build.gradle).
2. **Agregar la configuración.** Se descargó `google-services.json` y se colocó en la carpeta `app/`. El complemento Google Services lee ese archivo al compilar para identificar el proyecto de Firebase. El archivo está en el proyecto local y se excluyó del ZIP para GitHub.
3. **Agregar las bibliotecas.** En [app/build.gradle](app/build.gradle) se añadió Firebase BoM 33.9.0 para coordinar las versiones de Authentication, Firestore, App Check y Crashlytics. También se agregó el complemento de Crashlytics.
4. **Iniciar Firebase.** En [MainActivity.kt](app/src/main/java/mx/edu/agenda/unidad4/MainActivity.kt), la función `onCreate` llama a `FirebaseApp.initializeApp(this)`. Después prepara App Check y consulta si ya hay una sesión abierta.
5. **Habilitar el acceso.** El proveedor de correo y contraseña ya estaba activo en Firebase Authentication. La función `Acceso` usa `createUserWithEmailAndPassword` para registrar y `signInWithEmailAndPassword` para entrar. Al salir se llama a `signOut()`.

## Qué parte del código enseñar

Abre [MainActivity.kt](app/src/main/java/mx/edu/agenda/unidad4/MainActivity.kt). Busca con **Ctrl + F** las funciones `Acceso`, `Agenda`, `Formulario` y `Confirmar`. En ese orden puedes explicar quién entra, cómo ve sus contactos, cómo captura los datos y cómo confirma una acción.

### Cómo sabe la app qué contactos mostrar

Cada contacto es un documento de Firestore. Además de los nueve campos del formulario, la app guarda `userId`, que indica a quién pertenece, y `tipo`, que identifica los registros de esta agenda. En `Agenda` se aplican estos dos filtros.

```kotlin
coleccion.whereEqualTo("userId", uid).whereEqualTo("tipo", "agendaU4")
```

La colección se llama `tasks` porque las reglas existentes de Firestore permiten trabajar allí con `userId`. Las reglas del servidor controlan el acceso. El filtro `tipo` separa los contactos en esta pantalla. Otra app que consulte todas las tareas de la misma cuenta podría mostrarlos también. Por eso conviene usar datos ficticios y una cuenta exclusiva.

### Qué significa CRUD

| Acción | Código | Qué sucede |
| --- | --- | --- |
| Crear | `doc.set(registro)` | Guarda los datos en un documento nuevo. |
| Leer | `addSnapshotListener` | Recibe la lista y avisa cuando hay cambios. |
| Actualizar | `doc.update(registro)` | Modifica el documento que seleccionaste. |
| Borrar | `doc.reference.delete()` | Elimina el documento después de confirmar. |

La agenda usa **Cloud Firestore**. Si te preguntan por **Realtime Database**, es otro servicio de Firebase. Los contactos de esta app se guardan en Firestore.

## Huella digital, App Check y Crashlytics

**SHA-256.** La huella identifica el certificado con el que se firmó la app de prueba. Se obtuvo con el siguiente comando desde la carpeta del proyecto y se registró en la configuración de la app Android en Firebase.

```powershell
.\gradlew.bat signingReport
```

**App Check.** Authentication identifica al usuario. App Check ayuda a verificar la app que envía la solicitud. El código inicia el proveedor Play Integrity, pero la solicitud del token devolvió un error 403. Queda pendiente registrar y validar el proveedor en la consola. La huella por sí sola no completa ese paso. Consulta la [guía oficial de Play Integrity](https://firebase.google.com/docs/app-check/android/play-integrity-provider?hl=es-419).

**Crashlytics.** Guarda informes cuando la app falla. Para mostrar la prueba ya realizada puedes abrir la captura de abajo. Si quieres repetirla, pulsa **Probar Crashlytics → Provocar fallo**. La app se cerrará a propósito. Ábrela de nuevo con internet y busca **Test Crash - Agenda U4** en el [panel de Firebase](https://console.firebase.google.com/project/fir-lenin-d7958/crashlytics/app/android:mx.edu.agenda.unidad4/issues?hl=es-419).

[Ver el aviso antes del fallo](docs/capturas/fallo.png)

![Evento Test Crash - Agenda U4 registrado en Crashlytics](docs/capturas/detalle.png)

## Qué se comprobó y qué falta para entregar

- Se probaron el registro, el inicio y cierre de sesión, la creación, la consulta y la edición. El servidor devolvió el teléfono actualizado en el mismo documento.
- Se comprobó el aviso de eliminación y se canceló para conservar el ejemplo. El borrado definitivo quedó sin probar.
- Se registró la huella SHA-256 y se verificó el evento en Crashlytics. Falta validar App Check.
- La consigna pide un proyecto Firebase nuevo y una captura previa. Para esta práctica se reutilizó **Agenda-Unidad4**. La app Android sí es nueva.
- Para la entrega falta publicar el código en GitHub y completar la portada del PDF con el nombre, el grupo y la URL del repositorio.

