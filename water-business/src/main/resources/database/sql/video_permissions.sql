-- 在 common-auth 的 PostgreSQL 权限库执行。
-- video_root 需替换为实际「视频管理」根菜单的 UUID_。
INSERT INTO ss_sys_menu (id, name, pid, icon, path, is_show, sort, type, component, permission, sys_id) VALUES
('video_device', '视频设备', 'video_root', 'icon-shexiangji', '/video/device', 1, 80, 4, 'views/video/device/index.vue', NULL, '0'),
('video_org_tree', '视频组织树查询', 'video_device', NULL, NULL, 0, 1, 4, NULL, 'video:org:tree', '0'),
('video_org_save', '视频组织设备保存', 'video_device', NULL, NULL, 0, 2, 4, NULL, 'video:org:save', '0'),
('video_org_delete', '视频组织设备删除', 'video_device', NULL, NULL, 0, 3, 4, NULL, 'video:org:delete', '0'),
('video_platform_list', '视频平台配置查询', 'video_device', NULL, NULL, 0, 4, 4, NULL, 'video:platform:list', '0'),
('video_platform_save', '视频平台配置保存', 'video_device', NULL, NULL, 0, 5, 4, NULL, 'video:platform:save', '0'),
('video_platform_delete', '视频平台配置删除', 'video_device', NULL, NULL, 0, 6, 4, NULL, 'video:platform:delete', '0'),
('video_platform_connect', '视频平台连接测试', 'video_device', NULL, NULL, 0, 7, 4, NULL, 'video:platform:connect', '0'),
('video_platform_sync', '视频设备同步', 'video_device', NULL, NULL, 0, 8, 4, NULL, 'video:platform:sync', '0'),
('video_platform_sync_logs', '视频同步历史查询', 'video_device', NULL, NULL, 0, 9, 4, NULL, 'video:platform:syncLogs', '0')
ON CONFLICT (id) DO UPDATE SET NAME = EXCLUDED.NAME, PID = EXCLUDED.PID, PATH = EXCLUDED.PATH, COMPONENT = EXCLUDED.COMPONENT, PERMISSION = EXCLUDED.PERMISSION;

INSERT INTO ss_sys_roles_menus (id, menu_id, role_id) VALUES
('rm_video_device_1', 'video_device', '1'),
('rm_video_org_tree_1', 'video_org_tree', '1'),
('rm_video_org_save_1', 'video_org_save', '1'),
('rm_video_org_delete_1', 'video_org_delete', '1'),
('rm_video_platform_list_1', 'video_platform_list', '1'),
('rm_video_platform_save_1', 'video_platform_save', '1'),
('rm_video_platform_delete_1', 'video_platform_delete', '1'),
('rm_video_platform_connect_1', 'video_platform_connect', '1'),
('rm_video_platform_sync_1', 'video_platform_sync', '1'),
('rm_video_platform_sync_logs_1', 'video_platform_sync_logs', '1')
ON CONFLICT (id) DO UPDATE SET ROLE_ID = EXCLUDED.ROLE_ID;
