# Projekt Semestralny: FotoMapa

## Opis aplikacji
FotoMapa to mobilna aplikacja stworzona na system Android przy użyciu nowoczesnego frameworka UI **Jetpack Compose** oraz architektury **ViewModel**.

Głównym zadaniem aplikacji jest umożliwienie użytkownikowi zrobienia zdjęcia, a następnie przypisanie go do dokładnej lokalizacji geograficznej (za pomocą modułu GPS). 
Aplikacja wyświetla interaktywną mapę (wykorzystującą OpenStreetMap), na której umieszczane są pinezki w miejscach wykonania fotografii. 
Po kliknięciu w pinezkę użytkownik może podejrzeć zrobione zdjęcie i udostępnić je wraz z linkiem do lokalizacji za pomocą zewnętrznych komunikatorów (np. Messenger, SMS, E-mail).

Aplikacja poprawnie obsługuje systemowe uprawnienia (Permissions) podczas działania (Runtime) dla aparatu oraz lokalizacji.

---

## Lista użytych sensorów i modułów
Zgodnie z wymaganiami projektu, aplikacja wykorzystuje 3 główne moduły urządzenia:
1. **Lokalizacja (GPS / FusedLocationProviderClient)** - do pobierania dokładnych współrzędnych geograficznych w momencie robienia zdjęcia.
2. **Aparat fotograficzny (Camera / TakePicturePreview)** - do rejestrowania obrazu przez użytkownika.
3. **Udostępnianie / Systemowy Intent (E-mail, SMS, Messenger)** - wykorzystanie `Intent.ACTION_SEND` oraz `FileProvider` do bezpiecznego przekazania zrobionego zdjęcia wraz z wygenerowanym tekstem i linkiem na zewnątrz aplikacji.
                                                                                                                    
---
## Zrzuty ekranu

![img.png](img.png))
*Podgląd pinezki*

![img_1.png](img_1.png)
*systemowe menu udostępniania (E-mail/SMS).*

*Wysyłanie Lokalizacji i zdjęcia mailem*
![img_2.png](img_2.png)

---

## Instrukcja uruchomienia

### Wymagania systemowe:
* **Minimalna wersja systemu:** Android 8.0 (API 26) lub nowszy.
* Włączony moduł GPS / Usługi lokalizacyjne w urządzeniu.

### Sposób 1: Instalacja z pliku APK (Testy)
1. Pobierz plik `FotoMapa_Projekt.apk` na urządzenie z systemem Android.
2. Uruchom plik i zezwól na "Instalację z nieznanych źródeł" jeśli system o to poprosi.
3. Otwórz aplikację, nadaj wymagane uprawnienia (Aparat, Lokalizacja) po kliknięciu głównego przycisku.

### Sposób 2: Uruchomienie ze źródeł (Android Studio)
1. Sklonuj repozytorium na swój komputer.
2. Otwórz projekt w środowisku **Android Studio** (zalecana najnowsza wersja Iguana/Jellyfish).
3. Poczekaj na zakończenie synchronizacji plików Gradle.
4. Podłącz urządzenie fizyczne z włączonym "Debugowaniem USB" lub uruchom Emulator (z włączoną lokalizacją w ustawieniach *Extended Controls*).
5. Kliknij przycisk **Run 'app'** (Shift + F10).