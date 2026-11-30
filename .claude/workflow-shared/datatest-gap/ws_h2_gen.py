"""Add the H2 sample worksheet DB/h2Samples to the dbmatrix storage zip (used by dbmatrix WSMultiDB_Spec.h2Samples;
see docs/test-gap-assessment/ws.md, G11 items 4 and 5): the G11 date grouping and max rows cases on H2.

usage: python ws_h2_gen.py <src.zip> <dst.zip>
       src = the output of ws_pair_gen.py, dst = dbmatrix/src/test/resources/config/dbmatrix-storage.zip; then
       ws_dbmatrix_split.py derives the ws zip (README, zip chain).

Data source Access (jdbc:h2:$(data.home)/datacomposition, only read by the specs). Its tables are not the ORDERS /
CUSTOMERS of the server databases: ORDERS (ORDERNO 1-120, CUSTOMER_ID 1-20, DISCOUNT, ORDERDATE TIMESTAMP 2001-01-13 ..
2003-12-27), CUSTOMERS (CUSTOMER_ID 1-20, STATE). So the cases are the G11 ones on these columns:
- date grouping: all 120 orders by WeekOfYear, DayOfWeek, Week and Quarter of ORDERDATE plus ORDERNO, Count(CUSTOMER_ID);
  H2_<option>NoSQL group a script expression copy (in memory). sqlhelper.xml declares no date functions for h2, so the
  pushed tables are grouped in memory too (their plan files show it).
- max rows: top (ORDERNO descending, max 5), distinct (CUSTOMER_ID descending, max 5), groupSort (Count by CUSTOMER_ID
  sorted descending, max 3), groupMem (Count and Mode(DISCOUNT) by CUSTOMER_ID, no sort, max 3: in memory), each top /
  distinct / groupSort inner joined with CUSTOMERS so its SQL becomes a subquery. sqlhelper.xml marks maxrows
  unsupported for h2, so the limit is not in the SQL (as on Informix).
The table XML comes from the helpers of ws_g11_gen.py (imported; its zip writing only runs as a script).
"""
import importlib.util, os, sys, zipfile, hashlib, json, time
from datetime import datetime, timezone

HERE = os.path.dirname(os.path.abspath(__file__))


def load(name):
    """import a sibling generator as a module (its zip writing only runs as a script)"""
    spec = importlib.util.spec_from_file_location(name[:-3], os.path.join(HERE, name))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return vars(module)


g11 = load('ws_g11_gen.py')
date_grouped, ptable, inner_join = g11['date_grouped'], g11['ptable'], g11['inner_join']

# the table names and properties as the existing Access tables use them (datacomposition/checkMergeable/CM1)
PROPS = [('__table_type__', 'TABLE')]
DB = {'name': 'H2', 'prefix': 'Access', 'props': PROPS,
      'CUSTOMERS': ('customers', {'id': ('CUSTOMER_ID', 'integer', 4), 'state': ('STATE', None, 12)}),
      'ORDERS': ('orders', {'oid': ('ORDERNO', 'integer', 4), 'cust': ('CUSTOMER_ID', 'integer', 4),
                            'disc': ('DISCOUNT', 'double', 8), 'date': ('ORDERDATE', 'timeInstant', 93)})}

out = []

# ---- date grouping (G11 item 4)
DATE_TABLES = [('weekOfYear', 515), ('dayOfWeek', 519), ('week', 2), ('quarter', 4)]
cols = ['oid', 'cust', 'date']
for j, (t, option) in enumerate(DATE_TABLES):
    out.append(date_grouped(DB, 'ORDERS', 'H2_%s' % t, cols, [], [('date', option), ('oid', None)],
                            [('Count', 'cust')], 20 + j * 140, 20))
for j, (t, option) in enumerate(DATE_TABLES[:3]):
    out.append(date_grouped(DB, 'ORDERS', 'H2_%sNoSQL' % t, cols, [], [('date', option), ('oid', None)],
                            [('Count', 'cust')], 20 + j * 140, 140, mergeable=False))

