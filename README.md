# SoftGyro - Giroscopio Virtual para Android

Descarga Aquí Última Versión APK: https://github.com/monimoniq39-design/SoftGyro/releases/tag/v02BETA

Giroscopio virtual para Android 10+ en dispositivos sin giroscopio físico.

SoftGyro es un módulo de LSPosed basado en el proyecto clásico VirtualSensor de frazew, reescrito y modernizado para dispositivos Android actuales.

Utiliza los sensores físicos disponibles (acelerómetro y magnetómetro) para generar datos de sensores virtuales, incluyendo:

- Giroscopio virtual.
- Vector de rotación.
- Sensor de gravedad.
- Aceleración lineal.

«Respeto total al proyecto original de frazew. VirtualSensor fue una gran solución para Android 4 y la realidad virtual de aquella época. SoftGyro busca llevar esa idea a los dispositivos Android modernos de 2026.»

¿Qué hace SoftGyro?

Si tu dispositivo NO tiene giroscopio físico, SoftGyro intenta proporcionar un sensor virtual para mejorar la compatibilidad con aplicaciones y juegos que necesitan este componente.

Entre sus posibles usos se encuentran:

- Juegos de carreras: Asphalt 9, Real Racing 3 y otros juegos que permiten controlar la dirección inclinando el dispositivo.
- Realidad virtual (VR): aplicaciones compatibles con seguimiento de orientación, como YouTube 360° y VR Roller Coaster.
- Realidad aumentada (AR): aplicaciones como Pokémon GO con funciones de RA, Forsaken AR y Just a Line.
- Juegos compatibles con controles giroscópicos: PUBG Mobile, Free Fire y otros títulos que admiten este tipo de entrada.

Importante: La compatibilidad depende de cómo cada aplicación detecta y utiliza los sensores. Un giroscopio virtual no ofrece la misma precisión que uno físico.

Requisitos

1. Android 10 o superior (API 29+).
2. Acceso root mediante Magisk o KernelSU-Next.
3. LSPosed instalado, funcionando y activado.
4. Acelerómetro físico.
5. Magnetómetro físico (brújula).

Limitaciones:

- SoftGyro está diseñado para dispositivos sin giroscopio físico.
- No funciona correctamente si faltan los sensores físicos necesarios.
- Necesita que LSPosed pueda aplicar sus hooks a las aplicaciones seleccionadas.

Instalación

LEÉ TODOS LOS PASOS ANTES DE INFORMAR QUE NO FUNCIONA.

Paso 1. Instalar el APK

1. Descargá el APK desde la sección Releases.
2. Instalalo normalmente.
3. Abrí la aplicación para comprobar que se instala correctamente.

Paso 2. Activar el módulo en LSPosed

1. Abrí LSPosed.
2. Entrá en la sección Módulos.
3. Buscá SoftGyro.
4. Activá el módulo.
5. Entrá en Alcance (Scope).
6. Seleccioná las aplicaciones en las que querés utilizar el giroscopio virtual.

Por ejemplo:

- YouTube.
- Pokémon GO.
- Asphalt 9.
- Forsaken AR.

IMPORTANTE: Si una aplicación no está seleccionada en el alcance, LSPosed no aplicará los hooks de SoftGyro a esa aplicación.

Paso 3. Reiniciar el dispositivo

Después de activar el módulo, reiniciá el dispositivo.

También podés utilizar un reinicio rápido (Soft Reboot), siempre que tu configuración de LSPosed lo admita correctamente.

Este paso permite que los cambios se apliquen a los procesos correspondientes.

Paso 4. Forzar la detención de las aplicaciones

Después del reinicio:

1. Entrá en Ajustes.
2. Abrí Aplicaciones.
3. Seleccioná la aplicación que querés probar.
4. Tocá Forzar detención.
5. Volvé a abrirla.

Esto permite que la aplicación se inicie nuevamente y cargue los hooks de SoftGyro.

Paso 5. Comprobar el giroscopio virtual

1. Instalá una aplicación de prueba de sensores, como Sensor Test.
2. Abrila y buscá el sensor de giroscopio.
3. Comprobá si aparece en la lista.
4. Mové el dispositivo lentamente en diferentes direcciones.
5. Observá los valores que devuelve el sensor.

Nota: Los resultados dependen del algoritmo de estimación y de las limitaciones de los sensores físicos. No esperes la misma precisión que con un giroscopio real.

Configuración interna

SoftGyro utiliza diferentes parámetros para controlar el procesamiento de los datos.

Parámetro| Valor| Función
"LOWPASS_ALPHA"| "0.2F"| Suavizado de las lecturas del sensor.
"MAX_GYRO_RATE"| "8.0F"| Limita la magnitud máxima de la velocidad angular estimada.
Período de muestreo| "10000"| Intervalo de muestreo de 10.000 microsegundos (10 ms).

Recomendación: No modifiques estos valores sin comprender cómo afectan al algoritmo de estimación y al comportamiento de los sensores.

¿Por qué el giroscopio puede devolver 0 al sacudir el dispositivo?

El acelerómetro mide tanto la gravedad como los movimientos lineales del dispositivo.

Cuando detecta cambios importantes en la aceleración, el algoritmo puede considerar que las lecturas no son adecuadas para estimar la rotación.

En determinadas condiciones, SoftGyro puede limitar o descartar esas lecturas para evitar generar estimaciones poco fiables.

Esto es una limitación del método de estimación, no una garantía de que el movimiento no haya producido ninguna rotación.

Problemas frecuentes

«No aparece el giroscopio»

Comprobá lo siguiente:

- ¿Activaste SoftGyro en LSPosed?
- ¿Seleccionaste la aplicación en Alcance (Scope)?
- ¿Reiniciaste el dispositivo?
- ¿Forzaste la detención de la aplicación?
- ¿Tenés los sensores físicos necesarios?

«El giroscopio funciona lentamente»

El comportamiento depende del período de muestreo solicitado por la aplicación, de los filtros y de la frecuencia de actualización de los sensores.

El valor "10000" equivale a un intervalo de 10 ms (100 Hz). No garantiza que todas las aplicaciones reciban datos a esa frecuencia.

«¿Funciona en iPhone?»

No. SoftGyro está desarrollado exclusivamente para Android y utiliza LSPosed, que no está disponible en iOS.

Licencia

GNU Lesser General Public License v3.0 (LGPL-3.0).

SoftGyro respeta la licencia del proyecto original de frazew.

Consulta el archivo "LICENSE" para conocer los términos completos de distribución, modificación y uso del código.

---

SoftGyro — Un giroscopio virtual para dispositivos Android modernos.

Proyecto independiente basado en VirtualSensor de frazew.
