"""Import the supplied 2026-27 NBA PDFs into the Android offline schedule.
Requires pypdf and tzdata (Windows zoneinfo). No runtime network dependency.
python tools/import-nba-schedule.py --source-dir C:/Users/Dell/Downloads
"""
import argparse, collections, datetime as dt, hashlib, json, re
from pathlib import Path
from zoneinfo import ZoneInfo
from pypdf import PdfReader

ROOT = Path(__file__).resolve().parents[1]
NAMES = dict(zip(['Atlanta','Brooklyn','Boston','Charlotte','Chicago','Cleveland','Dallas','Denver','Detroit','Golden State','Houston','Indiana','LA Clippers','LA Lakers','Memphis','Miami','Milwaukee','Minnesota','New Orleans','New York','Oklahoma City','Orlando','Philadelphia','Phoenix','Portland','Sacramento','San Antonio','Toronto','Utah','Washington'],
                ['atl','bkn','bos','cha','chi','cle','dal','den','det','gsw','hou','ind','lac','lal','mem','mia','mil','min','nop','nyk','okc','orl','phi','phx','por','sac','sas','tor','uta','was']))
SPECIAL = {'A': ('austin','Moody Center, Austin'), 'B': ('mexico-city','Arena CDMX, Mexico City'),
           'D': ('paris','Accor Arena, Paris'), 'E': ('manchester','Co-op Live, Manchester')}
ROW = re.compile(r'^(\d+)\s+\w+\.\s+(\d+/\d+/\d+)\s+(.+?)\s+(at|vs)\s+(.+?)\s+(\d+:\d+ [AP]M|TBD)\s+(\d+:\d+ [AP]M|TBD)(.*)$')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source-dir', type=Path, required=True)
    parser.add_argument('--check', action='store_true', help='Verify deterministic re-import without modifying shipped files')
    args = parser.parse_args()
    paths = [args.source_dir / n for n in ['nba-schedule.pdf','team-schedule.pdf','2026-27-NBA-Regular-Season-Schedule-Team-Calendar.pdf']]
    readers = [PdfReader(p) for p in paths]
    main_pages = [p.extract_text() for p in readers[0].pages]
    catalog = json.loads((ROOT/'app/src/main/assets/venues/catalog.json').read_text(encoding='utf-8'))
    arenas = {a['homeTeam']['id']:a for a in catalog['arenas']}
    assert set(NAMES.values()) == {t['teamId'] for t in catalog['themes']}
    games = []
    for page, text in enumerate(main_pages, 1):
        for line in text.splitlines():
            if not re.match(r'^\d+\s+\w+\.\s+\d',line): continue
            match = ROW.fullmatch(line.strip())
            assert match, ('Unparsed schedule row', page, line)
            number,date,away,separator,home,local,et,notes = match.groups()
            away,home = NAMES[away],NAMES[home]
            date_et = dt.datetime.strptime(date,'%m/%d/%y').date()
            utc = None if et == 'TBD' else dt.datetime.strptime(date+' '+et,'%m/%d/%y %I:%M %p').replace(tzinfo=ZoneInfo('America/New_York')).astimezone(dt.timezone.utc)
            markers = notes.split(); special = next((SPECIAL[c] for c in markers if c in SPECIAL),None)
            arena = arenas[home]
            games.append({'id':f'nba-2026-27-{int(number):04d}','sourceGameNumber':int(number),
                'awayTeamId':away,'homeTeamId':home,'arenaId':f'special-{special[0]}' if special else arena['id'],
                'venue':special[1] if special else arena['venueName'],'seatMapAvailable':not bool(special),
                'dateET':date_et.isoformat(),'timeET':et,'startsAtUtc':utc.isoformat().replace('+00:00','Z') if utc else None,
                'dayVN':utc.astimezone(ZoneInfo('Asia/Ho_Chi_Minh')).date().isoformat() if utc else None,
                'cupGroup': 'C' in markers,'sourcePage':page,'sourceRow':line.strip()})
    assert len(games)==1200 and len({g['id'] for g in games})==1200
    assert len({(g['dateET'],g['awayTeamId'],g['homeTeamId']) for g in games})==1200
    # The second PDF explicitly marks away games with "at", including neutral-site games.
    lookup={(g['dateET'],g['awayTeamId'],g['homeTeamId']):g for g in games}
    crosschecks={}; slots=[]
    teamrow=re.compile(r'(\d+)\s+\w{3}\s+(\d+/\d+/\d+)\s+(at\s+)?(.+?)\s+(\d+:\d+ [AP]M|TBD)\s+(\d+:\d+ [AP]M|TBD)(?=\s|$)')
    for page in readers[1].pages:
        text=page.extract_text(); team=text.splitlines()[0].strip().lower(); assert team in NAMES.values(),team
        count=0
        for row in teamrow.finditer(text):
            ordinal,date,isaway,opponent,local,et=row.groups(); opponent=NAMES[opponent]
            date=dt.datetime.strptime(date,'%m/%d/%y').date().isoformat()
            away,home=(team,opponent) if isaway else (opponent,team)
            assert lookup[(date,away,home)]['timeET']==et,(team,date,away,home,et)
            count+=1
        assert count==80,(team,count)
        crosschecks[team]=count
        # 82 team slots minus the 80 explicitly scheduled games; no invented opponent/date/time.
        slots.append({'teamId':team,'count':2,'opponent':None,'startsAtUtc':None,'status':'NBA_CUP_PENDING'})
    assert len(crosschecks)==30
    result={'schemaVersion':1,'season':'2026-27','publishedOn':'2026-08-13','importedAt':dt.datetime.now(dt.timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ'),
        'notice':'Lịch NBA · Vé mô phỏng','sourceZone':'America/New_York','displayZone':'Asia/Ho_Chi_Minh',
        'sources':[{'file':p.name,'sha256':hashlib.sha256(p.read_bytes()).hexdigest(),'role':role,'pages':len(r.pages)} for p,r,role in zip(paths,readers,['primary','team-crosscheck','calendar-design-reference'])],
        'teamMapping':NAMES,'crosscheck':crosschecks,'pendingTeamSlots':slots,
        'pendingNotice':'NBA Cup: Dec 4, 5, 8, 9, 11 ET knockout rounds; Dec 6, 7, 10 ET regular-season assignments pending. Opponents and times not yet published in this snapshot.',
        'games':sorted(games,key=lambda g:(g['startsAtUtc'] or g['dateET'],g['id']))}
    out=ROOT/'app/src/main/assets/schedules/nba-2026-27.json';out.parent.mkdir(exist_ok=True)
    if args.check:
        existing=json.loads(out.read_text(encoding='utf-8'));result['importedAt']=existing['importedAt']
        assert result==existing,'Re-import differs from the shipped snapshot'
        print('PASS: deterministic PDF re-import, all 1200 IDs and full snapshot unchanged.');return
    out.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(f'Imported {len(games)} unique games; 30 teams x 80 rows crosschecked (ATL/BOS/LAL included); {sum(not g["seatMapAvailable"] for g in games)} special-site games; 60 unscheduled team slots.')


if __name__=='__main__': main()
