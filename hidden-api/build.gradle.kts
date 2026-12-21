// Compile-time stubs of hidden Android framework classes. Never packaged: the app uses
// compileOnly, so on the phone the real framework class is the one that runs.
plugins {
  `java-library`
}

java {
  sourceCompatibility = JavaVersion.VERSION_11
  targetCompatibility = JavaVersion.VERSION_11
}
