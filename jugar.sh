#!/bin/sh
# Lanza el Wordle (macOS / Linux).
cd "$(dirname "$0")"
exec java -Dfile.encoding=UTF-8 -jar WordleManu.jar "$@"
