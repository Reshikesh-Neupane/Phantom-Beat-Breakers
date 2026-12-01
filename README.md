# Phantom Beat-Breakers
## Technical Prototype


This is a document explaining the controls and mechanics for this prototype. 


### Calibration Screen

The game begins with a screen to setup calibration. Start by pressing space, and then repeatedly press space to the sound cue that plays in 1 second intervals. The game reports an average latency value along with the standard deviation value from that session, and adjusts accordingly.
- If the average latency value (absolute) is under 50ms, and the standard deviation value is under 60ms, you're good to go on with the game.
- If the average latency value is above 50ms (absolute), the game will prompt you to try again. The next session, the game will apply that offset to its input window so that "late" hits from the last round are seen as perfect hits.
- If the standard deviation is above 60ms, the game will prompt you to try again because the dataset from last round is indecisive.

At the results screen, you can press enter to quit the calibration even if it isn't complete (as an attempt to save time).
### Game Screen
This is the game itself.
#### Controls
- Arrow Keys: These are your standard movement controls. Movement inputs will only be accepted during the correct input window (when the "Move!" indicator at the bottom of the screen is lit up.)

- X: This is the (counter)attack control. You can only counterattack an enemy if the player is within a 1-tile range of the enemy's attack.

- SPACE: This is the dash control. The player can move 2 tiles in the direction that the player is facing, at the cost of being able to perform it in limited cases. The player can only dash when they are standing adjacent to an attacked tile. There is also a 1.5 second cooldown for the dash.

Limitations: Dashing and counterattacking cannot be carried out at the same time. The player must choose an action based on the situation they are in.

#### Goal
The goal of the game is to traverse to the end of the room defeating or avoiding enemies, and reaching the goal tile, marked in purple. Stepping on the tile will send the player to the next level.
