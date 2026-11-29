Foxy Jumpscare - source project (Minecraft 1.21.11, Fabric)

BEFORE BUILDING
- gradle.properties has CHANGE_ME placeholders. Fill in the latest
  Yarn, Loader, Fabric API, Mod Menu and Cloth Config versions for 1.21.11
  from fabricmc.net/develop and each mod's page.
- Add the Gradle wrapper: run `gradle wrapper` once (needs Gradle installed),
  or copy gradlew, gradlew.bat and gradle/ from a fresh Fabric template.

BUILD
  ./gradlew build        (Windows: gradlew.bat build)
  Jar appears in build/libs/

OR use GitHub Actions: push this folder to a repo, then download the
"foxyscare" artifact from the Actions tab (workflow in .github/workflows).

INSTALL
Put the jar in .minecraft/mods/ with Fabric API, Cloth Config and Mod Menu.
Optional: put your own image at .minecraft/config/foxyscare/foxy.png.
