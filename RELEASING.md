# Releasing AI-Sentinel to Maven Central

This project publishes to the **Sonatype Central Portal** (not legacy OSSRH) using the `release` Maven profile and `org.sonatype.central:central-publishing-maven-plugin`.

**Preparing v0.6.0:** follow the [release work plan](docs/releases/0.6.0/PLAN.md) and [acceptance gates](docs/releases/0.6.0/READINESS.md) before using the publication steps below. Those gates supplement this runbook; they do not authorize publication. This checkout packages **0.6.0**. Official publication, tagging and Maven Central upload remain pending maintainer approval. The japicmp baseline is published **0.5.0**.

**Published artifacts**

| Artifact | Published? |
|----------|------------|
| `dev.aisentinel:ai-sentinel` (parent POM) | Yes |
| `dev.aisentinel:ai-sentinel-core` | Yes |
| `dev.aisentinel:ai-sentinel-spring-boot-starter` | Yes |
| `ai-sentinel-benchmark` | No |
| `ai-sentinel-trainer` | No |
| `ai-sentinel-demo` | No |

Consumers depend on the starter only:

```xml
<dependency>
  <groupId>dev.aisentinel</groupId>
  <artifactId>ai-sentinel-spring-boot-starter</artifactId>
  <version>VERSION</version>
</dependency>
```

---

## Prerequisites (one-time)

### 1. Namespace

