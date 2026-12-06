from PIL import Image, ImageDraw, ImageFont
import os

OUT = os.path.dirname(os.path.abspath(__file__))
W, H = 390, 844

FONT_REG = "/system/fonts/DroidSans.ttf"
FONT_BOLD = "/system/fonts/DroidSans-Bold.ttf"

def f(size, bold=False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, size)

# Palette
BG1 = (6, 19, 26)
BG2 = (11, 36, 48)
BG3 = (4, 16, 21)
TEAL = (127, 209, 208)
MUTED = (168, 181, 184)
WHITE = (255, 255, 255)
HINT = (113, 134, 140)
CARD = (17, 42, 51)
CARD2 = (22, 51, 60)
DARK = (20, 42, 50)
ORANGE = (255, 152, 0)
SALMON = (255, 138, 128)
GREEN = (67, 160, 71)
PURPLE = (142, 36, 170)
DIV = (34, 66, 76)

def gradient_bg(img):
    d = ImageDraw.Draw(img)
    for y in range(H):
        if y < H // 2:
            t = y / (H // 2)
            c = tuple(int(BG1[i] + (BG2[i] - BG1[i]) * t) for i in range(3))
        else:
            t = (y - H // 2) / (H // 2)
            c = tuple(int(BG2[i] + (BG3[i] - BG2[i]) * t) for i in range(3))
        d.line([(0, y), (W, y)], fill=c)

def rr(d, xy, r, fill, outline=None, width=1):
    d.rounded_rectangle(xy, radius=r, fill=fill, outline=outline, width=width)

def circ(d, cx, cy, rad, fill, outline=None, width=1):
    d.ellipse([cx-rad, cy-rad, cx+rad, cy+rad], fill=fill, outline=outline, width=width)

def txt(d, xy, s, size, fill=WHITE, bold=False, anchor=None):
    d.text(xy, s, font=f(size, bold), fill=fill, anchor=anchor)

def status(d):
    txt(d, (22, 10), "12:23", 12, (207, 224, 226))
    txt(d, (W - 22, 10), "●●●  ▮  ▰  ᯤ  50%", 11, (207, 224, 226), anchor="ra")

def cloud_logo(d, cx, cy, scale=1.0):
    # halo
    circ(d, cx, cy, int(66 * scale), (34, 51, 60), (46, 78, 88))
    # cloud shadow
    oy = int(6 * scale)
    for ex, ey, rx, ry in [(cx-28*scale, cy+6*scale+oy, 20*scale, 14*scale),
                            (cx, cy-4*scale+oy, 26*scale, 22*scale),
                            (cx+28*scale, cy+6*scale+oy, 19*scale, 14*scale)]:
        circ(d, int(ex), int(ey), int(rx), (30, 74, 85))
    rr(d, (cx-42*scale, cy+4*scale+oy, cx+42*scale, cy+22*scale+oy), int(10*scale), (30, 74, 85))
    # white cloud
    for ex, ey, rx, ry in [(cx-28*scale, cy+6*scale, 20*scale, 14*scale),
                            (cx, cy-4*scale, 26*scale, 22*scale),
                            (cx+28*scale, cy+6*scale, 19*scale, 14*scale)]:
        circ(d, int(ex), int(ey), int(rx), WHITE)
    rr(d, (cx-42*scale, cy+4*scale, cx+42*scale, cy+22*scale), int(10*scale), WHITE)
    # music note
    ncx, ncy = int(cx + 4*scale), int(cy + 6*scale)
    circ(d, ncx-10*scale if False else ncx, ncy, 1, (46,125,132))
    rr(d, (ncx-8*scale, ncy+10*scale, ncx+4*scale, ncy+18*scale), int(3*scale), (46,125,132))
    rr(d, (ncx+4*scale, ncy-10*scale, ncx+10*scale, ncy+14*scale), int(2*scale), (46,125,132))
    circ(d, int(ncx-9*scale), int(ncy+14*scale), int(5*scale), (46,125,132))
    circ(d, int(ncx+9*scale), int(ncy+12*scale), int(4*scale), (46,125,132))

def heart(d, cx, cy, r, color=WHITE):
    # simple heart via two circles + triangle
    circ(d, int(cx-r*0.5), int(cy-r*0.35), int(r*0.45), color)
    circ(d, int(cx+r*0.5), int(cy-r*0.35), int(r*0.45), color)
    d.polygon([(cx-r, cy), (cx+r, cy), (cx, cy+r)], fill=color)

def playtri(d, cx, cy, r, color=WHITE):
    d.polygon([(cx-r*0.7, cy-r), (cx-r*0.7, cy+r), (cx+r, cy)], fill=color)

def album_art(d, x, y, w, h, c1, c2, play=True):
    # gradient square
    for i in range(h):
        t = i / h
        col = tuple(int(c1[j] + (c2[j]-c1[j])*t) for j in range(3))
        d.line([(x, y+i), (x+w, y+i)], fill=col)
    rr(d, (x, y, x+w, y+h), 14, None, (40, 70, 80))
    if play:
        px, py = x + w - 24, y + h - 24
        circ(d, px, py, 16, (20, 36, 43), (50, 78, 88))
        playtri(d, px, py, 8)

def mini_player(d, y):
    rr(d, (16, y, W-16, y+64), 32, (16, 32, 40), (52, 69, 78))
    circ(d, 48, y+32, 23, (22, 51, 60))
    playtri(d, 48, y+32, 8, (127, 209, 208))
    txt(d, (82, y+12), "Chubina (Chill)", 15, WHITE, True)
    txt(d, (82, y+35), "East Duo", 12, MUTED)
    heart(d, W-92, y+32, 10, MUTED)
    playtri(d, W-40, y+32, 9, WHITE)

def pill_nav(d, active):
    y = H - 80
    rr(d, (W//2-140, y, W//2+140, y+64), 32, (16, 32, 40), (52, 69, 78))
    labels = ["home", "search", "compass", "library"]
    xs = [W//2-105, W//2-35, W//2+35, W//2+105]
    for i, (x, label) in enumerate(zip(xs, labels)):
        col = DARK if i == active else (16, 32, 40)
        circ(d, x, y+32, 25, col)
        c = ORANGE if i == active else WHITE
        if label == "home":
            d.polygon([(x-10, y+32), (x, y+22), (x+10, y+32), (x+6, y+36), (x+6, y+44), (x-6, y+44), (x-6, y+36)], fill=c)
        elif label == "search":
            circ(d, x-3, y+29, 8, None, c, 2)
            d.line([(x+4, y+36), (x+11, y+43)], fill=c, width=2)
        elif label == "compass":
            circ(d, x, y+32, 11, None, c, 2)
            d.polygon([(x+6, y+24), (x+3, y+33), (x-6, y+40), (x-3, y+31)], fill=c)
        else:
            rr(d, (x-9, y+23, x+1, y+43), 2, None, c, 2)
            d.line([(x+5, y+23), (x+5, y+43)], fill=c, width=2)

def new_screen(title):
    img = Image.new("RGB", (W, H), BG1)
    gradient_bg(img)
    d = ImageDraw.Draw(img)
    status(d)
    return img, d

def save(img, name):
    path = os.path.join(OUT, name)
    img.save(path)
    print("saved", name)

# 1. SPLASH
img, d = new_screen("splash")
cloud_logo(d, W//2, H//2 - 70, 1.25)
txt(d, (W//2, H//2 + 70), "CloudTune", 40, TEAL, True, anchor="mm")
txt(d, (W//2, H//2 + 108), "Music in the clouds", 15, MUTED, anchor="mm")
rr(d, (W//2-85, H-120, W//2+85, H-116), 2, (34, 66, 76))
rr(d, (W//2-85, H-120, W//2+40, H-116), 2, TEAL)
txt(d, (W//2, H-90), "Loading your music...", 12, HINT, anchor="mm")
save(img, "01_splash.png")

# 2. HOME
img, d = new_screen("home")
# top bar
circ(d, 48, 62, 28, PURPLE)
txt(d, (48, 62), "U", 20, WHITE, True, anchor="mm")
for x in [W-32, W-82, W-132]:
    circ(d, x, 62, 23, DARK, (46, 78, 88))
    circ(d, x, 56, 6, None, WHITE, 2)
# greeting
txt(d, (20, 112), "Hi, UNKNOWN", 28, WHITE, True)
circ(d, 218, 127, 7, TEAL)
# radio card
rr(d, (20, 160, W-20, 330), 24, (27, 74, 85))
txt(d, (40, 180), "▣  Infinite Radio", 15, TEAL, True)
txt(d, (40, 220), "Welcome back,", 23, WHITE, True)
txt(d, (40, 256), "Continuous radio tuned to your favorites", 13, WHITE)
circ(d, W-58, 268, 28, TEAL)
playtri(d, W-58, 268, 12, (4, 16, 21))
# chips
for i, s in enumerate(["History", "Stats", "Liked", "Downloaded"]):
    x = 20 + i*0
    w = 20 + len(s)*9
    if i: x = 20 + sum(20 + len(t)*9 + 8 for t in ["History","Stats","Liked"][:i])
    rr(d, (x, 350, x+w, 390), 20, CARD, (42, 74, 84))
    txt(d, (x+w//2, 370), s, 13, WHITE, True, anchor="mm")
# genre chips
for i, s in enumerate(["Pop", "Rock", "Hip-Hop", "Chill", "Electronic"]):
    w = 20 + len(s)*9
    x = 20 + (0 if i==0 else sum(20 + len(t)*9 + 8 for t in ["Pop","Rock","Hip-Hop","Chill"][:i]))
    rr(d, (x, 400, x+w, 440), 20, CARD, (42, 74, 84))
    txt(d, (x+w//2, 420), s, 13, WHITE, True, anchor="mm")
txt(d, (20, 470), "Quick picks", 22, TEAL, True)
c1s = [((59,42,90),(142,36,170)), ((27,74,85),(67,160,71)), ((91,58,42),(176,106,59))]
names = [("Dilruba Dilnasheen","Hindi • 3:38"), ("Chubina (Chill)","East Duo • 2:54"), ("MC Da Silva","Indie • 2:10")]
for i in range(3):
    x = 20 + i*120
    album_art(d, x, 510, 110, 110, *c1s[i])
    txt(d, (x, 630), names[i][0][:16], 12, WHITE, True)
    txt(d, (x, 650), names[i][1], 10, MUTED)
txt(d, (20, 682), "Discover new gems", 20, TEAL, True)
mini_player(d, H-152)
pill_nav(d, 0)
save(img, "02_home.png")

# 3. SEARCH
img, d = new_screen("search")
rr(d, (20, 24, W-20, 96), 20, CARD, (42, 74, 84))
circ(d, 48, 60, 9, None, MUTED, 2)
d.line([(55, 67), (62, 74)], fill=MUTED, width=2)
txt(d, (76, 60), "Search songs, artists, albums...", 14, HINT)
for i, s in enumerate(["Recent Searches", "Charts", "Browse all"]):
    w = 30 + len(s)*9
    x = 20 if i==0 else 20 + sum(30 + len(t)*9 + 8 for t in ["Recent Searches","Charts"][:i])
    col = TEAL if i==0 else CARD
    rr(d, (x, 116, x+w, 156), 20, col, None if i==0 else (42,74,84))
    txt(d, (x+w//2, 136), s, 13, (4,16,21) if i==0 else WHITE, True, anchor="mm")
txt(d, (20, 186), "Recent Searches", 19, WHITE, True)
txt(d, (W-20, 188), "Clear all", 13, SALMON, anchor="ra")
queries = ["chubina", "bollywood hits", "lofi chill", "habibi", "romantic songs"]
for i, q in enumerate(queries):
    y = 220 + i*60
    circ(d, 34, y+28, 9, None, MUTED, 2)
    d.line([(29, y+28), (34, y+23), (39, y+28), (34, y+33)], fill=MUTED, width=1)
    txt(d, (58, y+20), q, 15, WHITE, True)
    d.line([(W-80, y+28), (W-70, y+18), (W-60, y+28)], fill=MUTED, width=2)
    d.line([(W-50, y+22), (W-38, y+34)], fill=MUTED, width=2)
    d.line([(W-38, y+22), (W-50, y+34)], fill=MUTED, width=2)
mini_player(d, H-152)
pill_nav(d, 1)
save(img, "03_search.png")

# 4. DISCOVER
img, d = new_screen("discover")
txt(d, (20, 40), "Keep listening", 28, TEAL, True)
c2s = [((59,42,90),(142,36,170)), ((27,74,85),(67,160,71)), ((91,58,42),(176,106,59)), ((27,74,85),(127,209,208))]
nm2 = [("Dilruba","Hindi • 3:38"), ("Chubina","East Duo • 2:54"), ("MC Da Silva","Indie • 2:10"), ("Royalty","Hindi • 3:12")]
for i in range(4):
    x = 20 + (i%2)*180
    y = 80 + (i//2)*180
    album_art(d, x, y, 170, 120, *c2s[i])
    txt(d, (x, y+128), nm2[i][0], 13, WHITE, True)
    txt(d, (x, y+148), nm2[i][1], 11, MUTED)
rr(d, (20, 452, W-20, 516), 20, CARD, (42,74,84))
circ(d, 50, 484, 12, None, WHITE, 2)
txt(d, (78, 484), "Your music account", 15, WHITE, True)
txt(d, (W-40, 484), "→", 18, TEAL, anchor="mm")
txt(d, (20, 540), "Playlists for you", 21, TEAL, True)
for i, s in enumerate(["Bollywood", "Old Hindi", "Chill Vibes"]):
    x = 20 + i*122
    rr(d, (x, 580, x+112, 660), 18, CARD, (42,74,84))
    txt(d, (x+56, 620), s, 14, WHITE, True, anchor="mm")
mini_player(d, H-152)
pill_nav(d, 2)
save(img, "04_discover.png")

# 5. LIBRARY
img, d = new_screen("library")
txt(d, (20, 40), "Library", 29, WHITE, True)
txt(d, (20, 78), "Saved music in CloudTune", 13, MUTED)
for x in [W-30, W-70, W-110]:
    circ(d, x, 60, 14, None, WHITE, 2)
for i, s in enumerate(["Playlists", "Songs", "Albums", "Artists"]):
    w = 30 + len(s)*9
    x = 20 if i==0 else 20 + sum(30 + len(t)*9 + 8 for t in ["Playlists","Songs","Albums"][:i])
    col = GREEN if i==0 else CARD
    rr(d, (x, 112, x+w, 152), 20, col, None if i==0 else (42,74,84))
    txt(d, (x+w//2, 132), s, 13, WHITE, True, anchor="mm")
rr(d, (20, 172, W-20, 230), 18, CARD, (42,74,84))
txt(d, (40, 200), "Date added ↓", 14, TEAL, True)
txt(d, (W-40, 200), "0 playlists", 13, MUTED, anchor="ra")
rr(d, (20, 246, W-20, 346), 22, (27,74,85))
rr(d, (40, 266, 98, 324), 14, DARK)
heart(d, 69, 295, 14, SALMON)
txt(d, (118, 290), "Liked", 21, WHITE, True)
for i, (s, ic) in enumerate([("Downloaded","down"),("Cached","clock"),("My Top 50","chart"),("Local","lib")]):
    x = 20 + (i%2)*180
    y = 362 + (i//2)*124
    rr(d, (x, y, x+170, y+110), 20, CARD, (42,74,84))
    circ(d, x+28, y+30, 12, DARK)
    txt(d, (x+28, y+30), {"down":"↓","clock":"◷","chart":"↗","lib":"▤"}[ic], 14, TEAL, True, anchor="mm")
    txt(d, (x+16, y+70), s, 14, WHITE, True)
mini_player(d, H-152)
pill_nav(d, 3)
save(img, "05_library.png")

# 6. SETTINGS
img, d = new_screen("settings")
rr(d, (0, 0, W, 120), 0, (12, 30, 38))
d.rectangle([(0, 90), (W, 120)], fill=(12,30,38))
txt(d, (W//2, 60), "Settings", 26, WHITE, True, anchor="mm")
circ(d, W//2, 220, 65, DARK, (46,78,88))
circ(d, W//2, 210, 24, None, TEAL, 3)
d.arc([W//2-34, 190, W//2+34, 246], 0, 180, fill=TEAL, width=3)
txt(d, (W//2, 320), "CloudTune", 36, TEAL, True, anchor="mm")
txt(d, (W//2, 358), "Free music for everyone", 14, MUTED, anchor="mm")
txt(d, (20, 400), "General settings", 17, TEAL, True)
rr(d, (20, 436, W-20, 740), 24, CARD, (42,74,84))
rows = [("Appearance","◑"), ("Always On Display","◷"), ("Account","♙"), ("Content","◎"), ("Lyrics","▤")]
for i, (s, ic) in enumerate(rows):
    y = 436 + i*60
    circ(d, 56, y+30, 22, DARK)
    txt(d, (56, y+30), ic, 16, TEAL, anchor="mm")
    txt(d, (90, y+30), s, 16, WHITE, True)
    txt(d, (W-44, y+30), "›", 20, MUTED, anchor="mm")
    if i < 4:
        d.line([(40, y+60), (W-40, y+60)], fill=DIV)
txt(d, (20, 756), "About CloudTune →", 14, TEAL)
save(img, "06_settings.png")

# 7. ABOUT
img, d = new_screen("about")
rr(d, (0, 0, W, 120), 0, (12,30,38))
d.rectangle([(0, 90), (W, 120)], fill=(12,30,38))
txt(d, (W//2, 60), "About", 26, WHITE, True, anchor="mm")
circ(d, W//2, 210, 60, DARK, (46,78,88))
circ(d, W//2, 200, 22, None, MUTED, 3)
d.arc([W//2-32, 182, W//2+32, 236], 0, 180, fill=MUTED, width=3)
txt(d, (W//2, 300), "CloudTune", 36, TEAL, True, anchor="mm")
rr(d, (120, 332, 182, 362), 15, CARD, (42,74,84))
txt(d, (151, 347), "1.0.0", 13, WHITE, True, anchor="mm")
rr(d, (190, 332, 282, 362), 15, CARD, (42,74,84))
txt(d, (236, 347), "ANDROID 7+", 12, WHITE, True, anchor="mm")
txt(d, (W//2, 384), "Stream & download free music", 14, MUTED, anchor="mm")
rr(d, (20, 420, W-20, 490), 24, CARD, (42,74,84))
for i, ic in enumerate(["◎","▤","♥","♙"]):
    circ(d, 60+i*90, 455, 22, TEAL)
    txt(d, (60+i*90, 455), ic, 18, (4,16,21), True, anchor="mm")
txt(d, (W//2, 540), "Made with ♥ for music lovers", 17, WHITE, True, anchor="mm")
txt(d, (W//2, 572), "Powered by JioSaavn", 13, HINT, anchor="mm")
txt(d, (W//2, 592), "Built in GitHub Actions", 13, HINT, anchor="mm")
mini_player(d, H-152)
pill_nav(d, 3)
save(img, "07_about.png")

# 8. PLAYER
img, d = new_screen("player")
album_art(d, 20, 50, W-40, 320, (59,42,90), (142,36,170), play=False)
txt(d, (W//2, 410), "Dilruba Dilnasheen", 26, WHITE, True, anchor="mm")
txt(d, (W//2, 444), "Hindi Artist", 16, MUTED, anchor="mm")
txt(d, (W//2, 470), "JioSaavn", 13, HINT, anchor="mm")
rr(d, (20, 510, W-20, 514), 2, (34,66,76))
rr(d, (20, 510, 160, 514), 2, TEAL)
circ(d, 164, 512, 6, TEAL)
txt(d, (20, 526), "1:12", 12, MUTED)
txt(d, (W-20, 526), "3:38", 12, MUTED, anchor="ra")
# controls
for x, s in [(80,"⏮"), (W//2,"⏸"), (W-80,"⏭")]:
    circ(d, x, 590, 30, DARK if x!=W//2 else TEAL)
    txt(d, (x, 590), s, 20, WHITE if x!=W//2 else (4,16,21), True, anchor="mm")
# actions
for i, s in enumerate(["↓","↗","⋯"]):
    circ(d, 100+i*95, 670, 22, DARK)
    txt(d, (100+i*95, 670), s, 16, WHITE, True, anchor="mm")
txt(d, (W//2, 730), "Streaming from JioSaavn", 12, TEAL, anchor="mm")
mini_player(d, H-152)
pill_nav(d, 3)
save(img, "08_player.png")

print("ALL DONE")
