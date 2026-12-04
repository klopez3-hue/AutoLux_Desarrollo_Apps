# AutoLux – Concesionario Premium

Aplicación móvil desarrollada en Kotlin y Jetpack Compose para un concesionario de vehículos de lujo. AutoLux permite explorar un catálogo de vehículos, guardar favoritos, agendar pruebas de manejo y administrar solicitudes locales y remotas.

## Objetivo del proyecto

Desarrollar una aplicación móvil que mejore la experiencia de los clientes de un concesionario premium, facilitando la consulta de vehículos y la gestión de solicitudes de prueba de manejo mediante una interfaz intuitiva y almacenamiento local persistente.

## Tecnologías utilizadas

- Kotlin.
- Android Studio.
- Jetpack Compose.
- Material 3.
- Navigation Compose.
- Room Database.
- Retrofit y Gson para la API REST.
- ViewModel.
- Kotlin Flow / StateFlow.

## Pantallas principales

- **Inicio:** presenta el concesionario, vehículos destacados y categorías.
- **Catálogo:** permite explorar los vehículos disponibles y consultar sus características.
- **Favoritos:** muestra los vehículos guardados por el usuario.
- **Perfil:** permite consultar la próxima prueba de manejo, acceder a las solicitudes y visualizar los vehículos favoritos.
- **Prueba de manejo:** permite registrar una solicitud seleccionando vehículo, fecha y horario.
- **Mis solicitudes:** permite consultar, editar y eliminar solicitudes registradas.
- **Financiación:** permite realizar una simulación de financiación para los vehículos.

## Funcionalidades implementadas

### 1. Registro de solicitudes de prueba de manejo

El usuario puede seleccionar un vehículo y registrar una solicitud proporcionando sus datos personales y de contacto, además de una fecha y un horario. Las solicitudes se crean en MockAPI y se administran desde el servidor.

**Pasos para probar:**
1. Ingresar al catálogo.
2. Seleccionar un vehículo.
3. Acceder a la opción de agendar prueba de manejo.
4. Completar los datos solicitados.
5. Seleccionar una fecha y un horario disponible.
6. Registrar la solicitud.

### 2. Consulta de solicitudes

Las solicitudes del usuario activo se consultan desde MockAPI y aparecen en "Mis solicitudes". Room ya no almacena pruebas de manejo.

**Pasos para probar:**
1. Ingresar a Perfil.
2. Seleccionar "Mis solicitudes de prueba de manejo".
3. Consultar las solicitudes registradas y sus respectivos datos.

### 3. Edición de solicitudes

Las solicitudes de MockAPI permiten actualizar los datos del cliente, fecha y horario mediante PUT.

**Pasos para probar:**
1. Ingresar a Perfil.
2. Abrir "Mis solicitudes de prueba de manejo".
3. Seleccionar la opción de editar una solicitud.
4. Modificar los datos necesarios.
5. Guardar los cambios.

### 4. Eliminación de solicitudes

La aplicación permite eliminar solicitudes remotas de MockAPI.

**Pasos para probar:**
1. Ingresar a "Mis solicitudes de prueba de manejo".
2. Seleccionar la opción de cancelar una solicitud.
3. Confirmar la eliminación.

### 5. Gestión de disponibilidad de horarios

La aplicación consulta las reservas de MockAPI para identificar espacios ocupados. Cuando un horario se encuentra reservado, deja de aparecer entre las opciones disponibles. Las pruebas de manejo se crean, consultan, editan y eliminan únicamente en el servidor.

También se validan los días y horarios de atención, así como los domingos y festivos colombianos.

**Pasos para probar:**
1. Registrar una prueba de manejo para una fecha y horario determinados.
2. Iniciar otra solicitud para esa misma fecha.
3. Consultar las opciones de horario.
4. Verificar que el horario previamente reservado ya no esté disponible.

## Almacenamiento local con Room

La aplicación utiliza Room Database para almacenar la información localmente.

Se implementan dos entidades:

- **FavoriteEntity:** almacena los vehículos guardados como favoritos.
- **FinanceSimulationEntity:** guarda el historial de simulaciones de financiación separado por usuario.

Al actualizar desde la versión anterior a la 4, la migración elimina la tabla local `test_drives`, pues las reservas ahora se gestionan exclusivamente mediante la API. Al calcular una cuota, la simulación se guarda automáticamente en Room y se consulta desde el historial del perfil. La tasa mensual fija del concesionario es 1,5 %.

La arquitectura de datos incluye:

- Entidades.
- DAO.
- Base de datos.
- Repository.
- ViewModel.
- Flow y StateFlow para observar los cambios en los datos.

La información se conserva al cerrar y volver a abrir la aplicación.

## Usuarios locales de prueba

El inicio de sesión ofrece dos cuentas de demostración:

- **Usuario:** `Usuario1` · **Contraseña:** `Usuario1`
- **Usuario:** `Usuario2` · **Contraseña:** `Usuario2`

Los favoritos, las simulaciones financieras y las reservas remotas se filtran por el usuario activo. Al cerrar sesión y entrar con la otra cuenta, cada usuario ve sus propios registros. La migración de Room elimina la tabla antigua de pruebas de manejo.

## API REST de pruebas de manejo

