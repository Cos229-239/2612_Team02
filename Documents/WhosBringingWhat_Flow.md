# Who's Bringing What? — app flow

Prepared by Rakea Harrison · Team 02 · December 11, 2026

Updated December 12 after the team's task check-in and Johan's Firebase confirmation.

Draft for the team to review. This is the navigation plan and wireframe; the shared backend and app screens still need to be implemented.

![Eight sample screens showing the main application flow and invite-code joining](WhosBringingWhat_Wireframe.png)

[Editable SVG wireframe](WhosBringingWhat_Wireframe.svg)

## The idea

One person creates an event and adds what is needed. Everyone opens the same event, sees the list, and claims what they are bringing. The list shows who claimed each item and what is still needed.

For example, Game night needs pizza, drinks, and plates. Kea claims drinks. The list then shows “Drinks — claimed by Kea,” while pizza and plates are still needed.

## Navigation

The screen numbers match the wireframe.

| From | Action | Result |
| --- | --- | --- |
| 1. Events | Create event | Open 2. Create event. |
| 1. Events | Join event | Open 8. Join event. |
| 1. Events | Open an existing event | Open that event's item list (3). |
| 2. Create event | Enter a name and create | Create one event, then open its empty item list (3). |
| 2. Create event | Cancel or Back | Return to Events (1) without creating an event. |
| 3. Event items | Add item | Open Add item (4), keeping the current event selected. |
| 4. Add item | Save a valid item | Add it to the current event and return to its item list (3). |
| 4. Add item | Cancel or Back | Return to the same item list without adding anything. |
| 3. Event items | Claim an unclaimed item | Open Claim item (5) for that item. |
| 5. Claim item | Confirm a valid claim | Return to the same list after the shared claim is accepted. Screen 6 shows that resulting state. |
| 5. Claim item | Cancel or Back | Return to the same list without changing the item. |
| 3. Event items | Invite code | Open 7. Invite code for this event. |
| 7. Invite code | Copy code | Copy the existing six-character code; remain on this screen and confirm only if copying succeeds. |
| 7. Invite code | Back | Return to this event's item list (3). |
| 8. Join event | Submit a valid code | Ask the backend to validate the code and event access; open the existing event's item list (3) only after joining succeeds. |
| 8. Join event | Cancel or Back | Return to Events (1) without joining. |
| 3. Event items | Back | Return to Events (1). |

Screen 6 is an updated version of the item list, not an extra destination. The populated list in screen 3 represents several items already added; a newly created event starts with an empty list and an Add item button.

## Invite codes and joining

Johan's December 12 review replaces the proposed event link with a six-character invite code and adds the missing Join event wireframe. Screens 7 and 8 show that flow. `K7M2Q9` is sample data, not a working invite.

- The host opens Invite code from the event's item list and copies that event's code.
- Another participant chooses Join event from Events, enters the code, and joins the same shared event. Joining must not create a second event.
- Draft input rule: trim surrounding spaces, normalize letters to uppercase, and require six letters/digits before submitting. The backend still validates the actual code and access.
- A code identifies an event; the backend decides who may join it. Existing membership and retries should open the event without duplicate membership records.
- The sign-in route is still awaiting Johan's confirmation. Login must be reflected in the navigation once the team confirms whether sign-in comes before joining. The editable name in screen 5 is a display-name proposal, not proof of identity.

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
| Blank or malformed invite code | Keep the participant on Join event and ask for six letters/digits. |
| Invite code not found or access denied | Show a short error and retain the entered code; do not open an event or claim a successful join. |
| Joining is pending or connection fails | Disable repeated submission while pending; on failure offer Retry and do not create an event. |
| Already a member | Open the existing event without adding duplicate membership. |
| Copy fails | Do not show a copied confirmation; leave the code visible for manual copying. |

## Live syncing

Johan's December 10 feedback says this needs to do more than store a local database. The planned behavior is:

1. Each event and item has a shared ID, so participants open the same records.
2. Adding an item updates the shared event.
3. Claiming an item updates the shared record, including the person bringing it.
4. Other participants viewing that event receive the update.
5. The backend accepts only one claim for an unclaimed item. Two people pressing Claim at the same time must not produce two owners.
6. A failed write stays visibly unsuccessful. Retrying must not create duplicate items or duplicate events.

