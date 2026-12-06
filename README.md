# eLicence

eLicence is a Java toolkit for issuing and validating signed license files.
Licenses are Java properties files signed with RSA (`SHA256withRSA`), and keys
are stored as raw DER bytes: X.509 public keys and PKCS#8 private keys.

The project is a Maven multi-module build targeting Java 17.

## Modules

| Directory | Artifact | Description |
| --- | --- | --- |
| `eLicence-API` | `eLicense-API` | Core library for creating, loading, and validating licenses |
| `LicenseTool` | `LicenseTool` | Command-line tool for key generation, license creation, and validation |
| `BulkGenerator` | `BulkGenerator` | Batch generator for product/template directory trees |
| `eLicence-Server` | `eLicense-Server` | Small Javalin-based HTTP server (currently exposes `GET /about`) |

## Requirements

- JDK 17
- Maven 3.10.2, or the included Maven wrapper (`./mvnw`)
- The shared `net.eiroca` libraries `eLibSys`, `eLibUI`, and `eLibServer`
  version `1.17.4` in your local or configured Maven repository. They are not
  part of this repository.

## Build

```sh
./mvnw clean package
```

Each module produces a runnable jar and copies its runtime dependencies to
`target/libs/`. The jars are not fat jars: keep `target/libs/` next to a jar if
you copy it elsewhere.

Tests use JUnit 5, but the current test directories contain only placeholders;
`./mvnw test` does not execute real tests yet.

## Creating a license with LicenseTool

Build first:

```sh
./mvnw -pl LicenseTool -am package
```

The sample template is `LicenseTool/data/template.dat`. Its expiration date is
in the past, so update it before generating a license. A minimal template looks
like this:

```properties
product-id=my-product
issuer=Example Corp
holder=Customer Name
expiration-date=2027/12/31
```

Generate keys, create the license, and validate it:

```sh
cd LicenseTool/data
cp template.dat my-product.template

# Edit my-product.template first, especially expiration-date.
java -jar ../target/LicenseTool-1.17.4.jar -a keys -p my-product
java -jar ../target/LicenseTool-1.17.4.jar -a license -p my-product
java -jar ../target/LicenseTool-1.17.4.jar -a validate -p my-product
```

This writes `my-product.private_key`, `my-product.key`, and `my-product.lic`
in the current directory.

With no `-a`, all three actions run in order: keys, license, validate.

| Option | Meaning |
| --- | --- |
| `-a, --action keys\|licence\|validate` | Select one action |
| `-p, --product <name>` | Use `<name>.template`, `<name>.lic`, `<name>.key`, `<name>.private_key` |
| `-t, --template <file>` | Template file (default `template.dat`) |
| `-l, --license <file>` | License file (default `license.dat`) |
| `--privatekey <file>` | Private key file (default `private.key`) |
| `--publickey <file>` | Public key file (default `public.key`) |

`validate` prints whether the signature is valid and whether the license has
expired. The CLI does not use a non-zero exit code for an invalid license.

## License format

A `.lic` file is a properties file containing reserved fields plus optional
custom features:

- `product-id`
- `issuer`
- `holder`
- `expiration-date` in `yyyy/MM/dd` format
- `signature`

The `signature` field is added automatically and is a Base64-encoded
`SHA256withRSA` signature over the sorted properties with `signature` removed.
When generating licenses programmatically, use
`net.eiroca.library.data.SortedProperties` rather than `java.util.Properties`
so the signature remains deterministic.

## Bulk generation

```sh
./mvnw -pl BulkGenerator -am package
java -jar BulkGenerator/target/BulkGenerator-1.17.4.jar
```

Run it from the repository root. It reads `./Products` using this layout:

```text
Products/
  my-product/
    .keys/
      my-product.key
      my-product.private_key
    templates/
      default.template
      my-product.template
    licenses/
      default/
        default.lic
        my-product.key
      my-product/
        my-product.lic
        my-product.key
```

Missing key pairs are generated automatically. A template named `default`
produces `default.lic`; other templates produce `<product>.lic`.

In a template, `expiration-date` can be absolute (`yyyy/MM/dd`) or relative
using `+N[d|m|a]`, where `d` is days, `m` is 30-day months, and `a` is 365-day
years. If omitted, the default is one year from now. Generated `Products/` trees
are gitignored.

## Running the server

```sh
./mvnw -pl eLicence-Server -am package
java -jar eLicence-Server/target/eLicense-Server-1.17.4.jar
```

The server listens on port `2001`. Override it with:

```sh
java -Dserver.port=8080 -jar eLicence-Server/target/eLicense-Server-1.17.4.jar
```

`GET /about` returns the server name and version as JSON.

## License

This project is licensed under the GNU Affero General Public License,
version 3 or later. See [COPYING](COPYING).
