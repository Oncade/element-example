#!/usr/bin/env bash

set -euo pipefail

echo -n "Building..."
mvn clean package -DskipTests > /dev/null
echo "OK"

cd example

echo -n "Removing old libs..."
rm -f lib/dev.getelements.elements.crossfire.server-1.0.4.jar
git rm -fr lib || true 
echo "OK"

mkdir -p lib

echo -n "Copying new build..."
cp ../target/Example-1.0.jar ../target/element-libs/* lib/
echo "OK"

echo -n "Adding build to repo..."
git add *
echo "OK"

echo -n "Commit build..."
git commit --amend --no-edit
echo "OK"

echo -n "Push build..."
git push -f origin main
echo "OK"
