# ANIME STRIKE: LEGENDS — Remaining Seven Sins 3D blockouts
# Blender 4.x:
# blender --background --python generate_remaining_sins.py
# Creates five stylized starting blockouts and exports one GLB per character.
# These are editable blockouts, not final production-ready character assets.
import bpy
from mathutils import Vector

def clear_scene():
    bpy.ops.object.select_all(action='SELECT')
    bpy.ops.object.delete(use_global=False)

def mat(name, color, roughness=0.75):
    m = bpy.data.materials.new(name)
    m.diffuse_color = (*color, 1)
    m.roughness = roughness
    return m

def uv(name, loc, scale, material, seg=18, rings=12):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=seg, ring_count=rings, location=loc)
    o = bpy.context.object
    o.name = name
    o.scale = scale
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(material)
    for p in o.data.polygons:
        p.use_smooth = True
    return o

def cyl(name, loc, radius, depth, material, vertices=14):
    bpy.ops.mesh.primitive_cylinder_add(vertices=vertices, radius=radius, depth=depth, location=loc)
    o = bpy.context.object
    o.name = name
    o.data.materials.append(material)
    bevel = o.modifiers.new("Soft edges", "BEVEL")
    bevel.width = 0.025
    bevel.segments = 2
    o.modifiers.new("Weighted normals", "WEIGHTED_NORMAL")
    return o

def make_character(cfg):
    clear_scene()
    skin = mat(cfg["name"] + " skin", (0.82, 0.57, 0.43))
    hair = mat(cfg["name"] + " hair", cfg["hair"])
    outfit = mat(cfg["name"] + " outfit", cfg["outfit"])
    trim = mat(cfg["name"] + " outfit trim", cfg["trim"])
    pants = mat(cfg["name"] + " trousers", cfg["pants"])
    boots = mat(cfg["name"] + " boots", (0.12, 0.10, 0.09))
    eyes = mat(cfg["name"] + " eyes", (0.035, 0.025, 0.02))
    metal = mat(cfg["name"] + " details", (0.65, 0.66, 0.68), 0.35)

    height = cfg.get("height", 2.45)
    leg_half = cfg.get("leg_half", 0.21)
    torso_width = cfg.get("torso_width", 0.36)
    head_scale = cfg.get("head_scale", (0.26, 0.22, 0.33))
    # Feet and legs
    for x in (-leg_half, leg_half):
        uv("Boot", (x, -0.07, 0.16), (0.145, 0.26, 0.15), boots)
        cyl("Lower leg", (x, 0, 0.53), 0.105, 0.58, pants)
        uv("Upper leg", (x, 0, 0.91), (0.14, 0.16, 0.29), pants)
    # Body and clothing
    uv("Torso base", (0, 0, 1.43), (torso_width, 0.22, 0.43), outfit)
    uv("Chest panel", (0, -0.02, 1.50), (torso_width * 1.04, 0.235, 0.32), trim)
    uv("Neck", (0, 0, 1.88), (0.115, 0.12, 0.15), skin)
    uv("Head", (0, -0.015, 2.16), head_scale, skin, 22, 16)
    for x in (-head_scale[0] * 0.98, head_scale[0] * 0.98):
        uv("Ear", (x, -0.005, 2.16), (0.05, 0.065, 0.08), skin)
    for x in (-0.085, 0.085):
        uv("Eye", (x, -0.225, 2.19), (0.024, 0.017, 0.03), eyes, 12, 8)
    # Hair cap and configurable locks
    uv("Hair cap", (0, 0.015, 2.39), (head_scale[0] * 1.08, head_scale[1] * 1.04, 0.17), hair)
    style = cfg["hair_style"]
    if style == "long":
        for x in (-0.22, -0.12, 0, 0.12, 0.22):
            lock = uv("Long hair lock", (x, 0.08, 2.10), (0.075, 0.10, 0.42), hair)
            lock.rotation_euler[1] = x * 0.45
    elif style == "short_swept":
        for x, z, ang in [(-0.20,2.35,-0.25),(-0.10,2.46,-0.12),(0,2.48,0),(0.11,2.45,0.13),(0.20,2.35,0.24)]:
            lock = uv("Swept hair lock", (x,-0.16,z), (0.09,0.11,0.20), hair)
            lock.rotation_euler[1] = ang
    elif style == "spikes":
        for x, z, ang in [(-0.22,2.36,-0.4),(-0.12,2.49,-0.2),(0,2.53,0),(0.12,2.49,0.2),(0.22,2.36,0.4)]:
            lock = uv("Hair spike", (x,-0.16,z), (0.09,0.12,0.23), hair)
            lock.rotation_euler[1] = ang
    else:
        for x, z in [(-0.17,2.40),(0,2.49),(0.17,2.40)]:
            uv("Hair lock", (x,-0.15,z), (0.11,0.12,0.20), hair)
    # Arms and hands
    for sign in (-1, 1):
        uv("Sleeve", (sign * 0.42, 0, 1.62), (0.17, 0.19, 0.22), outfit)
        arm = uv("Arm", (sign * 0.52, -0.005, 1.34), (0.11, 0.12, 0.29), skin)
        arm.rotation_euler[1] = sign * 0.12
        uv("Hand", (sign * 0.54, -0.02, 1.08), (0.105, 0.10, 0.11), skin)
    # Waist belt and a simple clasp
    uv("Belt", (0, -0.015, 1.08), (0.32, 0.22, 0.07), trim)
    uv("Buckle", (0, -0.235, 1.08), (0.055, 0.02, 0.05), metal, 12, 8)

    # Root and presentation camera/light
    bpy.ops.object.empty_add(type='PLAIN_AXES', location=(0,0,0))
    root = bpy.context.object
    root.name = cfg["name"] + "_Root"
    for obj in list(bpy.context.scene.objects):
        if obj != root and obj.type == 'MESH':
            obj.parent = root
    bpy.ops.object.camera_add(location=(3.8, -6.5, 2.55))
    cam = bpy.context.object
    cam.data.lens = 55
    cam.rotation_euler = (Vector((0,0,1.25)) - cam.location).to_track_quat('-Z','Y').to_euler()
    bpy.context.scene.camera = cam
    bpy.ops.object.light_add(type='AREA', location=(-3,-4,5))
    light = bpy.context.object
    light.data.energy = 450
    light.data.shape = 'DISK'
    light.data.size = 4
    light.rotation_euler = (Vector((0,0,1.3)) - light.location).to_track_quat('-Z','Y').to_euler()

    bpy.ops.object.select_all(action='DESELECT')
    for obj in bpy.context.scene.objects:
        if obj == root or (obj.type == 'MESH' and obj.parent == root):
            obj.select_set(True)
    bpy.context.view_layer.objects.active = root
    bpy.ops.export_scene.gltf(filepath="//" + cfg["file"] + ".glb", export_format='GLB', use_selection=True)
    print("Exported " + cfg["file"] + ".glb")

