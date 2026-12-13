# Who's Bringing What? - app flow

This design covers signing in, creating or joining a shared event, adding items, and claiming what to bring. It is ready for implementation review. The wireframes describe planned behavior; they do not demonstrate a working Android build or configured live syncing.

![Nine sample screens showing sign-in, event navigation, invite-code joining, and item claims](WhosBringingWhat_Wireframe.png)

[Editable SVG](WhosBringingWhat_Wireframe.svg) | [Sign-in behavior](SignIn_Flow.md)

## Screen map

Start at **9. Sign in** when signed out. A valid session opens **1. Events**. The original screen numbers remain unchanged so existing review references still match.

| Screen | Purpose |
| --- | --- |
| 1. Events | Create an event, join with a code, or open an existing event. |
| 2. Create event | Enter the event name and optional date. |
| 3. Event items | View the shared list, add an item, claim an unclaimed item, or open the invite code. |
| 4. Add item | Enter an item name and whole-number quantity. |
| 5. Claim item | Confirm the selected item using the signed-in account's identity. |
| 6. Shared event result | The updated state of screen 3 after an accepted claim; not a separate destination. |
| 7. Invite code | View and copy this event's six-character invite code. |
| 8. Join event | Enter a code and open the existing event after access is validated. |
| 9. Sign in | Authenticate before creating, joining, or accessing an event. |

## Navigation

| From | Action | Result |
| --- | --- | --- |
| App entry or a protected action | No valid session | Open Sign in (9); do not expose protected event data. |
| Sign in (9) | Authentication succeeds | Open Events (1), or resume Join event (8) if a code is pending. |
| Sign in (9) | Authentication fails or is cancelled | Stay signed out, retain the pending code, and offer retry. |
| Events (1) | Create event | Open Create event (2). |
| Events (1) | Join event | Open Join event (8). |
| Events (1) | Open an existing event | Open that event's item list (3). |
| Create event (2) | Save a valid name | Create one event and open its empty item list (3). |
| Create event (2) | Cancel or Back | Return to Events (1) without creating anything. |
| Event items (3) | Add item | Open Add item (4), retaining the current event. |
| Add item (4) | Save valid input | Add the item to this event and return to its list (3) after the write is accepted. |
| Add item (4) | Cancel or Back | Return to the same list without adding anything. |
| Event items (3) | Claim an unclaimed item | Open Claim item (5) for the selected item. |
| Claim item (5) | Confirm | Associate the claim with the signed-in account; return to the list after the shared backend accepts it. Screen 6 illustrates this result. |
| Claim item (5) | Cancel or Back | Return to the same list without changing the item. |
| Event items (3) | Invite code | Open Invite code (7) for this event. |
| Invite code (7) | Copy | Copy the existing code, remain here, and confirm only if copying succeeds. |
| Invite code (7) | Back | Return to the same item list (3). |
| Join event (8) | Submit a valid code | Validate the code and event access, then open the existing event's list (3). Never create another event. |
| Join event (8) | Cancel or Back | Return to Events (1) without joining. |
| Event items (3) | Back | Return to Events (1). |

A newly created event starts empty. The populated list in the wireframe shows the later state after items have been added.

## Authentication and invitation behavior

- Sign in before creating or joining an event. Authentication provider and form details belong to the authentication implementation; the entry screen is deliberately provider-neutral.
- A pending invite code must survive a failed or cancelled sign-in. Resume joining only after authentication succeeds and access is checked again.
- Claims use the authenticated account's stable identity. A display name is a label, not proof of ownership.
- If a session expires, return to sign-in, retain pending navigation, and revalidate event access and item state before continuing.
- An invite code identifies an existing event. The shared backend must validate both the code and the participant's access before returning event data.
- Draft code input rule: trim surrounding spaces, normalize letters to uppercase, and require six letters/digits before submission. The backend still validates the actual code.
- `K7M2Q9` in the artwork is sample data, not a working invitation.
- Rejoining an event or retrying a successful join must not create duplicate membership.

## Empty, loading, and error states

| Situation | Required behavior |
| --- | --- |
| No events | Show "No events yet" with Create event and Join event actions. |
| No items | Show "Nothing on the list yet" with Add item. |
| Blank event or item name | Show a short field message; retain the entered values. |
| Invalid quantity | Require a whole number of at least 1. |
| Unclaimed item | Show "Still needed" and Claim. |
| Claimed item | Show "Claimed by [name]" and do not accept a second owner. |
| Write pending | Show saving and prevent repeated confirmation. |
| Another participant claims first | Show the accepted owner and refresh the list without overwriting that claim. |
| Write fails | Retain the input, keep the shared state unchanged, and offer retry without showing success. |
| Connection drops | Show disconnected or pending status so the list is not presented as fully current. |
| Blank or malformed code | Stay on Join event and ask for six letters/digits. |
| Code not found or access denied | Retain the code and show a short error without opening an event. |
| Join pending | Prevent repeated submission. A failure must not create a new event. |
| Already a member | Open the existing event without duplicate membership. |
| Copy fails | Leave the code visible for manual copying and do not claim it was copied. |

## Shared data behavior

Each event and item needs a shared identifier so participants work with the same records. Adding or claiming an item must update that event's shared state, and other participants viewing it must receive the change.

For the first build, a claim assigns one item entry to one account. The backend must accept only one owner when two participants try to claim the same item. The UI must not report success before that shared write is accepted. Retries must not create duplicate events, items, or memberships.

The design does not choose Firebase rules, collection names, implementation class names, or authentication methods. Agree on those interfaces with the shared backend before connecting the screen actions. Authentication, authorization, and live syncing are not implemented by these documentation files.

## Future acceptance walkthrough

These checks are for the connected implementation and have **not** been run against a working app.

1. Sign in as participant A, create Game night, and confirm its list starts empty.
2. Add pizza, drinks, and plates. Confirm each appears once.
3. Copy the invite code. Sign in as participant B and join that same event.
4. Claim drinks as participant A. Confirm both devices show the same owner and two entries still needed.
5. Try claiming the same item from both accounts. Confirm only one claim is accepted and both lists agree.
6. Try blank fields, an invalid quantity, an invalid code, and rejoining an event already joined.
7. Interrupt the connection during saving or joining. Confirm the UI reports pending/failure accurately and retry does not duplicate data.
8. Cancel or fail sign-in with an invite code pending, then sign in successfully and resume joining.
9. Expire a session during a protected action and confirm access and item state are rechecked after sign-in.

## Handoff

Use the PNG for the screen overview, the SVG for edits, and the navigation and state tables above for behavior. Screen 6 reuses the item-list UI. Keep the current event and pending code through the relevant routes. Review the planned acceptance walkthrough when the screens and shared backend are connected.

The implementation and local build/runtime verification remain separate from this completed design handoff.
