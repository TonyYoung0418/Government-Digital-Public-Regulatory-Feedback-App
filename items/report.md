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


**Digital Public Regulation Feedback Portal** is an Android application designed to provide a transparent, interactive platform for public feedback on government regulations. Citizens can browse, comment, and discuss regulations, while maintaining control over their privacy. Administrators are granted tools to manage regulations and respond to feedback effectively.

Upon launch, users are presented with a **login screen** where they authenticate using their email and password. All account data is stored in Firebase Firestore.

- If the user ID falls within the normal user range (10010–19999), the app directs them to the **User Interface**.
- If the account is within the admin range (10000–10009), they are taken to the **Admin Interface**.

###  User Interface Features

Once logged in as a user, the interface contains four primary modules:

1. **My Profile**  
   Displays user information including an auto-generated avatar, username, phone number, email, password, introduction, and a privacy toggle. Users can edit all fields except the avatar. Changes are synced to Firebase in real-time.

2. **My Feedback**  
   Shows all feedback previously submitted by the user. Users can edit or delete any of their feedback entries.

3. **Browse All Regulations**  
   Regulations are categorized into six predefined groups (e.g., Health, Education, Work). Users can view details, post feedback, and comment under each regulation.

4. **Search Regulations**  
   Users can search regulations using keywords and filter results by category. They can also post feedback and comments from the search results.

In feedback and comment sections, the author's username is shown. Tapping on it leads to their profile page unless the profile is set to private, in which case the access is denied.

---

##  Problem Statement

Current methods for collecting public feedback on regulations often suffer from high access barriers, limited interactivity, and lack of transparency. There is no unified, accessible platform for citizens to participate in policy discussions, especially concerning local or community regulations.

**This app aims to:**
- Create a transparent bridge between government and citizens;
- Support privacy-aware, authenticated feedback and commenting;
- Provide administrators with tools to review and respond to public input;
- Encourage higher engagement in community-level policy-making.

---

##  Use Cases & Examples

###  Target Users

- **General Public**: Citizens interested in browsing and responding to social, legal, and community regulations.
- **Administrators**: Government staff responsible for reviewing feedback, managing regulations, and communicating with users.

---

###  General User Examples

**Example 1: Ms. Chen wants to provide feedback on a recent health policy.**
- She logs in with her email;
- Browses the “Health” category and opens a regulation;
- Submits her feedback using the provided form;
- She can later edit or delete it in **My Feedback**;
- Other users can like or comment on her feedback.

**Example 2: Mr. Wang sees an interesting comment and wants to view the user’s profile.**
- If the profile is public, he is redirected to the profile page;
- If the profile is private, access is denied with a message.

---

###  Admin Examples

**Example 3: Admin Mr. Liu wants to moderate feedback on a regulation.**
- Logs into the admin dashboard;
- Searches for the regulation by title or ID;
- Views feedback and responds to relevant comments;
- Can delete inappropriate feedback if necessary.

**Example 4: Admin Ms. Zhang wants to review a user's full profile.**
- Uses the ID search function to locate the user;
- Regardless of privacy setting, the profile is shown;
- She can review all submitted feedback and comments.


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


### 1. AVL Tree

**Objective:**  
Used as a local, ordered cache for Firestore collections (such as regulations, feedback, and comments), ensuring O(log n) for insert, delete, and search operations.

**Code Locations:**
- `util/AVLTree.java`: full implementation of a self-balancing tree
- Constructed and used in `DaoRepository<T>` via `insertNode`, `deleteNode`, `searchNode`, `inOrder`
- Accessed through `LocalData.getRepo(...)` in services such as `FeedbackService`, `RegulationService`, `CommentService`

**Reasons:**
- Balanced search for high-performance local queries
- In-order traversal supports sorted RecyclerView display
- Provides fast offline access and reduces reliance on Firestore latency

**Why Not Red-Black Tree?**
    - Slightly less balanced → marginally slower lookups.
    - Implementation complexity similar, but AVL’s simpler balance condition makes reasoning about height easier.

**Why Not B-Tree?**
    - B-trees are optimized for block-oriented secondary storage (disk pages). They reduce disk I/O by packing multiple keys per node.
    - In an in-memory context, B-tree node overhead and pointer management outweigh benefits. Pointer chasing in memory favors binary trees.

---

### 2. HashMap (Bi-Directional)

**Objective:**  
Used for category ID ↔ category name mapping to support filtering, display, and search functionality.

