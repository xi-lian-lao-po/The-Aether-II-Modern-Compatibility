# The Aether II Modern Compatibility (Unofficial)

Unofficial Minecraft 1.21.1 NeoForge compatibility add-on for [The Aether II](https://www.curseforge.com/minecraft/mc-mods/aether-ii) by The Aether Team.

- **Environment:** Java 21, NeoForge `21.1.267`, optional JEI `19.70.0.469`.
- **Original Archive Required:** This repository bundles no original textures, models, audio, or JARs. Place the unmodified [The Aether II 26.1.2-alpha.4.2 (NeoForge)](https://www.curseforge.com/minecraft/mc-mods/aether-ii/files/9517609) (`aether_ii-26.1.2-alpha.4.2-neoforge.jar`, SHA-256 `f4156bd72b4c85235aa81c571a54646fab264a015b9a44116fe7ccb427b3a2e4`, also on [Modrinth](https://modrinth.com/mod/JD2NSu5O/version/hVPk1MVE)) alongside the built add-on JAR in `mods/` on both client and server.
- **Build:** Run `.\gradlew.bat compileJava bootstrapClasses processResources` to verify compilation and resources, or `.\gradlew.bat compatJar` to build the outer release JAR (`build/libs/aether_ii_modern_compat-1.21.1-neoforge-*.jar`).

## License & Credits

- Source code is derived from [The Aether II](https://github.com/The-Aether-Team/The-Aether-II) (`26.1-develop`, commit `3d8c31b`), Nitrogen (`1.3.5`), and Cumulus (`2.0.15`) by The Aether Team, and is licensed under **GNU Lesser General Public License v3.0 (LGPL-3.0-only)** — see [LICENSE](LICENSE), [COPYING.LESSER](COPYING.LESSER), [COPYING](COPYING), and [NOTICE.txt](NOTICE.txt).
- All original assets (textures, models, sounds, localization, and data) remain **All Rights Reserved** by The Aether Team and are read locally at runtime from the player's own copy of the official mod.

---

# 天境 2 高版本兼容附属（非官方）

面向 Minecraft 1.21.1 NeoForge 的 [The Aether II（天境 2）](https://www.curseforge.com/minecraft/mc-mods/aether-ii) 非官方兼容工程。

- **开发环境**：Java 21、NeoForge `21.1.267`、可选联动 JEI `19.70.0.469`。
- **原包说明**：本仓库不包含任何原作贴图、模型、音频或原包 JAR。游玩时需自行从官方项目页下载未经修改的 [The Aether II 26.1.2-alpha.4.2（NeoForge）](https://www.curseforge.com/minecraft/mc-mods/aether-ii/files/9517609)（`aether_ii-26.1.2-alpha.4.2-neoforge.jar`，SHA-256 `f4156bd72b4c85235aa81c571a54646fab264a015b9a44116fe7ccb427b3a2e4`，亦可从 [Modrinth](https://modrinth.com/mod/JD2NSu5O/version/hVPk1MVE) 获取），并与本兼容附属外层成品 JAR 一同放入客户端与服务端的 `mods/` 根目录。
- **构建命令**：在仓库根目录执行 `.\gradlew.bat compileJava bootstrapClasses processResources` 验证编译与资源；执行 `.\gradlew.bat compatJar` 生成可分发的外层产物。

## 许可与来源

- 本项目代码基于 The Aether Team 发布的 LGPL-3.0 开源代码（The Aether II `26.1-develop` 提交 `3d8c31b`、Nitrogen `1.3.5` 与 Cumulus `2.0.15`）适配迁移至 Minecraft 1.21.1 NeoForge；代码按 [GNU LGPL v3.0](LICENSE)（`LGPL-3.0-only`）发布，详见 [COPYING.LESSER](COPYING.LESSER)、[COPYING](COPYING) 与 [NOTICE.txt](NOTICE.txt)。
- 原作贴图、模型、音频等资产版权归 The Aether Team 保留所有权利（All Rights Reserved），本仓库不对其进行打包或二次分发。
