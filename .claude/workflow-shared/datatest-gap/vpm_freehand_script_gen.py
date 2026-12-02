"""Add the vs `VPM/VPM_Freehand_Script1` to the vpm storage zip (used by vpm VPM_Freehand_Spec; see
docs/test-gap-assessment/vsfreehand.md, VPM).

usage: python vpm_freehand_script_gen.py <src.zip> <dst.zip>
       src = vpm/src/test/resources/config/vpm-storage.zip (without the new vs); dst must be another file
       (copy it over the src afterwards)

No vs of the vpm module has a Freehand table that a case runs (VPM/VPM_VS_Assemblies has one, no spec uses it). That
one groups the worksheet `lm` by CITY and sums CUSTOMER_ID; the VPM hides both columns for every user but admin. A
Freehand table runs on the quick path (a temp crosstab) unless something forces the script path (the detail table).
This vs is a copy of it with one change: the sort of the group cell CITY is "original order" (sort="0"), which
CalcTableVSAQuery.quickCheck refuses (a column is always sorted in a crosstab), so the table runs on the script
path and reads the same columns from the detail. The text of the cell stays the same.
Only the new vs, its blob-index entry and its folder entry are added; every other zip entry is copied.
The vs XML has CRLF line ends, kept as they are. The timestamp is fixed.
"""
import hashlib
import json
import os
import re
import sys
import time
import zipfile
from datetime import datetime, timezone

SRC_NAME = 'VPM/VPM_VS_Assemblies'
NEW_NAME = 'VPM/VPM_Freehand_Script1'
FOLDER_KEY = '1^4097^__NULL__^VPM^host-org'
NOW = 1796169600000  # 2026-12-02 00:00 UTC


def key(name):
    return '1^128^__NULL__^%s^host-org' % name


def main():
    src, dst = sys.argv[1], sys.argv[2]
    if os.path.abspath(src) == os.path.abspath(dst):
        sys.exit('dst must not be src')

    zin = zipfile.ZipFile(src)
    raw = zin.read('blob-index.json').decode('utf-8')
    idx = json.loads(raw)
    assert json.dumps(idx, separators=(',', ':'), ensure_ascii=False) == raw
    sp = idx['host-org__indexedStorage']
    assert key(NEW_NAME) not in sp, 'already there'

    old = sp[key(SRC_NAME)]
    digest = old['digest']
    xml = zin.read('blobs/%s/%s' % (digest[:2], digest[2:])).decode('utf-8')

    ident = 'identifier="%s"' % key(SRC_NAME)
    assert xml.count(ident) == 1
    xml = xml.replace(ident, 'identifier="%s"' % key(NEW_NAME), 1)

    # the group cell CITY of the Freehand table: sort "1" (ascending) -> "0" (original order). The layout is in
    # the assembly info and in the state copy of it: both are changed
    pattern = re.compile(r'(<cellBinding [^>]*>\r\n<value><!\[CDATA\[PUBLIC\.CUSTOMERS:CITY\]\]></value>'
                         r'(?:(?!</cellBinding>).)*?<groupSort sort=")1(")', re.S)
    found = pattern.findall(xml)
    assert len(found) == 2, len(found)
    xml = pattern.sub(r'\g<1>0\g<2>', xml)

    data = xml.encode('utf-8')
    dg = hashlib.md5(data).hexdigest()
    stamp = datetime.fromtimestamp(NOW / 1000, timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.') + '%03dZ' % (NOW % 1000)
    meta = json.loads(json.dumps(old['metadata']))
    meta['identifier'] = key(NEW_NAME)
    sp[key(NEW_NAME)] = {'path': key(NEW_NAME), 'digest': dg, 'length': len(data), 'lastModified': stamp,
                         'metadata': meta}

    folder = sp[FOLDER_KEY]['metadata']['folder']['entries']
    src_entry = [e for e in folder if e['path'] == SRC_NAME]
    assert len(src_entry) == 1
    entry = json.loads(json.dumps(src_entry[0]))
    entry['path'] = NEW_NAME
    entry['identifier'] = key(NEW_NAME)
    entry['description'] = 'Dashboard/' + NEW_NAME
    entry['createdDate'] = NOW
    entry['modifiedDate'] = NOW
    folder.append(entry)

    zout = zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED)
    for info in zin.infolist():
        payload = (json.dumps(idx, separators=(',', ':'), ensure_ascii=False).encode('utf-8')
                   if info.filename == 'blob-index.json' else zin.read(info.filename))
        zout.writestr(info, payload, compress_type=zipfile.ZIP_DEFLATED)
    zout.writestr(zipfile.ZipInfo('blobs/%s/%s' % (dg[:2], dg[2:]), date_time=time.gmtime(NOW / 1000)[:6]), data,
                  compress_type=zipfile.ZIP_DEFLATED)
    zout.close()
    print('%s: digest %s, %d bytes' % (NEW_NAME, dg, len(data)))


if __name__ == '__main__':
    main()
