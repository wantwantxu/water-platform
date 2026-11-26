# Security notes for open-source use

This repository is published with **demo placeholders only**. Before deploying anywhere:

1. Replace all `YOUR_*` / `CHANGE_ME` / `*****` values in:
   - `water-business/src/main/resources/application*.yml`
   - `notify-configs.yml` / `notify-templates.yml` / `video-configs.yml`
   - video client classes under `com.bixww.video.*`
2. Prefer environment variables or a secret manager for production credentials.
3. **Rotate** any credentials that ever appeared in private copies of this project (Aliyun SMS, WeChat, Hikvision, EZVIZ, DB, JWT, etc.). Publishing a scrubbed tree does not revoke previously leaked keys.
4. Keep `application-local.yml` / `.env` out of git (see root `.gitignore`).
5. Do not commit `target/`, `logs/`, or `ehcache/`.
