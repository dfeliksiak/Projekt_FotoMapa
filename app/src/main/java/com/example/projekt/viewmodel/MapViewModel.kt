package com.example.projekt.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import com.example.projekt.model.PhotoPin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.osmdroid.util.GeoPoint

class MapViewModel : ViewModel() {

    private val _pins = MutableStateFlow<List<PhotoPin>>(emptyList())
    val pins: StateFlow<List<PhotoPin>> = _pins.asStateFlow()

    // Przechowuje aktualnie klikniętą pinezkę (null oznacza brak kliknięcia)
    private val _selectedPin = MutableStateFlow<PhotoPin?>(null)
    val selectedPin: StateFlow<PhotoPin?> = _selectedPin.asStateFlow()

    fun addPin(location: GeoPoint, photo: Bitmap?) {
        val newPin = PhotoPin(location = location, photo = photo)
        _pins.value = _pins.value + newPin
    }

    // Funkcje do obsługi klikania w pinezkę
    fun selectPin(pin: PhotoPin) {
        _selectedPin.value = pin
    }

    fun clearSelectedPin() {
        _selectedPin.value = null
    }
}