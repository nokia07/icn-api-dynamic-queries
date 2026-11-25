-- Grupos y usuarios que ven y ejecutan cada proyecto en el feature "Consultas" del plug-in de ICN (seguridad por
-- proyecto: las consultas de un proyecto heredan su acceso).
-- La API icn-api-dynamic-queries (ProjectAccessService) los compara con el usuario y sus grupos en WebSphere, igual que
-- tbl_icn_designer_groups: lo que importa es el nombre tal como lo ve WAS. Los registros los crea el diseñador desde la
-- sección Seguridad del diálogo de proyectos (PUT /api/v1/project/{id}/principals), con lo que devuelve la búsqueda en
-- el registro de usuarios de WAS (GET /api/v1/directory/search); nadie escribe DN a mano.
-- Un proyecto sin filas ACTIVE no lo ve nadie en "Consultas". Los cambios aplican en la siguiente solicitud (no hay caché).
-- Debe crearse en el mismo esquema que tbl_icn_projects (el del usuario del datasource jdbc/GeneraConsDinaDS).

CREATE TABLE tbl_icn_project_principals (
    ppr_id           NUMBER GENERATED ALWAYS AS IDENTITY,
    prj_id           NUMBER                            NOT NULL,
    ppr_type         VARCHAR2(10)                      NOT NULL,
    ppr_name         VARCHAR2(1024)                    NOT NULL,
    ppr_display_name VARCHAR2(256),
    ppr_status       VARCHAR2(10)  DEFAULT 'ACTIVE'    NOT NULL,
    ppr_created_at   TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
    ppr_created_by   VARCHAR2(256),
    CONSTRAINT pk_icn_project_principals PRIMARY KEY (ppr_id),
    CONSTRAINT fk_icn_project_principals_prj FOREIGN KEY (prj_id) REFERENCES tbl_icn_projects (prj_id) ON DELETE CASCADE,
    CONSTRAINT ck_icn_project_principals_type CHECK (ppr_type IN ('USER', 'GROUP')),
    CONSTRAINT ck_icn_project_principals_sts CHECK (ppr_status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uq_icn_project_principals UNIQUE (prj_id, ppr_type, ppr_name)
);

COMMENT ON TABLE tbl_icn_project_principals IS 'Grupos o usuarios que ven y ejecutan un proyecto en Consultas (plug-in de ICN)';
COMMENT ON COLUMN tbl_icn_project_principals.ppr_id IS 'Identificador';
COMMENT ON COLUMN tbl_icn_project_principals.prj_id IS 'Proyecto (tbl_icn_projects.prj_id); al borrarlo se borran sus filas';
COMMENT ON COLUMN tbl_icn_project_principals.ppr_type IS 'USER: un usuario; GROUP: un grupo del directorio';
COMMENT ON COLUMN tbl_icn_project_principals.ppr_name IS 'DN (o nombre corto/de inicio de sesión si no tiene DN) tal como lo ve WebSphere, normalizado: minúsculas y sin espacios alrededor de "," e "="';
COMMENT ON COLUMN tbl_icn_project_principals.ppr_display_name IS 'Nombre que se muestra en la sección Seguridad';
COMMENT ON COLUMN tbl_icn_project_principals.ppr_status IS 'ACTIVE: da acceso; INACTIVE: se ignora';
COMMENT ON COLUMN tbl_icn_project_principals.ppr_created_at IS 'Fecha de creación';
COMMENT ON COLUMN tbl_icn_project_principals.ppr_created_by IS 'Usuario que lo agregó';

-- Ejemplo (normalmente lo hace el diseñador desde ICN):
-- INSERT INTO tbl_icn_project_principals (prj_id, ppr_type, ppr_name, ppr_display_name)
--   VALUES (1, 'GROUP', 'cn=ecmconsgral,ou=grupos,o=empresa', 'ECMConsGral');
-- COMMIT;
