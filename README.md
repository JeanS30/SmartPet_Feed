# 🐾 SmartPet Feed - Alimentador Automático de Mascotas

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)
![Arduino](https://img.shields.io/badge/Arduino-00979D?style=for-the-badge&logo=arduino&logoColor=white)

**Asignatura:** Aplicaciones IoT / Android  
**Sección:** 2026/P TI3V42/V-FB50-N4-P14-C1/V Valparaíso FB5  
**Institución:** INACAP  

## 👥 Integrantes
*   **Jean Sobarzo Espinoza** - *Desarrollo App Android* (`jean.sobarzo@inacapmail.cl`)
*   **Gabriel Villaseca Valenzuela** - *Hardware y Simulación* (`gabriel.villaseca03@inacapmail.cl`)

---

## 📖 Descripción del Proyecto

**SmartPet Feed** es una solución tecnológica diseñada para dueños de mascotas que, por motivos laborales o de viaje, no pueden alimentar a sus perros o gatos en los horarios establecidos. 

El proyecto consta de dos componentes principales:
1.  **Aplicación Android:** Permite programar horarios, seleccionar porciones en gramos, dispensar comida manualmente y revisar el historial de alimentación. Cuenta con un diseño moderno en modo oscuro con detalles neón.
2.  **Simulación de Hardware (Tinkercad):** Un circuito con Arduino Uno que simula el funcionamiento físico del dispensador (servomotor, sensor de nivel ultrasónico y LEDs indicadores).

> **⚠️ Nota Importante:** En esta etapa, la aplicación **NO** está conectada físicamente al hardware. La app utiliza una capa de comunicación simulada (`FakeFeederDevice`) que responde exactamente con el mismo protocolo que el Arduino programado para una futura conexión Bluetooth.

---

## 📱 Módulo 1: Aplicación Android (Jean Sobarzo)

La aplicación fue desarrollada con **Kotlin** y **Jetpack Compose**, aplicando arquitectura limpia (MVVM) y persistencia de datos local.

### Características Técnicas:
*   **Interfaz de Usuario:** Jetpack Compose con tema oscuro personalizado.
*   **Base de Datos:** Room (SQLite) para guardar horarios e historial.
*   **Automatización:** Uso de `WorkManager` y reloj interno para ejecución de comidas programadas.
*   **Manejo de Errores:** Validación de depósito vacío, horarios duplicados y límites de porciones.
*   **Patrón de Diseño:** Interfaz `FeederDevice` para facilitar el cambio de simulación a hardware real en el futuro.

### 📸 Evidencias de la Aplicación Android

| Icono de la App | Pantalla Principal | Dispensación Exitosa |
| :---: | :---: | :---: |
| ![Icono](https://github.com/JeanS30/SmartPet_Feed/blob/maestro/icono.png?raw=true) | ![Inicio](https://github.com/JeanS30/SmartPet_Feed/blob/maestro/inicio.png?raw=true) | ![Exito](https://github.com/JeanS30/SmartPet_Feed/blob/maestro/exito.png?raw=true) |
| *Icono personalizado* | *Nivel al 100% (Simulación)* | *Mensaje de éxito y nivel al 97%* |

| Programación de Horarios | Confirmación de Borrado | Historial de Alimentación |
| :---: | :---: | :---: |
| ![Horarios](https://github.com/JeanS30/SmartPet_Feed/blob/maestro/horarios.png?raw=true) | ![Dialogo](https://github.com/JeanS30/SmartPet_Feed/blob/maestro/dialogo_borrar.png?raw=true) | ![Historial](https://github.com/JeanS30/SmartPet_Feed/blob/maestro/historial.png?raw=true) |
| *Lista de horarios guardados* | *Validación antes de eliminar* | *Diferencia entre MANUAL y PROGRAMADA* |

---

## 🔌 Módulo 2: Simulación de Hardware (Gabriel Villaseca)

El circuito fue simulado en **Tinkercad Circuits**. Se utilizó un Arduino Uno R3 junto con los siguientes componentes:
*   **Servomotor:** Simula la compuerta dispensadora.
*   **Sensor Ultrasónico HC-SR04:** Mide la distancia para calcular el nivel del depósito.
*   **LEDs (Verde/Rojo):** Indican el estado del depósito (OK / VACÍO).

### 📡 Protocolo de Comunicación
La app y el Arduino comparten el mismo "idioma" (protocolo serial). Los comandos enviados deben terminar en salto de línea (`\n`).

| Comando Enviado | Respuesta del Arduino | Significado |
| :--- | :--- | :--- |
| `STATUS` | `nivel=100,estado=OK` | Consulta el nivel actual del depósito |
| `FEED:30` | `OK:30,nivel=97` | Dispensa 30g y actualiza el nivel |
| `FEED:30` (con depósito vacío) | `ERR:VACIO` | Error: No hay comida suficiente |

*(Todos los comandos y respuestas han sido validados en el Monitor Serie de Tinkercad).*

### 📸 Evidencias del Circuito y Pruebas
*(Reemplaza las URLs de abajo con las capturas que subió Gabriel: `arduino_prueba_1.png`, `arduino_prueba_2.png`, `tinkercad_circuito.png`)*

| Prueba Exitosa (FEED) | Prueba de Error (VACÍO) | Circuito Completo |
| :---: | :---: | :---: |
| ![Prueba 1](https://github.com/JeanS30/SmartPet_Feed/blob/maestro/arduino_prueba_1.png?raw=true) | ![Prueba 2](https://github.com/JeanS30/SmartPet_Feed/blob/maestro/arduino_prueba_2.png?raw=true) | ![Circuito](https://github.com/JeanS30/SmartPet_Feed/blob/maestro/tinkercad_circuito.png?raw=true) |

🔗 **Enlace al proyecto público en Tinkercad:** [Ver Circuito](https://www.tinkercad.com/things/2XJ93AFh1qv)

---

## 📝 Análisis de Limitaciones (Solicitado por el Docente)

Es importante destacar que el sensor ultrasónico **HC-SR04 mide distancia física (centímetros), no gramos exactos**. Para calcular el nivel del depósito, el código de Arduino utiliza la función `map()` asumiendo una calibración (5 cm = 100% lleno, 25 cm = 0% vacío).

Para estimar la cantidad de comida dispensada, el código mantiene la compuerta abierta un tiempo proporcional a los gramos solicitados. En un entorno real, esta técnica puede presentar variaciones. Para una medición exacta en gramos, se requeriría implementar una **celda de carga (balanza)**, la cual no está disponible en la simulación actual.

---

## 🛠️ Tecnologías Utilizadas

*   **Android:** Kotlin, Jetpack Compose, Room, WorkManager, Navigation Compose.
*   **Hardware:** Arduino C++, Tinkercad Circuits.
*   **Herramientas:** Android Studio, Git, GitHub.

---
*Proyecto desarrollado en Noviembre - Diciembre de 2026.*
