# What this fork changes

A build of [Meteor Client](https://github.com/MeteorDevelopment/meteor-client) with a couple of
bug fixes and the calls home removed. Everything here sits on top of upstream `master` and
upstream's 26.4 update ([#6877](https://github.com/MeteorDevelopment/meteor-client/pull/6877)),
which is not merged there yet.

This is **not** an official Meteor build. Releases are versioned `26.4.1-bephax.<n>` so they cannot
be mistaken for one. Minecraft 26.4 is accepted as well.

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
- Text boxes never started SDL text input, so typing into any Meteor text box did nothing
- The 26.4 update left line smoothing out, so tracers and box outlines had hard edges. They are
  smoothed again with the OpenGL backend. The Vulkan backend, which Minecraft picks by default since
  26.4, has never smoothed them
- Leaving the game inside a rotation callback crashed the next tick handler
- Chams with its shader set to None made raw OpenGL calls, which abort the game on the Vulkan
  backend. They are gone. They had no effect on OpenGL either: without a shader, chams does not show
  entities through walls on any backend
- With silent movement correction, Baritone walked where the camera looked instead of along its path
  while a module rotated and free look was on
- The 26.4 update clamps with `Math.clamp`, which throws when the bounds cross. With the theme's scale
  at a value such as 1.1, about half of all windows crashed as soon as they were drawn. So did a slider
  whose setting starts above the end of the slider, a text box whose suggestions are wider than the box, and
  dragging a HUD selection larger than the window
- With Minecraft's GUI scale above 1, scrolling or a new layout lost track of the mouse, so the next
  click did nothing or hit another widget until the mouse moved
- No Slow's fluid drag and Flight's Velocity mode did nothing in fluids: the player moved in water as
  if it were lava
- Collisions' ignore-border did not reach the check whether the player fits, so sneaking and standing
  up failed at the world border
- `.fov` stops at 135, as the camera does since 26.4.1
- Since 26.4 a click on a button next to a container, Inventory Tweaks' Steal and Dump included, goes on as a
  click outside of it, and with a stack on the cursor it threw the stack. The click and its release end at the
  button again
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

An addon built for 26.3 has to be ported to 26.4.1. To keep that small, the members this fork kept on
26.3 stay here: `CrystalAura.swingMode` is a `Setting<CrystalAura.SwingMode>`, where upstream uses
`utils.player.SwingMode`, and `Input.modifiersMatch` exists. An addon built against upstream that
reads `CrystalAura.swingMode` as `utils.player.SwingMode` will not work with this build.

## Building

```bash
./gradlew build               # needs JDK 25, MC 26.4.1 is unobfuscated so there are no mappings
./gradlew publishToMavenLocal  # addon builds resolve meteordevelopment:meteor-client:26.4.1-SNAPSHOT from ~/.m2
```

Releases are cut by `.github/workflows/release.yml`, run by hand from the Actions tab. It works
out the next version from the existing tags, checks that the version inside the jar matches the
tag, and writes the changelog from the commits this branch carries on top of upstream.
