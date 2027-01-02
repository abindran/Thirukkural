# Kural

The screen that shows one couplet, and the first that people see. It has two forms: reading the couplets in order, and the couplet of the day.

## Goal

Someone opens the app to read for a few minutes, often on a phone. They should read the couplet, and then understand it.

## Wireframes

The stars mark the meaning that is open.

Reading, narrow:

```text
+--------------------------------------------+
|              (1) [ Read today's couplet ]  |
|                                            |
|  (2) [Chapter name]                        |
|  (3) Couplet 1 of 1330                     |
|                                            |
|  (4) [first line, 4 words]                 |
|      [second line, 3 words]                |
|                                            |
|  (11) [first line in English letters]      |
|       [second line in English letters]     |
|                                            |
|  (5) [*English*] [ Author A ]              |
|      [ Author B ]                          |
|                                            |
|  (6) [The chosen meaning, two to four      |
|      lines of text that wrap]              |
|      [Author]                              |
|                                            |
+--------------------------------------------+
|  (7) [ < Previous ]        (8) [ Next > ]  |
+--------------------------------------------+
```

Reading, wide:

```text
+--------------------------------------------------------------------------------------+
|                                                        (1) [ Read today's couplet ]  |
|                                                                                      |
|          (2) [Chapter name]                                                          |
|          (3) Couplet 1 of 1330                                                       |
|                                                                                      |
|          (4) [first line, 4 words]                                                   |
|              [second line, 3 words]                                                  |
|                                                                                      |
|          (11) [first line in English letters]                                        |
|               [second line in English letters]                                       |
|                                                                                      |
|          (5) [*English*] [ Author A ] [ Author B ]                                   |
|                                                                                      |
|          (6) [The chosen meaning, two to four lines of text that wrap]               |
|              [Author]                                                                |
|                                                                                      |
+--------------------------------------------------------------------------------------+
|          (7) [ < Previous ]                                  (8) [ Next > ]          |
+--------------------------------------------------------------------------------------+
```

Couplet of the day, narrow:

```text
+--------------------------------------------+
|  (9) [ < Go back to reading ]              |
|                                            |
|  (10) Couplet of the day, 2 January        |
|                                            |
|  (2) [Chapter name]                        |
|  (3) Couplet 412 of 1330                   |
|                                            |
|  (4) [first line, 4 words]                 |
|      [second line, 3 words]                |
|                                            |
|  (11) [first line in English letters]      |
|       [second line in English letters]     |
|                                            |
|  (5) [*English*] [ Author A ]              |
|      [ Author B ]                          |
|                                            |
|  (6) [The chosen meaning, two to four      |
|      lines of text that wrap]              |
|      [Author]                              |
|                                            |
+--------------------------------------------+
```

Couplet of the day, wide:

```text
+--------------------------------------------------------------------------------------+
|  (9) [ < Go back to reading ]                                                        |
|                                                                                      |
|          (10) Couplet of the day, 2 January                                          |
|                                                                                      |
|          (2) [Chapter name]                                                          |
|          (3) Couplet 412 of 1330                                                     |
|                                                                                      |
|          (4) [first line, 4 words]                                                   |
|              [second line, 3 words]                                                  |
|                                                                                      |
|          (11) [first line in English letters]                                        |
|               [second line in English letters]                                       |
|                                                                                      |
|          (5) [*English*] [ Author A ] [ Author B ]                                   |
|                                                                                      |
|          (6) [The chosen meaning, two to four lines of text that wrap]               |
|              [Author]                                                                |
|                                                                                      |
+--------------------------------------------------------------------------------------+
```

## Areas

| Area | Content | Leads to | If missing, loading, or long | Criteria |
| --- | --- | --- | --- | --- |
| 1 | Button for the couplet of the day | Couplet of the day | Always there | KURAL-12, KURAL-13 |
| 2 | Chapter name, the title of the screen | - | Wraps | KURAL-1 |
| 3 | Number of the couplet | - | Always there | KURAL-1 |
| 4 | The couplet | - | Shrinks to fit | KURAL-1, KURAL-2, KURAL-9, KURAL-10, KURAL-11 |
| 11 | The couplet in English letters | - | Shrinks to fit, so it keeps its two lines | KURAL-2, KURAL-20, KURAL-21 |
| 5 | Switch with the English translation and the author of each Tamil explanation | The chosen meaning, in place | Continues on a second line | KURAL-3, KURAL-4, KURAL-16, KURAL-19 |
| 6 | The chosen meaning and its author | - | Wraps, and the screen scrolls | KURAL-2, KURAL-3, KURAL-4, KURAL-17, KURAL-18 |
| 7 | Previous couplet | The couplet before | Not there at the first couplet | KURAL-6, KURAL-7 |
| 8 | Next couplet | The couplet after | Not there at the last couplet | KURAL-5, KURAL-8 |
| 9 | Way back to the reading | The couplet where they stopped | Always there | KURAL-15 |
| 10 | "Couplet of the day" and the date | - | Wraps | KURAL-12, KURAL-13 |

KURAL-14 cannot be seen on the screen, so a test of the shared logic proves it.

## Platforms

- **Android:** the back gesture also leaves the couplet of the day.
- **iOS:** the system draws the bars, the back button, and the switch. If the names do not fit, the switch becomes a menu.
- **Desktop:** next, previous, and the couplet of the day are also in the menu.
- **Web:** the back button of the browser also leaves the couplet of the day.

## Decisions

- **All authors are visible in the switch:** people see that there are more explanations.
- **Switching changes only the text below the switch:** the couplet stays where it is.
- **The English letters are right below the couplet:** people can match each word to the one above, and the letters stay when they switch to another meaning. They are smaller and quieter, because the Tamil matters most.
- **Next and previous stay at the bottom of the window:** a thumb reaches them, and they do not move when a meaning is longer.
- **The couplet of the day has no next or previous:** it is apart from the reading, so nobody loses their place.
- **There is no navigation bar and no `shared` screen file yet:** there are only two places to go. Design both when a feature adds more, and then look at the bottom of the narrow window again.
