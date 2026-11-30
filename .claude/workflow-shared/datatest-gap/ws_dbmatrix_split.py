"""Remove the worksheets of the dbmatrix module from the ws storage zip.

usage: python ws_dbmatrix_split.py <src.zip> <dst.zip>
       src = the output of the zip chain (ws_pair_gen.py), which is also the dbmatrix storage zip
             (dbmatrix/src/test/resources/config/dbmatrix-storage.zip),
       dst = the ws storage zip to write (ws/src/test/resources/config/wsStorage.zip). Run ./mvnw clean -pl ws after.

Removes, for every DB/ worksheet that only the dbmatrix specs use (WSMultiDB_Spec, WSPair_Spec, WSPairDst_Spec):
its blob-index entry, its entry in the DB folder and its blob file. The DB/ worksheets of the ws specs (KEEP) and every
other entry are copied unchanged. The generators add these worksheets without dependency or key-value entries, so
there is nothing else to remove.
"""
import json
import sys
import zipfile

KEEP = {'DB/clickhouse_sql', 'DB/clickhouse', 'DB/dateInRolling', 'DB/avgKeepType', 'DB/relativeDates'}
FOLDER = '1^1^__NULL__^DB^host-org'


def main():
    src, dst = sys.argv[1], sys.argv[2]
    zin = zipfile.ZipFile(src)
    raw = zin.read('blob-index.json').decode('utf-8')
    idx = json.loads(raw)
    assert json.dumps(idx, separators=(',', ':'), ensure_ascii=False) == raw
    sp = idx['host-org__indexedStorage']
    folder = sp[FOLDER]['metadata']['folder']
    drop = [e for e in folder['entries'] if e['path'] not in KEEP]
    missing = KEEP - {e['path'] for e in folder['entries']}
    assert not missing, missing
    blobs = set()
    for e in drop:
        assert e['type'] == 'WORKSHEET' and e['path'].startswith('DB/'), e
        entry = sp.pop(e['identifier'])
        dg = entry['digest']
        blobs.add('blobs/%s/%s' % (dg[:2], dg[2:]))
    folder['entries'] = [e for e in folder['entries'] if e['path'] in KEEP]
    # a blob still referenced by another entry (same content) stays
    for space in idx.values():
        for entry in space.values():
            if isinstance(entry, dict) and entry.get('digest'):
                blobs.discard('blobs/%s/%s' % (entry['digest'][:2], entry['digest'][2:]))
    zout = zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED)
    for info in zin.infolist():
        if info.filename in blobs:
            continue
        payload = (json.dumps(idx, separators=(',', ':'), ensure_ascii=False).encode('utf-8')
                   if info.filename == 'blob-index.json' else zin.read(info.filename))
        zout.writestr(info, payload, compress_type=zipfile.ZIP_DEFLATED)
    zout.close()
    print('removed %d worksheets (%d blobs), kept %s' % (len(drop), len(blobs), ', '.join(sorted(KEEP))))


if __name__ == '__main__':
    main()
