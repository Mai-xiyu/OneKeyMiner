# Compatibility and verification matrix

## 1.7.0 local checks

Root `build` passed for 1.12.2, 1.16.5 and 1.18.1 with both loaders, and
for 1.18.2 as a shared-build regression. The six target JARs identify the mod
as 1.7.0. The Java column below describes the compiled mod classes. Development
server checks used clean run directories and stopped at the EULA prompt.

| Minecraft | Java | Fabric | Forge |
| --- | --- | --- | --- |
| 1.12.2 | 8 | Legacy Fabric API 1.13.5+1.12.2, 17 JUnit tests passed, 5 registry and interaction tests also passed on the server side. Loader listed 1.7.0. | 14.23.5.2864, reobfuscated JAR inspected. The server printed the EULA prompt, then Gradle 4.9 lost daemon communication and returned 1. This also occurred on the unmodified 1.6.9 baseline. |
| 1.16.5 | 8 | Fabric API 0.42.0+1.16, 11 JUnit tests passed. Loader listed 1.7.0. | 36.2.40, development server discovered 1.7.0. On Java 8 the production entry point initialized with the Forge library set that failed on 1.6.9 with missing `org.slf4j.LoggerFactory`. |
| 1.18.1 | 17 | Fabric API 0.46.6+1.18, 11 JUnit tests passed. Loader listed 1.7.0. | 39.0.45, development server discovered 1.7.0. |

Each Fabric count includes the same ten shared tests run separately by
`:common:check`. Legacy Fabric tests exercise key registration and rebinding
without a window. Its permissions API logged a missing `ExecuteCommand_1Mixin`
target in the development environment. No world startup, manual controls,
rendering, multiplayer, drop accounting or third-party protection checks
were completed for 1.7.0.

## Earlier verification

The following results belong to earlier builds and do not establish 1.7.0
gameplay compatibility.

| Minecraft | Loader / version | Java | Build and package | Automated gameplay test | Startup / regression result | Manual in-game test | Known limitations |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1.18.1 | Forge 39.0.45 | 17 | `build` passed; reobfuscated JAR produced | Shared JUnit suite passed; no 1.18.1 GameTest class | Dedicated server reached `Done` and loaded `onekeyminer` | Not performed | Startup smoke only; no client play session |
| 1.18.2 | Forge 40.3.12 | 17 | `build` passed; reobfuscated JAR produced | `runGameTestServer`: 2 required tests passed, including real connected-block chain mining | GameTest server exited with code 0 after normal shutdown | Not performed | GameTest covers server-side destruction and traversal; full client display and manual drop inspection remain outstanding |
| 1.16.5 | Forge 36.2.40 | 17 | `build` passed; reobfuscated JAR produced | Shared JUnit suite passed; no practical Forge GameTest suite in this project | Dedicated server reached `Done` and loaded `onekeyminer` | Not performed | Startup smoke only; no client play session |
| 1.12.2 | Forge 14.23.5.2864 | 8 | `build` passed with `jar` and `reobfJar`; JAR produced | Shared JUnit suite passed; no Forge GameTest equivalent wired | Dedicated server reached `Done` and initialized the mod | Not performed | ForgeGradle/ASM emits legacy module-info and Maven-path warnings; see the shim note below |
| 1.20.1 (regression) | Historical root tag `1.20.1-1.6.9`, Fabric + Forge | 17 | Isolated tag worktree `check` passed | Root common/loader tests passed | `check` completed successfully | Not performed | This row validates the historical tag; the current 26.3 branch does not carry a 1.20.1 property file |
| 26.3 (regression) | Current root branch, Fabric + Forge + NeoForge | 25 | Quoted `-Pmc_ver=26.3 check` passed | All configured root tests passed | `check` completed successfully | Not performed | Gradle/JDK warning output is non-fatal |

## 1.12.2 runtime shim

The ForgeGradle 3 development merge artifact exposes a `Side.BUKKIT` marker,
while the Forge 1.12.2 `NetworkRegistry` path initializes only `CLIENT` and
`SERVER`. Iterating the merged enum caused a startup NPE before the mod could
load. `forge-1.12.2/src/forgeRuntimeFix/java/net/minecraftforge/fml/relauncher/Side.java`
provides the two-value development enum and is placed first in the dev run
classpath. The source set is not included in the published JAR; the artifact
was inspected to confirm that `Side.class` is absent.

