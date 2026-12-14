package mx.edu.agenda.unidad4

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.android.gms.tasks.Tasks
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.TimeUnit

class PruebaAgenda {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    fun foto(nombre: String) {
        ui.waitForIdle()
        Thread.sleep(700)
        val imagen = ui.onRoot().captureToImage().asAndroidBitmap()
        ui.activity.openFileOutput(nombre + ".png", 0).use {
            imagen.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
    fun pulsa(texto: String) { ui.onNodeWithText(texto).performScrollTo().performClick() }
    fun espera(texto: String) {
        ui.waitUntil(45000) { ui.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }
    fun escribe(i:Int, dato:String) {
        ui.onAllNodes(hasSetTextAction())[i].performScrollTo().performTextReplacement(dato)
    }
    @Test fun prueba() {
        // Solo se ejecuta con autorización explícita y una cuenta exclusiva de práctica.
        val args = InstrumentationRegistry.getArguments()
        if (args.getString("practica") != "si") return
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            foto("inicio")
            pulsa("Crear cuenta")
            foto("registro")
            escribe(0, args.getString("correo")!!)
            escribe(1, args.getString("clave")!!)
            pulsa("Registrarme")
            Thread.sleep(7000)
            foto("respuesta")
        }
        espera("Nuevo contacto")
        check(auth.currentUser!!.email == args.getString("correo"))
        val consulta = FirebaseFirestore.getInstance().collection("tasks")
            .whereEqualTo("userId",auth.uid).whereEqualTo("tipo","agendaU4")
        fun leer() = Tasks.await(consulta.get(Source.SERVER), 35, TimeUnit.SECONDS).documents
        if (leer().isEmpty()) {
            pulsa("Nuevo contacto")
            listOf("Ana","López","5550102030","ana@example.com","Taller Sol","Jalisco","Guadalajara","Calle Luna 12","44100").forEachIndexed { i, s -> escribe(i,s) }
            ui.onNodeWithText("Nombre (obligatorio)").performScrollTo()
            foto("alta")
            pulsa("Guardar")
        }
        espera("Editar")
        foto("lista")
        val antes = leer().single()
        check(antes.getString("Correo electrónico") == "ana@example.com")
        pulsa("Editar")
        escribe(2,"5550102040")
        ui.onNodeWithText("Nombre (obligatorio)").performScrollTo()
        foto("editar")
        pulsa("Guardar")
        espera("Editar")
        val despues = leer().single()
        check(antes.id == despues.id && despues.getString("Teléfono") == "5550102040")
        foto("cambio")
        pulsa("Eliminar")
        ui.waitForIdle()
        Thread.sleep(500)
        ui.waitForIdle()
        ui.onNodeWithText("Cancelar").assertIsDisplayed()
        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot().let { bitmap ->
            ui.activity.openFileOutput("dialogo.png",0).use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        }
        ui.onNodeWithText("Cancelar").performClick()
        pulsa("Cerrar sesión")
        espera("Entrar")
        escribe(0,args.getString("correo")!!)
        escribe(1,args.getString("clave")!!)
        pulsa("Entrar")
        espera("Editar")
        Log.i("AgendaPrueba","Inicio, alta, lectura, edición y reingreso correctos")
    }

}
