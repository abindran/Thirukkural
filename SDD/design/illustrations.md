# Draw an illustration

Every illustration is a kolam, a Tamil drawing of lines around dots. [Illustrations](DESIGN.md#illustrations) says where one may appear. NEVER draw a shape by eye. Calculate it with the method below in a throwaway script outside the repository, so that every drawing comes from the same hand.

## Choose the dots

The basic pattern has four dots over three, like the words of a couplet. The line around them is a single one without an end. Start every drawing from it, and ask the user before using another pattern.

| Message | Drawing |
| --- | --- |
| A welcome, or something is finished | All seven dots, joined by the line |
| There is nothing here yet | All seven dots, with a line around the first one only |
| Something was not found | All seven dots, with the line around the first six only |

For another message, change which dots the line joins. NEVER add another kind of shape.

## Calculate the line

Work on a square grid with 20 units between neighboring dots, where `y` grows downwards. Turn everything by 45° clockwise around the first dot only at the end, so the sides and distances below are those before the turn. The dots in grid steps are `(0,0)`, `(1,0)`, `(1,-1)`, `(2,-1)`, `(2,-2)`, `(3,-2)`, and `(3,-3)`. In this order, each one is a neighbor of the next, and after the turn they alternate between the upper and the lower row.

Each dot has four sides: top, right, bottom, and left. A side is open if the line joins the dot with its neighbor there, and closed if not. Around each joined dot, connect each side with the next by one piece of line:

| Side | The line meets it | Direction of the line there | Distance to the control point |
| --- | --- | --- | --- |
| Open | 10 units from the dot, halfway to the neighbor | Diagonal, toward the other side of this piece | 3.5 units on each axis |
| Closed | 7 units from the dot | At right angles to the way from the dot to the side, toward the other side of this piece | 3.85 units |

- A piece between two open sides is a straight line. Every other piece is a cubic Bézier curve with those two control points.
- Follow the line from piece to piece until it is back at its start, and write it as one closed path. At an open side it goes straight on around the neighbor, in the other direction. At a closed side it stays with the same dot.
- The line is 1.4 wide with round caps and joins, and has no fill. A dot is a filled circle with a radius of 1.5.
- Put every drawing on the same canvas, 104 wide and 34 high, with the first dot at `(9.57, 9.93)` after the turn, so that all drawings have the same scale and the pattern is in the middle. The canvas starts at 0 on both axes, because the Android format needs that. Round to two decimals.

## Check it

- The line never touches a dot, goes around every joined dot, and has no loose end.
- The complete pattern is one single line, and its left half mirrors its right half.
- Look at the rendered drawing in light and dark, at the size that the app shows.
- ALWAYS show the user a new drawing, and add it only after they agree.

## Add it to the apps

The drawing has one color, so that each app can give it the color of the theme. Use the same coordinates in every format. Name the file after its message, such as `not_found`.

| App | Format | Color |
| --- | --- | --- |
| Android and desktop | An Android vector file in `sharedUI/src/commonMain/composeResources/drawable/`, with `#000000` for the line and the dots. Write each dot as a path with two arcs | `Image` with `ColorFilter.tint` |
| iOS | An SVG file in the asset catalog of `iosApp/`, set to be a template image | `foregroundStyle` |
| Web | An `svg` in a component of its own in `webApp/src/components/` | `currentcolor` |

Add it only to the apps that need it. Like a decorative icon, it is hidden from screen readers, because the text below it says the same.
