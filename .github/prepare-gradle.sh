#!/usr/bin/env bash
# Use the official GitHub distribution in this runner's checkout only.
set -euo pipefail
[[ ${GITHUB_ACTIONS:-} == true ]] || { echo "Expected GitHub Actions" >&2; exit 1; }
cd "$(dirname "$0")/.."
file=gradle/wrapper/gradle-wrapper.properties
version=9.5.1
sha256=bafc141b619ad6350fd975fc903156dd5c151998cc8b058e8c1044ab5f7b031f
archive="gradle-$version-bin.zip"
url="https://github.com/gradle/gradle-distributions/releases/download/v$version/$archive"
if [[ $(grep -c '^distributionUrl=' "$file") != 1 || $(grep '^distributionUrl=' "$file" | tr -d '\r') != *"/$archive" ]]; then
    echo "Update the CI distribution and checksum for this Gradle Wrapper" >&2
    exit 1
fi
sed -i -e "s|^distributionUrl=.*|distributionUrl=$url|" -e '/^distributionSha256Sum=/d' "$file"
printf '\ndistributionSha256Sum=%s\n' "$sha256" >> "$file"
echo "Using $url"
