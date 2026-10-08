-- SSO：pnkx 统一登录账号关联（手动执行）
ALTER TABLE `users`
    ADD COLUMN `sso_id` VARCHAR(64) NULL COMMENT 'pnkx 统一登录ID（OIDC sub）' AFTER `open_id`;

CREATE UNIQUE INDEX `uk_users_sso_id` ON `users` (`sso_id`);
