[![](https://jitpack.io/v/drtshock/ObsidianDestroyer.svg)](https://jitpack.io/#drtshock/ObsidianDestroyer)

ObsidianDestroyer
===
By drtshock, squidicuz and a little bit from turt2live :3 We also love IntelliJ!


[![Discord](https://imgur.com/MFRRBn4.png)](https://discord.gg/zqGS9Zj)

## Lakuna port (5.0.2-lakuna.1)

Unofficial revival port for Paper 1.21.1 / Java 21, based on upstream 5.0.2
(last upstream push 2022-07-25). Original authorship and GPL-3.0 licensing
(LICENSE.txt) are unchanged.

Porting changes:
- Build against paper-api 1.21.1 (PaperMC repository), Java 21,
  maven-compiler-plugin 3.13.0, maven-shade-plugin 3.5.3.
- plugin.yml api-version raised to 1.21.
- EntityType renames: PRIMED_TNT -> TNT, MINECART_TNT -> TNT_MINECART,
  ENDER_CRYSTAL -> END_CRYSTAL.
- Synthetic EntityExplodeEvent / BlockExplodeEvent construction updated for
  the ExplosionResult (and BlockState) constructor parameters.

Usage
===
For complete info on how to use the plugin please visit https://github.com/drtshock/ObsidianDestroyer/wiki

Issues
===
Use the issue tracker here on Github for issues, or live chat always helps :)

We like Pull Requests :)

Development Builds
===
Development builds can be acquired at https://ci.ender.zone/job/ObsidianDestroyer/

![intellij](https://i.imgur.com/IAGkuC9.png)