1. Own and verify namespace **`dev.aisentinel`** at [central.sonatype.com](https://central.sonatype.com) (DNS for `aisentinel.dev`).
2. Generate a **user token** under Account → Generate User Token.

### 2. `~/.m2/settings.xml`

Server id must be **`central`** (matches the plugin configuration):

```xml
<settings>
  <servers>
    <server>
      <id>central</id>
      <username>${env.CENTRAL_USERNAME}</username>
      <password>${env.CENTRAL_PASSWORD}</password>
    </server>
  </servers>
  <profiles>
    <profile>
      <id>gpg</id>
      <properties>
        <gpg.passphrase>${env.GPG_PASSPHRASE}</gpg.passphrase>
      </properties>
    </profile>
  </profiles>
  <activeProfiles>
    <activeProfile>gpg</activeProfile>
  </activeProfiles>
</settings>
```

Do **not** hardcode tokens or passphrases in the POM or in git.

### 3. GPG signing key

1. Create a key if you do not have one (`gpg --full-generate-key`).
2. Note the key id: `gpg --list-secret-keys --keyid-format LONG`
3. Upload the **public** key to a Sonatype-supported keyserver (private key stays local):

```bash
# Prefer HTTPS when HKP is blocked
gpg --armor --export YOUR_KEY_ID > /tmp/pubkey.asc
curl -sS -X POST "https://keys.openpgp.org/vks/v1/upload" \
  -H "Content-Type: application/json" \
  --data-binary @<(python3 -c 'import json; print(json.dumps({"keytext": open("/tmp/pubkey.asc").read()}))')
curl -sS -X POST "https://keyserver.ubuntu.com/pks/add" \
  --data-urlencode "keytext@/tmp/pubkey.asc"
```

4. Confirm the key is resolvable (expect HTTP 200):

```bash
curl -sS -o /dev/null -w "%{http_code}\n" \
  "https://keyserver.ubuntu.com/pks/lookup?op=get&search=0xYOUR_KEY_ID"
```

5. If using keys.openpgp.org, confirm the verification email so the identity is fully published.

Uploading the **public** key is required and safe. Never upload the private key or passphrase.

### 4. Environment variables

In the same shell session used for deploy:

```bash
export CENTRAL_USERNAME="…"   # portal token username
export CENTRAL_PASSWORD="…"   # portal token password
export GPG_PASSPHRASE='…'    # use ASCII quotes; avoid curly/smart quotes
```

---

## Release steps

Run all commands from the **repository root** (the directory that contains the parent `pom.xml`).

### 1. Ensure a clean, release-ready tree

```bash
git checkout main
git pull
mvn clean verify
mvn -Papi-compatibility -pl ai-sentinel-core,ai-sentinel-spring-boot-starter -am verify -DskipTests
```

Fix any test or build failures before continuing. Run `mvn clean verify` **twice**. Characterization
and architecture gates are included in that command — see [`docs/testing.md`](docs/testing.md).
The `api-compatibility` profile compares published library modules against
`aisentinel.api.compatibility.oldVersion` (currently **0.5.0** for the **0.6.0** candidate) via japicmp. Confirm the old archives are published Maven Central 0.5.0 jars.
After a later release is published, retarget that property to the newly published version when appropriate.

Confirm MONITOR-first guidance is still accurate in [`docs/deployment.md`](docs/deployment.md) and
that [`CHANGELOG.md`](CHANGELOG.md) / [`docs/migration.md`](docs/migration.md) match the tag you are
about to cut. Do not publish release notes that claim production-ready ENFORCE from synthetic suites alone.

### 2. Set a non-SNAPSHOT version

Central **release** publishing rejects `-SNAPSHOT` versions. This checkout already packages `0.6.0`. If a later candidate still uses a SNAPSHOT, update the parent and every module parent reference:

```bash
# Example with the versions plugin (adjust newVersion as needed):
# mvn versions:set -DnewVersion=0.6.0 -DgenerateBackupPoms=false -DupdateBuildOutputTimestampPolicy=never
# Or edit the <version> in the parent pom.xml and each module's parent reference.
```

Check that only six version elements changed. The timestamp policy prevents the plugin from substituting wall-clock time. Confirm no `SNAPSHOT` remains:

```bash
grep -R "SNAPSHOT" --include='pom.xml' .
```

Re-run clean verification, strict API comparison, Kit corpus verification and Level-1 reproduction **after** the version transition. Check that the packaged kit-software.properties reports the final version. Do not regenerate historical manifests or digests. For an unsigned local packaging check only, run `mvn -Prelease -Dgpg.skip=true -DskipTests -pl ai-sentinel-core,ai-sentinel-spring-boot-starter -am package`. Never use that skip flag for publication. Reconcile the candidate documentation and public coordinates with actual publication status.

### 3. Deploy library modules only

```bash
mvn clean deploy -Prelease -pl ai-sentinel-core,ai-sentinel-spring-boot-starter -am
```

| Flag | Meaning |
|------|---------|
| `-Prelease` | Attach sources, javadoc, GPG signatures; use Central Portal plugin |
| `-pl …` | Only core + starter |
| `-am` | Also build the parent POM |

Trainer, demo, and benchmark are excluded via `excludeArtifacts` in the parent POM (trainer and demo also set module-level deploy-skip properties).

Default `mvn clean verify` (without `-Prelease`) packages module JARs but does **not** attach
sources/javadoc or publish. Sources/javadoc JARs are produced only under `-Prelease`.

### 4. Publish on the Central Portal (manual)

On success the build reports a **deployment id** and:

```text
Deployment … has been validated. To finish publishing visit
https://central.sonatype.com/publishing/deployments
```

1. Open [Deployments](https://central.sonatype.com/publishing/deployments).
2. Select the validated deployment.
3. Click **Publish**.

Artifacts usually appear on Maven Central within minutes; search indexing can take longer.

### 5. Tag and push

```bash
git tag -a v0.6.0 -m "Release 0.6.0"
git push origin v0.6.0
```

Commit the version bump on `main` if it is not already committed. Use the same version string you publish. Published Central line remains **0.5.0** until 0.6.0 is approved and published; previous published Central line is **0.4.0** (tag `v0.4.0`).

### 6. Bump to the next development version (optional)

After the tag, set versions to the next development line (for example `0.6.1-SNAPSHOT` if you enable SNAPSHOT publishing, or simply `0.6.1`) so day-to-day work does not reuse a published release version.

---

## Artifact reproducibility

AI-Sentinel configures Maven Archiver via `project.build.outputTimestamp` in the
parent `pom.xml` so that **clean builds of the same source commit produce
byte-identical JARs** for the published library modules under a supported JDK 21
toolchain.

**Definition (this repository):** given the same source commit, the same
documented JDK/toolchain constraints, and the same build configuration, two
independent clean builds must produce byte-identical JARs for:

- `dev.aisentinel:ai-sentinel-core`
- `dev.aisentinel:ai-sentinel-spring-boot-starter`

(`dev.aisentinel:ai-sentinel` is a parent POM only — no JAR.)

Verify:

```bash
./scripts/verify-reproducible-build.sh
```

**Release note:** keep `project.build.outputTimestamp` in the parent `pom.xml`
as a fixed ISO-8601 timestamp. Do not replace it with wall-clock time. Change it
only when intentionally changing packaging provenance for a release line.

**Not the same as Evaluation Kit / corpus determinism.** Artifact reproducibility
is about JAR bytes. Kit corpus, detection baseline, and Level-1 reproduction
gates verify evaluation evidence — they are separate.

**Historical Maven Central `v0.4.0`:** that release was published **without** a
fixed `project.build.outputTimestamp`. Local rebuilds from tag `v0.4.0` /
commit `4830a69…` match published **entry contents** (classes, Manifest, Maven
metadata) but differ in **ZIP entry timestamps**, so JAR SHA-256 values do not
match Central. `v0.4.0` remains immutable historical evidence; do not rewrite or
re-upload it. Builds from the current configuration are verified
byte-reproducible under the documented toolchain constraints.

---

## SNAPSHOT publishing (optional)

SNAPSHOT uploads go to `https://central.sonatype.com/repository/maven-snapshots/` and return **403** unless SNAPSHOTs are enabled for the namespace:

1. Central Portal → **Namespaces** → `dev.aisentinel` → ⋮ → **Enable SNAPSHOTs**.
2. Deploy with a `-SNAPSHOT` version and `-Prelease` as above.

For public releases, prefer a stable version (no `-SNAPSHOT`).

---

## Troubleshooting

| Symptom | Likely cause | Fix |
|---------|--------------|-----|
| `403 Forbidden` on `maven-snapshots` | SNAPSHOT version without namespace SNAPSHOTs enabled | Use a release version, or enable SNAPSHOTs |
| `Could not find a public key by the key fingerprint` | Public key not on a supported keyserver | Upload public key; wait; redeploy |
| Deploy fails on `ai-sentinel-demo` | Full reactor deploy | Use `-pl ai-sentinel-core,ai-sentinel-spring-boot-starter -am` |
| GPG passphrase / pinentry errors | Env not set or smart quotes in export | Re-export `GPG_PASSPHRASE` with ASCII quotes |
| Auth failures against Central | Wrong server id or token | Ensure server id is `central`; regenerate portal token |

Inspect a failed deployment via the Portal UI, or:

```bash
TOKEN=$(printf '%s:%s' "$CENTRAL_USERNAME" "$CENTRAL_PASSWORD" | base64 | tr -d '\n')
curl -sS --request POST \
  --header "Authorization: Bearer $TOKEN" \
  "https://central.sonatype.com/api/v1/publisher/status?id=DEPLOYMENT_ID"
```

---

## Related docs

- [`CHANGELOG.md`](CHANGELOG.md) — user-facing release notes
- [`docs/README.md`](docs/README.md) — docs layout and operator reading order
- [`docs/migration.md`](docs/migration.md) — upgrade from the previous published line
- [`docs/testing.md`](docs/testing.md) — characterization and release gates
- [`scripts/verify-reproducible-build.sh`](scripts/verify-reproducible-build.sh) — clean-build JAR byte identity
- [`ARCHITECTURE.md`](ARCHITECTURE.md) — runtime design
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — branching and local builds
- [`SECURITY.md`](SECURITY.md) — vulnerability reporting
- [Central Portal Maven publishing](https://central.sonatype.org/publish/publish-portal-maven/)
- [Central GPG requirements](https://central.sonatype.org/publish/requirements/gpg/)
