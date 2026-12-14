# Team Contract

**Team:** Nick Vatev, Ali Ismail, Vedant Kansara

> **Status: DRAFT for sign-off.** The answers below were drafted from how we actually worked on the project (issues, feature branches, reviewed pull requests, group chat). Each member should read them, suggest changes if needed, and then sign below.

**Your team is free to revise this contract as your team wishes; we have scaffolded it with a recommended structure similar to the provided sample on Quercus.**

After you reflect on past teamwork experiences and brainstorm a list of actions required for a positive teamwork experience, answer these questions. 

Once you have all agreed on the contents of the team contract, make a PR to merge your team contract into the main branch of your team's repo on GitHub.

**Please remember to remove any of the initial instruction text when your team finalizes your team contract; it should resemble the provided sample once complete, but with details specific to the expectations and norms agreed to by your entire team.**

---
## Purpose of this Contract

This contract sets out shared expectations and commitments for how our team will collaborate during the course. It is designed to promote accountability, professionalism, and mutual support as we complete individual preparation, readiness assurance tests, in-class activities, and our course project.

---
## Team Norms and Expectations

### Communication

* Which platform will you use for communication outside of class, when required for work on your course project? (Examples: Text message, Discord, WeChat, etc.)
    - **Team answer:** We use our team group chat for day-to-day communication. Work itself is tracked on GitHub: one issue per use case, and discussion of code happens in the pull request.

* Each teammate agrees to respond to messages in at most how long? 1 day? 2 days? Some other amount of time? 
    - **Team answer:** Within 1 day (24 hours). Closer to a deadline or the presentation, we check the group chat at least once a day and reply as soon as we can.

* What things should a teammate notify you about? (Examples: if they think they won't be able to meet a deadline, if they have to miss lecture, etc.)
    - **Team answer:** If you think you will miss a deadline or can't finish your use case, if you are stuck on something that blocks others (for example a change to the shared entities, `FileRecipeDataAccessObject` or `AppBuilder`), when you open a pull request that needs a review, and if you will miss a team meeting or lecture where we planned to work together.

* Respectful and inclusive behaviour are necessary for smooth and productive communication. What are some respectful and inclusive behaviours you expect when communicating with each other during lectures, labs, or outside of class? (Examples: Actively listening to each team members ideas, giving everyone a chance to meaningfully contribute, etc.)
    - **Team answer:** Listen to each other's ideas before deciding, give everyone a chance to speak, and give code review comments about the code, not the person. Ask questions instead of assuming, and give credit for each other's work.

---

### [Other Categories of norms and expectations go here]

* Based on your previous teamwork experiences, what other behaviours do you agree upon as a team?
    - **Team answer:** Each member owns their use case and presents it: Nick = Add Recipe, Ali = Search Recipes + Discover Recipes + the shared project base + the UI theme, Vedant = Categorize Recipes. Every use case has its own GitHub issue and its own feature branch (e.g. `feature/add-recipe`). Nobody commits directly to `main`: every change goes through a pull request that a teammate reviews before it is merged. Before opening a PR, run `mvn verify` and make sure the tests and Checkstyle pass.
    - some examples of possible additional team norms and expectations are included in the sample team contract in case your team needs some help getting ideas for what else you want to include.

---

## Decision Making

* How will decisions about your team project be made? (Examples: By majority vote, by unanimous vote, etc.)
    - **Team answer:** Each member decides the details of their own use case. Decisions that affect everyone (shared entities, data access, the app shell, the UI theme, what goes in the presentation) are discussed in the group chat or a meeting and made by consensus, falling back to a majority vote if we can't agree.

---
## Conflict resolution

* How will your team resolve conflicts? (Example: by listening to each other's side of the issue and attempting to reach a compromise. By consulting a TA or instructor as a team, if a resolution has not yet been reached.)
    - **Team answer:** We first talk it through in the group chat or in person, listen to each side and try to reach a compromise. For a code disagreement, the pull request discussion is where we settle it. If we still can't resolve it, we ask our TA or the instructor together as a team.

---

## Accountability

* Reliability and accountability are also important aspects of teamwork. What are the responsibilities of each team member? (Example: completing their share of the work in a timely manner, seeking assistance from teammates/TAs/instructors when required, etc.)
    - **Team answer:** Finish your own use case (code, tests and its part of the README) on time and present it. Review teammates' pull requests promptly. Keep the shared code working: don't merge anything that breaks `mvn verify`. Ask teammates, the TA or the instructor for help early when stuck.

---

---

By signing below, we acknowledge that we have read, discussed, and agreed to these terms. We understand that this contract is binding for the duration of the course and may be revised with the agreement of all team members.

Signed: Nick Vatev ____________   Ali Ismail ____________   Vedant Kansara ____________
