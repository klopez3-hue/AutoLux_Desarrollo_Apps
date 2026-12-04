# AutoLux — Concesionario premium

Aplicación Android para explorar un catálogo de vehículos, guardar favoritos, simular financiación y gestionar pruebas de manejo. Está desarrollada en Kotlin y Jetpack Compose, con Room para datos locales y Retrofit para servicios REST.

## Funcionalidades

### Catálogo y vehículos

- Catálogo de 10 vehículos con marca, modelo, año, categoría, descripción y precio en COP.
- Tarjetas reutilizables con acciones para favoritos, financiación y solicitud de prueba de manejo.
- Cada vehículo tiene 12 fotogramas para consultar diferentes ángulos. Se puede cambiar la vista con las flechas o deslizando horizontalmente.
- Los fotogramas iniciales se reparten entre las vistas 00, 01, 02, 10 y 11.
- El botón de movimiento está desactivado inicialmente. Al activarlo, el giroscopio y/o acelerómetro del dispositivo hacen rotar la secuencia. Si no se usan los sensores, la rotación manual continúa disponible.

### Favoritos

- Se guardan localmente con Room.
- Cada cuenta tiene su propia lista.
- La pantalla usa las mismas imágenes y secuencias de rotación del catálogo.

### Simulador e historial de financiación

- Permite definir la cuota inicial y escoger plazos de 12, 24, 36, 48, 60, 72 o 84 meses.
- Calcula la cuota mensual estimada con una tasa fija de 1,5 % mensual y muestra monto financiado, intereses estimados y total pagado.
- Valida que la cuota inicial esté entre cero y el precio del vehículo.
- Al calcular, guarda la simulación en Room, asociada al usuario activo. El historial aparece en Perfil y permite eliminar registros.
- La estimación es ilustrativa y no incluye seguros, comisiones u otros cargos.

### Inicio de sesión de demostración

La aplicación tiene dos cuentas locales de prueba:

| Usuario | Contraseña |
|---|---|
| `Usuario1` | `Usuario1` |
| `Usuario2` | `Usuario2` |

La sesión se conserva al cerrar y abrir la app. Favoritos, financiación y reservas remotas se consultan según el usuario activo. Son credenciales de demostración locales; no representan autenticación de producción ni contraseñas seguras.

### Pruebas de manejo y API REST

Las reservas se administran en MockAPI con Retrofit. Operaciones disponibles:

| Operación | Método | Endpoint |
|---|---|---|
| Consultar reservas y disponibilidad | GET | `/testDrives` |
| Crear reserva | POST | `/testDrives` |
| Editar reserva u opinión | PUT | `/testDrives/{id}` |
| Eliminar reserva | DELETE | `/testDrives/{id}` |

Base URL configurada en `AutoLuxApi.kt`:

`https://6b0f5eb6c997849d0c50aac5.mockapi.io/api/v1/`

El esquema de `testDrives` en MockAPI debe contener estos campos (no dupliques `createdAt`; el identificador `id` lo genera MockAPI):

| Campo | Tipo en MockAPI | Uso |
|---|---|---|
| `id` | Object ID | Identificador remoto |
| `vehicleId` | Number | Vehículo reservado |
| `userId` | String | Usuario dueño de la reserva (`cliente_1` o `cliente_2`) |
| `customerName` | String | Nombre del cliente |
| `customerPhone` | String | Teléfono |
| `customerEmail` | String | Correo |
| `appointmentDate` | String | Fecha `dd/MM/yyyy` |
| `appointmentTime` | String | Hora `HH:mm` |
| `createdAt` | Number | Fecha de creación en milisegundos |
| `weatherCode` | Number | Código meteorológico (opcional) |
| `weatherTemperatureCelsius` | Number | Temperatura en °C (opcional) |
| `weatherPrecipitationProbability` | Number | Probabilidad de lluvia (opcional) |
| `weatherWindSpeedKmh` | Number | Viento en km/h (opcional) |
| `weatherForecastTime` | String | Hora de cita asociada al pronóstico (opcional) |
| `weatherFetchedAt` | Number | Momento de consulta del pronóstico (opcional) |
| `testDriveId` | String | Identificador de la reserva asociado a la opinión (opcional) |
| `rating` | Number | Calificación de 1 a 5 (opcional) |
| `comment` | String | Comentario de hasta 300 caracteres (opcional) |
| `wantsContact` | Boolean | Indica si el cliente pide contacto (opcional) |

