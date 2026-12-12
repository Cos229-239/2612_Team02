# Who's Bringing What? — app flow

Prepared by Rakea Harrison · Team 02 · December 11, 2026

Updated December 12 after the team's task check-in.

Draft for the team to review. This is the navigation plan and wireframe; the shared backend and app screens still need to be implemented.

![Six sample screens showing the main application flow](WhosBringingWhat_Wireframe.png)

[Editable SVG wireframe](WhosBringingWhat_Wireframe.svg)

## The idea

One person creates an event and adds what is needed. Everyone opens the same event, sees the list, and claims what they are bringing. The list shows who claimed each item and what is still needed.

For example, Game night needs pizza, drinks, and plates. Kea claims drinks. The list then shows “Drinks — claimed by Kea,” while pizza and plates are still needed.

## Navigation

The screen numbers match the wireframe.

| From | Action | Result |
| --- | --- | --- |
| 1. Events | Create event | Open 2. Create event. |
| 1. Events | Open an existing event | Open that event's item list (3). |
| 2. Create event | Enter a name and create | Create one event, then open its empty item list (3). |
| 2. Create event | Cancel or Back | Return to Events (1) without creating an event. |
| 3. Event items | Add item | Open Add item (4), keeping the current event selected. |
| 4. Add item | Save a valid item | Add it to the current event and return to its item list (3). |
| 4. Add item | Cancel or Back | Return to the same item list without adding anything. |
| 3. Event items | Claim an unclaimed item | Open Claim item (5) for that item. |
| 5. Claim item | Confirm a valid claim | Return to the same list after the shared claim is accepted. Screen 6 shows that resulting state. |
| 5. Claim item | Cancel or Back | Return to the same list without changing the item. |
| 3. Event items | Share event | Proposed: share a link to this event so teammates can open the same list. |
| Event link | Open | Proposed: load the existing shared event and display its item list (3). |
| 3. Event items | Back | Return to Events (1). |

Screen 6 is an updated version of the item list, not an extra destination. The populated list in screen 3 represents several items already added; a newly created event starts with an empty list and an Add item button.

## States the first build needs

| Situation | What the user should see |
| --- | --- |
| No events | “No events yet” and Create event. |
| New event with no items | “Nothing on the list yet” and Add item. |
| Blank event or item name | A short field message; keep the entered values and stay on the form. |
| Invalid quantity | Ask for a whole number of at least 1. |
| Unclaimed item | “Still needed” and Claim. |
| Claimed item | “Claimed by [name]”; no second successful claim. |
| Saving a claim | Disable repeated confirmation and show that the claim is being saved. |
| Another person claims first | Show the current owner and return to the refreshed list. Do not overwrite the first accepted claim. |
| Shared update fails | Keep the item unchanged and offer Retry. Do not show a successful claim. |
| Connection drops | Make the disconnected/pending state visible so the user knows the list may be out of date. |
| Missing event link | Explain that the event could not be found and offer a return to Events. |

## Live syncing

Johan's December 10 feedback says this needs to do more than store a local database. The planned behavior is:

1. Each event and item has a shared ID, so participants open the same records.
2. Adding an item updates the shared event.
3. Claiming an item updates the shared record, including the person bringing it.
4. Other participants viewing that event receive the update.
5. The backend accepts only one claim for an unclaimed item. Two people pressing Claim at the same time must not produce two owners.
6. A failed write stays visibly unsuccessful. Retrying must not create duplicate items or duplicate events.

Johan proposed Firebase Authentication with Cloud Firestore on December 11. That is the current proposal; no Firebase project, authentication flow, or live-sync implementation is configured in this change. We still need to confirm sign-in, event access, the connection behavior, and who is building the sync layer. The name field and event link in the wireframe are proposals until those decisions are made. An event link identifies the event; the team must also decide how the backend authorizes access.

## Team work

| Person | Confirmed work | Source |
| --- | --- | --- |
| Rakea Harrison | Coordinate the main flow; prepare this wireframe and navigation notes. | December 8 main-flow message and December 11 follow-up. |
| Johan RodasPiedrahtia | Project setup. | December 8 message and setup poll vote. |
| Johnny Scott | Testing and demo. | Poll vote and December 11 confirmation in the team thread. |
| Bri Lloyd | Task ownership still needs confirmation. | No task selected in the poll when reviewed. |

Screens, add/claim implementation, and the shared backend still need clear owners. The December 12 team follow-up shares this PR, asks Johan to confirm whether he is taking the Firebase setup, asks Bri which remaining part she wants, and requests a time for a short check-in. A poll vote identifies a volunteer; it does not mean the task is finished.

## Walkthrough for the team

Once the app work is connected, use two participants/devices to walk through this sequence:

1. Create Game night.
2. Add pizza, drinks, and plates.
3. Open that same event as a second participant.
4. Claim drinks as Kea.
5. Check that both participants see “Drinks — claimed by Kea” and two items still needed.
6. Try a competing claim and a failed connection, then confirm the list reports the actual shared state.

These are acceptance steps for future implementation. They have not been run against a working app; the current Android project is still the starter screen.

## References

- [Main-flow plan and ownership poll in the team Git thread](https://discord.com/channels/689561908574945375/1574478240070901823/1579951071109841091)
- [Johan's live-sync and wireframe feedback](https://discord.com/channels/689561908574945375/1574478243594240010/1580783833614254091)
- [Johan's Firebase proposal](https://discord.com/channels/689561908574945375/1574478243594240010/1581077955893928069)
- [Johnny's testing/demo confirmation](https://discord.com/channels/689561908574945375/1574478243594240010/1581089955583623212)
- [December 12 flow review and task check-in](https://discord.com/channels/689561908574945375/1574478243594240010/1581404068394307624)
- [Week 2 pitch requirements](https://online.fullsail.edu/class_sections/238343/modules/1055800/activities/6019345): exploratory wireframes are allowed; Figma is preferred, and other clear sketches are acceptable.

The Week 1–3 assignment instructions, available rubrics, syllabus, and required Git guides were reviewed on December 11. Week 3 permits meaningful documentation commits on the personal branch. The wireframe remains a draft for team review, and the Android starter has not been built or launched locally. Course submissions are tracked in FSO. [Week 3 recording notes](Harrison_Rakea_Week03_Video_Notes.md) include the screen walkthrough and submission checks.
