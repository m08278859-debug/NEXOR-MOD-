#!/usr/bin/env python3
"""Generate a dedicated 3D inventory model and a unique 512x512 texture for every item model."""
import hashlib, json, math, random, struct, zlib
from pathlib import Path

ROOT = Path("src/main/resources/assets/nexorwatcher")
MODEL_DIR = ROOT / "models/item"
TEX_DIR = ROOT / "textures/item"
SIZE = 512
TILE = 128

# BlockItems display their actual placed-block model in the hand and inventory.
BLOCK_ITEM_NAMES = {
    "ancient_resonator", "ancient_gate", "containment_wall", "lab_panel",
    "lab_floor", "lab_ceiling", "rocket_hull", "rocket_engine_block",
    "rocket_fin_block", "solar_panel_surface", "location_computer",
    "space_station_computer", "lab_generator", "lab_access_door_1",
    "lab_access_door_2", "lab_access_door_3", "signal_cable", "signal_relay",
    "gas_pipe", "reinforced_window", "earth_ocean",
    "earth_land", "astra_surface", "cryon_surface", "ferrum_surface",
    "containment_chamber", "sample_container", "research_unit", "medical_pod",
    "monitor", "server_rack", "computer_terminal", "microscope", "test_tubes",
    "flask", "chemical_station", "lab_table", "dimension_stabilizer",
    "dimension_controller", "ancient_computer", "defense_mechanism",
    "mechanical_door",
}

PALETTES = [
    ((24,32,43),(65,82,99),(151,174,188),(30,185,196),(8,13,20)),
    ((39,29,25),(105,66,43),(188,139,82),(224,173,65),(20,14,12)),
    ((22,35,29),(52,93,65),(130,166,112),(196,216,122),(9,17,13)),
    ((34,25,48),(83,58,122),(157,126,207),(67,214,220),(15,10,24)),
    ((42,25,30),(112,49,56),(191,91,82),(240,174,89),(20,11,16)),
    ((25,34,48),(52,88,132),(111,160,202),(225,198,112),(9,15,25)),
    ((39,40,32),(95,102,69),(163,169,116),(222,203,127),(17,18,14)),
    ((26,30,34),(75,84,92),(143,153,161),(218,226,231),(10,13,16)),
]

def png_bytes(rgb):
    raw = b"".join(b"\x00" + bytes([c for px in row for c in px]) for row in rgb)
    def chunk(tag, data):
        return struct.pack(">I",len(data))+tag+data+struct.pack(">I",zlib.crc32(tag+data)&0xffffffff)
    return (b"\x89PNG\r\n\x1a\n" +
            chunk(b"IHDR",struct.pack(">IIBBBBB",SIZE,SIZE,8,2,0,0,0)) +
            chunk(b"IDAT",zlib.compress(raw,9)) + chunk(b"IEND",b""))


def png_bytes_rgba(pixels):
    raw = b"".join(b"\x00" + bytes([c for px in row for c in px]) for row in pixels)
    def chunk(tag, data):
        return struct.pack(">I",len(data))+tag+data+struct.pack(">I",zlib.crc32(tag+data)&0xffffffff)
    return (b"\x89PNG\r\n\x1a\n" +
            chunk(b"IHDR",struct.pack(">IIBBBBB",SIZE,SIZE,8,6,0,0,0)) +
            chunk(b"IDAT",zlib.compress(raw,9)) + chunk(b"IEND",b""))

