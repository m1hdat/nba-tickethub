# Team scene backgrounds

30 original SVG blocks supplied by the user in `Team scenes · 30 đội.md` on 2026-11-27. They are decoration, not seating maps or photographs. No external source or license verification is claimed. `SOURCES.json` records the original Markdown hash, each exact SVG-block hash and the explicit source-code → catalog-ID → Android-resource mapping. All source codes map directly to lowercase IDs; there are no aliases.

Android uses the matching prepared lossless WebP files under `app/src/main/res/drawable-nodpi/team_scene_*.webp` (720×1040, total 609,226 bytes). They preserve the supplied gradients; no SVG library is added to Android. `tools/prepare-team-scenes.py PATH_TO_MARKDOWN` regenerates them with build-time Pillow and resvg-py 0.5.0. The source Markdown is not required to build or run the app. These original SVGs and their provenance were retained when the HTML preview was removed on 2026-11-28.

Layers: fixed scene (`cover`/`centerCrop`) → dark center overlay → transparent arena Canvas → controls/sheet. Only the Canvas viewport backdrop changed; court/stands/seat rendering is retained. `homeTeamId` selects the scene; UI theme preferences never select it. Unknown home IDs or failed images leave the neutral dark base visible. Pan/zoom transforms only the Canvas contents, never the image.

Android coverage is in `TeamSceneLoadingInstrumentedTest`. Historical Node preview checks were removed along with the preview; they never substituted for Android runtime verification.
