# [Group16]

## Team Meeting [2] - Week [7] - [20-04-2025] (13:00 - 17:30)
**Absent: none**
<br>
**Lead/scribe: Yijia Wang**

## Agreed Procedure
Stand up Procedure:
- The team confirms the software development idea in more detail based on the potential ideas from GIT, discussions 
and results of the last group meeting. Planning the necessary functions of the software, target user groups, etc.

- Carry out functional division of labor and start building the project framework, basic functional programming 
and temporary data production.

- The team confirms the project progress and goals in next stage.

- The meeting facilitator records key issues and decisions, ensuring the meeting ends on time.

## Agenda Items
| Number   |                                                                                                 Item |
|:---------|-----------------------------------------------------------------------------------------------------:|
| [1]      |                  final confirmation on development idea and discuss front-end and back-end structure |
| [2]      |            Build the front-end and back-end project framework with necessary classes for the project |
| [3]      | Task division final call and start programming individually and collaboratively for 7 basic function |

## Meeting Minutes
- [Summary of the progress reports, discussions, decisions, and matters to be confirmed from the meeting.]

### Report - Summary of progresses
- The team made the final confirmation on development idea (Digital Public Feedback Portal).(Feiran Wu)

- The team discussed necessary functions for a Government Digital Public Feedback Portal and detailed project framework
on building these functions as well as the design pattern implementations, DataStructure using AVL tree and how exactly 
data can be acquired and read using Parsing.(Yijia Wang)

- The team confirmed project design principles, current stage target effect (7-basic functions), later stage conception   
and planned the target users with two operation visions (Government Admin and Advisors).(Chengxu Yang)

- The structure of front-end part and the back-end part in Android studio was discussed, improved and implemented 
by the team with several necessary classes and xml files for data construction.(Zhihao Li)

- Based on current project structure, the team confirmed the final task division on building 7 basic functions.(Yixiao Zhao)

- The team started programming officially with discussion, implementing 7 basic functions with data xml collaboratively 
and individually.(All)

- Future functional maturation including building more rational data set, fixing unexpected bugs, improving the design 
structure and collecting individual work after discussion.(All)

### Discussions
- Final confirmation on development idea.(Feiran Wu)

- Basic, essential features and functions a Digital Public Feedback Portal should be containing.(Zhihao Li)

- Operation modes for a Digital Public Feedback Portal and how should users access the app fluently.(Chengxu Yang)

- How to effectively design the project framework based on two operation modes individually.(Feiran Wu)

- How data can be stored, accessed and what kind of data should be stored for different operation users.(Yixiao Zhao)

- Detailed design of the back-end interfaces and data xml structure as well as data structure.(Zhihao Li)

- The UI/UX design requirements and feedback mechanisms for the end user with 7 basic functions.(Zhihao Li)

- Design patterns implementation into back-end interfaces and classes.(Yijia Wang)

- Standardised parsing procedures implementation for data reading process.(Yixiao Zhao)

- Detailed back-end to front-end code connecting implementation.(Chengxu Yang)

- Operational procedures and consistency during application of the app. (Yijia Wang)

- Target effect the team wish to present for check-point 1.(Chengxu Yang)

- How to integrate modules further for features to ensure overall code consistency and extensibility.(Feiran Wu)

### Summary of decisions
- The app will be designed as a Digital Public Feedback Portal with 2 operation mode (Government Admin and Advisors)
that would allow an Admin to read and collect feedback sent by advisors. The Admin can also publish any draft policies
and or unnecessary regulations which will then be visualised to advisors in the portal. As an advisor, they can write
feedback to any policies, regulations that hinder innovation anonymously or with logged in.(Feiran Wu)

- For the project framework, a Data package, a Search package, a Model package, a Util package and a View package 
will be created for Data accessing, Standardised parsing procedure, Data items collection, Data-structure (AVL-Tree) 
and front-end adaptor (Connecting front and end) purposes respectively.(Yijia Wang)

- The back-end will use the MVC architecture and apply the Singleton, Factory, and Observer design patterns to
implement the seven basic functions.(Zhihao Li)

- The data stored for an advisor in the system will contain an id, a name and category. For their feedback, it would be
stored with an advisor_id, a regulation_id and a feedback. ID is the key item when accessing them. Data is stored as an
XML file in local for now and all the data will be accessed using standardised parsing and searched by AVL-tree data 
structure in the back-end logic.(Yixiao Zhao)

- At stage 1 (Check-point 1), the target effect would be: User uses their username and password to login. For now, it 
will be tested using COMP6442 and COMP2100 with password 1234 to login and access data. User access feedback by search
ID or name for the result. Simple but unified UI/UX design is required. ps. This 'user' here in this stage is acting 
as Government Admin. Operation mode for Advisors will be designed in coming weeks.(Chengxu Yang)

### Matters to be confirmed
- Degree of appropriateness of Data needs to be confirmed. Is the data appropriate for advisors? Is it ok to ask them 
login with their real name, etc.(Yixiao Zhao, finished on 2025-04-25)

- Data access feasibility needs to be confirmed as well.(Feiran Wu, finished on 2025-04-25)

- Later design timeline and plan for subsequent integration testing needs to be confirmed.(Chengxu Yang, finished on 2025-04-25)

## Action Items
| Task                                                                                             | Assigned To  |   Due Date   |
|:-------------------------------------------------------------------------------------------------|:------------:|:------------:|
| Organising and implementing the project framework and building Data package for data-accessing.  |  Feiran Wu   | [20-04-2025] |
| Implementing FeedbackData for feedback items and DataViewActivity for front and back connecting. |  Zhihao Li   | [20-04-2025] |
| Implementing 'Login' stage and UserRepository as well as Data.xml construction.                  | Chengxu Yang | [20-04-2025] |
| Implementing DataRepository for standardised data Parsing procedure.                             | Yixiao Zhao  | [20-04-2025] |
| Record key issues and decisions. Implementing AVLTree and DataItem.                              |  Yijia Wang  | [20-04-2025] |


## Scribe Rotation
The following dictates who will scribe in this and the next meeting.
| Chengxu Yang |
| Yijia Wang |
| :---: |
| Yixiao Zhao |
| Zhihao Li |
| Feiran Wu |