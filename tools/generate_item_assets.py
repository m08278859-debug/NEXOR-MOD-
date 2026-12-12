#!/usr/bin/env python3
"""Generate a dedicated 3D inventory model and a unique 512x512 texture for every item model."""
import hashlib, json, math, random, struct, zlib
from pathlib import Path

ROOT = Path("src/main/resources/assets/nexorwatcher")
MODEL_DIR = ROOT / "models/item"
TEX_DIR = ROOT / "textures/item"
SIZE = 512
TILE = 128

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
    raw = b"".join(b"\\x00" + bytes([c for px in row for c in px]) for row in pixels)
    def chunk(tag, data):
        return struct.pack(">I",len(data))+tag+data+struct.pack(">I",zlib.crc32(tag+data)&0xffffffff)
    return (b"\\x89PNG\\r\\n\\x1a\\n" +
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
                base = (68,82,91,255) if (x//128+y//128)%2 == 0 else (59,73,83,255)
                if edge: col=(27,39,49,255)
                elif seam: col=(105,122,130,255)
                elif speck: col=(119,133,138,255)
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
                elif center: col=(87,112,124,255)
                else: col=(88,103,114,255) if (x//128+y//128)%2==0 else (76,92,104,255)
                px[y][x]=col
        for y in range(32,SIZE,128):
            for x in range(32,SIZE,128):
                for yy in range(y-8,y+9):
                    for xx in range(x-8,x+9):
                        if 0<=xx<SIZE and 0<=yy<SIZE:
                            px[yy][xx]=(42,190,197,255) if abs(xx-x)<3 or abs(yy-y)<3 else (34,48,59,255)
    elif kind == "containment_wall":
        for y in range(SIZE):
            for x in range(SIZE):
                gx,gy=x%128,y%128
                edge=gx<5 or gx>122 or gy<5 or gy>122
                groove=gx in (15,112) or gy in (15,112)
                col=(26,39,51,255) if edge else (48,63,76,255) if groove else (77,91,102,255)
                px[y][x]=col
        for x in (56, 440):
            for y in range(18,SIZE-18):
                px[y][x]=(26,178,188,255)
                px[y][x+1]=(26,178,188,255)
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
    face_colors = [(mid,light),(dark,mid),(mid,accent),(black,dark)]
    for face,(base,edge) in enumerate(face_colors):
        ox=(face%4)*TILE
        oy=0
        for y in range(TILE):
            for x in range(TILE):
                t=(x+y)/(2*(TILE-1))
                col=tuple(int(base[k]*(1-t*.23)+edge[k]*(t*.23)) for k in range(3))
                pixels[oy+y][ox+x]=col
        # beveled frame
        for i in range(5):
            for x in range(5+i,TILE-5-i):
                pixels[oy+5+i][ox+x]=light
                pixels[oy+TILE-6-i][ox+x]=black
            for y in range(5+i,TILE-5-i):
                pixels[oy+y][ox+5+i]=light
                pixels[oy+y][ox+TILE-6-i]=black
        # item-specific panel layout, serial marks and circuit traces
        for j in range(4):
            yy=18+j*25+rng.randrange(-3,4)
            x0=16+rng.randrange(0,12)
            x1=TILE-16-rng.randrange(0,12)
            for x in range(x0,x1):
                pixels[oy+yy][ox+x]=accent if j%2==0 else dark
        for bx,by in [(13,13),(TILE-14,13),(13,TILE-14),(TILE-14,TILE-14)]:
            for yy in range(by-2,by+3):
                for xx in range(bx-2,bx+3):
                    if 0<=xx<TILE and 0<=yy<TILE:
                        pixels[oy+yy][ox+xx]=light if (xx+yy)%2 else black
        # distinctive central emblem, generated from item-name hash
        code=hashlib.sha256((name+str(face)).encode()).digest()
        cx,cy=64,64
        for k in range(24):
            dx=(code[k%len(code)]%31)-15
            dy=(code[(k+7)%len(code)]%31)-15
            xx=max(8,min(TILE-9,cx+dx)); yy=max(8,min(TILE-9,cy+dy))
            pixels[oy+yy][ox+xx]=accent
            if xx+1<TILE: pixels[oy+yy][ox+xx+1]=light
        # small technical label bars
        for yy in range(100,116,3):
            width=12+(code[yy%len(code)]%28)
            for xx in range(12, min(TILE-10,12+width)):
                pixels[oy+yy][ox+xx]=light if yy%2 else accent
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
    r=random.Random(h)
    parts=[]
    def add(a,b): parts.append(cube(a,b))
    n=name.lower()
    # Distinct silhouettes by item family; small hash variations avoid cloned geometry.
    if "planet_" in n or "globe" in n:
        add([4,3,4],[12,13,12]); add([3,5,3],[13,11,13]); add([5,2,5],[11,14,11])
        add([6,1,6],[10,15,10])
    elif any(k in n for k in ("sword","blade")):
        add([7,5,6],[9,15,10]); add([6,3,5],[10,6,11]); add([7,0,7],[9,4,9]); add([6,14,6],[10,16,10])
    elif any(k in n for k in ("card","keycard","access")):
        add([1,4,7],[15,12,9]); add([2,3,7],[14,13,9])
    elif any(k in n for k in ("juice","tea","soda","flask","canister","water","oxygen","fuel_cell","berry")):
        add([4,2,4],[12,12,12]); add([5,12,5],[11,15,11]); add([6,0,6],[10,3,10])
        add([6,14,6],[10,16,10])
    elif any(k in n for k in ("glass","goggle","glasses","neurovision")):
        add([1,7,6],[7,12,10]); add([9,7,6],[15,12,10]); add([6,9,6],[10,10,10])
        add([0,8,7],[2,10,9]); add([14,8,7],[16,10,9])
    elif any(k in n for k in ("wrench","screwdriver","scanner","navigator","tool","sword","sword")):
        add([6,1,6],[10,10,10]); add([3,9,6],[13,12,10]); add([5,11,6],[11,15,10])
    elif any(k in n for k in ("cassette","tape","data_log","orbital_data")):
        add([2,3,4],[14,13,12]); add([4,5,3],[7,11,4]); add([9,5,3],[12,11,4])
    elif any(k in n for k in ("computer","monitor","terminal","server","microscope","station","generator","chamber","pod","camera","mechanism","controller","resonator","relay","core","panel","door","table","crate","supply","vent","window")):
        add([2,2,3],[14,12,13]); add([3,12,4],[13,15,12]); add([1,0,5],[15,2,11])
        add([4,7,2],[12,11,3])
        if h%2: add([1,5,6],[3,9,10])
        else: add([13,5,6],[15,9,10])
    elif any(k in n for k in ("cable","wire","pipe","signal")):
        add([6,1,6],[10,14,10]); add([3,11,5],[13,13,11]); add([5,0,5],[11,2,11])
    else:
        add([3,2,4],[13,13,12]); add([4,1,3],[12,14,13])
        add([5,13,5],[11,15,11])
        # Distinct side attachment and top module
        if h%3==0: add([1,5,6],[3,10,10])
        elif h%3==1: add([13,5,6],[15,10,10])
        else: add([6,14,5],[10,16,11])
    # Each item gets a unique, deterministic silhouette accent.
    x=2+(h%11); z=2+((h>>5)%11)
    add([x,1,z],[min(15,x+2),3,min(15,z+2)])
    return {"credit":"NEXOR THE WATCHER - dedicated 3D item asset","textures":{"mat":"nexorwatcher:item/"+name},
            "elements":parts,"texture_size":[512,512],
            "display":{"gui":{"rotation":[25,135,0],"scale":[0.9,0.9,0.9]},
                       "ground":{"translation":[0,2,0],"scale":[0.5,0.5,0.5]},
                       "fixed":{"rotation":[0,180,0],"scale":[0.7,0.7,0.7]},
                       "thirdperson_righthand":{"rotation":[0,90,-35],"translation":[0,1,0],"scale":[0.85,0.85,0.85]},
                       "firstperson_righthand":{"rotation":[0,-90,25],"translation":[1.13,3.2,1.13],"scale":[0.68,0.68,0.68]}}}

def main():
    MODEL_DIR.mkdir(parents=True,exist_ok=True); TEX_DIR.mkdir(parents=True,exist_ok=True)
    models=sorted(MODEL_DIR.glob("*.json"))
    if not models: raise SystemExit("No item models found")
    for path in models:
        name=path.stem
        (TEX_DIR/(name+".png")).write_bytes(make_texture(name))
        path.write_text(json.dumps(model_for(name),indent=2)+"\n",encoding="utf-8")
    generate_block_textures()\n    print(f"Generated {len(models)} dedicated 3D item models, unique 512x512 item textures, and distinct lab materials.")
if __name__=="__main__": main()
