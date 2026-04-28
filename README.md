# Eemsik Mobile

Eemsik Mobile es una aplicación Android desarrollada en Kotlin con Jetpack Compose, diseñada para descargar contenido de YouTube en formato de video MP4 o audio MP3.

La aplicación cuenta con una interfaz sencilla y visualmente minimalista, donde el usuario puede pegar una URL de YouTube, seleccionar el formato deseado y realizar la descarga directamente desde el dispositivo móvil.

## Características principales

- Interfaz desarrollada con Jetpack Compose.
- Pantalla de inicio tipo splash.
- Campo para ingresar o pegar una URL de YouTube.
- Selector de formato entre MP4 y MP3.
- Botón de descarga visible solo cuando hay una URL y un formato seleccionado.
- Barra de progreso durante la descarga.
- Mensaje de preparación antes de iniciar la descarga.
- Descarga de videos en formato MP4.
- Descarga de audio en formato MP3.
- Guardado automático en carpetas públicas del dispositivo:
  - Videos: `Movies/Eemsik`
  - Audios: `Music/Eemsik`
- Integración con `yt-dlp` para la extracción de contenido.
- Integración con FFmpeg para el procesamiento de audio.

## Tecnologías utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- yt-dlp Android
- FFmpeg Android

## Capturas de pantalla

- Presentación
<img width="702" height="1600" alt="presentacion" src="https://github.com/user-attachments/assets/ae557198-2af5-4941-8a09-3ede8e6879f3" />

- Interfaz
<img width="702" height="1600" alt="interfaz" src="https://github.com/user-attachments/assets/e2691242-f6ad-4546-ae61-2d80942b0746" />

- Barra de progreso
<img width="702" height="1600" alt="barra" src="https://github.com/user-attachments/assets/111361b8-67c6-4235-bf24-f3b52dc2561e" />

- MediaStore API

