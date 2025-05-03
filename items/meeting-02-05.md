# [Group16]

## Team Meeting [4] - Week [9] - [28-04-2025] (13:00 - 18:00)
**Absent: none**
<br>
**Lead/scribe: Zhihao Li**

## Agreed Procedure
Stand up Procedure:
- Each team member briefly shares their progress, technical blockers.

- Discuss potential features from Git proposals, recent research, and previous meeting outcomes to finalize scope, user
  personas, and success criteria for each custom feature

- Discuss the plan of next step and 

- The meeting facilitator records key issues and decisions, ensuring the meeting ends on time.


## Agenda Items
| Number |                                                                       Item |
|:-------|---------------------------------------------------------------------------:|
| [1]    |                           [Review and confirm Firebase migration strategy] |
| [2]    |                 [Discuss the method of Local data caching using AVL trees] |
| [3]    |                                    [Discuss UI design improvement details] |
| [4]    |                                      [Login redesign and session handling] |
| [5]    |  [Confirm the logic and specific method of View–Service–Repository wiring] |

## Meeting Minutes
- [Summary of the progress reports, discussions, decisions, and matters to be confirmed from the meeting.]

### Report - Summary of progresses
- Privacy-Visibility: Implemented front‑end toggle control and underlying permission flag in the user model and added
  unit and integration tests to verify data access flows in both public and private modes and completed API endpoint
  /settings/privacy to persist user preference.

- Process-Permission: Designed and documented separate message queues and REST endpoints for government and advisor
  roles and implemented role-check middleware to enforce access rules and created sample messages to demonstrate
  end‑to‑end flow and conducted initial manual testing.

- Data-Formats: Integrated Simple JON and XML framework.

- Data-Profile: Defined role‑based profile schema.

- Search-Filter: Drafted filter criteria (date range, category, keyword) in a design doc.

- Canva Flowchart: Finalized a comprehensive flowchart in Canva showing feature integration points, user journeys,
  and data flows and exported assets for inclusion in project documentation.

- User Dashboard: Completed scaffolding and styling for the dashboard container and integrated subcomponents for
  Profile, Feedback, Search, and Browse and wired up component communication via RxJS observables and verified dynamic
  data updates in the UI.

- Testing & Demonstration: Set up end‑to‑end demo using mock back‑end data and collected initial feedback from two
  internal testers confirming usability of privacy toggles and profile editor.

### Discussions
- Whether to continue storing some rarely updated metadata (e.g., categories) locally vs fully in Firestore.

- How to efficiently sync new feedback or comment data from Firebase in real time.

- Options for passing user state between activities: Intent vs SharedPreferences.


### Summary of decisions
- All backend data now lives in Firestore; local XML files are deprecated.

- Frontend will retrieve and cache data into AVL trees via repository on app launch.

- SharedPreferences will be used for passing arg, for example: through login state persistence and user ID tracking.

- View-layer activities will access business logic strictly through Service classes.


### Matters to be confirmed
- Whether to implement real-time Firestore listeners for updates.

- Final UI flow for admin vs user dashboards.

- Integration test timeline across all features before Week 11.


## Action Items
| Task                                                                                | Assigned To  |   Due Date   |
|:------------------------------------------------------------------------------------|:------------:|:------------:|
| Firebase design & upload, use AVL trees to catch local data.                        |  Feiran Wu   | [02-05-2025] |
| Complete most of Service and repository layer logic.                                |  Zhihao Li   | [02-05-2025] |
| Implement SharedPreferences in view layer, most of view-service layer connection.   | Chengxu Yang | [02-05-2025] |
| AVL Tree modification and complete Regulation detail page, Feedback detail page.    | Yixiao Zhao  | [02-05-2025] |
| Complete the user search function for admin account, view-service layer connection. |  Yijia Wang  | [02-05-2025] |



## Scribe Rotation
The following dictates who will scribe in this and the next meeting.
| Chengxu Yang|
| Yijia Wang|
| Yixiao Zhao |
| Zhihao Li |
| :---: |
| Feiran Wu |