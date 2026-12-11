# SoftGyro: giroscopio virtual para Android

**Activa el giroscopio en tu Android aunque tu dispositivo no lo tenga.** SoftGyro es un módulo de LSPosed que genera sensores virtuales a partir del acelerómetro y el magnetómetro, para que juegos, apps de realidad virtual y de realidad aumentada funcionen como si tuvieras un giroscopio físico.

[![Última versión](https://img.shields.io/github/v/release/monimoniq39-design/SoftGyro?include_prereleases&label=versi%C3%B3n)](https://github.com/monimoniq39-design/SoftGyro/releases)
[![Licencia](https://img.shields.io/badge/licencia-LGPL--3.0-blue)](LICENSE)
![Android](https://img.shields.io/badge/Android-10%20a%2016-green)

### [📥 Descargar la última versión APK (v0.4-BETA)](https://github.com/monimoniq39-design/SoftGyro/releases/tag/v0.4-BETA)

Compatible con **Android 10 a 16**. Android 17 tiene soporte experimental.

---

## ¿Qué es SoftGyro?

SoftGyro está basado en el proyecto clásico [VirtualSensor de frazew](https://github.com/frazew/VirtualSensor), reescrito y modernizado para dispositivos Android actuales. Usa los sensores físicos disponibles (acelerómetro y magnetómetro) para generar datos de sensores virtuales en tiempo real:

- **Giroscopio virtual:** `TYPE_GYROSCOPE`
- **Vector de rotación:** `TYPE_ROTATION_VECTOR`
- **Sensor de gravedad:** `TYPE_GRAVITY`
- **Aceleración lineal:** `TYPE_LINEAR_ACCELERATION`
- **Vector de rotación de juego:** `TYPE_GAME_ROTATION_VECTOR`

> Respeto total al proyecto original de frazew. VirtualSensor fue una gran solución para Android 4 y la realidad virtual de aquella época. SoftGyro busca llevar esa idea a los dispositivos Android modernos de 2026.

## Evolución: VirtualSensor vs. SoftGyro

| Característica | VirtualSensor (original) | SoftGyro (actual) |
|---|---|---|
| Compatibilidad | Android 4.0 a 6.0 | Android 10 a 16 + Android 17 experimental |
| Motor de inyección | Xposed Framework clásico | LSPosed / Zygisk |
| Arquitectura | 32 bits (`armeabi-v7a`) | 64 bits (`arm64-v8a`) |
| Velocidad de muestreo | Fija o limitada por el sistema | `SENSOR_DELAY_FASTEST` (0 ms), con predicción de Yaw |

---

## ¿Para qué sirve?

Si tu dispositivo no tiene giroscopio físico, SoftGyro intenta proporcionar uno virtual para habilitar funciones en apps y juegos que lo requieren:

- **Juegos de carreras:** Asphalt 9, Real Racing 3 y otros con control por inclinación.
- **Realidad virtual (VR):** apps con seguimiento de orientación, como YouTube 360° y VR Roller Coaster.
- **Realidad aumentada (AR):** Pokémon GO (modo RA), Forsaken AR y Google Play Services for AR.
- **Shooters con control giroscópico:** PUBG Mobile, Free Fire y otros con apuntado por movimiento.

> **Importante:** la compatibilidad depende de cómo cada app detecta y usa los sensores. Un giroscopio virtual calcula la rotación mediante software y no ofrece necesariamente la misma precisión que un sensor físico.

---

## Novedades (v0.3-BETA)

- **Buscador de actualizaciones integrado:** toca el botón *Buscar actualizaciones* en la pantalla principal para comprobar si hay una nueva versión y descargar el APK directamente en tu dispositivo.
- **Transparencia en los permisos:** los permisos de Internet y descarga se usan únicamente para conectarse con GitHub y obtener actualizaciones. SoftGyro no recopila datos personales.
- **Optimización de memoria y estabilidad:** mejoras en `SensorChange.java` y `XposedMod.java` para reducir posibles fugas de memoria al mover el dispositivo o cerrar juegos.
- **Soporte mejorado para Game Rotation Vector:** se optimizó el cálculo de inclinación mediante el acelerómetro.

---

## Requisitos

1. **Android 10 o superior** (API 29 en adelante), con soporte previsto hasta Android 16.
2. **Android 17 (API 37):** soporte experimental. Todavía está en pruebas y puede presentar incompatibilidades. Si lo pruebas, ¡cuéntanos cómo te fue!
3. **Acceso root:** mediante Magisk, KernelSU o KernelSU-Next.
4. **LSPosed** instalado y activo.
5. **Acelerómetro físico** que funcione correctamente.
6. **Magnetómetro físico:** la brújula debe funcionar correctamente.

## Limitaciones

- Está diseñado exclusivamente para dispositivos **sin giroscopio físico**.
- No funcionará correctamente si el dispositivo no tiene magnetómetro.
- Requiere que LSPosed pueda inyectar los hooks en el proceso de la app de destino.
- En Android 17, los cambios de seguridad y permisos pueden causar incompatibilidades con algunas apps, además de limitaciones propias de la adaptación de LSPosed a esa versión.

---

## Instalación y uso

> **Lee todos los pasos antes de reportar un fallo.**

### Paso 1. Instalar el APK

1. Descarga el APK desde la sección [Releases](https://github.com/monimoniq39-design/SoftGyro/releases).
2. Instálalo normalmente en tu dispositivo.
3. Abre la app al menos una vez para comprobar que la instalación se realizó correctamente.

### Paso 2. Activar el módulo en LSPosed

1. Abre LSPosed y entra en la pestaña **Módulos**.
2. Busca **SoftGyro** y activa el módulo.
3. Entra en **Alcance (Scope)** y selecciona las apps donde quieras usar el giroscopio virtual. Por ejemplo: YouTube, Pokémon GO, Asphalt 9, Forsaken AR o Sensor Test.

> **Importante:** si una app no está seleccionada en el alcance, LSPosed no aplicará los hooks de SoftGyro en ella.

### Paso 3. Reiniciar y limpiar el proceso

1. Reinicia el dispositivo (o haz un Soft Reboot si tu entorno LSPosed lo permite).
2. Una vez iniciado el sistema, ve a **Ajustes > Aplicaciones**.
3. Busca la app que quieres usar y toca **Forzar detención**.

### Paso 4. Calibración y prueba

1. Antes de abrir el juego o la app, mueve el dispositivo dibujando un **ocho en el aire** unas 3 o 4 veces para calibrar la brújula física.
2. Abre **Sensor Test** o el juego que quieras probar.
3. Comprueba que aparezca el sensor de giroscopio y que responda a los movimientos, tanto en vertical como en horizontal (Yaw).

---

## Configuración interna (v0.3-BETA)

SoftGyro procesa las lecturas de los sensores físicos con filtros matemáticos para reducir vibraciones y mejorar la respuesta horizontal.

| Parámetro | Valor actual | Función |
|---|---|---|
| `YAW_FILTER_ALPHA` | `0.6F` | Ajusta la respuesta horizontal (Yaw) para mejorar la velocidad de reacción. |
| `LOWPASS_ALPHA` | `0.35F` | Aplica un suavizado general a las lecturas de los sensores. |
| `MAX_GYRO_RATE` | `12.0F` | Limita los picos para evitar rotaciones bruscas durante movimientos repentinos. |
| Período de muestreo | `0` (FASTEST) | Solicita lecturas a la máxima velocidad que permite el hardware. |
| Zona muerta y predicción | Activas | Filtran pequeñas vibraciones en reposo y estiman el giro cuando la brújula tarda en responder. |

> **Recomendación:** no modifiques estos valores en el código fuente sin comprender cómo afectan al funcionamiento y la estabilidad del algoritmo.

## 📱 Instalación sin Root (usando Shizuku y LSPatch)

Si tu dispositivo no tiene acceso Root, puedes inyectar **SoftGyro** directamente en una aplicación específica utilizando **Shizuku** y **LSPatch**. Este método modifica únicamente la aplicación elegida, por lo que no altera el sistema ni conlleva riesgos para tu teléfono.

### Requisitos previos
1. Descargar e instalar **SoftGyro** (desde la sección *Releases* de este repositorio).
2. Descargar e instalar **Shizuku** (disponible en Google Play o GitHub).
3. Descargar e instalar **LSPatch** (desde su repositorio oficial en GitHub).

---

### Pasos de instalación

1. **Activa Shizuku:**
   * Abre la aplicación **Shizuku** e iníciala siguiendo sus instrucciones (puedes hacerlo mediante *Depuración inalámbrica* en Android 11+ o conectando el teléfono a una PC por ADB).
   * Verifica que en la pantalla principal aparezca el estado **"Shizuku se está ejecutando"**.

2. **Configura LSPatch:**
   * Abre **LSPatch** y concede el permiso de Shizuku cuando te lo solicite.
   * Asegúrate de que en la pestaña principal (*Inicio*) aparezca el servicio de Shizuku activo en verde.
   * Si es la primera vez que lo abres, selecciona una carpeta en tu almacenamiento interno donde se guardarán los archivos APK parcheados.

3. **Selecciona la aplicación a parchar:**
   * Ve a la pestaña **Gestionar** (el ícono cuadrado en la barra inferior).
   * Toca el botón **`+`** en la esquina inferior derecha.
   * Elige la aplicación que deseas modificar desde tu lista de apps instaladas o selecciona su archivo `.apk` desde el almacenamiento.

4. **Inyecta el módulo SoftGyro:**
   * En las opciones de parcheo, selecciona el modo **Local** (o *Integrado* si quieres que el módulo quede incrustado dentro del APK).
   * Toca en **Incrustar módulos** (*Embed modules*), busca **SoftGyro** en la lista y márcalo.
   * Presiona **Iniciar parcheo** y espera a que finalice el proceso.

5. **Instala la aplicación parcheada:**
   * Una vez terminado el parcheo, desinstala la aplicación original de tu teléfono (esto es obligatorio porque la firma digital cambia). *(Nota: haz una copia de tus datos o progreso antes de desinstalar).*
   * Toca el botón **Instalar** dentro de LSPatch (o busca el APK generado en la carpeta que elegiste) para instalar la versión modificada.
   * ¡Listo! Abre la aplicación y el giroscopio virtual ya estará funcionando en ella.

---

### ⚠️ Notas importantes para usuarios sin Root
* **Actualizaciones:** Las aplicaciones parcheadas no se pueden actualizar desde Google Play Store.
* **Inicio de sesión:** Algunos juegos pueden presentar fallos al iniciar sesión con cuentas de Google Play Juegos debido al cambio de firma del APK.
* **Apps protegidas:** Ciertos juegos en línea con sistemas anti-trampas pueden cerrarse al detectar que el APK fue modificado.

## Preguntas frecuentes (FAQ)

**¿Por qué el giroscopio marca 0 o se frena al sacudir el dispositivo?**
El acelerómetro mide tanto la gravedad como los movimientos lineales. Cuando detecta sacudidas fuertes, el algoritmo limita los picos (`12.0F`) o descarta lecturas inestables para que la cámara en juegos o apps de realidad virtual no se descontrole.

**No aparece el giroscopio en mi app. ¿Qué hago?**
Comprueba lo siguiente:

- ¿Activaste SoftGyro dentro de LSPosed?
- ¿Seleccionaste la app correspondiente en el alcance (Scope)?
- ¿Incluiste Google Play Services for AR si usas apps de realidad aumentada?
- ¿Reiniciaste el dispositivo y forzaste la detención de la app?
- ¿Verificaste con una app de diagnóstico que tu dispositivo tiene magnetómetro físico?

**¿Funciona en Android 17?**
El soporte es experimental. Es posible que funcione de forma similar a Android 16, pero aún se evalúan posibles incompatibilidades con los cambios de seguridad y permisos de las nuevas versiones. Si lo pruebas, ¡comparte tu experiencia!

**¿Funciona en iPhone (iOS)?**
No. SoftGyro está desarrollado exclusivamente para Android y depende de LSPosed y su sistema de inyección de código.

---

## Créditos

Proyecto original: [VirtualSensor](https://github.com/frazew/VirtualSensor) de **frazew**. Gracias por la idea y el código que hicieron posible SoftGyro.

## Licencia

SoftGyro se distribuye bajo la licencia **GNU Lesser General Public License v3.0 (LGPL-3.0)**, respetando los términos de la licencia del proyecto original de frazew. Consulta el archivo [LICENSE](LICENSE) para más información.
