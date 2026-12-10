#!/usr/bin/env bash
set -euo pipefail

sbt -DrunLocal=true "Gatling / test"
