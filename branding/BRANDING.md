# LendRecord Brand Guidelines

## Name & tagline
- **LendRecord** — Personal Item Lending & Borrowing Manager
- Primary tagline: "Know what you've lent. Know what you've borrowed. Never lose track."
- Alt tagline: "Every item accounted for."

## Logo concept
Two overlapping rounded "tags" — one tilted left (the item you lent out), one
tilted right (the item you're borrowing) — in Brand Teal and Bright Teal on
Deep Navy. It reads as "keeping track of things changing hands" without
literally drawing an arrow or a handshake, and stays legible at launcher-icon
size because it's built from two simple rounded rectangles, not fine detail.
Implemented as:
- `core/designsystem/.../LogoMark.kt` — the Compose version (splash, About screen)
- `app/.../res/drawable/ic_launcher_foreground.xml` + `tag_shape_back/front.xml`
  — the Android adaptive-icon version, built from exact `<shape>` geometry

## Colour palette

| Token | Hex | Use |
|---|---|---|
| Deep Navy | #101B2A | Dark theme background, splash |
| Secondary Navy | #19283B | Dark theme surfaces |
| Elevated Surface | #223248 | Dark theme cards |
| Brand Teal | #22C7B5 | Primary brand accent |
| Bright Teal | #36D6C2 | Secondary accent, highlights |
| Professional Blue | #5599E8 | Secondary actions, "lent" accent |
| Success | #31B77A | Returned status |
| Warning | #F0AD4E | Due soon status |
| Overdue | #E56B6F | Overdue status |
| Neutral | #8D9AAA | Archived status |

Light theme (deliberately designed, not an inversion): background #F4F6F9,
cards white, primary text #182333, secondary text #667487, accent #139F91.

## Typography
Inter or Manrope (not yet bundled — see IMPLEMENTATION_STATUS.md). System
default is used as a placeholder so the type *scale* (the actual design
decision) is correct even before the font files land.

## What to avoid
No childish illustrations, no cartoon graphics, no gradients-for-their-own-sake,
no generic dashboard-template look, and — per the spec — never the word
"LendRecord" simply dropped into a square as the app icon.
