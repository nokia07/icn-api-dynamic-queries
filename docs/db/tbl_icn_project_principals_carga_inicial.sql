-- Carga inicial de la seguridad por proyecto (ejecutar una vez, después de tbl_icn_project_principals.sql y antes de
-- desplegar la versión de la API que la aplica). Sin ella, al desplegar nadie vería ningún proyecto en "Consultas":
-- da a cada proyecto que todavía no tenga grupos ni usuarios el grupo indicado, para conservar lo que se ve hoy.
--
-- &group_dn: el DN del grupo tal como lo ve WebSphere. Se obtiene con un usuario del grupo en
--   GET /icn-api-dynamic-queries/api/v1/me/identity → groups[].dnNormalized (o en el log de la API:
--   "Acceso al diseñador ...: grupos=[...]"). Si el grupo no tiene DN (registro de archivos), su nombre corto.
-- &group_display_name: el nombre que se muestra en la sección Seguridad (p. ej. ECMConsGral).
--
-- El nombre se guarda normalizado como lo compara la API (UserIdentity.normalize): minúsculas y sin espacios alrededor
-- de "," e "=". Se puede repetir sin duplicar: solo toca los proyectos sin filas.

INSERT INTO tbl_icn_project_principals (prj_id, ppr_type, ppr_name, ppr_display_name, ppr_created_by)
SELECT p.prj_id,
       'GROUP',
       REGEXP_REPLACE(LOWER(TRIM('&group_dn')), '\s*([,=])\s*', '\1'),
       '&group_display_name',
       'carga-inicial'
  FROM tbl_icn_projects p
 WHERE NOT EXISTS (SELECT 1 FROM tbl_icn_project_principals pp WHERE pp.prj_id = p.prj_id);

-- Revisar antes de confirmar:
SELECT p.prj_id, p.prj_name, pp.ppr_type, pp.ppr_name, pp.ppr_display_name
  FROM tbl_icn_projects p LEFT JOIN tbl_icn_project_principals pp ON pp.prj_id = p.prj_id
 ORDER BY p.prj_id;

-- COMMIT;
