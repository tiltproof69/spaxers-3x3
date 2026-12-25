# Contributing

Thanks for wanting to help!

- **Bugs and ideas:** open an [issue](https://github.com/tiltproof69/spaxers-3x3/issues/new/choose). Attach your `latest.log` or the crash report if there is one.
- **Questions:** ask on [Discord](https://discord.gg/tP9PZvUNjW).
- **Translations:** copy `en_us.json` from `src/main/resources/assets/spaxers/lang/` of the newest version, translate the texts (not the keys)
  and open a pull request. I copy it into the other versions.
- **Code:** every Minecraft version is its own project in its own folder, see [Building it yourself](README.md#building-it-yourself).
  Fix it in the version you play, I carry it over to the others. Keep pull requests small, one change each.

A few things that have to stay as they are:

- ids of items, blocks and enchantments. Worlds save them.
- the 3x3 asks for every single block: claims, spawn protection, the lists of protected blocks.
- a swing costs 1 durability and is as slow as its hardest block.
