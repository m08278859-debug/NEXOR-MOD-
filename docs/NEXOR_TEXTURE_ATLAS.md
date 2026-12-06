# NEXOR 3D material atlas

Initial texture resource for the supplied Blockbench model pack.
Texture: assets/nexorwatcher/textures/block/nexor_material_atlas.png
Atlas size: 64x64 px; 4 columns x 4 rows; each material tile is 16x16 px.

Tile coordinates (column, row), zero-based:
- metal: (0,0)
- stone: (1,0)
- glass: (2,0)
- energy: (3,0)
- organic: (0,1)
- paper: (1,1)
- gold: (2,1)
- red: (3,1)
- blue: (0,2)
- wood: (1,2)
- white: (2,2)
- black: (3,2)

The final row is reserved for later material variants.
This atlas is a texture source only. The 95 supplied model JSON files still need their texture variables and UVs rewritten to reference atlas tiles, and their block/item/entity render registrations must be integrated before they appear in-game.
