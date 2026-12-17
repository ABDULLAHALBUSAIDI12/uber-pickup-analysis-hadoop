#!/bin/bash
# Downloads the 6 Uber pickup files (April to September 2014) into the data folder
mkdir -p data
for m in apr may jun jul aug sep; do
  curl -L -o data/uber-raw-data-${m}14.csv \
    https://raw.githubusercontent.com/fivethirtyeight/uber-tlc-foil-response/master/uber-trip-data/uber-raw-data-${m}14.csv
done
