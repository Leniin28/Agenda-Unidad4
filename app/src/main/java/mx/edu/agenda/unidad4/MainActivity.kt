package mx.edu.agenda.unidad4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.MetadataChanges

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance()
        )
        enableEdgeToEdge()
        setContent {
            val auth = FirebaseAuth.getInstance()
            var usuario by remember { mutableStateOf(auth.currentUser) }
            val colores = lightColorScheme(primary = Color(0xFF006C63),
                background = Color.White, onBackground = Color(0xFF162F39))
            MaterialTheme(colorScheme = colores) {
                Surface(Modifier.fillMaxSize(), color = colores.background) {
                    Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal = 22.dp)) {
                        val actual = usuario
                        if (actual == null) Acceso(auth) { usuario = auth.currentUser }
                        else Agenda(actual.uid, actual.email.orEmpty()) {
                            auth.signOut()
                            usuario = null
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Encabezado(titulo: String) {
    Text(titulo, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
}

@Composable
fun Acceso(auth: FirebaseAuth, entrar: () -> Unit) {
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var registro by rememberSaveable { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var ocupado by remember { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Encabezado(if (registro) "Crear cuenta" else "Mis contactos")
        Text(if (registro) "Usa un correo exclusivo para la práctica." else "Inicia sesión para abrir tu agenda.")
        OutlinedTextField(correo, { correo = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        OutlinedTextField(clave, { clave = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Contraseña") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation())
        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.error)
        Button(onClick = {
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() || clave.length < 6) {
                mensaje = "Escribe un correo válido y una contraseña de al menos 6 caracteres."
            } else {
                ocupado = true
                val tarea = if (registro) auth.createUserWithEmailAndPassword(correo.trim(), clave)
                    else auth.signInWithEmailAndPassword(correo.trim(), clave)
                tarea.addOnCompleteListener {
                    ocupado = false
                    if (it.isSuccessful) entrar()
                    else mensaje = when ((it.exception as? com.google.firebase.auth.FirebaseAuthException)?.errorCode) {
                        "ERROR_EMAIL_ALREADY_IN_USE" -> "Este correo ya tiene cuenta. Inicia sesión."
                        "ERROR_OPERATION_NOT_ALLOWED" -> "Activa Correo/contraseña en Firebase Authentication."
                        else -> "Revisa los datos y la conexión a internet. Intenta de nuevo."
                    }
                }
            }
        }, Modifier.fillMaxWidth().height(50.dp), enabled = !ocupado) {
            Text(if (ocupado) "Conectando…" else if (registro) "Registrarme" else "Entrar")
        }
        TextButton({ registro = !registro; mensaje = "" }, Modifier.fillMaxWidth(), enabled = !ocupado) {
            Text(if (registro) "Ya tengo cuenta" else "Crear cuenta")
        }
    }
}

val campos = listOf("Nombre", "Apellido", "Teléfono", "Correo electrónico", "Empresa",
    "Estado", "Ciudad", "Dirección", "Código Postal")

@Composable
fun Agenda(uid: String, correo: String, salir: () -> Unit) {
    val coleccion = remember { FirebaseFirestore.getInstance().collection("tasks") }
    var contactos by remember { mutableStateOf(listOf<DocumentSnapshot>()) }
    var mensaje by remember { mutableStateOf("Consultando…") }
    var editar by remember { mutableStateOf<DocumentSnapshot?>(null) }
    var formulario by remember { mutableStateOf(false) }
    var borrar by remember { mutableStateOf<DocumentSnapshot?>(null) }
    var fallo by remember { mutableStateOf(false) }

    // La consulta usa la misma clave de propietario que las reglas de Firestore.
    DisposableEffect(uid) {
        val escucha = coleccion.whereEqualTo("userId", uid).whereEqualTo("tipo", "agendaU4")
            .addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
                mensaje = if (error != null) "No se pudo consultar Firestore. Revisa los permisos."
                    else if (resultado?.metadata?.isFromCache == true) "Esperando conexión…" else ""
                contactos = resultado?.documents.orEmpty().sortedBy { it.getString("Nombre") }
            }
        onDispose { escucha.remove() }
    }
    if (formulario) {
        Formulario(editar, cancelar = { formulario = false }) { datos, error ->
            val doc = editar?.reference ?: coleccion.document()
            val registro = datos + mapOf("userId" to uid, "tipo" to "agendaU4")
            val tarea = if (editar == null) doc.set(registro) else doc.update(registro)
            tarea.addOnSuccessListener { formulario = false }
                .addOnFailureListener { error("No se pudo guardar. Revisa la conexión y los permisos.") }
        }
        return
    }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Encabezado("Mis contactos")
        Text(correo)
        Button({ editar = null; formulario = true }, Modifier.fillMaxWidth().height(48.dp)) {
            Text("Nuevo contacto")
        }
        if (mensaje.isNotBlank()) Text(mensaje)
        else if (contactos.isEmpty()) Text("Tu agenda está vacía. Agrega tu primer contacto.")
        contactos.forEach { doc ->
            HorizontalDivider()
            val nombre = listOf("Nombre", "Apellido").joinToString(" ") { doc.getString(it).orEmpty() }.trim()
            Text(nombre, style = MaterialTheme.typography.titleMedium)
            campos.drop(2).forEach { campo ->
                val valor = doc.getString(campo).orEmpty()
                if (valor.isNotBlank()) Text("$campo: $valor")
            }
            Row {
                TextButton({ editar = doc; formulario = true }) { Text("Editar") }
                TextButton({ borrar = doc }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            }
        }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(salir) { Text("Cerrar sesión") }
            TextButton({ fallo = true }) { Text("Probar Crashlytics") }
        }
    }
    borrar?.let { doc ->
        Confirmar("¿Eliminar a " + doc.getString("Nombre") + "?", "Se borrará de Firestore.", "Eliminar",
            { borrar = null }) {
            borrar = null
            doc.reference.delete().addOnFailureListener { mensaje = "No se pudo eliminar el contacto." }
        }
    }
    if (fallo) Confirmar("Prueba de Crashlytics", "La app se cerrará. Ábrela otra vez para enviar el informe.",
        "Provocar fallo", { fallo = false }) { throw RuntimeException("Test Crash - Agenda U4") }
}

@Composable
fun Confirmar(titulo: String, aviso: String, accion: String, cancelar: () -> Unit, aceptar: () -> Unit) {
    AlertDialog(onDismissRequest = cancelar, title = { Text(titulo) }, text = { Text(aviso) },
        confirmButton = { TextButton(aceptar) { Text(accion) } },
        dismissButton = { TextButton(cancelar) { Text("Cancelar") } })
}

@Composable
fun Formulario(doc: DocumentSnapshot?, cancelar: () -> Unit,
               guardar: (Map<String, String>, (String) -> Unit) -> Unit) {
    val datos = remember { campos.map { doc?.getString(it).orEmpty() }.toMutableStateList() }
    var mensaje by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler { cancelar() }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Encabezado(if (doc == null) "Nuevo contacto" else "Editar contacto")
        campos.forEachIndexed { i, campo ->
            OutlinedTextField(datos[i], { datos[i] = it }, Modifier.fillMaxWidth(),
                label = { Text(if (i == 0) "Nombre (obligatorio)" else campo) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = when (i) {
                    2 -> KeyboardType.Phone
                    3 -> KeyboardType.Email
                    8 -> KeyboardType.Number
                    else -> KeyboardType.Text
                }))
        }
        if (mensaje.isNotEmpty()) Text(mensaje, color = MaterialTheme.colorScheme.error)
        Button({
            if (datos[0].isBlank()) mensaje = "Escribe el nombre."
            else {
                enviando = true
                guardar(campos.zip(datos.map { it.trim() }).toMap()) { mensaje = it; enviando = false }
            }
        }, Modifier.fillMaxWidth().height(48.dp), enabled = !enviando) {
            Text(if (enviando) "Guardando…" else "Guardar")
        }
        TextButton(cancelar, Modifier.fillMaxWidth()) { Text("Volver") }
    }
}
