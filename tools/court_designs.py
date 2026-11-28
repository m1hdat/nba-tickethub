"""Original vector concepts, not reproductions of official courts or the Behance artwork.

Court units are 94x50. Two independently authored structural features per team:
wood joinery and a large decorative composition. No external images or logos.
"""
import math

# teamId, display name, main/accent mock swatches, wood family/variant, graphic concept
TEAMS = [
    ('atl', 'Atlanta Hawks', '#9B2437', '#E6B73A', 'herringbone', 0, 'Feather wings'),
    ('bos', 'Boston Celtics', '#176442', '#C7AD76', 'parquet', 0, 'Four-leaf corner medallions'),
    ('bkn', 'Brooklyn Nets', '#263443', '#8D9EAA', 'diagonal', 0, 'Suspension cable grid'),
    ('cha', 'Charlotte Hornets', '#246C77', '#644B86', 'tiles', 0, 'Honeycomb side fields'),
    ('chi', 'Chicago Bulls', '#9D233B', '#252A34', 'stripes', 0, 'Paired horn wedges'),
    ('cle', 'Cleveland Cavaliers', '#72283E', '#C6A861', 'chevron', 0, 'Crossing sabre ribbons'),
    ('dal', 'Dallas Mavericks', '#225A8D', '#94A4B1', 'frames', 0, 'Offset angular stars'),
    ('den', 'Denver Nuggets', '#173A5D', '#D3AC48', 'stepped', 0, 'Twin mountain horizons'),
    ('det', 'Detroit Pistons', '#274D91', '#B72F42', 'radial', 0, 'Twin piston assemblies'),
    ('gsw', 'Golden State Warriors', '#234A88', '#E2BB48', 'fan', 0, 'Bridge towers and cables'),
    ('hou', 'Houston Rockets', '#A72D40', '#3D4859', 'stripes', 1, 'Orbit and launch rails'),
    ('ind', 'Indiana Pacers', '#234365', '#DBB94B', 'diagonal', 1, 'Opposed speed lanes'),
    ('lac', 'LA Clippers', '#254C7A', '#B64246', 'tiles', 1, 'Four-blade compass'),
    ('lal', 'Los Angeles Lakers', '#552583', '#D9AF40', 'fan', 1, 'Showtime sweeping ribbons'),
    ('mem', 'Memphis Grizzlies', '#284B74', '#96AED0', 'herringbone', 1, 'Three upright claw rails'),
    ('mia', 'Miami Heat', '#842B3D', '#D48442', 'diagonal', 2, 'Flame taper panels'),
    ('mil', 'Milwaukee Bucks', '#1F5949', '#B6AA80', 'chevron', 1, 'Branching antler framework'),
    ('min', 'Minnesota Timberwolves', '#243C58', '#699584', 'stepped', 1, 'Two pine-tree horizons'),
    ('nop', 'New Orleans Pelicans', '#263D5A', '#BAA06B', 'frames', 1, 'Plume fan baseline fields'),
    ('nyk', 'New York Knicks', '#1656A5', '#CB763B', 'stripes', 2, 'Stepped city skyline'),
    ('okc', 'Oklahoma City Thunder', '#236196', '#CD6C42', 'chevron', 2, 'Two angular lightning paths'),
    ('orl', 'Orlando Magic', '#225B91', '#8EABBF', 'radial', 1, 'Comet trails and stars'),
    ('phi', 'Philadelphia 76ers', '#245695', '#B94351', 'parquet', 1, 'Thirteen-dot corner arcs'),
    ('phx', 'Phoenix Suns', '#573478', '#CA793E', 'radial', 2, 'Full-floor sun-ray composition'),
    ('por', 'Portland Trail Blazers', '#A5333B', '#343D46', 'herringbone', 2, 'Five opposed diagonal bars'),
    ('sac', 'Sacramento Kings', '#59447D', '#8D9CA7', 'tiles', 2, 'Two serrated crown bands'),
    ('sas', 'San Antonio Spurs', '#34414E', '#91A0AA', 'parquet', 2, 'Eight-spoke half-court wheels'),
    ('tor', 'Toronto Raptors', '#A12F42', '#353E47', 'frames', 2, 'Three full-floor claw cuts'),
    ('uta', 'Utah Jazz', '#343A69', '#A78155', 'stepped', 2, 'Stacked canyon terraces'),
    ('was', 'Washington Wizards', '#2B426A', '#B5424B', 'fan', 2, 'Monument and three-star bands'),
]


