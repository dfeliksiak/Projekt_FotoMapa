package com.example.projekt

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.preference.PreferenceManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projekt.viewmodel.MapViewModel
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(viewModel: MapViewModel = viewModel()) {
    val context = LocalContext.current
    val pins by viewModel.pins.collectAsState()
    val selectedPin by viewModel.selectedPin.collectAsState()

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var tempPhoto by remember { mutableStateOf<Bitmap?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val currentGeoPoint = GeoPoint(location.latitude, location.longitude)
                    viewModel.addPin(currentGeoPoint, tempPhoto)
                    Toast.makeText(context, "Zapisano pinezkę ze zdjęciem!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Brak GPS. Spróbuj ponownie.", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            Toast.makeText(context, "Brak uprawnień do lokalizacji!", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            tempPhoto = bitmap
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Brak uprawnień do aparatu!", Toast.LENGTH_SHORT).show()
        }
    }

    Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(imageVector = Icons.Default.AddAPhoto, contentDescription = "Zrób zdjęcie")
            }
        }
    ) { paddingValues ->
        // MAPA
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(15.0)
                    controller.setCenter(GeoPoint(53.123, 18.001))
                }
            },
            update = { mapView ->
                mapView.overlays.clear()

                pins.forEach { pin ->
                    val marker = Marker(mapView)
                    marker.position = pin.location
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    marker.title = if (pin.photo != null) "Zdjęcie zrobione!" else "Moja lokalizacja"


                    marker.setOnMarkerClickListener { _, _ ->
                        viewModel.selectPin(pin) // Zapisujemy którą pinezkę kliknięto
                        true // Zwracamy true, żeby mapa wiedziała, że obsłużyliśmy kliknięcie
                    }

                    mapView.overlays.add(marker)
                }
                mapView.invalidate()
            },
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        )


        if (selectedPin != null) {
            AlertDialog(
                onDismissRequest = { viewModel.clearSelectedPin() },
                title = { Text(text = "Szczegóły punktu") },
                text = {
                    Column {
                        Text(text = "Szerokość: ${selectedPin!!.location.latitude}")
                        Text(text = "Długość: ${selectedPin!!.location.longitude}")
                        Spacer(modifier = Modifier.height(8.dp))


                        selectedPin!!.photo?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Zrobione zdjęcie",
                                modifier = Modifier.fillMaxWidth().height(200.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val shareText = "Hej! Zobacz moje zdjęcie! Zrobiłem je tutaj: http://maps.google.com/?q=${selectedPin!!.location.latitude},${selectedPin!!.location.longitude}"


                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_TEXT, shareText)

                                selectedPin!!.photo?.let { bitmap ->
                                    try {

                                        val cachePath = java.io.File(context.cacheDir, "images")
                                        cachePath.mkdirs()


                                        val file = java.io.File(cachePath, "shared_image.jpg")
                                        val stream = java.io.FileOutputStream(file)
                                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                                        stream.close()


                                        val imageUri = androidx.core.content.FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.provider",
                                            file
                                        )


                                        putExtra(Intent.EXTRA_STREAM, imageUri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            }

                            val shareIntent = Intent.createChooser(sendIntent, "Wyślij przez...")
                            context.startActivity(shareIntent)
                        }
                    ) {
                        Text("Udostępnij (E-mail/SMS)")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.clearSelectedPin() }) {
                        Text("Zamknij")
                    }
                }
            )
        }
    }
}