En Perfil → **Mis solicitudes**, el usuario puede actualizar la lista, editar o cancelar sus reservas. La app filtra las reservas por usuario activo y bloquea horarios que ya ocupó cualquier usuario. Los errores de red y del servidor se muestran en la interfaz.

Las reservas no se guardan en Room. La foto de identidad tampoco se sube a MockAPI: se conserva en el almacenamiento privado del dispositivo y se vincula localmente al identificador remoto de la reserva.

### Disponibilidad y validaciones de reservas

- Lunes a viernes: de 8:00 a 12:00 y de 14:00 a 17:00, en intervalos de 30 minutos.
- Sábados: de 8:00 a 12:00, en intervalos de 30 minutos.
- No se permiten domingos ni festivos colombianos.
- Para reservas del mismo día se exige un margen mínimo de 30 minutos desde la hora actual del dispositivo. Por ejemplo, a las 11:15 ya no se ofrece 11:30.
- El correo debe terminar en `@gmail.com` o `@hotmail.com`; se validan campos obligatorios y teléfono de 10 dígitos.
- El formulario de edición aplica validaciones y comprueba disponibilidad antes de guardar.

### Clima de la sede — Open-Meteo

La app consulta con GET la API independiente Open-Meteo para mostrar el pronóstico horario de Pereira (coordenadas aproximadas fijas y zona horaria `America/Bogota`). No solicita permiso de ubicación.

La tarjeta de clima presenta condición, temperatura, probabilidad de precipitación y velocidad del viento para la hora de la cita. Una cita a las 9:30 usa los datos de la hora 9 y se presenta como pronóstico de las 9:30. El servicio ofrece hasta 16 días; fuera de ese rango la app indica que el pronóstico no está disponible. Las reservas guardan una copia del pronóstico consultado al reservar; en **Mis solicitudes** se consulta la estimación más reciente y se actualiza al refrescar o periódicamente mientras la pantalla está abierta.

Si falla la red o el servicio, la app informa el problema y permite reintentar; cuando corresponde, puede conservar como respaldo los valores guardados con la reserva.

### Cámara y verificación de identidad

En el formulario de prueba de manejo se puede fotografiar un documento, previa autorización del usuario. La app abre la aplicación de cámara del dispositivo mediante el contrato `TakePicture` y un `FileProvider`; no necesita solicitar el permiso `CAMERA` directamente porque la captura la realiza la app externa.

La foto se asocia a la reserva cuando el servidor devuelve su identificador, se conserva en almacenamiento privado local y puede consultarse después desde **Mis solicitudes**, incluso tras cerrar y abrir AutoLux. No se sube al servidor. La app maneja cancelación de la captura, archivo vacío y errores al abrir la cámara; si no hay una app de cámara disponible, muestra un mensaje.

### Opiniones posteriores a la prueba

Cuando han pasado 30 minutos desde la hora de una reserva anterior, el usuario puede calificar la experiencia con 1 a 5 estrellas, añadir un comentario opcional de hasta 300 caracteres e indicar si desea que el concesionario lo contacte. La opinión se guarda con PUT en el mismo registro `testDrives`, con `testDriveId`, `rating`, `comment` y `wantsContact`; luego se muestra en la tarjeta de **Mis solicitudes**. La opción de contacto solo registra una preferencia: no envía mensajes ni inicia llamadas.

## Arquitectura

