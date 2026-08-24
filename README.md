# jsf22-gradle-liberty

Smallest possible reference app for testing **Jakarta Faces 4.0 + Java 21 + CDI + Gradle + WAR + Open Liberty** compatibility.

Stack (nothing else, deliberately):

```
Java 21  ->  Jakarta EE 10 (javax.*)  ->  Jakarta Faces 4.0 (Mojarra)  ->  CDI 4.0  ->  Gradle  ->  WAR  ->  Open Liberty
```

No Jakarta EE, no jakarta.* packages, no Spring, no JPA, no REST, no JS/CSS frameworks.

---

## 7. Project folder structure

```
jsf22-gradle-liberty/                 (on disk: jsf-gradle-sample - see note below)
|
+-- build.gradle
+-- settings.gradle
+-- README.md
|
+-- src/
|   +-- main/
|       +-- java/
|       |   +-- com/example/jsf/HelloBean.java
|       |
|       +-- webapp/
|           +-- welcome.xhtml
|           +-- WEB-INF/
|               +-- beans.xml
|               +-- web.xml
|
+-- liberty/
    +-- server.xml
```

> **Folder name note:** the directory on disk is `jsf-gradle-sample`, but Gradle takes the project
> name from `settings.gradle` (`rootProject.name = 'jsf22-gradle-liberty'`), which is what drives the
> WAR name. The build output is `jsf22-gradle-liberty.war` regardless. Renaming the folder is optional.

> **Why `web.xml` exists** (it was not in the original spec): Jakarta Faces 4.0's `FacesServlet` auto-maps only
> `/faces/*`, `*.jsf` and `*.faces`. The `*.xhtml` mapping was introduced in **Jakarta Faces 4.0**. Since the
> required URL ends in `.xhtml`, the mapping must be declared explicitly under Jakarta Faces 4.0.

### Which Jakarta Faces 4.0 dependency, and why

```groovy
providedCompile 'com.sun.faces:jsf-api:2.2.20'
```

* **Mojarra 2.2.20** is the last release of the 2.2.x line - the JSF **2.2** specification.
* Its packages are `jakarta.faces.*`. There is no `jakarta.*` anywhere in this artifact.
* It is the Jakarta EE 10 generation: compiles and runs on Java 21.
* Open Liberty's `faces-4.0` feature ships a Mojarra **2.2.x** implementation, so API and impl match exactly.
* `jakarta.faces:jakarta.faces-api:2.2` would also work, but the `com.sun.faces` coordinate names the
  same implementation lineage Liberty uses, which makes the version pairing unambiguous.

`providedCompile` (from the `war` plugin) puts the jar on the compile classpath but **keeps it out of
`WEB-INF/lib`**. Liberty provides JSF at runtime; bundling `jsf-impl` in the WAR would collide with
Liberty's own Mojarra and break application startup.

The same applies to `jakarta.enterprise:cdi-api:1.2`, `jakarta.inject:jakarta.inject:1` and
`jakarta.servlet:jakarta.servlet-api:3.1.0` - all Jakarta EE 10 level, all container-provided.

### Is there a "Jakarta Faces 4.0 Gradle plugin"?

**No.** There is no official or legitimate Gradle plugin dedicated to Jakarta Faces 4.0. JSF is a runtime
library plus a container feature; it is configured entirely through:

1. the **dependency** above, and
2. the **`faces-4.0` feature** in Liberty's `server.xml`.

The only plugins used are Gradle's built-in `java` and `war`.

*(Optional, unrelated to JSF:* `io.openliberty.tools.gradle.Liberty` *is a real plugin that can
download, configure, start and deploy to Liberty from Gradle. It is intentionally left out here to
keep the project minimal - it automates deployment, it does not provide JSF.)*

---

## 8. Gradle build command

With **JDK 21** active:

```
gradle clean war
```

or, if a wrapper is present:

```
gradlew clean war        (Windows)
./gradlew clean war      (Linux/macOS)
```

Verify the toolchain first:

```
java -version      -> 1.8.x
gradle -version    -> "JVM: 1.8.0_xxx"
```

**Verified locally on Gradle 9.4.1 + JDK 21**: `BUILD SUCCESSFUL`, producing
`build/libs/jsf22-gradle-liberty.war` with `HelloBean.class` at **major version 52 (Java 21)**.
javac emits two harmless `source/target value 8 is obsolete` warnings on modern JDKs.

Version notes baked into `build.gradle`:

* Gradle 9 **removed** the bare project-level `sourceCompatibility = '1.8'` property
  (`Could not set unknown property 'sourceCompatibility'`), so it is declared inside the
  `java { }` extension - which also works on Gradle 7.x and 8.x.
