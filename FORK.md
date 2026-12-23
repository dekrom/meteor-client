# What this fork changes

A build of [Meteor Client](https://github.com/MeteorDevelopment/meteor-client) with a couple of
bug fixes and the calls home removed. Everything here sits on top of upstream `master`, so it is
a rebase away from vanilla Meteor at any point.

This is **not** an official Meteor build. Releases are versioned `26.3-bephax.<n>` so they cannot
be mistaken for one.

## Bug fixes

These were sent upstream as pull requests and are kept here until they land.

| Fix | PR |
|---|---|
| Proxy checker races on `isEmpty()`/`take()` and parks its workers, wedging refresh for the session | [#6625](https://github.com/MeteorDevelopment/meteor-client/pull/6625) |
| A failed font load leaves the renderer destroyed, so every gui text draw throws until restart | [#6627](https://github.com/MeteorDevelopment/meteor-client/pull/6627), closed upstream, kept here |

## Other fixes

- Better Chat timestamps crashed on a fresh install until the seconds setting was changed once
- The keyboard hud always drew the key that opens the modules screen as held, and read it as a mouse button
  when it was A to D
- The Super keys did not count as the Super modifier in the event of their own press and release
- Text boxes never started SDL text input, so typing into any Meteor text box did nothing on 26.3
- A text box whose suggestions are wider than the box crashed the game
- Leaving the game inside a rotation callback crashed the next tick handler
- With silent movement correction, Baritone walked where the camera looked instead of along its path
  while a module rotated and free look was on
- Silent movement correction left the keys it had turned in Highway Builder's input, so with rotations on the
  builder stood still or walked sideways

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

## Compatibility with earlier builds of this fork

Upstream's own 26.3 moved CrystalAura's swing modes to `utils.player.SwingMode`. Addons were built
against the earlier 26.3 builds of this fork, so `CrystalAura.swingMode` stays a
`Setting<CrystalAura.SwingMode>` and `Input.modifiersMatch` stays. An addon built against upstream's
26.3 that reads `CrystalAura.swingMode` as `utils.player.SwingMode` will not work with this build.
Upstream also changed `BlockUtils.interact` to return an `InteractionResult`, so an addon that
calls the old `void` version needs a rebuild.

## Building

```bash
./gradlew build               # needs JDK 25, MC 26.3 is unobfuscated so there are no mappings
./gradlew publishToMavenLocal  # addon builds resolve meteordevelopment:meteor-client:26.3-SNAPSHOT from ~/.m2
```

Releases are cut by `.github/workflows/release.yml`, run by hand from the Actions tab. It works
out the next version from the existing tags, checks that the version inside the jar matches the
tag, and writes the changelog from the commits this branch carries on top of upstream.