**Code Locations:**
- `util/CategoryMapper.java`: defines `ID_TO_NAME_MAP` and `NAME_TO_ID_MAP`
- Referenced in `Search_Activity`, `RegulationAdapter`, `RegulationDetailActivity`

**Reasons:**
- Constant-time O(1) lookup
- Centralized mapping avoids duplication
- Thread-safe after initialization (read-only access)

**Why not alternatives?**
- **List or ArrayList of pairs:** Requires O(n) search for ID or name lookups.
- **Enum with switch statements:** Harder to maintain and extend, not data-driven.
- **TreeMap:** O(log n) lookups, slightly slower for our small fixed set of categories.
---

### 3. CopyOnWriteArrayList

**Objective:**  
Stores feedback listeners and ensures thread-safe add/remove operations.

**Code Locations:**
- In `FeedbackService.java`, defined as `private final List<FeedbackListener> listeners = new CopyOnWriteArrayList<>();`

**Reasons:**
- Safe iteration during concurrent modifications
- Suitable for small listener sets with frequent reads

**Why not alternatives?**
- **SynchronizedList (Collections.synchronizedList):** Requires external synchronization during iteration, more error-prone.
- **ConcurrentLinkedQueue:** Queue semantics not needed; ordering and random removal harder.

---

### 4. SharedPreferences

**Objective:**  
Stores lightweight local data such as login session and per-feedback like status.

**Code Locations:**
- `LoginActivity`: stores `user_id`, `is_admin`, etc.
- `FeedbackAdapter`: stores `liked_<id>`, `count_<id>`

**Reasons:**
- Easy to use, no network required
- Enables instant UI reflection of user actions

**Why not alternatives?**
- **File storage (JSON/XML):** Manual parsing, no built-in change notifications.
---

### 5. ArrayList / List<T>

**Objective:**  
Used for ordered UI display data such as feedback and comment lists.

**Reasons:**
- Fast access and iteration
- Integrates smoothly with RecyclerView and Firestore serialization

**Why not alternatives?**
- **LinkedList:** Higher memory overhead and poor cache locality; random access is O(n).
---

<hr>

### Design Patterns
*[What design patterns did your team utilise? Where and why?]*

### 1. Singleton Pattern

**Objective:**  
Ensures services like `AuthService`, `UserRepository`, and `AdminService` are globally unique.

**Code Locations:**
- All service classes implement `getInstance()` and private constructors

**Reasons:**
- Avoids duplicate Firestore listeners
- Centralizes configuration and state
- Saves memory in Android's limited resource environment

---

### 2. Factory Pattern

**Objective:**  
Abstracts the creation of different types of repositories and hides generic complexity.

**Code Locations:**
- `RepositoryFactory.java`: provides static methods `getDaoRepository(...)`, `getUserRepository()`, `getAdminRepository()`

**Reasons:**
- Promotes extensibility (adding new types requires minimal change)
- Improves readability by simplifying client code

---

### 3. Observer Pattern

**Objective:**  
Automatically updates the UI when feedback or other data changes.

**Code Locations:**
- `FeedbackService`: exposes `LiveData<List<FeedbackData1>>` and `FeedbackListener`
- Observed in `RegulationDetailActivity` using `observe(...)`

**Reasons:**
- Seamlessly binds data to lifecycle-aware components
- Eliminates the need for manual polling

---

### 4. MVC Architecture

**Objective:**  
Separates the data (Model), UI (View), and logic (ViewModel/Service) layers.

**Reasons:**
- Enhances maintainability
- Easier to test individual components
- Aligns with Android Jetpack architecture guidelines

---
<hr>

### Parser

### <u>Grammar(s)</u>
*[How do you design the grammar? What are the advantages of your designs?]*
*If there are several grammars, list them all under this section and what they relate to.*

Production Rules:
```
Grammar:

<query>          := <search_command> | <greeting> | <fallback>
<search_command> := "search" <collection> <field_value_pair> { ("and" | "or") <field_value_pair> }
                 | "find" <value>+
                 | "show all"
<field_value_pair> := "by" <field> "=" <value>
<collection>     := "regulation(s)?" | "account(s)?" | "feedback" | "user(s)?"
<field>          := "id" | "name" | "content" | "email" | "category" | "userid" | "regulationid"
<value>          := <word>+ | <quoted_string>
<quoted_string>  := '"' <word>+ '"' | '\'' <word>+ '\''
<greeting>       := <greet> <noun>
<greet>          := "hello" | "hi" | "hey"
<noun>           := "there" | "user" | "admin"
<fallback>       := arbitrary VALUE tokens
```

