"""Authored, unverified mock bowls. Dimensions/counts here are NOT official seat-map data.

Identity/home mapping: NBA arena directory; naming exceptions documented in SOURCES.
Each row explicitly sets aspect/rounding, tier depths, section count, rows/seats and aisles.
"""
NBA_DIRECTORY='https://www.nba.com/news/all-30-nba-arenas-by-team'
# arenaId, teamId, name, reference, sx, sy, exponent, lower/club/upper depths,
# lower/upper section counts, lower/upper rows, seats/row, aisle width, angular skew
EXTRA_ARENAS=[
 ('state_farm','atl','State Farm Arena',NBA_DIRECTORY,1.28,.88,4.2,275,75,250,14,18,19,18,30,1.05,.12),
 ('td_garden','bos','TD Garden','https://www.tdgarden.com/venue-info/seating',1.24,.91,4.8,250,90,265,16,18,18,20,29,1.1,.09),
 ('barclays','bkn','Barclays Center',NBA_DIRECTORY,1.19,.95,3.0,290,65,245,14,16,22,17,28,.95,.14),
 ('spectrum','cha','Spectrum Center',NBA_DIRECTORY,1.22,.93,3.8,265,80,285,16,20,20,22,27,1.15,.10),
 ('united','chi','United Center',NBA_DIRECTORY,1.32,.87,4.6,285,95,270,18,20,22,21,31,1.05,.08),
 ('rocket','cle','Rocket Arena',NBA_DIRECTORY,1.25,.90,3.4,260,110,260,14,18,20,21,30,1.2,.15),
 ('american_airlines','dal','American Airlines Center',NBA_DIRECTORY,1.29,.89,4.0,280,85,255,16,18,23,20,29,1.0,.13),
 ('ball','den','Ball Arena',NBA_DIRECTORY,1.27,.92,3.6,255,90,280,16,20,19,22,28,1.1,.11),
 ('little_caesars','det','Little Caesars Arena',NBA_DIRECTORY,1.30,.88,4.9,245,105,270,18,20,18,22,27,1.25,.10),
 ('toyota','hou','Toyota Center',NBA_DIRECTORY,1.26,.94,3.2,275,70,255,14,18,21,19,32,.9,.13),
 ('gainbridge','ind','Gainbridge Fieldhouse',NBA_DIRECTORY,1.23,.90,5.4,270,100,250,16,18,21,20,28,1.2,.16),
 ('intuit','lac','Intuit Dome','https://intuitdome.com/events/seating-charts',1.22,.97,3.5,295,60,245,16,20,23,18,28,1.1,.18),
 ('fedex','mem','FedExForum',NBA_DIRECTORY,1.31,.86,4.1,250,80,260,14,18,19,21,29,1.0,.12),
 ('kaseya','mia','Kaseya Center',NBA_DIRECTORY,1.24,.96,2.8,285,90,250,16,20,22,20,28,1.15,.14),
 ('fiserv','mil','Fiserv Forum',NBA_DIRECTORY,1.20,.94,3.7,260,75,290,14,18,21,23,27,1.1,.17),
 ('target','min','Target Center',NBA_DIRECTORY,1.28,.90,4.4,240,90,280,16,20,18,22,28,1.3,.11),
 ('smoothie_king','nop','Smoothie King Center',NBA_DIRECTORY,1.21,.92,3.3,265,65,250,14,16,20,19,30,1.0,.19),
 ('paycom','okc','Paycom Center',NBA_DIRECTORY,1.26,.91,4.3,255,95,255,16,18,19,20,30,1.05,.14),
 ('kia','orl','Kia Center',NBA_DIRECTORY,1.29,.94,3.9,280,110,260,16,20,22,21,29,1.15,.08),
 ('xfinity','phi','Xfinity Mobile Arena','https://www.xfinitymobilearena.com/seating',1.33,.88,4.7,265,105,250,18,22,20,19,28,1.1,.12),
 ('mortgage_matchup','phx','Mortgage Matchup Center',NBA_DIRECTORY,1.25,.93,3.1,270,80,240,14,18,21,18,31,.95,.16),
 ('moda','por','Moda Center',NBA_DIRECTORY,1.28,.95,3.8,250,90,285,16,20,19,23,28,1.2,.15),
 ('golden1','sac','Golden 1 Center',NBA_DIRECTORY,1.24,.98,2.9,290,60,260,14,18,23,20,28,1.05,.17),
 ('frost_bank','sas','Frost Bank Center',NBA_DIRECTORY,1.34,.86,4.5,250,100,260,16,20,19,21,29,1.1,.14),
 ('scotiabank','tor','Scotiabank Arena',NBA_DIRECTORY,1.27,.90,4.2,280,90,265,18,20,22,21,28,1.25,.13),
 ('delta','uta','Delta Center',NBA_DIRECTORY,1.22,.95,5.0,295,55,265,16,18,24,22,29,.9,.09),
 ('capital_one','was','Capital One Arena',NBA_DIRECTORY,1.30,.91,3.6,260,100,250,16,20,20,19,30,1.15,.18),
]


def venue_config(row):
    import math
    arena,team,name,ref,sx,sy,n,lower,club,upper,lc,uc,lr,ur,seats,gap,skew=row
    inner=590
    # Fit the entire colored apron inside the simulated front-row boundary.
    norm=((51/94/sx)**n+(29/94/sy)**n)**(1/n)
    length=round(inner/norm*.94,3)
    radii=[(inner,inner+60),(inner+74,inner+74+lower)]
    club_inner=radii[-1][1]+18
    club_outer=club_inner+club
    upper_inner=club_outer+20
    outer=upper_inner+upper
    layouts=[('C','Courtside',*radii[0],8,3,22,0,gap+.2),
             ('L','Lower bowl',*radii[1],lc,lr,seats,0,gap),
             ('P','Club band',club_inner,club_outer,12,max(4,club//14),22,0,gap+.15),
             ('U','Upper bowl',upper_inner,outer,uc,ur,seats-3,0,gap+.2)]
    # Short, end-only upper terrace inspired by the existence of an end stand,
    # not a digitized Intuit Wall or a claim about its official row/seat count.
    if arena=='intuit':
        layouts[-1]=('U','Upper bowl',upper_inner,outer-45,uc,ur,seats-3,0,gap+.2)
        layouts.append(('W','End terrace',outer-30,outer+35,5,7,24,0,.8))
        outer+=35
    view=(round(2*(outer+30)*sx+80),round(2*(outer+30)*sy+80),sx,sy,n,length,0)
    return arena,team,name,ref,view,layouts,skew


def cuts(count,skew):
    import math
    weights=[1+skew*math.cos(4*(i+.5)*2*math.pi/count)+skew*.4*math.sin((i+.5)*2*math.pi/count)
             for i in range(count)]
    result=[0]
    for value in weights:result.append(result[-1]+value*360/sum(weights))
    result[-1]=360
    return result
