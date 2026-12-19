# Artwork sources

The inventory atlases, prevention items, replacement sprites in `refresh/` and the two images in `../expansion-2026-11-14/` were made with OpenAI image generation. The mod uses the processed sprites in `src/main/resources`.

| Artwork | Import or generation script |
| --- | --- |
| Inventory atlases and prevention items | [Import-Art.ps1](../../tools/Import-Art.ps1) |
| Spears, trap reset tool and veterinary kit | [Generate-Refresh.ps1](../../tools/Generate-Refresh.ps1) |
| Prescription and Tetanus Overload Sword | [Generate-Dragon-Content.ps1](../../tools/Generate-Dragon-Content.ps1) |
| Medical clothing, status icons and expansion items | [Draw-Expansion-Art.ps1](../../tools/Draw-Expansion-Art.ps1) |
| Bear trap, barbed wire and Rust pile models | [Generate-Expansion.ps1](../../tools/Generate-Expansion.ps1) |
| [Medicine cabinets and gloves](MEDICAL_MODELS.md) | [Generate-Medical-Visuals.ps1](../../tools/Generate-Medical-Visuals.ps1) |

Creature variants keep the original species' texture coordinates. The mod applies discoloration at runtime and clears the texture cache on resource reload.
