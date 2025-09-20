package com.example.camaraconregistro

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class RegistroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Contenedor principal
        val frameLayout: FrameLayout = FrameLayout(this)

        // ScrollView con LinearLayout vertical para los registros
        val scrollView: ScrollView = ScrollView(this)
        val layout: LinearLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 100, 16, 16) // dejar espacio superior para el botón
        }
        scrollView.addView(layout)

        frameLayout.addView(scrollView)

        // Botón volver fijo en la parte superior
        val btnVolver: Button = Button(this).apply {
            text = "⬅ Volver"
            setOnClickListener { finish() }
            // LayoutParams para que quede arriba
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
                leftMargin = 16
            }
        }
        frameLayout.addView(btnVolver)

        val archivo: File = File(filesDir, "registro_fotos.txt")

        if (archivo.exists()) {
            // Leer las líneas y revertir el orden
            val lineas: List<String> = archivo.readLines().asReversed()
            var contador: Int = lineas.size

            lineas.forEach { linea: String ->
                val partes: List<String> = linea.split("|")

                val textInfo: TextView = TextView(this).apply {
                    text = "📌 Foto $contador\n" +
                            partes.joinToString(" | ") { it.trim() }
                    textSize = 16f
                    setPadding(0, 8, 0, 8)
                }
                layout.addView(textInfo)

                // Mostrar la foto
                val rutaFoto: String = partes.last().trim().removePrefix("Ruta: ")
                val fotoFile: File = File(rutaFoto)
                if (fotoFile.exists()) {
                    val imageView: ImageView = ImageView(this).apply {
                        val bitmap = BitmapFactory.decodeFile(fotoFile.absolutePath)
                        setImageBitmap(bitmap)
                        adjustViewBounds = true
                        maxHeight = 600
                        setPadding(0, 0, 0, 16)
                    }
                    layout.addView(imageView)
                }

                // Separador visual
                val separador: View = View(this).apply {
                    setBackgroundColor(0xFFCCCCCC.toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 2
                    ).apply { setMargins(0, 16, 0, 16) }
                }
                layout.addView(separador)

                contador--
            }
        } else {
            val textView: TextView = TextView(this).apply {
                text = "No hay registros todavía"
                textSize = 16f
                setPadding(0, 8, 0, 8)
            }
            layout.addView(textView)
        }

        setContentView(frameLayout)
    }
}
