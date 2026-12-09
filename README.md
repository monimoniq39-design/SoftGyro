# SoftGyro - Giroscopio Virtual para Android

"📥 Descargar la última versión APK (v0.4-BETA)" (https://github.com/monimoniq39-design/SoftGyro/releases/tag/v0.3-BETA)

Giroscopio virtual para Android 10 a 16 en dispositivos que no cuentan con un giroscopio físico. Android 17 cuenta con soporte experimental.

SoftGyro es un módulo de LSPosed basado en el proyecto clásico "VirtualSensor de frazew" (https://github.com/frazew/VirtualSensor), reescrito y modernizado para dispositivos Android actuales. Utiliza los sensores físicos disponibles (acelerómetro y magnetómetro) para generar datos de sensores virtuales en tiempo real:

- Giroscopio virtual: "TYPE_GYROSCOPE".
- Vector de rotación: "TYPE_ROTATION_VECTOR".
- Sensor de gravedad: "TYPE_GRAVITY".
- Aceleración lineal: "TYPE_LINEAR_ACCELERATION".
- Vector de rotación de juego: "TYPE_GAME_ROTATION_VECTOR".

««Respeto total al proyecto original de frazew. VirtualSensor fue una gran solución para Android 4 y la realidad virtual de aquella época. SoftGyro busca llevar esa idea a los dispositivos Android modernos de 2026».»

---

Evolución: VirtualSensor vs. SoftGyro

Característica| VirtualSensor (Original)| SoftGyro (Actual)
Compatibilidad| Android 4.0 a 6.0| Android 10 a 16 + Android 17 experimental
Motor de inyección| Xposed Framework clásico| LSPosed / Zygisk
Arquitectura| 32 bits ("armeabi-v7a")| 64 bits ("arm64-v8a")
Velocidad de muestreo| Fija o limitada por el sistema| "SENSOR_DELAY_FASTEST" (0 ms), con predicción de Yaw

---

Novedades de la versión v0.3-BETA

- Buscador de actualizaciones integrado: Ya no necesitás ingresar manualmente a GitHub para comprobar si hay novedades. Tocá el botón «Buscar actualizaciones» en la pantalla principal para comprobar si existe una nueva versión y descargar el APK directamente en tu dispositivo.
- Transparencia en los permisos: Se agregaron permisos de Internet y descarga, utilizados exclusivamente para conectarse con GitHub y obtener actualizaciones. SoftGyro no recopila datos personales.
- Optimización de memoria y estabilidad: Se realizaron mejoras en el código interno de "SensorChange.java" y "XposedMod.java" para reducir posibles fugas de memoria al mover el dispositivo o cerrar juegos.
- Soporte mejorado para Game Rotation Vector: Se optimizó el cálculo de inclinación mediante el acelerómetro.

---

¿Qué hace SoftGyro?

Si tu dispositivo no tiene un giroscopio físico, SoftGyro intenta proporcionar un sensor virtual para habilitar funciones en aplicaciones y juegos que requieren este componente.

Algunos ejemplos de uso:

- Juegos de carreras: Asphalt 9, Real Racing 3 y otros títulos con controles de dirección por inclinación.
- Realidad virtual (VR): Aplicaciones con seguimiento de orientación, como YouTube 360° y VR Roller Coaster.
- Realidad aumentada (AR): Pokémon GO (modo RA), Forsaken AR y Google Play Services for AR.
- Shooters con control giroscópico: PUBG Mobile, Free Fire y otros juegos compatibles con el apuntado por movimiento.

«Importante: La compatibilidad depende de cómo cada aplicación detecta y utiliza los sensores. Un giroscopio virtual calcula la rotación mediante software y no ofrece necesariamente la misma precisión que un sensor físico.»

---

Requisitos

1. Android 10 o superior: API 29 en adelante, con soporte previsto hasta Android 16.
2. Android 17 (API 37): soporte experimental. Todavía está en pruebas y puede presentar incompatibilidades. Si lo probás, ¡contanos cómo te fue!
3. Acceso root: mediante Magisk, KernelSU o KernelSU-Next.
4. LSPosed: instalado y activo.
5. Acelerómetro físico: debe funcionar correctamente.
6. Magnetómetro físico: la brújula debe funcionar correctamente.

Limitaciones

- Está diseñado exclusivamente para dispositivos que no cuentan con un giroscopio físico.
- No funcionará correctamente si el dispositivo carece de magnetómetro.
- Requiere que LSPosed pueda inyectar los hooks en el proceso de la aplicación de destino.
- En Android 17, los cambios de seguridad y permisos pueden generar incompatibilidades con algunas aplicaciones. También puede haber limitaciones relacionadas con la adaptación de LSPosed a esta versión.

---

Instalación y uso

LEÉ TODOS LOS PASOS ANTES DE REPORTAR UN FALLO.

Paso 1. Instalar el APK

1. Descargá el APK desde la sección "Releases" (https://github.com/monimoniq39-design/SoftGyro/releases).
2. Instalalo normalmente en tu dispositivo.
3. Abrí la aplicación al menos una vez para comprobar que la instalación se realizó correctamente.

Paso 2. Activar el módulo en LSPosed

1. Abrí LSPosed y entrá en la pestaña Módulos.

2. Buscá SoftGyro y activá el módulo.

3. Entrá en Alcance (Scope) y seleccioná las aplicaciones en las que querés utilizar el giroscopio virtual.
   
   Por ejemplo: YouTube, Pokémon GO, Asphalt 9, Forsaken AR o Sensor Test.

«IMPORTANTE: Si una aplicación no está seleccionada en el alcance, LSPosed no aplicará los hooks de SoftGyro en ella.»

Paso 3. Reiniciar y limpiar el proceso

1. Reiniciá el dispositivo (o realizá un Soft Reboot si tu entorno LSPosed lo permite).
2. Una vez iniciado el sistema, entrá en Ajustes > Aplicaciones.
3. Buscá la aplicación que querés utilizar y seleccioná Forzar detención.

Paso 4. Calibración y prueba

1. Antes de abrir el juego o la aplicación, mové el dispositivo dibujando un ocho en el aire unas 3 o 4 veces para calibrar la brújula física.
2. Abrí Sensor Test o el juego que quieras probar.
3. Comprobá si aparece el sensor de giroscopio y si responde a los movimientos del dispositivo, tanto en vertical como en horizontal (Yaw).

---

Configuración interna (v0.3-BETA)

SoftGyro procesa las lecturas de los sensores físicos mediante filtros matemáticos para reducir las vibraciones y mejorar la respuesta horizontal.

Parámetro| Valor actual| Función
"YAW_FILTER_ALPHA"| "0.6F"| Ajusta la respuesta horizontal (Yaw) para mejorar la velocidad de reacción.
"LOWPASS_ALPHA"| "0.35F"| Aplica un suavizado general a las lecturas de los sensores.
"MAX_GYRO_RATE"| "12.0F"| Limita los picos para evitar rotaciones bruscas durante movimientos repentinos.
Período de muestreo| "0" (FASTEST)| Solicita lecturas a la máxima velocidad que permite el hardware.
Zona muerta y predicción| Activas| Filtran pequeñas vibraciones en reposo y estiman el giro cuando la brújula tarda en responder.

«Recomendación: No modifiques estos valores en el código fuente sin comprender cómo afectan al funcionamiento y la estabilidad del algoritmo.»

---

Preguntas frecuentes (FAQ)

¿Por qué el giroscopio marca 0 o se frena al sacudir el dispositivo?

El acelerómetro mide tanto la gravedad como los movimientos lineales. Cuando detecta sacudidas fuertes, el algoritmo limita los picos ("12.0F") o descarta lecturas inestables para evitar que la orientación de la cámara en juegos o aplicaciones de realidad virtual se descontrole.

No aparece el giroscopio en mi aplicación. ¿Qué hago?

Comprobá los siguientes puntos:

- ¿Activaste SoftGyro dentro de LSPosed?
- ¿Seleccionaste la aplicación correspondiente en el alcance (Scope)?
- ¿Incluiste Google Play Services for AR si estás utilizando aplicaciones de realidad aumentada?
- ¿Reiniciaste el dispositivo y forzaste la detención de la aplicación?
- ¿Comprobaste con una aplicación de diagnóstico que tu dispositivo tiene un magnetómetro físico?

¿Funciona en Android 17?

El soporte es experimental. Es posible que funcione de manera similar a Android 16, pero todavía se están evaluando posibles incompatibilidades con los cambios de seguridad y permisos de las nuevas versiones de Android.

Si lo probás en Android 17, ¡compartí tu experiencia!

¿Funciona en iPhone (iOS)?

No. SoftGyro está desarrollado exclusivamente para Android y depende de LSPosed y de su sistema de inyección de código.

---

Licencia

SoftGyro se distribuye bajo la licencia GNU Lesser General Public License v3.0 (LGPL-3.0), respetando los términos de la licencia del proyecto original de frazew.

Consultá el archivo "LICENSE" para obtener más información sobre los términos de distribución y uso.
