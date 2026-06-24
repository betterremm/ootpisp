Dynamic transport plugins (Lab 4).

JAR files in this folder are loaded automatically at startup via PluginLoader.

Included plugins:
  - bicycle-plugin.jar   -> type "Bicycle" (land transport)
  - submarine-plugin.jar -> type "Submarine" (water transport)

Rebuild after changing plugin sources:
  ./build-plugins.sh

Or with Gradle (JDK 17-21):
  ./gradlew copyPlugins
