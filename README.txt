BUILD WITH GITHUB (nothing to install)
1. Create a GitHub repository.
2. Upload the CONTENTS of this folder, including .github
   (if it doesn't upload, use "Add file > Create new file", name it
   .github/workflows/build.yml and paste the contents).
3. Open the Actions tab, open the finished run, download "autogoodenchant".
4. Unzip it and put autogoodenchant.jar in your mods folder.

BUILD ON YOUR PC
1. Install JDK 17 and download the Forge 1.20.1-47.2.0 MDK.
2. Copy src, build.gradle, settings.gradle and gradle.properties over the MDK's.
3. Run: gradlew build   (Mac/Linux: ./gradlew build)
4. The JAR is build/libs/autogoodenchant.jar
