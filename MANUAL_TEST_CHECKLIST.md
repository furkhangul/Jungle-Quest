# Orman Keşif Macerası / Jungle Quest — Manual Test Checklist

Use alongside `docs/architecture/manual-test-checklist.md` (app-wide) before
marking a Jungle Quest change complete. Test on a real smart whiteboard if
available; otherwise a landscape 1920×1080 / 3840×2160 emulator.

## Environment

- [ ] 1920×1080 landscape
- [ ] 3840×2160 landscape
- [ ] Large tablet landscape
- [ ] Small tablet landscape
- [ ] Largest device font size
- [ ] TalkBack enabled
- [ ] Physical mouse and stylus, if available
- [ ] App language switched to each of Turkish / English / Kiswahili / Arabic

---

## Catalog & Detail

- [ ] Game appears in the catalog for Preschool–Grade 2 (per selected grade), and does **not** appear for Grade 3+
- [ ] Catalog card shows the correct publish name per locale ("Orman Keşif Macerası" / "Jungle Quest" / "Safari ya Msituni" / "رحلة استكشاف الغابة") — never "Jungle Dash"
- [ ] Detail screen shows all 10 settings and their options
- [ ] Starting the game launches Jungle Quest, not a blank/crashed screen

## Tutorial / Countdown

- [ ] Tutorial shows on first launch of a session, with the 4 how-to-explore steps
- [ ] "Start Exploring" begins the 3-2-1 countdown, then play
- [ ] Countdown shows "Go!" (localized) at the end

## Core Loop — ChooseOne (CHOOSE_PATH / CHOOSE_IMAGE / MATCH_RESULT)

- [ ] Tapping the correct gate: green + check icon feedback, explorer animates forward, checkpoint advances, score/streak increase
- [ ] Tapping a wrong gate: red + cross icon feedback, explorer does **not** move, checkpoint stays the same, student can try again
- [ ] Second attempt on the same checkpoint after a wrong answer scores fewer points than a first-attempt correct answer (10 vs. 15)
- [ ] Preschool shape challenge (triangle) renders three distinct flat-color shapes, no photographic imagery

## Core Loop — ChooseMany (COLLECT_MATCHING_ITEMS)

- [ ] Selecting a correct option keeps it selected and does not yet resolve the checkpoint until all correct options are chosen
- [ ] Selecting any single wrong option immediately shows incorrect feedback, even if other selections were correct
- [ ] After a wrong ChooseMany attempt, all selections clear and the student can try again

## Core Loop — Sequence (FOLLOW_SEQUENCE)

- [ ] Tapping options out of order shows incorrect feedback as soon as the first mismatch happens, not only at the end
- [ ] Tapping the same option twice in a row does nothing on the second tap (edge case: double-select)
- [ ] A fully correct in-order sequence shows the 1/2/3/4 position badges matching tap order before feedback resolves

## Core Loop — FindMismatch

- [ ] Tapping the one option that doesn't belong to the group scores correct
- [ ] Tapping any other option scores incorrect and allows retry

## Hints

- [ ] Hint button appears only for ChooseOne/FindMismatch checkpoints when "Allow Hints" is on
- [ ] Requesting a hint disables one wrong option (grey, non-tappable) while leaving the correct option and at least one wrong option live
- [ ] Hint button does not appear for ChooseMany/Sequence checkpoints

## Accessibility / Static Mode

- [ ] "Trail Style" = Static Checkpoints: no explorer animation, checkpoint advances immediately on a correct answer, full session completable
- [ ] TalkBack reads each gate's content (e.g. "15"), not a position ("left gate")
- [ ] TalkBack announces "Correct!" / "Not quite — try again." on every answer
- [ ] Reduced motion (system-level, once wired) collapses transitions without breaking the flow
- [ ] Full session completable using tap only — no drag gesture required anywhere

## Arabic RTL

- [ ] Header, settings, tutorial, pause panel, result screen, and dialogs all mirror correctly under Arabic
- [ ] The jungle game field's gate order and explorer movement direction do **not** mirror under Arabic (always the same physical layout as English/Turkish)
- [ ] In 1v1, Explorer 1's panel stays on the same physical side under Arabic as it does under English

## 1v1

- [ ] Two independent checkpoint counters — Explorer 1 and Explorer 2 can be on different checkpoints at the same time
- [ ] Pause freezes both explorers simultaneously
- [ ] Winner is decided by: more correct → fewer wrong → more checkpoints completed → tie (never by speed alone) — verify with a deliberately slow-but-accurate player winning against a fast-but-wrong player
- [ ] When one explorer finishes all checkpoints before the other, they see a waiting state, not an error

## Pause / Exit / Restart

- [ ] Pause button freezes the timer, shows Resume/Restart/Exit options
- [ ] Exit shows a confirmation dialog; Cancel returns to the paused game; Exit confirms and returns to the catalog
- [ ] Restart begins a brand new session with the same settings, resetting all progress

## Timer

- [ ] With a time limit set, the countdown decrements every second and ends the session at 0 regardless of in-progress checkpoints
- [ ] With "No Limit", no timer is shown and the session only ends when checkpoints are exhausted

## Session Completion

- [ ] Result screen shows: checkpoints completed, correct answers, tries needed, accuracy %, best streak, score
- [ ] Solo: single summary card; 1v1: two summary cards plus a winner/draw announcement
- [ ] Accuracy below 70% shows a neutral practice-encouragement line — never a negative label
- [ ] "Play Again" restarts with the same settings; "Back to Games" exits to the catalog

## Edge Cases

- [ ] Double-tapping the same gate rapidly does not produce two evaluations
- [ ] Tapping during the feedback banner or explorer-traversal animation is ignored (input lock)
- [ ] Rotating/resizing the window mid-session does not lose game state
- [ ] Backgrounding and returning to the app mid-session does not crash or auto-advance the timer unexpectedly

## Build & Lint

- [ ] `./gradlew :games:jungle-quest:assembleDebug` — zero errors
- [ ] `./gradlew :games:jungle-quest:lint` — zero errors
- [ ] `./gradlew :app:lintDebug` — zero errors (checks cross-module resource/Hilt integration)
- [ ] `grep -rn "correctLane\|leftCorrect\|rightCorrect\|leftAnswer\|rightAnswer" src/main/java` — no matches
- [ ] No hardcoded Kotlin strings: `rg 'text\s*=\s*"[^"$]' --type kt` inside `games/jungle-quest` — no matches
