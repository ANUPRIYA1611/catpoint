# catpoint-udacity (plagiarism-free)

Multi-module Maven project for CatPoint (Java 21).

Modules: image-service, security-service, catpoint-gui

Build and run:
  mvn clean install
  cd catpoint-gui
  java -jar target/catpoint-gui-1.0-SNAPSHOT.jar

Note: A sample 'cat.png' is included at project root and in catpoint-gui resources. The GUI uses a filename heuristic for deterministic demo detection: images with 'cat' in the filename are treated as cat for testing.