def make_block_texture(kind):
    # Separate architectural materials: tiled floor, modular ceiling, and
    # vertical containment-wall panels. Deterministic 512px pixel-art finish.
    px = [[(22,29,37,255) for _ in range(SIZE)] for _ in range(SIZE)]
    if kind == "lab_floor":
        for y in range(SIZE):
            for x in range(SIZE):
                gx, gy = x % 128, y % 128
                edge = gx < 5 or gy < 5 or gx > 122 or gy > 122
                seam = gx in (7, 120) or gy in (7, 120)
                speck = ((x * 17 + y * 31) % 97 == 0)
                base = (57,72,82,255) if (x//128+y//128)%2 == 0 else (43,56,66,255)
                if edge: col=(19,30,40,255)
                elif seam: col=(136,157,166,255)
                elif speck: col=(160,176,179,255)
                else: col=base
                px[y][x]=col
        # recessed service strips
        for y in (58, 442):
            for x in range(24,488):
                px[y][x]=(31,172,184,255) if x%64<3 else (38,51,60,255)
    elif kind == "lab_ceiling":
        for y in range(SIZE):
            for x in range(SIZE):
                gx,gy=x%128,y%128
                edge=gx<4 or gy<4 or gx>123 or gy>123
                center=abs(gx-64)<2 or abs(gy-64)<2
                if edge: col=(24,36,47,255)
                elif center: col=(64,185,198,255)
                else: col=(145,164,174,255) if (x//128+y//128)%2==0 else (112,132,145,255)
                px[y][x]=col
        for y in range(32,SIZE,128):
            for x in range(32,SIZE,128):
                for yy in range(y-8,y+9):
                    for xx in range(x-8,x+9):
                        if 0<=xx<SIZE and 0<=yy<SIZE:
                            px[yy][xx]=(205,241,245,255) if abs(xx-x)<3 or abs(yy-y)<3 else (39,63,74,255)
    elif kind == "containment_wall":
        for y in range(SIZE):
            for x in range(SIZE):
                gx,gy=x%128,y%128
                edge=gx<5 or gx>122 or gy<5 or gy>122
                groove=gx in (15,112) or gy in (15,112)
                col=(23,29,37,255) if edge else (30,116,124,255) if groove else (105,83,65,255)
                px[y][x]=col
        for x in (56, 440):
            for y in range(18,SIZE-18):
                px[y][x]=(224,161,68,255)
                px[y][x+1]=(224,161,68,255)
    elif kind == "security_camera":
        for y in range(SIZE):
            for x in range(SIZE):
                noise=((x*13+y*7)%19)-9
                px[y][x]=(max(0,39+noise),max(0,51+noise),max(0,63+noise),255)
        # Camera casing, raised seams, status LED and lens rings.
        for y in range(64,448):
            for x in range(40,472):
                if x<54 or x>457 or y<78 or y>432: col=(13,20,27,255)
                elif x<70 or x>440 or y<98 or y>414: col=(91,108,119,255)
                else: col=(47,62,74,255)
                px[y][x]=col
        for y in range(180,390):
            for x in range(180,390):
                d=(x-285)**2+(y-285)**2
                if d<10000: col=(9,16,24,255)
                elif d<15000: col=(98,130,147,255)
                else: continue
                px[y][x]=col
        for y in range(255,316):
            for x in range(255,316):
                if (x-285)**2+(y-285)**2<850:
                    px[y][x]=(20,106,148,255)
        for y in range(110,145):
            for x in range(360,405):
                px[y][x]=(40,220,150,255)
    return png_bytes_rgba(px)

def make_reinforced_glass():
    px=[]
    for y in range(SIZE):
        row=[]
        for x in range(SIZE):
            edge=min(x,y,SIZE-1-x,SIZE-1-y)
            if edge<12: col=(105,190,211,150)
            elif (x//64+y//64)%2==0: col=(105,177,198,62)
            else: col=(65,133,159,48)
            # Fine diagonal reflections, with a mostly transparent center.
            if (x+y)%173<3: col=(190,230,240,115)
            row.append(col)
        px.append(row)
    return png_bytes_rgba(px)

def generate_block_textures():
    block_dir = ROOT / "textures/block"
    block_dir.mkdir(parents=True, exist_ok=True)
    for name in ("lab_floor", "lab_ceiling", "containment_wall", "security_camera"):
        (block_dir/(name+".png")).write_bytes(make_block_texture(name))
    (block_dir/"reinforced_glass.png").write_bytes(make_reinforced_glass())

def make_texture(name):
    seed = int(hashlib.sha256(name.encode()).hexdigest()[:8],16)
    rng = random.Random(seed)
    dark, mid, light, accent, black = PALETTES[seed % len(PALETTES)]
    pixels = [[black for _ in range(SIZE)] for _ in range(SIZE)]
    n = name.lower()

    # Four deliberately different UV panels are used for the six faces.
    # Semantic markings make the item recognizable instead of giving every
    # object the same generic circuit-board texture.
    face_colors = [(mid,light),(dark,mid),(mid,accent),(black,dark)]
    for face,(base,edge) in enumerate(face_colors):
        ox=(face%4)*TILE
        for y in range(TILE):
            for x in range(TILE):
                t=(x+y)/(2*(TILE-1))
                shade=0.18 if (x//16+y//16)%2 else 0.0
                col=tuple(max(0,min(255,int(base[k]*(1-t*.23-shade*.18)+edge[k]*(t*.23+shade*.18)))) for k in range(3))
                pixels[y][ox+x]=col

        # machined perimeter, corner fasteners and fine panel seams
        for i in range(4):
            for x in range(5+i,TILE-5-i):
                pixels[5+i][ox+x]=light
                pixels[TILE-6-i][ox+x]=black
            for y in range(5+i,TILE-5-i):
                pixels[y][ox+5+i]=light
                pixels[y][ox+TILE-6-i]=black
        for bx,by in [(12,12),(TILE-13,12),(12,TILE-13),(TILE-13,TILE-13)]:
            for yy in range(by-2,by+3):
                for xx in range(bx-2,bx+3):
                    pixels[yy][ox+xx]=light if (xx+yy)%2 else black

        # subtle unique serial code and etched traces on each face
        code=hashlib.sha256((name+":"+str(face)).encode()).digest()
        for j in range(5):
            yy=20+j*19+(code[j]%5)
            x0=16+(code[j+4]%9)
            x1=TILE-16-(code[j+8]%9)
            for xx in range(x0,x1):
                if (xx+j*7)%13 < 2:
                    pixels[yy][ox+xx]=accent
        for k in range(18):
            xx=16+(code[k]%96)
            yy=18+(code[(k+9)%len(code)]%92)
            pixels[yy][ox+xx]=light

        # Object-specific artwork shared consistently across the four UV panels.
        if any(k in n for k in ("keycard","access_card","card_")):
            for yy in range(36,94):
                for xx in range(20,108):
                    if xx in (20,21,106,107) or yy in (36,37,92,93):
                        pixels[yy][ox+xx]=light
            for yy in range(42,53):
                for xx in range(26,102):
                    pixels[yy][ox+xx]=accent
            for yy in range(62,83,4):
                for xx in range(28,28+(code[yy%len(code)]%55)):
                    pixels[yy][ox+xx]=light
            for yy in range(68,86):
                for xx in range(84,101):
                    pixels[yy][ox+xx]=dark if (xx+yy)%3 else accent
        elif "planet_" in n or "globe" in n:
            # Four separate UV panels form a recognizable, planet-specific globe.
            planet = n.replace("planet_", "").replace("_globe", "")
            palettes = {
                "earth": ((18, 68, 132), (42, 145, 78), (192, 220, 232), (15, 35, 75)),
                "mars": ((166, 68, 38), (218, 125, 68), (245, 177, 108), (88, 37, 28)),
                "mercury": ((91, 94, 98), (142, 145, 146), (190, 188, 177), (47, 49, 53)),
                "venus": ((181, 126, 54), (224, 185, 105), (247, 220, 155), (105, 68, 33)),
                "jupiter": ((166, 105, 68), (220, 174, 123), (239, 211, 170), (95, 55, 39)),
                "saturn": ((174, 145, 91), (222, 194, 139), (246, 224, 180), (112, 82, 47)),
                "uranus": ((70, 158, 177), (115, 199, 205), (191, 232, 225), (30, 94, 120)),
                "neptune": ((24, 55, 139), (47, 103, 194), (112, 166, 226), (10, 25, 82)),
                "sun": ((206, 75, 16), (247, 145, 24), (255, 221, 80), (112, 29, 8)),
                "astra": ((37, 110, 91), (87, 176, 127), (174, 220, 170), (23, 55, 63)),
                "cryon": ((73, 133, 177), (145, 203, 222), (224, 245, 248), (31, 74, 115)),
                "ferrum": ((88, 47, 42), (157, 73, 54), (219, 126, 78), (39, 27, 30)),
            }
            base, midtone, highlight, shadow = palettes.get(planet, palettes["earth"])
            for yy in range(TILE):
                for xx in range(TILE):
                    wave = int(10 * math.sin((yy + face * 13) / 8.0) + 5 * math.sin(xx / 11.0))
                    if planet in ("jupiter", "saturn", "sun", "venus"):
                        band = int((yy + 7 * math.sin(xx / 10.0 + face)) / 13) % 4
                        col = (base, midtone, highlight, midtone)[band]
                    else:
                        noise = ((xx * 17 + yy * 31 + face * 23) % 17) - 8
                        col = tuple(max(0, min(255, base[k] + noise + wave)) for k in range(3))
                    if planet == "earth":
                        land = (((xx - 37 - face * 11) / 25) ** 2 + ((yy - 48) / 19) ** 2 < 1.0
                                or ((xx - 91 + face * 5) / 18) ** 2 + ((yy - 82) / 27) ** 2 < 1.0)
                        if land: col = midtone
                        if (xx + yy * 2 + face * 9) % 97 < 2: col = highlight
                    elif planet in ("mars", "mercury", "ferrum"):
                        if (xx * 3 + yy * 5 + face * 17) % 43 < 3: col = shadow
                    elif planet in ("astra", "cryon", "neptune", "uranus"):
                        if abs((yy + int(8 * math.sin(xx / 15.0))) % 47 - 23) < 2: col = highlight
                    if planet == "sun" and (xx + yy + face * 7) % 41 < 3: col = highlight
                    pixels[yy][ox + xx] = col
        elif "rocket" in n:
            # Metallic rocket panels, nose stripe and engine heat shield.
            for yy in range(18, 112):
                for xx in range(22, 106):
                    if 54 <= xx <= 73: col = (220, 228, 232)
                    elif yy < 39: col = (205, 215, 224)
                    elif yy > 88: col = (93, 111, 126)
                    else: col = (57, 78, 96) if (xx // 7 + yy // 9) % 3 else (107, 130, 146)
                    pixels[yy][ox + xx] = col
            for yy in range(42, 86):
                for xx in range(34, 96):
                    if xx in (34, 35, 94, 95) or yy in (42, 43, 84, 85):
                        pixels[yy][ox + xx] = (232, 145, 52)
            for yy in range(94, 108):
                for xx in range(45, 84):
                    pixels[yy][ox + xx] = (205, 82, 38) if (xx + yy) % 3 else (255, 190, 70)
        elif any(k in n for k in ("goggle","glasses","neurovision")):
            for cx in (42,86):
                for yy in range(42,86):
                    for xx in range(cx-22,cx+23):
                        d=((xx-cx)/1.0)**2+((yy-64)/1.0)**2
                        if 250 <= d <= 390: pixels[yy][ox+xx]=light
                        elif d < 220: pixels[yy][ox+xx]=accent if (xx+yy)%7==0 else dark
            for yy in range(60,68):
                for xx in range(61,68): pixels[yy][ox+xx]=light
        elif any(k in n for k in ("computer","monitor","terminal","server","screen")):
            for yy in range(26,100):
                for xx in range(20,108):
                    pixels[yy][ox+xx]=black if xx in (20,21,106,107) or yy in (26,27,98,99) else dark
            for yy in range(32,91):
                for xx in range(26,102):
                    pixels[yy][ox+xx]=tuple(max(0,min(255,int(accent[c]*(0.65+0.25*((xx+yy)%9)/8)))) for c in range(3))
            for yy in range(39,84,9):
                for xx in range(32,96):
                    if (xx+yy)%4: pixels[yy][ox+xx]=light
            for xx in range(34,94,12):
                pixels[88][ox+xx]=light
        elif any(k in n for k in ("camera","microscope","scanner","navigator","sensor")):
            cx,cy=64,62
            for yy in range(24,104):
                for xx in range(24,104):
                    d=(xx-cx)**2+(yy-cy)**2
                    if 1050 <= d <= 1450: pixels[yy][ox+xx]=light
                    elif 500 <= d < 1050: pixels[yy][ox+xx]=accent
                    elif d < 500: pixels[yy][ox+xx]=black
            for yy in range(58,67):
                for xx in range(58,67): pixels[yy][ox+xx]=tuple(min(255,v+35) for v in accent)
        elif any(k in n for k in ("flask","canister","water","oxygen","fuel_cell","bottle")):
            for yy in range(25,102):
                for xx in range(43,86):
                    if xx in (43,44,84,85) or yy in (25,26,100,101): pixels[yy][ox+xx]=light
                    else: pixels[yy][ox+xx]=accent if (xx//5+yy//7)%4==0 else mid
            for yy in range(17,29):
                for xx in range(53,76): pixels[yy][ox+xx]=light
            for yy in range(68,78):
                for xx in range(46,83): pixels[yy][ox+xx]=dark
        elif any(k in n for k in ("cassette","tape","data_log","orbital_data")):
            for cx in (43,85):
                for yy in range(48,81):
                    for xx in range(cx-16,cx+17):
                        d=(xx-cx)**2+(yy-64)**2
                        if d<240: pixels[yy][ox+xx]=black
                        elif d<300: pixels[yy][ox+xx]=light
            for yy in range(88,94):
                for xx in range(28,100): pixels[yy][ox+xx]=accent
        elif any(k in n for k in ("sword","blade")):
            for yy in range(18,108):
                xx=64+(yy-18)//5
                if 8<xx<120:
                    for w in range(-3,4): pixels[yy][ox+xx+w]=light if w==0 else accent if abs(w)<3 else dark
            for yy in range(90,104):
                for xx in range(40,90): pixels[yy][ox+xx]=light if yy in (90,103) or xx in (40,89) else accent
        elif any(k in n for k in ("pipe","cable","wire","signal")):
            for xx in (38,39,40,78,79,80):
                for yy in range(18,110): pixels[yy][ox+xx]=light
            for yy in (34,35,90,91):
                for xx in range(28,92): pixels[yy][ox+xx]=accent
        else:
            # Distinct industrial control panel with a name-derived glyph.
            for yy in range(36,92):
                for xx in range(36,92):
                    if xx in (36,37,90,91) or yy in (36,37,90,91): pixels[yy][ox+xx]=light
            for k in range(24):
                xx=48+(code[k]%33); yy=48+(code[(k+5)%len(code)]%33)
                pixels[yy][ox+xx]=accent if k%2 else light

    if "reinforced_window" in n:
        glass = [[(75, 155, 180, 28) for _ in range(SIZE)] for _ in range(SIZE)]
        for face in range(4):
            ox = face * TILE
            for yy in range(TILE):
                for xx in range(TILE):
                    edge = min(xx, yy, TILE - 1 - xx, TILE - 1 - yy)
                    if edge < 7:
                        glass[yy][ox + xx] = (142, 177, 190, 220)
                    elif 61 <= xx <= 65 or 61 <= yy <= 65:
                        glass[yy][ox + xx] = (190, 226, 238, 145)
                    elif (xx + yy) % 79 == 0:
                        glass[yy][ox + xx] = (210, 239, 247, 110)
        return png_bytes_rgba(glass)
    return png_bytes(pixels)

def cube(frm,to):
    faces={}
    uvmap={"north":[0,0,128,128],"south":[128,0,256,128],
           "east":[256,0,384,128],"west":[256,0,384,128],
           "up":[384,0,512,128],"down":[384,0,512,128]}
    for face,uv in uvmap.items(): faces[face]={"uv":uv,"texture":"#mat"}
    return {"from":frm,"to":to,"faces":faces}

def model_for(name):
    h=int(hashlib.sha256(name.encode()).hexdigest()[:8],16)
    n=name.lower()
    parts=[]
    def add(frm,to): parts.append(cube(frm,to))

    # Named silhouettes first: these are actual multi-part object shapes,
    # not a single generic cube reused for unrelated equipment.
    if "security_camera" in n:
        add([2,6,3],[14,14,13])       # camera housing
        add([4,7,0],[12,13,4])        # forward lens barrel
        add([5,8,0],[11,12,1])        # glass lens face
        add([6,3,7],[10,7,9])         # short mounting neck
        add([4,1,5],[12,3,11])        # wall/ceiling mount
        add([11,12,4],[13,14,6])      # status indicator
    elif "goggles" in n or "glasses" in n or "neurovision" in n:
        add([0,6,6],[7,12,10]); add([9,6,6],[16,12,10])
        add([6,8,6],[10,10,10])       # bridge
        add([0,8,7],[2,10,9]); add([14,8,7],[16,10,9])
        add([1,7,5],[6,11,6]); add([10,7,5],[15,11,6])
    elif "microscope" in n:
        add([2,0,5],[14,2,12])        # weighted base
        add([7,2,8],[9,12,10])        # column
        add([6,10,5],[10,12,10])      # arm
        add([8,11,2],[10,15,5])       # eyepiece tube
        add([6,7,2],[11,9,5])         # objective housing
        add([4,3,4],[12,4,12])        # stage
    elif any(k in n for k in ("computer","monitor","terminal","server_rack","space_station")):
        add([1,4,3],[15,15,6])        # screen frame
        add([2,5,2],[14,14,3])        # screen panel
        add([7,1,5],[9,4,7])          # support
        add([4,0,4],[12,2,9])         # foot
        if "server" in n or "station" in n:
            add([2,2,7],[14,14,14])
            add([3,3,6],[13,13,8])
            add([4,5,6],[5,7,7]); add([11,5,6],[12,7,7])
    elif any(k in n for k in ("canister","flask","water_flask","oxygen","fuel_cell","battery","accumulator","energy_cell")):
        add([4,2,4],[12,12,12])        # main container
        add([5,12,5],[11,14,11])      # shoulder
        add([6,14,6],[10,16,10])      # cap
        add([3,4,5],[4,10,11])         # side grip
        add([12,4,5],[13,10,11])
        if "battery" in n or "cell" in n or "accumulator" in n:
            add([3,5,3],[13,11,13])
            add([6,13,6],[10,15,10])
    elif "access_card" in n or "keycard" in n:
        add([1,4,7],[15,12,9])
        add([2,5,6],[14,11,10])        # bevelled card body
        add([3,8,5],[13,10,6])         # raised ID strip
        add([10,5,5],[13,8,6])         # chip
    elif "cassette" in n or "data_log" in n or "orbital_data" in n:
        add([2,3,4],[14,13,12])
        add([3,4,3],[13,12,5])
        add([4,6,2],[7,10,4]); add([9,6,2],[12,10,4])
        add([6,5,2],[10,11,4])
    elif "planet_" in n or "globe" in n:
        # Layered voxel sphere with a small display stand.
        add([5,3,5],[11,13,11]); add([3,5,5],[13,11,11])
        add([5,5,3],[11,11,13]); add([4,4,4],[12,12,12])
        add([7,1,7],[9,4,9]); add([4,0,4],[12,2,12])
    elif "rocket_vehicle" in n or n == "rocket":
        add([5,3,5],[11,13,11])        # main fuselage
        add([6,13,6],[10,16,10])       # nose
        add([2,3,5],[5,8,11]); add([11,3,5],[14,8,11])
        add([6,0,6],[10,3,10])         # engine bell
        add([4,2,4],[12,4,12])
    elif any(k in n for k in ("lab_floor","lab_ceiling","containment_wall","earth_land","earth_ocean","astra_surface","cryon_surface","ferrum_surface","reinforced_window")):
        add([0,0,0],[16,16,16])
        if "reinforced_window" in n:
            add([1,1,1],[3,15,15]); add([13,1,1],[15,15,15])
            add([3,1,1],[13,3,15]); add([3,13,1],[13,15,15])
            add([4,4,7],[12,12,9])
    elif any(k in n for k in ("cable","wire","pipe","signal")):
        add([7,0,7],[9,16,9])
        add([4,3,4],[12,5,12]); add([4,11,4],[12,13,12])
        add([6,0,6],[10,2,10]); add([6,14,6],[10,16,10])
    elif any(k in n for k in ("door","vent","panel","hatch")):
        add([2,0,4],[14,16,12])
        add([3,1,3],[13,15,5])
        add([4,3,2],[12,13,4])
        add([11,7,1],[13,9,3])
    elif any(k in n for k in ("table","chemical_station","research_unit","medical_pod","containment_chamber","sample_container","lab_generator","supply_crate")):
        add([2,3,2],[14,12,14])
        add([3,12,3],[13,15,13])
        add([1,0,1],[4,4,4]); add([12,0,1],[15,4,4])
        add([1,0,12],[4,4,15]); add([12,0,12],[15,4,15])
        add([4,13,4],[12,14,12])
    elif any(k in n for k in ("sword","blade")):
        add([7,4,7],[9,15,9]); add([6,2,6],[10,5,10])
        add([5,4,6],[11,5,10]); add([7,0,7],[9,3,9])
    elif any(k in n for k in ("wrench","screwdriver","scanner","navigator","tool","key")):
        add([6,1,6],[10,10,10]); add([3,9,6],[13,12,10])
        add([5,11,6],[11,15,10])
    else:
        # Equipment-specific base proportions with a deterministic side module.
        add([3,2,4],[13,13,12]); add([4,1,3],[12,14,13])
        if h % 3 == 0: add([1,5,6],[3,10,10])
        elif h % 3 == 1: add([13,5,6],[15,10,10])
        else: add([6,14,5],[10,16,11])

    # Distinct serial detail so similarly-shaped variants remain identifiable.
    x=2+(h%11); z=2+((h>>5)%11)
    add([x,1,z],[min(15,x+2),3,min(15,z+2)])
    return {"credit":"NEXOR THE WATCHER - dedicated multipart 3D item asset",
            "textures":{"mat":"nexorwatcher:item/"+name},
            "elements":parts,"texture_size":[512,512],
            "display":{"gui":{"rotation":[25,135,0],"scale":[0.9,0.9,0.9]},
                       "ground":{"translation":[0,2,0],"scale":[0.5,0.5,0.5]},
                       "fixed":{"rotation":[0,180,0],"scale":[0.7,0.7,0.7]},
                       "thirdperson_righthand":{"rotation":[0,90,-35],"translation":[0,1,0],"scale":[0.85,0.85,0.85]},
                       "firstperson_righthand":{"rotation":[0,-90,25],"translation":[1.13,3.2,1.13],"scale":[0.68,0.68,0.68]}}}


def png_bytes_rgba_custom(pixels):
    height, width = len(pixels), len(pixels[0])
    raw = b"".join(b"\x00" + bytes([c for px in row for c in px]) for row in pixels)
    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)
    return (b"\x89PNG\r\n\x1a\n" +
            chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)) +
            chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))

def make_corpse_texture(soldier=False):
    # 64x64 humanoid UV skin with distinct lab-coat and soldier-uniform details.
    px = [[(31, 38, 45, 255) for _ in range(64)] for _ in range(64)]
    skin = (178, 139, 112, 255) if soldier else (205, 174, 151, 255)
    skin_shadow = (116, 79, 63, 255) if soldier else (151, 112, 92, 255)
    cloth = (67, 82, 61, 255) if soldier else (205, 213, 216, 255)
    cloth_dark = (35, 48, 39, 255) if soldier else (104, 127, 139, 255)
    trim = (176, 143, 74, 255) if soldier else (42, 139, 165, 255)
    def rect(x0, y0, x1, y1, color):
        for yy in range(max(0, y0), min(64, y1)):
            for xx in range(max(0, x0), min(64, x1)):
                px[yy][xx] = color
    rect(2, 1, 26, 12, skin)
    rect(2, 1, 26, 4, cloth_dark if soldier else (77, 57, 48, 255))
    rect(4, 5, 24, 10, skin)
    rect(7, 7, 9, 8, (35, 39, 43, 255))
    rect(18, 7, 20, 8, (35, 39, 43, 255))
    rect(11, 10, 16, 11, skin_shadow)
    rect(16, 16, 56, 32, cloth)
    rect(16, 16, 56, 18, cloth_dark)
    rect(32, 18, 36, 31, trim)
    rect(21, 21, 28, 27, trim if soldier else (48, 115, 145, 255))
    rect(40, 16, 64, 30, cloth)
    rect(40, 16, 64, 18, cloth_dark)
    rect(43, 23, 61, 25, trim)
    rect(1, 32, 48, 46, cloth_dark if soldier else (61, 72, 81, 255))
    rect(2, 42, 23, 47, (31, 35, 39, 255))
    rect(26, 42, 47, 47, (31, 35, 39, 255))
    rect(5, 34, 20, 39, cloth)
    rect(29, 34, 44, 39, cloth)
    if soldier:
        rect(3, 35, 20, 37, trim)
        rect(27, 35, 44, 37, trim)
        rect(49, 19, 63, 28, cloth_dark)
    else:
        rect(48, 20, 61, 28, (223, 229, 231, 255))
        rect(51, 21, 59, 24, trim)
    return png_bytes_rgba_custom(px)

def generate_entity_textures():
    entity_dir = ROOT / "textures/entity"
    entity_dir.mkdir(parents=True, exist_ok=True)
    (entity_dir / "corpse_scientist.png").write_bytes(make_corpse_texture(False))
    (entity_dir / "corpse_soldier.png").write_bytes(make_corpse_texture(True))

def main():
    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    models = sorted(MODEL_DIR.glob("*.json"))
    if not models:
        raise SystemExit("No item models found")
    for path in models:
        name = path.stem
        if name == "security_camera":
            # Use the supplied camera pack's four-part body/lens/shutter silhouette.
            uv = lambda a, b, c, d: {"uv": [a, b, c, d], "texture": "#0"}
            def faces(north, east, up, down):
                return {"north": north, "south": north, "east": east, "west": east, "up": up, "down": down}
            camera = {
                "textures": {"0": "nexorwatcher:item/security_camera", "particle": "nexorwatcher:item/security_camera"},
                "elements": [
                    {"name":"camera_body","from":[3,4,5],"to":[13,11,11],"faces":faces(uv(0,0,10,7),uv(0,0,6,7),uv(0,0,10,6),uv(0,2,10,7))},
                    {"name":"lens_barrel","from":[5.5,5.5,2],"to":[10.5,9.5,5],"faces":faces(uv(0,8,5,12),uv(0,8,3,12),uv(0,8,5,11),uv(0,8,5,11))},
                    {"name":"lens_glass","from":[6.5,6.5,1.5],"to":[9.5,8.5,2],"faces":faces(uv(6,8,9,10),uv(6,8,7,10),uv(6,8,9,9),uv(6,8,9,9))},
                    {"name":"shutter_button","from":[10,11,7],"to":[12,12,9],"faces":faces(uv(10,8,12,9),uv(10,8,12,9),uv(10,8,12,10),uv(10,8,12,10))}
                ],
                "display": {
                    "thirdperson_righthand":{"rotation":[0,0,0],"translation":[0,1,-2],"scale":[0.75,0.75,0.75]},
                    "thirdperson_lefthand":{"rotation":[0,0,0],"translation":[0,1,-2],"scale":[0.75,0.75,0.75]},
                    "firstperson_righthand":{"rotation":[0,15,0],"translation":[1,1,-3],"scale":[0.7,0.7,0.7]},
                    "firstperson_lefthand":{"rotation":[0,15,0],"translation":[1,1,-3],"scale":[0.7,0.7,0.7]},
                    "gui":{"rotation":[25,-135,0],"translation":[0,0,0],"scale":[0.95,0.95,0.95]},
                    "ground":{"translation":[0,3,0],"scale":[0.65,0.65,0.65]},
                    "head":{"rotation":[0,0,0],"translation":[0,11,-3],"scale":[1,1,1]}
                }
            }
            path.write_text(json.dumps(camera, indent=2) + "\n", encoding="utf-8")
            (TEX_DIR / (name + ".png")).write_bytes(make_texture(name))
            continue
        if name in BLOCK_ITEM_NAMES:
            path.write_text(json.dumps({"parent": "nexorwatcher:block/" + name}, indent=2) + "\n", encoding="utf-8")
            continue
        (TEX_DIR / (name + ".png")).write_bytes(make_texture(name))
        path.write_text(json.dumps(model_for(name), indent=2) + "\n", encoding="utf-8")
    generate_block_textures()
    generate_entity_textures()
    print(f"Generated {len(models) - len(BLOCK_ITEM_NAMES)} dedicated 3D equipment models, block-matched BlockItem models, planet textures and detailed corpse skins.")
if __name__=="__main__": main()
