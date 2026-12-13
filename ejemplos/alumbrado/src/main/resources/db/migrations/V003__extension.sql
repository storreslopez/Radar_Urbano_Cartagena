-- Proyecto final de Programación Orientada a Objetos, periodo 2026-2
-- Universidad de Cartagena, Programa de Ingeniería de Sistemas
-- Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes

CREATE TEMP TABLE copia_detalle_inundacion AS SELECT * FROM detalle_inundacion;
CREATE TEMP TABLE copia_detalle_danio_vial AS SELECT * FROM detalle_danio_vial;
CREATE TEMP TABLE copia_detalle_basurero AS SELECT * FROM detalle_basurero;
CREATE TEMP TABLE copia_historial_estado AS SELECT * FROM historial_estado;
CREATE TEMP TABLE copia_incidente AS SELECT * FROM incidente;
DROP TABLE incidente;
CREATE TABLE IF NOT EXISTS incidente (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  uuid TEXT NOT NULL UNIQUE,
  tipo TEXT NOT NULL CHECK (tipo IN ('INUNDACION','BASURERO','DANIO_VIAL','ALUMBRADO')),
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
  resuelto_en TEXT,
  origen TEXT NOT NULL DEFAULT 'LOCAL'
);
CREATE INDEX IF NOT EXISTS ix_incidente_geo ON incidente(lat, lon);
CREATE INDEX IF NOT EXISTS ix_incidente_estado ON incidente(estado, tipo);

INSERT INTO incidente SELECT * FROM copia_incidente;
DROP TABLE copia_incidente;
INSERT INTO detalle_inundacion SELECT * FROM copia_detalle_inundacion;
DROP TABLE copia_detalle_inundacion;
INSERT INTO detalle_danio_vial SELECT * FROM copia_detalle_danio_vial;
DROP TABLE copia_detalle_danio_vial;
INSERT INTO detalle_basurero SELECT * FROM copia_detalle_basurero;
DROP TABLE copia_detalle_basurero;
INSERT INTO historial_estado SELECT * FROM copia_historial_estado;
DROP TABLE copia_historial_estado;
CREATE TABLE detalle_alumbrado (incidente_id INTEGER PRIMARY KEY REFERENCES incidente(id) ON DELETE CASCADE, luminarias INTEGER NOT NULL, zona_oscura INTEGER NOT NULL);
