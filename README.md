# Damage Style Tracker (RuneLite Plugin)

Tracks incoming damage and `0` (blocked) hits sorted by attack style (**Melee**, **Ranged**, **Magic**, and **Other / Typeless**), displaying live percentages and tanking statistics in both a toggleable **In-Game Overlay** and a **RuneLite Side Panel**.

## Features

- **Draggable In-Game Overlay** *(toggleable in settings)*:
  - Dynamic width sizing so multi-thousand damage and block totals never collide or wrap.
  - Optional compact number formatting (`1.5k`) for long boss trips and raids.
  - Configurable display modes (`% + Damage + Blocks`, `% and Damage`, `% Only`, `Damage Only`).
  - `Shift + Right-Click` → **Pause / Resume** or **Reset** directly on the overlay.
- **RuneLite Sidebar Panel**:
  - **Pause / Resume** and **Reset** controls.
  - Toggleable primary percentage metric between **`% of Damage Taken`** and **`% of Attacks Rolled`** (with the secondary metric always visible on each style card).
  - In-place Swing updates that preserve your scroll position during multi-monster encounters.
  - **Per-Monster Breakdown** cards with **Right-Click → Remove Monster** or **Keep Only Monster** (great for clearing GWD killcount monsters before starting a boss trip).
- **Pre-Mapped OSRS Multi-Style Boss & Raid Profiles** *(plus general heuristic fallback)*:
  - **God Wars Dungeon**: General Graardor, K'ril Tsutsaroth, Commander Zilyana, Kree'arra, Nex, and all bodyguards/spiritual monsters.
  - **Raids**: Tombs of Amascut (Akkha, Ba-Ba, Kephri, Zebak, Wardens), Chambers of Xeric (Great Olm, Tekton, Vanguards, Vespula, Muttadiles, Vasa, Ice Demon, Shamans, Mystics), and Theatre of Blood (Maiden, Bloat, Nylocas, Sotetseg, Xarpus, Verzik).
  - **Slayer & Mid-Game Bosses**: Hespori, Dagannoth Kings & Spinolyps, Scurrius, Sarachnis, Royal Titans, Moons of Peril, Kalphite Queen, Cerberus, Alchemical Hydra, Araxxor, Grotesque Guardians, Demonic Gorillas, Tormented Demons, and Barrows.
  - **Solo & Endgame Bosses**: Zulrah, Vorkath, Phantom Muspah, Corporeal Beast, The Nightmare / Phosani's Nightmare, DT2 bosses (Leviathan, Vardorvis, Whisperer, Duke Sucellus), Crystalline & Corrupted Hunllef, Fight Caves (Jad), Inferno (Zuk & waves), and Fortis Colosseum (Sol Heredit, Manticore, waves).

## Running Locally in Developer Mode

```powershell
cd "c:\Users\tharris\Desktop\New folder"
$env:JAVA_HOME = "C:\Program Files\JetBrains\PyCharm 2023.2.3\jbr"
$env:GRADLE_USER_HOME = "c:\Users\tharris\Desktop\New folder\.gradle\user-home"
.\gradlew.bat run
```
