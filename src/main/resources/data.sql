-- ============================================================
-- data.sql - Datos iniciales del microservicio citas-medicas
-- ============================================================

-- ============================================================
-- DOCTORES (4 registros)
-- ============================================================
INSERT INTO DOCTOR (ID, NOMBRE, APELLIDO, ESPECIALIDAD, TELEFONO, EMAIL, CONSULTORIO, DISPONIBLE)
VALUES (DOCTOR_SEQ.NEXTVAL, 'Juan',   'Pérez',    'Cardiología',      '+56911111111', 'juan.perez@clinica.cl',   'Consulta 101', 1);

INSERT INTO DOCTOR (ID, NOMBRE, APELLIDO, ESPECIALIDAD, TELEFONO, EMAIL, CONSULTORIO, DISPONIBLE)
VALUES (DOCTOR_SEQ.NEXTVAL, 'María',  'Gómez',    'Pediatría',        '+56922222222', 'maria.gomez@clinica.cl',  'Consulta 102', 1);

INSERT INTO DOCTOR (ID, NOMBRE, APELLIDO, ESPECIALIDAD, TELEFONO, EMAIL, CONSULTORIO, DISPONIBLE)
VALUES (DOCTOR_SEQ.NEXTVAL, 'Pedro',  'López',    'Traumatología',    '+56933333333', 'pedro.lopez@clinica.cl',  'Consulta 103', 1);

INSERT INTO DOCTOR (ID, NOMBRE, APELLIDO, ESPECIALIDAD, TELEFONO, EMAIL, CONSULTORIO, DISPONIBLE)
VALUES (DOCTOR_SEQ.NEXTVAL, 'Laura',  'Martínez','Dermatología',     '+56944444444', 'laura.martinez@clinica.cl','Consulta 104', 0);

-- ============================================================
-- PACIENTES (4 registros)
-- ============================================================
INSERT INTO PACIENTE (ID, NOMBRE, APELLIDO, RUT, TELEFONO, EMAIL, FECHA_NACIMIENTO, DIRECCION)
VALUES (PACIENTE_SEQ.NEXTVAL, 'Ana',     'Rodríguez', '15123456-7', '+56955555555', 'ana.rodriguez@mail.cl',    '1990-05-15', 'Av. Providencia 123, Santiago');

INSERT INTO PACIENTE (ID, NOMBRE, APELLIDO, RUT, TELEFONO, EMAIL, FECHA_NACIMIENTO, DIRECCION)
VALUES (PACIENTE_SEQ.NEXTVAL, 'Carlos',  'Silva',     '16234567-8', '+56966666666', 'carlos.silva@mail.cl',     '1985-08-22', 'Calle Moneda 456, Santiago');

INSERT INTO PACIENTE (ID, NOMBRE, APELLIDO, RUT, TELEFONO, EMAIL, FECHA_NACIMIENTO, DIRECCION)
VALUES (PACIENTE_SEQ.NEXTVAL, 'Sofía',   'Vargas',    '17345678-9', '+56977777777', 'sofia.vargas@mail.cl',     '1992-12-03', 'Av. Las Condes 789, Las Condes');

INSERT INTO PACIENTE (ID, NOMBRE, APELLIDO, RUT, TELEFONO, EMAIL, FECHA_NACIMIENTO, DIRECCION)
VALUES (PACIENTE_SEQ.NEXTVAL, 'Diego',   'Fuentes',   '18456789-0', '+56988888888', 'diego.fuentes@mail.cl',    '1988-03-30', 'Calle Ñuñoa 321, Ñuñoa');

-- ============================================================
-- CITAS MEDICAS (4 registros)
-- Asumimos IDs: doctores 1..4 y pacientes 1..4
-- ============================================================
INSERT INTO CITA_MEDICA (ID, DOCTOR_ID, PACIENTE_ID, FECHA, HORA, MOTIVO, ESTADO, OBSERVACIONES)
VALUES (CITA_MEDICA_SEQ.NEXTVAL, 1, 1, '2026-05-10', '09:00', 'Control anual de presión arterial',  'PROGRAMADA', NULL);

INSERT INTO CITA_MEDICA (ID, DOCTOR_ID, PACIENTE_ID, FECHA, HORA, MOTIVO, ESTADO, OBSERVACIONES)
VALUES (CITA_MEDICA_SEQ.NEXTVAL, 2, 2, '2026-05-11', '10:30', 'Consulta pediátrica de rutina',       'PROGRAMADA', NULL);

INSERT INTO CITA_MEDICA (ID, DOCTOR_ID, PACIENTE_ID, FECHA, HORA, MOTIVO, ESTADO, OBSERVACIONES)
VALUES (CITA_MEDICA_SEQ.NEXTVAL, 3, 3, '2026-05-12', '15:00', 'Dolor en rodilla derecha',            'COMPLETADA', 'Se indica kinesioterapia por 4 semanas');

INSERT INTO CITA_MEDICA (ID, DOCTOR_ID, PACIENTE_ID, FECHA, HORA, MOTIVO, ESTADO, OBSERVACIONES)
VALUES (CITA_MEDICA_SEQ.NEXTVAL, 1, 4, '2026-05-13', '11:00', 'Evaluación cardiológica preoperatoria','CANCELADA', 'Paciente reagenda por viaje');

COMMIT;
