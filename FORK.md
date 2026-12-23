# What this fork changes

A build of [Meteor Client](https://github.com/MeteorDevelopment/meteor-client) with the calls home
removed, on top of upstream's last build for Minecraft 1.21.4 (`a96efdcdd`, build 42 on the Meteor
maven). It carries the fixes below, the network changes, and the later upstream commits that apply
to 1.21.4, features included, back-ported from 1.21.5 through `master`; the exact list is in each
release's notes.

This is **not** an official Meteor build. Releases are versioned `1.21.4-bephax.<n>` so they cannot
be mistaken for one.

## Bug fixes

The fixes this fork sent upstream as pull requests, limited to the bugs that exist on Minecraft
1.21.4. Upstream no longer builds 1.21.4, so they stay here for good.

| Fix | PR |
|---|---|
| Proxy checker races on `isEmpty()`/`take()` and parks its workers, wedging refresh for the session | [#6625](https://github.com/MeteorDevelopment/meteor-client/pull/6625) |
| A failed font load leaves the renderer destroyed, so every gui text draw throws until restart | [#6627](https://github.com/MeteorDevelopment/meteor-client/pull/6627), closed upstream, kept here |
| Chams leaves the polygon offset enabled when NoRender cancels a dead entity | [#6628](https://github.com/MeteorDevelopment/meteor-client/pull/6628), merged upstream for 26.3 |
| ElytraFly Bounce recasts when *any* living entity stops gliding, sending a stray packet | [#6629](https://github.com/MeteorDevelopment/meteor-client/pull/6629), merged upstream for 26.3 |
| Config saves copy a temp file over the old one, truncating it first, so a crash mid-save loses the config | [#6630](https://github.com/MeteorDevelopment/meteor-client/pull/6630), merged upstream for 26.3 |
| ESP fade distance is squared twice, so the fade starts at 9 blocks on a setting of 3 | [#6631](https://github.com/MeteorDevelopment/meteor-client/pull/6631), merged upstream for 26.3 |
| Bold Italic fonts are saved as `"Bold Italic"` and loaded with `valueOf`, so they never persist | [#6632](https://github.com/MeteorDevelopment/meteor-client/pull/6632), merged upstream for 26.3 |
| The enchantment name cache is the one cache not cleared on resource reload | [#6634](https://github.com/MeteorDevelopment/meteor-client/pull/6634), merged upstream for 26.3 |
| Hud text width counts the shadow offset twice, padding every shadowed element | [#6635](https://github.com/MeteorDevelopment/meteor-client/pull/6635), merged upstream for 26.3 |

## Other fixes

Fixes this fork carries that are not in the table above.

- Trail crashed on particle types that need parameters
- Better Chat timestamps crashed on a fresh install until the seconds setting was changed once
- A bind with modifiers also toggled the module bound to the plain key (upstream merged this for 26.2)
- The Sodium fluid opacity hook failed outside the dev environment, because its unmapped target descriptor never matched production Sodium
- AutoEat never ate from the offhand, and BowSpam and `.drop` swapped a hotbar slot for an offhand stack, after back-ports that read the offhand as inventory index 40 (`SlotUtils.OFFHAND` stays 45 here)
- Leaving a world could leave modules running in the main menu and crash the game, when a module switched others back on as it was turned off
- Crystal Aura kept attacking mobs that were already dead
- AntiAFK's random jumps could open an elytra by jumping again in mid-air
- Flamethrower could not burn animals standing in grass on servers, left fires that burned the drops, and turned and clicked when there was nothing to do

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
short list (Mojang session and profile endpoints, the Microsoft and Xbox Live sign-in hosts
that this version's account login goes through, TheAltening, and `bep.dek.to`) before a
connection is opened. Blocked requests come back as a failed response without throwing or reaching
the caller's error handler, so the features that need another host quietly do nothing: the addon
update markers on the title screen and the commits screen (GitHub), and `.name-history` (laby.net).

The point of the last one is that it fails closed: a future upstream feature that adds a new
endpoint gets blocked by default rather than silently starting to phone home after a rebase.

## Later upstream fixes

Upstream stopped building Minecraft 1.21.4 at `a96efdcdd`. This branch also carries the upstream fixes and
small improvements made since then that apply to 1.21.4, cherry-picked with their original authors and
adapted where the code differs. `git log --grep "cherry picked from"` lists them, and so do the release
notes. Version updates, refactors and large rewrites were not taken.

The branch stays compatible with addons built against upstream's last 1.21.4 build: where a back-ported
change removed or changed something an addon can call, the old member is kept as a delegate. A few
upstream changes were left out on purpose:

- `SlotUtils.OFFHAND` stays 45, and AutoEat still prefers hotbar food unless the offhand food is better.
- Upstream's Surround rewrite is not taken, because addons hook the old Surround methods.
- The sign-edit translation protection stays. Upstream later removed it; this build still hides meteor-client translation keys from servers that probe for them with signs.
- Particle list settings keep offering simple particles only; upstream later offered every particle type, which addons for this version do not expect.
- `BlockIterator` keeps visiting every position in range; upstream later made it skip chunk sections that hold only air unless a callback asks for them, which addons for this version do not expect.

## Building

```bash
./gradlew build        # needs JDK 21, MC 1.21.4 is obfuscated and built with Yarn mappings
```

Releases are cut by `.github/workflows/release.yml`, run by hand from the Actions tab. It works
out the next version from the existing tags, checks that the version inside the jar matches the
tag, and writes the changelog from the commits this branch carries on top of upstream.
