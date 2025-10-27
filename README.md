# 2048

This is a clone of the **[2048 game](https://github.com/gabrielecirulli/2048)** in **Java**. Here are its features:
* You can create a game with different map sizes (from *1x1* to *15x15*), not just *4x4*;
* You can easily undo your last move;
* You can export a game to a file and load it later;
* You can edit the game during play (for example, change some cells);
* You can change cell colors (for values *2* to *2048*) by choosing a default theme (three classic themes and a metal theme) or by setting custom colors;
* You can use autoplay (`Random` and `Circle`).

## Installation

Java 21.

You can:
* Download the prebuilt **JAR file**;
* Run `mvn package` in the root directory of the project, then run `target/2048-2.0-jar-with-dependencies.jar`.

You can also view **[development notes](notes.md)**.

## How to play

| Action | Key                                          |
|--------|----------------------------------------------|
| Up     | <kbd>↑ Up arrow</kbd> **or** <kbd>W</kbd>    |
| Down   | <kbd>↓ Down arrow</kbd> **or** <kbd>S</kbd>  |
| Left   | <kbd>↑ Left arrow</kbd> **or** <kbd>A</kbd>  |
| Right  | <kbd>↑ Right arrow</kbd> **or** <kbd>D</kbd> |
| Undo   | <kbd>Ctrl</kbd> + <kbd>Z</kbd>               |

## Themes

* **Themes:** `Classic #1`, `Classic #2`, `Classic #3` and `Metal`.
* **Look and feels:** `Ocean`, `Steel`, `Nimbus` and `Modern (FlatLaf)`.

![Themes](assets/themes.gif)

Theme configuration:

![Theme configuration](assets/themeConfiguration.png)

> [!NOTE]  
> To edit the theme, go to `File/Settings/Open theme configuration`.<br> To choose the default theme, select it in the combo box at the top, then click **Reset theme**;

## Editor

With the editor, you can easily change the current game's score and modify any cell's value. To add or remove a column, use `+` and `-` buttons at the right. To add or remove a row, use `+` and `-` buttons at the bottom.

To increase or decrease a cell's value, you can also use the default increase/decrease buttons on the cell's spinner. These buttons modify the cell's value by changing its power of two (e.g., decreasing a `2048` cell will change it to `1024`, while increasing it will change it to `4096`). Also, when you enter a cell's value directly, it must be a power of two; otherwise, it is invalid.

![Editor](assets/editor.png)
