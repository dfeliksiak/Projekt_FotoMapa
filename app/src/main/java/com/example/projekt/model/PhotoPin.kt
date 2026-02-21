package com.example.projekt.model

import android.graphics.Bitmap
import org.osmdroid.util.GeoPoint
import java.util.UUID
data class PhotoPin(
    val id: String = UUID.randomUUID().toString(),
    val location: GeoPoint,
    val photo: Bitmap? = null
)