* `archiveBaseName` / `archiveVersion` are used instead of the Gradle 8-removed `baseName` / `version`.

Building with a real **JDK 21** is still the most faithful test; JDK 21 with `-target 8` produces
correct Java 21 bytecode but compiles against JDK 21's class library.

---

## 9. Expected WAR location

```
build/libs/jsf22-gradle-liberty.war
```

Sanity-check the contents:

```
jar tf build/libs/jsf22-gradle-liberty.war
```

Expected:

```
welcome.xhtml
WEB-INF/web.xml
WEB-INF/beans.xml
WEB-INF/classes/com/example/jsf/HelloBean.class
```

`WEB-INF/lib/` should be **empty** - no `jsf-api`, no `jsf-impl`, no `cdi-api`, no `servlet-api`.

Confirm the bytecode level (must be `52` = Java 21):

```
javap -v -cp build/classes/java/main com.example.jsf.HelloBean | findstr major
```

---

## 10. Import into Eclipse / STS

1. **Window > Preferences > Java > Installed JREs** - add and select **JDK 21**.
2. **Window > Preferences > Java > Compiler** - Compiler compliance level **1.8**.
3. **File > Import... > Gradle > Existing Gradle Project**.
4. Project root directory: `C:\JAVA-APEX-FNTEST\jsf-gradle-sample`.
5. On the *Import Options* page choose **Gradle wrapper** if present, otherwise **Local installation**
   and point at your Gradle install; under *Advanced Options* set **Java home** to your JDK 21.
6. Finish. Eclipse shows the project as **jsf22-gradle-liberty**.
7. Build from the **Gradle Tasks** view: `build > war` (or run `gradle clean war` in a terminal).

*(Optional)* Install **IBM Liberty Developer Tools** from the Eclipse Marketplace if you want to
manage the server from inside Eclipse instead of the command line.

---

## 11. Configure the Open Liberty server

1. **Download Open Liberty** (a version that still supports Java 21 if you intend to run Liberty
   itself on JDK 21 - e.g. the 22.0.0.x / 23.0.0.x streams). Unzip to e.g. `C:\liberty\wlp`.
2. **Create a server:**

   ```
   C:\liberty\wlp\bin\server create jsf22Server
   ```

   This creates `C:\liberty\wlp\usr\servers\jsf22Server\`.
3. **Install the features** (only needed for a `kernel` download; the full runtime already has them):

   ```
   C:\liberty\wlp\bin\featureUtility installFeature faces-4.0 cdi-4.0
   ```
4. **Copy this project's `server.xml`** over the generated one:

   ```
   copy liberty\server.xml C:\liberty\wlp\usr\servers\jsf22Server\server.xml
   ```
5. **Point Liberty at JDK 21** (optional but recommended) - create
   `C:\liberty\wlp\usr\servers\jsf22Server\server.env`:

   ```
   JAVA_HOME=C:\Program Files\Java\jdk1.8.0_XXX
   ```

Key parts of `server.xml`:

```xml
<featureManager>
    <feature>faces-4.0</feature>
    <feature>cdi-4.0</feature>
</featureManager>

<httpEndpoint id="defaultHttpEndpoint" host="*" httpPort="9080" httpsPort="9443"/>

<application id="jsf22-gradle-liberty"
             name="jsf22-gradle-liberty"
             type="war"
             context-root="/jsf22"
             location="${server.config.dir}/apps/jsf22-gradle-liberty.war"/>
```

`faces-4.0` transitively enables `servlet-6.0` and `pages-3.1`, so they need not be listed.

---

## 12. Deploy the application

**Option A - `apps/` directory + explicit `<application>` (what `server.xml` is set up for):**

```
mkdir C:\liberty\wlp\usr\servers\jsf22Server\apps
copy build\libs\jsf22-gradle-liberty.war C:\liberty\wlp\usr\servers\jsf22Server\apps\
```

**Option B - build directly from the Gradle output** (no copying on each rebuild): change the
`location` attribute to the absolute path

```xml
location="C:/JAVA-APEX-FNTEST/jsf-gradle-sample/build/libs/jsf22-gradle-liberty.war"
```

(use forward slashes) and add `<applicationMonitor updateTrigger="polled" pollingRate="2s"/>` if you
want auto-redeploy on rebuild.

> Avoid `dropins/` here: dropins derives the context root from the file name, which would give you
> `/jsf22-gradle-liberty` instead of the required `/jsf22`.

---

## 13. Start Liberty

```
C:\liberty\wlp\bin\server start jsf22Server      (background)
C:\liberty\wlp\bin\server run   jsf22Server      (foreground, logs on console)
```

Watch `C:\liberty\wlp\usr\servers\jsf22Server\logs\messages.log` for:

```
CWWKF0012I: The server installed the following features: [cdi-4.0, faces-4.0, pages-3.1, servlet-6.0, ...]
CWWKZ0001I: Application jsf22-gradle-liberty started in x.xxx seconds.
CWWKT0016I: Web application available (default_host): http://localhost:9080/jsf22/
CWWKF0011I: The server jsf22Server is ready to run a smarter planet.
```

Stop with:

```
C:\liberty\wlp\bin\server stop jsf22Server
```

---

## 14. Test URL

```
http://localhost:9080/jsf22/welcome.xhtml
```

---

## 15. Expected UI / output

Initial page:

```
Jakarta Faces 4.0 Compatibility Test

