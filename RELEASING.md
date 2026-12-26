# Releasing ucumate

Internal notes. This file is not in `docs/` because everything in there is published on the website.

1. **Branch:** `git switch -c release-X.Y.Z`
2. **Bump the version** in:
   - all `pom.xml` files, including `benchmarks` and `ucumate-python-bundle`, which are not part of the parent build
     (`ucumate-python-bundle` has it twice: its own version and `ucumate-core`)
   - `readme.md` and `docs/*.md`
   - `ucumate-python/pyproject.toml` and `ucumate-python/README.md`
   - not in `ucumate-demo`, and not in comments about old versions (i.e. `StorageFormat.java`)

   Check for leftovers with `git grep -nF 'OLD.VERSION' -- ':!*.csv' ':!ucumate-demo'`.
3. **PR:** commit, push, open a PR and merge it once it is green. Merging also publishes the docs, so deploy soon after.
4. **Maven Central:** on the merged `main`:
   ```bash
   git switch main && git pull
   mvn clean deploy -DskipTests
   ```
   - Needs the `central` credentials in `~/.m2/settings.xml` and the GPG key.
   - This can't be undone, a published version can't be replaced.
   - `BUILD SUCCESS` only means uploaded. Check the status on https://central.sonatype.com/publishing/deployments.
5. **GitHub release:** create the release with the new tag `vX.Y.Z` on `main` and write the release notes.
6. **Python:** wait until `ucumate-core` X.Y.Z is on
   [Maven Central](https://repo1.maven.org/maven2/io/github/fhnaumann/ucumate-core/) (about 10 to 30 minutes), because the
   workflow downloads it from there. Then push the tag, which starts `release-python.yml` and publishes to PyPI:
   ```bash
   git tag python-vX.Y.Z && git push origin python-vX.Y.Z
   ```
   - When starting the workflow manually instead, select `pypi`. The default is `testpypi`.
   - The Python tests only run in this workflow, not in the PR.
