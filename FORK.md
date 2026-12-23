# What this fork changes

A build of [Meteor Client](https://github.com/MeteorDevelopment/meteor-client) with a handful of
bug fixes and the calls home removed. Everything here sits on top of upstream's last build for
Minecraft 26.1.2 (`efb676db7`, build 42 on the Meteor maven), so it is a rebase away from vanilla
Meteor at any point.

This is **not** an official Meteor build. Releases are versioned `26.1.2-bephax.<n>` so they cannot
be mistaken for one.

## Bug fixes

The same fixes the 26.3 branch carries, limited to the bugs that exist on Minecraft 26.1.2.
Upstream no longer builds 26.1.2, so they stay here for good.

| Fix | PR |
|---|---|
| Proxy checker races on `isEmpty()`/`take()` and parks its workers, wedging refresh for the session | [#6625](https://github.com/MeteorDevelopment/meteor-client/pull/6625) |
| Blur closes its texture views but not the textures, leaking ~11 MB of VRAM per resize event | [#6626](https://github.com/MeteorDevelopment/meteor-client/pull/6626), merged upstream for 26.3 |
| A failed font load leaves the renderer destroyed, so every gui text draw throws until restart | [#6627](https://github.com/MeteorDevelopment/meteor-client/pull/6627), closed upstream, kept here |
| Chams leaves the polygon offset enabled when NoRender cancels a dead entity | [#6628](https://github.com/MeteorDevelopment/meteor-client/pull/6628), merged upstream for 26.3 |
| ElytraFly Bounce recasts when *any* living entity stops gliding, sending a stray packet | [#6629](https://github.com/MeteorDevelopment/meteor-client/pull/6629), merged upstream for 26.3 |
| Config saves are not atomic when `/tmp` is a separate mount, which truncates the file first | [#6630](https://github.com/MeteorDevelopment/meteor-client/pull/6630), merged upstream for 26.3 |
| ESP fade distance is squared twice, so the fade starts at 9 blocks on a setting of 3 | [#6631](https://github.com/MeteorDevelopment/meteor-client/pull/6631), merged upstream for 26.3 |
| Bold Italic fonts are saved as `"Bold Italic"` and loaded with `valueOf`, so they never persist | [#6632](https://github.com/MeteorDevelopment/meteor-client/pull/6632), merged upstream for 26.3 |
| Recoloured lightning uses the segment index as an x coordinate | [#6633](https://github.com/MeteorDevelopment/meteor-client/pull/6633), merged upstream for 26.2 |
| The enchantment name cache is the one cache not cleared on resource reload | [#6634](https://github.com/MeteorDevelopment/meteor-client/pull/6634), merged upstream for 26.3 |
| Hud text width counts the shadow offset twice, padding every shadowed element | [#6635](https://github.com/MeteorDevelopment/meteor-client/pull/6635), merged upstream for 26.3 |

## Network changes

These are deliberate local policy, not bugs, and are not going upstream.

**No cape fetching.** `Capes` no longer pulls the owner and texture lists from
`meteorclient.com`. Nothing is registered, so no capes render. This drops two requests per launch
and the account-to-cape lookup that comes with them.

**No online counter ping.** `OnlinePlayers` no longer posts to `meteorclient.com/api/online/ping`
every five minutes.

**No Discord rich presence.** `DiscordPresence` still computes its status text so the module and
its settings behave normally, but never opens the Discord IPC socket or publishes anything. The
module is otherwise untouched.

**Outbound requests are allowlisted.** `Http` refuses any request to a host that is not on a
short list (Mojang session and profile endpoints, TheAltening, and `bep.dek.to`) before a
connection is opened. Blocked requests come back as a failed response without throwing or reaching
the caller's error handler, so the features that need another host quietly do nothing: the addon
update markers on the title screen and the commits screen (GitHub), and `.name-history` (laby.net).

The point of the last one is that it fails closed: a future upstream feature that adds a new
endpoint gets blocked by default rather than silently starting to phone home after a rebase.

## Other fixes

Fixes this fork carries that are not in the table above.

- Trail crashed on particle types that need parameters
- Better Chat timestamps crashed on a fresh install until the seconds setting was changed once
- A bind with modifiers also toggled the module bound to the plain key (upstream merged this for 26.2)
- Nether and End waypoints and markers saved as `minecraft:the_nether`/`minecraft:the_end` loaded as Overworld once upstream stopped writing that form
- Xray hooked a Sodium fluid side check that Sodium 0.9.4-beta.1 removes; it now hooks the overload that 0.8.9, 0.9.2 and that beta all have
- Leaving a world could leave modules running in the main menu and crash the game, when a module switched others back on as it was turned off
- Crystal Aura kept attacking mobs that were already dead
- AntiAFK's random jumps could open an elytra by jumping again in mid-air
- A text box whose suggestions are wider than the box crashed the game
- The armor hud's durability numbers were drawn under the armor icons
- Flamethrower could not burn animals standing in grass on servers, left fires that burned the drops, and turned and clicked when there was nothing to do

## Later upstream fixes

Upstream stopped building Minecraft 26.1.2 at `efb676db7`. This branch also carries the upstream fixes and
small improvements made since then that apply to 26.1.2, cherry-picked with their original authors and
adapted where the code differs. `git log --grep "cherry picked from"` lists them, and so do the release
notes. Version updates, refactors, new modules and large rewrites were not taken.

The branch stays compatible with addons built against upstream's last 26.1.2 build: where a back-ported
change removed or changed something an addon can call, the old member is kept as a delegate.
One exception an addon can see: `Dimension.toString()` is the enum name again (`Dimension.toIdentifier()`
gives the `minecraft:` id), because the namespaced name was the bug. For the same reason upstream's chunk-aware
`BlockIterator` was not taken: it stops handing air-only chunk sections to callbacks that do not ask for them.

## Building

```bash
./gradlew build        # needs JDK 25, MC 26.1.2 is unobfuscated so there are no mappings
```

Releases are cut by `.github/workflows/release.yml`, run by hand from the Actions tab. It works
out the next version from the existing tags, checks that the version inside the jar matches the
tag, and writes the changelog from the commits this branch carries on top of upstream.
