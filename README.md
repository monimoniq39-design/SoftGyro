# SoftGyro - Giroscopio Virtual para Android

**[Descarga Aquí la Última Versión APK (v0.3-BETA)](https://github.com/monimoniq39-design/SoftGyro/releases/tag/v0.3-BETA)**

Giroscopio virtual para **Android 10 a 16** en dispositivos sin giroscopio físico. **Android 17 con soporte experimental.**

**SoftGyro** es un módulo de LSPosed basado en el proyecto clásico *VirtualSensor* de frazew, reescrito y modernizado para dispositivos Android actuales. Utiliza los sensores físicos disponibles (acelerómetro y magnetómetro) para generar datos de sensores virtuales en tiempo real:

* Giroscopio virtual (`TYPE_GYROSCOPE`).
* Vector de rotación (`TYPE_ROTATION_VECTOR`).
* Sensor de gravedad (`TYPE_GRAVITY`).
* Aceleración lineal (`TYPE_LINEAR_ACCELERATION`).
* Vector de rotación de juego (`TYPE_GAME_ROTATION_VECTOR`).

> «Respeto total al proyecto original de frazew. VirtualSensor fue una gran solución para Android 4 y la realidad virtual de aquella época. SoftGyro busca llevar esa idea a los dispositivos Android modernos de 2026.»

---

## Evolución: VirtualSensor vs. SoftGyro

| Característica | VirtualSensor (Proyecto Original) | SoftGyro (Actual) |
| :--- | :--- | :--- |
| **Compatibilidad Android** | Android 4.0 a 6.0 (KitKat - Marshmallow) | Android 10 a 16 (API 29+) + Android 17 experimental |
| **Motor de Inyección** | Xposed Framework clásico (global) | LSPosed / Zygisk (aislado por aplicación) |
| **Arquitectura** | 32 bits (`armeabi-v7a`) | 64 bits moderno (`arm64-v8a`) |
| **Velocidad de Muestreo** | Fija / limitada por el sistema antiguo | `SENSOR_DELAY_FASTEST` (`0` ms) con predicción de Yaw |

---

## Novedades v0.3-BETA

* **Buscador de actualizaciones integrado:** Ya no tenés que ingresar manualmente a 【entity-GitHub¦canonical_name=GitHub】 para ver si hay novedades. Tocá el botón **"Buscar actualizaciones"** en la pantalla principal para revisar si hay una versión nueva y descargar el APK directo en tu teléfono.
* **Transparencia en permisos:** Se agregaron permisos de internet y descarga usados exclusivamente para conectarse con 【entity-GitHub¦canonical_name=GitHub】 y bajar las actualizaciones (sin recopilar ningún dato personal).
* **Optimización de memoria y estabilidad:** Limpieza de código interno en `SensorChange.java` y `XposedMod.java` para evitar fugas de memoria al sacudir el dispositivo o cerrar juegos.
* **Soporte mejorado para Game Rotation Vector:** Optimización en el cálculo de inclinación usando el acelerómetro.

---

## ¿Qué hace SoftGyro?

Si tu dispositivo **no** tiene giroscopio físico, SoftGyro proporciona un sensor virtual para habilitar funciones en aplicaciones y juegos que exigen este componente:

* **Juegos de carreras:** Asphalt 9, Real Racing 3 y títulos con dirección por inclinación.
* **Realidad virtual (VR):** Aplicaciones con seguimiento de orientación como YouTube 360° y VR Roller Coaster.
* **Realidad aumentada (AR):** 【entity-Pokémon GO¦canonical_name=Pokémon GO】 (modo RA), Forsaken AR y Google Play Services for AR.
* **Shooters con control giroscópico:** 【entity-PUBG Mobile¦canonical_name=PUBG Mobile】, 【entity-Free Fire¦canonical_name=Free Fire】 y juegos compatibles con apuntado por movimiento.

> **Importante:** La compatibilidad depende de cómo cada aplicación detecta los sensores. Un giroscopio virtual calcula la rotación mediante software y no ofrece la misma precisión que un chip físico.

---

## Requisitos

1. **Android 10 o superior** (API 29+ hasta Android 16).
2. **Android 17 (API 37): soporte experimental.** Quizás funcione, todavía está en pruebas. Si lo probás en Android 17, reportá cómo te fue.
3. **Acceso Root** mediante 【entity-Magisk¦canonical_name=Magisk】, KernelSU o KernelSU-Next.
4. **LSPosed** instalado y activo.
5. **Acelerómetro físico** funcional.
6. **Magnetómetro físico** (brújula) funcional.

### Limitaciones
* Diseñado exclusivamente para dispositivos sin giroscopio físico.
* No funcionará si el teléfono carece de magnetómetro (brújula).
* Requiere que LSPosed pueda inyectar *hooks* en el proceso de la aplicación destino.
* En Android 17, Google cambió permisos de red local y seguridad. Es posible que algunos juegos necesiten permisos extra o que LSPosed todavía no esté 100% adaptado.

---

## Instalación y Uso

**LEÉ TODOS LOS PASOS ANTES DE REPORTAR UN FALLO.**

### Paso 1. Instalar el APK
1. Descargá el APK desde la sección [Releases](https://github.com/monimoniq39-design/SoftGyro/releases/tag/v0.3-BETA).
2. Instalalo normalmente en tu dispositivo.
3. Abrí la aplicación al menos una vez para verificar la instalación.

### Paso 2. Activar el módulo en LSPosed
1. Abrí **LSPosed** y entrá en la pestaña **Módulos**.
2. Buscá y activá **SoftGyro**.
3. Entrá en **Alcance (Scope)** y seleccioná las aplicaciones donde querés usar el giroscopio (por ejemplo: *YouTube, 【entity-Pokémon GO¦canonical_name=Pokémon GO】, Asphalt 9, Forsaken AR, Sensor Test*).

> **IMPORTANTE:** Si una aplicación no está marcada en el alcance, LSPosed no aplicará los *hooks* de SoftGyro en ella.

### Paso 3. Reiniciar y limpiar caché de proceso
1. Reiniciá el dispositivo (o hacé un *Soft Reboot* si tu entorno LSPosed lo soporta).
2. Después de iniciar, andá a **Ajustes > Aplicaciones**, buscá la app que vas a usar y tocá **Forzar detención**.

### Paso 4. Calibración y prueba
1. Antes de abrir el juego o app, mové el teléfono dibujando un **8 en el aire** unas 3 o 4 veces para calibrar la brújula física.
2. Abrí **Sensor Test** (o tu juego) y comprobá que aparece el sensor de giroscopio respondiendo tanto en vertical como en horizontal (Yaw).

---

## Configuración Interna (Actualizado a v0.3-BETA)

SoftGyro procesa las lecturas físicas mediante filtros matemáticos para evitar temblores y mejorar la respuesta horizontal:

| Parámetro | Valor Actual | Función |
| :--- | :--- | :--- |
| `YAW_FILTER_ALPHA` | `0.6F` | Acelera la respuesta izquierda-derecha (Yaw) sin frenar el movimiento. |
| `LOWPASS_ALPHA` | `0.35F` | Suavizado general de las lecturas del sensor. |
| `MAX_GYRO_RATE` | `12.0F` | Recorte de picos para evitar giros bruscos al sacudir el teléfono. |
| **Período de muestreo** | `0` (`FASTEST`) | Extrae datos a la máxima velocidad que permite el hardware. |
| **Zona muerta y Predicción** | Activas | Filtra micro-vibraciones en reposo y predice el giro si la brújula tarda en responder. |

> **Recomendación:** No modifiques estos valores en el código fuente sin comprender cómo afectan a la estabilidad del algoritmo.

---

## Preguntas Frecuentes

**¿Por qué el giroscopio marca 0 o se frena al sacudir el teléfono?**
El acelerómetro mide tanto la gravedad como los movimientos lineales bruscos. Cuando detecta sacudidas fuertes, el algoritmo recorta los picos (`12.0F`) o descarta lecturas inestables para evitar que la cámara en juegos o VR se descontrole.

**No aparece el giroscopio en mi aplicación**
Verificá esta lista:
* ¿Activaste SoftGyro dentro de LSPosed?
* ¿Marcaste la aplicación específica (y *Google Play Services for AR* si usás RA) en el **Alcance (Scope)**?
* ¿Reiniciaste el teléfono y forzaste la detención de la app?
* ¿Confirmaste con una app de diagnóstico que tu teléfono tiene **brújula/magnetómetro** físico?

**¿Funciona en Android 17?**
Quizás. En Android 17 el soporte es experimental. Puede que ande igual que en Android 16, pero como Google cambió cosas de seguridad y permisos, todavía está en pruebas. Si lo probás, contanos.

**¿Funciona en iPhone (iOS)?**
No. SoftGyro está desarrollado exclusivamente para Android y depende de la arquitectura de LSPosed.

---

## Licencia

Distribuido bajo la licencia **GNU Lesser General Public License v3.0 (LGPL-3.0)**, respetando los términos del proyecto original de *frazew*. Consulta el archivo `LICENSE` para más detalles.
