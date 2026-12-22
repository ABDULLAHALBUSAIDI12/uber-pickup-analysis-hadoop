#!/usr/bin/env python3
"""Mapper for the Uber Pickup Analysis project (Hadoop Streaming).

Input : one line of the CSV file from standard input, for example
        "4/1/2014 0:11:00",40.769,-73.9549,"B02512"
Output: day of week, hour and the number 1, separated by tabs, for example
        2-Tuesday<TAB>00<TAB>1
"""
import sys
from datetime import datetime

# Day names with a number in front so the output is sorted Monday to Sunday
DAY_NAMES = ["1-Monday", "2-Tuesday", "3-Wednesday", "4-Thursday",
             "5-Friday", "6-Saturday", "7-Sunday"]

for line in sys.stdin:
    # Step 1: remove the quotation marks and the spaces around the line
    line = line.replace('"', '').strip()

    # Step 2: skip empty lines and the header line of each CSV file
    if not line or line.startswith("Date/Time"):
        continue

    # Step 3: split the line into its 4 fields: Date/Time, Lat, Lon, Base
    fields = line.split(",")
    if len(fields) != 4:
        continue

    try:
        # Step 4: read the date and time from the first field
        pickup_time = datetime.strptime(fields[0].strip(), "%m/%d/%Y %H:%M:%S")
    except ValueError:
        # The date could not be read, so the record is skipped
        continue

    # Step 5: get the day of the week (0 = Monday ... 6 = Sunday) and the hour (0-23)
    day = DAY_NAMES[pickup_time.weekday()]
    hour = "%02d" % pickup_time.hour

    # Step 6: write the output pair, for example 2-Tuesday<TAB>00<TAB>1
    print("%s\t%s\t1" % (day, hour))
