# Who's Bringing What? - technical walkthrough outline

This repository copy is a technical demonstration outline for the current design. It does not represent a completed recording, a working app demonstration, or a successful build.

## Open the actual assets

- [App flow](WhosBringingWhat_Flow.md)
- [Wireframe PNG](WhosBringingWhat_Wireframe.png)
- [Editable SVG](WhosBringingWhat_Wireframe.svg)
- [Sign-in behavior](SignIn_Flow.md)

## Explain the purpose

Describe an event whose participants share a list of needed items. Participants join the same event and claim what they will bring. The shared list should show each accepted claim and what is still needed.

## Walk through the nine numbered views

Start at Sign in (9), then Events (1). Show Create event (2) opening an empty Event items list (3). Show Add item (4), Claim item (5), and the updated state in view 6. Explain that view 6 reuses the item list rather than adding another navigation destination.

Show Invite code (7) and Join event (8). The six-character code must open the existing event after authentication and access checks. It must not create another event. Explain how a pending code survives a sign-in retry.

## Explain interrupted actions

Use the app-flow state table to cover invalid fields, malformed codes, failed writes, competing claims, and expired sessions. Distinguish a requested action from an accepted shared result. The UI must not claim a successful save or join when it failed.

## Show the Git evidence

Open the actual personal branch and commit history, then the files being described. Explain which design assets changed and why. Keep any claim about implementation or testing tied to evidence that exists.

## Describe the integration checks

Explain the future two-account walkthrough: create an event, add items, join by code from another account, claim an item, and compare both lists. Also cover competing claims and interrupted connections.

These are planned checks. Do not describe them as completed until they have been run on the connected app. State the actual local build status and remaining implementation work when presenting.
