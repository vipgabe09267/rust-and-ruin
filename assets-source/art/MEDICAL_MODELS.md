# Medicine cabinets and gloves

[Generate-Medical-Visuals.ps1](../../tools/Generate-Medical-Visuals.ps1) builds the models and textures for both cabinet types and the equipped gloves.

- Cabinets are two blocks tall. The glass uses the cutout layer. Keep the door faces separate from the sides to avoid flicker when the doors swing open.
- Gloves share a 64-pixel atlas across both arm widths and camera views. To clear the outer skin sleeve, the hand uses 0.275 units of dilation, the cuff 0.30 and the thumb 0.15.