CHARACTERS = [
    {"name":"Diane", "file":"Diane_Blockout", "hair":(0.72,0.38,0.16), "outfit":(0.18,0.32,0.55), "trim":(0.72,0.76,0.82), "pants":(0.16,0.19,0.26), "hair_style":"long", "height":2.45, "leg_half":0.25, "torso_width":0.43, "head_scale":(0.28,0.23,0.34)},
    {"name":"King", "file":"King_Blockout", "hair":(0.86,0.48,0.16), "outfit":(0.24,0.48,0.25), "trim":(0.84,0.78,0.48), "pants":(0.20,0.27,0.18), "hair_style":"short_swept", "height":2.35, "leg_half":0.18, "torso_width":0.31, "head_scale":(0.25,0.22,0.32)},
    {"name":"Gowther", "file":"Gowther_Blockout", "hair":(0.88,0.66,0.40), "outfit":(0.70,0.12,0.16), "trim":(0.88,0.82,0.65), "pants":(0.20,0.16,0.17), "hair_style":"short_swept", "height":2.40, "leg_half":0.19, "torso_width":0.32, "head_scale":(0.25,0.22,0.32)},
    {"name":"Merlin", "file":"Merlin_Blockout", "hair":(0.10,0.12,0.17), "outfit":(0.18,0.23,0.40), "trim":(0.72,0.58,0.28), "pants":(0.16,0.17,0.22), "hair_style":"long", "height":2.42, "leg_half":0.19, "torso_width":0.34, "head_scale":(0.25,0.22,0.33)},
    {"name":"Escanor", "file":"Escanor_Blockout", "hair":(0.72,0.35,0.12), "outfit":(0.68,0.38,0.12), "trim":(0.88,0.72,0.35), "pants":(0.24,0.18,0.12), "hair_style":"spikes", "height":2.55, "leg_half":0.24, "torso_width":0.45, "head_scale":(0.28,0.23,0.34)},
]

for character in CHARACTERS:
    make_character(character)