def blend(first, second, amount):
    rgb = lambda value: [int(value[i:i+2], 16) for i in (1, 3, 5)]
    return '#' + ''.join(f'{round(a*(1-amount)+b*amount):02X}' for a, b in zip(rgb(first), rgb(second)))


def polygon_clip(points):
    points = list(zip(points[::2], points[1::2]))
    for axis, boundary, sign in [(0, 0, 1), (0, 94, -1), (1, 0, 1), (1, 50, -1)]:
        result = []
        for i, b in enumerate(points):
            a = points[i - 1]
            inside_a = sign * (a[axis] - boundary) >= 0
            inside_b = sign * (b[axis] - boundary) >= 0
            if inside_a != inside_b:
                fraction = (boundary-a[axis])/(b[axis]-a[axis])
                result.append((a[0]+fraction*(b[0]-a[0]), a[1]+fraction*(b[1]-a[1])))
            if inside_b:
                result.append(b)
        points = result
        if not points:
            break
    return [round(v, 3) for point in points for v in point]


def make_art(team, family, variant, wood_alt, main, accent, wood):
    shapes = []

    def poly(part, color, points, stroke=0):
        points = polygon_clip(points) if part != 'border' and not stroke else points
        if len(points) >= 6:
            shapes.append(dict(part=part, type='polygon', color=color, strokeWidth=stroke, points=points))

    def rect(part, color, x, y, w, h):
        poly(part, color, [x, y, x+w, y, x+w, y+h, x, y+h])

    def line(part, color, points, width=1):
        shapes.append(dict(part=part, type='polyline', color=color, strokeWidth=width, points=points))

    def ellipse(part, color, x, y, rx, ry, stroke=0):
        shapes.append(dict(part=part, type='ellipse', color=color, strokeWidth=stroke,
                           points=[x-rx, y-ry, x+rx, y+ry]))

    def star(part, color, x, y, radius, inner, count=5, rotation=-90):
        pts = []
        for i in range(count*2):
            angle = math.radians(rotation+i*180/count)
            r = radius if i % 2 == 0 else inner
            pts.extend([x+r*math.cos(angle), y+r*math.sin(angle)])
        poly(part, color, pts)

    if family == 'parquet':
        size = [8, 11, 6][variant]
        for row, y in enumerate(range(0, 50, size)):
            for col, x in enumerate(range(0, 94, size)):
                if (row+col) % 2 == 0:
                    rect('wood', wood_alt, x, y, size, size)
                    for seam in [1, 2]:
                        sx = min(94, x+size*seam/3)
                        sy = min(50, y+size*seam/3)
                        line('wood', blend(wood, main, .10), [x, sy, min(x+size, 94), sy] if variant != 2
                             else [sx, y, sx, min(y+size, 50)], .10)
    elif family == 'stripes':
        if variant == 0:
            for x in range(0, 94, 14): rect('wood', wood_alt, x, 0, 7, 50)
        elif variant == 1:
            for y in range(0, 50, 8): rect('wood', wood_alt, 0, y, 94, 4)
        else:
            for x, width in [(0, 8), (12, 4), (20, 12), (36, 6), (47, 6), (58, 12), (74, 4), (82, 12)]:
                rect('wood', wood_alt, x, 0, width, 25 if x < 47 else 50)
                if x < 47: rect('wood', wood_alt, 94-x-width, 25, width, 25)
    elif family == 'diagonal':
        slope = [1, -1, .5][variant]
        pitch = [14, 19, 11][variant]
        for x in range(-60, 150, pitch):
            poly('wood', wood_alt, [x, 0, x+pitch/2, 0, x+pitch/2+50*slope, 50, x+50*slope, 50])
    elif family == 'herringbone':
        pitch = [14, 20, 10][variant]
        for x in range(-30, 120, pitch):
            poly('wood', wood_alt, [x, 0, x+pitch/2, 0, x+22, 25, x+pitch/2, 50, x, 50, x+22-pitch/2, 25])
    elif family == 'chevron':
        for y in range(-30, 80, [10, 14, 18][variant]):
            poly('wood', wood_alt, [0, y, 47, y+18+variant*4, 94, y, 94, y+5,
                                   47, y+23+variant*4, 0, y+5])
    elif family == 'frames':
        # Nested inlaid borders with offset joins and a distinct central field.
        for inset in range(2+variant, 24, 5+variant):
            rect('wood', wood_alt, inset, inset, 94-2*inset, 1.6+variant*.4)
            rect('wood', wood_alt, inset, 50-inset-2, 94-2*inset, 1.6+variant*.4)
            rect('wood', wood_alt, inset, inset, 1.6, 50-2*inset)
            rect('wood', wood_alt, 92-inset, inset, 1.6, 50-2*inset)
    elif family == 'stepped':
        for row in range(6):
            y = row*9
            for col in range(5):
                x = col*23 - (row % 2)*(6+variant*4)
                if (row+col+variant) % 2 == 0:
                    rect('wood', wood_alt, x, y, 19-variant*3, 7-variant)
    elif family == 'radial':
        center = [(47, 25), (28, 25), (47, 8)][variant]
        for i in range(0, 16+variant*4, 2):
            a, b = i*2*math.pi/(16+variant*4), (i+1)*2*math.pi/(16+variant*4)
            poly('wood', wood_alt, [*center, center[0]+140*math.cos(a), center[1]+140*math.sin(a),
                                   center[0]+140*math.cos(b), center[1]+140*math.sin(b)])
    elif family == 'tiles':
        size = [6, 9, 12][variant]
        for row, y in enumerate(range(0, 56, size)):
            for x in range(-size, 100, size*2):
                if variant == 0:
                    star('wood', wood_alt, x+(row%2)*size, y, size*.75, size*.75, 3, 0)
                elif variant == 1:
                    poly('wood', wood_alt, [x, y, x+size, y-size/2, x+size*2, y, x+size, y+size/2])
                else:
                    rect('wood', wood_alt, x+(row%2)*size, y, size*1.4, size*.65)
    else:  # fan: large fan-shaped veneer pieces with explicitly different origins
        for side in [0, 1]:
            cx, cy = [(0, 25), (47, 0), (20, 50)][variant]
            if side: cx, cy = 94-cx, 50-cy
            for i in range(0, 10, 2):
                a = i*math.pi/10 + side*math.pi
                b = (i+1)*math.pi/10 + side*math.pi
                poly('wood', wood_alt, [cx, cy, cx+110*math.cos(a), cy+110*math.sin(a),
                                       cx+110*math.cos(b), cy+110*math.sin(b)])

    tint = blend(wood, main, .30)
    detail = blend(wood, main, .49)
    if team == 'atl':
        for side in [0, 1]:
            for i in range(5):
                x = 17+i*6
                pts=[x, 6, x+22, 14+i*.7, x+4, 11]
                poly('decor', tint if i%2 else detail, pts if not side else [94-v if j%2==0 else 50-v for j,v in enumerate(pts)])
    elif team == 'bos':
        for x, y in [(25, 12), (69, 38)]:
            for dx, dy in [(-3, 0), (3, 0), (0, -3), (0, 3)]: ellipse('decor', tint, x+dx, y+dy, 4, 4)
            line('decor', detail, [x, y, x+4, y+8], 1.4)
    elif team == 'bkn':
        line('decor', detail, [24, 5, 24, 43, 70, 43, 70, 5], 1.8)
        for x in range(27, 70, 6): line('decor', tint, [24, 7, x, 40, x, 12, 70, 7], .8)
    elif team == 'cha':
        for x in [24, 35, 59, 70]:
            for y in [9, 25, 41]: star('decor', detail, x, y, 5, 5, 3, 30)
    elif team == 'chi':
        poly('decor', detail, [18, 8, 34, 16, 45, 9, 38, 23, 25, 20])
        poly('decor', detail, [76, 42, 60, 34, 49, 41, 56, 27, 69, 30])
    elif team == 'cle':
        poly('decor', tint, [18, 6, 24, 5, 76, 43, 73, 45])
        poly('decor', detail, [72, 5, 76, 7, 23, 45, 18, 44])
        for x,y in [(24,12),(70,38)]: line('decor', detail, [x-5,y+5,x+5,y-5],1.5)
    elif team == 'dal':
        star('decor', tint, 28, 13, 10, 4, 5, -12)
        star('decor', detail, 66, 37, 8, 3.5, 5, 168)
    elif team == 'den':
        for y, shift in [(6,0),(38,4)]:
            poly('decor', tint, [18,y+8,30,y,41,y+7,51,y-2,65,y+8,76,y+2,79,y+12,18,y+12])
            line('decor', detail, [22,y+8,30,y+3,34,y+6,41,y+7,51,y+2,57,y+6,65,y+8],.7)
    elif team == 'det':
        for x in [23, 65]:
            rect('decor', tint, x, 10, 7, 30)
            for y in [10, 18, 28, 36]: rect('decor', detail, x-3, y, 13, 3)
    elif team == 'gsw':
        for x in [28, 66]: rect('decor', detail, x-1, 8, 2, 34)
        for y in [13, 36]:
            line('decor', detail, [18,y,76,y],1.4)
            for x in range(20, 76, 5): line('decor', tint, [x,y,47,25],.6)
    elif team == 'hou':
        ellipse('decor', detail, 47, 25, 28, 13, 1.5)
        ellipse('decor', tint, 47, 25, 33, 8, 1)
        for x in [29, 62]: poly('decor', detail, [x,42,x+1,11,x+4,6,x+6,11,x+5,42])
    elif team == 'ind':
        for i in range(5):
            rect('decor', detail if i%2 else tint, 18+i*3, 5+i*4, 26-i*3, 2)
            rect('decor', detail if i%2 else tint, 50, 43-i*4, 26-i*3, 2)
    elif team == 'lac':
        for angle in [0,90,180,270]:
            pts=[]
            for x,y in [(0,-3),(25,-11),(18,0),(4,6)]:
                a=math.radians(angle);pts.extend([47+x*math.cos(a)-y*math.sin(a),25+x*math.sin(a)+y*math.cos(a)])
            poly('decor', tint, pts)
    elif team == 'lal':
        for y in [8, 35]:
            poly('decor', tint, [17,y,27,y-3,72,y+5,78,y+10,65,y+8,26,y+3])
            line('decor', detail, [18,y+1,29,y-1,70,y+6,77,y+9],1.1)
    elif team == 'mem':
        for x in [25, 31, 37, 57, 63, 69]: poly('decor', detail, [x,8,x+2,6,x+1,44,x-2,39])
    elif team == 'mia':
        for x,y in [(23,6),(57,15),(39,8)]:
            poly('decor', tint, [x,42,x-4,30,x+3,21,x+1,y,x+11,22,x+8,29,x+12,35,x+7,44])
    elif team == 'mil':
        for side in [0,1]:
            def branch(pts):
                line('decor', detail, [94-v if side and i%2==0 else v for i,v in enumerate(pts)],1.6)
            branch([26,40,29,27,35,15,34,6])
            branch([29,27,22,21,20,12]);branch([32,21,41,15,44,7]);branch([27,34,19,29,17,21])
    elif team == 'min':
        for x in range(20, 77, 8):
            poly('decor', tint, [x-5,13,x,4+(x%3),x+5,13])
            poly('decor', detail, [x-4,44,x,34-(x%3),x+4,44])
    elif team == 'nop':
        for side in [0,1]:
            for i in range(6):
                pts=[12,25,23+i*4,5+i*3,27+i*4,8+i*3]
                poly('decor', tint if i%2 else detail, pts if not side else [94-v if j%2==0 else 50-v for j,v in enumerate(pts)])
    elif team == 'nyk':
        for i,(w,h) in enumerate([(5,7),(4,13),(7,10),(3,16),(6,8),(4,12),(7,5),(5,14)]):
            x=21+i*6
            rect('decor', tint, x, 2, w, h);rect('decor', detail, 94-x-w, 48-h, w, h)
    elif team == 'okc':
        poly('decor', detail, [17,8,43,14,34,20,55,24,25,38,34,25,20,21,28,17])
        poly('decor', tint, [77,42,51,36,60,30,39,26,69,12,60,25,74,29,66,33])
    elif team == 'orl':
        for offset in [0,3,6]: line('decor', tint, [18,9+offset,31,13+offset,57,29+offset,75,36+offset],1.5)
        for x,y,r in [(24,35,6),(68,14,7),(42,9,3)]: star('decor',detail,x,y,r,r*.4,4)
    elif team == 'phi':
        for i in range(13):
            a=math.radians(20+i*23)
            ellipse('decor',detail,27+9*math.cos(a),15+8*math.sin(a),.9,.9)
            ellipse('decor',tint,67+9*math.cos(a),35+8*math.sin(a),.9,.9)
        rect('decor',tint,44,4,6,9);rect('decor',detail,44,37,6,9)
    elif team == 'phx':
        for i in range(12):
            a=math.radians(i*30)
            b=math.radians(i*30+9)
            poly('decor',tint,[47+8*math.cos(a),25+8*math.sin(a),47+44*math.cos(a),25+44*math.sin(a),47+40*math.cos(b),25+40*math.sin(b)])
        ellipse('decor',detail,47,25,10,10,1.3)
    elif team == 'por':
        for i in range(5):
            poly('decor', detail, [18+i*4,8,21+i*4,8,41+i*4,42,38+i*4,42])
    elif team == 'sac':
        for y in [5,36]:
            poly('decor', tint, [20,y+9,20,y,29,y+5,34,y-1,41,y+5,47,y-2,54,y+5,61,y-1,67,y+5,75,y,75,y+9])
    elif team == 'sas':
        for x in [28,66]:
            ellipse('decor',tint,x,25,9,9,1.5)
            for i in range(8):
                a=math.radians(i*45)
                line('decor',detail,[x+3*math.cos(a),25+3*math.sin(a),x+12*math.cos(a),25+12*math.sin(a)],1)
    elif team == 'tor':
        for i in range(3): poly('decor',detail,[17+i*14,5,22+i*14,5,78-i*3,45,74-i*5,44])
    elif team == 'uta':
        for y,width in [(7,50),(13,40),(19,30),(31,30),(37,40),(43,50)]:
            x=(94-width)/2
            poly('decor',tint if y%3 else detail,[x,y,x+8,y-3,x+width-8,y-3,x+width,y,x+width,y+2,x,y+2])
    elif team == 'was':
        for y in [7,39]:
            for x in [30,47,64]: star('decor',detail,x,y,3.1,1.3)
        poly('decor',tint,[42,34,45,13,47,8,49,13,52,34])
        rect('decor',detail,30,35,34,1.7)

    # Each key has an authored edge treatment, separate from the competition lines.
    inset = 1 + variant*.5
    for x in [0,75]:
        rect('key', accent, x+inset, 18, .7+variant*.2, 14)
    # Non-lettering outer trim, inside the apron. No sponsor marks copied.
    for y in [-3,52.5]:
        line('border', accent, [6+variant*3,y,36,y,39,y+(.6 if y<0 else -.6),58,y,88-variant*3,y],.45+variant*.15)
    return shapes


