# Week 3 recording notes — Rakea Harrison

Prepared December 11 and updated December 12, 2026. Target: about 8–9 minutes; the required final length is **7–10 minutes**.

Record your laptop screen with your microphone on. Your camera is optional. Keep these notes open on your phone if that helps. Read the spoken paragraphs; the screen cues and timings are for you. Rehearse with a timer and explain the work in your own words. The timings are estimates, not a measured recording.

## Open before recording

- [Personal branch](https://github.com/Cos229-239/2612_Team02/tree/rakea-personal)
- [App flow and navigation notes](https://github.com/Cos229-239/2612_Team02/blob/rakea-personal/Documents/WhosBringingWhat_Flow.md)
- [Wireframe PNG](https://github.com/Cos229-239/2612_Team02/blob/rakea-personal/Documents/WhosBringingWhat_Wireframe.png)
- [Draft pull request](https://github.com/Cos229-239/2612_Team02/pull/2)
- Discord: 2612 PnP2/3 → general → Team 2 Online; git → Team 2 Online.
- GitHub Desktop: 2612_Team02 → rakea-personal → History. Fetch/pull first if updates are available.

## 0:00–1:00 · 1. Introduction and the app idea

**On screen:** Open the repository README, then the flow document.

Hi, I'm Rakea Harrison, and this is my Week 3 progress update for Team 02. Our project is called Who's Bringing What? It's an app for planning a group event and keeping track of what everyone is bringing.

For example, if we're having a game night, we might need pizza, drinks, and plates. Someone creates the event and adds those items. Other people open that same event and claim what they're bringing. The list should show who's bringing each item and what we still need.

My main contribution this week was coordinating the main flow and putting together the wireframe and navigation notes. I'm going to show that work, where it is in GitHub, what still needs to be built, and what we need to do next.

## 1:00–2:00 · 2. Team communication and ownership

**On screen:** Show the relevant Team 2 Online messages and the ownership poll. Keep unrelated conversations off screen.

We used Discord to talk about the project and decide how to split up the work. I posted the main idea and asked everyone to choose a part so we could get started without working on the same thing twice.

Johan set up the starter project and has now confirmed that he is taking Firebase and Firestore, including authentication, login, live syncing, and the database. Johnny confirmed testing and the demo. I took the main flow and navigation wireframe. Bri also has a Week 2 event setup wireframe review card. We still need to confirm who is building the screens and the add-and-claim logic.

Johan also shared feedback from the pitch review. The two main things were that we needed a wireframe showing the app from start to finish, and that the app needed live syncing beyond a local database. I replied to that feedback and followed up with the team about ownership. I also left a comment on the draft pull request so they could review the actual work.

## 2:00–3:00 · 3. Git work

**On screen:** Show rakea-personal and the History tab, or the GitHub commits page. Select the app-flow commit.

This is my personal branch, rakea-personal. My name has also been added to the team members in the README.

The meaningful work on my branch includes the app-flow document, the editable wireframe, and a PNG preview so the team can look at the design easily. The commit called Document event flow and navigation wireframe contains the main planning work. Another commit adds the reviewed PNG preview.

These files are pushed to GitHub, and I opened a draft pull request so the team can review them. The wireframe work is still on my personal branch. For this week's Git activity, the instructions allow meaningful documentation work and say to keep the work on our personal branches. I submitted my Week 3 Git Activity screenshot in FSO on December 12, and it is pending a grade. The shared Android project is still the starter screen. I tried the Gradle wrapper on my laptop, but Java is not installed or available on the path, so I haven't verified a local Android build yet.

## 3:00–5:00 · 4. Walk through the wireframe

**On screen:** Open the PNG. Point to each screen as you explain it. Pause briefly when moving between screens.

This is the six-screen wireframe. The first screen is the events screen. If there aren't any events yet, it gives the user a clear place to create one.

The second screen is where the user creates an event. They enter a name and create it. If they cancel or go back, they return to the events screen without creating anything.

The third screen shows the items for an event. In this example, it's game night, and the list includes pizza, drinks, and plates. A newly created event would start with an empty list. The filled-in example shows what it looks like after people have added items.

The fourth screen is for adding an item. The user enters the item and quantity, saves it, and returns to the same event list. Canceling should leave the list unchanged.

The fifth screen is for claiming an item. In this example, Kea is claiming drinks. The confirmation needs to be accepted before the app shows that item as claimed.

The sixth screen shows the updated list with drinks claimed by Kea. This isn't a separate destination the user needs to navigate to. It's the item list after the claim has been saved. I wanted that to be clear so the screens connect to one main flow instead of feeling like separate pages.

## 5:00–6:00 · 5. Decisions behind the flow

**On screen:** Switch to the navigation table and the states table in the flow document.

The flow document explains what happens when someone presses a button or goes back. That gives whoever builds the screens a reference for where each action should lead.

I also included situations that could interrupt the flow. A blank event or item name should keep the user on the form with a short message. A quantity needs to be a whole number of at least one. If a save fails, the app should keep the list unchanged and let the user retry.

Another situation is two people trying to claim the same item. We don't want both of them to see a successful claim. The shared record needs to accept one owner and show the other person the updated result. These are planned behaviors in the document. They haven't been tested in a working app yet.

## 6:00–7:10 · 6. Live syncing and testing

**On screen:** Show the Live syncing section and the future acceptance walkthrough.

Live syncing is one of the main things we still need to build. If one person adds or claims something, another person looking at that event needs to see the change.

Johan is handling Firebase Authentication and Cloud Firestore for that shared backend. We still need to agree on how people sign in and get access to the same event. The event link and name field in the wireframe are proposals until we settle those details. Johan said he has some live-sync notes, and I asked him to send them in Discord so I can update the flow. Live syncing hasn't been configured in my documentation change.

I wrote a walkthrough for testing once the app is connected. We would create game night, add the items, open the same event on another device, and claim drinks. Then we would check that both devices show the same owner and remaining items. We also need to check a competing claim and a failed connection. That will help us tell whether the shared behavior works instead of only checking one screen on one device.

## 7:10–8:20 · 7. Current status, blockers, and next steps

**On screen:** Return to the draft pull request, then show the team-work section.

Right now, the wireframe and navigation notes are ready for team review. I added my Trello card with the links, acceptance criteria, a review estimate, and a December 13 target. Johan has confirmed the Firebase work. The remaining blockers are assigning the screens and add-and-claim logic and getting the Android tools set up on my laptop.

My next steps are to get Johan's notes, revise the flow, get the starter project running locally, and work with the team to connect the screens and shared data. My Git Activity proof is submitted. I still need to finish the stand-up evidence and this recording for FSO. I have weekday posts for Monday, Tuesday, and Friday, plus a Saturday update. I haven't found my Wednesday and Thursday stand-ups, so I need to address those honestly rather than change the dates on new posts.

I don't want us to have a nice-looking list that only works for one person. The goal for the first build is a clear create-event, add-item, and claim-item flow that everyone in the event can use together.

That's my current Week 3 status. The planning files and commits show what I've completed, and the remaining work is turning that plan into a working app with confirmed task owners and live syncing.

## Before handing in

- Check that the screen and microphone were both recorded and that the final file is 7–10 minutes.
- Check the team thread for replies before recording. Update the ownership/blocker wording if someone has confirmed a task.
- Show the actual files and commits. Treat the wireframe as a plan; the Android screens and live syncing are not implemented in this documentation change.
- The Week 3 milestone and weekly participation pages describe an alternate video. Use the same progress topics, but verify the instructor's submission directions for both activities before marking either complete.
- The Week 3 pages list Sunday, December 13, 2026 at 11:59 PM EST. The general Participation & Late Work page also mentions a Thursday video deadline. This is conflicting wording; record as soon as possible and clarify the deadline with the instructor. No grade or late-work exception is assumed.
- **Already submitted:** Week 3 Git Activity proof, **Harrison_Rakea_GitActivity_W03.jpg**, on December 12 at 3:11 PM EST. FSO showed complete and pending a grade. Do not submit it again.
- Daily stand-up proof must show five actual weekday posts under your name, with dates. Upload screenshots to FSO as instructed. Missing days cannot be fixed by changing the dates on new posts.
- The daily stand-up page literally requests **LastName_FirstName_AgileBoard_W02.png** despite being a Week 3 activity. Upload copies using that requested base name are prepared; the stand-up submission is still incomplete.

## Course pages reviewed

- [Week 3 Daily Standups](https://online.fullsail.edu/class_sections/238343/modules/1055801/activities/6019351)
- [Week 3 Weekly Git Activity](https://online.fullsail.edu/class_sections/238343/modules/1055801/activities/6019352)
- [Milestone 03](https://online.fullsail.edu/class_sections/238343/modules/1055801/activities/6019353)
- [Week 3 Weekly Participation](https://online.fullsail.edu/class_sections/238343/modules/1055801/activities/6019354)
- [Participation & Late Work](https://online.fullsail.edu/class_sections/238343/modules/1055798/activities/6019341)

These notes are preparation for a recording, not a recording or a completed FSO submission.
