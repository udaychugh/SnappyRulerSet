# Snappy Ruler Set — README + Implementation Plan

---

## README

**Project:** Snappy Ruler Set — Android (Kotlin)

**What this submission contains (for the assessment):**
- Architecture overview & state model
- Snapping strategy, data structures, and heuristics
- Key Kotlin code samples (Jetpack Compose + Canvas) for the drawing surface and tools
- Performance notes, calibration approach

---

## Architecture overview (key classes & state flow)

**High-level layers**
- **UI / Rendering Layer** — `DrawingScreen` (Compose `Canvas`) or `DrawingView` (View/Canvas). Draws `ActivePath` to the display.
- **Render State** — immutable model of shapes: `Shape` (FreeHand, LineRuler, Rectangle, Circle). Stored in `Model`.
- **Interaction State** — mutable state representing current gesture, selected tool, transforms (pan/zoom), snap mode.
- **Tool Layer** — `Tool` interface + implementations
- **ToolManager** — routes gestures to the active tool and coordinates snapping and HUD updates.
- **Persistence** — JSON serialization of `RenderState` + settings; export to PNG.
- **Undo/Redo** — Command stack implementing `apply()` and `unapply()`.

**Flow**
1. Gestures update the `InteractionState` (pointer positions, transform deltas).
2. `ToolManager` interprets gesture events for the active `Tool`.
3. `Tool` updates a transient `WorkingShape` (e.g., a ruler with anchors) shown by `DrawingScreen`.
4. When a drawing action commits, it becomes an immutable `Shape` appended to `RenderState` and indexed.

---

## Snapping strategy & data structures

**Goals:** fast candidate lookup, deterministic selection, clear visual affordance.

**Candidate types:** endpoints, midpoints, intersections, circle centers, grid points.

**Snap radius scaling:**
- Base snap radius at zoom = 1 (100%): `basePx = 24 px` (tunable)
- Effective radius = `basePx / scale` (so when zoomed-in, radius shrinks)

---

## Architecture Overview
| Layer         | Responsibility |
|---------------|----------------|
| **Model**     | `Shape`, interaction states |
| **ViewModel** | Handles all logic: drawing, shape management, undo/redo stacks, export |
| **View**      | `DrawingScreen` UI — observes ViewModel and renders canvas with Compose |

### 🔄 State Management
- State is handled using **`MutableStateFlow`** for reactive updates
- ViewModel exposes state as `StateFlow` to UI
- UI recomposes when state changes (e.g., drawing a path, undoing)

---

## Ruler Tool — implementation notes

**Model:** ruler defined by two anchor points `A` and `B`. These can be dragged individually or together (two-finger drag/rotate).

**Edge-aligned drawing:** when the ruler is active and the user taps-drag with single finger, compute the projection of the finger point on the infinite line `AB` and commit a short/long line segment snapped to rulers edge.

**Snapping:**
- While positioning the ruler, allow snapping to grid and to nearest vertices/intersections.
- While drawing along its edge, snap the created segment endpoints to existing shapes (endpoints/midpoints/intersections) or to angle increments (if drawing at 45° etc.)

**Two-finger rotate:** detect rotation delta and apply as rotation around ruler center; maintain length.
---

## Undo/Redo and Persistence

- Keep two stacks: `undoStack` and `redoStack` of `Command` objects. Each command stores minimal delta necessary to revert.
- Serialize `RenderState` to JSON for offline persistence. Save project files into app-private storage.

---

## Export (PNG)

- Create an offscreen `Bitmap` matching desired export resolution, render shapes using the same rendering code (apply scale=exportScale), write to PNG via `bitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream)`.
- Use a `Share` intent for quick sharing.

---

## Calibration approach (real-world units)

**Assumption used by length display**
- Default: 160 dpi: `1 dp ≈ 1 px`. Use `Resources.displayMetrics.densityDpi` ideally.

**Conversion**
- `cm = px / densityDpi * 2.54f` (because 1 inch = 2.54 cm and densityDpi = px per inch)

---

## Performance notes & trade-offs

- **Target:** 60 fps on mid-range device (6GB RAM).
- **Tips:**
  - Reuse `Paint` and `Path` objects; avoid allocations inside draw loop.
  - Cache static layers (grid, committed shapes) into an offscreen `Bitmap` and only composite dynamic overlays each frame.
  - Limit the complexity of spatial index queries by limiting search radius in screen space.
  - Use coarse-to-fine snapping checks: first bounding-box fast reject, then precise distance.
- **Measured:** Use `Choreographer` logging and `FrameMetrics` in instrumentation to ensure frame time < 16ms during tool manipulation when possible.

---

## Conclusion

This project demonstrates how to build an interactive drawing app with core features using **Kotlin**, **Jetpack Compose**, and the **MVVM** design pattern. Features like undo/redo and export are thoughtfully designed to enhance user experience, reflecting real-world usability needs in creative applications.


