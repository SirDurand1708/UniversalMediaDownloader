# ✦ OmniVault Desktop — Universal Media Hub for Windows PC

<p align="center">
  <img src="assets/omnivault_artwork.jpg" width="100%" style="max-height: 400px; object-fit: cover; border-radius: 12px;" alt="OmniVault Desktop Artwork">
  <br><br>
  <img src="assets/icon.png" width="96" height="96" alt="OmniVault Logo">
  <br>
  <b>Descargador, conversor y gestor multimedia local para Windows 10/11 (64-bit)</b>
  <br>
  <i>Disponible en versión portátil (.zip) e instalador guiado (.exe)</i>
</p>

> **Aplicación de escritorio de alto rendimiento para descarga, conversión, recorte y gestión multimedia local en Windows.**  
> Construida en Python (`CustomTkinter`) con `yt-dlp`, `FFmpeg`, aceleración multihilo con `aria2c`, normalización de audio EBU R128, transcriptor de subtítulos con IA, Mini-HUD flotante Picture-in-Picture y monitoreo de creadores.

---

## 📦 Versiones Disponibles

| Versión | Formato | Plataforma | ¿Requiere Instalación? | Ideal para |
| :--- | :--- | :--- | :--- | :--- |
| **Portátil para PC** | `.zip` | Windows 10/11 (64-bit) | ❌ **No**. Descomprimir y usar | Llevar en USB o usar sin permisos de administrador. |
| **Instalador para PC** | `.exe` | Windows 10/11 (64-bit) | ✔️ **Sí** (Asistente guiado) | Acceso directo en Escritorio, Menú Inicio y desinstalador. |

Cada release en GitHub incluye también `SHA256SUMS.txt` para verificar la integridad de los binarios.

---

## 💻 Funcionalidades Principales

### 1. 📥 Descargas Individuales y Detección Inteligente
- Compatible con más de 1000 plataformas (**YouTube, TikTok, SoundCloud, Instagram, Facebook, Twitter/X, Twitch**, etc.).
- **Smart Auto-Paste:** Detecta enlaces copiados al portapapeles para analizarlos con un clic.
- **Separación de carpetas:** Audios en `Música\OmniVault Audios` y videos en `Videos\OmniVault Videos`.

### 2. ⚡ Acelerador Multihilo (`aria2c`)
- Descargas concurrentes de alta velocidad integradas.
- Instalación/activación de `aria2c` con verificación SHA-256 desde Ajustes.

### 3. ✂️ Recorte de Audio y Video (*Trim & Clip*)
- Descarga solo el fragmento deseado especificando tiempo de inicio y fin mediante `FFmpeg`.

### 4. 🔊 Normalización de Volumen (EBU R128)
- Calibración de audio a **-14 LUFS** para evitar cambios bruscos de volumen entre pistas.

### 5. 📝 Transcriptor de Subtítulos (.SRT y .TXT)
- Extrae el audio y genera subtítulos sincronizados `.srt` y resúmenes `.txt` en múltiples idiomas.

### 6. 🪟 Mini-HUD Flotante Picture-in-Picture
- Barra flotante siempre visible (*always-on-top*) para supervisar descargas y controlar el reproductor ligero.

### 7. 🔄 Conversor Multimedia Local Offline
- Convierte archivos locales entre `MP4`, `MKV`, `MP3`, `WAV`, `FLAC` y `M4A` sin subir datos a internet.

### 8. 🔔 Monitoreo de Canales y Creadores
- Seguimiento automático de canales y descargas de nuevos contenidos.

---

## 🎨 Paleta de Diseño: *Obsidian & Titanium*

- **Negro Obsidiana (`#0F1012`):** Base oscura para reducir fatiga visual.
- **Grafito Oscuro (`#1A1D22`):** Tarjetas estructuradas con bordes titanio.
- **Temas configurables:** 5 colores de acento aplicables desde Ajustes.

---

## 🏗️ Estructura del Repositorio

```text
UniversalMediaDownloader/
├── app.py                      # Interfaz gráfica principal y controlador
├── main.py                     # Punto de entrada estándar de Python
├── downloader.py               # Motor de descarga (yt-dlp, FFmpeg y Aria2c)
├── converter.py                # Conversor multimedia local
├── transcriber.py              # Transcripción de voz a subtítulos (.SRT)
├── mini_hud.py                 # Mini-widget flotante Picture-in-Picture
├── audio_player.py             # Reproductor nativo de audio ligero
├── queue_manager.py            # Gestor de cola multihilo
├── history_manager.py          # Registro atómico de descargas
├── config_manager.py           # Preferencias del usuario
├── updater.py                  # Actualizador automático de escritorio
├── single_instance.py          # Control de instancia única
├── build_exe.py                # Compilación a ejecutable autónomo (PyInstaller)
├── package_release.py          # Empaquetador oficial (Portable .zip + Setup .exe)
├── installer.iss               # Script de Inno Setup Compiler
├── run_tests.py                # Suite de pruebas unitarias
├── tests/                      # Pruebas automatizadas
├── check_system.py             # Diagnóstico del entorno y dependencias
├── iniciar.bat                 # Lanzador de Windows sin terminal
├── iniciar_consola.bat         # Lanzador con terminal de depuración
├── compilar.bat                # Compilador a binario autónomo
├── empaquetar.bat              # Generador de paquetes de release
└── .github/workflows/          # CI/CD en GitHub Actions (Windows)
    ├── desktop-ci.yml          # Validación de sintaxis y pruebas Python
    ├── release.yml             # Compila y publica Setup + Portable + SHA256SUMS
    └── bump_version.yml        # Bump automático de versión
```

---

## ▶️ Cómo Ejecutar y Probar

### Modo Ventana Limpia (Sin Terminal)
Haz doble clic en:
```text
iniciar.bat
```

### Modo Terminal
```powershell
py main.py
```

### Pruebas Unitarias
```powershell
py run_tests.py
```

---

## 📦 Cómo Generar y Publicar Releases

### Empaquetado Local
Haz doble clic en `empaquetar.bat` o ejecuta `py package_release.py`. Los artefactos quedan en `dist\Releases\`:
- `OmniVault-vX.Y.Z-Windows-x64-Setup.exe`
- `OmniVault-vX.Y.Z-Windows-x64-Portable.zip`
- `SHA256SUMS.txt`

### Publicación Automatizada en GitHub
Al subir un tag de versión (`git tag vX.Y.Z && git push origin vX.Y.Z`), GitHub Actions ejecuta las pruebas, compila ambos paquetes de Windows y publica el Release oficial con sus sumas SHA-256.

---

## 🛡️ Seguridad y Privacidad
- **Cero telemetría y sin publicidad.**
- **Código abierto y transparente.**
- **Verificación SHA-256** para binarios descargados y releases publicados.
- **Tus contraseñas nunca se solicitan ni se almacenan.**
