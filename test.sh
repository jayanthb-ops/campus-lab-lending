#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
rm -rf out-test
mkdir -p out-test
javac -d out-test $(find src test -name '*.java')
java -cp out-test com.campuslab.CampusLabTestRunner
