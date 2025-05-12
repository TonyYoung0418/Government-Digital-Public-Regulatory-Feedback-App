# [Group16]

## Team Meeting [5] - Week [10] - [25-04-2025] (13:00 - 18:00)
**Absent: none**
<br>
**Lead/scribe: Feiran Wu**

## Agreed Procedure
Stand up Procedure:
- Conduct a rapid code walkthrough to pinpoint areas that could benefit from refactoring, optimization, or enhanced readability.

- Hold a focused discussion on the bespoke feature set, consolidating outstanding tasks and clarifying requirements for incomplete modules.

- Compose an initial draft of the design/specification document, ensuring all agreed-upon functionality and decisions are captured.

- Assemble and organize the deliverables and presentation materials needed for Checkpoint 2, including progress summaries and demonstration artifacts.


## Agenda Items
| Number |                                                                                                                 Item |
|:-------|---------------------------------------------------------------------------------------------------------------------:|
| [1]    |                                                                                           [Refine the search parser] |
| [2]    |                                                                                            [Remove all unused files] |
| [3]    |                                              [Implement admin CRUD operations (add, delete, modify) for regulations] |
| [4]    |                                                                                  [Enhance the personal profile page] |
| [5]    |                                                                                     [Allow users to “like” feedback] |
| [6]    |                                                    [Enable users to control profile visibility via privacy settings] |
| [7]    |                                                                       [Support filtering when searching regulations] |

## Meeting Minutes
- [Summary of the progress reports, discussions, decisions, and matters to be confirmed from the meeting.]

### Report - Summary of progresses
- Data-Deletion:Users can delete their own feedback in the MyFeedback page, and admins can delete regulations from the admin interface.(Feiran Wu)

- Data-Profile:Each user has a dedicated profile page to update personal details (name, email, phone, bio), change their password, and 
upload a photo. They can also adjust privacy settings to control who sees each piece of information, giving them clear, centralized control over their account data.(Yijia Wang)

- Interact-Micro:Users can “like” feedback items, and their liked state is stored in memory so that it remains visible 
and consistent throughout the app session.(Zhihao Li)

- Privacy-Visibility:Users can click on the username shown on a feedback item to visit another user’s profile page. If a user has
set their profile to private, other users will be unable to view it.(Zhihao Li)

- Search-Filter: On the regulation search page, users can filter results by clicking on different categories and select multiple categories.(Chengxu Yang)

- Testing & Demonstration: Set up end‑to‑end demo using mock back‑end data and collected initial feedback from two 
internal testers confirming usability of privacy toggles and profile editor.(Yixiao Zhao)

### Discussions
- The grammar of the search parser.(Yijia Wang)

- The method for storing “likes” (heart clicks).(Zhihao Li)

- How to use the filter.(Chengxu Yang)

- Where deletion is applied.(Yixiao Zhao)

- Deleting redundant files.(Feiran Wu)

### Summary of decisions
- Developed a parser that recognizes fields such as ID and name.(Yijia Wang)

- Implemented storage of “likes” using bidirectional pointers.(Zhihao Li)

- Added category-based filtering for regulations; enabled deletion functionality for both feedback and regulations.(Yixiao Zhao)

- Removed previously redundant files.(Feiran Wu)

### Matters to be confirmed
- The parser is being used correctly.(Yixiao Zhao, finished in 2025-05-10)

- Validate UI with user testing group.(Feiran Wu, finished in 2025-05-10)

- Official LLM API endpoint and authentication mechanism.(Chengxu Yang, finished in 2025-05-09)

- Chat window UI design and message display format.(Yijia Wang, finished in 2025-05-12)

- Offline/timeout fallback and retry strategy for LLM calls.(Zhihao Li, finished in 2025-05-11)



## Action Items
| Task                                                                    | Assigned To  |   Due Date   |
|:------------------------------------------------------------------------|:------------:|:------------:|
| Completed user profile enhancements and enabled mutual profile viewing. |  Feiran Wu   | [05-05-2025] |
| Enhanced in-memory storage of “likes.”                                  |  Zhihao Li   | [05-05-2025] |
| Completed the regulation search filter.                                 | Chengxu Yang | [05-05-2025] |
| Removed redundant files and implemented delete functionality.           | Yixiao Zhao  | [05-05-2025] |
| Improved the search parser’s logic and code.                            |  Yijia Wang  | [05-05-2025] |



## Scribe Rotation
The following dictates who will scribe in this and the next meeting.
| Chengxu Yang |
| Yijia Wang |
| Yixiao Zhao |
| Zhihao Li |
| Feiran Wu |
| :---: |
