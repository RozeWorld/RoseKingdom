# Player registration

PlayerService.register(UUID, name) is asynchronous. It retains existing row IDs, join dates, ranks and vanish flags, updating only the current name. New identities receive the legacy DEFAULT rank placeholder. A UUID-specific MySQL advisory lock serializes registration by this framework; legacy writers do not honor this lock, so do not run old and new implementations together. Duplicate UUIDs fail explicitly. PlayerSchema supplies a non-destructive initial migration for fresh installations. Existing tables are not altered by CREATE TABLE IF NOT EXISTS.

This milestone does not yet invoke registration from login events or automatically run PlayerSchema migrations. No cache is exposed until lifecycle and invalidation are implemented. Integration testing with MySQL is required.