### <u>Tokenizers and Parsers</u>

*[Where do you use tokenisers and parsers? How are they built? What are the advantages of the designs?]*

We implement a Tokenizer and Parser under parser package to convert raw user queries into normalized command strings,
which are then used by data searchers classes under search package to filter records.
This modular approach supports robust and user-friendly searching for both admins and users port across regulations,
user profiles, and feedback entries to search results.

Under Parser Package:
Code: [Class Parser](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Parser.java?ref_type=heads)
Code: [Class Token](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Token.java?ref_type=heads)
Code: [Class TokenType](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/TokenType.java?ref_type=heads)
Code: [Class Tokenizer](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Tokenizer.java?ref_type=heads)

Our 'Tokenizer' Design:
The Tokenizer breaks input into categorized tokens such as SEARCH, FIELD, COLLECTION, VALUE, QUOTED_VALUE, etc.
It handles:
- Plural normalization for terms like "users", "user", or "regulations" and "regulation".
- Support for quoted multi-word values (e.g., "James Smith")
- Recognition of conjunctions and disjunction ("and", "or")
- All to lower case search with no ambiguity
- Greetings for AI

Our 'Parser' Design:
The Parser consumes these tokens and outputs a command string in a consistent format allowing user to search:
e.g.
- search users by name james or id 10003
- show all
- find 10009
- admin10009
- search users by name 'joshua smith'
- search users by name "james william" .etc.

It supports:
- Structured search queries with field-value pairs and conjunctions
- Greetings like “hi admin” for AI
- "show all" commands
- Fallbacks for single-value input (numeric → ID search; text → free-text search)
- Flexible "find" commands (e.g., find Alice 10003)
- Quoting "" and ''

Advantages:

Separation of Concerns: Parsing and search logic are decoupled, improving clarity and testability for later use.

Extensibility: New fields and commands can be added by updating grammar rules or expanding token types easily.

Robustness: Built-in fallbacks make the system resilient to incomplete or ambiguous input.

Consistency: Unified output ensures all searchers interpret commands uniformly.
<hr>

### Others

*[What other design decisions have you made which you feel are relevant? Feel free to separate these into their own subheadings.]*

- Free-Text Fallbacks:
  To support user-friendly search, the parser includes intelligent fallback mechanisms.
  If a user types only a number, the parser assumes it's an ID search.
  If the input is a single non-numeric word, it's treated as a general free-text search.
  These fallbacks allow users to search without needing to know the exact syntax, enhancing usability.

- Unified Command Format
  All parser outputs follow a consistent structure (e.g., "search users by name james or id 10003"),
  which makes it easy for RegulationDataSearcher, UserDataSearcher, and FeedbackSearcher to extract field conditions
  and apply either 'AND' or 'OR' logic accordingly, making search function more user-friendly.
  This approach also enhances code reuse and consistency.

- 'AND' and 'OR' Logic
  Searchers default to AND logic (all field conditions must match) unless "or" is explicitly detected in the command string.
  For example:
  search users by name james smith and id 10003 would return nothing as no user is named James Smith with id 10003 simultaneously.
  search users by name james smith or id 10003 would return 2 users (user named James Smith and user with id 10003).
  search users by name james smith or name joshua davis and id 10000 would return 3 users (user named James Smith, user named Joshua
  Davis and user with id 10000)...

- Extensibility
  The grammar and tokenizer are designed to be easily extended.
  Only minimal changes would be required when adding new collections, fields, or keywords is necessary.
  This scalability ensures the system can evolve as the application grows.

- Data Searchers
  These three data search classes are responsible for performing actual data filtering based on the parsed command string.
  Each class receives a list of data objects and a query string, which is first passed through the tokenizer and parser.
  The command output is then interpreted to determine which fields (e.g., ID, name, content, category) should be checked.
  RegulationDataSearcher filters regulations by ID, name, content, or category, and supports both explicit field-based queries and free-text searches.
  UserDataSearcher handles user-related queries by matching against ID, name, and email.
  FeedbackSearcher processes id, content, userId, and regulationId fields, and follows a similar structure.
  Each searcher leverages the same tokenizer and parser, making our system highly maintainable and scalable.
  They also include fallback logic so that even a short query like “20006” or “James” can still produce meaningful results,
  ensuring robustness and usability across different search scenarios.

  Under Search Package:
  Code: [Class FeedbackSearcher](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/search/FeedbackSearcher.java?ref_type=heads)
  Code: [Class RegulationDataSearcher](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/search/RegulationDataSearcher.java?ref_type=heads)
  Code: [Class UserDataSearcher](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/search/UserDataSearcher.java?ref_type=heads)

