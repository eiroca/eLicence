# AGENTS.md

## Project

eLicence is a Java 17 / Maven multi-module project for generating and verifying
RSA-signed license files. The root `README.md` is only a stub; use the poms and
source as the source of truth.

| Directory | Maven artifact | Role / entrypoint |
| --- | --- | --- |
| `eLicence-API` | `eLicense-API` | Core library, package `net.eiroca.library.license.api` |
| `eLicence-Server` | `eLicense-Server` | Javalin HTTP server, `net.eiroca.tools.licenceserver.eLicenseServer` |
| `LicenseTool` | `LicenseTool` | CLI in the default package (`LicenseTool`) |
| `BulkGenerator` | `BulkGenerator` | Batch CLI in the default package (`BulkGenerator`) |

Note the spelling mismatch: directories use `eLicence-*`, artifact IDs use
`eLicense-*` (and the server main package has `licenceserver`, unlike the other
`...licence.server...` classes). Do not "fix" these names casually.

## Build and test

- JDK 17 is required (`maven.compiler.release=17`).
- Full build: `./mvnw clean package`
- One module plus its in-repo dependencies: `./mvnw -pl LicenseTool -am package`
  (substitute `eLicence-API`, `eLicence-Server`, or `BulkGenerator`).
- Version is defined once in the root `pom.xml` (`1.17.4`) and inherited by all
  modules. Bump it there.
- JUnit 5 and Surefire are configured, but every `src/test` directory currently
  contains only a `placeholder`; `./mvnw test` runs no real tests.
- There is no CI, Checkstyle, PMD, SpotBugs, or formatter configuration
  committed. Do not invent lint commands.
- `package` copies runtime dependencies into each module's `target/libs/`.
  The jars reference `libs/` in their manifest, so they are not fat jars; keep
  `target/libs/` next to the jar when copying it elsewhere.
- `net.eiroca:eLibSys`, `eLibUI`, and `eLibServer` (version `1.17.4`) are
  external dependencies, not modules of this repo. A build needs them available
  in the local or configured Maven repository.

## License format rules

Breaking these makes generated licenses fail validation:

- A `.lic` file is a Java properties file. The signature is
  `SHA256withRSA`, Base64-encoded, over `SortedProperties.toString()` with the
  `signature` key removed. Use `net.eiroca.library.data.SortedProperties`
  everywhere (never plain `java.util.Properties`) so key order and signatures
  are deterministic.
- Reserved property names: `product-id`, `issuer`, `holder`,
  `expiration-date` (`yyyy/MM/dd`), and `signature`; extra keys are features.
- Key files are raw DER bytes, not PEM: public keys are X.509
  (`SubjectPublicKeyInfo`), private keys are PKCS#8. There are no PEM headers.
- `License.validate()` removes the `signature` property from the in-memory
  `License` after verifying it.
- `LicenseManager.getLicense(product, ...)` looks up `<product>.key` and
  `<product>.lic`, falling back to `default.lic`.

Template example: `LicenseTool/data/template.dat`.

## Running LicenseTool

After `./mvnw -pl LicenseTool -am package`:

```sh
java -jar LicenseTool/target/LicenseTool-1.17.4.jar -a keys
java -jar LicenseTool/target/LicenseTool-1.17.4.jar -a license
java -jar LicenseTool/target/LicenseTool-1.17.4.jar -a validate
```

- With no `-a`, it runs all three actions in order: keys, license, validate.
- Default files, resolved relative to the current directory: `template.dat`,
  `private.key`, `public.key`, `license.dat`.
- `-p/--product NAME` replaces those defaults with `NAME.template`, `NAME.lic`,
  `NAME.key`, and `NAME.private_key`.
- The sample template is at `LicenseTool/data/template.dat`; either run from
  that directory with `java -jar ../target/LicenseTool-1.17.4.jar ...`, or pass
  explicit file paths.

## Running BulkGenerator

```sh
./mvnw -pl BulkGenerator -am package
java -jar BulkGenerator/target/BulkGenerator-1.17.4.jar
```

- Run from the repo root: the input directory is hardcoded to `./Products`.
- Expected layout per product: `Products/<product>/.keys/`,
  `Products/<product>/templates/*.template`, and output under
  `Products/<product>/licenses/<template>/`.
- Missing key pairs are generated automatically. A template named `default`
  produces `default.lic`; other templates produce `<product>.lic`.
- In a template, `expiration-date` may be absolute (`yyyy/MM/dd`) or relative
  as `+N[d|m|a]` (`d`=1 day, `m`=30 days, `a`=365 days). Missing expiration
  defaults to one year from now.
- Generated `Products/` trees are gitignored.

## Running the server

```sh
./mvnw -pl eLicence-Server -am package
java -jar eLicence-Server/target/eLicense-Server-1.17.4.jar
```

- Listens on port `2001`; override with `-Dserver.port=<port>`.
- Currently exposes only `GET /about`.

## Code conventions

- Match the existing style: 2-space indentation, braces on the same line, and
  `final` on most parameters and locals.
- New Java files carry the existing AGPL-3.0-or-later header (Copyright
  1999-2026 Enrico Croce).
- `LicenseTool` and `BulkGenerator` intentionally live in the default package;
  keep their main-class names and manifest entries aligned with the poms.