AutoLux usa Retrofit para las operaciones CRUD del recurso `testDrives` de MockAPI:

- **GET:** consultar y mostrar las reservas remotas.
- **POST:** crear una nueva reserva desde el formulario de prueba de manejo.
- **PUT:** actualizar los datos del cliente de una reserva remota.
- **DELETE:** eliminar una reserva remota desde "Mis solicitudes".

En **Perfil → Mis solicitudes**, la sección **Reservas del servidor** muestra los datos, permite actualizar la consulta y presenta estados de carga, error y lista vacía. Las reservas se separan por `UserId` (`cliente_1` o `cliente_2`). Los horarios ocupados por cualquier usuario también se bloquean al agendar.

## API externa del clima

La pantalla para agendar pruebas consulta la API de pronóstico horario de [Open-Meteo](https://open-meteo.com/en/docs) para Pereira, usando coordenadas fijas aproximadas del centro urbano y zona horaria `America/Bogota`. Al escoger una fecha, muestra temperatura, probabilidad de precipitación, velocidad del viento y condición prevista para la hora elegida. La consulta es informativa y no bloquea el registro. El pronóstico es horario: las citas a `9:00` y `9:30` comparten la estimación de esa hora, aunque se presenta la hora de la cita.

La API ofrece hasta 16 días de pronóstico. Al crear la reserva, se envía una copia de la estimación disponible en sus campos `weatherCode`, `weatherTemperatureCelsius`, `weatherPrecipitationProbability`, `weatherWindSpeedKmh`, `weatherForecastTime` y `weatherFetchedAt`. En "Mis solicitudes" se consulta el pronóstico más reciente para las reservas dentro del horizonte disponible al abrir la pantalla, pulsar "Actualizar" y cada 30 minutos mientras está abierta. Esa consulta actualiza la tarjeta en la app; la copia guardada al reservar queda como respaldo. Si falla el servicio, AutoLux conserva y muestra ese último dato guardado, o indica que el clima no está disponible. No se solicitan permisos de ubicación. Las coordenadas aproximadas se basan en la localización municipal publicada por la [Alcaldía de Pereira](https://www.pereira.gov.co/publicaciones/15/informacion-del-municipio/).

## Opiniones posteriores a las pruebas

En **Perfil → Mis solicitudes**, las reservas anteriores permiten enviar una opinión cuando han pasado 30 minutos desde la cita. El cliente selecciona una calificación de 1 a 5 estrellas, agrega opcionalmente un comentario de hasta 300 caracteres y puede indicar si desea que el concesionario lo contacte. Tras enviarla, la tarjeta muestra la calificación y el comentario en lugar del botón.

La opinión se guarda en la misma reserva del recurso `testDrives` mediante `PUT`, usando los campos `testDriveId`, `rating`, `comment` y `wantsContact` ya añadidos al esquema de MockAPI. Así queda vinculada al vehículo y al usuario propietario de la reserva sin crear otro endpoint. Cada reserva admite una opinión.

## Simulador de financiación e historial local

El simulador estima la cuota con una tasa mensual fija de 1,5 % y el plazo seleccionado. También muestra el monto financiado, los intereses estimados y el total pagado. Al calcular, Room guarda automáticamente los datos del vehículo y del cálculo, asociados al usuario activo. El historial está disponible desde el perfil y se puede eliminar con confirmación. La estimación no incluye seguros ni comisiones.

## Arquitectura del proyecto

El proyecto utiliza el patrón MVVM para separar las responsabilidades:

- **Model:** contiene los modelos y entidades de datos.
- **Data:** contiene la base de datos, DAO y repositorios.
- **ViewModel:** gestiona los datos y estados de la interfaz.
- **UI:** contiene las pantallas y componentes desarrollados con Jetpack Compose.

## Validaciones implementadas

- Validación de campos obligatorios.
- Validación del número de teléfono (10 dígitos).
- Validación del correo electrónico.
- Restricción de domingos y festivos colombianos.
- Validación de horarios de atención.
- Bloqueo de horarios previamente reservados.

## Ejecución del proyecto

1. Clonar o descargar el repositorio.
2. Abrir el proyecto desde Android Studio.
3. Esperar la sincronización de Gradle.
4. Conectar un dispositivo Android o iniciar un emulador.
5. Ejecutar la aplicación desde Android Studio.

## Generación del APK

El APK de depuración se genera desde Android Studio mediante:

**Build → Generate App Bundles or APKs → Generate APKs**

El archivo generado se encuentra en:

`app/build/outputs/apk/debug/app-debug.apk`

## Persistencia y pruebas

Para comprobar el funcionamiento de Room:

1. Calcular una simulación de financiación.
2. Cerrar completamente la aplicación.
3. Abrir nuevamente AutoLux.
4. Ingresar al historial de financiación desde Perfil.
5. Verificar que la simulación continúa almacenada.

También se puede comprobar la persistencia de los vehículos favoritos al reiniciar la aplicación.

## Identidad visual

AutoLux cuenta con una interfaz de estilo premium, imágenes de vehículos, componentes reutilizables, navegación entre pantallas e ícono de lanzamiento personalizado.

---

**Proyecto académico – Aplicativos Móviles**

Desarrollado con Kotlin, Jetpack Compose y Room Database.