- Searching Rules: <br>
    - Format: <br>

      search <collection> by <field> <value> [and/or <field> <value>] ... <br>

    - Notes: <br>

      Use double or single quotes around multi-word values (e.g., "James Smith" or 'James Smith') <br>
      You can use 'and' or 'or' to combine multiple conditions. <br>

    - Valid Collections: <br>
      users <br>
      regulation / regulations <br>
      feedback / feedbacks <br>

    - Valid Fields: <br>
        - user: id, name, email <br>
        - regulation: id, name, content, category <br>
        - feedback: id, content, userid, regulationid <br>

    - Examples Single Search ('AND' or 'OR'): <br>
      search users by name James <br>
      search users by name "James Smith" and email user@example.com <br>
      search users by id 10002 or name James Williams <br>
      search regulations by category health <br>
      search regulations by name "rental" and content safety <br>
      search regulations by id 20008 or category "Ageing" <br>
      search feedbacks by content teachers <br>
      search feedbacks by userid 10095 and regulationid 20039 <br>
      search feedbacks by content "public schools" or id 100002 <br>

    - Examples Multi Search ('AND' and 'OR'): <br>
      search users by name james smith or name joshua davis and id 10000 <br>
      search users by email comp or email ad and id 10009 <br>
      search regulations by category health or id 20001 and name parental <br>
      search regulations by name remote and id 20005 or id 20025 <br>
      search feedbacks by id 10240 and id 102186 or id 100002 <br>
      search feedbacks by content accessible and id 100132 or id 100006 or userid 10279 <br>

    - FIND COMMAND (Free-Text) <br>
      Format: <br>
      find <terms> <br>

      Description: <br>
      Performs a free-text search across all fields. <br>

      Examples: <br>
      find Jennifer <br>
      find James Smith <br>
      find health <br>
      find 100001 <br>
      find 20009 <br>

    - FALLBACK SHORTCUTS <br>
      Input: <br>
      20008 <br>
      Interpreted as: <br>
      search in user by id = '20008' <br>

      Input: <br>
      James <br>
      Interpreted as: <br>
      find entries containing 'James' in all fields <br>

      Input: <br>
      James Williams <br>
      Interpreted as: <br>
      find entries containing 'james williams' in all fields <br>

    - OTHER COMMANDS <br>
      show all           => Show all records <br>
      hi user            => Greeting detected <br>
      hello admin        => Greeting detected <br>
<br>
<hr>

## Implemented Features
*[What features have you implemented? where, how, and why?]* <br>
*List all features you have completed in their separate categories with their featureId. THe features must be one of the basic/custom features, or an approved feature from Voice Four Feature.*

### Basic Features
1. [LogIn]. Description of feature: Users can log in based on the user email and password already existing in the firebase database. The login will be verified and automatically redirected to the administrator end and the user end. (easy)
   * Code: [Class LoginActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/LoginActivity.java?ref_type=heads) and [Class AuthService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/AuthService.java?ref_type=heads)
   * Description of your implementation: The login function is implemented in `LoginActivity` using two input fields for email and password, and a login button. When the button is clicked, `attemptLogin()` validates the inputs and calls `AuthService.login()` to perform authentication. If login is successful, user data (`userId`, `userName`, `isAdmin`) is saved in `SharedPreferences`, and the user is redirected to either the admin or user dashboard based on their role. Failed logins trigger an error message. The implementation ensures session persistence and separates UI, authentication, and navigation logic for clarity and maintainability.

2. [DataFiles]. Description  ... ... (...)
   * Code to the Data File [users_interaction.json](link-to-file), [search-queries.xml](link-to-file), ...
   * Link to the Firebase repo: It can read local XML and JSON files and batch‐upload their contents to Firebase. On program startup, it then loads the data from Firebase into the local tree.

3. [LoadShowData]. Description of feature: Loads and syncs data from Firebase (and optional local XML/JSON imports) into an in-memory AVL-tree repository and exposes its sorted contents as LiveData so UI lists update automatically without manual refresh.
    * Code: [Class LocalData](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/LocalData.java?ref_type=heads) , [Class DaoRepository](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/repository/DaoRepository.java?ref_type=heads), and [Class FeedbackService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads)
    * Description of your implementation: Using a generic repository layer backed by an in-memory AVL tree that is initialized from Firebase on startup, supports batch imports from local XML/JSON via repo.add(...) (which also writes to Firestore), and then exposes the tree’s in-order list as a LiveData<List<T>>; Activities simply call observe(...) to automatically receive updates whenever data is added, deleted, or synced, so the RecyclerView stays in sync without any manual refresh calls.
