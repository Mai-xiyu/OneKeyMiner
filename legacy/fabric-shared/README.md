# Legacy Fabric adapters

Install the matching mod and API on both client and server. Minecraft 1.12.2
uses [Legacy Fabric](https://legacyfabric.net/usage.html) and its own API and
Yarn mappings. The remaining versions use standard Fabric API and Yarn.

| Minecraft | Fabric API | Yarn | Runtime Java |
| --- | --- | --- | --- |
| 1.12.2 | Legacy Fabric API 1.13.5+1.12.2 | 1.12.2+build.604 | 8+ |
| 1.16.5 | 0.42.0+1.16 | 1.16.5+build.10 | 8+ |
| 1.18.1 | 0.46.6+1.18 | 1.18.1+build.22 | 17+ |
| 1.18.2 | 0.77.0+1.18.2 | 1.18.2+build.4 | 17+ |

All adapters target Fabric Loader 0.15.11. The 1.12.2 child build uses
Gradle 9.2.0 with Loom Remap and Legacy Looming 1.15.3 on JDK 21. It compiles
with `--release 8` and runs Fabric Loader JUnit on Java 8. The 1.16.5 and 1.18.x
children use Loom 1.7.4 and Gradle 8.8 on JDK 17. The 1.16.5 compiler targets Java 8.

From the repository root run `./gradlew -Pmc_ver=1.18.2 :fabric:build` (or
`build` for both Fabric and Forge). Production remapped JARs and sources are
collected in `fabric/build/libs`. All adapters share the HUD API, config and
bounded BFS. The 1.12.2 adapter has separate game hooks, key bindings, rendering
and `.lang` resources. Later versions share the implementation with build-time
substitutions for renamed 1.18 screen and widget methods.

Hold backtick to activate connected mining. Server execution uses the vanilla
interaction manager, checks tool survival, hunger, loaded chunks and the block
blacklist, and guards against recursion. Tilling, path creation and planting on
farmland or soul sand chain horizontally. On 1.12.2, a required mixin checks
the result of vanilla actions and the resulting block or crop. Connected logs
of one species may differ in axis, and farmland may differ in moisture.
1.16.5 and 1.18.x use Fabric break callbacks and also support native axe and
shears block interactions. Configuration is in `config/onekeyminer.json`.
The server supplies preview search limits; the client supplies only key state.
Key state expires after 100 server ticks without refresh (about five seconds
at 20 TPS) and clears on disconnect.

Press K to open the HUD settings screen. Done persists; Cancel/Escape discards
the draft. The panel supports visibility, X/Y, scale, background alpha, three
information lines and reset. Position buttons move in eight-pixel steps;
arbitrary coordinates can be set with JSON or the API. Zero alpha removes the
background, and hiding all three information lines hides the panel.

## API

Compile against the production JAR for the exact Minecraft version. The legacy
Fabric adapter exposes this HUD/preview API; the broader modern registration,
shape, harvesting and teleport APIs are not binary-compatible with it.

```java
import org.xiyu.onekeyminer.api.OneKeyMinerAPI;

OneKeyMinerAPI.setPreviewHudSettings(new OneKeyMinerAPI.PreviewHudSettings(
    true, 6, 6, 1.0f, 128, true, true, true));
OneKeyMinerAPI.PreviewHudSettings settings = OneKeyMinerAPI.getPreviewHudSettings();
OneKeyMinerAPI.resetPreviewHudSettings();
OneKeyMinerAPI.addPreviewListener(blocks -> System.out.println(blocks.size()));
```

Settings and preview lists are immutable snapshots. Keep the listener reference
to unregister with `removePreviewListener`. Call setters on the client thread;
dedicated-server calls only modify that process's local settings. Search is
O(V) time and space with a visited bound; HUD rendering is O(1) per frame.

See the [verification matrix](../compatibility-matrix.md) for build and test results.
Dedicated-server launches reach the EULA check without mod-loading errors;
1.12.2 and 1.16.5 launch on Java 8, and 1.18.x on Java 17. These fresh test directories
do not accept the EULA automatically, so world startup and gameplay are not
claimed as verified.

Compilation and JUnit coverage do not establish client rendering correctness
or compatibility with every protection mod. Manual client interaction and
third-party protection tests remain necessary before publishing a release.
