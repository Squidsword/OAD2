# OAD2

## Live testing with Max

A local dev server with RCON, so you can run commands while Max plays. Client and server must be the same loader.

Always use Fabric. It starts and recompiles faster, so quick changes turn around sooner. Use NeoForge only when Max asks or the change is NeoForge-specific.

1. Server: run `./gradlew --console=plain :fabric:runServer > /tmp/oad2-server.log 2>&1` in the background. Wait for `RCON running on 127.0.0.1:25575`.
2. Client: `docs/dev/run-client.sh fabric` launches as Dev, joins localhost, and moves the window to the right monitor.
3. Commands: `docs/dev/rcon.py fabric "op Dev" "tp Dev 0 200 0"`. Quote each command as one argument.
4. Stop with `docs/dev/rcon.py fabric stop` so the world saves. Killing the process skips the save.

`fabric/runs/server/server.properties` needs `server-ip=127.0.0.1`, `enable-rcon=true`, an `rcon.password` and `online-mode=false`. Keep the server bound to localhost and the whitelist off (`whitelist off`). With `online-mode=false`, `whitelist add Dev` stores the real Mojang account's UUID, which isn't Dev's offline one. For the same reason, run `op Dev` only once Dev is online. `level-name` picks the world.

NeoForge works the same way with `:neoforge:runServer`, `neoforge/runs/server` and `neoforge` in place of `fabric` in the scripts. NeoForge ignores `--args`, so `run-client.sh` passes them through `docs/dev/client.init.gradle`. Its world is `oad1-migrate`, a copy of the OAD1 test world at `~/repos/OresAboveDiamonds/run/migrate-world`.

## Checks

- Unit tests: `./gradlew --console=plain build`
- Gametests: `./gradlew --console=plain -I docs/dev/gametest.init.gradle :neoforge:runGameTestServer`, then `:fabric:runGameTest` with the same init script. Without it, Fabric's task isn't found.
- Join benchmark: `docs/dev/bench-join.sh` joins a fresh world as Dev, records vanilla's 10 second `/perf`, and prints tick times and OAD2's `oad2_*` profiler sections. The Fabric dev server must be stopped first.
- Lang, recipes, tags and models come from `tools/generate_resources.py`. Edit it, then run `python3 tools/generate_resources.py .`. Never hand-edit `en_us.json`.

`docs/` is gitignored, so the scripts above are local only.
