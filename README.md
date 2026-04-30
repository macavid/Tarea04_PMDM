# Spyro The Dragon

## Introducción

Spyro The Dragon es una aplicación Android inspirada en el universo de Spyro. La app permite consultar personajes, mundos y coleccionables mediante una navegación inferior sencilla.

En esta mejora se ha añadido una guía de inicio interactiva y dos easter eggs para hacer la experiencia más visual y dinámica.

## Características principales

- Navegación por pestañas: Personajes, Mundos y Coleccionables.
- Guía de inicio interactiva con pantallas explicativas.
- Bocadillos informativos superpuestos sobre la aplicación.
- Resaltado visual de los elementos principales de navegación.
- Animaciones y sonidos durante la guía.
- Easter egg con vídeo en la pestaña de Mundos.
- Easter egg con animación Canvas en el personaje Ripto.
- Pantalla de información sobre la aplicación.

## Tecnologías utilizadas

- Kotlin
- Android Studio
- XML Layouts
- ViewBinding
- Navigation Component
- RecyclerView
- SharedPreferences
- Canvas
- ValueAnimator
- VideoView
- Material Components

## Instrucciones de uso



2. Abrir el proyecto en Android Studio.

3. Esperar a que Gradle sincronice el proyecto.

4. Ejecutar la aplicación en un emulador o dispositivo Android.

## Funcionalidades añadidas

### Guía interactiva

La guía aparece la primera vez que se abre la aplicación. Explica las secciones principales: Personajes, Mundos, Coleccionables e Información.

Cada paso muestra un texto explicativo, una animación, un sonido y un resaltado visual sobre la zona correspondiente.

### Easter egg de vídeo

En la pestaña de Mundos, al pulsar tres veces seguidas sobre el mismo mundo, se reproduce un vídeo temático en pantalla completa.

### Easter egg de Ripto

En la pestaña de Personajes, al mantener pulsado sobre Ripto, se abre una animación creada con Canvas. En ella se simula el brillo mágico del diamante de su cetro mediante ondas, destellos y cambios de color.

## Conclusiones

Con esta actividad he aprendido a mejorar una aplicación Android añadiendo elementos interactivos, animaciones, sonidos y vistas personalizadas.

La parte más compleja ha sido coordinar la guía interactiva con la navegación de la aplicación y crear la animación del easter egg de Ripto usando Canvas.
