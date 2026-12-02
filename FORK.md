# What this fork changes

A build of [Meteor Client](https://github.com/MeteorDevelopment/meteor-client) with a handful of
bug fixes and the calls home removed. Everything here sits on top of upstream `master`, so it is
a rebase away from vanilla Meteor at any point.

This is **not** an official Meteor build. Releases are versioned `26.3-bephax.<n>` so they cannot
be mistaken for one.

## Bug fixes

All of these were sent upstream as pull requests. They live here so the fixes are usable
before they are merged, and they will be dropped from this branch as they land.

| Fix | PR |
|---|---|
| Map hud element scaled by the gui scale twice, so it cannot be positioned at any scale other than 1 | [#6624](https://github.com/MeteorDevelopment/meteor-client/pull/6624), merged upstream |
| Proxy checker races on `isEmpty()`/`take()` and parks its workers, wedging refresh for the session | [#6625](https://github.com/MeteorDevelopment/meteor-client/pull/6625) |
| Blur closes its texture views but not the textures, leaking ~11 MB of VRAM per resize event | [#6626](https://github.com/MeteorDevelopment/meteor-client/pull/6626) |
| A failed font load leaves the renderer destroyed, so every gui text draw throws until restart | [#6627](https://github.com/MeteorDevelopment/meteor-client/pull/6627), closed upstream, kept here |
| Chams leaves the polygon offset enabled when NoRender cancels a dead entity | [#6628](https://github.com/MeteorDevelopment/meteor-client/pull/6628), merged upstream |
| ElytraFly Bounce recasts when *any* living entity stops gliding, sending a stray packet | [#6629](https://github.com/MeteorDevelopment/meteor-client/pull/6629), merged upstream |
| Config saves are not atomic when `/tmp` is a separate mount, which truncates the file first | [#6630](https://github.com/MeteorDevelopment/meteor-client/pull/6630) |
| ESP fade distance is squared twice, so the fade starts at 9 blocks on a setting of 3 | [#6631](https://github.com/MeteorDevelopment/meteor-client/pull/6631), merged upstream after this branch's base |
| Bold Italic fonts are saved as `"Bold Italic"` and loaded with `valueOf`, so they never persist | [#6632](https://github.com/MeteorDevelopment/meteor-client/pull/6632), merged upstream |
| The enchantment name cache is the one cache not cleared on resource reload | [#6634](https://github.com/MeteorDevelopment/meteor-client/pull/6634), merged upstream |
| Hud text width counts the shadow offset twice, padding every shadowed element | [#6635](https://github.com/MeteorDevelopment/meteor-client/pull/6635), merged upstream |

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

Fixes this fork carries that are not in the table above. The ones with a link were sent upstream later.

- Caps Lock and Num Lock, which 26.3 reports in every key event, were recorded as modifiers of a bind ([#6850](https://github.com/MeteorDevelopment/meteor-client/pull/6850))
- Left Control and left Shift did not count as modifier keys when binding ([#6851](https://github.com/MeteorDevelopment/meteor-client/pull/6851))
- The keyboard hud read key state wrongly and drew the menu, ISO and A to D keys from the wrong codes (the menu and ISO keys: [#6852](https://github.com/MeteorDevelopment/meteor-client/pull/6852))
- NoRender's block particle setting also muted the block breaking sound ([#6853](https://github.com/MeteorDevelopment/meteor-client/pull/6853))
- HandView and ItemPhysics rotations accumulated every frame ([#6854](https://github.com/MeteorDevelopment/meteor-client/pull/6854))
- Trail crashed on particle types that need parameters (upstream fixed it later as well; this branch keeps its own version)
- Better Chat timestamps crashed on a fresh install until the seconds setting was changed once
- Xray's fluid mixin crashed on world join with Sodium 0.9.3, which removed the `isFluidSideExposed` overload it hooked
- Binds loaded from a pre-26.3 config put right click on the middle button and middle click on the right one ([#6855](https://github.com/MeteorDevelopment/meteor-client/pull/6855), merged upstream)
- Nether and End waypoints and markers saved as `minecraft:the_nether`/`minecraft:the_end` loaded as Overworld once upstream stopped writing that form ([#6856](https://github.com/MeteorDevelopment/meteor-client/pull/6856))
- The armor hud's durability numbers were drawn under the armor icons with the custom font on ([#6849](https://github.com/MeteorDevelopment/meteor-client/pull/6849))

## Later upstream fixes

This branch sits on upstream `master` at `e3a2e7796`. It also carries the upstream fixes made on `master` since
then, cherry-picked with their original authors and adapted where the code differs. `git log --grep "cherry picked from"`
lists them, and so do the release notes. Upstream's own outline fix replaced this fork's earlier fix for entity shaders
running `LevelRenderer#executeOutline` outside the main pass.

## Compatibility with earlier builds of this fork

Upstream's own 26.3 moved CrystalAura's swing modes to `utils.player.SwingMode`. Addons were built against
the earlier 26.3 builds of this fork, so `CrystalAura.swingMode` stays a `Setting<CrystalAura.SwingMode>`
and `Input.modifiersMatch` stays. An addon built against upstream's 26.3 that reads `CrystalAura.swingMode`
as `utils.player.SwingMode` will not work with this build. Upstream also changed `BlockUtils.interact` to
return an `InteractionResult`, so an addon that calls the old `void` version needs a rebuild.

The later upstream fixes change two things an addon can see. `Dimension.toString()` is the enum name again and
`Dimension.toIdentifier()` gives the `minecraft:` id. `BlockIterator` now skips chunk sections that hold only air
unless something calls `BlockIterator.iCareAboutAirBlocks()` in that tick before registering, and it visits blocks
section by section instead of column by column.

## Building

```bash
./gradlew build        # needs JDK 25, MC 26.3 is unobfuscated so there are no mappings
```

Releases are cut by `.github/workflows/release.yml`, run by hand from the Actions tab. It works
out the next version from the existing tags, checks that the version inside the jar matches the
tag, and writes the changelog from the commits this branch carries on top of upstream.
