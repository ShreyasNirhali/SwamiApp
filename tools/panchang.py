"""Writes app/src/main/assets/panchang.json: the tithi of every day, the full and new moons with their
times, and the sankashti chaturthis with the moonrise in each town.

    pip install ephem
    python tools/panchang.py 2026-12-01 2028-12-31

Times are Indian Standard Time. Tithis are for sunrise in Pune, months are amanta as in Maharashtra.
The moonrise is that of the centre of the moon without refraction, as published panchangs give it.
"""
import datetime as dt
import json
import math
import pathlib
import sys

import ephem

IST = dt.timedelta(hours=5, minutes=30)
TOWNS = {
    "अकोला": (20.71, 77.00), "अक्कलकोट": (17.53, 76.20), "अमरावती": (20.93, 77.75), "अलिबाग": (18.64, 72.87),
    "अहिल्यानगर": (19.09, 74.74), "ओरोस": (16.11, 73.70), "कोल्हापूर": (16.70, 74.24), "गडचिरोली": (20.18, 80.00),
    "गोंदिया": (21.46, 80.20), "चंद्रपूर": (19.95, 79.30), "छत्रपती संभाजीनगर": (19.88, 75.34),
    "जळगाव": (21.01, 75.56), "जालना": (19.84, 75.88), "ठाणे": (19.22, 72.98), "धाराशिव": (18.18, 76.04),
    "धुळे": (20.90, 74.77), "नंदुरबार": (21.37, 74.24), "नांदेड": (19.15, 77.31), "नागपूर": (21.15, 79.09),
    "नाशिक": (19.99, 73.79), "परभणी": (19.27, 76.77), "पालघर": (19.70, 72.77), "पुणे": (18.52, 73.86),
    "बीड": (18.99, 75.76), "बुलढाणा": (20.53, 76.18), "भंडारा": (21.17, 79.65), "मुंबई": (19.08, 72.88),
    "यवतमाळ": (20.39, 78.13), "रत्नागिरी": (16.99, 73.31), "लातूर": (18.40, 76.58), "वर्धा": (20.75, 78.60),
    "वाशिम": (20.11, 77.13), "सांगली": (16.85, 74.58), "सातारा": (17.68, 74.00), "सोलापूर": (17.66, 75.91),
    "हिंगोली": (19.72, 77.15),
}


def utc(day, hours=0.0):
    return ephem.Date(dt.datetime(day.year, day.month, day.day) + dt.timedelta(hours=hours) - IST)


def longitude(body, t):
    body.compute(t, epoch=t)
    return math.degrees(ephem.Ecliptic(body, epoch=t).lon)


def elongation(t):
    return (longitude(ephem.Moon(), t) - longitude(ephem.Sun(), t)) % 360


def tithi(t):
    return int(elongation(t) / 12) + 1


def month(t):
    """The amanta month as a number from 0 for Chaitra: the sign the sun enters during it names it."""
    new_moon = ephem.previous_new_moon(t)
    ayanamsa = 23.853 + (new_moon - ephem.Date("2000/1/1")) / 365.25 * 50.29 / 3600
    return (int((longitude(ephem.Sun(), new_moon) - ayanamsa) % 360 // 30) + 1) % 12


def rising(body, day, place, hour, centre):
    o = ephem.Observer()
    o.lat, o.lon = map(str, place)
    o.pressure, o.horizon, o.date = 0, "0" if centre else "-0:34", utc(day, hour)
    return o.next_rising(body, use_center=centre)


def reaches(degrees, t):
    """The first moment after t at which the moon is that far ahead of the sun."""
    step = 0.1
    gap = lambda x: (elongation(x) - degrees + 180) % 360 - 180
    while not (gap(t) < 0 <= gap(ephem.Date(t + step))):
        t = ephem.Date(t + step)
    low, high = t, ephem.Date(t + step)
    for _ in range(25):
        middle = ephem.Date((low + high) / 2)
        low, high = (middle, high) if gap(middle) < 0 else (low, middle)
    return high


def local(t):
    return ephem.Date(t).datetime() + IST + dt.timedelta(seconds=30)  # rounded to the minute


def main(first, last):
    pune = TOWNS["पुणे"]
    count = (last - first).days + 1
    days = [first + dt.timedelta(i) for i in range(-1, count + 1)]
    sunrise = {d: rising(ephem.Sun(), d, pune, 0, False) for d in days}
    moonrise = {d: rising(ephem.Moon(), d, pune, 14, True) for d in days}
    at_sunrise = {d: tithi(sunrise[d]) for d in days}
    inside = days[1:-1]

    moons, t = [], utc(first)
    while True:
        full = tithi(ephem.Date(t + 1)) <= 15
        number = 15 if full else 30
        start = reaches((number - 1) * 12, t)
        end = reaches(number * 12 % 360, start)
        t = ephem.Date(end + 1)
        begins, ends = local(start), local(end)
        # The day on which the sun rises in the tithi, or else the day on which it begins.
        day = next((d for d in days if at_sunrise[d] == number and begins.date() <= d <= ends.date()), begins.date())
        if day > last:
            break
        if day >= first:
            moons.append({"date": str(day), "moon": number, "month": month(ephem.Date((start + end) / 2)),
                          "start": begins.strftime("%Y-%m-%dT%H:%M"), "end": ends.strftime("%Y-%m-%dT%H:%M")})

    sankashtis, after = [], None
    for d in inside:
        today, before = tithi(moonrise[d]), tithi(moonrise[d - dt.timedelta(1)])
        # Where the chaturthi covers no moonrise at all, the vrat is on the later day.
        if today == 19 and before != 19 or today == 20 and before == 18:
            rises = [local(rising(ephem.Moon(), d, place, 14, True)) for place in TOWNS.values()]
            assert all(r.date() == d for r in rises)
            sankashtis.append({"date": str(d), "month": month(moonrise[d]),
                               "rise": [r.hour * 60 + r.minute for r in rises]})

    data = {"from": str(first), "towns": list(TOWNS), "days": [month(sunrise[d]) * 30 + at_sunrise[d] for d in inside],
            "moons": moons, "sankashtis": sankashtis}
    lines = [f"{json.dumps(k)}: " + (json.dumps(v, ensure_ascii=False) if k not in ("moons", "sankashtis") else
             "[\n  " + ",\n  ".join(json.dumps(x) for x in v) + "\n]") for k, v in data.items()]
    out = pathlib.Path(__file__).parent.parent / "app/src/main/assets/panchang.json"
    out.write_text("{\n" + ",\n".join(lines) + "\n}\n", encoding="utf-8")


if __name__ == "__main__":
    main(*map(dt.date.fromisoformat, sys.argv[1:3]))
