"""Generate our own simulated layouts, never official seat maps. Python stdlib only.

Run from repository root. Identity provenance is in venues/catalog.json.
"""
import json
from court_designs import make_court_themes, TEAMS
from arena_layouts import EXTRA_ARENAS, venue_config, cuts as authored_cuts, NBA_DIRECTORY
from pathlib import Path

BASE = Path(__file__).resolve().parents[1] / 'app/src/main/assets'
NOTICE = ('SIMULATION: sections, rows, seats, capacity, geometry, orientation, colors, '
          'prices and availability are invented for this assignment; not an official seating chart.')

# id, venue, team id/name/short, venue Q, team Q, official reference, display, levels
VENUES = [
    ('msg', 'Madison Square Garden', 'nyk', 'New York Knicks', 'NYK', 'Q186125', 'Q131364',
     'https://www.msg.com/madison-square-garden/seating/msg-knicks',
     (3400, 2350, 1.25, .83, 4.6, 1130, 0),
     [('C', 'Courtside', 540, 595, 8, 3, 20, 0, 1.4),
      ('L', 'Lower Bowl', 607, 890, 16, 18, 30, 0, 1.1),
      ('U', 'Upper Bowl', 915, 1180, 16, 18, 26, 0, 1.2),
      ('G', 'Gallery', 1200, 1250, 2, 3, 50, 0, 1)]),
    ('chase', 'Chase Center', 'gsw', 'Golden State Warriors', 'GSW', 'Q15262098', 'Q157376',
     'https://www.chasecenter.com/plan-your-visit/transportation/venue-maps/',
     (3200, 2450, 1.18, .94, 2.5, 1050, 0),
     [('C', 'Courtside', 570, 635, 8, 4, 24, 0, 1.4),
      ('L', 'Lower Bowl', 650, 945, 12, 22, 34, 0, 1.0),
      ('U', 'Upper Bowl', 970, 1220, 14, 20, 28, 0, 1.2)]),
    ('crypto', 'Crypto.com Arena', 'lal', 'Los Angeles Lakers', 'LAL', 'Q186080', 'Q121783',
     'https://www.cryptoarena.com/premiumhospitality/3d-digital-venue-map/',
     (3500, 2350, 1.34, .82, 3.6, 1160, 0),
     [('C', 'Courtside', 565, 620, 8, 3, 22, 0, 1.4),
      ('L', 'Lower Bowl', 632, 885, 14, 20, 36, 0, 1.0),
      ('P', 'Premier-inspired', 905, 1000, 12, 8, 24, 0, 1.0),
      ('U', 'Upper Bowl', 1020, 1235, 16, 16, 24, 0, 1.2)])
]


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + '\n', encoding='utf-8')


# New arena geometry is authored independently of team palettes.
SKews = {}
TEAM_NAMES = {row[0]: row[1] for row in TEAMS}
for row in EXTRA_ARENAS:
    arena_id, team_id, venue_name, reference, view, levels, skew = venue_config(row)
    SKews[arena_id] = skew
    VENUES.append((arena_id, venue_name, team_id, TEAM_NAMES[team_id], team_id.upper(),
                   None, None, reference, view, levels))

