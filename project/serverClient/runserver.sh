#!/bin/bash

# write roboflow api key into roboflow file
if [[ -f ./roboflow ]]; then
  export ROBOFLOW_API_KEY=$(<./roboflow)
else
  echo "Fehler: Datei './roboflow' nicht gefunden." >&2
  exit 1
fi

uvicorn server:app --reload --log-level=debug
