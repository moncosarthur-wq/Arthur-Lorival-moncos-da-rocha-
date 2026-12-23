# ANIME STRIKE: LEGENDS — Meliodas skin variants
# Run from the repository root:
# blender --background --python assets/blender/generate_meliodas_skins.py
# Requires generate_meliodas.py in the same folder and Blender 4.x.
import bpy, os
from mathutils import Vector

here = os.path.dirname(os.path.abspath(__file__))
base_script = os.path.join(here, "generate_meliodas.py")
exec(compile(open(base_script, encoding="utf-8").read(), base_script, "exec"))

# The base generator creates Meliodas_Root and exports the initial blockout.
root = bpy.data.objects.get("Meliodas_Root")
if root is None:
    raise RuntimeError("Meliodas_Root was not created by the base generator")

base_meshes = [o for o in bpy.context.scene.objects if o.type == "MESH" and o.parent == root]
variants = [
    ("Meliodas_Classic", {
        "Vest - dark charcoal": (0.12, 0.14, 0.17),
        "Pants - dark green": (0.16, 0.22, 0.17),
        "Boots - brown": (0.20, 0.10, 0.055),
    }),
    ("Meliodas_Battle", {
        "Vest - dark charcoal": (0.30, 0.055, 0.045),
        "Pants - dark green": (0.16, 0.13, 0.12),
        "Boots - brown": (0.10, 0.065, 0.05),
        "Hair - golden blond": (0.88, 0.58, 0.12),
    }),
    ("Meliodas_Demon", {
        "Vest - dark charcoal": (0.055, 0.045, 0.075),
        "Pants - dark green": (0.10, 0.075, 0.13),
        "Skin - warm peach": (0.68, 0.43, 0.34),
        "Hair - golden blond": (0.20, 0.16, 0.13),
        "Eyes": (0.65, 0.025, 0.02),
    }),
]

# Keep the classic version and create isolated copies for the other looks.
for skin_name, palette in variants[1:]:
    new_root = bpy.data.objects.new(skin_name + "_Root", None)
    bpy.context.collection.objects.link(new_root)
    new_root.empty_display_type = 'PLAIN_AXES'
    for source in base_meshes:
        duplicate = source.copy()
        duplicate.data = source.data.copy()
        bpy.context.collection.objects.link(duplicate)
        duplicate.parent = new_root
        duplicate.matrix_world = source.matrix_world.copy()
        duplicate.name = skin_name + "_" + source.name
        for slot_index, material in enumerate(list(duplicate.data.materials)):
            if material is None:
                continue
            copied = material.copy()
            duplicate.data.materials[slot_index] = copied
            if material.name in palette:
                copied.diffuse_color = (*palette[material.name], 1)
                copied.name = skin_name + "_" + material.name
    # Small offset only for the optional preview scene; each export is centered.
    new_root.location.x = 2.0 if skin_name == "Meliodas_Battle" else 4.0

# Export each skin independently, centered at the origin.
for skin_name, _palette in variants:
    current_root = bpy.data.objects.get("Meliodas_Root" if skin_name == "Meliodas_Classic" else skin_name + "_Root")
    bpy.ops.object.select_all(action='DESELECT')
    selected = [current_root] + [o for o in bpy.context.scene.objects if o.type == "MESH" and o.parent == current_root]
    for obj in selected:
        obj.select_set(True)
    bpy.context.view_layer.objects.active = current_root
    old_location = current_root.location.copy()
    current_root.location = (0, 0, 0)
    output = os.path.join(here, skin_name + ".glb")
    bpy.ops.export_scene.gltf(filepath=output, export_format='GLB', use_selection=True)
    current_root.location = old_location
    print("Exported", output)

print("Skin blockouts generated: Classic, Battle, Demon.")
