# EscanerVuelos
-*Registro de usuarios*: El registo de usuarios necesita mejora, hay dos ventanas para cada cosa, hay que unificarlas.

-*RECURSIVIDAD*: Mejorar detalles del algoritmo(No valida si origen == destino ni contempla margen mínimo de escala (acepta 1 minuto de conexión) ni  vuelos que crucen medianoche)

-*Threads*: Carrusel de imagenes en el aeropuerto. Control de pistas IRL

-*Logger*: Añadir logger

-*JUnit testing*: Añadir tests unitarios

-*Mapa de rutas integrado dentro de src/gui/BuscarEscalas.java*:
Divide la ventana en tabla arriba + mapa abajo (JSplitPane). Al hacer clic en cualquier ruta de la tabla,
dibuja los pines y las líneas de todos los tramos (MAD → JFK → LAX) con el mismo código que ya tienes en
TrackerVuelo.