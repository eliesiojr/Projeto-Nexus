"""Check the local handoff and write a digest of each packaged build."""
from pathlib import Path
import hashlib, zipfile, re, sys
source_only="--source-only" in sys.argv
root=Path(__file__).resolve().parents[1]
version=next(line.split('=',1)[1] for line in (root/'gradle.properties').read_text().splitlines() if line.startswith('modVersion='))
docs=list(root.glob('*.md'))+list((root/'docs').rglob('*.md'))
for name in ('AGENTS.md','README.md','RETOMADA.md','docs/MANUAL.md','docs/ENGENHARIA.md','docs/RASTREABILIDADE.md','docs/correcoes-original.md'):
    assert (root/name).is_file(),name
for p in docs:
    for link in re.findall(r'\]\(([^)]+)\)',p.read_text(encoding='utf-8-sig')):
        if link.startswith(('https:','http:','#','mailto:')):continue
        if source_only and link.endswith('.jar') and 'releases/' in link:continue
        assert (p.parent/link.split('#')[0]).exists(),(p,link)
todo=(root/'RETOMADA.md').read_text(encoding='utf8')
for i in range(1,7):assert '## P'+str(i)+' ' in todo,i
if source_only:
    print('PASS source docs and priorities (without release verification)')
    sys.exit(0)
jar='nexus-'+version+'.jar'
release=root/'releases'
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
assert (release/jar).exists(),jar
if (root/'build/libs'/jar).exists():assert digest(root/'build/libs'/jar)==digest(release/jar),jar
lines=[]
for path in sorted(release.glob('*.jar')):
    with zipfile.ZipFile(path) as z:
        assert z.testzip() is None,path
        assert 'dev/nexusstorage/Nexus.class' in z.namelist()
        assert not any('NexusTests' in f or 'ParityTests' in f or 'TerminalSmoke' in f for f in z.namelist())
    lines.append(digest(path)+'  '+path.name)
(release/'SHA256SUMS.txt').write_text('\n'.join(lines)+'\n',encoding='utf8')
print('PASS',version,len(docs),'Markdown files, local links, six priorities,',len(lines),'releases')
