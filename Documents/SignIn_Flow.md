# Sign-in and event access

This addendum resolves the earlier open sign-in question in `WhosBringingWhat_Flow.md`. Users sign in before creating or joining an event. Screen numbers match the updated nine-screen wireframe; the earlier event screens retain their numbers.

## Entry and navigation

| Starting state | Action | Result |
| --- | --- | --- |
| Signed out | Open the app | Show Sign in (9). Do not expose event data. |
| Sign in (9) | Authentication succeeds | Open Events (1). If a Join event code was already entered, resume Join event (8). |
| Sign in (9) | Authentication fails or is cancelled | Remain signed out, retain any pending invite code, and offer Retry. |
| Events (1), signed in | Create event | Open Create event (2). |
| Events (1), signed in | Join event | Open Join event (8), then validate its code and membership before opening Event items (3). |
| Any protected action | Session expires | Return to Sign in (9), keep pending navigation, and recheck event access and current item state after signing in. |

## Claims and identity

The account shown on Claim item (5) comes from the signed-in user. A typed display name must not determine who owns a claim. The shared backend must associate the accepted claim with the authenticated account and reject a competing claim after the item has been taken.

## Implementation handoff

The sign-in provider and detailed authentication form still need to be selected as part of implementation. Screen 9 shows the entry point and expected success/failure behavior; it is not an implemented authentication screen.

Keep join retries idempotent. An invalid code, denied access, or failed connection must not create an event or duplicate membership. After signing back in, revalidate access instead of replaying a stale claim automatically.

## Acceptance walkthrough

1. Start signed out and confirm that event data is not displayed.
2. Sign in, create an event, add items, and copy its invite code.
3. Sign in as a different participant and join that same event with the code.
4. Claim an item and confirm that both participants see the same account as its owner.
5. Check cancelled/failed sign-in, an expired session, an invalid code, an existing membership, and competing claims.

These are planned checks. They have not been run against a working app.
