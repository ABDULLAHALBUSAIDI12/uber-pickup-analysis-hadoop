#!/usr/bin/env python3
"""Reducer for the Uber Pickup Analysis project (Hadoop Streaming).

Input : sorted lines from the mapper, for example 2-Tuesday<TAB>00<TAB>1
Output: day of week, hour and the total number of pickups, for example
        2-Tuesday<TAB>00<TAB>12345

The same script is also used as the combiner.
"""
import sys

current_key = None
current_total = 0

for line in sys.stdin:
    line = line.rstrip("\n")
    if not line:
        continue

    # Step 1: the key is the day and hour, the value is the last field
    key, value = line.rsplit("\t", 1)

    try:
        count = int(value)
    except ValueError:
        continue

    # Step 2: the input is sorted, so equal keys arrive one after another
    if key == current_key:
        current_total += count
    else:
        # Step 3: a new key starts, so write the total of the previous key
        if current_key is not None:
            print("%s\t%d" % (current_key, current_total))
        current_key = key
        current_total = count

# Step 4: write the total of the last key
if current_key is not None:
    print("%s\t%d" % (current_key, current_total))
