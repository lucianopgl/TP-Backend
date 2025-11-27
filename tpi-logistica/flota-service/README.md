EndPoints
GET /api/camiones (paginado, filtros por estado, capacidad, transportista).

GET /api/camiones/{id}

POST /api/camiones (valida idTarifa y capacidadPeso/Volumen > 0).

PUT /api/camiones/{id}

PATCH /api/camiones/{id}/estado (cambia a disponible/asignado/mantenimiento).

DELETE /api/camiones/{id} (si no está asignado).

GET /api/tarifas

POST /api/tarifas

GET /api/estados-camion (catálogo).

------------------------------------

Qué te recomendaría agregar (cuando quieras)

(Opcional pero prolijo, en este orden)

GET /api/camiones/{id} (detalle)

PUT /api/camiones/{id} (update completo de datos editables)

DELETE /api/camiones/{id} (baja lógica o física; bloquear si está “asignado”)

Errores prolijos: @ControllerAdvice con ErrorResponse (400/404 claros).

Validaciones DTO: @NotBlank, @Positive, etc.

Catálogo de estados y TarifaController mínimos:

GET /api/estados-camion

GET/POST /api/tarifas