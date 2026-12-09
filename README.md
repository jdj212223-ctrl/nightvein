# Nightvein

A vampire mod for **NeoForge 1.21.1**. It only takes one bite to the neck.

Third in the family with [liminal.](https://github.com/jdj212223-ctrl/voidclip) (VoidClip) and Chromeflesh. Works fine
without either; with them, it plugs in (see below).

## Becoming one

- A **vampire player** (press **V**) or a **Nightwalker** (a pale mob that walks at night and tries to get behind you)
  bites you **on the neck**: from behind, or aimed at your head. Anywhere else is just a bite.
- It isn't instant. You start **turning** (3 minutes by default, `turningSeconds` in the server config): thirst,
  sun sickness, red creeping into your vision, a heartbeat getting louder and faster.
- When it finishes, or if you die before it does, you wake up a vampire.

## The cure

- **Hawthorn Tincture** (glass bottle + sweet berries + golden carrot + sugar) stops the turning any time before it ends.
- **Sunlit Tincture** (hawthorn tincture + sunflower + golden apple + glowstone dust) cures a full vampire, but only
  if you drink it **standing in full sun**. Anywhere else it just burns. You lose every skill.

## Being one

- Blood replaces hunger. Bite things (V) to drink: villagers and players have the most, animals some, the undead and
  golems none. Sneak + glass bottle on a mob fills a **Bottle of Blood**.
- The sun burns, but you can survive it (a helmet helps). No blood means weak, slow, and slowly dying.
- Blood you drink earns **skill points**. Open the tree with **K**:

| Hunt | Night | Blood | Mind | Sun |
|---|---|---|---|---|
| Speed (3) | Night Eyes (1), N | Fangs (3): bite damage + life steal | Blood Sense (2), C: see heartbeats through walls | Sun Ward (3) |
| Dash (2), R | Bat Form (2), B: fly | Regeneration (3) | Hypnosis (2), X | |
| Mist Step (2), G: lv2 goes through walls | **Shadow Cloak (2), H**: unseen in the dark | **Blood Lance (2), Z**: throw your blood 24 blocks | **Dominate (2)**: hypnotised mobs become thralls | |

Each skill needs a level of the one above it. `/nightvein` (ops) has `infect`, `turn`, `cure`, `blood`, `points`,
`skill`, `maxskills`, `infamy`, `hunt`, `status`.

- **Shadow Cloak**: toggle it on and you're invisible whenever it's dark enough (lv2: even in dim light), and nothing can
  pick you out from more than 8 blocks off (lv2: 4, and things already chasing you lose you). Biting or hitting
  something shows you for 3 seconds. Costs a little blood while it's hiding you.
- **Blood Lance**: 2 blood for a 6-damage hit at 24 blocks (lv2: 10 damage, and some of it heals you).
- **Dominate**: with it, Hypnosis no longer freezes a mob. It takes the mob instead: for 30 seconds (lv2: 60, up to three
  at once) it follows you, won't touch you, and goes for whatever you hit or whatever hits you.

## The Hunt (0.2.0)

- Every bite earns **infamy**: a lot for villagers and players, a little for anything else. It wears off slowly, and
  the skill screen (K) shows how much you have.
- With enough of it (12 by default, `infamyForHunt`), some night a horn sounds and **Vampire Hunters** come over the
  horizon for you: 1 to 4 of them, more the worse your name is. A hunt spends most of your infamy and you get a day's
  grace before the next. Hunters left without a target at dawn melt away. `hunters = false` in the server config turns
  them off.
- Hunters carry crossbows with **hawthorn-tipped bolts** (more damage to vampires, and a hit leaves you briefly unable to
  heal, mist or fly), go after vampire players and Nightwalkers and ignore everyone else, and can't be hypnotised. They have blood.
  They sometimes drop a **Wooden Stake** or a Hawthorn Tincture.
- **Wooden Stake** (flint over two sticks, diagonally): a poor sword, but triple damage against vampires, and a staked
  vampire can't heal, mist or fly (and drops out of bat form) for 5 seconds.
- **Coffin** (dark oak planks, red wool, an iron nugget): two blocks long, like a bed. Only vampires can lie in it, and
  only by day; it sets your respawn point, the sun can't reach you in it, and sleeping through the day wakes everyone
  at dusk. Humans are told they aren't dead yet.
- **Hunter Captains** lead the hunt once your infamy reaches 30: tougher, armoured, hard to knock back, and they close in
  with a stake instead of a crossbow (double damage to vampires, and it pins you like any stake). They always drop the
  stake, sometimes a tincture.
- **Advancements**: a Nightvein tab appears once you've been bitten, from *Forever Night* to *Hunter Hunted* and *Elder*
  (every skill maxed).

## With Chromeflesh: Bloodrush

Vampire Speed + Chromeflesh speed implants (Leg Muscle, Cyberlegs, Cyberheart) = **Bloodrush** while sprinting:
the fastest thing in the game. Over 3x normal sprint with everything maxed. Cyberlegs also throw your dash 50% further
and halve its cooldown. **The catch: chrome drinks your blood.** Bloodrush burns a point every 2 seconds, and running dry
**crashes** you (slowness and nausea, Bloodrush off until you drink).

## With liminal. (VoidClip)

Go fast enough (a dash, or a Speed 3 / Bloodrush sprint) and you **tackle** whatever you run into. **Bacteria goes down
flat** for 5 seconds, can't grab anyone while it's down, and lets go of whoever it was holding. Dash while it's holding
you to shove it off. Backrooms things have no blood, and nothing behind their eyes to hypnotise. Blood Sense outlines
them grey, whatever they look like.

## Bloodlines (0.3.0)

- **Fledglings**: a villager that dies within 10 seconds of your bite to the neck gets back up as a Nightwalker that
  serves you. It follows you, fights whatever you fight or whatever hurts you, never turns on you or your thralls,
  and stays in peaceful. Sneak and use an empty hand on it to make it wait or follow. Up to 3 at once; making one is
  noticed (+5 infamy).
- **Feeding unseen**: a bite on someone asleep, hypnotised, or taken from inside the Shadow Cloak earns no infamy.
  The bite still pulls you out of the cloak, so it works once.

## Werewolves (0.4.0, Moonblood)

- **Werewolves** stalk forests and taiga at night, four times as often under a full moon. They
  have 40 health, leap at their prey, and heal unless they're burning. Fire hits them 1.5x harder. They hate the dead:
  they hunt Nightwalkers and vampires and hit them 1.5x harder.
- **The curse**: a werewolf's bite has a 1 in 4 chance to curse a living human. Vampires and anyone turning can't
  catch it, and a werewolf can't be turned. By day you are yourself.
- **Changing** (J): costs food, and you need at least 3 drumsticks. As a wolf you are faster, hit harder, have
  thicker hide, jump higher, take less fall damage, step up full blocks, see in the dark and heal while fed. Paws
  can't use items but can eat. If you get down to 1 drumstick, you change back.
  - **Leap** (R): throw yourself forward.
  - **Howl** (X): weakens and slows the monsters near you, gives you Strength, and rallies your tamed wolves.
- **The full moon** changes every werewolf at nightfall, fed or not, and doesn't let go until dawn.
- **Wolfsbane Tincture** (glass bottle, blue orchid, fermented spider eye, sugar) lifts the curse, except under a full moon.
- Hunters hunt you in wolf shape, and their bolts hurt you 1.5x as much. Vampires who drink a werewolf's blood are
  poisoned.
- Commands: `/nightvein lycan <players>` curses them; `/nightvein shape <players>` switches their shape.

## Building

```
./gradlew build
```

Runs the GameTests twice: alone, and beside VoidClip + Chromeflesh (their jars from `../voidclip/build/libs` and
`../chromeflesh/build/libs`, set in `gradle.properties`; skipped if missing). `./gradlew runClientCompat` plays with all three.

Assets are generated: `.venv/bin/python tools/gen_assets.py` (needs numpy + soundfile).

MIT, by jdj212223-ctrl.
