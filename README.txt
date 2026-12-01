Phantom Beat-Breakers

Beta Release

This is a document explaining the controls, mechanics, and level design for the Beta release.

1. Main Menu Screens

You can press arrow keys to navigate any of the menu screens and press enter to select any of the options.

Note: in the level select screen. The door that isn't greyed out is the one you have selected.
The doors go left to right level 1-3.

1. Calibration Screen

This is what you get when you hit settings. This is the same as before,
so the below is kept the same. Skip if you already read this part.

Start by pressing space, and then repeatedly
press space to the sound cue that plays in 1 second intervals. The game reports an average latency
value along with the standard deviation value from that session, and adjusts accordingly.
- If the average latency value (absolute) is under 50ms, and the standard deviation value is under
    60ms, you're good to go on with the game.
- If the average latency value is above 50ms (absolute), the game will prompt you to try again.
    The next session, the game will apply that offset to its input window so that "late" hits from the last round are seen as perfect hits.
- If the standard deviation is above 60ms, the game will prompt you to try again because the
    dataset from last round is indecisive.

At the results screen, you can press enter to quit the calibration even if it isn't complete
(as an attempt to save time).

2. Game Screen

This is the game itself.

3. Controls

- Arrow Keys: These are your standard movement controls. Movement inputs will only be accepted
during the correct input window (when the "Move!" indicator at the bottom of the screen is lit up.)

-Escape: open up the menu where you can do the audio calibration, and restart the map. At the moment,
the button R can be pressed to quick reset the room.

-F1 and F2: They control which room of the level you are at. F1 makes you go back and F2 makes you go
to the next room. These are developers tools just for you guys and us and will be removed in the future.

-F6 for testing purposes we have added a toggle that changes whether you can move every beat or only
on every other beat. We are also planning on implementing some sort of hazard that forces the player
to move on offbeats. Design is adjusted to accommodate movement every other beat, but we
are still considering maintaining every beat movement and making the game faster.

- X: This is the (counter)attack control. You can only counterattack an enemy if the player is being attack
by an enemy and is about to be hit.

- Z: This is the dash control. The player can move 2 tiles in the direction that the player is
facing, at the cost of being able to perform it in limited cases. The player can only dash when
they are standing adjacent to an attacked tile.

Limitations: Dashing and counterattacking cannot be carried out at the same time. The player must
choose an action based on the situation they are in.
There is a small pink exclamation mark near harmony that displays when you are able to dash or counter.

4. Goal

The goal of the game is to traverse to the end of the room defeating or avoiding enemies,
and reaching the goal tile, marked in purple. However, the player cannot advance to the next room
until they have collected all the music sheets within. This is indicated on the top left with
the left number being how much you have and the right being the amount you need.
Enemies will sometimes have music sheet and you have to defeat them to obtain them.
Stepping on the tile will send the player to the next room The final room
will not have any music sheets, but rather a key that the player collects to complete the level.

5. Level Design

Throughout the level, the player must correctly dodge and counter enemies in order to progress.
At the start of the level the player is REQUIRED to dash over a pit to progress.
These design elements will be taught to the player more extensively in the final version.

Here is how you deal with specific enemies:
-Heaters: Theses enemies expel spews of damage tiles in line and circle shapes. The player cannot
counter them, they must instead dash when they are within imminent danger.
-Books: Blue Books will fly around irregular while orange books will spiral towards the player
Audio cues will indicate their incoming attacks. They may be countered or dashed around.
-Bees: These chase after and swarm around Harmony. Since Harmony is afraid of bees she cannot move
when she is in proximity to them, but she can dash or counter by copying their rhythms. They come
in a variety of different patterns.

Players will also encounter pits which can only be dashed over and walls which cannot be traversed
through at all.


Anticipated feedback.

Level select is not finalized, we will change how the doors look to stand out more and make it
easier to see which door you have selected.

In the future, there will be a music sheet floating around the enemy to indicate that it has a music sheet.

We tried playing around with the jar professor White sent us, but we had some question about it before we
fully revamp our timings, so our timing logic is hardcoded.

There is a know issue with too many audio cues being played when you enter a new room after the previous room

