INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'report:team-tree:view', '团队层级树查看', '报表管理', '/reports/admin/team-tree', 'GET', '/admin/reports', 91
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'report:team-tree:view');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'report:commission-detail:view', '返佣明细查看', '报表管理', '/reports/admin/commission-details**', 'GET', '/admin/reports', 92
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'report:commission-detail:view');

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('report:team-tree:view', 'report:commission-detail:view')
WHERE role.code = 'SUPER_ADMIN'
  AND NOT EXISTS (
      SELECT 1 FROM admin_role_permissions existing
      WHERE existing.role_id = role.id AND existing.permission_id = permission.id
  );

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('report:team-tree:view', 'report:commission-detail:view')
WHERE role.code IN ('OPERATIONS', 'FINANCE')
  AND NOT EXISTS (
      SELECT 1 FROM admin_role_permissions existing
      WHERE existing.role_id = role.id AND existing.permission_id = permission.id
  );