# 📺 BlueSenseTV

Aplicación Android para Android TV que integra sensores IoT en tiempo real mediante Firebase Realtime Database.

## 🔧 Tecnologías utilizadas

- **Kotlin** — Lenguaje principal
- **Android TV** — Plataforma objetivo
- **Firebase Realtime Database** — Base de datos en tiempo real
- **ESP32** — Microcontrolador IoT
- **HC-SR04** — Sensor ultrasónico de distancia
- **Módulo Relé** — Control de actuador físico

## 📡 Descripción

BlueSenseTV es una aplicación IoT bidireccional que permite:

- 📊 **Visualizar en tiempo real** los datos del sensor HC-SR04 (nivel de tinaco) directamente en la pantalla del TV.
- 🎛️ **Controlar remotamente** el actuador (bomba de agua) desde la interfaz del TV modificando los valores en Firebase.

## 🗂️ Estructura de Firebase

```json
{
  "tinaco": {
    "distancia_cm": 14.3
  },
  "bomba": {
    "estado": "ON",
    "comando": "AUTO"
  }
}
```

## ⚙️ Configuración del proyecto

1. Clona el repositorio:
```bash
   git clone https://github.com/hertli0801/bluesensetv.git
```
2. Abre el proyecto en **Android Studio**.
3. Agrega tu propio archivo `google-services.json` en la carpeta `/app` (no incluido por seguridad).
4. Compila y ejecuta en un dispositivo Android TV.

## 🔌 Hardware requerido

| Componente | Descripción |
|---|---|
| ESP32 DevKit v1 | Microcontrolador principal |
| HC-SR04 | Sensor ultrasónico |
| Módulo Relé 5V | Control de bomba de agua |

## 👩‍💻 Autora

**Lilia Hernandez Tun** — [@hertli0801](https://github.com/hertli0801)
