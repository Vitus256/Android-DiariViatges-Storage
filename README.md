# Diari de Viatges — Android

Aplicació Android desenvolupada amb Kotlin, Jetpack Compose i arquitectura MVVM.

## Funcionalitats
- Formulari de nova ruta amb validació.
- Dificultat mitjançant `FilterChip`, selector de data, `Switch` i notes.
- Postal/crònica de viatge.
- Històric persistent en JSON a `filesDir/diari_viatges.json`.
- Exportació `.txt` mitjançant Storage Access Framework (`CreateDocument`).
- Compartició amb `Intent.ACTION_SEND`.

## Arquitectura MVVM
- **Model:** `RouteEntry` i `Difficulty` representen les dades de domini.
- **View:** `FormScreen`, `PostalScreen` i `HistoryScreen` només dibuixen la interfície i transmeten accions.
- **ViewModel:** `TravelDiaryViewModel` manté un `MutableStateFlow` privat i exposa `StateFlow` amb `asStateFlow()`. Les actualitzacions es fan amb `copy()`.
- **Persistència:** `RouteStorage` llegeix i escriu la llista en JSON.

## Emmagatzematge intern i extern
**Intern (`filesDir`):** el fitxer JSON és privat de l'aplicació, no necessita permisos i altres aplicacions no hi accedeixen normalment. Android elimina aquestes dades quan es desinstal·la l'aplicació.

**Extern (Storage Access Framework):** `CreateDocument` obre el selector del sistema i l'usuari decideix on desar el fitxer `.txt`. El fitxer queda sota el control de l'usuari i, si es desa a Documents o Descàrregues, normalment continua existint després de desinstal·lar l'aplicació.

## Conceptes utilitzats
- `OutlinedTextField`: camps de text amb suport per errors.
- `FilterChip`: selecció d'una opció de dificultat.
- `DatePickerDialog`: selecció de la data amb el diàleg natiu d'Android.
- `Switch`: valor booleà per indicar si el viatge és en solitari.
- `StateFlow` i `MutableStateFlow`: estat reactiu entre ViewModel i Compose.
- `copy()`: actualització immutable de l'estat.
- JSON (`org.json`): serialització manual de les rutes.
- `ActivityResultContracts.CreateDocument`: creació d'un document en una ubicació triada per l'usuari.
- `Intent.ACTION_SEND`: compartir el text amb altres aplicacions.

## Captures de pantalla
Afegeix aquí captures reals de l'emulador:
- `docs/form-screen.png`
- `docs/postal-screen.png`

## Obrir el projecte
1. Descomprimeix el projecte.
2. Obre la carpeta `Android-DiariViatges-Storage` a Android Studio.
3. Espera que Gradle acabi la sincronització.
4. Executa l'app en un emulador o dispositiu Android (API 26 o superior).

## GitHub
Crea un repositori públic anomenat `Android-DiariViatges-Storage` i puja aquest projecte. Exemple de commits:
1. `Initial project setup with Jetpack Compose`
2. `Add RouteEntry model and MVVM ViewModel`
3. `Build route form with validation`
4. `Add postal screen and navigation`
5. `Persist route history as JSON`
6. `Add SAF export and sharing`
7. `Document architecture and storage in README`