4. [DataStream]. Description of feature: Provides a reactive LiveData stream of feedback items, posting updated lists whenever data is added or removed so any observing UI components refresh instantly.
     * Code: [Class FeedbackService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads)
    * Description of your implementation: A DataStream is implemented by exposing a `LiveData<List<FeedbackData1>>` via `FeedbackService.getFeedbackLiveData()`, and having both `addFeedback()` and `deleteFeedback()` call `feedbackLiveData.postValue(...)`, so that any UI-layer `observe()` callbacks are automatically triggered with the updated list to refresh the view.

5. [Search]. Description of feature: Allows users to input natural-language search commands (e.g. “search regulations id 123 and name ‘Act’”, “find water quality”, “show all”) which are parsed and executed against the app’s data collections.
    * Code: [Class Tokenizer](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Tokenizer.java?ref_type=heads), [Class Parser](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Parser.java?ref_type=heads), [Class Token](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Token.java?ref_type=heads), [Class TokenType] (https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/TokenType.java?ref_type=heads) ,and [Class AVLTree](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/util/AVLTree.java?ref_type=heads)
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
   * Code: [Class RegulationService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/RegulationService.java?ref_type=heads)
   * Description of your implementation: The regulation filtering feature is implemented in RegulationService using a local AVL tree synchronized with Firestore. When a user enters a keyword and selects one or more categories, the app calls RegulationService.searchRegulations(Set<Integer> categoryIds, String searchQuery). This method filters in-memory regulation data by matching both the selected category IDs and text input (applied to regulation name or ID). Filtered results are then displayed using RegulationAdapter, supporting fast, real-time updates without network calls.
   <br><br>

Feature Category: Greater Data Usage, Handling and Sophistication <br>
2. [Data-Profile]. Each user has a dedicated "My Profile" page displaying their name, ID, email, phone number, and introduction. Users can update selected fields (like phone and bio) through an edit interface. A system-generated profile picture is assigned based on the user ID and cannot be changed. The profile also includes a toggle to set visibility to public or private.(easy)
    * Code: [Class UserService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/UserService.java?ref_type=heads) and [Class Profile_activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/Profile_activity.java?ref_type=heads)
    * Description of your implementation: User profile data is managed through UserService, which provides getUserProfile(), findUserById(), and updateUser() to interact with Firestore. The Profile_activity loads profile data from Firestore and displays fields such as name, email, phone, and introduction. Editable fields can be changed through a dedicated edit interface and saved using updateUser(). Profile privacy is handled using setUserPrivacy(), which updates the profile_is_private field in Firestore. A system-generated avatar is mapped from user ID and shown in a fixed layout, ensuring it cannot be edited by users.

   <br><br>
3. [Data-Deletion] Deletion functionality is implemented for both admin and user roles. Admin users can delete regulations directly from the admin interface using AVL tree operations to maintain consistency. Regular users can delete their own feedback items from their profile or feedback list. (medium)
    * Code: [Class RegulationService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/RegulationService.java?ref_type=heads), [Class AdminService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/AdminService.java?ref_type=heads),[Class FeedbackService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads), and [Class AVLTree](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/util/AVLTree.java?ref_type=heads)
    * Description of your implementation:Deletion is implemented via service-layer methods that update both local AVL trees and Firestore. In the admin panel, RegulationService.deleteRegulation() is used to remove a regulation from both memory and persistent storage. In the user interface, feedback items can be deleted through FeedbackService.deleteFeedback(), which synchronizes deletions to Firestore and removes the entry from the local in-order list. This ensures that user and admin deletions are consistent and efficient across app sessions.
     <br><br>

Feature Category: User Interactivity <br>
4. [Interact-Micro] Users can like feedback and comments. The liked state and like count are stored in SharedPreferences, enabling real-time UI updates. However, since the data is only stored locally, likes are not preserved across sessions or different devices. (easy)
   * Code: [Class FeedbackAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/FeedbackAdapter.java?ref_type=heads)
   * Description of your implementation: The like system is implemented entirely client-side for both feedback and comment objects. In FeedbackAdapter, each item’s like state is stored using SharedPreferences with a key prefix system (liked_{id} and count_{id}). When a like button is tapped, the new state and count are saved locally and reflected immediately in the UI. The data is not uploaded to Firestore, so likes are reset on logout or reinstall. This design provides immediate responsiveness but intentionally limits persistence for simplicity.

    <br><br>

