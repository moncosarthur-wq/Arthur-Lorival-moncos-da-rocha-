# ANIME STRIKE: LEGENDS — Meliodas 3D blockout generator
# Run with Blender 4.x: blender --background --python generate_meliodas.py
# Creates a stylized, game-ready starting blockout and exports GLB.
import bpy, math
from mathutils import Vector

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)

def mat(name, color, roughness=0.72):
    m = bpy.data.materials.new(name)
    m.diffuse_color = (*color, 1)
    m.roughness = roughness
    return m

skin = mat("Skin - warm peach", (0.82, 0.55, 0.39))
hair = mat("Hair - golden blond", (0.95, 0.72, 0.20))
shirt = mat("Shirt - white", (0.88, 0.86, 0.78))
vest = mat("Vest - dark charcoal", (0.12, 0.14, 0.17))
pants = mat("Pants - dark green", (0.16, 0.22, 0.17))
boots = mat("Boots - brown", (0.20, 0.10, 0.055))
belt = mat("Belt - leather", (0.28, 0.16, 0.08))
eye = mat("Eyes", (0.035, 0.025, 0.02))
metal = mat("Buckle", (0.62, 0.62, 0.58), 0.32)

def uv(name, loc, scale, material, seg=16, rings=12):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=seg, ring_count=rings, location=loc)
    o=bpy.context.object; o.name=name; o.scale=scale
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(material)
    for p in o.data.polygons: p.use_smooth=True
    return o

def cyl(name, loc, radius, depth, material, vertices=12):
    bpy.ops.mesh.primitive_cylinder_add(vertices=vertices, radius=radius, depth=depth, location=loc)
    o=bpy.context.object; o.name=name; o.data.materials.append(material)
    bevel=o.modifiers.new("Soft edges","BEVEL"); bevel.width=0.035; bevel.segments=2
    o.modifiers.new("Weighted normals","WEIGHTED_NORMAL")
    return o

# Feet, legs and torso (front faces toward -Y)
for x in (-0.22, 0.22):
    uv("Boot", (x,-0.04,0.18), (0.16,0.28,0.17), boots)
    cyl("Lower leg", (x,0,0.53), 0.115, 0.58, pants)
    uv("Upper leg", (x,0,0.91), (0.15,0.16,0.30), pants)
uv("Torso shirt", (0,0,1.43), (0.39,0.23,0.48), shirt)
uv("Dark vest", (0,-0.015,1.48), (0.405,0.235,0.38), vest)
# vest opening
uv("Neck", (0,0,1.91), (0.12,0.12,0.16), skin)
uv("Head", (0,-0.015,2.18), (0.27,0.23,0.34), skin, 20, 16)
# Ears and eyes
for x in (-0.275,0.275): uv("Ear",(x,-0.01,2.18),(0.055,0.07,0.09),skin)
for x in (-0.095,0.095): uv("Eye",(x,-0.226,2.22),(0.027,0.018,0.035),eye,12,8)
# Hair cap and distinctive chunky bangs
uv("Hair cap",(0,0.015,2.43),(0.29,0.24,0.19),hair)
for x,z,ang in [(-.20,2.36,-.18),(-.10,2.48,-.10),(0,2.50,0),(.11,2.47,.12),(.21,2.36,.20)]:
    h=uv("Hair fringe",(x,-.19,z),(.105,.11,.22),hair)
    h.rotation_euler[1]=ang
# Arms with short sleeves and forearms
for x, sign in [(-1,-1),(1,1)]:
    uv("Sleeve",(sign*.43,0,1.63),(.19,.20,.22),vest)
    a=uv("Arm",(sign*.53,-.005,1.34),(.12,.13,.30),skin)
    a.rotation_euler[1]=sign*.12
    uv("Hand",(sign*.55,-.02,1.08),(.12,.11,.12),skin)
# Waist, belt and buckle
uv("Belt",(0,-.015,1.08),(.34,.24,.09),belt)
uv("Buckle",(0,-.25,1.08),(.075,.025,.065),metal)
# Small boot cuffs
for x in (-.22,.22): cyl("Boot cuff",(x,0,.29),.125,.08,boots)

# Origin and presentation camera/light
bpy.ops.object.empty_add(type='PLAIN_AXES', location=(0,0,0))
root=bpy.context.object; root.name="Meliodas_Root"
for o in list(bpy.context.scene.objects):
    if o != root and o.type == 'MESH':
        o.parent=root
bpy.ops.object.camera_add(location=(3.8,-6.5,2.5))
cam=bpy.context.object; cam.data.lens=55
cam.rotation_euler=(Vector((0,0,1.25))-cam.location).to_track_quat('-Z','Y').to_euler()
bpy.context.scene.camera=cam
bpy.ops.object.light_add(type='AREA', location=( -3,-4,5))
light=bpy.context.object; light.data.energy=450; light.data.shape='DISK'; light.data.size=4
light.rotation_euler=(Vector((0,0,1.3))-light.location).to_track_quat('-Z','Y').to_euler()
# Export selected character meshes and root only
bpy.ops.object.select_all(action='DESELECT')
for o in bpy.context.scene.objects:
    if o == root or (o.type=='MESH' and o.parent==root): o.select_set(True)
bpy.context.view_layer.objects.active=root
bpy.ops.export_scene.gltf(filepath="//Meliodas_Blockout.glb", export_format='GLB', use_selection=True)
print("Exported Meliodas_Blockout.glb")