Enter Name: [____________]

[ Say Hello ]

Message:
```

After typing `Srikkanth` and clicking **Say Hello** (a normal full postback):

```
Jakarta Faces 4.0 Compatibility Test

Enter Name: [Srikkanth   ]

[ Say Hello ]

Message: Hello Srikkanth!
```

Seeing that line proves, in one shot: Facelets rendered the XHTML, the Faces lifecycle ran the
postback, CDI resolved `#{helloBean}`, and the Java 21 class executed on Liberty.

**View source** in the browser: you should see rendered HTML with a hidden
`jakarta.faces.ViewState` field. If you instead see raw `<h:form>` tags, the `*.xhtml` mapping is not
in effect.

---

## 16. Common errors and fixes

### 404 on `welcome.xhtml`
| Cause | Fix |
|---|---|
| `FacesServlet` not mapped to `*.xhtml` (Jakarta Faces 4.0 only auto-maps `/faces/*`, `*.jsf`, `*.faces`) | Keep `WEB-INF/web.xml` with the `*.xhtml` `<servlet-mapping>`. Alternative URL without it: `http://localhost:9080/jsf22/faces/welcome.xhtml` |
| Wrong context root | `messages.log` prints the real one in `CWWKT0016I`. Must be `/jsf22` |
| File not in the WAR | `jar tf build/libs/jsf22-gradle-liberty.war` must list `welcome.xhtml` at the root, not under `WEB-INF/` |
| Case mismatch | The URL is case-sensitive: `welcome.xhtml`, not `Welcome.xhtml` |

### WAR not found (`CWWKZ0014W: The application ... could not be started as it could not be found at location ...`)
* The `location` in `server.xml` does not resolve. Use an **absolute path with forward slashes**, or
  put the WAR in `${server.config.dir}/apps/`.
* Confirm the file really exists: `dir build\libs\jsf22-gradle-liberty.war`.
* Filename must be exactly `jsf22-gradle-liberty.war` - a stray `-1.0.0` means `archiveVersion = ''`
  is missing from `build.gradle`.

### Application not starting
* Read `logs/messages.log` and `logs/ffdc/` - always. `CWWKZ0004E` is followed by the real cause.
* `UnsatisfiedDependencyException` / `#{helloBean}` unresolved -> `WEB-INF/beans.xml` missing, or
  `cdi-4.0` not in `featureManager`.
* `Target Unreachable, identifier 'helloBean' resolved to null` -> the bean name in `@Named("helloBean")`
  does not match the EL expression, or CDI did not scan the archive (`bean-discovery-mode="all"`).

### JSF feature not available (`CWWKF0001E: A feature definition could not be found for faces-4.0`)
* You are on a Liberty **kernel** install: `bin\featureUtility installFeature faces-4.0 cdi-4.0`.
* You are on a very recent Liberty where `faces-4.0` was removed - use an Open Liberty version from a
  stream that still ships `faces-4.0` (22.0.0.x / 23.0.0.x are safe).
* Do **not** "fix" this by switching to `faces-4.0`, `faces-3.0` or `faces-4.0`. `faces-*` features are
  `jakarta.*` and will not run this app; `faces-4.0` is a different spec level than this project targets.

### javax vs jakarta mismatch
Symptoms: `ClassNotFoundException: jakarta.faces.webapp.FacesServlet`, `NoClassDefFoundError:
javax/faces/...`, or `@Named` simply being ignored.