Feature Category: Privacy <br>
5. [Privacy-Visibility] Users can toggle their profile visibility using a switch on their profile page. If set to private, the user's feedback and comments become invisible to other users but remain accessible to admin users. Attempts to view private profiles redirect to a separate "Private Profile" screen.
   * Code: [Class PrivateProfileActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/PrivateProfileActivity.java?ref_type=heads), and [Class UserService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/UserService.java?ref_type=heads)
   * Description of your implementation: User privacy is toggled via a switch in Profile_activity, calling UserService.setUserPrivacy() to update a boolean field in Firestore. When another user attempts to view a profile, the app checks the isProfileIsPrivate flag via getUserProfile(). If the profile is private, the user is redirected to PrivateProfileActivity which displays a restricted access notice. Admins, however, can bypass this restriction via UserService.getUserProfile() to ensure full moderation access. This logic maintains a balance between user control and administrative oversight.

     <br><br>
<hr>

### Surprise Feature

*Instructions:*
- If implemented, explain how your solution addresses the task (any detail requirements will be released with the surprise feature specifications).

1. Modularity and Replaceability <br>
We implemented modularity and replaceability for the LLM module using the factory pattern. The `ILLMClient` interface abstracts LLM interaction behavior, while `LLMClientFactory` creates instances, currently returning `GeminiClient`. This design conceals implementation details, enabling seamless switching to other LLM services (e.g., `HuggingFaceClient`) by adding new client classes without altering core logic. This approach enhances code flexibility and maintainability, meeting the client’s replaceability needs.

2. Software License Selection <br>
We selected the MIT License for its simplicity and permissiveness, ideal for integrating third-party LLM services (e.g., Gemini API) and handling public data. MIT permits free use, modification, and distribution with only a copyright notice, aligning with the openness of free Hugging Face models.  
In our Gov App, public data (e.g., regulations) is processed via LLM outputs, and MIT supports public service use without mandating open-sourcing modifications, fitting government transparency goals. Third-party terms (e.g., API key confidentiality) are respected, as MIT’s flexibility accommodates compliance while allowing distribution. Unlike GPL, MIT avoids forcing open-source dependencies; compared to Apache, it’s simpler, reducing legal complexity. Thus, MIT balances openness, compliance, and project needs effectively.

3. Ethical Considerations <br>
A key ethical concern with LLM use is generating inaccurate or biased responses, potentially misleading users. Per IEEE Ethics (Principle 1: Public Interest), technologists must ensure systems don’t harm the public. Our Gov App uses the Gemini API, where outputs may reflect training data biases, risking incorrect advice (e.g., regulation misinterpretation). We mitigate this by providing context via system prompts, though full model control is impossible. We recommend adding a UI disclaimer urging users to verify critical information and suggest future human review mechanisms to prioritize public interest.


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
- *[Team Meeting 1](meeting-11-04.md)*
  <br>Each team member briefly reports their idea, raises any roadblocks, and identifies any assistance they need.

    The meeting facilitator records key issues and decisions, ensuring the meeting ends on time.
- *[Team Meeting 2](meeting-20-04.md)*
  <br>Confirm software development idea in detail based on Git discussions and last meeting’s results; plan functions and target user groups.

    Carry out functional division of labor and build project framework, basic programming, and temporary data production.

    Confirm project progress and goals for the next stage.
- *[Team Meeting 3](meeting-25-04.md)*
  <br>Brief recap of last meeting’s action items and review of Git issues/PRs.

    Discuss potential features from Git proposals, recent research, and previous outcomes; finalize scope and success criteria.

    Define deliverables, priorities, and deadlines for the upcoming sprint.
- *[Team Meeting 4](meeting-02-05.md)*
  <br>Each team member shares progress and technical blockers.

    Discuss current technical challenges and identify solutions.

    Define development direction for the next stage and assign tasks.
- *[Team Meeting 5](meeting-05-05.md)*
  <br>Rapid code walkthrough to identify refactoring and optimization opportunities.

    Focused discussion on feature set; clarify incomplete tasks.

    Draft design/specification document capturing all decisions.

    Assemble materials for Checkpoint 2: progress summaries and demo artifacts.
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


