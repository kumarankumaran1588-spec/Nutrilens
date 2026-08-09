#!/usr/bin/env python3
"""
Rebuilds app/src/main/assets/foods.json from the USDA Standard Reference flat files.

The bundled database already contains ~7,900 USDA foods. Use this only if you want to
refresh or expand it.

1) Download FOOD_DES.txt and NUT_DATA.txt (USDA SR flat files). A public-domain mirror:
     https://github.com/czarandy/usda  (data/ folder)
2) Put them next to this script.
3) Run:  python3 build_food_db.py
4) The script writes ../app/src/main/assets/foods.json

Data: USDA FoodData Central / Standard Reference — public domain (CC0).
"""
import json, os

# Per-100g nutrient numbers -> short keys used by the app
NUT = {'208':'k','203':'p','204':'f','205':'c','291':'fb','269':'sg',
       '307':'na','301':'ca','303':'fe','306':'po'}

def main():
    names = {}
    with open('FOOD_DES.txt', encoding='latin-1') as fh:
        for line in fh:
            p = line.rstrip('\r\n').split('^')
            if len(p) > 2:
                names[p[0]] = p[2]

    foods = {}
    with open('NUT_DATA.txt', encoding='latin-1') as fh:
        for line in fh:
            p = line.rstrip('\r\n').split('^')
            if len(p) < 3:
                continue
            ndb, nutr, val = p[0], p[1], p[2]
            if nutr in NUT and val:
                try:
                    foods.setdefault(ndb, {})[NUT[nutr]] = round(float(val), 2)
                except ValueError:
                    pass

    out = []
    for ndb, vals in foods.items():
        if 'k' not in vals or ndb not in names:
            continue
        entry = {'n': names[ndb]}
        for key in ['k','p','c','f','fb','sg','na','ca','fe','po']:
            entry[key] = vals.get(key, 0)
        out.append(entry)
    out.sort(key=lambda e: e['n'].lower())

    dst = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'assets', 'foods.json')
    with open(dst, 'w') as fh:
        json.dump(out, fh, separators=(',', ':'), ensure_ascii=False)
    print(f"Wrote {len(out)} foods to {dst}")

if __name__ == '__main__':
    main()
