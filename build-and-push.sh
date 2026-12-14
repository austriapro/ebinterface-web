#!/bin/sh
#
# The MIT License (MIT)
#
# Copyright (c) 2015-2026 AUSTRIAPRO
#

# Builds the Docker image for linux/amd64 and linux/arm64 and pushes it, tagged with $version and latest.
# The image contains the WAR from the local build.

# Usage: build-and-push.sh [version]
#   version  The version to tag the image with - default: 1.0.9
if [ $# -gt 1 ]; then
  echo "Usage: $0 [version]" >&2
  exit 2
fi
version=${1:-2.0.0}

mvn clean install -DskipTests=true || exit 1
docker login -u ebinterface || exit 1

echo Starting buildx
docker buildx rm ebinterface-web || true
docker buildx create --name ebinterface-web --driver docker-container
# Multi-platform images cannot be loaded into the local image store, so build and push in one step
docker buildx build --builder ebinterface-web --platform=linux/amd64,linux/arm64 --push --pull -t ebinterface/validator-web:$version -t ebinterface/validator-web:latest .
