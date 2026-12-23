# ANIME STRIKE: LEGENDS — Zeldris and Estarossa 3D blockouts
# Run with Blender 4.x:
# blender --background --python generate_zeldris_estarossa.py
# Creates two stylized starting blockouts and exports one GLB per character.
# Design note: both characters are intentionally modeled WITHOUT horns.
import bpy
from mathutils import Vector

def mat(name, color, roughness=0.72):
    m = bpy.data.materials.new(name)
    m.diffuse_color = (*color, 1)
    m.roughness = roughness
    return m

def uv(name, loc, scale, material, seg=20, rings=14):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=seg, ring_count=rings, location=loc)
    o = bpy.context.object
    o.name = name
    o.scale = scale
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(material)
    for p in o.data.polygons:
        p.use_smooth = True
    return o

def cyl(name, loc, radius, depth, material, vertices=16):
    bpy.ops.mesh.primitive_cylinder_add(vertices=vertices, radius=radius, depth=depth, location=loc)
    o = bpy.context.object
    o.name = name
    o.data.materials.append(material)
    bevel = o.modifiers.new("Soft edges", "BEVEL")
    bevel.width = 0.03
    bevel.segments = 2
    o.modifiers.new("Weighted normals", "WEIGHTED_NORMAL")
    return o

def build_character(cfg):
    bpy.ops.object.select_all(action='SELECT')
    bpy.ops.object.delete(use_global=False)

    skin = mat(cfg["name"] + " skin", (0.79, 0.52, 0.39))
    hair = mat(cfg["name"] + " hair", cfg["hair"])
    outfit = mat(cfg["name"] + " outfit", cfg["outfit"])
    trim = mat(cfg["name"] + " trim", cfg["trim"])
    pants = mat(cfg["name"] + " trousers", cfg["pants"])
    boots = mat(cfg["name"] + " boots", (0.11, 0.09, 0.08))
    eyes = mat(cfg["name"] + " eyes", (0.025, 0.018, 0.02))
    metal = mat(cfg["name"] + " metal", (0.65, 0.67, 0.70), 0.32)

    # Boots and fitted trousers.
    for x in (-0.21, 0.21):
        uv("Boot", (x, -0.08, 0.17), (0.15, 0.27, 0.16), boots)
        cyl("Lower leg", (x, 0, 0.54), 0.105, 0.60, pants)
        uv("Upper leg", (x, 0, 0.92), (0.145, 0.16, 0.30), pants)

    # Tunic, torso and neck.
    uv("Torso", (0, 0, 1.45), (0.37, 0.22, 0.45), outfit)
    uv("Chest armor panel", (0, -0.025, 1.52), (0.385, 0.235, 0.31), trim)
    uv("Neck", (0, 0, 1.89), (0.115, 0.12, 0.15), skin)
    uv("Head", (0, -0.02, 2.18), (0.265, 0.225, 0.34), skin, 24, 18)

    # Ears and eyes.
    for x in (-0.27, 0.27):
        uv("Ear", (x, -0.005, 2.18), (0.052, 0.065, 0.085), skin)
    for x in (-0.09, 0.09):
        uv("Eye", (x, -0.232, 2.22), (0.026, 0.017, 0.032), eyes, 12, 8)

    # Hair cap and front locks. No horns or horn-like accessories are created.
    uv("Hair cap", (0, 0.015, 2.43), (0.29, 0.235, 0.18), hair)
    if cfg["hair_style"] == "slick":
        for x, z, ang in [(-0.19,2.37,-0.22),(-0.10,2.47,-0.10),(0,2.49,0),(0.11,2.46,0.12),(0.20,2.36,0.22)]:
            lock = uv("Slick hair lock", (x,-0.17,z), (0.095,0.11,0.19), hair)
            lock.rotation_euler[1] = ang
    else:
        for x, z, ang in [(-0.22,2.36,-0.35),(-0.12,2.48,-0.18),(0,2.52,0),(0.12,2.48,0.18),(0.22,2.36,0.35)]:
            lock = uv("Tousled hair lock", (x,-0.17,z), (0.10,0.12,0.22), hair)
            lock.rotation_euler[1] = ang
        for x, ang in [(-0.17,-0.4),(0.17,0.4)]:
            lock = uv("Rear hair lock", (x,0.16,2.39), (0.10,0.14,0.20), hair)
            lock.rotation_euler[1] = ang

    # Shoulder pieces, arms and hands.
    for sign in (-1, 1):
        uv("Shoulder guard", (sign*0.40, 0, 1.66), (0.19,0.20,0.18), trim)
        arm = uv("Arm", (sign*0.52,-0.005,1.36), (0.115,0.13,0.29), skin)
        arm.rotation_euler[1] = sign*0.12
        uv("Hand", (sign*0.54,-0.02,1.08), (0.11,0.10,0.11), skin)

    # Waist sash and centered clasp.
    uv("Waist sash", (0,-0.015,1.09), (0.33,0.23,0.08), trim)
    uv("Clasp", (0,-0.25,1.09), (0.065,0.022,0.06), metal, 12, 8)

    # Character root and presentation setup.
    bpy.ops.object.empty_add(type='PLAIN_AXES', location=(0,0,0))
    root = bpy.context.object
    root.name = cfg["name"] + "_Root"
    for obj in list(bpy.context.scene.objects):
        if obj != root and obj.type == 'MESH':
            obj.parent = root

    bpy.ops.object.camera_add(location=(3.8,-6.5,2.55))
    cam = bpy.context.object
    cam.data.lens = 55
    cam.rotation_euler = (Vector((0,0,1.25))-cam.location).to_track_quat('-Z','Y').to_euler()
    bpy.context.scene.camera = cam

    bpy.ops.object.light_add(type='AREA', location=(-3,-4,5))
    light = bpy.context.object
    light.data.energy = 450
    light.data.shape = 'DISK'
    light.data.size = 4
    light.rotation_euler = (Vector((0,0,1.3))-light.location).to_track_quat('-Z','Y').to_euler()

    bpy.ops.object.select_all(action='DESELECT')
    for obj in bpy.context.scene.objects:
        if obj == root or (obj.type == 'MESH' and obj.parent == root):
            obj.select_set(True)
    bpy.context.view_layer.objects.active = root
    bpy.ops.export_scene.gltf(filepath="//" + cfg["file"] + ".glb", export_format='GLB', use_selection=True)
    print("Exported " + cfg["file"] + ".glb")

CHARACTERS = [
    {"name":"Zeldris", "file":"Zeldris_Blockout", "hair":(0.13,0.10,0.09), "outfit":(0.16,0.13,0.18), "trim":(0.57,0.10,0.12), "pants":(0.12,0.11,0.14), "hair_style":"slick"},
    {"name":"Estarossa", "file":"Estarossa_Blockout", "hair":(0.30,0.20,0.14), "outfit":(0.58,0.57,0.52), "trim":(0.19,0.18,0.20), "pants":(0.20,0.19,0.18), "hair_style":"tousled"},
]

for cfg in CHARACTERS:
    build_character(cfg)
