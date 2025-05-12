# [Group16]

## Team Meeting [4] - Week [9] - [28-04-2025] (13:00 - 18:00)
**Absent: none**
<br>
**Lead/scribe: Zhihao Li**

## Agreed Procedure
Stand up Procedure:
- Each team member briefly shares their progress and technical blockers.

- Discuss current technical challenges and identify concrete solutions.

- Define the development direction for the next stage and assign tasks accordingly.

- The meeting facilitator records key issues and decisions, ensuring the meeting ends on time.


## Agenda Items
| Number |                                                                      Item |
|:-------|--------------------------------------------------------------------------:|
| [1]    |                          [Review and confirm Firebase migration strategy] |
| [2]    |                [Discuss the method of Local data caching using AVL trees] |
| [3]    |                                   [Discuss UI design improvement details] |
| [4]    |                         [Conform the Login redesign and session handling] |
| [5]    | [Confirm the logic and specific method of View–Service–Repository wiring] |

## Meeting Minutes
- [Summary of the progress reports, discussions, decisions, and matters to be confirmed from the meeting.]

### Report - Summary of progresses
- Team reviewed limitations of XML-based local storage and agreed to migrate all core data types (account, regulation, feedback, etc.) to Firebase Firestore.(Chengxu Yang)

- Migrated all core data types (accounts, regulations, feedback, etc.) from XML-based storage to Firebase Firestore, setting up relevant collections.(Feiran Wu)

- Introduced AVL trees as in-memory caches to optimize ID-based lookups and reduce redundant database access.(Feiran Wu)

- Designed and implemented a generic DaoRepository to bridge Firestore with AVL tree caching.(Zhihao Li)

- Refactored AuthService to support asynchronous login using email/password, with role (user/admin) detection based on ID range.(Yixiao Zhao)

- Adopted a layered architecture (View → Service → Repository) to separate UI, logic, and data access concerns.(Yijia Wang)


### Discussions
- Whether to continue storing some rarely updated metadata (e.g., categories) locally vs fully in Firestore.(Zhihao Li)

- How to efficiently sync new feedback or comment data from Firebase in real time.(Yixiao Zhao)

- Options for passing user state between activities: Intent vs SharedPreferences.(Chengxu Yang)


### Summary of decisions
- All backend data now lives in Firestore; local XML files are deprecated.(Chengxu Yang)

- Frontend will retrieve and cache data into AVL trees via repository on app launch.(Feiran Wu)

- SharedPreferences will be used for passing arg, for example: through login state persistence and user ID tracking.(Yixiao Zhao)

- View-layer activities will access business logic strictly through Service classes.(Yijia Wang)


### Matters to be confirmed
- Whether to implement real-time Firestore listeners for updates.(Feiran Wu, finished in 2025-05-05)

- Final UI flow for admin vs user dashboards.(Yijia Wang, finished in 2025-05-05)

- Integration test timeline across all features before Week 11.(Chengxu Yang, finished in 2025-05-05)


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
| Chengxu Yang |
| Yijia Wang |
| Yixiao Zhao |
| Zhihao Li |
| :---: |
| Feiran Wu |