# [G0 - Team Name] Report

The following is a report template to help your team successfully provide all the details necessary for your report in a structured and organised manner. Please give a straightforward and concise report that best demonstrates your project. Note that a good report will give a better impression of your project to the reviewers.

Note that you should have removed ALL TEMPLATE/INSTRUCTION textes in your submission (like the current sentence), otherwise it hampers the professionality in your documentation.

*Here are some tips to write a good report:*

* `Bullet points` are allowed and strongly encouraged for this report. Try to summarise and list the highlights of your project (rather than give long paragraphs).*

* *Try to create `diagrams` for parts that could greatly benefit from it.*

* *Try to make your report `well structured`, which is easier for the reviewers to capture the necessary information.*

*We give instructions enclosed in square brackets [...] and examples for each sections to demonstrate what are expected for your project report. Note that they only provide part of the skeleton and your description should be more content-rich. Quick references about markdown by [CommonMark](https://commonmark.org/help/)*

## Table of Contents

1. [Team Members and Roles](#team-members-and-roles)
2. [Summary of Individual Contributions](#summary-of-individual-contributions)
3. [Application Description](#application-description)
4. [Application UML](#application-uml)
5. [Application Design and Decisions](#application-design-and-decisions)
6. [Summary of Known Errors and Bugs](#summary-of-known-errors-and-bugs)
7. [Testing Summary](#testing-summary)
8. [Implemented Features](#implemented-features)
9. [Team Meetings](#team-meetings)
10. [Conflict Resolution Protocol](#conflict-resolution-protocol)

## Administrative

*Instruction: please place the CORRECT link to your firebase repository here (with comp21006442@gmail.com added as an Editor)*

- Firebase Repository Link: <insert-link-to-firebase-repository OR write "I do not use Firebase"> // TODO
   - Confirm: [X] I have already added comp21006442@gmail.com as a Editor to the Firebase project prior to due date.
- Two user accounts for markers' access are usable on the app's APK (do not change the username and password unless there are exceptional circumstances. Note that they are not real e-mail addresses in use):
   - Username: comp2100@anu.edu.au	Password: comp2100 [X] // TODO: check if done
   - Username: comp6442@anu.edu.au	Password: comp6442 [X] // TODO: check if done

## Team Members and Roles
The key area(s) of responsibilities for each member

| UID        |     Name      |        Role |
|:-----------|:-------------:|------------:|
| [u7896083] |  [Feiran Wu]  |    [Editor] |
| [u7952272] | [Yijia Wang]  |    [Editor] |
| [u8022117] | [Yixiao Zhao] |    [Editor] |
| [u7954427] | [ChenXu Yang] |    [Editor] |
| [u7985777] |  [Zhihao Li]  |    [Editor] |


## Summary of Individual Contributions

Specific details of individual contribution of each member to the project.

Each team member is responsible for writing **their own subsection**.

A generic summary will not be acceptable and may result in a significant lose of marks.

*[Summarise the contributions made by each member to the project, e.g. code implementation, code design, UI design, report writing, etc.]*

*[Code Implementation. Which features did you implement? Which classes or methods was each member involved in? Provide an approximate proportion in pecentage of the contribution of each member to the whole code implementation, e.g. 30%.]*

*you should ALSO provide links to the specified classes and/or functions* 
Note that the core criteria of contribution is based on `code contribution` (the technical developing of the App).

*Here is an example: (Note that you should remove the entire section (e.g. "others") if it is not applicable)*

1. **UID1, Name1**  I have 30% contribution, as follows: <br>
  - **Code Contribution in the final App**
    - Feature A1, A2, A3 - class Dummy: [Dummy.java](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java)
    - XYZ Design Pattern -  class AnotherClass: [functionOne()](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43), [function2()](the-URL)
    - ... (any other contribution in the code, including UI and data files) ... [Student class](../src/path/to/class/Student.java), ..., etc.*, [LanguageTranslator class](../src/path/to/class/LanguageTranslator.java): function1(), function2(), ... <br><br>

  - **Code and App Design** 
    - [What design patterns, data structures, did the involved member propose?]*
    - [UI Design. Specify what design did the involved member propose? What tools were used for the design?]* <br><br>

  - **Others**: (only if significant and significantly different from an "average contribution") 
    - [Report Writing?] [Slides preparation?]*
    - [You are welcome to provide anything that you consider as a contribution to the project or team.] e.g., APK, setups, firebase* <br><br>

2. **UID2, Name2**  I have xx% contribution, as follows: <br>
  - ...



## Application Description

*[What is your application, what does it do? Include photos or diagrams if necessary]*

*Here is a pet specific application example*

*PetBook is a social media application specifically targetting pet owners... it provides... certified practitioners, such as veterians are indicated by a label next to their profile...*

### Problem Statement

*[Problem statement that defines the purpose of your App]*


### Application Use Cases and/or Examples

*[Provide use cases and examples of people using your application. Who are the target users of your application? How do the users use your application?]*

*Here is a pet training application example*

*Molly wants to inquiry about her cat, McPurr's recent troublesome behaviour*
1. *Molly notices that McPurr has been hostile since...*
2. *She makes a post about... with the tag...*
3. *Lachlan, a vet, writes a reply to Molly's post...*
4. ...
5. *Molly gives Lachlan's reply a 'tick' response*

*Here is a map navigation application example*

*Targets Users: Drivers*

* *Users can use it to navigate in order to reach the destinations.*
* *Users can learn the traffic conditions*
* ...

*Target Users: Those who want to find some good restaurants*

* *Users can find nearby restaurants and the application can give recommendations*
* ...

*List all the use cases in text descriptions or create use case diagrams. Please refer to https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-use-case-diagram/ for use case diagram.*

<hr> 

### Application UML

![ClassDiagramExample](media/_examples/ClassDiagramExample.png) <br>
*[Replace the above with a class diagram. You can look at how we have linked an image here as an example of how you can do it too.]*

<hr>

## Code Design and Decisions

This is an important section of your report and should include all technical decisions made. Well-written justifications will increase your marks for both the report as well as for the relevant parts (e.g., data structure). This includes, for example,

- Details about the parser (describe the formal grammar and language used)

- Decisions made (e.g., explain why you chose one or another data structure, why you used a specific data model, etc.)

- Details about the design patterns used (where in the code, justification of the choice, etc)

*Please give clear and concise descriptions for each subsections of this part. It would be better to list all the concrete items for each subsection and give no more than `5` concise, crucial reasons of your design.

<hr>

### Data Structures

*[What data structures did your team utilise? Where and why?]*

Here is a partial (short) example for the subsection `Data Structures`:*

*I used the following data structures in my project:*

1. *LinkedList*
   * *Objective: used for storing xxxx for xxx feature.*
   * *Code Locations: defined in [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and [class AnotherClass, lines l1-l2](url); processed using [dataStructureHandlerMethod](url) and ...
   * *Reasons:*
      * *It is more efficient than Arraylist for insertion with a time complexity O(1)*
      * *We don't need to access the item by index for xxx feature because...*
      * For the (part), the data ... (characteristics) ...

2. ...

3. ...

<hr>

### Design Patterns
*[What design patterns did your team utilise? Where and why?]*

1. *xxx Pattern*
   * *Objective: used for storing xxxx for xxx feature.*
   * *Code Locations: defined in [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and [class AnotherClass, lines l1-l2](url); processed using [dataStructureHandlerMethod](url) and ...
   * *Reasons:*
      * ...

<hr>

### Parser

### <u>Grammar(s)</u>
*[How do you design the grammar? What are the advantages of your designs?]*
*If there are several grammars, list them all under this section and what they relate to.*

Production Rules:
```
    <Non-Terminal> ::= <some output>
    <Non-Terminal> ::= <some output>
```

### <u>Tokenizers and Parsers</u>

*[Where do you use tokenisers and parsers? How are they built? What are the advantages of the designs?]*

<hr>

### Others

*[What other design decisions have you made which you feel are relevant? Feel free to separate these into their own subheadings.]*

<br>
<hr>

## Implemented Features
*[What features have you implemented? where, how, and why?]* <br>
*List all features you have completed in their separate categories with their featureId. THe features must be one of the basic/custom features, or an approved feature from Voice Four Feature.*

### Basic Features
1. [LogIn]. Description of feature: Users can log in based on the user email and password already existing in the firebase database. The login will be verified and automatically redirected to the administrator end and the user end. (easy)
   * Code: [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
   * Description of your implementation: The login function is implemented in `LoginActivity` using two input fields for email and password, and a login button. When the button is clicked, `attemptLogin()` validates the inputs and calls `AuthService.login()` to perform authentication. If login is successful, user data (`userId`, `userName`, `isAdmin`) is saved in `SharedPreferences`, and the user is redirected to either the admin or user dashboard based on their role. Failed logins trigger an error message. The implementation ensures session persistence and separates UI, authentication, and navigation logic for clarity and maintainability.

2. [DataFiles]. Description  ... ... (...)
   * Code to the Data File [users_interaction.json](link-to-file), [search-queries.xml](link-to-file), ...
   * Link to the Firebase repo: ...

3. [LoadShowData]. Description  ... ... (...)
    * Code: [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
    * Description of your implementation: The login function is implemented in `LoginActivity` using two input fields for email and password, and a login button. When the button is clicked, `attemptLogin()` validates the inputs and calls `AuthService.login()` to perform authentication. If login is successful, user data (`userId`, `userName`, `isAdmin`) is saved in `SharedPreferences`, and the user is redirected to either the admin or user dashboard based on their role. Failed logins trigger an error message. The implementation ensures session persistence and separates UI, authentication, and navigation logic for clarity and maintainability.

4. [DataStream]. Description  ... ... (...)
    * Code: [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
    * Description of your implementation: The login function is implemented in `LoginActivity` using two input fields for email and password, and a login button. When the button is clicked, `attemptLogin()` validates the inputs and calls `AuthService.login()` to perform authentication. If login is successful, user data (`userId`, `userName`, `isAdmin`) is saved in `SharedPreferences`, and the user is redirected to either the admin or user dashboard based on their role. Failed logins trigger an error message. The implementation ensures session persistence and separates UI, authentication, and navigation logic for clarity and maintainability.

5. [Search]. Description  ... ... (...)
    * Code: [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
    * Description of your implementation: The login function is implemented in `LoginActivity` using two input fields for email and password, and a login button. When the button is clicked, `attemptLogin()` validates the inputs and calls `AuthService.login()` to perform authentication. If login is successful, user data (`userId`, `userName`, `isAdmin`) is saved in `SharedPreferences`, and the user is redirected to either the admin or user dashboard based on their role. Failed logins trigger an error message. The implementation ensures session persistence and separates UI, authentication, and navigation logic for clarity and maintainability.

6. [UXUI]. Description  ... ... (...)
    * Code: [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
    * Description of your implementation: The login function is implemented in `LoginActivity` using two input fields for email and password, and a login button. When the button is clicked, `attemptLogin()` validates the inputs and calls `AuthService.login()` to perform authentication. If login is successful, user data (`userId`, `userName`, `isAdmin`) is saved in `SharedPreferences`, and the user is redirected to either the admin or user dashboard based on their role. Failed logins trigger an error message. The implementation ensures session persistence and separates UI, authentication, and navigation logic for clarity and maintainability.

7. [UIFeedback]. Description  ... ... (...)
   * Code: [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
   * Description of your implementation: The login function is implemented in `LoginActivity` using two input fields for email and password, and a login button. When the button is clicked, `attemptLogin()` validates the inputs and calls `AuthService.login()` to perform authentication. If login is successful, user data (`userId`, `userName`, `isAdmin`) is saved in `SharedPreferences`, and the user is redirected to either the admin or user dashboard based on their role. Failed logins trigger an error message. The implementation ensures session persistence and separates UI, authentication, and navigation logic for clarity and maintainability.
   
   <br>

### Custom Features
Feature Category: Search-related features <br>
1. [Search-Filter]. The search interface allows users to filter regulations by typing keywords and selecting from six category chips (e.g., Health, Education, Work). Each chip corresponds to a regulation category, and multiple chips can be selected at once. When filters are applied, the app queries local data and dynamically updates the result list to match the search text and selected categories.(easy)
   * Code: [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
   * Description of your implementation: The regulation filtering feature is implemented in RegulationService using a local AVL tree synchronized with Firestore. When a user enters a keyword and selects one or more categories, the app calls RegulationService.searchRegulations(Set<Integer> categoryIds, String searchQuery). This method filters in-memory regulation data by matching both the selected category IDs and text input (applied to regulation name or ID). Filtered results are then displayed using RegulationAdapter, supporting fast, real-time updates without network calls.
   <br><br>

Feature Category: Greater Data Usage, Handling and Sophistication <br>
2. [Data-Profile]. Each user has a dedicated "My Profile" page displaying their name, ID, email, phone number, and introduction. Users can update selected fields (like phone and bio) through an edit interface. A system-generated profile picture is assigned based on the user ID and cannot be changed. The profile also includes a toggle to set visibility to public or private.(easy)
    * Code:
    * Description of your implementation: User profile data is managed through UserService, which provides getUserProfile(), findUserById(), and updateUser() to interact with Firestore. The Profile_activity loads profile data from Firestore and displays fields such as name, email, phone, and introduction. Editable fields can be changed through a dedicated edit interface and saved using updateUser(). Profile privacy is handled using setUserPrivacy(), which updates the profile_is_private field in Firestore. A system-generated avatar is mapped from user ID and shown in a fixed layout, ensuring it cannot be edited by users.

   <br><br>
3. [Data-Deletion] Deletion functionality is implemented for both admin and user roles. Admin users can delete regulations directly from the admin interface using AVL tree operations to maintain consistency. Regular users can delete their own feedback items from their profile or feedback list. (medium)
    * Code: 
    * Description of your implementation:Deletion is implemented via service-layer methods that update both local AVL trees and Firestore. In the admin panel, AdminService.deleteRegulation() is used to remove a regulation from both memory and persistent storage. In the user interface, feedback items can be deleted through FeedbackService.deleteFeedback(), which synchronizes deletions to Firestore and removes the entry from the local in-order list. This ensures that user and admin deletions are consistent and efficient across app sessions.
     <br><br>

Feature Category: User Interactivity <br>
4. [Interact-Micro] Users can like feedback and comments. The liked state and like count are stored in SharedPreferences, enabling real-time UI updates. However, since the data is only stored locally, likes are not preserved across sessions or different devices. (easy)
   * Code: 
   * Description of your implementation: The like system is implemented entirely client-side for both feedback and comment objects. In FeedbackAdapter, each item’s like state is stored using SharedPreferences with a key prefix system (liked_{id} and count_{id}). When a like button is tapped, the new state and count are saved locally and reflected immediately in the UI. The data is not uploaded to Firestore, so likes are reset on logout or reinstall. This design provides immediate responsiveness but intentionally limits persistence for simplicity.

    <br><br>

Feature Category: Privacy <br>
5. [Privacy-Visibility] Users can toggle their profile visibility using a switch on their profile page. If set to private, the user's feedback and comments become invisible to other users but remain accessible to admin users. Attempts to view private profiles redirect to a separate "Private Profile" screen.
   * Code: 
   * Description of your implementation: User privacy is toggled via a switch in Profile_activity, calling UserService.setUserPrivacy() to update a boolean field in Firestore. When another user attempts to view a profile, the app checks the isProfileIsPrivate flag via getUserProfile(). If the profile is private, the user is redirected to PrivateProfileActivity which displays a restricted access notice. Admins, however, can bypass this restriction via AdminService.getUserProfile() to ensure full moderation access. This logic maintains a balance between user control and administrative oversight.

     <br><br>
<hr>

### Surprise Feature

*Instructions:*
- If implemented, explain how your solution addresses the task (any detail requirements will be released with the surprise feature specifications).
- State that "Surprise feature is not implemented" otherwise.

<br> <hr>


## Testing Summary

*[What features have you tested? What is your testing coverage?]*
*Please provide details (see rubrics) including some screenshots of your testing summary, showing the achieved testing coverage. Feel free to provide further details on your tests.*

*Here is an example:*

1. Tests for Search
   - Code: [TokenizerTest Class, entire file](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java) for the [Tokenizer Class, entire file](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43)
   - *Number of test cases: ...*
   - *Code coverage: ...*
   - *Types of tests created and descriptions: ...*

2. xxx

...

<br> <hr>



## Summary of Known Errors and Bugs

*[Where are the known errors and bugs? What consequences might they lead to?]*
*List all the known errors and bugs here. If we find bugs/errors that your team does not know of, it shows that your testing is not thorough.*

*Here is an example:*

1. *Bug 1:*
    - *A space bar (' ') in the sign in email will crash the application.*
    - ...

2. *Bug 2:*
3. ...

<br> <hr>


## Team Management

### Meeting Minutes
* Link to the minutes of your meetings like above. There must be at least 4 team meetings.
  (each committed within 2 days after the meeting)
* Your meetings should also have a reasonable date spanning across Week 6 to 11.*


- *[Team Meeting 1](link_to_md_file.md)*
- ...
- ...
- [Team Meeting 4](link_to_md_file.md)
- ... (Add any descriptions if needed) ...

<hr>

### Conflict Resolution Protocol
*[Write a well defined protocol your team can use to handle conflicts. That is, if your group has problems, what is the procedure for reaching consensus or solving a problem?
(If you choose to make this an external document, link to it here)]*

*If your group has issues, how will your group reach consensus or solve the problem?*
*- e.g., if a member gets sick, what is the solution? Alternatively, what is your plan to mitigate the impact of unforeseen incidents for this 6-to-8-week project?*

This shall include an agreed procedure for situations including (but not limited to):
- A member is sick in the final week of the project.
- A member didn't complete the assigned task which should've been completed before the checkpoint, and the checkpoint is approaching.
- A member is unreachable (didn't respond messages in your agreed communication channels and emails in two days).
- The team have different understandings toward the requirement of the assignment.


