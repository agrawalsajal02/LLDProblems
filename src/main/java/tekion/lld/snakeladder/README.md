# Snake and Ladder (Tekion)

## Problem
Board cells `1..boardSize`. Players baari baari dice roll karte hain.
- Snake head pe land -> tail pe jao. Ladder start pe land -> end pe jao
- Jumps chain ho sakte hain (ladder -> snake)
- Exactly final cell pe pahunchna = win. Roll board se bahar le jaaye to wahi raho
- `playTurn()` turn ka description string return karta hai

## Step 1: Clarifying questions
| Question | Assumption |
|---|---|
| Ladder se final cell pahunche to win? | Haan |
| Snake ka head final cell pe? | Error, warna game kabhi jeeta nahi ja sakta |
| `setDiceValues` se pehle roll? | Random dice 1..6 |
| Empty dice list? | Error |
| Invalid setup (board se bahar, ek cell se do jumps, loop)? | Error, silently ignore nahi |
| Same naam ke do players? | Error |
| Game ke beech mein join? | Allowed, turn order mein sabse last |
| Player ka start position snake/ladder wale cell pe? | Jump nahi hota, kyunki woh us cell pe "land" nahi hua |

## Step 2: Classes
| Class | Kaam |
|---|---|
| `SnakeAndLadderGame` | public API, turn order, winner |
| `Board` | size, jumps, setup validation |
| `Jump`, `JumpType` | snake ya ladder: `start -> end` |
| `Player` | naam aur position |
| `Dice` | `RandomDice`, `SequenceDice` |

## Step 3: Core ideas

### Storing the jumps
Snake aur ladder ka behaviour same hai: ek cell pe land karo, doosre pe jao. Isliye alag `Snake` aur `Ladder` class nahi, ek hi `Jump` + type.
`Map<start, Jump>` se lookup O(1).

`Snake = neeche wala jump, ladder = upar wala jump`

### Chained jumps
Ek `if` kaafi nahi, loop chahiye: jab tak current cell se jump hai, follow karo.
Khatra: ladder 3 -> 8 aur snake 8 -> 3 ho to infinite loop. Isliye `addJump` setup time pe hi loop reject karta hai. Phir `playTurn` ko kabhi check nahi karna padta.

Loop check simple hai: naye jump ke `end` se chain follow karo. Agar wapas `start` pe aa gaye to loop hai.

### Winner check kab?
Saare jumps ke **baad**. Tabhi ladder se final cell pe pahunchna bhi win count hota hai.

## Design patterns
| Pattern | Kahan | Kyun |
|---|---|---|
| Strategy | `Dice` | game ko nahi pata roll random hai ya fixed. Test deterministic ho jaate hain |
| Facade | `SnakeAndLadderGame` | caller ko ek hi class dikhti hai, baaki sab package-private |
| Static factory | `Jump.snake`, `Jump.ladder` | direction ka validation jump ke saath hi |

State pattern nahi lagaya: sirf "chal raha hai" aur "jeet gaya" hai, ek `winner` field kaafi hai.

## Complexity
J = chain mein jumps, P = players (max 4)
- `playTurn`: O(J)
- `addSnake`, `addLadder`: O(J)
- `getPlayerPosition`: O(P) scan. Players zyada hon to `Map<name, Player>`
- Space: O(jumps + players)

## Edge cases jo bolne chahiye
- Board se bahar wala roll bhi turn kha jaata hai, aur dice sequence aage badhta hai
- Win ke baad ya bina players ke `playTurn` dice roll nahi karta

## Likely follow-ups
- **Do dice?** Nayi `Dice` implementation jo dono ka sum de. Game ka code same
- **6 aane pe extra turn / teen 6 pe turn cancel?** Turn rule alag nikaalo (`TurnRule` strategy), jo decide kare ki next player kaun
- **Naya jump type (jaise "teleport")?** `JumpType` mein ek value
- **Win ke baad bhi khelte raho (2nd, 3rd rank)?** `winner` ki jagah `List<Player> rankings`, aur jeete hue players ka turn skip
- **Undo?** Har turn ka `(player, from, to)` stack mein rakho
- **Kai games ek saath?** Har game apna object hai, kuch shared nahi. Ek hi game pe kai threads hon to `playTurn` `synchronized`

## Run
Repo root se:
```bash
javac -d /tmp/snakeladder src/main/java/tekion/lld/snakeladder/*.java
```
```bash
java -cp /tmp/snakeladder tekion.lld.snakeladder.Main
```

## Interview line
`Snake aur ladder dono ek hi Jump hain. Loop setup pe reject hota hai, isliye chain follow karna hamesha safe hai. Winner saare jumps ke baad check hota hai.`
