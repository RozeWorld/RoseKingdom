# MySQL migration contract

Obtain MigrationService through RoseAPI.findService on the server thread. Call migrate with a stable plugin namespace and the complete ordered list of migrations, beginning at version 1. Each Migration contains one trusted SQL statement (not a multi-statement script). Wait for the returned future before enabling database-dependent features; schedule Bukkit operations on the server thread.

History uses SHA-256 checksums, namespace-scoped MySQL advisory locks and pending/applied states. MySQL DDL is not transactional. A failed or interrupted migration deliberately blocks subsequent migrations until an administrator inspects the actual schema and repairs the history after backup. Never automatically delete pending rows. Do not edit applied migrations. This milestone registers the service but does not execute migrations automatically or modify legacy tables. Integration testing against MySQL is required before deployment.