catalog = []
for arena_id, name, team_id, team, short, q, tq, reference, view, layouts in VENUES:
    width, height, sx, sy, exponent, length, angle = view
    catalog.append(dict(id=arena_id, venueName=name, identityLicense='CC0-1.0' if q else 'FACTUAL_METADATA',
                        identitySource=('https://www.wikidata.org/wiki/' + q if q else
                                        reference if arena_id == 'xfinity' else NBA_DIRECTORY),
                        homeTeam=dict(id=team_id, name=team, shortName=short,
                                      source='https://www.wikidata.org/wiki/' + tq if tq else 'https://www.nba.com/teams'),
                        referenceSource=reference, retrievedOn='2026-11-25',
                        dataAsset='mock/' + arena_id + '.json', geometryOrigin='MOCK',
                        geometryNotice=NOTICE,
                        defaultThemeId=team_id + '-demo',
                        previewGameThemeId=None,
                        geometry=dict(width=width, height=height, scaleX=sx, scaleY=sy,
                                      bowlExponent=exponent, courtLength=length,
                                      courtWidth=length * 50 / 94, courtAngle=angle)))
    levels, sections = [], []
    for order, (code, label, inner, outer, count, rows, seats, offset, gap) in enumerate(layouts):
        level_id = arena_id + ':' + code
        levels.append(dict(id=level_id, arenaId=arena_id, code='SIM-' + code,
                           name=label + ' (simulated)', order=order + 1,
                           innerRadius=inner, outerRadius=outer))
        for index in range(count):
            # Avoid wrap at 360: rotate all section slots within a full ring by narrowing gap.
            # Authored angular segmentation: longer sidelines, shorter end blocks;
            # these SIM cuts deliberately do not reproduce real section identifiers.
            cuts = {
                8: [0, 33, 90, 147, 180, 213, 270, 327, 360],
                12: [0, 24, 48, 90, 132, 156, 180, 204, 228, 270, 312, 336, 360],
                14: [0, 22, 44, 68, 112, 136, 158, 180, 202, 224, 248, 292, 316, 338, 360],
                16: [0, 18, 36, 58, 90, 122, 144, 162, 180, 198, 216, 238, 270, 302, 324, 342, 360],
            }
            if code == 'W':
                start, end = 145 + index * 14 + gap/2, 145 + (index+1) * 14 - gap/2
            elif code == 'G':
                start, end = [(62, 118), (242, 298)][index]
            else:
                angles = authored_cuts(count, SKews[arena_id]) if arena_id in SKews else cuts[count]
                # Keep aisle width comparable between tiers rather than widening
                # every upper-tier aisle in direct proportion to its radius.
                aisle = gap * 760 / ((inner + outer) / 2)
                start = angles[index] + aisle / 2
                end = angles[index + 1] - aisle / 2
            section_code = f'SIM-{code}{index + 1:02}'
            sections.append(dict(id=level_id + ':' + str(index + 1), levelId=level_id,
                                 code=section_code, name=section_code + ' (simulated)',
                                 category='VIP' if code in ('C', 'P') else 'STANDARD',
                                 startDegrees=start, endDegrees=end, rowCount=rows,
                                 seatsPerRow=seats, mockBasePriceMinor=25000 if code == 'C' else 7500,
                                 currencyCode='USD'))
    dataset = dict(schemaVersion=1, geometryVersion=arena_id + '-simulation-v3',
                   provenance=dict(originType='MOCK', version=arena_id + '-v3',
                                   simulationSeed=20261125, notice=NOTICE,
                                   sourceUrl=None, collectedAt=None),
                   arena=dict(id=arena_id, name=name + ' (simulated layout)',
                              worldBounds=[0, 0, 2800, 2800], courtBounds=[1200, 1300, 1600, 1500]),
                   teams=[dict(id=team_id, displayName=team, shortName=short),
                          dict(id='demo-opponent', displayName='Demo Opponent (simulated)', shortName='DEMO')],
                   games=[dict(id=arena_id + ':preview', homeTeamId=team_id,
                               awayTeamId='demo-opponent', arenaId=arena_id,
                               displayTime='Preview only; no real NBA game',
                               mockInventory=dict(priceFactorPercent=100, bookedPercent=18, lockedPercent=8))],
                   levels=levels, sections=sections)
    write(BASE / 'mock' / (arena_id + '.json'), dataset)
# Appearance is deliberately independent of the arena dimensions/seat generator above.
# All exact swatches, wood striping and tier/seat palettes are authored simulations.
STAND_PALETTES = {
    'msg': [('#E3EAF3','#9DAFC4','#1656A5'), ('#D3E3F4','#A9BDD3','#276FAE'),
            ('#F4E1CA','#C9B599','#B95B21'), ('#E0E5F0','#ABB5CA','#536B94'),
            ('#ECE6D9','#C5BAA4','#82704A')],
    'chase': [('#EEE3BE','#C5B786','#A1791C'), ('#D7E3F5','#AEC0D8','#1D428A'),
              ('#DFE9F1','#AEBFCD','#3C6C9C'), ('#F1E7CE','#CEBE98','#9A7935'),
              ('#DFE5EF','#ABB9CD','#43618E')],
    'crypto': [('#F0E2BB','#C9B587','#99701D'), ('#E6DDF1','#BBA9CD','#552583'),
               ('#EFE1C7','#CEB78E','#9D7529'), ('#DCDDEB','#AAAEC8','#655486'),
               ('#E7DDEE','#BFB1CD','#765393')]
}

for profile in catalog:
    tiers = STAND_PALETTES.get(profile['id'], STAND_PALETTES['chase'])
    profile['stands'] = dict(origin='MOCK', notice='SIMULATION: authored bowl geometry. Neutral surfaces and legacy reference swatches belong to arenaId; rendered section/seat colors come from the selected team theme and are not physical seat colors.',
                            background='#F5F7FA', concourse='#E6EBF0', labelBackground='#FFFFFF',
                            labelText='#24394B', rowLine='#C8D1DB', sectionBorder='#9AAABB',
                            tiers=[dict(section=section, seatBackground=seat, accent=accent)
                                   for section, seat, accent in tiers])
value = dict(schemaVersion=4, arenas=catalog, themes=make_court_themes(),
             homeArenas={p['homeTeam']['id']: p['id'] for p in catalog},
             seatStatusPalette=dict(available='#146BC2', booked='#A4AFBA', locked='#435366'))
# Compact but readable data keeps the bounded JSON parser's 1 MiB budget intact.
(BASE / 'venues/catalog.json').write_text(json.dumps(value, ensure_ascii=False, separators=(',', ':'))+'\n', encoding='utf-8')
