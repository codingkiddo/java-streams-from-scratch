# Java Streams from Scratch

Educational implementation inspired by OpenJDK. Java 21, Maven, no external runtime dependencies.

## Current milestone: Step 1.1 — tryAdvance()

Only the source traversal contract, array implementation and demonstration are included. Later operations will be added incrementally.

## Run

Requirements: JDK 21 or compatible newer JDK, Maven 3.6.3 or newer.

```sh
mvn clean package
java -cp target/classes com.codingkiddo.streams.Main
```

Expected output:

```text
10
20
30
40
50
```

Import the pom.xml into IntelliJ IDEA or Eclipse as a Maven project.

## Next milestones

- Step 1.2: forEachRemaining()
- Step 1.3: estimateSize()
- Step 1.4: source characteristics
- Step 1.5: JUnit tests and edge cases
- Step 2: MyIntStream and source pipeline
