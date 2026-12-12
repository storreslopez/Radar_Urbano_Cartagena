-- Proyecto final de Programación Orientada a Objetos, periodo 2026-2
-- Universidad de Cartagena, Programa de Ingeniería de Sistemas
-- Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes

CREATE TABLE IF NOT EXISTS esquema_version (
  version INTEGER PRIMARY KEY,
  aplicada_en TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS barrio (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  nombre TEXT NOT NULL UNIQUE,
  localidad TEXT,                       -- solo si está verificada
  lat REAL, lon REAL,                   -- centroide si se conoce
  aproximado INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS area_responsable (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  clave TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  entidad_sugerida TEXT
);

CREATE TABLE IF NOT EXISTS incidente (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  uuid TEXT NOT NULL UNIQUE,
  tipo TEXT NOT NULL CHECK (tipo IN ('INUNDACION','BASURERO','DANIO_VIAL')),
  titulo TEXT NOT NULL,
  descripcion TEXT,
  lat REAL NOT NULL CHECK (lat BETWEEN -90 AND 90),
  lon REAL NOT NULL CHECK (lon BETWEEN -180 AND 180),
  precision_m REAL,
  fuente_ubicacion TEXT NOT NULL
    CHECK (fuente_ubicacion IN ('MAPA','MANUAL','GPS_NMEA','GPX','EXIF','IP')),
  barrio_id INTEGER REFERENCES barrio(id),
  referencia TEXT,
  severidad INTEGER NOT NULL CHECK (severidad BETWEEN 1 AND 5),
  estado TEXT NOT NULL
    CHECK (estado IN ('NUEVO','VERIFICADO','EN_GESTION','RESUELTO','DESCARTADO')),
  area_id INTEGER REFERENCES area_responsable(id),
  prioridad_puntaje INTEGER NOT NULL DEFAULT 0,
  foto_ruta TEXT,
  es_demo INTEGER NOT NULL DEFAULT 0,
  creado_en TEXT NOT NULL,
  actualizado_en TEXT NOT NULL,
  resuelto_en TEXT
);
CREATE INDEX IF NOT EXISTS ix_incidente_geo ON incidente(lat, lon);
CREATE INDEX IF NOT EXISTS ix_incidente_estado ON incidente(estado, tipo);

CREATE TABLE IF NOT EXISTS detalle_inundacion (
  incidente_id INTEGER PRIMARY KEY REFERENCES incidente(id) ON DELETE CASCADE,
  nivel_agua_cm INTEGER NOT NULL,
  vias_bloqueadas INTEGER NOT NULL,
  viviendas_afectadas INTEGER NOT NULL DEFAULT 0,
  causa TEXT NOT NULL
    CHECK (causa IN ('LLUVIA','ARROYO_DESBORDADO','MAREA','DRENAJE_OBSTRUIDO','OTRA'))
);
CREATE TABLE IF NOT EXISTS detalle_basurero (
  incidente_id INTEGER PRIMARY KEY REFERENCES incidente(id) ON DELETE CASCADE,
  tipo_residuo TEXT NOT NULL,
  volumen_m3 REAL NOT NULL,
  hay_quema INTEGER NOT NULL,
  cerca_cuerpo_agua INTEGER NOT NULL
);
CREATE TABLE IF NOT EXISTS detalle_danio_vial (
  incidente_id INTEGER PRIMARY KEY REFERENCES incidente(id) ON DELETE CASCADE,
  ancho_cm INTEGER NOT NULL,
  profundidad_cm INTEGER NOT NULL,
  es_via_principal INTEGER NOT NULL,
  hay_riesgo_accidente INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS historial_estado (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  incidente_id INTEGER NOT NULL REFERENCES incidente(id) ON DELETE CASCADE,
  estado_anterior TEXT,
  estado_nuevo TEXT NOT NULL,
  nota TEXT,
  cambiado_en TEXT NOT NULL
);
