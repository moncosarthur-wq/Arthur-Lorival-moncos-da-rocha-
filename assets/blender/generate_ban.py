# ANIME STRIKE: LEGENDS — Ban 3D blockout generator
# Run with Blender 4.x:
# blender --background --python generate_ban.py
# Exports a stylized starting model as Ban_Blockout.glb.
import bpy
from mathutils import Vector

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)

def mat(name, color, roughness=0.72):
    m = bpy.data.materials.new(name)
    m.diffuse_color = (*color, 1)
    m.roughness = roughness
    return m

skin = mat("Ban - skin", (0.82, 0.57, 0.43))
hair = mat("Ban - silver white hair", (0.82, 0.84, 0.86))
jacket = mat("Ban - red jacket", (0.68, 0.055, 0.075))
shirt = mat("Ban - dark undershirt", (0.12, 0.12, 0.15))
pants = mat("Ban - charcoal trousers", (0.13, 0.14, 0.17))
boots = mat("Ban - dark boots", (0.10, 0.075, 0.07))
belt = mat("Ban - belt", (0.24, 0.15, 0.11))
metal = mat("Ban - metal details", (0.62, 0.64, 0.67), 0.32)
eyes = mat("Ban - eyes", (0.035, 0.025, 0.02))
scar_mat = mat("Ban - scar", (0.55, 0.20, 0.17))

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
    bevel.width = 0.035
    bevel.segments = 2
    o.modifiers.new("Weighted normals", "WEIGHTED_NORMAL")
    return o

# Ban's tall, lean silhouette; front faces toward -Y.
for x in (-0.22, 0.22):
    uv("Boot", (x, -0.10, 0.17), (0.15, 0.29, 0.16), boots)
    cyl("Trouser lower leg", (x, 0, 0.55), 0.105, 0.62, pants)
    uv("Trouser upper leg", (x, 0, 0.94), (0.145, 0.16, 0.30), pants)

uv("Torso undershirt", (0, 0, 1.48), (0.36, 0.22, 0.48), shirt)
uv("Red jacket body", (0, -0.015, 1.51), (0.405, 0.24, 0.43), jacket)
# Jacket opening and collar accents
uv("Open jacket panel left", (-0.14, -0.215, 1.55), (0.12, 0.035, 0.34), jacket)
uv("Open jacket panel right", (0.14, -0.215, 1.55), (0.12, 0.035, 0.34), jacket)
uv("Neck", (0, 0, 1.94), (0.12, 0.12, 0.15), skin)
uv("Head", (0, -0.02, 2.20), (0.265, 0.225, 0.34), skin, 24, 18)

# Ears, eyes and a stylized scar mark.
for x in (-0.27, 0.27):
    uv("Ear", (x, -0.01, 2.20), (0.055, 0.07, 0.09), skin)
for x in (-0.09, 0.09):
    uv("Eye", (x, -0.229, 2.24), (0.027, 0.018, 0.033), eyes, 12, 8)
scar = uv("Scar over eye", (0.095, -0.247, 2.29), (0.014, 0.012, 0.105), scar_mat, 12, 8)
scar.rotation_euler[1] = -0.22

# Spiky, swept-back white hair.
uv("Hair cap", (0, 0.015, 2.45), (0.285, 0.235, 0.19), hair)
for x, z, ang, scale in [
    (-0.22, 2.38, -0.28, (0.10, 0.12, 0.22)),
    (-0.13, 2.49, -0.16, (0.10, 0.12, 0.24)),
    (-0.02, 2.51, 0.02, (0.11, 0.12, 0.23)),
    (0.10, 2.49, 0.18, (0.10, 0.12, 0.23)),
    (0.21, 2.39, 0.30, (0.10, 0.12, 0.21)),
]:
    h = uv("Hair spike", (x, -0.17, z), scale, hair)
    h.rotation_euler[1] = ang
# A few rear spikes create Ban's recognizable messy silhouette.
for x, z, ang in [(-0.18, 2.40, -0.45), (0.0, 2.48, 0.0), (0.18, 2.40, 0.45)]:
    h = uv("Rear hair spike", (x, 0.17, z), (0.11, 0.16, 0.22), hair)
    h.rotation_euler[1] = ang

# Arms and hands.
for sign in (-1, 1):
    sleeve = uv("Red jacket sleeve", (sign * 0.43, 0, 1.65), (0.18, 0.19, 0.23), jacket)
    arm = uv("Forearm", (sign * 0.53, -0.01, 1.36), (0.115, 0.13, 0.30), skin)
    arm.rotation_euler[1] = sign * 0.12
    uv("Hand", (sign * 0.55, -0.02, 1.08), (0.11, 0.105, 0.12), skin)

# Belt, buckle and jacket details.
uv("Belt", (0, -0.02, 1.10), (0.34, 0.235, 0.075), belt)
uv("Buckle", (0, -0.255, 1.10), (0.07, 0.025, 0.06), metal)
for x in (-0.22, 0.22):
    cyl("Boot cuff", (x, 0, 0.29), 0.12, 0.08, boots)
for z in (1.67, 1.48):
    for x in (-0.31, 0.31):
        uv("Jacket stud", (x, -0.235, z), (0.025, 0.018, 0.025), metal, 12, 8)

# Root and simple presentation camera/light.
bpy.ops.object.empty_add(type='PLAIN_AXES', location=(0, 0, 0))
root = bpy.context.object
root.name = "Ban_Root"
for o in list(bpy.context.scene.objects):
    if o != root and o.type == 'MESH':
        o.parent = root

bpy.ops.object.camera_add(location=(3.8, -6.5, 2.55))
cam = bpy.context.object
cam.data.lens = 55
cam.rotation_euler = (Vector((0, 0, 1.25)) - cam.location).to_track_quat('-Z', 'Y').to_euler()
bpy.context.scene.camera = cam

bpy.ops.object.light_add(type='AREA', location=(-3, -4, 5))
light = bpy.context.object
light.data.energy = 450
light.data.shape = 'DISK'
light.data.size = 4
light.rotation_euler = (Vector((0, 0, 1.3)) - light.location).to_track_quat('-Z', 'Y').to_euler()

# Export only the character meshes and root.
bpy.ops.object.select_all(action='DESELECT')
for o in bpy.context.scene.objects:
    if o == root or (o.type == 'MESH' and o.parent == root):
        o.select_set(True)
bpy.context.view_layer.objects.active = root
bpy.ops.export_scene.gltf(filepath="//Ban_Blockout.glb", export_format='GLB', use_selection=True)
print("Exported Ban_Blockout.glb")
