package com.example.camaraconregistro

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.camaraconregistro.databinding.ActivityMainBinding
import com.google.android.gms.location.LocationServices
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var imageCapture: ImageCapture? = null
    private var photoCounter = 0

    // 🚨 Solicitud de permisos
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val cameraGranted = permissions[Manifest.permission.CAMERA] == true
            val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (cameraGranted) {
                startCamera()
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            }

            if (!locationGranted) {
                Toast.makeText(this, "Permiso de ubicación denegado. Ubicación no disponible.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pedir permisos
        requestPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        // Botón tomar foto
        binding.btnTomarFoto.setOnClickListener { takePhoto() }

        // Botón ver registros
        binding.btnVerRegistro.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }
    }

    private fun startCamera() {
        try {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
            cameraProviderFuture.addListener({
                val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }

                imageCapture = ImageCapture.Builder().build()
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
                } catch (exc: Exception) {
                    Toast.makeText(this, "Error al iniciar cámara: ${exc.message}", Toast.LENGTH_SHORT).show()
                }

            }, ContextCompat.getMainExecutor(this))
        } catch (e: Exception) {
            Toast.makeText(this, "Cámara no disponible en este dispositivo.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: run {
            Toast.makeText(this, "Cámara no lista", Toast.LENGTH_SHORT).show()
            return
        }

        // Nombre de archivo único
        val sdfFile = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val fileName = "Foto_${sdfFile.format(Date())}.jpg"
        val photoFile = File(getExternalFilesDir(null), fileName)

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Toast.makeText(baseContext, "Error al capturar foto: ${exc.message}", Toast.LENGTH_SHORT).show()
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    photoCounter++
                    val fechaHora = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                    // Obtener ubicación si hay permiso
                    var ubicacion = "No disponible"
                    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this@MainActivity)
                    if (ActivityCompat.checkSelfPermission(this@MainActivity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        ActivityCompat.checkSelfPermission(this@MainActivity, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                            if (location != null) {
                                ubicacion = "Lat: ${location.latitude}, Lon: ${location.longitude}"
                            }
                            guardarRegistro(fechaHora, ubicacion, photoCounter, photoFile.absolutePath)
                        }.addOnFailureListener {
                            guardarRegistro(fechaHora, ubicacion, photoCounter, photoFile.absolutePath)
                        }
                    } else {
                        guardarRegistro(fechaHora, ubicacion, photoCounter, photoFile.absolutePath)
                    }

                    Toast.makeText(baseContext, "Foto $photoCounter guardada", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun guardarRegistro(fechaHora: String, ubicacion: String, numero: Int, rutaFoto: String) {
        val registro = "Foto $numero | Fecha: $fechaHora | Lugar: $ubicacion | Ruta: $rutaFoto\n"
        val archivo = File(filesDir, "registro_fotos.txt")
        FileOutputStream(archivo, true).bufferedWriter().use { writer ->
            writer.write(registro)
        }
    }
}
