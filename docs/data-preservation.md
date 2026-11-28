# Data preservation

Target: MySQL, single Paper server. Central resource packs, separate Ranks, Kingdoms and Graves. Legacy rk_user.rowid is referenced by other tables and must remain unchanged. The new read-only PlayerService detects duplicate identities rather than silently selecting one. No schema writes or player registration are performed by this milestone.

Before migration, export schema and take a verified backup. Inspect duplicate UUIDs, orphaned foreign references and legacy rank values. Preserve rk_user, rk_grave, rk_death, rk_location, rk_profile, rk_kingdom, rk_kMember and legacy economy tables. MySQL DDL can implicitly commit; migrations need explicit recovery and version tracking rather than assuming transactional DDL.

Database is opt-in in config.yml. Use ROSE_DB_PASSWORD for credentials. Do not deploy against production yet. Player registration, migration runner, resource pack API and feature extraction remain pending.
