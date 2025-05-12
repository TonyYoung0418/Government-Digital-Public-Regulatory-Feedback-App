# [Group16]

## Team Meeting [3] - Week [8] - [25-04-2025] (13:00 - 18:00)
**Absent: none**
<br>
**Lead/scribe: Yixiao Zhao**

## Agreed Procedure
Stand up Procedure:
- Brief recap of last meeting’s action items and review of relevant Git issues or PRs to track progress and open 
questions.

- Discuss potential features from Git proposals, recent research, and previous meeting outcomes to finalize scope, user 
personas, and success criteria for each custom feature

- Define specific deliverables, priorities, and deadlines for the upcoming sprint and ensure everyone understands their
next steps.

- The meeting facilitator records key issues and decisions, ensuring the meeting ends on time.


## Agenda Items
| Number |                                                       Item |
|:-------|-----------------------------------------------------------:|
| [1]    |                  [Review and confirm custom feature scope] |
| [2]    |                            [Workflow redesign using Canva] |
| [3]    |                                 [UI/UX wireframe planning] |
| [4]    |                            [Frontend development progress] |
| [5]    |           [The organization and redesign of back-end data] |

## Meeting Minutes
- [Summary of the progress reports, discussions, decisions, and matters to be confirmed from the meeting.]

### Report - Summary of progresses
- Privacy-Visibility: Implemented front‑end toggle control and underlying permission flag in the user model and added 
unit and integration tests to verify data access flows in both public and private modes and completed API endpoint 
/settings/privacy to persist user preference.(Feiran Wu)

- Process-Permission: Designed and documented separate message queues and REST endpoints for government and advisor 
roles and implemented role-check middleware to enforce access rules and created sample messages to demonstrate 
end‑to‑end flow and conducted initial manual testing.(Feiran Wu)

- Data-Formats: Integrated Simple JSON and XML framework.(Zhihao Li)

- Data-Profile: Defined role‑based profile schema.(Zhihao Li)

- Search-Filter: Drafted filter criteria (date range, category, keyword) in a design doc.(Chengxu Yang)

- Canva Flowchart: Finalized a comprehensive flowchart in Canva showing feature integration points, user journeys, 
and data flows and exported assets for inclusion in project documentation.(Yixiao Zhao)

- User Dashboard: Completed scaffolding and styling for the dashboard container and integrated subcomponents for 
Profile, Feedback, Search, and Browse and wired up component communication.(Yijia Wang)

- Testing & Demonstration: Set up end‑to‑end demo using mock back‑end data and collected initial feedback from two 
internal testers confirming usability of privacy toggles and profile editor.(Yijia Wang)

### Discussions
- Clarified how each custom feature will interact with others.(Yijia Wang)

- Determined the minimum viable product requirements for frontend elements.(Chengxu Yang)

- Reconfirmed which roles (user vs. government) can access/edit specific data.(Zhihao Li)

- Discussed feedback mechanisms and potential implementation of filters.(Yixiao Zhao)

### Summary of decisions
- Proceed with mockup designs as created in Canva.(Yixiao Zhao)

- Finalize frontend structure for user-dashboard and subcomponents by next meeting.(Chengxu Yang)

- Continue testing integration with mock data for JSON/XML reading.(Yijia Wang)

- Focus next sprint on backend logic to support privacy and permission rules.(Feiran Wu)

### Matters to be confirmed
- Confirm model definitions and required API endpoints.(Zhihao Li, finished on 2025-05-02)

- Validate UI with user testing group.(Feiran Wu, finished on 2025-05-02)

- Confirm timeline for search-filter feature.(Chengxu Yang, finished on 2025-05-02)


## Action Items
| Task                                                                       | Assigned To  |   Due Date   |
|:---------------------------------------------------------------------------|:------------:|:------------:|
| Sort out the custom function diagrams and organize the back-end data.      |  Feiran Wu   | [25-04-2025] |
| Design the er diagram and organize the back-end data factory class.        |  Zhihao Li   | [25-04-2025] |
| Generate the user end and admin end Dashboards and related jump pages.     | Chengxu Yang | [25-04-2025] |
| Record key issues and decisions and implement feedback view and user data. | Yixiao Zhao  | [25-04-2025] |
| Implementing browse,profile,regulation pages and regulation data set.      |  Yijia Wang  | [25-04-2025] |



## Scribe Rotation
The following dictates who will scribe in this and the next meeting.
| Chengxu Yang |
| Yijia Wang |
| Yixiao Zhao |
| :---: |
| Zhihao Li |
| Feiran Wu |