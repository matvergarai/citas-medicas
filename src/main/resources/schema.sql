-- ============================================================
-- schema.sql - Microservicio citas-medicas
-- ============================================================

BEGIN EXECUTE IMMEDIATE 'DROP TABLE CITA_MEDICA CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE PACIENTE CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE DOCTOR CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP SEQUENCE DOCTOR_SEQ'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP SEQUENCE PACIENTE_SEQ'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP SEQUENCE CITA_MEDICA_SEQ'; EXCEPTION WHEN OTHERS THEN NULL; END;
/

-- ============================================================
-- TABLA: DOCTOR
-- ============================================================
CREATE TABLE DOCTOR (
    ID              NUMBER(19)      NOT NULL,                                -- PK autoincremental (desde DOCTOR_SEQ)
    NOMBRE          VARCHAR2(50)    NOT NULL,                                -- Nombre del doctor
    APELLIDO        VARCHAR2(50)    NOT NULL,                                -- Apellido del doctor
    ESPECIALIDAD    VARCHAR2(60)    NOT NULL,                                -- Especialidad médica
    TELEFONO        VARCHAR2(25),                                            -- Teléfono de contacto (opcional)
    EMAIL           VARCHAR2(100),                                           -- Email (opcional, validado en la app)
    CONSULTORIO     VARCHAR2(50),                                            -- Nombre o número de consultorio
    DISPONIBLE      NUMBER(1)       DEFAULT 1 NOT NULL,                      -- 1 = disponible, 0 = no disponible
    CONSTRAINT PK_DOCTOR PRIMARY KEY (ID),                                   -- Clave primaria
    CONSTRAINT CK_DOCTOR_DISPONIBLE CHECK (DISPONIBLE IN (0,1))              -- Restringe el campo booleano
);

CREATE SEQUENCE DOCTOR_SEQ START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- ============================================================
-- TABLA: PACIENTE
-- ============================================================
CREATE TABLE PACIENTE (
    ID                  NUMBER(19)      NOT NULL,                            -- PK autoincremental (desde PACIENTE_SEQ)
    NOMBRE              VARCHAR2(50)    NOT NULL,                            -- Nombre del paciente
    APELLIDO            VARCHAR2(50)    NOT NULL,                            -- Apellido del paciente
    RUT                 VARCHAR2(15)    NOT NULL,                            -- RUT chileno (único)
    TELEFONO            VARCHAR2(25),                                        -- Teléfono de contacto (opcional)
    EMAIL               VARCHAR2(100),                                       -- Email (opcional)
    FECHA_NACIMIENTO    VARCHAR2(10),                                        -- Fecha en formato yyyy-MM-dd
    DIRECCION           VARCHAR2(150),                                       -- Dirección de domicilio (opcional)
    CONSTRAINT PK_PACIENTE PRIMARY KEY (ID),                                 -- Clave primaria
    CONSTRAINT UK_PACIENTE_RUT UNIQUE (RUT)                                  -- RUT no se puede repetir
);

CREATE SEQUENCE PACIENTE_SEQ START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- ============================================================
-- TABLA: CITA_MEDICA
-- ============================================================
CREATE TABLE CITA_MEDICA (
    ID              NUMBER(19)      NOT NULL,                                -- PK autoincremental (desde CITA_MEDICA_SEQ)
    DOCTOR_ID       NUMBER(19)      NOT NULL,                                -- FK lógica hacia DOCTOR.ID
    PACIENTE_ID     NUMBER(19)      NOT NULL,                                -- FK lógica hacia PACIENTE.ID
    FECHA           VARCHAR2(10)    NOT NULL,                                -- Fecha de la cita (yyyy-MM-dd)
    HORA            VARCHAR2(5)     NOT NULL,                                -- Hora de la cita (HH:mm)
    MOTIVO          VARCHAR2(200)   NOT NULL,                                -- Motivo de la consulta
    ESTADO          VARCHAR2(15)    NOT NULL,                                -- PROGRAMADA / CANCELADA / COMPLETADA
    OBSERVACIONES   VARCHAR2(300),                                           -- Observaciones clínicas (opcional)
    CONSTRAINT PK_CITA_MEDICA PRIMARY KEY (ID),                              -- Clave primaria
    CONSTRAINT FK_CITA_DOCTOR    FOREIGN KEY (DOCTOR_ID)    REFERENCES DOCTOR(ID),    -- FK física hacia doctor
    CONSTRAINT FK_CITA_PACIENTE  FOREIGN KEY (PACIENTE_ID)  REFERENCES PACIENTE(ID),  -- FK física hacia paciente
    CONSTRAINT CK_CITA_ESTADO    CHECK (ESTADO IN ('PROGRAMADA','CANCELADA','COMPLETADA')) -- Valores permitidos
);

CREATE SEQUENCE CITA_MEDICA_SEQ START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- Índices útiles para las consultas del repositorio
CREATE INDEX IX_CITA_DOCTOR_FECHA_ESTADO  ON CITA_MEDICA (DOCTOR_ID, FECHA, ESTADO);
CREATE INDEX IX_CITA_PACIENTE             ON CITA_MEDICA (PACIENTE_ID);
