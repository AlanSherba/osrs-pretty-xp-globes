# Pretty XP Globes

A sprite-based replacement for RuneLite's built-in XP Globes. When you gain XP, a
globe for that skill appears, its bar moves to your new progress towards the next
level, and then the globe fades out.

Hover over a globe to see your progress as a percentage instead of the skill icon, along with
a tooltip showing its level, XP, XP left, actions left, XP per hour and time left.

## Styles

The look of the globes can be changed with the Style setting. Each style is a constant in `GlobeStyle`,
with its own sprites. To add one:

1. Add its globe and pointer sprites to `src/main/resources/com/prettyxpglobes`. The globe should be
   square, with a round groove for the bar that is 3px wide. The pointer should be centered in its
   sprite, which is placed so that it ends 2px below the globe.
2. Add a constant to `GlobeStyle` with the sprites' measurements. It can also share another style's pointer.

It then shows up in the settings, and the tests check that its measurements match the sprites.

## Drawing order

1. The globe sprite, such as `globe_large.png`
2. The progress bar, drawn in code from one side of the pointer to the other
3. The pointer sprite, such as `pointer_large.png`
4. The skill icon, taken from RuneLite, or the percentage while hovering