```text
app/src/main/java/com/example/concesionario/
├── MainActivity.kt                 # Entrada Android
├── data/
│   ├── auth/                       # Sesión y autenticación local de demostración
│   ├── local/                      # Room, entidades y DAO
│   ├── remote/api/                 # Interfaces Retrofit y configuración de APIs
│   ├── remote/model/               # Modelos para respuestas y solicitudes remotas
│   ├── remote/repository/          # Reglas de acceso a servicios remotos
│   └── repository/                 # Repositorios locales
├── model/                          # Modelos de dominio, usuarios y catálogo
├── ui/
│   ├── components/                 # Tarjetas, componentes y secuencias de vehículos
│   ├── navigation/                 # Rutas y navegación Compose
│   ├── screens/                    # Pantallas agrupadas por sección
│   └── theme/                      # Colores, tipografía y tema
├── util/                           # Horarios, validadores y almacenamiento de fotos
└── viewmodel/                      # Estado y lógica de presentación
```

Room contiene las tablas de favoritos y simulaciones de financiación. La migración elimina la antigua tabla local de reservas porque estas se administran en la API.

## Adaptación a tamaños de pantalla

Las pantallas con formularios y contenido largo permiten desplazamiento vertical y limitan su ancho máximo en ventanas amplias. Inicio, catálogo y favoritos se centran para evitar estirar el contenido en tabletas. El catálogo y favoritos usan una columna en orientación vertical; en tabletas pasan a dos columnas al girar a horizontal y contar con al menos 900 dp de ancho disponible. En Inicio, la altura de la imagen principal cambia con el ancho y las tarjetas de categorías se apilan en pantallas compactas. Las imágenes del vehículo usan ajuste completo para reducir recortes.

## Requisitos para ejecutar

- Android Studio con soporte para Kotlin y Jetpack Compose.
- JDK configurado por Android Studio.
- Emulador o dispositivo Android con Android 7.0 (API 24) o posterior.
- Conexión a internet para MockAPI y Open-Meteo.
- Un dispositivo físico es recomendable para demostrar el giroscopio/acelerómetro y la cámara. En emulador pueden no estar disponibles.

## Cómo probar las funciones principales

1. Inicia sesión con `Usuario1` / `Usuario1`.
2. Entra al catálogo y gira un vehículo con las flechas o deslizando. Prueba activar el sensor; por defecto está apagado. Verifica que el Bentley empiece en el fotograma 10.
3. Guarda un vehículo en favoritos. Cierra y reabre la app para comprobar que persiste.
4. Abre un vehículo, entra al simulador, calcula una cuota y consulta el historial desde Perfil. Cierra y abre la app para verificar la persistencia.
5. Agenda una prueba. Autoriza la foto, toma el documento, completa el formulario y selecciona una fecha/horario disponible.
6. Revisa la reserva en **Perfil → Mis solicitudes**. Edita, actualiza y cancela una reserva para demostrar PUT, GET y DELETE. Comprueba que la foto siga asociada tras reabrir la app.
7. Inicia sesión con `Usuario2` / `Usuario2` y verifica que vea sus propios favoritos e historial y solo sus propias solicitudes.
8. Para probar una opinión, abre una reserva cuya hora haya pasado al menos 30 minutos, envía estrellas y comentario, y comprueba que se reflejen en la tarjeta y en MockAPI.
9. Para probar errores, desactiva internet y actualiza solicitudes o clima; vuelve a conectarlo y usa Actualizar/Reintentar.

## Abrir y ejecutar en Android Studio

1. Clona o descarga el repositorio y abre la carpeta raíz en Android Studio.
2. Espera a que termine **Sync Project with Gradle Files**.
3. Conecta un dispositivo o inicia un emulador.
4. Selecciona la configuración `app` y pulsa **Run**.

## Generar el APK de depuración

En Android Studio: **Build → Generate App Bundles or APKs → Generate APKs** (en algunas versiones, **Build → Build Bundle(s) / APK(s) → Build APK(s)**).

También puede generarse desde la terminal del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug
```

El archivo queda en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Copia el APK al teléfono, ábrelo y permite la instalación desde esa fuente si Android lo solicita. Este es un APK de depuración para pruebas, no una publicación firmada de producción.



''