| Check | Must be |
|---|---|
| Bean imports | `jakarta.inject.Named`, `jakarta.enterprise.context.RequestScoped` |
| XHTML namespace | `xmlns:h="http://xmlns.jcp.org/jsf/html"` (**not** `jakarta.faces.html`) |
| `web.xml` servlet class | `jakarta.faces.webapp.FacesServlet` |
| Gradle dependency | `com.sun.faces:jsf-api:2.2.20` (**not** `jakarta.faces:*`) |
| Liberty feature | `faces-4.0` (**not** `faces-3.x` / `faces-4.0`) |
| `beans.xml` / `web.xml` namespace | `http://xmlns.jcp.org/xml/ns/javaee` |

Rule: `javax.*` goes with `faces-4.0`/`cdi-4.0`; `jakarta.*` goes with `faces-3.0+`/`cdi-3.0+`. Never mix.

### Java 21 vs Java 21 mismatch
* `java.lang.UnsupportedClassVersionError: ... has been compiled by a more recent version of the Java
  Runtime (class file version 65.0), this version ... 52.0` -> classes were compiled with JDK 17/21.
  Fix `JAVA_HOME`, re-check `gradle -version` shows the JDK 21 JVM, then `gradle clean war`.
* Building on a newer JDK with only `sourceCompatibility/targetCompatibility = '1.8'` can still link
  against newer JDK APIs. Either build with an actual JDK 21, or add a toolchain:

  ```groovy
  java { toolchain { languageVersion = JavaLanguageVersion.of(8) } }
  ```
* If Liberty itself refuses to start on JDK 21, your Liberty version is too new - downgrade Liberty, or
  run Liberty on a newer JDK while still compiling the app to bytecode 52 (that combination is fine).

### Gradle not generating the WAR
* Missing `id 'war'` in the `plugins` block, or you ran `gradle build` in a folder without
  `build.gradle`.
* Output went to `build/libs/jsf22-gradle-liberty-1.0.0.war` -> add `archiveVersion = ''`.
* Gradle 8+ error `Could not set unknown property 'baseName'` -> use `archiveBaseName` /
  `archiveVersion` (already done in this build).
* Gradle 9 error `Could not set unknown property 'sourceCompatibility' for root project` -> move the
  two properties inside a `java { }` block (already done in this build).
* `gradle clean war` failing on Java 21 with a very new Gradle: Gradle 9 cannot run on JDK 21 -
  use Gradle 7.6.x with JDK 21, or run Gradle on a newer JVM targeting Java 21 as configured here.

### WAR not being published to Liberty
* You rebuilt but did not re-copy the WAR into `apps/`. Either re-copy, or point `location` straight at
  `build/libs/...`.
* `<applicationMonitor updateTrigger="mbean"/>` (the setting in this `server.xml`) means Liberty does
  **not** watch the file. For auto-redeploy switch to
  `<applicationMonitor updateTrigger="polled" pollingRate="2s"/>`, or just restart the server.
* File lock on Windows preventing overwrite -> stop the server, copy, start.

### Incorrect Liberty context root
* Deploying via `dropins/` derives the context root from the WAR file name -> you'd get
  `/jsf22-gradle-liberty`. Use the explicit `<application context-root="/jsf22" .../>` in `server.xml`.
* A `WEB-INF/ibm-web-ext.xml` inside the WAR would override `server.xml`. This project has none - do
  not add one unless you set `uri="/jsf22"` there too.
* Whatever you configure, `CWWKT0016I` in `messages.log` tells you the truth.

### JSF implementation / API version mismatch
* `LinkageError`, `ClassCastException` on `FacesContext`, or `Unable to find CDI BeanManager` at
  startup usually means a second copy of JSF is inside `WEB-INF/lib`.
* Fix: keep every Java EE dependency as `providedCompile` (never `implementation`) so Liberty's
  Mojarra 2.2.x is the only one on the classpath. Verify with `jar tf` that `WEB-INF/lib` is empty.
* If you genuinely need to bundle JSF (not recommended on Liberty), you must also set
  `<classloader delegation="parentLast"/>` on the application - and stay on 2.2.x.

## Migration notes (generated)

This document was migrated to Jakarta EE 10 / Jakarta Faces 4.0 automatically. Only runtime identifiers were rewritten: Liberty feature names, package prefixes, and platform names that appear together with their version.

Two things were deliberately left for a human:

- **Prose.** Surrounding explanations were not rewritten and may still describe the pre-migration behaviour.
- **Version tables.** A row that puts the component and its version in separate cells (`| JSF | 2.2 |`) is not a contiguous string, so it is not matched. Review any version table by hand.

Jakarta EE 10 features require Open Liberty or WebSphere Liberty 23.0.0.12 or newer running on a Java 21 JVM. Verify the installed runtime before deploying.
