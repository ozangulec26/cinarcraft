"""Publish uploaded Fabric packs to the existing launcher manifest."""
from pathlib import Path
import hashlib, io, json, re, subprocess, zipfile

OPAQUE = 'karımoh.jar'

def refresh(root, stamp):
    manifest = root / 'guncelleme.json'
    data = json.loads(manifest.read_text(encoding='utf-8'))
    launcher = data.get('launcher', {}).get('jar')
    old_entries = data.get('modlar', [])
    opaque = next((m for m in old_entries if m.get('ad') == OPAQUE), None)
    groups, by_name = {}, {}
    def nested_ids(jar):
        found = set()
        meta = json.loads(jar.read('fabric.mod.json'))
        for child in meta.get('jars', []):
            name = child['file']
            # Never examine the prohibited archive, including an opaque nested copy.
            if Path(name).name.casefold() in {OPAQUE.casefold(), 'karimoh-original.jar'}:
                continue
            with zipfile.ZipFile(io.BytesIO(jar.read(name))) as nested:
                if 'fabric.mod.json' in nested.namelist():
                    found.add(json.loads(nested.read('fabric.mod.json'))['id'])
                    found.update(nested_ids(nested))
        return found
    for path in sorted(root.glob('*.jar')):
        if path.name == OPAQUE:
            if opaque is None:
                raise ValueError('Opaque JAR requires an existing manifest entry; it will not be examined')
            continue
        if path.name == launcher:
            data['launcher']['jarSha'] = hashlib.sha256(path.read_bytes()).hexdigest()
            continue
        with zipfile.ZipFile(path) as jar:
            meta = json.loads(jar.read('fabric.mod.json'))
            included = nested_ids(jar) if meta['id'] == 'modsoforosbular' else set()
        version = str(meta['version'])
        key = tuple((0, int(p)) if p.isdigit() else (1, p.lower()) for p in re.findall(r'\d+|\D+', version))
        item = {'path': path, 'meta': meta, 'included': included, 'rank': (stamp(path), key, path.name)}
        groups.setdefault(meta['id'], []).append(item)
        by_name[path.name] = meta['id']
    selected = {mid: max(items, key=lambda i: i['rank']) for mid, items in groups.items()}
    pack = selected.get('modsoforosbular')
    included = pack['included'] if pack else set()
    # The merged pack supplies these dependencies internally, so standalone copies must go.
    cleanup = set(data.get('kaldir', [])) | included
    selected = {mid: item for mid, item in selected.items() if mid not in included}
    entries, done = [], set()
    def entry(mid, old=None):
        item = selected[mid]; path = item['path']; prefixes = list((old or {}).get('sil', []))
        if mid == 'modsoforosbular': prefixes += ['modsoforosbular-', 'CinarCraft-']
        prefixes += [i['path'].name for i in groups[mid] if i['path'] != path]
        return {'ad': path.name, 'sha256': hashlib.sha256(path.read_bytes()).hexdigest(), 'sil': list(dict.fromkeys(prefixes))}
    for old in old_entries:
        if old.get('ad') == OPAQUE:
            if (root / OPAQUE).is_file(): entries.append(old)
            continue
        mid = by_name.get(old['ad'])
        if mid is None:
            matches = [key for key, item in selected.items() if any(item['path'].name.startswith(p) for p in old.get('sil', []))]
            if len(matches) == 1: mid = matches[0]
        if mid in selected and mid not in done:
            entries.append(entry(mid, old)); done.add(mid)
    for mid in sorted(selected.keys() - done): entries.append(entry(mid))
    if pack:
        meta = pack['meta']; data['surum'] = str(meta['version'])
        data['modAdi'] = meta.get('name', 'Mods Of Orosbular ' + data['surum'])
        target = meta.get('depends', {}).get('minecraft')
        if target is not None: data['minecraft'] = target
    data['modlar'] = entries
    # Never remove the root pack or the explicitly opaque mod by mod-id cleanup.
    cleanup.discard('modsoforosbular')
    data['kaldir'] = sorted(cleanup)
    for item in entries: assert (root / item['ad']).is_file(), item['ad']
    manifest.write_text(json.dumps(data, ensure_ascii=False, indent=1)+'\n', encoding='utf-8')
    return data

if __name__ == '__main__':
    def git_stamp(path):
        out = subprocess.check_output(['git','log','-1','--format=%ct','--',str(path)], text=True).strip()
        return int(out or 0)
    result = refresh(Path('guncelleme'), git_stamp)
    print('Automatic update manifest:', ', '.join(m['ad'] for m in result['modlar']))