# ---- max rows (G11 item 5)
y = 260
out += [ptable(DB, 'CUSTOMERS', 'H2_C', ['id', 'state'], 20, y + 120),
        ptable(DB, 'ORDERS', 'H2_top', ['oid', 'cust'], 20, y, sort=[('oid', True)], maxrow=5),
        ptable(DB, 'ORDERS', 'H2_distinct', ['cust'], 160, y, sort=[('cust', True)], distinct=True, maxrow=5),
        ptable(DB, 'ORDERS', 'H2_groupMem', ['cust', 'oid', 'disc'], 440, y, maxrow=3, group='cust',
               aggs=[('Count', 'oid'), ('Mode', 'disc')]),
        ptable(DB, 'ORDERS', 'H2_groupSort', ['cust', 'oid'], 300, y, maxrow=3, group='cust',
               aggs=[('Count', 'oid')], sort=[('cust', True)]),
        inner_join(DB, 'H2_topJoin', 'H2_top', ['oid', 'cust'], 'ORDERS', 'H2_C', ['id', 'state'], 'CUSTOMERS',
                   'cust', 'id', 160, y + 120),
        inner_join(DB, 'H2_distinctJoin', 'H2_distinct', ['cust'], 'ORDERS', 'H2_C', ['id', 'state'], 'CUSTOMERS',
                   'cust', 'id', 300, y + 120),
        inner_join(DB, 'H2_groupSortJoin', 'H2_groupSort', ['cust', 'oid'], 'ORDERS', 'H2_C', ['id', 'state'],
                   'CUSTOMERS', 'cust', 'id', 440, y + 120)]


def main():
    # fixed timestamp so that regenerating gives the same blobs
    now = int(datetime(2026, 11, 30, tzinfo=timezone.utc).timestamp() * 1000)
    path = 'DB/h2Samples'
    key = '1^2^__NULL__^%s^host-org' % path
    xml = ('<?xml version="1.0" encoding="UTF-8"?>\n<?inetsoft-asset classname="inetsoft.uql.asset.Worksheet" identifier="%s"?>\n'
           '<worksheet modified="%d" modifiedBy="admin" createdBy="admin" created="%d" class="inetsoft.uql.asset.Worksheet" offline="false">\n'
           '<Version>14.0</Version>\n<worksheetInfo>\n<worksheetInfo class="inetsoft.uql.asset.WorksheetInfo"  inputmax="50000" '
           'messageLevels="Error,Warning,Info" worksheetMode="2">\n</worksheetInfo></worksheetInfo>\n'
           '<primary><![CDATA[H2_weekOfYear]]></primary>\n<assemblies>\n%s\n</assemblies>\n</worksheet>\n') % (
        key, now, now, '\n'.join('<oneAssembly>%s</oneAssembly>' % a for a in out))
    data = xml.encode('utf-8')

    src, dst = sys.argv[1], sys.argv[2]
    zin = zipfile.ZipFile(src)
    raw = zin.read('blob-index.json').decode('utf-8')
    idx = json.loads(raw)
    assert json.dumps(idx, separators=(',', ':'), ensure_ascii=False) == raw
    sp = idx['host-org__indexedStorage']
    assert key not in sp
    stamp = datetime.fromtimestamp(now / 1000, timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.') + '%03dZ' % (now % 1000)
    dg = hashlib.md5(data).hexdigest()
    sp[key] = {'path': key, 'digest': dg, 'length': len(data), 'lastModified': stamp,
               'metadata': {'@class': 'inetsoft.util.BlobIndexedStorage' + '$' + 'Metadata',
                            'className': 'inetsoft.uql.asset.Worksheet', 'identifier': key, 'folder': None}}
    sp['1^1^__NULL__^DB^host-org']['metadata']['folder']['entries'].append(
        {'scope': 1, 'type': 'WORKSHEET', 'user': None, 'path': path, 'alias': None, 'favoritesUser': '',
         'identifier': key, 'description': 'Data Worksheet/' + path, 'folder': False, 'createdUsername': 'admin',
         'createdDate': now, 'modifiedUsername': 'admin', 'modifiedDate': now,
         'properties': {'isEdit': 'false', 'worksheet.type': '4'}})
    zout = zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED)
    for info in zin.infolist():
        payload = (json.dumps(idx, separators=(',', ':'), ensure_ascii=False).encode('utf-8')
                   if info.filename == 'blob-index.json' else zin.read(info.filename))
        zout.writestr(info, payload, compress_type=zipfile.ZIP_DEFLATED)
    zout.writestr(zipfile.ZipInfo('blobs/%s/%s' % (dg[:2], dg[2:]), date_time=time.gmtime(now / 1000)[:6]), data,
                  compress_type=zipfile.ZIP_DEFLATED)
    zout.close()
    print('%s: %d tables, digest %s, %d bytes' % (path, len(out), dg, len(data)))


if __name__ == '__main__':
    main()