Johan proposed Firebase Authentication with Cloud Firestore on December 11 and confirmed on December 12 that he is taking the Firebase/Firestore setup, authentication, account login, live syncing, and database. No Firebase project, authentication flow, or live-sync implementation is configured in this documentation change. We still need to agree on the sign-in flow, event access, and connection behavior. Johan reviewed the wireframe and requested a six-character invite code and a Join event screen; those are now included. His plan is to have Firebase set up before the December 13 meeting, which is a planned handoff rather than a verified implementation. The sign-in route and authorization rules still need agreement; the invite code must be validated by the backend before access is granted.

## Team work

| Person | Confirmed work | Source |
| --- | --- | --- |
| Rakea Harrison | Coordinate the main flow; prepare this wireframe and navigation notes. | December 8 main-flow message and December 11 follow-up. |
| Johan RodasPiedrahtia | Project setup; Firebase/Firestore, authentication and login, live syncing, and database. | December 8 setup message and December 12 ownership confirmation. |
| Johnny Scott | Testing and demo. | Poll vote and December 11 confirmation in the team thread. |
| Bri Lloyd | Week 2 event setup wireframe review; Week 3 implementation ownership still needs confirmation. | Her December 6 Trello card and comment; no Week 3 task selected in the poll when reviewed. |

Screens and add/claim implementation still need clear owners. Johan confirmed the shared backend work on December 12, and Johnny confirmed testing/demo. The team has been asked to confirm the remaining parts and arrange a short check-in. Rakea's flow card is in Waiting for review, with acceptance criteria, a one-hour review/revision estimate, and a December 13 target. A confirmed role identifies the person taking the work; it does not mean the implementation is finished.

## Walkthrough for the team

Once the app work is connected, use two participants/devices to walk through this sequence:

1. Create Game night.
2. Add pizza, drinks, and plates.
3. Copy its six-character invite code, then use Join event as a second participant to open that same event.
4. Claim drinks as Kea.
5. Check that both participants see “Drinks — claimed by Kea” and two items still needed.
6. Try an invalid invite code, joining an event already joined, a competing claim, and a failed connection. Confirm that failures do not create events or duplicate memberships and that the list reports the actual shared state.

These are acceptance steps for future implementation. They have not been run against a working app; the current Android project is still the starter screen.

## References

- [Main-flow plan and ownership poll in the team Git thread](https://discord.com/channels/689561908574945375/1574478240070901823/1579951071109841091)
- [Johan's live-sync and wireframe feedback](https://discord.com/channels/689561908574945375/1574478243594240010/1580783833614254091)
- [Johan's Firebase proposal](https://discord.com/channels/689561908574945375/1574478243594240010/1581077955893928069)
- [Johan's invite-code and Join event feedback](https://discord.com/channels/689561908574945375/1574478243594240010/1581434369179127839)
- [Johan's Firebase ownership confirmation](https://discord.com/channels/689561908574945375/1574478243594240010/1581429510996500612)
- [Rakea's flow and wireframe review card](https://trello.com/c/FbLtTF2V)
- [Bri's Week 2 event setup wireframe card](https://trello.com/c/qi7Ns14w)
- [Johnny's testing/demo confirmation](https://discord.com/channels/689561908574945375/1574478243594240010/1581089955583623212)
- [December 12 flow review and task check-in](https://discord.com/channels/689561908574945375/1574478243594240010/1581404068394307624)
- [Week 2 pitch requirements](https://online.fullsail.edu/class_sections/238343/modules/1055800/activities/6019345): exploratory wireframes are allowed; Figma is preferred, and other clear sketches are acceptable.

The Week 1–3 assignment instructions, available rubrics, syllabus, and required Git guides were reviewed on December 11. Week 3 permits meaningful documentation commits on the personal branch. The wireframe remains a draft for team review, and the Android starter has not been built or launched locally. Course submissions are tracked in FSO. [Week 3 recording notes](Harrison_Rakea_Week03_Video_Notes.md) include the screen walkthrough and submission checks.
