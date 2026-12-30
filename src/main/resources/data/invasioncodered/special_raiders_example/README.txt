Invasion Code Red - Special Raiders

This directory contains examples only. Files here are never loaded as raid definitions.
No special raider is enabled by default on a fresh installation.

How to enable an example:
1. Copy gashslit.json into ../specialraiders/ (not this example directory).
2. Edit the copied JSON to suit your modpack. Use a unique lowercase file name.
3. Restart the server or run /reload with operator permissions.
4. Check the server log for loading errors or missing required mods.

Configuration fields:
required_mods: Optional array of installed mod IDs. All listed mods must be loaded.
difficulty_multiplier: Probability multipliers by difficulty.
wave_multiplier: Probability multipliers by raid wave.
level_multiplier: Probability multipliers by raid omen level.
should_appear_only_once: Whether this definition can appear only once per raid.
pools: Groups of weighted entries; rolls controls the number of selections.
type: Registered entity ID, such as invasioncodered:gashslit.
weight: Positive relative selection weight within a pool.
count: Inclusive minimum and maximum spawn counts.
executed_commands: Commands executed for spawned entities; @s refers to the entity.

Use valid JSON without comments. Subdirectories under specialraiders are supported.
To disable a definition, move it outside specialraiders or rename it to end in .disabled,
then restart or run /reload. Changes affect future spawn selections.
If an earlier version generated specialraiders/gashslit.json containing minecraft:pig,
remove or disable that file if you do not want the pig to appear in raids.
Existing user files are never overwritten by example generation.
