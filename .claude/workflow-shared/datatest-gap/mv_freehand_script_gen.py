"""Add the vs `hit mv/freehand-script1` to the mv storage zip (used by mv MVHit_GroupAndAggregates_Spec,
case 'freehand-script1'; see docs/test-gap-assessment/vsfreehand.md, MV).

usage: python mv_freehand_script_gen.py <src.zip> <dst.zip>
       src = mv/src/test/resources/config/mvStorage.zip (without the new vs); dst must be another file
       (copy it over the src afterwards)

Every Freehand vs of the mv module has no formula cell, so they run on the quick path (temp crosstabs) and on
the detail columns, never on the script path. This one is a copy of `hit mv/freehand1` with one change: the
header text cell (0, 0) `Year(ORDER_DATE)` becomes the formula cell 'Year(ORDER_DATE)' (a JavaScript string,
the same text), which forces the whole table onto the script path, as one formula cell does in the UI.
Only the new vs, its blob-index entry and its folder entry are added; every other zip entry is copied.
The vs XML of this zip has CRLF line ends, kept as they are. The timestamp is fixed, so running it again
gives the same blobs.
"""
import hashlib
import json
import os
import sys
import time
import zipfile
from datetime import datetime, timezone

SRC_NAME = 'hit mv/freehand1'
NEW_NAME = 'hit mv/freehand-script1'
NOW = 1796169600000  # 2026-12-02 00:00 UTC
NL = '\r\n'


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

    # the identifier of the asset
    ident = 'identifier="%s"' % key(SRC_NAME)
    assert xml.count(ident) == 1
    xml = xml.replace(ident, 'identifier="%s"' % key(NEW_NAME), 1)

    # the header text cell (0, 0) of the first header region becomes a formula cell
    head = '<cell row="0" column="0">' + NL + '<cellBinding  type="%s" btype="2" expansion="0" pageAfter="false" ' \
           'mergeCells="false" timeSeries="false" fmode="-1">' + NL + '<value><![CDATA[%s]]></value>'
    cell = head % ('1', 'Year(ORDER_DATE)')
    # the layout is in the assembly info and in the state copy of it (state_calctable): both are changed
    assert xml.count(cell) == 2, xml.count(cell)
    xml = xml.replace(cell, head % ('3', "'Year(ORDER_DATE)'"))

    data = xml.encode('utf-8')
    dg = hashlib.md5(data).hexdigest()
    stamp = datetime.fromtimestamp(NOW / 1000, timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.') + '%03dZ' % (NOW % 1000)
    meta = json.loads(json.dumps(old['metadata']))
    meta['identifier'] = key(NEW_NAME)
    sp[key(NEW_NAME)] = {'path': key(NEW_NAME), 'digest': dg, 'length': len(data), 'lastModified': stamp,
                         'metadata': meta}

    folder = sp['1^4097^__NULL__^hit mv^host-org']['metadata']['folder']['entries']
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