def make_court_themes():
    result=[]
    for index,(team,name,main,accent,family,variant,motif) in enumerate(TEAMS):
        wood=['#E3BE86','#E9C99A','#D8B47B'][variant]
        alt=blend(wood,'#FFF5DC',.32)
        artwork=make_art(team,family,variant,alt,main,accent,wood)
        result.append(dict(id=team+'-demo',teamId=team,name=name,origin='MOCK',
            primaryColor=main,secondaryColor=accent,seatThemeNotice='DESIGNED TEAM SEAT COLORS: primary/secondary team theme with tier tints, not verified physical seat colors.',
            notice='SIMULATION: original project court concept; not an official court edition. '
                   'Exact colors, wood joinery and decorative geometry are authored. Center mark uses team code; no official logo asset.',
            court=dict(wood=wood,woodAlternate=alt,lines='#FFFFFF',apron=main,paint=main,
                       lettering='#FFFFFF',center='#182C42',baselineText=name.upper(),centerText=team.upper(),
                       design=dict(woodFeature=f'{family} veneer / layout {variant+1}',graphicFeature=motif,
                                   primitives=artwork,
                                   logo=dict(asset=None,source=None,license=None,fallback=team.upper(),
                                             width=[16,20,24,18,22][index%5],height=[16,18,20][index%3])))))
    return result
